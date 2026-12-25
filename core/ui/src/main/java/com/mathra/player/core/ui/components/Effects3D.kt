package com.mathra.player.core.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Tilts the element towards the finger while it is pressed. Does not consume touch events. */
@Composable
fun Modifier.tilt3d(maxDegrees: Float = 10f): Modifier {
    var target by remember { mutableStateOf(Offset.Zero) }
    var pressed by remember { mutableStateOf(false) }
    val tiltX by animateFloatAsState(target.x, spring(dampingRatio = 0.5f), label = "tiltX")
    val tiltY by animateFloatAsState(target.y, spring(dampingRatio = 0.5f), label = "tiltY")
    val scale by animateFloatAsState(if (pressed) 0.97f else 1f, spring(), label = "tiltScale")

    return this
        .pointerInput(maxDegrees) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                pressed = true
                val x = (down.position.x / size.width - 0.5f) * 2f
                val y = (down.position.y / size.height - 0.5f) * 2f
                target = Offset(-y * maxDegrees, x * maxDegrees)
                do {
                    val event = awaitPointerEvent()
                } while (event.changes.any { it.pressed })
                pressed = false
                target = Offset.Zero
            }
        }
        .graphicsLayer {
            rotationX = tiltX
            rotationY = tiltY
            scaleX = scale
            scaleY = scale
            cameraDistance = 12f * density
        }
}

/** Flips the element into view once, staggered by [index]. */
@Composable
fun Modifier.flipIn(index: Int = 0): Modifier {
    var shown by rememberSaveable { mutableStateOf(false) }
    val progress = remember { Animatable(if (shown) 1f else 0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 450,
                delayMillis = index * 60,
                easing = FastOutSlowInEasing,
            ),
        )
        shown = true
    }
    return graphicsLayer {
        val value = progress.value
        alpha = value
        rotationX = (1f - value) * -60f
        translationY = (1f - value) * 40.dp.toPx()
        cameraDistance = 12f * density
    }
}

/** An icon on a raised, glossy cube face. */
@Composable
fun Icon3D(icon: ImageVector, color: Color, modifier: Modifier = Modifier, size: Dp = 48.dp) {
    val shape = RoundedCornerShape(size / 3.5f)
    Box(modifier = modifier.size(size)) {
        // Extruded side
        Box(
            modifier = Modifier
                .size(size - 4.dp)
                .offset(x = 4.dp, y = 4.dp)
                .background(color = lerp(color, Color.Black, 0.45f), shape = shape),
        )
        // Glossy front face
        Box(
            modifier = Modifier
                .size(size - 4.dp)
                .shadow(elevation = 6.dp, shape = shape)
                .background(
                    brush = Brush.linearGradient(listOf(lerp(color, Color.White, 0.35f), color)),
                    shape = shape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(size * 0.5f),
            )
        }
    }
}
