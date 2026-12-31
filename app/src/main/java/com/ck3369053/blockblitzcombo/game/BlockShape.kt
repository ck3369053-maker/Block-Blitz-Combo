package com.ck3369053.blockblitzcombo.game

import com.ck3369053.blockblitzcombo.ui.theme.GameThemePalette
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Adaptive-difficulty block shape catalog & weighted random generator.
 * - Low score: mostly dominoes, triominoes, and small shapes.
 * - Higher score: progressively increases L, T, 5x1, Big-L, and 3x3 probabilities.
 * - 10% chance per tray slot to spawn a golden "?" Mystery Block.
 */
object BlockShapes {

    const val MYSTERY_SPAWN_CHANCE = 0.10f

    private fun o(r: Int, c: Int) = GridOffset(r, c)

    val MYSTERY_BLOCK_1X1 = BlockShape(
        id = "MYSTERY_1",
        name = "?",
        cells = listOf(o(0, 0)),
        colorId = GameThemePalette.MYSTERY_COLOR_ID,
        tier = ShapeDifficulty.EASY,
        isMystery = true
    )

    val ALL: List<BlockShape> = listOf(
        // EASY: 1x1, 2x1 Dominoes, 3x1 Triominoes, L3 corners
        BlockShape("ONE", "1x1", listOf(o(0, 0)), colorId = 8, tier = ShapeDifficulty.EASY),
        BlockShape("D2_H", "2x1", listOf(o(0, 0), o(0, 1)), colorId = 8, tier = ShapeDifficulty.EASY),
        BlockShape("D2_V", "2x1", listOf(o(0, 0), o(1, 0)), colorId = 8, tier = ShapeDifficulty.EASY),
        BlockShape("T3_H", "3x1", listOf(o(0, 0), o(0, 1), o(0, 2)), colorId = 9, tier = ShapeDifficulty.EASY),
        BlockShape("T3_V", "3x1", listOf(o(0, 0), o(1, 0), o(2, 0)), colorId = 9, tier = ShapeDifficulty.EASY),
        BlockShape("TL_0", "L3", listOf(o(0, 0), o(1, 0), o(1, 1)), colorId = 10, tier = ShapeDifficulty.EASY),
        BlockShape("TL_90", "L3", listOf(o(0, 0), o(0, 1), o(1, 0)), colorId = 10, tier = ShapeDifficulty.EASY),
        BlockShape("TL_180", "L3", listOf(o(0, 0), o(0, 1), o(1, 1)), colorId = 10, tier = ShapeDifficulty.EASY),
        BlockShape("TL_270", "L3", listOf(o(0, 1), o(1, 0), o(1, 1)), colorId = 10, tier = ShapeDifficulty.EASY),

        // MEDIUM: O, I, S, Z
        BlockShape("O", "O", listOf(o(0, 0), o(0, 1), o(1, 0), o(1, 1)), colorId = 2, tier = ShapeDifficulty.MEDIUM),
        BlockShape("I_H", "I", listOf(o(0, 0), o(0, 1), o(0, 2), o(0, 3)), colorId = 1, tier = ShapeDifficulty.MEDIUM),
        BlockShape("I_V", "I", listOf(o(0, 0), o(1, 0), o(2, 0), o(3, 0)), colorId = 1, tier = ShapeDifficulty.MEDIUM),
        BlockShape("S_H", "S", listOf(o(0, 1), o(0, 2), o(1, 0), o(1, 1)), colorId = 4, tier = ShapeDifficulty.MEDIUM),
        BlockShape("S_V", "S", listOf(o(0, 0), o(1, 0), o(1, 1), o(2, 1)), colorId = 4, tier = ShapeDifficulty.MEDIUM),
        BlockShape("Z_H", "Z", listOf(o(0, 0), o(0, 1), o(1, 1), o(1, 2)), colorId = 5, tier = ShapeDifficulty.MEDIUM),
        BlockShape("Z_V", "Z", listOf(o(0, 1), o(1, 0), o(1, 1), o(2, 0)), colorId = 5, tier = ShapeDifficulty.MEDIUM),

        // HARD: T, J, L, 5x1 bars, Big L (3x3 corner), 3x3 square
        BlockShape("T_U", "T", listOf(o(0, 1), o(1, 0), o(1, 1), o(1, 2)), colorId = 3, tier = ShapeDifficulty.HARD),
        BlockShape("T_D", "T", listOf(o(0, 0), o(0, 1), o(0, 2), o(1, 1)), colorId = 3, tier = ShapeDifficulty.HARD),
        BlockShape("T_R", "T", listOf(o(0, 0), o(1, 0), o(1, 1), o(2, 0)), colorId = 3, tier = ShapeDifficulty.HARD),
        BlockShape("T_L", "T", listOf(o(0, 1), o(1, 0), o(1, 1), o(2, 1)), colorId = 3, tier = ShapeDifficulty.HARD),
        BlockShape("J_0", "J", listOf(o(0, 0), o(1, 0), o(1, 1), o(1, 2)), colorId = 6, tier = ShapeDifficulty.HARD),
        BlockShape("J_90", "J", listOf(o(0, 0), o(0, 1), o(1, 0), o(2, 0)), colorId = 6, tier = ShapeDifficulty.HARD),
        BlockShape("L_0", "L", listOf(o(0, 2), o(1, 0), o(1, 1), o(1, 2)), colorId = 7, tier = ShapeDifficulty.HARD),
        BlockShape("L_90", "L", listOf(o(0, 0), o(1, 0), o(2, 0), o(2, 1)), colorId = 7, tier = ShapeDifficulty.HARD),
        BlockShape("I5_H", "5x1", listOf(o(0, 0), o(0, 1), o(0, 2), o(0, 3), o(0, 4)), colorId = 1, tier = ShapeDifficulty.HARD),
        BlockShape("I5_V", "5x1", listOf(o(0, 0), o(1, 0), o(2, 0), o(3, 0), o(4, 0)), colorId = 1, tier = ShapeDifficulty.HARD),
        BlockShape(
            "BIG_L_0",
            "BigL",
            listOf(o(0, 0), o(1, 0), o(2, 0), o(2, 1), o(2, 2)),
            colorId = 7,
            tier = ShapeDifficulty.HARD
        ),
        BlockShape(
            "BIG_L_90",
            "BigL",
            listOf(o(0, 0), o(0, 1), o(0, 2), o(1, 0), o(2, 0)),
            colorId = 6,
            tier = ShapeDifficulty.HARD
        ),
        BlockShape(
            "SQ_3X3",
            "3x3",
            listOf(
                o(0, 0), o(0, 1), o(0, 2),
                o(1, 0), o(1, 1), o(1, 2),
                o(2, 0), o(2, 1), o(2, 2)
            ),
            colorId = 2,
            tier = ShapeDifficulty.HARD
        )
    )

