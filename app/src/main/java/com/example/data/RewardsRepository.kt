package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.game.Badge
import com.example.game.BadgeStats
import com.example.game.Rank
import com.example.game.RewardLine
import com.example.game.Rewards
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** XP, today's progress toward the daily goal, best combo and unlocked badges. */
data class RewardsState(
    val totalXp: Int = 0,
    val xpToday: Int = 0,
    val bestCombo: Int = 0,
    val badges: Set<Badge> = emptySet()
) {
    val rank: Rank get() = Rewards.rankFor(totalXp)
    val nextRank: Rank? get() = Rewards.nextRank(rank)
    val rankProgress: Float get() = Rewards.rankProgress(totalXp)
    val dailyGoalProgress: Float get() = (xpToday.toFloat() / Rewards.DAILY_GOAL_XP).coerceIn(0f, 1f)
}

/** Everything the result screen shows about the points from one clear. */
data class RewardOutcome(
    val lines: List<RewardLine>,
    val xpBefore: Int,
    val xpAfter: Int,
    val rankBefore: Rank,
    val rankAfter: Rank,
    val xpTodayBefore: Int,
    val xpTodayAfter: Int,
    val combo: Int,
    val newBadges: List<Badge>
) {
    val total: Int get() = lines.sumOf { it.points }
    val rankedUp: Boolean get() = rankAfter.number > rankBefore.number
    val dailyGoalJustMet: Boolean
        get() = xpTodayBefore < Rewards.DAILY_GOAL_XP && xpTodayAfter >= Rewards.DAILY_GOAL_XP
}

class RewardsRepository(private val prefs: SharedPreferences) {

    constructor(context: Context) : this(
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    )

    private val _state = MutableStateFlow(read(DailyRepository.currentEpochDay()))
    val state: StateFlow<RewardsState> = _state.asStateFlow()

    /** Re-reads stored values so today's goal resets after midnight. */
    fun refresh(today: Long) {
        _state.value = read(today)
    }

    /**
     * Adds the points for one clear and works out what it unlocked.
     * [statsAfter] builds badge stats from the new XP total and best combo.
     */
    fun award(
        lines: List<RewardLine>,
        today: Long,
        combo: Int,
        statsAfter: (totalXp: Int, bestCombo: Int) -> BadgeStats
    ): RewardOutcome {
        val before = read(today)
        val gained = lines.sumOf { it.points }
        val xpAfter = before.totalXp + gained
        val todayAfter = before.xpToday + gained
        val bestCombo = maxOf(before.bestCombo, combo)
        val earned = Rewards.earnedBadges(statsAfter(xpAfter, bestCombo))
        val newBadges = Badge.entries.filter { it in earned && it !in before.badges }
        val badges = before.badges + earned

        prefs.edit()
            .putInt(KEY_TOTAL_XP, xpAfter)
            .putLong(KEY_XP_DAY, today)
            .putInt(KEY_XP_TODAY, todayAfter)
            .putInt(KEY_BEST_COMBO, bestCombo)
            .putStringSet(KEY_BADGES, badges.map { it.name }.toMutableSet())
            .apply()
        _state.value = RewardsState(xpAfter, todayAfter, bestCombo, badges)

        return RewardOutcome(
            lines = lines,
            xpBefore = before.totalXp,
            xpAfter = xpAfter,
            rankBefore = Rewards.rankFor(before.totalXp),
            rankAfter = Rewards.rankFor(xpAfter),
            xpTodayBefore = before.xpToday,
            xpTodayAfter = todayAfter,
            combo = combo,
            newBadges = newBadges
        )
    }

    fun reset() {
        prefs.edit().clear().apply()
        _state.value = RewardsState()
    }

    private fun read(today: Long): RewardsState {
        val storedDay = prefs.getLong(KEY_XP_DAY, Long.MIN_VALUE)
        val xpToday = if (storedDay == today) prefs.getInt(KEY_XP_TODAY, 0) else 0
        val badgeNames = prefs.getStringSet(KEY_BADGES, mutableSetOf()).orEmpty()
        return RewardsState(
            totalXp = prefs.getInt(KEY_TOTAL_XP, 0),
            xpToday = xpToday,
            bestCombo = prefs.getInt(KEY_BEST_COMBO, 0),
            badges = Badge.entries.filter { it.name in badgeNames }.toSet()
        )
    }

    private companion object {
        const val PREFS_NAME = "lumen_rewards"
        const val KEY_TOTAL_XP = "total_xp"
        const val KEY_XP_DAY = "xp_day"
        const val KEY_XP_TODAY = "xp_today"
        const val KEY_BEST_COMBO = "best_combo"
        const val KEY_BADGES = "badges"
    }
}
