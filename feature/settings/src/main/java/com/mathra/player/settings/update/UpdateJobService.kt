package com.mathra.player.settings.update

import android.app.ActivityManager
import android.app.ActivityManager.RunningAppProcessInfo
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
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
        work = scope.launch {
            try {
                val update = AppUpdater.findUpdate(applicationContext)
                if (update != null) {
                    val apk = AppUpdater.download(applicationContext, update) {}
                    // Installing closes the app, so never do it while a video is on or playing.
                    if (isAppIdle()) AppUpdater.install(applicationContext, apk)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Offline or the download broke: the next run tries again.
            }
            jobFinished(params, false)
        }
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        work?.cancel()
        return false
    }

    private fun isAppIdle(): Boolean {
        val state = RunningAppProcessInfo()
        ActivityManager.getMyMemoryState(state)
        return state.importance > RunningAppProcessInfo.IMPORTANCE_VISIBLE
    }

    companion object {
        private const val JOB_ID = 4201
        private const val INTERVAL_MILLIS = 60 * 60 * 1000L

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
