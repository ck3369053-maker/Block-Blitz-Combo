package com.ck3369053.blockblitzcombo.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiPiece(
    val xFraction: Float,
    val startY: Float,
    val vx: Float,
    val vy: Float,
    val size: Float,
    val rotationSpeed: Float,
    val color: Color
)

/**
 * Celebratory confetti burst shown on 5,000-score rank milestones & theme unlocks.
 */
@Composable
fun ConfettiOverlay(
    triggerToken: Long,
    modifier: Modifier = Modifier
) {
    val colors = remember {
        listOf(
            Color(0xFF22D3EE),
            Color(0xFFFBBF24),
            Color(0xFFA855F7),
            Color(0xFFFB7185),
            Color(0xFF10B981),
            Color(0xFFFF8C42)
        )
    }
    val pieces = remember(triggerToken) {
        val rng = Random(triggerToken)
        List(58) {
            val angle = rng.nextFloat() * Math.PI.toFloat() * 2f
            val speed = 0.08f + rng.nextFloat() * 0.25f
            ConfettiPiece(
                xFraction = 0.15f + rng.nextFloat() * 0.70f,
                startY = -0.05f - rng.nextFloat() * 0.15f,
                vx = cos(angle) * speed * 0.45f,
                vy = 0.65f + rng.nextFloat() * 0.65f + sin(angle).coerceAtLeast(0f) * 0.15f,
                size = 8f + rng.nextFloat() * 10f,
                rotationSpeed = -260f + rng.nextFloat() * 520f,
                color = colors[rng.nextInt(colors.size)]
            )
        }
    }
    val progress = remember(triggerToken) { Animatable(0f) }

    LaunchedEffect(triggerToken) {
        progress.animateTo(1f, tween(durationMillis = 2500, easing = LinearEasing))
    }

    val p = progress.value
    val fade = if (p < 0.75f) 1f else ((1f - p) / 0.25f).coerceIn(0f, 1f)

    Canvas(modifier = modifier.fillMaxSize()) {
        pieces.forEach { piece ->
            val x = (piece.xFraction + piece.vx * p) * size.width
            val y = (piece.startY + piece.vy * p) * size.height
            val rot = piece.rotationSpeed * p
            rotate(degrees = rot, pivot = Offset(x, y)) {
                drawRect(
                    color = piece.color.copy(alpha = fade),
                    topLeft = Offset(x - piece.size / 2f, y - piece.size * 0.3f),
                    size = Size(piece.size, piece.size * 0.6f)
                )
            }
        }
    }
}
