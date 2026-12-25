package com.mathra.player.core.media.network

import com.mathra.player.core.model.NetworkConnection

fun interface NetworkClientFactory {
    fun create(connection: NetworkConnection): NetworkClient
}
