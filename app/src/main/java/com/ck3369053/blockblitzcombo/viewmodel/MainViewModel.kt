package com.ck3369053.blockblitzcombo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ck3369053.blockblitzcombo.audio.FeedbackManager
import com.ck3369053.blockblitzcombo.data.AppPreferences
import com.ck3369053.blockblitzcombo.data.PreferencesRepository
import com.ck3369053.blockblitzcombo.game.DailyMissionCatalog
import com.ck3369053.blockblitzcombo.game.DailyMissionDefinition
import com.ck3369053.blockblitzcombo.game.PowerUpType
import com.ck3369053.blockblitzcombo.ui.theme.BlockThemeId
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * App-wide state for Main Menu, Daily Mission, Themes, Settings, and Privacy Policy.
 */
class MainViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val feedbackManager: FeedbackManager
) : ViewModel() {

    val preferences: StateFlow<AppPreferences> =
        preferencesRepository.preferencesFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AppPreferences()
        )

    val todayMission: DailyMissionDefinition
        get() = DailyMissionCatalog.missionForDate()

    init {
        viewModelScope.launch {
            preferencesRepository.recordDailyCheckIn()
        }
        viewModelScope.launch {
            preferencesRepository.preferencesFlow.collect { prefs ->
                feedbackManager.soundEnabled = prefs.soundEnabled
                feedbackManager.vibrationEnabled = prefs.vibrationEnabled
            }
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setSoundEnabled(enabled) }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setVibrationEnabled(enabled) }
    }

    fun setPrivacyPolicyUrl(url: String) {
        viewModelScope.launch { preferencesRepository.setPrivacyPolicyUrl(url) }
    }

    fun selectTheme(themeId: BlockThemeId) {
        viewModelScope.launch {
            preferencesRepository.setActiveTheme(themeId)
            feedbackManager.onPickup()
        }
    }

    fun claimDailyMission(multiplier: Int = 1) {
        viewModelScope.launch {
            preferencesRepository.claimDailyMissionReward(multiplier)
            feedbackManager.onCelebration()
        }
    }

    fun grantPowerUp(type: PowerUpType) {
        viewModelScope.launch {
            preferencesRepository.addPowerUp(type, 1)
            feedbackManager.onMystery()
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            preferencesRepository.resetGameProgress()
        }
    }

    class Factory(
        private val preferencesRepository: PreferencesRepository,
        private val feedbackManager: FeedbackManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(preferencesRepository, feedbackManager) as T
        }
    }
}
