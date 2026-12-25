package com.mathra.player.core.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mathra.player.core.ui.R
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/** From the first of December until the sixth of January. */
@Composable
fun isChristmasSeason(): Boolean = remember {
    val today = Calendar.getInstance()
    val month = today.get(Calendar.MONTH)
    month == Calendar.DECEMBER ||
        (month == Calendar.JANUARY && today.get(Calendar.DAY_OF_MONTH) <= 6)
}

private class Flake(val x: Float, val y: Float, val radius: Float, val speed: Int, val phase: Float)

/** Draws falling snow over the element during the season. Touches pass through as usual. */
@Composable
fun Modifier.snowfall(): Modifier {
    if (!isChristmasSeason()) return this
    val flakes = remember {
        val random = Random(seed = 25)
        List(size = 70) {
            Flake(
                x = random.nextFloat(),
                y = random.nextFloat(),
                radius = 1.2f + random.nextFloat() * 2.8f,
                speed = 1 + random.nextInt(3),
                phase = random.nextFloat(),
            )
        }
    }
    val color = if (MaterialTheme.colorScheme.background.luminance() > 0.5f) {
        Color(0xFF64B5F6)
    } else {
        Color.White
    }
    val time = rememberInfiniteTransition(label = "snow").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 18_000, easing = LinearEasing)),
        label = "snowTime",
    )

    return drawWithContent {
        drawContent()
        flakes.forEach { flake ->
            val fall = (flake.y + time.value * flake.speed) % 1f
            val sway = sin((time.value * 4f + flake.phase) * 2f * PI.toFloat()) * 12.dp.toPx()
            drawCircle(
                color = color,
                radius = flake.radius.dp.toPx(),
                center = Offset(flake.x * size.width + sway, fall * size.height),
                alpha = 0.75f,
            )
        }
    }
}

/** A greeting card with twinkling lights. Shows nothing outside the season. */
@Composable
fun FestiveBanner(modifier: Modifier = Modifier) {
    if (!isChristmasSeason()) return
    val twinkle by rememberInfiniteTransition(label = "lights").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 1_200, easing = LinearEasing)),
        label = "twinkle",
    )
    val bulbs = listOf(Color(0xFFFFD54F), Color(0xFF69F0AE), Color(0xFF40C4FF), Color.White)
    val shape = RoundedCornerShape(24.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 10.dp, shape = shape)
            .background(
                brush = Brush.linearGradient(
                    listOf(Color(0xFFC62828), Color(0xFF8E0000), Color(0xFF1B5E20)),
                ),
                shape = shape,
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(14.dp)) {
            val count = 12
            repeat(count) { index ->
                val glow = sin((twinkle + index / 4f) * 2f * PI.toFloat()) * 0.35f + 0.65f
                drawCircle(
                    color = bulbs[index % bulbs.size],
                    radius = 5.dp.toPx(),
                    center = Offset(size.width * (index + 0.5f) / count, size.height / 2f),
                    alpha = glow,
                )
            }
        }
        Text(
            text = stringResource(R.string.merry_christmas),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
        )
        Text(text = stringResource(R.string.christmas_wish), color = Color.White)
    }
}
