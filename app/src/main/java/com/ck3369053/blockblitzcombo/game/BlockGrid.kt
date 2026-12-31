package com.ck3369053.blockblitzcombo.game

import com.ck3369053.blockblitzcombo.ui.theme.GameThemePalette
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Pure Kotlin immutable 8x8 Block Blitz puzzle grid with:
 * - Placement points: 10 per cell
 * - Line clears: 1 line = +100, 2 lines = +300, 3 lines = +600, 4+ lines = +1000
 * - Precision Bonus: +50 if any placed cell touches the board edge or corner
 * - Combo Streak: consecutive line-clearing moves scale multiplier x1 -> x1.5 -> x2 -> x3
 * - Streak Bonus: 3 consecutive clears trigger 1.5x multiplier for next 2 moves
 * - Power-ups: Bomb (3x3 clear), Rainbow (wild block), Clear Bottom 2 Rows
 */
class BlockGrid private constructor(
    private val cells: IntArray
) {
    companion object {
        const val SIZE = 8
        const val POINTS_PER_CELL = 10
        const val PRECISION_BONUS = 50
        const val POWERUP_CLEAR_CELL_POINTS = 15

        fun empty(): BlockGrid = BlockGrid(IntArray(SIZE * SIZE))

        fun fromRows(rows: List<String>, defaultColorId: Int = 1): BlockGrid {
            val arr = IntArray(SIZE * SIZE)
            rows.take(SIZE).forEachIndexed { r, rowStr ->
                rowStr.take(SIZE).forEachIndexed { c, ch ->
                    val digit = ch.digitToIntOrNull()
                    arr[r * SIZE + c] = when {
                        digit != null && digit > 0 -> digit
                        ch == '#' || ch == 'X' || ch == 'x' -> defaultColorId
                        else -> 0
                    }
                }
            }
            return BlockGrid(arr)
        }

        fun lineClearBaseScore(linesCleared: Int): Int = when {
            linesCleared <= 0 -> 0
            linesCleared == 1 -> 100
            linesCleared == 2 -> 300
            linesCleared == 3 -> 600
            else -> 1000
        }
    }

    fun get(row: Int, col: Int): Int {
        require(row in 0 until SIZE && col in 0 until SIZE) { "Out of bounds: ($row, $col)" }
        return cells[row * SIZE + col]
    }

    fun isOccupied(row: Int, col: Int): Boolean = get(row, col) != 0

    fun isEmpty(): Boolean = cells.all { it == 0 }

    fun occupiedCount(): Int = cells.count { it != 0 }

    fun occupiedRows(): List<Int> = (0 until SIZE).filter { r ->
        (0 until SIZE).any { c -> cells[r * SIZE + c] != 0 }
    }

    fun canPlace(shape: BlockShape, anchorRow: Int, anchorCol: Int): Boolean {
        return shape.cells.all { offset ->
            val r = anchorRow + offset.row
            val c = anchorCol + offset.col
            r in 0 until SIZE && c in 0 until SIZE && cells[r * SIZE + c] == 0
        }
    }

    fun canFitAnywhere(shape: BlockShape): Boolean {
        for (r in 0 until SIZE) {
            for (c in 0 until SIZE) {
                if (canPlace(shape, r, c)) return true
            }
        }
        return false
    }

    fun isGameOver(availableBlocks: List<BlockShape>): Boolean {
        if (availableBlocks.isEmpty()) return false
        return availableBlocks.none { canFitAnywhere(it) }
    }

    fun previewLineClears(
        shape: BlockShape,
        anchorRow: Int,
        anchorCol: Int
    ): Pair<List<Int>, List<Int>> {
        if (!canPlace(shape, anchorRow, anchorCol)) return emptyList<Int>() to emptyList()
        val copy = cells.copyOf()
        for (offset in shape.cells) {
            copy[(anchorRow + offset.row) * SIZE + (anchorCol + offset.col)] = shape.colorId
        }
        return findFullRows(copy) to findFullCols(copy)
    }

    fun place(
        shape: BlockShape,
        anchorRow: Int,
        anchorCol: Int,
        scoringState: ScoringState = ScoringState()
    ): PlacementResult? {
        if (!canPlace(shape, anchorRow, anchorCol)) return null

        val next = cells.copyOf()
        val placed = shape.cells.map { offset ->
            val r = anchorRow + offset.row
            val c = anchorCol + offset.col
            next[r * SIZE + c] = shape.colorId
            GridOffset(r, c)
        }

        // Precision Bonus: touching any outer edge or corner cell
        val touchesEdgeOrCorner = placed.any {
            it.row == 0 || it.row == SIZE - 1 || it.col == 0 || it.col == SIZE - 1
        }
        val precisionBonus = if (touchesEdgeOrCorner) PRECISION_BONUS else 0

        val fullRows = findFullRows(next)
        val fullCols = findFullCols(next)
        val clearedSet = LinkedHashSet<GridOffset>()
        for (r in fullRows) {
            for (c in 0 until SIZE) clearedSet.add(GridOffset(r, c))
        }
        for (c in fullCols) {
            for (r in 0 until SIZE) clearedSet.add(GridOffset(r, c))
        }
        for (pos in clearedSet) {
            next[pos.row * SIZE + pos.col] = 0
        }

        val linesCleared = fullRows.size + fullCols.size
        val placementPoints = 0
        val lineClearPoints = lineClearBaseScore(linesCleared)
        val effectivePrecision = if (linesCleared > 0) precisionBonus else 0

        // Apply active streak buff (1.5x for next 2 moves) only on line clears
        val hadStreakBuff = scoringState.streakBonusMovesLeft > 0
        val afterBuffDecrement = (scoringState.streakBonusMovesLeft - 1).coerceAtLeast(0)

        val nextConsecutive = if (linesCleared > 0) {
            scoringState.consecutiveClearMoves + 1
        } else {
            0
        }

        val nextScoringState = if (nextConsecutive == 3) {
            ScoringState(
                consecutiveClearMoves = nextConsecutive,
                streakBonusMovesLeft = maxOf(afterBuffDecrement, 2)
            )
        } else {
            ScoringState(
                consecutiveClearMoves = nextConsecutive,
                streakBonusMovesLeft = afterBuffDecrement
            )
        }

        val comboMultiplier = if (linesCleared > 0) nextScoringState.comboMultiplier else 1.0f
        val finalTotal = if (linesCleared > 0) {
            val withCombo = (lineClearPoints * comboMultiplier).roundToInt() + effectivePrecision
            if (hadStreakBuff) (withCombo * 1.5f).roundToInt() else withCombo
        } else {
            0
        }

        return PlacementResult(
            newGrid = BlockGrid(next),
            nextScoringState = nextScoringState,
            placedCells = placed,
            clearedRows = fullRows,
            clearedCols = fullCols,
            clearedCells = clearedSet,
            linesCleared = linesCleared,
            placementPoints = placementPoints,
            lineClearPoints = lineClearPoints,
            precisionBonus = effectivePrecision,
            appliedComboMultiplier = comboMultiplier,
            appliedStreakBonus = linesCleared > 0 && hadStreakBuff,
            triggeredNewStreakBuff = nextConsecutive == 3,
            totalPoints = finalTotal
        )
    }

    /**
     * Bomb power-up: Clears a 3x3 blast centered on ([centerRow], [centerCol]).
     */
    fun applyBomb(centerRow: Int, centerCol: Int): PowerUpResult {
        val next = cells.copyOf()
        val cleared = LinkedHashSet<GridOffset>()
        for (r in (centerRow - 1)..(centerRow + 1)) {
            for (c in (centerCol - 1)..(centerCol + 1)) {
                if (r in 0 until SIZE && c in 0 until SIZE) {
                    if (next[r * SIZE + c] != 0) {
                        cleared.add(GridOffset(r, c))
                        next[r * SIZE + c] = 0
                    } else {
                        cleared.add(GridOffset(r, c))
                    }
                }
            }
        }
        val removedBlocks = cleared.count { cells[it.row * SIZE + it.col] != 0 }
        return PowerUpResult(
            newGrid = BlockGrid(next),
            clearedCells = cleared,
            clearedRows = emptyList(),
            clearedCols = emptyList(),
            bonusPoints = removedBlocks * POWERUP_CLEAR_CELL_POINTS
        )
    }

    /**
     * Rainbow power-up: Wild block that fits anywhere (even replacing a cell) and clears any completed lines.
     */
    fun applyRainbow(targetRow: Int, targetCol: Int): PowerUpResult {
        val next = cells.copyOf()
        if (targetRow in 0 until SIZE && targetCol in 0 until SIZE) {
            next[targetRow * SIZE + targetCol] = GameThemePalette.RAINBOW_COLOR_ID
        }
        val fullRows = findFullRows(next)
        val fullCols = findFullCols(next)
        val cleared = LinkedHashSet<GridOffset>()
        for (r in fullRows) for (c in 0 until SIZE) cleared.add(GridOffset(r, c))
        for (c in fullCols) for (r in 0 until SIZE) cleared.add(GridOffset(r, c))
        for (pos in cleared) next[pos.row * SIZE + pos.col] = 0

        val lines = fullRows.size + fullCols.size
        return PowerUpResult(
            newGrid = BlockGrid(next),
            clearedCells = cleared,
            clearedRows = fullRows,
            clearedCols = fullCols,
            bonusPoints = POINTS_PER_CELL + lineClearBaseScore(lines)
        )
    }

    /**
     * Clear Bottom 2 Rows power-up & Revive rewarded ad mechanic.
     */
    fun clearBottomTwoRows(): PowerUpResult {
        val next = cells.copyOf()
        val cleared = LinkedHashSet<GridOffset>()
        val targetRows = listOf(SIZE - 2, SIZE - 1)
        for (r in targetRows) {
            for (c in 0 until SIZE) {
                cleared.add(GridOffset(r, c))
                next[r * SIZE + c] = 0
            }
        }
        val removedBlocks = cleared.count { cells[it.row * SIZE + it.col] != 0 }
        return PowerUpResult(
            newGrid = BlockGrid(next),
            clearedCells = cleared,
            clearedRows = targetRows,
            clearedCols = emptyList(),
            bonusPoints = removedBlocks * POWERUP_CLEAR_CELL_POINTS
        )
    }

    /**
     * Mystery block bonus: clears a random occupied row.
     */
    fun clearRandomOccupiedRow(random: Random = Random.Default): Pair<Int?, PowerUpResult> {
        val rows = occupiedRows()
        if (rows.isEmpty()) {
            return null to PowerUpResult(this, emptySet(), emptyList(), emptyList(), 0)
        }
        val pick = rows.random(random)
        val next = cells.copyOf()
        val cleared = LinkedHashSet<GridOffset>()
        for (c in 0 until SIZE) {
            cleared.add(GridOffset(pick, c))
            next[pick * SIZE + c] = 0
        }
        return pick to PowerUpResult(
            newGrid = BlockGrid(next),
            clearedCells = cleared,
            clearedRows = listOf(pick),
            clearedCols = emptyList(),
            bonusPoints = 100
        )
    }

    private fun findFullRows(arr: IntArray): List<Int> {
        val result = ArrayList<Int>(SIZE)
        for (r in 0 until SIZE) {
            var full = true
            for (c in 0 until SIZE) {
                if (arr[r * SIZE + c] == 0) {
                    full = false
                    break
                }
            }
            if (full) result.add(r)
        }
        return result
    }

    private fun findFullCols(arr: IntArray): List<Int> {
        val result = ArrayList<Int>(SIZE)
        for (c in 0 until SIZE) {
            var full = true
            for (r in 0 until SIZE) {
                if (arr[r * SIZE + c] == 0) {
                    full = false
                    break
                }
            }
            if (full) result.add(c)
        }
        return result
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is BlockGrid) return false
        return cells.contentEquals(other.cells)
    }

    override fun hashCode(): Int = cells.contentHashCode()
}
