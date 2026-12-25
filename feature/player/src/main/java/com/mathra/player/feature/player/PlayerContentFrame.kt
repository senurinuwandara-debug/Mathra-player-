package com.mathra.player.feature.player

import android.graphics.Rect
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CastConnected
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.media3.common.DeviceInfo
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.compose.PlayerSurface
import androidx.media3.ui.compose.SURFACE_TYPE_SURFACE_VIEW
import androidx.media3.ui.compose.modifiers.resizeWithContentScale
import androidx.media3.ui.compose.state.rememberPresentationState
import com.mathra.player.core.model.VideoContentScale
import com.mathra.player.core.ui.R
import com.mathra.player.feature.player.extensions.toContentScale
import com.mathra.player.feature.player.state.CuesState
import com.mathra.player.feature.player.state.PictureInPictureState
import com.mathra.player.feature.player.state.SubtitlePositionState
import com.mathra.player.feature.player.state.VideoZoomAndContentScaleState
import com.mathra.player.feature.player.state.rememberDeviceInfo
import com.mathra.player.feature.player.ui.ShutterView
import com.mathra.player.feature.player.ui.SubtitleConfiguration
import com.mathra.player.feature.player.ui.SubtitleView

@OptIn(UnstableApi::class)
@Composable
fun PlayerContentFrame(
    modifier: Modifier = Modifier,
    player: Player,
    pictureInPictureState: PictureInPictureState,
    videoZoomAndContentScaleState: VideoZoomAndContentScaleState,
    subtitleConfiguration: SubtitleConfiguration,
    cuesState: CuesState,
    subtitlePositionState: SubtitlePositionState,
    videoVisible: Boolean = true,
    displayAspectRatio: Float? = null,
) {
    val presentationState = rememberPresentationState(player = player)
    val isInPictureInPictureMode = pictureInPictureState.isInPictureInPictureMode
    val videoContentScale = videoZoomAndContentScaleState.videoContentScale
    val constrainOriginalSize = isInPictureInPictureMode &&
        videoContentScale == VideoContentScale.HUNDRED_PERCENT
    val deviceInfo = rememberDeviceInfo(player)
    val videoModifier = Modifier
        .resizeWithContentScale(
            contentScale = if (constrainOriginalSize) {
                ContentScale.Inside
            } else {
                videoContentScale.toContentScale()
            },
            sourceSizeDp = presentationState.videoSizeDp?.let { size ->
                size.copy(
                    width = with(LocalDensity.current) {
                        (
                            displayAspectRatio?.let {
                                size.height * it
                            } ?: size.width
                            ).toDp().value
                    },
                    height = with(LocalDensity.current) { size.height.toDp().value },
                )
            },
        )
        .graphicsLayer {
            scaleX = videoZoomAndContentScaleState.zoom
            scaleY = videoZoomAndContentScaleState.zoom
            translationX = videoZoomAndContentScaleState.offset.x
            translationY = videoZoomAndContentScaleState.offset.y
        }
    Box(modifier.fillMaxSize()) {
        if (deviceInfo.playbackType == DeviceInfo.PLAYBACK_TYPE_REMOTE) {
            Icon(
                Icons.Outlined.CastConnected,
                contentDescription = stringResource(R.string.cast_to_device),
                tint = Color.White,
                modifier = Modifier.align(Alignment.Center).size(72.dp),
            )
        } else if (videoVisible) {
            key(deviceInfo) {
                PlayerSurface(
                    player = player,
                    surfaceType = SURFACE_TYPE_SURFACE_VIEW,
                    modifier = videoModifier
                        .onGloballyPositioned {
                            val bounds = it.boundsInWindow()
                            val rect = Rect(
                                bounds.left.toInt(),
                                bounds.top.toInt(),
                                bounds.right.toInt(),
                                bounds.bottom.toInt(),
                            )
                            pictureInPictureState.setVideoViewRect(rect)
                        },
                )
            }
        }

        AnimatedVisibility(
            visible =
                subtitleConfiguration.controlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f)),
            )
        }
        if (deviceInfo.playbackType == DeviceInfo.PLAYBACK_TYPE_LOCAL) {
            SubtitleView(
                bitmapModifier = videoModifier,
                cuesState = cuesState,
                positionState = subtitlePositionState,
                isInPictureInPictureMode = isInPictureInPictureMode,
                configuration = subtitleConfiguration,
            )
        }

        if (deviceInfo.playbackType == DeviceInfo.PLAYBACK_TYPE_LOCAL &&
            videoVisible && presentationState.coverSurface
        ) {
            ShutterView()
        }
    }
}
