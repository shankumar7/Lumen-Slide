package com.example.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.TimeZone

data class DailyProgress(
    val today: Long,
    val bestMovesToday: Int? = null,
    val starsToday: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    /** Epoch days with a Daily Rift clear, kept for the last few weeks. */
    val clearedDays: Set<Long> = emptySet()
) {
    val completedToday: Boolean get() = bestMovesToday != null
}

/**
 * Stores Daily Rift results apart from the campaign table so daily clears never affect
 * campaign unlocks, star totals or completion counts.
 */
class DailyRepository(private val prefs: SharedPreferences) {

    constructor(context: Context) : this(
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    )

    private val _progress = MutableStateFlow(readProgress(currentEpochDay()))
    val progress: StateFlow<DailyProgress> = _progress.asStateFlow()

    /** Re-reads stored values so the streak and "today" roll over after midnight. */
    fun refresh() {
        _progress.value = readProgress(currentEpochDay())
    }

    /** Records a Daily Rift clear and returns true when it beats today's best. */
    fun recordCompletion(epochDay: Long, moves: Int, stars: Int): Boolean {
        val previousBest = prefs.getInt(KEY_BEST_MOVES, -1).takeIf {
            prefs.getLong(KEY_BEST_DAY, Long.MIN_VALUE) == epochDay && it > 0
        }
        val isNewBest = previousBest == null || moves < previousBest
        val bestMoves = if (previousBest == null) moves else minOf(previousBest, moves)
        val bestStars = if (previousBest == null) stars else maxOf(prefs.getInt(KEY_BEST_STARS, 0), stars)

        val lastDay = prefs.getLong(KEY_LAST_CLEAR_DAY, Long.MIN_VALUE)
        val oldStreak = prefs.getInt(KEY_STREAK, 0)
        val newStreak = when {
            lastDay == epochDay -> oldStreak
            lastDay == epochDay - 1 -> oldStreak + 1
            else -> 1
        }
        val longest = maxOf(prefs.getInt(KEY_LONGEST, 0), newStreak)

        prefs.edit()
            .putLong(KEY_BEST_DAY, epochDay)
            .putInt(KEY_BEST_MOVES, bestMoves)
            .putInt(KEY_BEST_STARS, bestStars)
            .putLong(KEY_LAST_CLEAR_DAY, maxOf(lastDay, epochDay))
            .putInt(KEY_STREAK, newStreak)
            .putInt(KEY_LONGEST, longest)
            .putStringSet(KEY_CLEARED_DAYS, recentClearedDays(epochDay).toMutableSet())
            .apply()
        refresh()
        return isNewBest
    }

    /** Stored clear days plus [epochDay], trimmed to the last [HISTORY_DAYS] days. */
    private fun recentClearedDays(epochDay: Long): Set<String> {
        val stored = prefs.getStringSet(KEY_CLEARED_DAYS, mutableSetOf()).orEmpty()
            .mapNotNull { it.toLongOrNull() }
        return (stored + epochDay)
            .filter { it > epochDay - HISTORY_DAYS }
            .map { it.toString() }
            .toSet()
    }

    fun reset() {
        prefs.edit().clear().apply()
        refresh()
    }

    private fun readProgress(today: Long): DailyProgress {
        val bestDay = prefs.getLong(KEY_BEST_DAY, Long.MIN_VALUE)
        val lastClear = prefs.getLong(KEY_LAST_CLEAR_DAY, Long.MIN_VALUE)
        val storedStreak = prefs.getInt(KEY_STREAK, 0)
        // A streak survives until the end of the day after the last clear.
        val liveStreak = if (lastClear == today || lastClear == today - 1) storedStreak else 0
        return DailyProgress(
            today = today,
            bestMovesToday = if (bestDay == today) prefs.getInt(KEY_BEST_MOVES, -1).takeIf { it > 0 } else null,
            starsToday = if (bestDay == today) prefs.getInt(KEY_BEST_STARS, 0) else 0,
            currentStreak = liveStreak,
            longestStreak = prefs.getInt(KEY_LONGEST, 0),
            clearedDays = prefs.getStringSet(KEY_CLEARED_DAYS, mutableSetOf()).orEmpty()
                .mapNotNull { it.toLongOrNull() }
                .toSet()
        )
    }

    companion object {
        private const val PREFS_NAME = "lumen_daily_rift"
        private const val KEY_BEST_DAY = "best_day"
        private const val KEY_BEST_MOVES = "best_moves"
        private const val KEY_BEST_STARS = "best_stars"
        private const val KEY_LAST_CLEAR_DAY = "last_clear_day"
        private const val KEY_STREAK = "streak"
        private const val KEY_LONGEST = "longest_streak"
        private const val KEY_CLEARED_DAYS = "cleared_days"
        private const val HISTORY_DAYS = 35
        private const val MILLIS_PER_DAY = 86_400_000L

        /** Days since 1970-01-01 in the device's local time zone. */
        fun currentEpochDay(nowMillis: Long = System.currentTimeMillis()): Long {
            val offset = TimeZone.getDefault().getOffset(nowMillis)
            return Math.floorDiv(nowMillis + offset, MILLIS_PER_DAY)
        }
    }
}
