package com.mathra.player

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import com.mathra.player.core.common.Logger
import com.mathra.player.core.common.di.DiQualifiers
import com.mathra.player.core.data.repository.NetworkConnectionRepository
import com.mathra.player.core.media.network.keys.SshKeyStore
import com.mathra.player.settings.update.AppUsage
import com.mathra.player.settings.update.UpdateJobService
import com.mathra.player.settings.update.UpdatePush
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.core.annotation.KoinApplication
import org.koin.core.qualifier.named
import org.koin.plugin.module.dsl.startKoin

@KoinApplication(modules = [AppModule::class])
class MathraPlayerApplication :
    Application(),
    SingletonImageLoader.Factory {

    private val imageLoader: ImageLoader by inject()

    private val networkConnectionRepository: NetworkConnectionRepository by inject()

    private val sshKeyStore: SshKeyStore by inject()

    private val applicationScope: CoroutineScope by inject(
        qualifier = named(DiQualifiers.APPLICATION_SCOPE),
    )

    override fun onCreate() {
        super.onCreate()
        AppUsage.track(this)
        UpdateJobService.schedule(this)
        UpdatePush.start(this)
        startKoin<MathraPlayerApplication> {
            allowOverride(override = false)
            androidContext(androidContext = this@MathraPlayerApplication)
        }
        applicationScope.launch {
            runCatching {
                initializeSshKeyStore(
                    repository = networkConnectionRepository,
                    sshKeyStore = sshKeyStore,
                )
            }.onFailure { error ->
                Logger.logError(
                    tag = TAG,
                    message = "Couldn't reconcile SSH keys: ${error.message}",
                )
            }
        }
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader = imageLoader

    private companion object {
        const val TAG = "MathraPlayerApplication"
    }
}
