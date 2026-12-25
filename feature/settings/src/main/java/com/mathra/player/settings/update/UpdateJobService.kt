package com.mathra.player.settings.update

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.os.PersistableBundle
import androidx.core.content.pm.PackageInfoCompat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Looks for a new version about once an hour and installs it while the app is not in use. */
class UpdateJobService : JobService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var work: Job? = null

    override fun onStartJob(params: JobParameters): Boolean {
        if (!AppUpdater.canInstallSilently(this)) return false
        val isPushed = params.jobId == PUSH_JOB_ID
        val expected = params.extras.getLong(EXTRA_VERSION, 0)
        work = scope.launch {
            var retry = false
            try {
                val update = AppUpdater.findUpdate(applicationContext)
                if (update != null) {
                    val apk = AppUpdater.download(applicationContext, update) {}
                    // Installing closes the app, so never do it while a video is on or playing.
                    if (AppUsage.isIdle(applicationContext)) {
                        AppUpdater.install(applicationContext, apk)
                    } else {
                        retry = isPushed
                    }
                } else {
                    // GitHub can take a moment to list the release that was just announced.
                    val installed = packageManager.getPackageInfo(packageName, 0)
                    retry = isPushed && PackageInfoCompat.getLongVersionCode(installed) < expected
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Offline or the download broke: the next run tries again.
                retry = isPushed
            }
            jobFinished(params, retry)
        }
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        work?.cancel()
        return params.jobId == PUSH_JOB_ID
    }

    companion object {
        private const val JOB_ID = 4201
        private const val PUSH_JOB_ID = 4202
        private const val EXTRA_VERSION = "version"
        private const val RETRY_MILLIS = 30_000L
        private const val INTERVAL_MILLIS = 60 * 60 * 1000L

        /** Runs one check as soon as Android allows, after a release was announced. */
        fun runNow(context: Context, version: Long) {
            if (!AppUpdater.canInstallSilently(context)) return
            val scheduler = context.getSystemService(JobScheduler::class.java) ?: return
            val builder = JobInfo.Builder(PUSH_JOB_ID, ComponentName(context, UpdateJobService::class.java))
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setBackoffCriteria(RETRY_MILLIS, JobInfo.BACKOFF_POLICY_EXPONENTIAL)
                .setExtras(PersistableBundle().apply { putLong(EXTRA_VERSION, version) })
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) builder.setExpedited(true)
            if (scheduler.schedule(builder.build()) != JobScheduler.RESULT_SUCCESS &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
            ) {
                // Out of expedited time for today: run it as a normal job.
                builder.setExpedited(false).setOverrideDeadline(0)
                scheduler.schedule(builder.build())
            }
        }

        fun schedule(context: Context) {
            if (!AppUpdater.isConfigured) return
            val scheduler = context.getSystemService(JobScheduler::class.java) ?: return
            if (scheduler.getPendingJob(JOB_ID) != null) return
            scheduler.schedule(
                JobInfo.Builder(JOB_ID, ComponentName(context, UpdateJobService::class.java))
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                    .setPeriodic(INTERVAL_MILLIS)
                    .setPersisted(true)
                    .build(),
            )
        }
    }
}
