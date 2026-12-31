package com.ck3369053.blockblitzcombo.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BlockBlitzTheme(
    activeTheme: BlockThemeId = BlockThemeId.MIDNIGHT,
    content: @Composable () -> Unit
) {
    val palette = paletteFor(activeTheme)
    val scheme = darkColorScheme(
        primary = palette.primaryAccent,
        onPrimary = palette.bgDeep,
        primaryContainer = palette.surfaceHigh,
        onPrimaryContainer = palette.primaryAccent,
        secondary = palette.secondaryAccent,
        onSecondary = TextPrimary,
        secondaryContainer = palette.surfaceHigh,
        onSecondaryContainer = TextPrimary,
        tertiary = palette.tertiaryAccent,
        onTertiary = palette.bgDeep,
        background = palette.bgMid,
        onBackground = TextPrimary,
        surface = palette.surface,
        onSurface = TextPrimary,
        surfaceVariant = palette.surfaceHigh,
        onSurfaceVariant = TextSecondary,
        outline = palette.border,
        outlineVariant = palette.emptyCellBorder,
        error = palette.dangerAccent,
        onError = palette.bgDeep
    )

    CompositionLocalProvider(LocalGameTheme provides palette) {
        MaterialTheme(
            colorScheme = scheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
