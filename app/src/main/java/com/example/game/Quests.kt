package com.example.game

import kotlin.random.Random

/*
 * Daily quests: three small goals a day that pay XP when claimed. The Daily Rift is always one
 * of them; the other two are picked from a pool by the date, so everyone gets the same set.
 */

enum class QuestKind {
    PLAY_DAILY, CLEAR_LEVELS, EARN_STARS, PERFECT_CLEARS, NO_HINT_CLEARS, UNDER_PAR, EARN_XP
}

data class QuestSpec(val kind: QuestKind, val target: Int, val rewardXp: Int)

/** What one clear contributes to quests. [xp] is the XP that clear earned. */
data class ClearFacts(
    val stars: Int,
    val noHint: Boolean,
    val underPar: Boolean,
    val isDaily: Boolean,
    val xp: Int
)

object Quests {
    const val PER_DAY = 3

    private val DAILY_RIFT = QuestSpec(QuestKind.PLAY_DAILY, 1, 30)

    private val POOL = listOf(
        QuestSpec(QuestKind.CLEAR_LEVELS, 3, 25),
        QuestSpec(QuestKind.CLEAR_LEVELS, 5, 40),
        QuestSpec(QuestKind.EARN_STARS, 6, 25),
        QuestSpec(QuestKind.EARN_STARS, 12, 40),
        QuestSpec(QuestKind.PERFECT_CLEARS, 2, 30),
        QuestSpec(QuestKind.PERFECT_CLEARS, 4, 45),
        QuestSpec(QuestKind.NO_HINT_CLEARS, 3, 25),
        QuestSpec(QuestKind.UNDER_PAR, 1, 35),
        QuestSpec(QuestKind.EARN_XP, 150, 30)
    )

    /** Today's quests: the Daily Rift first, then two of different kinds from the pool. */
    fun forDay(epochDay: Long): List<QuestSpec> {
        val random = Random(epochDay * 7919 + 17)
        val picks = mutableListOf<QuestSpec>()
        for (quest in POOL.shuffled(random)) {
            if (picks.none { it.kind == quest.kind }) picks += quest
            if (picks.size == PER_DAY - 1) break
        }
        return listOf(DAILY_RIFT) + picks
    }

    /** How far one clear moves a quest of [kind]. */
    fun progressFrom(kind: QuestKind, facts: ClearFacts): Int = when (kind) {
        QuestKind.PLAY_DAILY -> if (facts.isDaily) 1 else 0
        QuestKind.CLEAR_LEVELS -> 1
        QuestKind.EARN_STARS -> facts.stars
        QuestKind.PERFECT_CLEARS -> if (facts.stars >= 3) 1 else 0
        QuestKind.NO_HINT_CLEARS -> if (facts.noHint) 1 else 0
        QuestKind.UNDER_PAR -> if (facts.underPar) 1 else 0
        QuestKind.EARN_XP -> facts.xp
    }
}
