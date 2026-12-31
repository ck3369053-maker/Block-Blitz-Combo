package com.ck3369053.blockblitzcombo.game

/**
 * A single integer grid coordinate relative to a shape's top-left origin.
 */
data class GridOffset(val row: Int, val col: Int)

/**
 * Dynamic player rank tiers driven by score.
 */
enum class PlayerRank(
    val title: String,
    val minScore: Int,
    val maxScoreExclusive: Int?
) {
    ROOKIE("Rookie", 0, 1000),
    PRO("Pro", 1000, 2500),
    EXPERT("Expert", 2500, 5000),
    MASTER("Master", 5000, 10000),
    LEGEND("Legend", 10000, null);

    fun nextRank(): PlayerRank? = entries.getOrNull(ordinal + 1)

    fun progressInRank(score: Int): Float {
        val next = maxScoreExclusive ?: return 1f
        val span = (next - minScore).toFloat().coerceAtLeast(1f)
        return ((score - minScore) / span).coerceIn(0f, 1f)
    }

    companion object {
        fun forScore(score: Int): PlayerRank = when {
            score >= 10000 -> LEGEND
            score >= 5000 -> MASTER
            score >= 2500 -> EXPERT
            score >= 1000 -> PRO
            else -> ROOKIE
        }
    }
}

enum class PowerUpType(val label: String) {
    BOMB("Bomb"),
    RAINBOW("Rainbow"),
    CLEAR_BOTTOM_TWO("Clear 2")
}

enum class MysteryBonusType {
    PLUS_200_SCORE,
    FREE_POWER_UP,
    RANDOM_ROW_CLEAR
}

data class MysteryOutcome(
    val type: MysteryBonusType,
    val bonusScore: Int = 0,
    val awardedPowerUp: PowerUpType? = null,
    val clearedRow: Int? = null,
    val label: String
)

/**
 * Represents a draggable polyomino block shape.
 */
data class BlockShape(
    val id: String,
    val name: String,
    val cells: List<GridOffset>,
    val colorId: Int,
    val tier: ShapeDifficulty = ShapeDifficulty.MEDIUM,
    val isMystery: Boolean = false
) {
    val rows: Int = (cells.maxOfOrNull { it.row } ?: 0) + 1
    val cols: Int = (cells.maxOfOrNull { it.col } ?: 0) + 1
    val cellCount: Int = cells.size
}

enum class ShapeDifficulty {
    EASY,
    MEDIUM,
    HARD
}

/**
 * A tray slot holding an active block shape instance with a unique instanceId.
 */
data class TrayBlock(
    val instanceId: Long,
    val shape: BlockShape,
    val isPlaced: Boolean = false
)

/**
 * Mutable-free scoring state carried between turns for Combo Streak & Streak Bonus.
 */
data class ScoringState(
    val consecutiveClearMoves: Int = 0,
    val streakBonusMovesLeft: Int = 0
) {
    val comboMultiplier: Float
        get() = when {
            consecutiveClearMoves >= 4 -> 3.0f
            consecutiveClearMoves == 3 -> 2.0f
            consecutiveClearMoves == 2 -> 1.5f
            else -> 1.0f
        }

    val isStreakBonusActive: Boolean get() = streakBonusMovesLeft > 0
}

/**
 * Complete result of placing a block onto the grid.
 */
data class PlacementResult(
    val newGrid: BlockGrid,
    val nextScoringState: ScoringState,
    val placedCells: List<GridOffset>,
    val clearedRows: List<Int>,
    val clearedCols: List<Int>,
    val clearedCells: Set<GridOffset>,
    val linesCleared: Int,
    val placementPoints: Int,
    val lineClearPoints: Int,
    val precisionBonus: Int,
    val appliedComboMultiplier: Float,
    val appliedStreakBonus: Boolean,
    val triggeredNewStreakBuff: Boolean,
    val totalPoints: Int
)

/**
 * Result of a power-up grid action (Bomb / Rainbow / Clear Bottom 2 Rows).
 */
data class PowerUpResult(
    val newGrid: BlockGrid,
    val clearedCells: Set<GridOffset>,
    val clearedRows: List<Int>,
    val clearedCols: List<Int>,
    val bonusPoints: Int
)
