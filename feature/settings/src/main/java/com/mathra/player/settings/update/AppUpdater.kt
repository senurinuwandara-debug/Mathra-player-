package com.mathra.player.settings.update

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import android.provider.Settings
import androidx.core.content.pm.PackageInfoCompat
import androidx.core.net.toUri
import com.mathra.player.feature.settings.BuildConfig
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class AppUpdate(val versionCode: Long, val name: String, val notes: String, val apkUrl: String)

/**
 * Looks for a newer APK in the GitHub releases of the repository that built this app.
 * Release tags have the form `v<versionCode>`.
 */
object AppUpdater {

    private val downloadLock = Mutex()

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
        downloadLock.withLock { fetch(context, update, onProgress) }

    private suspend fun fetch(context: Context, update: AppUpdate, onProgress: (Float) -> Unit): File =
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

    /** Android 12 and later can let an app update itself without asking the user. */
    fun canInstallSilently(context: Context): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            context.packageManager.canRequestPackageInstalls()

    /**
     * Hands the APK to the system installer. Returns false when the user first has to allow this
     * app to install packages; the settings page for that is opened instead.
     */
    suspend fun install(context: Context, apk: File): Boolean {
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
        withContext(Dispatchers.IO) { commit(context, apk) }
        return true
    }

    private fun commit(context: Context, apk: File) {
        val installer = context.packageManager.packageInstaller
        installer.mySessions.forEach { runCatching { installer.abandonSession(it.sessionId) } }

        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
        params.setAppPackageName(context.packageName)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            params.setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
        }

        val sessionId = installer.createSession(params)
        installer.openSession(sessionId).use { session ->
            session.openWrite("update.apk", 0, apk.length()).use { output ->
                apk.inputStream().use { it.copyTo(output) }
                session.fsync(output)
            }
            val mutable = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                PendingIntent.FLAG_MUTABLE
            } else {
                0
            }
            val result = PendingIntent.getBroadcast(
                context,
                sessionId,
                Intent(context, InstallResultReceiver::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or mutable,
            )
            session.commit(result.intentSender)
        }
    }

    private fun open(url: String): HttpURLConnection =
        (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 30_000
            setRequestProperty("User-Agent", "MathraPlayer")
        }
}
