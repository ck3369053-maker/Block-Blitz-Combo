package com.ck3369053.blockblitzcombo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ck3369053.blockblitzcombo.audio.FeedbackManager
import com.ck3369053.blockblitzcombo.data.PreferencesRepository
import com.ck3369053.blockblitzcombo.game.BlockGrid
import com.ck3369053.blockblitzcombo.game.BlockShapes
import com.ck3369053.blockblitzcombo.game.DailyMissionCatalog
import com.ck3369053.blockblitzcombo.game.DailyMissionType
import com.ck3369053.blockblitzcombo.game.GridOffset
import com.ck3369053.blockblitzcombo.game.MysteryBonusType
import com.ck3369053.blockblitzcombo.game.PlayerRank
import com.ck3369053.blockblitzcombo.game.PowerUpType
import com.ck3369053.blockblitzcombo.game.ScoringState
import com.ck3369053.blockblitzcombo.game.TrayBlock
import com.ck3369053.blockblitzcombo.ui.theme.BlockThemeId
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

sealed interface GamePhase {
    data object Playing : GamePhase
    data object Paused : GamePhase
    data class GameOver(val shouldShowInterstitial: Boolean) : GamePhase
}

sealed interface MilestoneDialog {
    data class ThemeUnlocked(val themeId: BlockThemeId) : MilestoneDialog
    data class BonusPowerUp(val powerUpType: PowerUpType) : MilestoneDialog
}

data class ClearingCell(
    val offset: GridOffset,
    val colorId: Int,
    val token: Long,
    val style: ClearFxStyle = ClearFxStyle.LINE
)

enum class ClearFxStyle {
    LINE,
    BOMB_BLAST,
    MYSTERY_SPARKLE
}

data class ScorePopup(
    val id: Long,
    val anchorRow: Int,
    val anchorCol: Int,
    val text: String,
    val subText: String? = null,
    val badgeText: String? = null,
    val isGold: Boolean = false
)

data class GameUiState(
    val grid: BlockGrid = BlockGrid.empty(),
    val tray: List<TrayBlock> = emptyList(),
    val score: Int = 0,
    val highScore: Int = 0,
    val isNewBest: Boolean = false,
    val rank: PlayerRank = PlayerRank.ROOKIE,
    val scoringState: ScoringState = ScoringState(),
    val nextMilestoneScore: Int = 5000,
    val totalLinesCleared: Int = 0,
    val bestComboStreak: Int = 0,
    val precisionCount: Int = 0,
    val bombCount: Int = 1,
    val rainbowCount: Int = 1,
    val clearRowsCount: Int = 1,
    val activePowerUpMode: PowerUpType? = null,
    val phase: GamePhase = GamePhase.Playing,
    val clearingCells: List<ClearingCell> = emptyList(),
    val scorePopups: List<ScorePopup> = emptyList(),
    val statusBanner: String? = null,
    val statusBannerId: Long = 0L,
    val showConfetti: Boolean = false,
    val confettiToken: Long = 0L,
    val milestoneDialog: MilestoneDialog? = null,
    val statusMessage: String? = null,
    val hasRevivedThisGame: Boolean = false
) {
    fun powerUpCount(type: PowerUpType): Int = when (type) {
        PowerUpType.BOMB -> bombCount
        PowerUpType.RAINBOW -> rainbowCount
        PowerUpType.CLEAR_BOTTOM_TWO -> clearRowsCount
    }
}

class GameViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val feedbackManager: FeedbackManager
) : ViewModel() {

    private var instanceCounter = 1L
    private var popupCounter = 1L
    private var clearCounter = 1L
    private var bannerCounter = 1L
    private var confettiCounter = 1L

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    init {
        startNewGame()
        // Keep power-up counts synced with DataStore changes (e.g., ads/missions)
        viewModelScope.launch {
            preferencesRepository.preferencesFlow.collect { prefs ->
                _uiState.update { state ->
                    state.copy(
                        bombCount = prefs.bombCount,
                        rainbowCount = prefs.rainbowCount,
                        clearRowsCount = prefs.clearRowsCount,
                        highScore = maxOf(state.highScore, prefs.highScore)
                    )
                }
            }
        }
    }

    fun startNewGame() {
        viewModelScope.launch {
            preferencesRepository.recordDailyCheckIn()
            val prefs = preferencesRepository.preferencesFlow.first()
            val emptyGrid = BlockGrid.empty()
            val initialTray = BlockShapes.generateTray(
                grid = emptyGrid,
                score = 0,
                nextIdProvider = { instanceCounter++ }
            )
            _uiState.value = GameUiState(
                grid = emptyGrid,
                tray = initialTray,
                score = 0,
                highScore = prefs.highScore,
                isNewBest = false,
                rank = PlayerRank.ROOKIE,
                scoringState = ScoringState(),
                nextMilestoneScore = 5000,
                bombCount = prefs.bombCount,
                rainbowCount = prefs.rainbowCount,
                clearRowsCount = prefs.clearRowsCount,
                activePowerUpMode = null,
                phase = GamePhase.Playing,
                hasRevivedThisGame = false
            )
            trackDailyMission(DailyMissionType.PLAY_3_GAMES, delta = 1)
        }
    }

    fun togglePause() {
        _uiState.update { state ->
            when (state.phase) {
                GamePhase.Playing -> state.copy(phase = GamePhase.Paused, activePowerUpMode = null)
                GamePhase.Paused -> state.copy(phase = GamePhase.Playing)
                else -> state
            }
        }
    }

    fun resume() {
        _uiState.update { state ->
            if (state.phase == GamePhase.Paused) state.copy(phase = GamePhase.Playing) else state
        }
    }

    fun dismissMilestoneDialog() {
        _uiState.update { it.copy(milestoneDialog = null) }
    }

    fun equipUnlockedTheme(themeId: BlockThemeId) {
        viewModelScope.launch {
            preferencesRepository.setActiveTheme(themeId)
            _uiState.update {
                it.copy(
                    milestoneDialog = null,
                    statusMessage = "${themeId.displayName} theme equipped!"
                )
            }
        }
    }

    fun onBlockPickup() = feedbackManager.onPickup()
    fun onInvalidDrop() = feedbackManager.onInvalid()
    fun clearStatusMessage() = _uiState.update { it.copy(statusMessage = null) }
    fun showStatusMessage(msg: String) = _uiState.update { it.copy(statusMessage = msg) }

    fun togglePowerUpTargeting(type: PowerUpType) {
        val current = _uiState.value
        if (current.phase != GamePhase.Playing) return
        if (current.powerUpCount(type) <= 0) return

        when (type) {
            PowerUpType.CLEAR_BOTTOM_TWO -> executeClearBottomTwo()
            PowerUpType.BOMB, PowerUpType.RAINBOW -> {
                _uiState.update { state ->
                    val next = if (state.activePowerUpMode == type) null else type
                    state.copy(activePowerUpMode = next)
                }
            }
        }
    }

    fun cancelTargeting() {
        _uiState.update { it.copy(activePowerUpMode = null) }
    }

    fun onGridCellTapped(row: Int, col: Int) {
        val current = _uiState.value
        if (current.phase != GamePhase.Playing) return
        when (current.activePowerUpMode) {
            PowerUpType.BOMB -> executeBomb(row, col)
            PowerUpType.RAINBOW -> executeRainbow(row, col)
            else -> Unit
        }
    }

    fun grantPowerUpFromAd(type: PowerUpType) {
        viewModelScope.launch {
            preferencesRepository.addPowerUp(type, 1)
            feedbackManager.onMystery()
            _uiState.update { it.copy(statusMessage = "+1 ${type.label} unlocked!") }
        }
    }

    fun placeBlock(instanceId: Long, anchorRow: Int, anchorCol: Int): Boolean {
        val current = _uiState.value
        if (current.phase != GamePhase.Playing) return false
        val trayItem = current.tray.firstOrNull { it.instanceId == instanceId && !it.isPlaced }
            ?: return false

        val result = current.grid.place(
            shape = trayItem.shape,
            anchorRow = anchorRow,
            anchorCol = anchorCol,
            scoringState = current.scoringState
        ) ?: run {
            feedbackManager.onInvalid()
            return false
        }

        // Snapshot colors for clear FX
        val clearToken = clearCounter++
        val placedMap = result.placedCells.associateWith { trayItem.shape.colorId }
        val fxCells = ArrayList<ClearingCell>()
        result.clearedCells.forEach { pos ->
            val colorId = placedMap[pos] ?: current.grid.get(pos.row, pos.col)
            fxCells.add(ClearingCell(pos, colorId, clearToken, ClearFxStyle.LINE))
        }

        var workingGrid = result.newGrid
        var extraScore = 0
        var mysteryPopupNote: String? = null

        // Handle Mystery "?" Block bonus
        if (trayItem.shape.isMystery) {
            feedbackManager.onMystery()
            val roll = Random.nextInt(3)
            when (roll) {
                0 -> {
                    extraScore += 200
                    mysteryPopupNote = "MYSTERY! +200"
                }
                1 -> {
                    val gift = PowerUpType.entries.random()
                    viewModelScope.launch { preferencesRepository.addPowerUp(gift, 1) }
                    mysteryPopupNote = "MYSTERY! +1 ${gift.label.uppercase()}"
                }
                else -> {
                    val (rowCleared, clearRes) = workingGrid.clearRandomOccupiedRow()
                    if (rowCleared != null) {
                        workingGrid = clearRes.newGrid
                        extraScore += clearRes.bonusPoints
                        clearRes.clearedCells.forEach { pos ->
                            val cId = if (pos.row < BlockGrid.SIZE && pos.col < BlockGrid.SIZE) {
                                result.newGrid.get(pos.row, pos.col).takeIf { it > 0 } ?: 99
                            } else 99
                            fxCells.add(ClearingCell(pos, cId, clearToken, ClearFxStyle.MYSTERY_SPARKLE))
                        }
                        mysteryPopupNote = "MYSTERY! ROW ${rowCleared + 1}!"
                    } else {
                        extraScore += 200
                        mysteryPopupNote = "MYSTERY! +200"
                    }
                }
            }
            // Add golden sparkle on mystery placement cell
            result.placedCells.forEach { pos ->
                fxCells.add(ClearingCell(pos, 99, clearToken, ClearFxStyle.MYSTERY_SPARKLE))
            }
        }

        // Update tray (adaptive difficulty uses new total score)
        val totalGain = result.totalPoints + extraScore
        val newScore = current.score + totalGain
        val updatedTray = current.tray.map {
            if (it.instanceId == instanceId) it.copy(isPlaced = true) else it
        }
        val finalTray = if (updatedTray.all { it.isPlaced }) {
            BlockShapes.generateTray(
                grid = workingGrid,
                score = newScore,
                nextIdProvider = { instanceCounter++ }
            )
        } else {
            updatedTray
        }

        val newHighScore = maxOf(current.highScore, newScore)
        val newBestAchieved = newScore > current.highScore
        val newRank = PlayerRank.forScore(newScore)
        val newTotalLines = current.totalLinesCleared + result.linesCleared
        val newBestCombo = maxOf(current.bestComboStreak, result.nextScoringState.consecutiveClearMoves)
        val newPrecision = current.precisionCount + if (result.precisionBonus > 0) 1 else 0

        // Build rich floating popup labels ONLY when points are actually scored
        val badges = buildList {
            if (mysteryPopupNote != null) add(mysteryPopupNote)
            if (result.precisionBonus > 0) add("PRECISION! +50")
            if (result.linesCleared > 0 && result.appliedComboMultiplier > 1f) {
                val mult = formatMult(result.appliedComboMultiplier)
                add("COMBO ×$mult!")
            }
            if (result.triggeredNewStreakBuff || result.appliedStreakBonus) {
                add("STREAK!")
            }
        }

        val popupId = if (totalGain > 0 || mysteryPopupNote != null) popupCounter++ else null
        val popupRow = when {
            result.clearedRows.isNotEmpty() -> result.clearedRows.average().toInt()
            result.clearedCols.isNotEmpty() -> BlockGrid.SIZE / 2
            else -> (anchorRow + trayItem.shape.rows / 2)
        }.coerceIn(0, BlockGrid.SIZE - 1)
        val popupCol = when {
            result.clearedCols.isNotEmpty() -> result.clearedCols.average().toInt()
            result.clearedRows.isNotEmpty() -> BlockGrid.SIZE / 2
            else -> (anchorCol + trayItem.shape.cols / 2)
        }.coerceIn(0, BlockGrid.SIZE - 1)

        val popup = popupId?.let { id ->
            ScorePopup(
                id = id,
                anchorRow = popupRow,
                anchorCol = popupCol,
                text = if (totalGain > 0) "+$totalGain" else "",
                subText = badges.firstOrNull(),
                badgeText = badges.drop(1).joinToString(" · ").ifBlank { null },
                isGold = result.linesCleared >= 2 || badges.isNotEmpty()
            )
        }

        val bannerText = when {
            mysteryPopupNote != null -> mysteryPopupNote
            result.triggeredNewStreakBuff -> "STREAK! 1.5× NEXT 2 MOVES"
            result.linesCleared >= 4 -> "QUAD BLITZ +${result.lineClearPoints}!"
            result.linesCleared == 3 -> "TRIPLE +${result.lineClearPoints}!"
            result.linesCleared == 2 -> "DOUBLE +${result.lineClearPoints}!"
            result.appliedComboMultiplier > 1f && result.linesCleared > 0 ->
                "COMBO ×${formatMult(result.appliedComboMultiplier)}!"
            result.precisionBonus > 0 -> "PRECISION +50"
            else -> null
        }
        val nextBannerId = if (bannerText != null) bannerCounter++ else current.statusBannerId

        // Audio / Haptics
        when {
            result.linesCleared > 0 -> feedbackManager.onLineClear(result.linesCleared)
            !trayItem.shape.isMystery -> feedbackManager.onPlace()
        }

        // Update daily mission progress live
        trackDailyMissionProgress(
            newScore = newScore,
            linesClearedThisMove = result.linesCleared,
            consecutiveClears = result.nextScoringState.consecutiveClearMoves,
            earnedPrecision = result.precisionBonus > 0
        )

        if (totalGain > 0 && newBestAchieved) {
            viewModelScope.launch { preferencesRepository.updateHighScore(newScore) }
        }

        // Check Game Over (ONLY when no remaining block fits anywhere on the 8x8 grid)
        val remainingShapes = finalTray.filter { !it.isPlaced }.map { it.shape }
        val isGameOver = workingGrid.isGameOver(remainingShapes)

        // Check 5,000-point Milestone Celebration + Theme Unlock!
        val crossedMilestone = totalGain > 0 && newScore >= current.nextMilestoneScore
        val nextMilestone = if (crossedMilestone) {
            ((newScore / 5000) + 1) * 5000
        } else {
            current.nextMilestoneScore
        }

        _uiState.update { state ->
            state.copy(
                grid = workingGrid,
                tray = finalTray,
                score = newScore,
                highScore = newHighScore,
                isNewBest = state.isNewBest || (totalGain > 0 && newBestAchieved),
                rank = newRank,
                scoringState = result.nextScoringState,
                nextMilestoneScore = nextMilestone,
                totalLinesCleared = newTotalLines,
                bestComboStreak = newBestCombo,
                precisionCount = newPrecision,
                activePowerUpMode = null,
                clearingCells = state.clearingCells + fxCells,
                scorePopups = if (popup != null) state.scorePopups + popup else state.scorePopups,
                statusBanner = bannerText ?: state.statusBanner,
                statusBannerId = nextBannerId
            )
        }

        if (crossedMilestone) {
            triggerMilestoneCelebration()
        }

        if (isGameOver) {
            val achievedNewBest = _uiState.value.isNewBest
            if (achievedNewBest) {
                feedbackManager.onCelebration()
            } else {
                feedbackManager.onGameOver()
            }
            val cToken = if (achievedNewBest) confettiCounter++ else _uiState.value.confettiToken
            viewModelScope.launch {
                preferencesRepository.updateHighScore(newScore)
                val totalOver = preferencesRepository.incrementGameOvers()
                val shouldShowAd = totalOver % 3 == 0
                _uiState.update {
                    it.copy(
                        phase = GamePhase.GameOver(shouldShowInterstitial = shouldShowAd),
                        showConfetti = if (achievedNewBest) true else it.showConfetti,
                        confettiToken = cToken
                    )
                }
                if (achievedNewBest) {
                    delay(2800L)
                    _uiState.update { st ->
                        if (st.confettiToken == cToken) st.copy(showConfetti = false) else st
                    }
                }
            }
        }

        scheduleFxCleanup(clearToken, popupId, nextBannerId.takeIf { bannerText != null })
        return true
    }

    private fun executeBomb(centerRow: Int, centerCol: Int) {
        viewModelScope.launch {
            if (!preferencesRepository.consumePowerUp(PowerUpType.BOMB)) {
                _uiState.update { it.copy(activePowerUpMode = null) }
                return@launch
            }
            val current = _uiState.value
            val blast = current.grid.applyBomb(centerRow, centerCol)
            val clearToken = clearCounter++
            val fx = blast.clearedCells.map { pos ->
                val colorId = current.grid.get(pos.row, pos.col).takeIf { it > 0 } ?: 7
                ClearingCell(pos, colorId, clearToken, ClearFxStyle.BOMB_BLAST)
            }
            val popupId = popupCounter++
            val popup = ScorePopup(
                id = popupId,
                anchorRow = centerRow,
                anchorCol = centerCol,
                text = "BOOM!",
                subText = if (blast.bonusPoints > 0) "+${blast.bonusPoints}" else null,
                isGold = true
            )
            feedbackManager.onBomb()

            val newScore = current.score + blast.bonusPoints
            val updatedBest = maxOf(current.highScore, newScore)
            if (newScore > current.highScore) preferencesRepository.updateHighScore(newScore)

            _uiState.update { state ->
                state.copy(
                    grid = blast.newGrid,
                    score = newScore,
                    highScore = updatedBest,
                    rank = PlayerRank.forScore(newScore),
                    activePowerUpMode = null,
                    clearingCells = state.clearingCells + fx,
                    scorePopups = state.scorePopups + popup
                )
            }
            scheduleFxCleanup(clearToken, popupId, null)
        }
    }

    private fun executeRainbow(row: Int, col: Int) {
        viewModelScope.launch {
            if (!preferencesRepository.consumePowerUp(PowerUpType.RAINBOW)) {
                _uiState.update { it.copy(activePowerUpMode = null) }
                return@launch
            }
            val current = _uiState.value
            val res = current.grid.applyRainbow(row, col)
            val clearToken = clearCounter++
            val fx = res.clearedCells.map { pos ->
                ClearingCell(pos, 98, clearToken, ClearFxStyle.MYSTERY_SPARKLE)
            }
            val popupId = popupCounter++
            val popup = ScorePopup(
                id = popupId,
                anchorRow = row,
                anchorCol = col,
                text = "RAINBOW!",
                subText = "+${res.bonusPoints}",
                isGold = true
            )
            feedbackManager.onRainbow()

            val newScore = current.score + res.bonusPoints
            val updatedBest = maxOf(current.highScore, newScore)
            if (newScore > current.highScore) preferencesRepository.updateHighScore(newScore)

            _uiState.update { state ->
                state.copy(
                    grid = res.newGrid,
                    score = newScore,
                    highScore = updatedBest,
                    rank = PlayerRank.forScore(newScore),
                    totalLinesCleared = state.totalLinesCleared + res.clearedRows.size + res.clearedCols.size,
                    activePowerUpMode = null,
                    clearingCells = state.clearingCells + fx,
                    scorePopups = state.scorePopups + popup
                )
            }
            scheduleFxCleanup(clearToken, popupId, null)
        }
    }

    private fun executeClearBottomTwo() {
        viewModelScope.launch {
            if (!preferencesRepository.consumePowerUp(PowerUpType.CLEAR_BOTTOM_TWO)) return@launch
            val current = _uiState.value
            val res = current.grid.clearBottomTwoRows()
            val clearToken = clearCounter++
            val fx = res.clearedCells.map { pos ->
                val colorId = current.grid.get(pos.row, pos.col).takeIf { it > 0 } ?: 1
                ClearingCell(pos, colorId, clearToken, ClearFxStyle.BOMB_BLAST)
            }
            val popupId = popupCounter++
            val popup = ScorePopup(
                id = popupId,
                anchorRow = BlockGrid.SIZE - 2,
                anchorCol = 3,
                text = "CLEAR 2 ROWS!",
                subText = if (res.bonusPoints > 0) "+${res.bonusPoints}" else null,
                isGold = true
            )
            feedbackManager.onBomb()

            val newScore = current.score + res.bonusPoints
            val updatedBest = maxOf(current.highScore, newScore)
            if (newScore > current.highScore) preferencesRepository.updateHighScore(newScore)

            _uiState.update { state ->
                state.copy(
                    grid = res.newGrid,
                    score = newScore,
                    highScore = updatedBest,
                    rank = PlayerRank.forScore(newScore),
                    activePowerUpMode = null,
                    clearingCells = state.clearingCells + fx,
                    scorePopups = state.scorePopups + popup
                )
            }
            scheduleFxCleanup(clearToken, popupId, null)
        }
    }

    /**
     * Rewarded Ad callback: Shuffle current tray into fresh playable shapes.
     */
    fun shuffleCurrentTray() {
        feedbackManager.onShuffle()
        _uiState.update { state ->
            val fresh = BlockShapes.generateTray(
                grid = state.grid,
                score = state.score,
                nextIdProvider = { instanceCounter++ }
            )
            state.copy(
                tray = fresh,
                activePowerUpMode = null,
                statusMessage = "Tray shuffled!"
            )
        }
    }

    /**
     * Rewarded Ad callback on Game Over: Clears bottom 2 rows and resumes gameplay!
     */
    fun reviveClearBottomTwo() {
        val current = _uiState.value
        if (current.hasRevivedThisGame) return
        val res = current.grid.clearBottomTwoRows()
        val clearToken = clearCounter++
        val fx = res.clearedCells.map { pos ->
            val colorId = current.grid.get(pos.row, pos.col).takeIf { it > 0 } ?: 1
            ClearingCell(pos, colorId, clearToken, ClearFxStyle.BOMB_BLAST)
        }
        val remaining = current.tray.filter { !it.isPlaced }.map { it.shape }
        val refreshedTray = if (remaining.isEmpty() || res.newGrid.isGameOver(remaining)) {
            BlockShapes.generateTray(
                grid = res.newGrid,
                score = current.score,
                nextIdProvider = { instanceCounter++ }
            )
        } else {
            current.tray
        }
        feedbackManager.onCelebration()
        _uiState.update { state ->
            state.copy(
                grid = res.newGrid,
                tray = refreshedTray,
                phase = GamePhase.Playing,
                hasRevivedThisGame = true,
                clearingCells = state.clearingCells + fx,
                statusMessage = "Revived! Bottom 2 rows cleared!"
            )
        }
        scheduleFxCleanup(clearToken, null, null)
    }

    private fun triggerMilestoneCelebration() {
        feedbackManager.onCelebration()
        val cToken = confettiCounter++
        viewModelScope.launch {
            val unlockedTheme = preferencesRepository.unlockNextLockedTheme()
            val dialog = if (unlockedTheme != null) {
                MilestoneDialog.ThemeUnlocked(unlockedTheme)
            } else {
                preferencesRepository.addPowerUp(PowerUpType.BOMB, 1)
                MilestoneDialog.BonusPowerUp(PowerUpType.BOMB)
            }
            _uiState.update {
                it.copy(
                    showConfetti = true,
                    confettiToken = cToken,
                    milestoneDialog = dialog
                )
            }
            delay(2800L)
            _uiState.update { state ->
                if (state.confettiToken == cToken) state.copy(showConfetti = false) else state
            }
        }
    }

    private fun trackDailyMission(type: DailyMissionType, delta: Int) {
        val mission = DailyMissionCatalog.missionForDate()
        if (mission.type == type) {
            viewModelScope.launch {
                preferencesRepository.addMissionProgress(delta, mission.target)
            }
        }
    }

    private fun trackDailyMissionProgress(
        newScore: Int,
        linesClearedThisMove: Int,
        consecutiveClears: Int,
        earnedPrecision: Boolean
    ) {
        val mission = DailyMissionCatalog.missionForDate()
        viewModelScope.launch {
            when (mission.type) {
                DailyMissionType.CLEAR_3_LINES_ONE_MOVE ->
                    if (linesClearedThisMove >= 3) preferencesRepository.addMissionProgress(1, mission.target)
                DailyMissionType.REACH_2000_SCORE ->
                    preferencesRepository.setMissionProgressAtLeast(newScore, mission.target)
                DailyMissionType.CLEAR_10_LINES ->
                    if (linesClearedThisMove > 0) preferencesRepository.addMissionProgress(linesClearedThisMove, mission.target)
                DailyMissionType.HIT_3X_COMBO ->
                    preferencesRepository.setMissionProgressAtLeast(consecutiveClears, mission.target)
                DailyMissionType.EARN_5_PRECISION ->
                    if (earnedPrecision) preferencesRepository.addMissionProgress(1, mission.target)
                DailyMissionType.PLAY_3_GAMES -> Unit
            }
        }
    }

    private fun scheduleFxCleanup(clearToken: Long, popupId: Long?, bannerId: Long?) {
        viewModelScope.launch {
            delay(460L)
            _uiState.update { state ->
                state.copy(clearingCells = state.clearingCells.filterNot { it.token == clearToken })
            }
        }
        if (popupId != null) {
            viewModelScope.launch {
                delay(920L)
                _uiState.update { state ->
                    state.copy(scorePopups = state.scorePopups.filterNot { it.id == popupId })
                }
            }
        }
        if (bannerId != null) {
            viewModelScope.launch {
                delay(1250L)
                _uiState.update { state ->
                    if (state.statusBannerId == bannerId) state.copy(statusBanner = null) else state
                }
            }
        }
    }

    private fun formatMult(m: Float): String =
        if (m % 1f == 0f) m.toInt().toString() else m.toString()

    class Factory(
        private val preferencesRepository: PreferencesRepository,
        private val feedbackManager: FeedbackManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GameViewModel(preferencesRepository, feedbackManager) as T
        }
    }
}