    /**
     * Returns dynamic spawn weight for [shape] at the player's current [score].
     * Exposed as public for pure-Kotlin unit testing.
     */
    fun weightForShape(shape: BlockShape, score: Int): Int {
        val difficulty = (score.coerceAtLeast(0) / 8000f).coerceIn(0f, 1f)
        val raw = when (shape.tier) {
            ShapeDifficulty.EASY -> 24f - 14f * difficulty      // 24 -> 10
            ShapeDifficulty.MEDIUM -> 10f + 6f * difficulty     // 10 -> 16
            ShapeDifficulty.HARD -> {
                if (shape.id == "SQ_3X3" || shape.id.startsWith("BIG_L") || shape.id.startsWith("I5")) {
                    1f + 13f * difficulty                       // 1 -> 14
                } else {
                    4f + 12f * difficulty                       // 4 -> 16
                }
            }
        }
        return raw.roundToInt().coerceAtLeast(1)
    }

    /**
     * Computes average weight ratio for unit tests and telemetry verification.
     */
    fun hardShareProbability(score: Int): Float {
        val total = ALL.sumOf { weightForShape(it, score) }.toFloat()
        val hard = ALL.filter { it.tier == ShapeDifficulty.HARD }
            .sumOf { weightForShape(it, score) }
            .toFloat()
        return hard / total
    }

    fun pickWeighted(score: Int, random: Random = Random.Default): BlockShape {
        val weights = ALL.map { weightForShape(it, score) }
        val total = weights.sum()
        var roll = random.nextInt(total)
        for (i in ALL.indices) {
            roll -= weights[i]
            if (roll < 0) return ALL[i]
        }
        return ALL.first()
    }

    /**
     * Generates a fresh tray of 3 shapes using adaptive difficulty weighting.
     * Each slot has a 10% chance to become a golden "?" Mystery Block.
     * Guarantees at least one shape fits on [grid] when any shape in the catalog can fit.
     */
    fun generateTray(
        grid: BlockGrid,
        score: Int,
        nextIdProvider: () -> Long,
        random: Random = Random.Default,
        allowMystery: Boolean = true
    ): List<TrayBlock> {
        val candidates = MutableList(3) {
            if (allowMystery && random.nextFloat() < MYSTERY_SPAWN_CHANCE) {
                MYSTERY_BLOCK_1X1
            } else {
                pickWeighted(score, random)
            }
        }

        val anyFits = candidates.any { grid.canFitAnywhere(it) }
        if (!anyFits) {
            val fittingShapes = ALL.filter { grid.canFitAnywhere(it) }
            if (fittingShapes.isNotEmpty()) {
                candidates[random.nextInt(candidates.size)] = fittingShapes.random(random)
            }
        }

        return candidates.map { shape ->
            TrayBlock(instanceId = nextIdProvider(), shape = shape)
        }
    }
}
