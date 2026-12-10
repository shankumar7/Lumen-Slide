package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.game.Badge
import com.example.game.BadgeStats
import com.example.game.ClearFacts
import com.example.game.QuestKind
import com.example.game.QuestSpec
import com.example.game.Quests
import com.example.game.Rank
import com.example.game.RewardLine
import com.example.game.Rewards
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** One of today's quests and how far the player has got with it. */
data class QuestState(val spec: QuestSpec, val progress: Int, val claimed: Boolean) {
    val done: Boolean get() = progress >= spec.target
    val claimable: Boolean get() = done && !claimed
    val fraction: Float get() = (progress.toFloat() / spec.target).coerceIn(0f, 1f)
}

/** XP, today's progress toward the daily goal, best combo, unlocked badges and today's quests. */
data class RewardsState(
    val totalXp: Int = 0,
    val xpToday: Int = 0,
    val bestCombo: Int = 0,
    val badges: Set<Badge> = emptySet(),
    val quests: List<QuestState> = emptyList()
) {
    val claimableQuests: Int get() = quests.count { it.claimable }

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
    val newBadges: List<Badge>,
    /** Quests this clear finished; they are claimed on the Quests tab. */
    val questsCompleted: List<QuestSpec> = emptyList()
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
        facts: ClearFacts? = null,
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

        val editor = prefs.edit()
            .putInt(KEY_TOTAL_XP, xpAfter)
            .putLong(KEY_XP_DAY, today)
            .putInt(KEY_XP_TODAY, todayAfter)
            .putInt(KEY_BEST_COMBO, bestCombo)
            .putStringSet(KEY_BADGES, badges.map { it.name }.toMutableSet())
        val questsCompleted = mutableListOf<QuestSpec>()
        if (facts != null) {
            val withXp = facts.copy(xp = gained)
            startQuestDay(editor, today)
            for (quest in before.quests) {
                val step = Quests.progressFrom(quest.spec.kind, withXp)
                if (step == 0) continue
                val progress = quest.progress + step
                editor.putInt(questKey(quest.spec.kind), progress)
                if (!quest.done && progress >= quest.spec.target) questsCompleted += quest.spec
            }
        }
        editor.apply()
        _state.value = read(today)

        return RewardOutcome(
            lines = lines,
            xpBefore = before.totalXp,
            xpAfter = xpAfter,
            rankBefore = Rewards.rankFor(before.totalXp),
            rankAfter = Rewards.rankFor(xpAfter),
            xpTodayBefore = before.xpToday,
            xpTodayAfter = todayAfter,
            combo = combo,
            newBadges = newBadges,
            questsCompleted = questsCompleted
        )
    }

    /** Pays out a finished quest. Returns the XP it gave, or 0 if it was not ready. */
    fun claimQuest(index: Int, today: Long): Int {
        val before = read(today)
        val quest = before.quests.getOrNull(index) ?: return 0
        if (!quest.claimable) return 0
        val reward = quest.spec.rewardXp
        val claimed = before.quests.withIndex().filter { it.value.claimed }.map { it.index }.toSet() + index
        val editor = prefs.edit()
        startQuestDay(editor, today)
        editor
            .putInt(KEY_TOTAL_XP, before.totalXp + reward)
            .putLong(KEY_XP_DAY, today)
            .putInt(KEY_XP_TODAY, before.xpToday + reward)
            .putStringSet(KEY_QUESTS_CLAIMED, claimed.map { it.toString() }.toMutableSet())
            .apply()
        _state.value = read(today)
        return reward
    }

    fun reset() {
        prefs.edit().clear().apply()
        _state.value = RewardsState()
    }

    private fun read(today: Long): RewardsState {
        val storedDay = prefs.getLong(KEY_XP_DAY, Long.MIN_VALUE)
        val xpToday = if (storedDay == today) prefs.getInt(KEY_XP_TODAY, 0) else 0
        val badgeNames = prefs.getStringSet(KEY_BADGES, mutableSetOf()).orEmpty()
        val questDayIsToday = prefs.getLong(KEY_QUEST_DAY, Long.MIN_VALUE) == today
        val claimed = if (questDayIsToday) {
            prefs.getStringSet(KEY_QUESTS_CLAIMED, mutableSetOf()).orEmpty().mapNotNull { it.toIntOrNull() }.toSet()
        } else {
            emptySet()
        }
        val quests = Quests.forDay(today).mapIndexed { i, spec ->
            QuestState(
                spec = spec,
                progress = if (questDayIsToday) prefs.getInt(questKey(spec.kind), 0) else 0,
                claimed = i in claimed
            )
        }
        return RewardsState(
            totalXp = prefs.getInt(KEY_TOTAL_XP, 0),
            xpToday = xpToday,
            bestCombo = prefs.getInt(KEY_BEST_COMBO, 0),
            badges = Badge.entries.filter { it.name in badgeNames }.toSet(),
            quests = quests
        )
    }

    private fun questKey(kind: QuestKind) = KEY_QUEST_PREFIX + kind.name

    /** On the first quest write of a day, drops yesterday's counters and claims before marking today. */
    private fun startQuestDay(editor: SharedPreferences.Editor, today: Long) {
        if (prefs.getLong(KEY_QUEST_DAY, Long.MIN_VALUE) != today) {
            QuestKind.entries.forEach { editor.remove(questKey(it)) }
            editor.remove(KEY_QUESTS_CLAIMED)
        }
        editor.putLong(KEY_QUEST_DAY, today)
    }

    private companion object {
        const val PREFS_NAME = "lumen_rewards"
        const val KEY_TOTAL_XP = "total_xp"
        const val KEY_XP_DAY = "xp_day"
        const val KEY_XP_TODAY = "xp_today"
        const val KEY_BEST_COMBO = "best_combo"
        const val KEY_BADGES = "badges"
        const val KEY_QUEST_DAY = "quest_day"
        const val KEY_QUESTS_CLAIMED = "quests_claimed"
        const val KEY_QUEST_PREFIX = "quest_"
    }
}
