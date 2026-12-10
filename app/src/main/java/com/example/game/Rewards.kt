package com.example.game

/*
 * Points (XP), ranks, the daily goal and badges. Pure Kotlin so the rules are easy to test;
 * storage lives in RewardsRepository.
 */

enum class RewardKind { FIRST_CLEAR, REPLAY, STARS, UNDER_PAR, ON_PAR, NO_HINT, COMBO, NEW_BEST, DAILY_DOUBLE }

data class RewardLine(val kind: RewardKind, val points: Int)

data class Rank(val number: Int, val title: String, val minXp: Int)

enum class Badge(val title: String, val description: String) {
    FIRST_SLIDE("First slide", "Clear your first level"),
    WARMED_UP("Warmed up", "Clear 10 levels"),
    HALFWAY("Halfway hero", "Clear 50 levels"),
    SHEET_MASTER("Sheet master", "Clear all 100 levels"),
    STAR_COLLECTOR("Star collector", "Earn 3 stars on 10 levels"),
    FLAWLESS("Flawless", "Earn 3 stars on every level of a chapter"),
    ON_FIRE("On fire", "Get 3 perfect clears in a row"),
    REGULAR("Regular", "Keep a 3-day Daily Rift streak"),
    DEVOTED("Devoted", "Keep a 7-day Daily Rift streak"),
    HIGH_ROLLER("High roller", "Earn 1,000 XP")
}

/** What badges are judged on. */
data class BadgeStats(
    val levelsCleared: Int,
    val threeStarLevels: Int,
    val hasPerfectChapter: Boolean,
    val bestCombo: Int,
    val longestDailyStreak: Int,
    val totalXp: Int
)

object Rewards {
    const val DAILY_GOAL_XP = 100

    val RANKS = listOf(
        Rank(1, "Pebble", 0),
        Rank(2, "Slider", 100),
        Rank(3, "Sweeper", 300),
        Rank(4, "Skip", 700),
        Rank(5, "Curler", 1200),
        Rank(6, "Hammer", 2000),
        Rank(7, "Champion", 3200),
        Rank(8, "Legend", 5000)
    )

    /**
     * Points for one clear. A first clear pays in full. A replay pays a small fixed amount plus
     * only what it improves (new stars, a new best), so XP cannot be farmed on an easy level.
     * [combo] counts this clear: 1 for a single perfect clear, 2 for two in a row, and so on.
     */
    fun pointsFor(
        stars: Int,
        previousStars: Int = 0,
        moves: Int,
        par: Int,
        hintsUsed: Int,
        firstClear: Boolean,
        isNewBest: Boolean,
        combo: Int,
        isDaily: Boolean
    ): List<RewardLine> {
        val lines = mutableListOf<RewardLine>()
        if (firstClear) {
            lines += RewardLine(RewardKind.FIRST_CLEAR, 20)
            if (stars > 0) lines += RewardLine(RewardKind.STARS, stars * 10)
            when {
                moves < par -> lines += RewardLine(RewardKind.UNDER_PAR, 15)
                moves == par -> lines += RewardLine(RewardKind.ON_PAR, 10)
            }
            if (hintsUsed == 0) lines += RewardLine(RewardKind.NO_HINT, 5)
        } else {
            lines += RewardLine(RewardKind.REPLAY, 5)
            val newStars = stars - previousStars
            if (newStars > 0) lines += RewardLine(RewardKind.STARS, newStars * 10)
            if (isNewBest) lines += RewardLine(RewardKind.NEW_BEST, 10)
        }
        if (combo >= 2) lines += RewardLine(RewardKind.COMBO, minOf(5 * (combo - 1), 25))
        if (isDaily) {
            val subtotal = lines.sumOf { it.points }
            lines += RewardLine(RewardKind.DAILY_DOUBLE, subtotal)
        }
        return lines
    }

    fun rankFor(xp: Int): Rank = RANKS.last { xp >= it.minXp }

    fun nextRank(rank: Rank): Rank? = RANKS.getOrNull(rank.number)

    /** Progress from the current rank to the next, 0..1; 1 at the top rank. */
    fun rankProgress(xp: Int): Float {
        val rank = rankFor(xp)
        val next = nextRank(rank) ?: return 1f
        return (xp - rank.minXp).toFloat() / (next.minXp - rank.minXp)
    }

    fun earnedBadges(stats: BadgeStats): Set<Badge> = buildSet {
        if (stats.levelsCleared >= 1) add(Badge.FIRST_SLIDE)
        if (stats.levelsCleared >= 10) add(Badge.WARMED_UP)
        if (stats.levelsCleared >= 50) add(Badge.HALFWAY)
        if (stats.levelsCleared >= Chapter.TOTAL_LEVELS) add(Badge.SHEET_MASTER)
        if (stats.threeStarLevels >= 10) add(Badge.STAR_COLLECTOR)
        if (stats.hasPerfectChapter) add(Badge.FLAWLESS)
        if (stats.bestCombo >= 3) add(Badge.ON_FIRE)
        if (stats.longestDailyStreak >= 3) add(Badge.REGULAR)
        if (stats.longestDailyStreak >= 7) add(Badge.DEVOTED)
        if (stats.totalXp >= 1000) add(Badge.HIGH_ROLLER)
    }

    /** True when every level of some chapter has 3 stars in [starsByLevel]. */
    fun hasPerfectChapter(starsByLevel: Map<Int, Int>): Boolean =
        Chapter.entries.any { chapter ->
            (chapter.startLevel..chapter.endLevel).all { (starsByLevel[it] ?: 0) >= 3 }
        }
}
