package com.mathra.player.settings.update

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/** A new release was published: fetch and install it now. */
class UpdateMessagingService : FirebaseMessagingService() {
    override fun onMessageReceived(message: RemoteMessage) {
        val version = message.data["version"]?.toLongOrNull() ?: return
        UpdateJobService.runNow(this, version)
    }
}
