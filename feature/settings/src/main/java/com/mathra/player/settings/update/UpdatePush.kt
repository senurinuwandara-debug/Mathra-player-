package com.mathra.player.settings.update

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.messaging.FirebaseMessaging

/** Subscribes this phone to the message that the release workflow sends. */
object UpdatePush {

    const val TOPIC = "updates"

    fun start(context: Context) {
        if (!AppUpdater.isConfigured) return
        runCatching {
            if (FirebaseApp.getApps(context).isEmpty()) {
                // The values of google-services.json. They identify the app and are not secrets.
                val options = FirebaseOptions.Builder()
                    .setProjectId("mathraplayer")
                    .setApplicationId("1:369997548921:android:2121273085060b775e33a8")
                    .setApiKey("AIzaSyDrWdRtJjU9FssN3VJniy9v2PvLko8GeHw")
                    .setGcmSenderId("369997548921")
                    .build()
                FirebaseApp.initializeApp(context, options)
            }
            FirebaseMessaging.getInstance().subscribeToTopic(TOPIC)
        }
    }
}
