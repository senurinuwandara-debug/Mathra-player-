package com.mathra.player.navigation

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.mathra.player.PlaylistShortcut
import com.mathra.player.core.ui.R
import com.mathra.player.feature.player.utils.PlaylistPlaybackContract
import com.mathra.player.feature.playlist.navigation.PlaylistDetailRoute
import com.mathra.player.feature.playlist.navigation.PlaylistListRoute
import com.mathra.player.feature.playlist.navigation.navigateToPlaylistDetail
import com.mathra.player.feature.playlist.navigation.playlistDetailEntry
import com.mathra.player.feature.playlist.navigation.playlistListEntry
import com.mathra.player.settings.navigation.navigateToSettings

fun EntryProviderScope<NavKey>.playlistNavGraph(
    context: Context,
    backStack: NavBackStack<NavKey>,
) {
    playlistListEntry(
        onPlaylistClick = backStack::navigateToPlaylistDetail,
        onSettingsClick = backStack::navigateToSettings,
        onAddToHomeScreen = if (PlaylistShortcut.isSupported(context = context)) {
            { playlist ->
                if (!PlaylistShortcut.requestPin(
                        context = context,
                        playlist = playlist,
                    )
                ) {
                    Toast.makeText(
                        context,
                        R.string.playlist_shortcut_failed,
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            }
        } else {
            null
        },
    )

    playlistDetailEntry(
        onNavigateUp = { backStack.removeLastIfNotRoot() },
        onPlayPlaylist = { playlistId, startUri, itemId ->
            context.startPlaylistPlayback(
                playlistId = playlistId,
                startUri = startUri,
                itemId = itemId,
            )
        },
    )
}

internal fun TopLevelNavState.openPlaylist(playlistId: Long) {
    val playlistStack = backStacks.getValue(key = PlaylistListRoute)
    playlistStack.clear()
    playlistStack.add(element = PlaylistListRoute)
    playlistStack.add(element = PlaylistDetailRoute(playlistId = playlistId))
    switchTo(route = PlaylistListRoute)
}

internal fun Context.startPlaylistPlayback(playlistId: Long, startUri: Uri, itemId: Long) {
    launchLibraryPlayback(
        playbackIntent(startUri).apply {
            putExtra(
                PlaylistPlaybackContract.EXTRA_PLAYLIST_ID,
                playlistId,
            )
            putExtra(
                PlaylistPlaybackContract.EXTRA_PLAYLIST_ITEM_ID,
                itemId,
            )
        },
    )
}
