package com.ck3369053.blockblitzcombo.ui.theme

import androidx.compose.ui.graphics.Color

// Midnight Arcade palette
val MidnightBg = Color(0xFF0E1222)
val MidnightBgDeep = Color(0xFF0A0D19)
val MidnightBgLight = Color(0xFF171D35)
val SurfaceNavy = Color(0xFF1C233E)
val SurfaceNavyHigh = Color(0xFF252E50)
val SurfaceBorder = Color(0xFF333E68)
val EmptyCellColor = Color(0xFF141A2E)
val EmptyCellBorder = Color(0xFF212947)

// Accents
val BlitzCyan = Color(0xFF22D3EE)
val BlitzPurple = Color(0xFFA855F7)
val BlitzGold = Color(0xFFFBBF24)
val BlitzEmerald = Color(0xFF10B981)
val BlitzCoral = Color(0xFFFB7185)
val BlitzBlue = Color(0xFF3B82F6)
val BlitzOrange = Color(0xFFF97316)
val BlitzMint = Color(0xFF2DD4BF)
val BlitzPink = Color(0xFFEC4899)
val BlitzLime = Color(0xFF84CC16)

// Neutral text
val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFFCBD5E1)
val TextMuted = Color(0xFF8A96B8)

/** Block palette indexed by colorId (1..10). Index 0 is empty cell. */
val BlockColors = listOf(
    EmptyCellColor,
    BlitzCyan,     // 1: I
    BlitzGold,     // 2: O
    BlitzPurple,   // 3: T
    BlitzEmerald,  // 4: S
    BlitzCoral,    // 5: Z
    BlitzBlue,     // 6: J
    BlitzOrange,   // 7: L
    BlitzMint,     // 8: 2x1 Domino
    BlitzPink,     // 9: 3x1 Triomino
    BlitzLime      // 10: L-Triomino
)

fun blockColorForId(colorId: Int): Color {
    if (colorId <= 0) return EmptyCellColor
    return BlockColors[((colorId - 1) % (BlockColors.size - 1)) + 1]
}
