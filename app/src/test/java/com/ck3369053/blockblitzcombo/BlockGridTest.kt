package com.ck3369053.blockblitzcombo

import com.ck3369053.blockblitzcombo.game.BlockGrid
import com.ck3369053.blockblitzcombo.game.BlockShape
import com.ck3369053.blockblitzcombo.game.BlockShapes
import com.ck3369053.blockblitzcombo.game.GridOffset
import com.ck3369053.blockblitzcombo.game.PlayerRank
import com.ck3369053.blockblitzcombo.game.ScoringState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BlockGridTest {

    @Test
    fun plainPlacementWithoutLineClear_scoresZero() {
        val empty = BlockGrid.empty()
        val square = BlockShapes.ALL.first { it.id == "O" }

        // Edge/corner drop WITHOUT clearing a line MUST still score 0
        val cornerResult = empty.place(square, anchorRow = 0, anchorCol = 0)
        assertNotNull(cornerResult)
        assertEquals(0, cornerResult!!.linesCleared)
        assertEquals(0, cornerResult.placementPoints)
        assertEquals(0, cornerResult.precisionBonus)
        assertEquals(0, cornerResult.totalPoints)

        // Center drop WITHOUT clearing a line scores 0
        val centerResult = empty.place(square, anchorRow = 3, anchorCol = 3)
        assertNotNull(centerResult)
        assertEquals(0, centerResult!!.totalPoints)
    }

    @Test
    fun singleLineClear_scores100PlusPrecisionOnEdge() {
        val grid = BlockGrid.fromRows(
            listOf(
                "######..",
                "........",
                "........",
                "........",
                "........",
                "........",
                "........",
                "........"
            )
        )
        val dominoH = BlockShape("D2_H", "2x1", listOf(GridOffset(0, 0), GridOffset(0, 1)), 8)
        val result = grid.place(dominoH, anchorRow = 0, anchorCol = 6)
        assertNotNull(result)
        result!!
        assertEquals(1, result.linesCleared)
        assertEquals(0, result.placementPoints)
        assertEquals(100, result.lineClearPoints)
        assertEquals(50, result.precisionBonus) // row 0 edge + col 7 corner
        assertEquals(150, result.totalPoints)
        assertTrue(result.newGrid.isEmpty())
    }

    @Test
    fun multiLineClears_awardExactBonuses() {
        assertEquals(100, BlockGrid.lineClearBaseScore(1))
        assertEquals(300, BlockGrid.lineClearBaseScore(2))
        assertEquals(600, BlockGrid.lineClearBaseScore(3))
        assertEquals(1000, BlockGrid.lineClearBaseScore(4))
        assertEquals(1000, BlockGrid.lineClearBaseScore(5))

        // Triple clear: row 3 + col 3 + col 4 (strictly interior -> no precision bonus)
        val grid = BlockGrid.fromRows(
            listOf(
                "...##...",
                "...##...",
                "...##...",
                "###..###",
                "...##...",
                "...##...",
                "...##...",
                "...##..."
            )
        )
        val dominoH = BlockShape("D2_H", "2x1", listOf(GridOffset(0, 0), GridOffset(0, 1)), 8)
        val result = grid.place(dominoH, anchorRow = 3, anchorCol = 3)
        assertNotNull(result)
        result!!
        assertEquals(3, result.linesCleared)
        assertEquals(600, result.lineClearPoints)
        assertEquals(0, result.precisionBonus)
        assertEquals(600, result.totalPoints)
        assertTrue(result.newGrid.isEmpty())
    }

    @Test
    fun comboStreak_andStreakBonus_onlyApplyOnLineClears() {
        val row0Ready = BlockGrid.fromRows(
            listOf(
                "#######.",
                "........",
                "........",
                "........",
                "........",
                "........",
                "........",
                "........"
            )
        )
        val single = BlockShape("ONE", "1x1", listOf(GridOffset(0, 0)), 1)

        // 1st consecutive clear -> combo 1x -> 100 + 50 precision = 150
        val r1 = row0Ready.place(single, 0, 7, ScoringState())!!
        assertEquals(1, r1.nextScoringState.consecutiveClearMoves)
        assertEquals(1.0f, r1.appliedComboMultiplier, 0.001f)
        assertEquals(150, r1.totalPoints)

        // 2nd consecutive clear -> combo 1.5x -> (100 * 1.5) + 50 = 200
        val r2 = row0Ready.place(single, 0, 7, r1.nextScoringState)!!
        assertEquals(2, r2.nextScoringState.consecutiveClearMoves)
        assertEquals(1.5f, r2.appliedComboMultiplier, 0.001f)
        assertEquals(200, r2.totalPoints)

        // 3rd consecutive clear -> combo 2x AND activates 1.5x streak buff for next 2 moves
        val r3 = row0Ready.place(single, 0, 7, r2.nextScoringState)!!
        assertEquals(3, r3.nextScoringState.consecutiveClearMoves)
        assertEquals(2.0f, r3.appliedComboMultiplier, 0.001f)
        assertEquals(250, r3.totalPoints)
        assertTrue(r3.triggeredNewStreakBuff)
        assertEquals(2, r3.nextScoringState.streakBonusMovesLeft)

        // Non-clearing move scores 0 even while streak buff is active, and resets consecutive clears
        val rMiss = BlockGrid.empty().place(single, 3, 3, r3.nextScoringState)!!
        assertEquals(0, rMiss.nextScoringState.consecutiveClearMoves)
        assertEquals(1, rMiss.nextScoringState.streakBonusMovesLeft)
        assertFalse(rMiss.appliedStreakBonus)
        assertEquals(0, rMiss.totalPoints)
    }

    @Test
    fun adaptiveDifficulty_increasesHardShapeProbabilityWithScore() {
        val earlyHardShare = BlockShapes.hardShareProbability(0)
        val midHardShare = BlockShapes.hardShareProbability(4000)
        val lateHardShare = BlockShapes.hardShareProbability(10000)

        assertTrue(midHardShare > earlyHardShare)
        assertTrue(lateHardShare > midHardShare)

        val sq3x3 = BlockShapes.ALL.first { it.id == "SQ_3X3" }
        assertTrue(BlockShapes.weightForShape(sq3x3, 9000) > BlockShapes.weightForShape(sq3x3, 0))
    }

    @Test
    fun powerUps_bombRainbowAndClearBottomTwoWork() {
        val fullGrid = BlockGrid.fromRows(List(8) { "########" })

        val bombRes = fullGrid.applyBomb(3, 3)
        assertEquals(64 - 9, bombRes.newGrid.occupiedCount())

        val bottomRes = fullGrid.clearBottomTwoRows()
        assertEquals(64 - 16, bottomRes.newGrid.occupiedCount())
        assertEquals(listOf(6, 7), bottomRes.clearedRows)

        val almostFull = BlockGrid.fromRows(
            listOf(
                "#######.",
                "........",
                "........",
                "........",
                "........",
                "........",
                "........",
                "........"
            )
        )
        val rainbowRes = almostFull.applyRainbow(0, 7)
        assertTrue(rainbowRes.newGrid.isEmpty())
        assertEquals(listOf(0), rainbowRes.clearedRows)
    }

    @Test
    fun invalidPlacementAndGameOverDetection() {
        val checkerboard = BlockGrid.fromRows(
            (0 until BlockGrid.SIZE).map { r ->
                (0 until BlockGrid.SIZE).joinToString("") { c ->
                    if ((r + c) % 2 == 0) "#" else "."
                }
            }
        )
        val dominoH = BlockShapes.ALL.first { it.id == "D2_H" }
        val square = BlockShapes.ALL.first { it.id == "O" }

        assertNull(checkerboard.place(square, 0, 0))
        assertTrue(checkerboard.isGameOver(listOf(dominoH, square)))

        val roomGrid = BlockGrid.fromRows(
            listOf(
                "########",
                "########",
                "########",
                "########",
                "########",
                "########",
                "###..###",
                "########"
            )
        )
        assertFalse(roomGrid.isGameOver(listOf(square, dominoH)))
    }

    @Test
    fun rankProgression_matchesThresholds() {
        assertEquals(PlayerRank.ROOKIE, PlayerRank.forScore(0))
        assertEquals(PlayerRank.ROOKIE, PlayerRank.forScore(999))
        assertEquals(PlayerRank.PRO, PlayerRank.forScore(1000))
        assertEquals(PlayerRank.EXPERT, PlayerRank.forScore(2500))
        assertEquals(PlayerRank.MASTER, PlayerRank.forScore(5000))
        assertEquals(PlayerRank.LEGEND, PlayerRank.forScore(10000))
        assertEquals(0.5f, PlayerRank.ROOKIE.progressInRank(500), 0.001f)
        assertEquals(1.0f, PlayerRank.LEGEND.progressInRank(25000), 0.001f)
    }
}
