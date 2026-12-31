package com.ck3369053.blockblitzcombo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ck3369053.blockblitzcombo.ui.theme.LocalGameTheme

/**
 * Dynamic theme-aware arcade backdrop with ambient glows and subtle floating tile silhouettes.
 */
@Composable
fun ArcadeBackground(
    modifier: Modifier = Modifier,
    showFloatingBlocks: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalGameTheme.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(palette.bgTop, palette.bgMid, palette.bgDeep)
                )
            )
    ) {
        if (showFloatingBlocks) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(palette.secondaryAccent.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(size.width * 0.15f, size.height * 0.18f),
                        radius = size.width * 0.72f
                    ),
                    center = Offset(size.width * 0.15f, size.height * 0.18f),
                    radius = size.width * 0.72f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(palette.primaryAccent.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.72f),
                        radius = size.width * 0.65f
                    ),
                    center = Offset(size.width * 0.88f, size.height * 0.72f),
                    radius = size.width * 0.65f
                )

                val s = 26.dp.toPx()
                val cr = CornerRadius(6.dp.toPx())
                val accents = listOf(
                    Triple(0.08f, 0.10f, palette.primaryAccent.copy(alpha = 0.06f)),
                    Triple(0.14f, 0.10f, palette.primaryAccent.copy(alpha = 0.06f)),
                    Triple(0.82f, 0.14f, palette.tertiaryAccent.copy(alpha = 0.055f)),
                    Triple(0.82f, 0.18f, palette.tertiaryAccent.copy(alpha = 0.055f)),
                    Triple(0.76f, 0.18f, palette.tertiaryAccent.copy(alpha = 0.055f)),
                    Triple(0.10f, 0.80f, palette.secondaryAccent.copy(alpha = 0.06f)),
                    Triple(0.16f, 0.80f, palette.secondaryAccent.copy(alpha = 0.06f)),
                    Triple(0.10f, 0.84f, palette.secondaryAccent.copy(alpha = 0.06f)),
                    Triple(0.86f, 0.84f, palette.primaryAccent.copy(alpha = 0.05f))
                )
                accents.forEach { (fx, fy, color) ->
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(size.width * fx, size.height * fy),
                        size = Size(s, s),
                        cornerRadius = cr
                    )
                }
            }
        }
        content()
    }
}
