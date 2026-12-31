package com.ck3369053.blockblitzcombo.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class BlockThemeId(
    val storageKey: String,
    val displayName: String,
    val unlockScore: Int,
    val description: String
) {
    MIDNIGHT("midnight", "Midnight", 0, "Classic deep-blue arcade board"),
    NEON_BLUE("neon_blue", "Neon Blue", 5000, "Electric cobalt glow & laser tiles"),
    SUNSET_ORANGE("sunset_orange", "Sunset Orange", 10000, "Warm twilight dusk & amber jewels"),
    FOREST_GREEN("forest_green", "Forest Green", 15000, "Deep jade canopy & emerald gems"),
    RETRO_PURPLE("retro_purple", "Retro Purple", 20000, "Synthwave violet & hot arcade neon");

    companion object {
        fun fromKey(key: String): BlockThemeId =
            entries.firstOrNull { it.storageKey == key } ?: MIDNIGHT
    }
}

data class GameThemePalette(
    val id: BlockThemeId,
    val bgTop: Color,
    val bgMid: Color,
    val bgDeep: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val border: Color,
    val emptyCell: Color,
    val emptyCellBorder: Color,
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val tertiaryAccent: Color,
    val dangerAccent: Color,
    val blockColors: List<Color>
) {
    fun blockColorForId(colorId: Int): Color {
        if (colorId == MYSTERY_COLOR_ID) return Color(0xFFFFD54F)
        if (colorId == RAINBOW_COLOR_ID) return Color(0xFFFF66CC)
        if (colorId <= 0) return emptyCell
        return blockColors[(colorId - 1) % blockColors.size]
    }

    companion object {
        const val MYSTERY_COLOR_ID = 99
        const val RAINBOW_COLOR_ID = 98
    }
}

val GameThemes: Map<BlockThemeId, GameThemePalette> = mapOf(
    BlockThemeId.MIDNIGHT to GameThemePalette(
        id = BlockThemeId.MIDNIGHT,
        bgTop = Color(0xFF171D35),
        bgMid = Color(0xFF0E1222),
        bgDeep = Color(0xFF0A0D19),
        surface = Color(0xFF1C233E),
        surfaceHigh = Color(0xFF252E50),
        border = Color(0xFF333E68),
        emptyCell = Color(0xFF141A2E),
        emptyCellBorder = Color(0xFF212947),
        primaryAccent = Color(0xFF22D3EE),
        secondaryAccent = Color(0xFFA855F7),
        tertiaryAccent = Color(0xFFFBBF24),
        dangerAccent = Color(0xFFFB7185),
        blockColors = listOf(
            Color(0xFF22D3EE), Color(0xFFFBBF24), Color(0xFFA855F7),
            Color(0xFF10B981), Color(0xFFFB7185), Color(0xFF3B82F6),
            Color(0xFFF97316), Color(0xFF2DD4BF), Color(0xFFEC4899),
            Color(0xFF84CC16)
        )
    ),
    BlockThemeId.NEON_BLUE to GameThemePalette(
        id = BlockThemeId.NEON_BLUE,
        bgTop = Color(0xFF0B2246),
        bgMid = Color(0xFF07152E),
        bgDeep = Color(0xFF040D1E),
        surface = Color(0xFF0E2144),
        surfaceHigh = Color(0xFF153060),
        border = Color(0xFF24549E),
        emptyCell = Color(0xFF091731),
        emptyCellBorder = Color(0xFF163260),
        primaryAccent = Color(0xFF00E5FF),
        secondaryAccent = Color(0xFF3B82F6),
        tertiaryAccent = Color(0xFF7DD3FC),
        dangerAccent = Color(0xFFFF4D6D),
        blockColors = listOf(
            Color(0xFF00E5FF), Color(0xFF38BDF8), Color(0xFF60A5FA),
            Color(0xFF2563EB), Color(0xFF67E8F9), Color(0xFF818CF8),
            Color(0xFF0EA5E9), Color(0xFF22D3EE), Color(0xFF93C5FD),
            Color(0xFF2DD4BF)
        )
    ),
    BlockThemeId.SUNSET_ORANGE to GameThemePalette(
        id = BlockThemeId.SUNSET_ORANGE,
        bgTop = Color(0xFF351A2A),
        bgMid = Color(0xFF22111D),
        bgDeep = Color(0xFF160A13),
        surface = Color(0xFF321A2A),
        surfaceHigh = Color(0xFF45243A),
        border = Color(0xFF6B374E),
        emptyCell = Color(0xFF24121F),
        emptyCellBorder = Color(0xFF3D2033),
        primaryAccent = Color(0xFFFF8C42),
        secondaryAccent = Color(0xFFFB7185),
        tertiaryAccent = Color(0xFFFFD166),
        dangerAccent = Color(0xFFFF595E),
        blockColors = listOf(
            Color(0xFFFF8C42), Color(0xFFFFD166), Color(0xFFFB7185),
            Color(0xFFF97316), Color(0xFFE879F9), Color(0xFFF43F5E),
            Color(0xFFFBBF24), Color(0xFFFB923C), Color(0xFFFDA4AF),
            Color(0xFFF59E0B)
        )
    ),
    BlockThemeId.FOREST_GREEN to GameThemePalette(
        id = BlockThemeId.FOREST_GREEN,
        bgTop = Color(0xFF132E24),
        bgMid = Color(0xFF0C1E18),
        bgDeep = Color(0xFF07130F),
        surface = Color(0xFF132A22),
        surfaceHigh = Color(0xFF1B3A2F),
        border = Color(0xFF2B5B4A),
        emptyCell = Color(0xFF0E211B),
        emptyCellBorder = Color(0xFF1D3E32),
        primaryAccent = Color(0xFF34D399),
        secondaryAccent = Color(0xFFA3E635),
        tertiaryAccent = Color(0xFFFBBF24),
        dangerAccent = Color(0xFFFB7185),
        blockColors = listOf(
            Color(0xFF34D399), Color(0xFF84CC16), Color(0xFF10B981),
            Color(0xFF2DD4BF), Color(0xFFFACC15), Color(0xFF4ADE80),
            Color(0xFFA3E635), Color(0xFF059669), Color(0xFF22C55E),
            Color(0xFF5EEAD4)
        )
    ),
    BlockThemeId.RETRO_PURPLE to GameThemePalette(
        id = BlockThemeId.RETRO_PURPLE,
        bgTop = Color(0xFF2B174D),
        bgMid = Color(0xFF190D30),
        bgDeep = Color(0xFF100721),
        surface = Color(0xFF261442),
        surfaceHigh = Color(0xFF361D5E),
        border = Color(0xFF5A3396),
        emptyCell = Color(0xFF1C0F33),
        emptyCellBorder = Color(0xFF331B57),
        primaryAccent = Color(0xFFE879F9),
        secondaryAccent = Color(0xFF22D3EE),
        tertiaryAccent = Color(0xFFFDE047),
        dangerAccent = Color(0xFFFB7185),
        blockColors = listOf(
            Color(0xFFE879F9), Color(0xFF22D3EE), Color(0xFFA855F7),
            Color(0xFFF472B6), Color(0xFFFDE047), Color(0xFF818CF8),
            Color(0xFFEC4899), Color(0xFF38BDF8), Color(0xFFC084FC),
            Color(0xFFFB7185)
        )
    )
)

fun paletteFor(id: BlockThemeId): GameThemePalette =
    GameThemes[id] ?: GameThemes.getValue(BlockThemeId.MIDNIGHT)

val LocalGameTheme = staticCompositionLocalOf {
    paletteFor(BlockThemeId.MIDNIGHT)
}
