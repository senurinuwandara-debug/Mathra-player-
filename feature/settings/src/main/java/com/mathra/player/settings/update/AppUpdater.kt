package com.mathra.player.settings.update

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import androidx.core.net.toUri
import com.mathra.player.feature.settings.BuildConfig
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class AppUpdate(val versionCode: Long, val name: String, val notes: String, val apkUrl: String)

/**
 * Looks for a newer APK in the GitHub releases of the repository that built this app.
 * Release tags have the form `v<versionCode>`.
 */
object AppUpdater {

    val isConfigured: Boolean get() = BuildConfig.UPDATE_REPO.isNotBlank()

    val sourcePage: String
        get() = "https://github.com/${BuildConfig.UPDATE_REPO}"

    val downloadPage: String
        get() = "https://github.com/${BuildConfig.UPDATE_REPO}/releases/latest"

    /** Returns the newer release, or null when this app is up to date. */
    suspend fun findUpdate(context: Context): AppUpdate? = withContext(Dispatchers.IO) {
        val url = "https://api.github.com/repos/${BuildConfig.UPDATE_REPO}/releases/latest"
        val connection = open(url)
        val release = try {
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw IOException("HTTP ${connection.responseCode}")
            }
            JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
        } finally {
            connection.disconnect()
        }

        val latest = release.getString("tag_name").removePrefix("v").toLong()
        val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
        if (latest <= PackageInfoCompat.getLongVersionCode(packageInfo)) return@withContext null

        val assets = release.getJSONArray("assets")
        val apkUrl = (0 until assets.length())
            .map { assets.getJSONObject(it) }
            .firstOrNull { it.getString("name").endsWith(".apk") }
            ?.getString("browser_download_url")
            ?.takeIf { it.startsWith("https://") }
            ?: return@withContext null

        AppUpdate(
            versionCode = latest,
            name = release.optString("name").ifBlank { "v$latest" },
            notes = release.optString("body"),
            apkUrl = apkUrl,
        )
    }

    suspend fun download(context: Context, update: AppUpdate, onProgress: (Float) -> Unit): File =
        withContext(Dispatchers.IO) {
            val directory = File(context.cacheDir, "updates").apply { mkdirs() }
            val target = File(directory, "MathraPlayer-${update.versionCode}.apk")
            if (target.exists()) return@withContext target
            directory.listFiles()?.forEach { it.delete() }

            val partial = File(directory, "download.part")
            val connection = open(update.apkUrl)
            try {
                if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                    throw IOException("HTTP ${connection.responseCode}")
                }
                val total = connection.contentLength.toLong()
                var copied = 0L
                connection.inputStream.use { input ->
                    partial.outputStream().use { output ->
                        val buffer = ByteArray(64 * 1024)
                        while (true) {
                            ensureActive()
                            val read = input.read(buffer)
                            if (read < 0) break
                            output.write(buffer, 0, read)
                            copied += read
                            if (total > 0) onProgress(copied.toFloat() / total)
                        }
                    }
                }
                if (total > 0 && copied != total) throw IOException("Incomplete download")
            } finally {
                connection.disconnect()
            }
            if (!partial.renameTo(target)) throw IOException("Could not save the update")
            target
        }

    /**
     * Opens the system installer. Returns false when the user first has to allow this app to
     * install packages; the settings page for that is opened instead.
     */
    fun install(context: Context, apk: File): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            context.startActivity(
                Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    "package:${context.packageName}".toUri(),
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
            return false
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apk)
        context.startActivity(
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK),
        )
        return true
    }

    private fun open(url: String): HttpURLConnection =
        (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 30_000
            setRequestProperty("User-Agent", "MathraPlayer")
        }
}
