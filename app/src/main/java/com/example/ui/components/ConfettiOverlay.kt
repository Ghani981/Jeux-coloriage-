package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.ui.theme.RainbowSequence
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiPiece(
    val xFraction: Float,
    val startYFraction: Float,
    val speed: Float,
    val driftPhase: Float,
    val sizeDp: Float,
    val rotationSpeed: Float,
    val color: Color,
    val isCircle: Boolean
)

@Composable
fun ConfettiOverlay(
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    if (!visible) return

    val pieces = remember {
        val rng = Random(42)
        List(42) {
            ConfettiPiece(
                xFraction = rng.nextFloat(),
                startYFraction = -0.15f - rng.nextFloat() * 0.4f,
                speed = 0.7f + rng.nextFloat() * 0.8f,
                driftPhase = rng.nextFloat() * 6.28f,
                sizeDp = 7f + rng.nextFloat() * 9f,
                rotationSpeed = (rng.nextFloat() - 0.5f) * 360f,
                color = RainbowSequence[it % RainbowSequence.size],
                isCircle = it % 3 == 0
            )
        }
    }

    val progress = remember { Animatable(0f) }
    LaunchedEffect(visible) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2800, easing = LinearEasing)
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val t = progress.value
        val fade = when {
            t > 0.78f -> (1f - t) / 0.22f
            else -> 1f
        }.coerceIn(0f, 1f)

        pieces.forEach { piece ->
            val y = (piece.startYFraction + t * piece.speed * 1.45f) * size.height
            val x = piece.xFraction * size.width +
                sin(t * 9f + piece.driftPhase) * 24.dp.toPx()
            val pxSize = piece.sizeDp.dp.toPx()
            if (piece.isCircle) {
                drawCircle(
                    color = piece.color.copy(alpha = fade),
                    radius = pxSize * 0.48f,
                    center = Offset(x, y)
                )
            } else {
                rotate(degrees = t * piece.rotationSpeed, pivot = Offset(x, y)) {
                    drawRoundRect(
                        color = piece.color.copy(alpha = fade),
                        topLeft = Offset(x - pxSize * 0.6f, y - pxSize * 0.35f),
                        size = Size(pxSize * 1.2f, pxSize * 0.7f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
            }
        }
    }
}
