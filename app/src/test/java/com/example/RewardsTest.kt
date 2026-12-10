package com.example

import com.example.game.Badge
import com.example.game.BadgeStats
import com.example.game.RewardKind
import com.example.game.Rewards
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RewardsTest {

    @Test
    fun firstPerfectClearPaysMoreThanAReplay() {
        val first = Rewards.pointsFor(
            stars = 3, moves = 5, par = 5, hintsUsed = 0,
            firstClear = true, isNewBest = true, combo = 1, isDaily = false
        )
        // 20 first clear + 30 stars + 10 on par + 5 no hint; a first clear is never also a "new best" bonus.
        assertEquals(65, first.sumOf { it.points })
        assertFalse(first.any { it.kind == RewardKind.NEW_BEST })

        // A plain replay pays only a little, so an easy level cannot be farmed.
        val replay = Rewards.pointsFor(
            stars = 3, previousStars = 3, moves = 5, par = 5, hintsUsed = 0,
            firstClear = false, isNewBest = false, combo = 0, isDaily = false
        )
        assertEquals(listOf(RewardKind.REPLAY), replay.map { it.kind })
        assertEquals(5, replay.sumOf { it.points })

        // A replay that improves pays for the improvement only.
        val better = Rewards.pointsFor(
            stars = 3, previousStars = 1, moves = 5, par = 5, hintsUsed = 0,
            firstClear = false, isNewBest = true, combo = 0, isDaily = false
        )
        assertEquals(5 + 20 + 10, better.sumOf { it.points })
    }

    @Test
    fun comboBonusGrowsAndIsCapped() {
        fun comboPoints(combo: Int) = Rewards.pointsFor(
            stars = 3, moves = 4, par = 5, hintsUsed = 0,
            firstClear = true, isNewBest = true, combo = combo, isDaily = false
        ).firstOrNull { it.kind == RewardKind.COMBO }?.points ?: 0

        assertEquals(0, comboPoints(1))
        assertEquals(5, comboPoints(2))
        assertEquals(20, comboPoints(5))
        assertEquals(25, comboPoints(12))
    }

    @Test
    fun dailyRiftDoublesEverything() {
        val lines = Rewards.pointsFor(
            stars = 2, moves = 7, par = 6, hintsUsed = 0,
            firstClear = true, isNewBest = true, combo = 0, isDaily = true
        )
        val double = lines.single { it.kind == RewardKind.DAILY_DOUBLE }
        assertEquals(lines.sumOf { it.points }, double.points * 2)
    }

    @Test
    fun ranksFollowXpThresholds() {
        assertEquals("Pebble", Rewards.rankFor(0).title)
        assertEquals("Pebble", Rewards.rankFor(99).title)
        assertEquals("Slider", Rewards.rankFor(100).title)
        assertEquals("Legend", Rewards.rankFor(99_999).title)
        assertEquals(0.5f, Rewards.rankProgress(200), 0.0001f)
        assertEquals(1f, Rewards.rankProgress(6_000), 0.0001f)
    }

    @Test
    fun badgesUnlockFromStats() {
        val none = Rewards.earnedBadges(BadgeStats(0, 0, false, 0, 0, 0))
        assertTrue(none.isEmpty())

        val some = Rewards.earnedBadges(
            BadgeStats(
                levelsCleared = 12, threeStarLevels = 10, hasPerfectChapter = false,
                bestCombo = 3, longestDailyStreak = 3, totalXp = 1_000
            )
        )
        assertEquals(
            setOf(
                Badge.FIRST_SLIDE, Badge.WARMED_UP, Badge.STAR_COLLECTOR,
                Badge.ON_FIRE, Badge.REGULAR, Badge.HIGH_ROLLER
            ),
            some
        )

        val chapterOne = (1..20).associateWith { 3 }
        assertTrue(Rewards.hasPerfectChapter(chapterOne))
        assertFalse(Rewards.hasPerfectChapter(chapterOne + (20 to 2)))
    }
}
