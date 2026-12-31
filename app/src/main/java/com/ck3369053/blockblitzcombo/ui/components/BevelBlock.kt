package com.ck3369053.blockblitzcombo.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import com.ck3369053.blockblitzcombo.game.BlockShape
import com.ck3369053.blockblitzcombo.ui.theme.GameThemePalette

/**
 * Draws a single glossy beveled block tile inside a [DrawScope].
 */
fun DrawScope.drawBevelBlock(
    topLeft: Offset,
    cellSize: Float,
    color: Color,
    alpha: Float = 1f,
    scale: Float = 1f,
    isHighlighted: Boolean = false,
    isMystery: Boolean = false,
    isRainbow: Boolean = false
) {
    val inset = cellSize * 0.06f
    val rawSize = cellSize - inset * 2f
    val scaledSize = rawSize * scale
    if (scaledSize <= 0.5f) return

    val offsetAdjust = (rawSize - scaledSize) / 2f
    val origin = Offset(topLeft.x + inset + offsetAdjust, topLeft.y + inset + offsetAdjust)
    val tileSize = Size(scaledSize, scaledSize)
    val corner = CornerRadius(scaledSize * 0.22f, scaledSize * 0.22f)

    if (isRainbow) {
        drawRoundRect(
            brush = Brush.sweepGradient(
                colors = listOf(
                    Color(0xFFFF595E),
                    Color(0xFFFFCA3A),
                    Color(0xFF8AC926),
                    Color(0xFF1982C4),
                    Color(0xFF6A4C93),
                    Color(0xFFFF595E)
                ),
                center = Offset(origin.x + scaledSize / 2f, origin.y + scaledSize / 2f)
            ),
            topLeft = origin,
            size = tileSize,
            cornerRadius = corner,
            alpha = alpha
        )
    } else if (isMystery) {
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFFF1A8).copy(alpha = alpha),
                    Color(0xFFFBBF24).copy(alpha = alpha),
                    Color(0xFFD97706).copy(alpha = alpha)
                ),
                start = origin,
                end = Offset(origin.x + scaledSize, origin.y + scaledSize)
            ),
            topLeft = origin,
            size = tileSize,
            cornerRadius = corner
        )
        // Minimal crisp golden "?" emblem using geometric arcs/bars
        val cx = origin.x + scaledSize / 2f
        val strokeW = (scaledSize * 0.11f).coerceAtLeast(1.8f)
        val qColor = Color(0xFF451A03).copy(alpha = alpha)
        drawArc(
            color = qColor,
            startAngle = 190f,
            sweepAngle = 215f,
            useCenter = false,
            topLeft = Offset(cx - scaledSize * 0.17f, origin.y + scaledSize * 0.19f),
            size = Size(scaledSize * 0.34f, scaledSize * 0.30f),
            style = Stroke(width = strokeW)
        )
        drawLine(
            color = qColor,
            start = Offset(cx, origin.y + scaledSize * 0.48f),
            end = Offset(cx, origin.y + scaledSize * 0.62f),
            strokeWidth = strokeW
        )
        drawCircle(
            color = qColor,
            radius = strokeW * 0.62f,
            center = Offset(cx, origin.y + scaledSize * 0.76f)
        )
    } else {
        val topColor = lerp(color, Color.White, 0.24f).copy(alpha = alpha)
        val bottomColor = lerp(color, Color.Black, 0.24f).copy(alpha = alpha)
        val innerGlow = lerp(color, Color.White, 0.42f).copy(alpha = alpha * 0.62f)

        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(topColor, color.copy(alpha = alpha), bottomColor),
                startY = origin.y,
                endY = origin.y + scaledSize
            ),
            topLeft = origin,
            size = tileSize,
            cornerRadius = corner
        )

        val pad = scaledSize * 0.14f
        val innerSize = Size(scaledSize - pad * 2f, (scaledSize - pad * 2f) * 0.45f)
        if (innerSize.width > 1f && innerSize.height > 1f) {
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(innerGlow, Color.Transparent),
                    startY = origin.y + pad,
                    endY = origin.y + pad + innerSize.height
                ),
                topLeft = Offset(origin.x + pad, origin.y + pad),
                size = innerSize,
                cornerRadius = CornerRadius(scaledSize * 0.14f, scaledSize * 0.14f)
            )
        }
    }

    // Crisp rim highlight
    drawRoundRect(
        color = when {
            isHighlighted -> Color.White.copy(alpha = 0.9f * alpha)
            isMystery -> Color(0xFFFFF7D1).copy(alpha = 0.85f * alpha)
            else -> lerp(color, Color.White, 0.35f).copy(alpha = 0.32f * alpha)
        },
        topLeft = origin,
        size = tileSize,
        cornerRadius = corner,
        style = Stroke(width = (scaledSize * 0.065f).coerceAtLeast(1f))
    )
}

/**
 * Draws a [BlockShape] with theme-aware colors, including Mystery "?" and Rainbow styles.
 */
fun DrawScope.drawShapePreview(
    shape: BlockShape,
    originOffset: Offset,
    cellSize: Float,
    palette: GameThemePalette,
    alpha: Float = 1f,
    isHighlighted: Boolean = false
) {
    val color = palette.blockColorForId(shape.colorId)
    for (cell in shape.cells) {
        val tileOrigin = Offset(
            x = originOffset.x + cell.col * cellSize,
            y = originOffset.y + cell.row * cellSize
        )
        drawBevelBlock(
            topLeft = tileOrigin,
            cellSize = cellSize,
            color = color,
            alpha = alpha,
            isHighlighted = isHighlighted,
            isMystery = shape.isMystery,
            isRainbow = shape.colorId == GameThemePalette.RAINBOW_COLOR_ID
        )
    }
}
