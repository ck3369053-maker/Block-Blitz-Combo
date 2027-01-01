package com.ck3369053.blockblitzcombo.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ck3369053.blockblitzcombo.game.DailyMissionCatalog
import com.ck3369053.blockblitzcombo.game.PowerUpType
import com.ck3369053.blockblitzcombo.ui.theme.BlockThemeId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.blockBlitzDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "block_blitz_prefs"
)

data class AppPreferences(
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val highScore: Int = 0,
    val coins: Int = 0,
    val bombCount: Int = 1,
    val rainbowCount: Int = 1,
    val clearRowsCount: Int = 1,
    val activeTheme: BlockThemeId = BlockThemeId.MIDNIGHT,
    val unlockedThemes: Set<BlockThemeId> = setOf(BlockThemeId.MIDNIGHT),
    val privacyPolicyUrl: String = DEFAULT_PRIVACY_URL,
    val gameOversTotal: Int = 0,
    val dailyStreak: Int = 1,
    val lastActiveDate: String = "",
    val missionDate: String = "",
    val missionProgress: Int = 0,
    val missionClaimed: Boolean = false
) {
    fun powerUpCount(type: PowerUpType): Int = when (type) {
        PowerUpType.BOMB -> bombCount
        PowerUpType.RAINBOW -> rainbowCount
        PowerUpType.CLEAR_BOTTOM_TWO -> clearRowsCount
    }

    companion object {
        const val DEFAULT_PRIVACY_URL = "https://ck3369053-maker.github.io/Block-Blitz-Combo/privacy-policy.html"
    }
}

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val HIGH_SCORE = intPreferencesKey("endless_high_score")
        val COINS = intPreferencesKey("coins")
        val BOMB_COUNT = intPreferencesKey("powerup_bomb")
        val RAINBOW_COUNT = intPreferencesKey("powerup_rainbow")
        val CLEAR_ROWS_COUNT = intPreferencesKey("powerup_clear_rows")
        val ACTIVE_THEME = stringPreferencesKey("active_theme")
        val UNLOCKED_THEMES = stringSetPreferencesKey("unlocked_themes")
        val PRIVACY_POLICY_URL = stringPreferencesKey("privacy_policy_url")
        val GAME_OVERS_TOTAL = intPreferencesKey("game_overs_total")
        val DAILY_STREAK = intPreferencesKey("daily_streak")
        val LAST_ACTIVE_DATE = stringPreferencesKey("last_active_date")
        val MISSION_DATE = stringPreferencesKey("mission_date")
        val MISSION_PROGRESS = intPreferencesKey("mission_progress")
        val MISSION_CLAIMED = booleanPreferencesKey("mission_claimed")
    }

    val preferencesFlow: Flow<AppPreferences> = context.blockBlitzDataStore.data.map { prefs ->
        val today = DailyMissionCatalog.todayKey()
        val savedMissionDate = prefs[Keys.MISSION_DATE] ?: ""
        val isTodayMission = savedMissionDate == today

        val unlockedSet = (prefs[Keys.UNLOCKED_THEMES] ?: setOf(BlockThemeId.MIDNIGHT.storageKey))
            .map { BlockThemeId.fromKey(it) }
            .toSet() + BlockThemeId.MIDNIGHT

        val activeId = BlockThemeId.fromKey(prefs[Keys.ACTIVE_THEME] ?: BlockThemeId.MIDNIGHT.storageKey)
        val safeActive = if (activeId in unlockedSet) activeId else BlockThemeId.MIDNIGHT

        AppPreferences(
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            highScore = prefs[Keys.HIGH_SCORE] ?: 0,
            coins = prefs[Keys.COINS] ?: 0,
            bombCount = prefs[Keys.BOMB_COUNT] ?: 1,
            rainbowCount = prefs[Keys.RAINBOW_COUNT] ?: 1,
            clearRowsCount = prefs[Keys.CLEAR_ROWS_COUNT] ?: 1,
            activeTheme = safeActive,
            unlockedThemes = unlockedSet,
            privacyPolicyUrl = prefs[Keys.PRIVACY_POLICY_URL] ?: AppPreferences.DEFAULT_PRIVACY_URL,
            gameOversTotal = prefs[Keys.GAME_OVERS_TOTAL] ?: 0,
            dailyStreak = prefs[Keys.DAILY_STREAK] ?: 1,
            lastActiveDate = prefs[Keys.LAST_ACTIVE_DATE] ?: "",
            missionDate = if (isTodayMission) savedMissionDate else today,
            missionProgress = if (isTodayMission) (prefs[Keys.MISSION_PROGRESS] ?: 0) else 0,
            missionClaimed = if (isTodayMission) (prefs[Keys.MISSION_CLAIMED] ?: false) else false
        )
    }

    suspend fun recordDailyCheckIn() {
        val today = DailyMissionCatalog.todayKey()
        val yesterday = DailyMissionCatalog.yesterdayKey()
        context.blockBlitzDataStore.edit { prefs ->
            val last = prefs[Keys.LAST_ACTIVE_DATE] ?: ""
            if (last != today) {
                val prevStreak = prefs[Keys.DAILY_STREAK] ?: 0
                val nextStreak = if (last == yesterday) prevStreak + 1 else 1
                prefs[Keys.DAILY_STREAK] = nextStreak.coerceAtLeast(1)
                prefs[Keys.LAST_ACTIVE_DATE] = today
            }
            if (prefs[Keys.MISSION_DATE] != today) {
                prefs[Keys.MISSION_DATE] = today
                prefs[Keys.MISSION_PROGRESS] = 0
                prefs[Keys.MISSION_CLAIMED] = false
            }
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.blockBlitzDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.blockBlitzDataStore.edit { it[Keys.VIBRATION_ENABLED] = enabled }
    }

    suspend fun setPrivacyPolicyUrl(url: String) {
        context.blockBlitzDataStore.edit { prefs ->
            prefs[Keys.PRIVACY_POLICY_URL] = url.trim().ifBlank { AppPreferences.DEFAULT_PRIVACY_URL }
        }
    }

    suspend fun updateHighScore(score: Int) {
        context.blockBlitzDataStore.edit { prefs ->
            val current = prefs[Keys.HIGH_SCORE] ?: 0
            if (score > current) {
                prefs[Keys.HIGH_SCORE] = score
            }
        }
    }

    suspend fun incrementGameOvers(): Int {
        var newTotal = 0
        context.blockBlitzDataStore.edit { prefs ->
            newTotal = (prefs[Keys.GAME_OVERS_TOTAL] ?: 0) + 1
            prefs[Keys.GAME_OVERS_TOTAL] = newTotal
        }
        return newTotal
    }

    suspend fun addPowerUp(type: PowerUpType, amount: Int = 1) {
        context.blockBlitzDataStore.edit { prefs ->
            val key = powerUpKey(type)
            val current = prefs[key] ?: 1
            prefs[key] = (current + amount).coerceAtLeast(0)
        }
    }

    suspend fun consumePowerUp(type: PowerUpType): Boolean {
        var consumed = false
        context.blockBlitzDataStore.edit { prefs ->
            val key = powerUpKey(type)
            val current = prefs[key] ?: 1
            if (current > 0) {
                prefs[key] = current - 1
                consumed = true
            }
        }
        return consumed
    }

    suspend fun setActiveTheme(themeId: BlockThemeId) {
        context.blockBlitzDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_THEME] = themeId.storageKey
        }
    }

    suspend fun unlockNextLockedTheme(): BlockThemeId? {
        var newlyUnlocked: BlockThemeId? = null
        context.blockBlitzDataStore.edit { prefs ->
            val currentKeys = (prefs[Keys.UNLOCKED_THEMES]
                ?: setOf(BlockThemeId.MIDNIGHT.storageKey)).toMutableSet()
            currentKeys.add(BlockThemeId.MIDNIGHT.storageKey)
            val nextTheme = BlockThemeId.entries.firstOrNull { it.storageKey !in currentKeys }
            if (nextTheme != null) {
                currentKeys.add(nextTheme.storageKey)
                prefs[Keys.UNLOCKED_THEMES] = currentKeys
                newlyUnlocked = nextTheme
            }
        }
        return newlyUnlocked
    }

    suspend fun addMissionProgress(delta: Int, maxValue: Int) {
        if (delta <= 0) return
        val today = DailyMissionCatalog.todayKey()
        context.blockBlitzDataStore.edit { prefs ->
            if (prefs[Keys.MISSION_DATE] != today) {
                prefs[Keys.MISSION_DATE] = today
                prefs[Keys.MISSION_PROGRESS] = 0
                prefs[Keys.MISSION_CLAIMED] = false
            }
            if (prefs[Keys.MISSION_CLAIMED] == true) return@edit
            val current = prefs[Keys.MISSION_PROGRESS] ?: 0
            prefs[Keys.MISSION_PROGRESS] = (current + delta).coerceAtMost(maxValue)
        }
    }

    suspend fun setMissionProgressAtLeast(value: Int, maxValue: Int) {
        val today = DailyMissionCatalog.todayKey()
        context.blockBlitzDataStore.edit { prefs ->
            if (prefs[Keys.MISSION_DATE] != today) {
                prefs[Keys.MISSION_DATE] = today
                prefs[Keys.MISSION_PROGRESS] = 0
                prefs[Keys.MISSION_CLAIMED] = false
            }
            if (prefs[Keys.MISSION_CLAIMED] == true) return@edit
            val current = prefs[Keys.MISSION_PROGRESS] ?: 0
            if (value > current) {
                prefs[Keys.MISSION_PROGRESS] = value.coerceAtMost(maxValue)
            }
        }
    }

    suspend fun claimDailyMissionReward(multiplier: Int = 1) {
        val today = DailyMissionCatalog.todayKey()
        val mission = DailyMissionCatalog.missionForDate(today)
        context.blockBlitzDataStore.edit { prefs ->
            if (prefs[Keys.MISSION_DATE] == today && prefs[Keys.MISSION_CLAIMED] == true) {
                return@edit
            }
            val currentCoins = prefs[Keys.COINS] ?: 0
            prefs[Keys.COINS] = currentCoins + mission.coinReward * multiplier
            val pKey = powerUpKey(mission.powerUpReward)
            prefs[pKey] = (prefs[pKey] ?: 1) + multiplier
            prefs[Keys.MISSION_DATE] = today
            prefs[Keys.MISSION_CLAIMED] = true
        }
    }

    suspend fun resetGameProgress() {
        context.blockBlitzDataStore.edit { prefs ->
            prefs[Keys.HIGH_SCORE] = 0
            prefs[Keys.COINS] = 0
            prefs[Keys.BOMB_COUNT] = 1
            prefs[Keys.RAINBOW_COUNT] = 1
            prefs[Keys.CLEAR_ROWS_COUNT] = 1
            prefs[Keys.ACTIVE_THEME] = BlockThemeId.MIDNIGHT.storageKey
            prefs[Keys.UNLOCKED_THEMES] = setOf(BlockThemeId.MIDNIGHT.storageKey)
            prefs[Keys.GAME_OVERS_TOTAL] = 0
            prefs[Keys.DAILY_STREAK] = 1
            prefs[Keys.MISSION_PROGRESS] = 0
            prefs[Keys.MISSION_CLAIMED] = false
        }
    }

    private fun powerUpKey(type: PowerUpType): Preferences.Key<Int> = when (type) {
        PowerUpType.BOMB -> Keys.BOMB_COUNT
        PowerUpType.RAINBOW -> Keys.RAINBOW_COUNT
        PowerUpType.CLEAR_BOTTOM_TWO -> Keys.CLEAR_ROWS_COUNT
    }
}
