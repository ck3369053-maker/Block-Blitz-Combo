package com.ck3369053.blockblitzcombo.game

import java.util.Calendar
import kotlin.math.abs

enum class DailyMissionType {
    CLEAR_3_LINES_ONE_MOVE,
    REACH_2000_SCORE,
    PLAY_3_GAMES,
    CLEAR_10_LINES,
    HIT_3X_COMBO,
    EARN_5_PRECISION
}

data class DailyMissionDefinition(
    val type: DailyMissionType,
    val title: String,
    val target: Int,
    val coinReward: Int = 100,
    val powerUpReward: PowerUpType = PowerUpType.BOMB
)

object DailyMissionCatalog {
    val ALL: List<DailyMissionDefinition> = listOf(
        DailyMissionDefinition(
            type = DailyMissionType.CLEAR_3_LINES_ONE_MOVE,
            title = "Clear 3 lines in one move",
            target = 1,
            coinReward = 100,
            powerUpReward = PowerUpType.BOMB
        ),
        DailyMissionDefinition(
            type = DailyMissionType.REACH_2000_SCORE,
            title = "Reach 2,000 score in a game",
            target = 2000,
            coinReward = 100,
            powerUpReward = PowerUpType.RAINBOW
        ),
        DailyMissionDefinition(
            type = DailyMissionType.PLAY_3_GAMES,
            title = "Play 3 games today",
            target = 3,
            coinReward = 100,
            powerUpReward = PowerUpType.CLEAR_BOTTOM_TWO
        ),
        DailyMissionDefinition(
            type = DailyMissionType.CLEAR_10_LINES,
            title = "Clear 10 total lines today",
            target = 10,
            coinReward = 100,
            powerUpReward = PowerUpType.BOMB
        ),
        DailyMissionDefinition(
            type = DailyMissionType.HIT_3X_COMBO,
            title = "Reach a 3-clear combo streak",
            target = 3,
            coinReward = 100,
            powerUpReward = PowerUpType.RAINBOW
        ),
        DailyMissionDefinition(
            type = DailyMissionType.EARN_5_PRECISION,
            title = "Earn 5 Precision bonuses",
            target = 5,
            coinReward = 100,
            powerUpReward = PowerUpType.CLEAR_BOTTOM_TWO
        )
    )

    fun todayKey(): String {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        return "%04d-%02d-%02d".format(year, month, day)
    }

    fun yesterdayKey(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        return "%04d-%02d-%02d".format(year, month, day)
    }

    fun missionForDate(dateKey: String = todayKey()): DailyMissionDefinition {
        val index = abs(dateKey.hashCode()) % ALL.size
        return ALL[index]
    }
}
