package com.mathra.player.feature.player

import androidx.compose.runtime.staticCompositionLocalOf
import com.mathra.player.core.model.ArtworkStyle
import com.mathra.player.feature.player.BuildConfig

internal val LocalControlsArtworkAspectRatio =
    staticCompositionLocalOf { 1f }
internal val LocalQueueArtworkAspectRatio = staticCompositionLocalOf { PlaybackArtworkAspectRatio }

internal fun controlsArtworkAspectRatio(
    style: ArtworkStyle,
    debug: Boolean = BuildConfig.DEBUG,
): Float = if (debug && style == ArtworkStyle.VIDEO) PlaybackArtworkAspectRatio else 1f

internal fun artworkAspectRatio(style: ArtworkStyle, debug: Boolean = BuildConfig.DEBUG): Float =
    if (debug && style == ArtworkStyle.AUDIO) 1f else PlaybackArtworkAspectRatio
