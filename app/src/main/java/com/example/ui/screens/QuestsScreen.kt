package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.SportsScore
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DailyProgress
import com.example.data.QuestState
import com.example.data.RewardsState
import com.example.game.QuestKind
import com.example.game.Rewards
import com.example.game.TileType
import com.example.ui.components.ChunkyButton
import com.example.ui.components.ChunkyCard
import com.example.ui.components.ChunkyColors
import com.example.ui.components.ChunkyProgressBar
import com.example.ui.components.DailyGoalRing
import com.example.ui.components.Mascot
import com.example.ui.components.PebbleMood
import com.example.ui.components.SpeechBubble
import com.example.ui.components.TileGlyph
import com.example.ui.components.XpColor
import com.example.ui.theme.Berry
import com.example.ui.theme.Coral
import com.example.ui.theme.Mint
import com.example.ui.theme.Sky
import com.example.ui.theme.SkySoft
import com.example.ui.theme.Sunny
import com.example.ui.theme.Tangerine
import com.example.ui.theme.accentText
import com.example.ui.theme.inkOn

private val PopEasing = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)

/** The Quests tab: today's Daily Rift with a week of streak dots, the XP goal and three quests. */
@Composable
fun QuestsScreen(
    dailyProgress: DailyProgress,
    rewards: RewardsState,
    onPlayDaily: () -> Unit,
    onClaimQuest: (Int) -> Unit
) {
    val allClaimed = rewards.quests.isNotEmpty() && rewards.quests.all { it.claimed }
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { inner ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .testTag("quests_screen"),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "title") {
                    ScreenTitle(
                        title = stringResource(R.string.tab_quests),
                        subtitle = stringResource(R.string.quests_subtitle)
                    )
                }
                item(key = "rift") { DailyRiftHero(dailyProgress, onPlayDaily) }
                item(key = "goal") { DailyGoalCard(rewards.xpToday) }
                item(key = "quests_header") {
                    Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(top = 6.dp, start = 4.dp)) {
                        com.example.ui.components.FitText(
                            stringResource(R.string.todays_quests),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            minScale = 0.75f,
                            modifier = Modifier
                                .weight(1f)
                                .semantics { heading() }
                        )
                        Text(
                            stringResource(R.string.quests_reset),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                itemsIndexed(rewards.quests, key = { i, q -> "quest_${i}_${q.spec.kind}" }) { i, quest ->
                    QuestCard(quest = quest, index = i, onClaim = { onClaimQuest(i) })
                }
                if (allClaimed) {
                    item(key = "all_done") {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Mascot(mood = PebbleMood.CHEER, size = 88.dp)
                            SpeechBubble(
                                text = stringResource(R.string.quests_all_done),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

/** A big screen title for a tab, with a one-line subtitle. */
@Composable
internal fun ScreenTitle(title: String, subtitle: String? = null) {
    Column(
        modifier = Modifier
            .statusBarsPadding()
            .padding(top = 8.dp, start = 4.dp)
    ) {
        Text(
            title,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() }
        )
        if (subtitle != null) {
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun DailyRiftHero(progress: DailyProgress, onPlay: () -> Unit) {
    val done = progress.completedToday
    ChunkyCard(modifier = Modifier.testTag("quests_daily_card")) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(60.dp)
                        .background(SkySoft, RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    TileGlyph(type = TileType.GOAL, size = 48.dp)
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.daily_rift), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        text = if (done) {
                            stringResource(R.string.daily_done, progress.bestMovesToday ?: 0, progress.starsToday)
                        } else {
                            stringResource(R.string.daily_pitch)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            WeekStrip(today = progress.today, cleared = progress.clearedDays)
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.LocalFireDepartment,
                    contentDescription = null,
                    tint = if (progress.currentStreak > 0) Tangerine else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(4.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.streak_days, progress.currentStreak),
                        style = MaterialTheme.typography.titleSmall,
                        color = if (progress.currentStreak > 0) accentText(Tangerine) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        stringResource(R.string.longest_streak, progress.longestStreak),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ChunkyButton(
                    onClick = onPlay,
                    colors = ChunkyColors.candy(Sky),
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("quests_play_daily"),
                    contentPadding = PaddingValues(horizontal = 20.dp)
                ) {
                    Text(
                        (if (done) stringResource(R.string.play_again) else stringResource(R.string.play)).uppercase(),
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
        }
    }
}

/** Monday to Sunday of this week; cleared days get a mint check, today a ring. */
@Composable
private fun WeekStrip(today: Long, cleared: Set<Long>) {
    // 1970-01-01 was a Thursday, so (day + 3) mod 7 is 0 for Monday.
    val weekday = Math.floorMod(today + 3, 7L)
    val monday = today - weekday
    val letters = stringResource(R.string.weekday_letters)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("week_strip"),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        for (i in 0 until 7) {
            val day = monday + i
            val isCleared = day in cleared
            val isToday = day == today
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    letters.getOrElse(i) { ' ' }.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isToday) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                val ring = if (isToday) Sky else Color.Transparent
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .border(2.5.dp, ring, CircleShape)
                        .padding(4.dp)
                        .background(
                            when {
                                isCleared -> Mint
                                day > today -> MaterialTheme.colorScheme.surfaceContainer
                                else -> MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCleared) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = inkOn(Mint), modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyGoalCard(xpToday: Int) {
    val goal = Rewards.DAILY_GOAL_XP
    ChunkyCard(modifier = Modifier.testTag("quests_goal_card")) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            DailyGoalRing(xpToday = xpToday, size = 58.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.daily_goal_title), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    text = if (xpToday >= goal) {
                        stringResource(R.string.daily_goal_done)
                    } else {
                        stringResource(R.string.daily_goal_left, goal - xpToday)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun questIcon(kind: QuestKind): ImageVector = when (kind) {
    QuestKind.PLAY_DAILY -> Icons.Rounded.Today
    QuestKind.CLEAR_LEVELS -> Icons.Rounded.TaskAlt
    QuestKind.EARN_STARS -> Icons.Rounded.Star
    QuestKind.PERFECT_CLEARS -> Icons.Rounded.Verified
    QuestKind.NO_HINT_CLEARS -> Icons.Rounded.Lightbulb
    QuestKind.UNDER_PAR -> Icons.Rounded.SportsScore
    QuestKind.EARN_XP -> Icons.Rounded.Bolt
}

private fun questColor(kind: QuestKind): Color = when (kind) {
    QuestKind.PLAY_DAILY -> Sky
    QuestKind.CLEAR_LEVELS -> Mint
    QuestKind.EARN_STARS -> Sunny
    QuestKind.PERFECT_CLEARS -> Berry
    QuestKind.NO_HINT_CLEARS -> Tangerine
    QuestKind.UNDER_PAR -> Coral
    QuestKind.EARN_XP -> Sunny
}

@Composable
internal fun questTitle(quest: QuestState): String = questTitle(quest.spec.kind, quest.spec.target)

@Composable
internal fun questTitle(kind: QuestKind, target: Int): String = when (kind) {
    QuestKind.PLAY_DAILY -> stringResource(R.string.quest_play_daily)
    QuestKind.CLEAR_LEVELS -> stringResource(R.string.quest_clear_levels, target)
    QuestKind.EARN_STARS -> stringResource(R.string.quest_earn_stars, target)
    QuestKind.PERFECT_CLEARS -> stringResource(R.string.quest_perfect, target)
    QuestKind.NO_HINT_CLEARS -> stringResource(R.string.quest_no_hint, target)
    QuestKind.UNDER_PAR -> stringResource(R.string.quest_under_par)
    QuestKind.EARN_XP -> stringResource(R.string.quest_earn_xp, target)
}

@Composable
private fun QuestCard(quest: QuestState, index: Int, onClaim: () -> Unit) {
    val color = questColor(quest.spec.kind)
    val haptics = LocalHapticFeedback.current
    // Bumped on every claim so the card pops and a "+XP" floats up.
    var claimPulse by remember { mutableIntStateOf(0) }
    val pop = remember { Animatable(1f) }
    val floatUp = remember { Animatable(0f) }
    LaunchedEffect(claimPulse) {
        if (claimPulse > 0) {
            pop.snapTo(0.92f)
            pop.animateTo(1f, tween(320, easing = PopEasing))
        }
    }
    LaunchedEffect(claimPulse) {
        if (claimPulse > 0) {
            floatUp.snapTo(0f)
            floatUp.animateTo(1f, tween(900))
        }
    }
    Box {
        ChunkyCard(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = pop.value
                    scaleY = pop.value
                }
                .testTag("quest_card_$index"),
            color = if (quest.claimable) com.example.ui.theme.SunnySoft else MaterialTheme.colorScheme.surfaceContainerLowest,
            edge = if (quest.claimable) Sunny else MaterialTheme.colorScheme.outlineVariant
        ) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(48.dp)
                        .background(if (quest.claimed) MaterialTheme.colorScheme.surfaceContainerHigh else color, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (quest.claimed) Icons.Rounded.Check else questIcon(quest.spec.kind),
                        contentDescription = null,
                        tint = if (quest.claimed) MaterialTheme.colorScheme.onSurfaceVariant else inkOn(color),
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    val onCard = if (quest.claimable) Color(0xFF3D2A00) else MaterialTheme.colorScheme.onSurface
                    val mutedOnCard = if (quest.claimable) Color(0xFF5C4500) else MaterialTheme.colorScheme.onSurfaceVariant
                    Text(questTitle(quest), style = MaterialTheme.typography.titleSmall, color = onCard)
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ChunkyProgressBar(
                            fraction = quest.fraction,
                            color = if (quest.done) Mint else color,
                            height = 10.dp,
                            track = if (quest.claimable) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            stringResource(R.string.quest_progress, minOf(quest.progress, quest.spec.target), quest.spec.target),
                            style = MaterialTheme.typography.labelMedium,
                            color = mutedOnCard
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                when {
                    quest.claimable -> ChunkyButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            claimPulse++
                            onClaim()
                        },
                        colors = ChunkyColors.candy(Mint),
                        modifier = Modifier
                            .height(44.dp)
                            .testTag("quest_claim_$index"),
                        contentPadding = PaddingValues(horizontal = 14.dp)
                    ) {
                        Text(stringResource(R.string.claim).uppercase(), style = MaterialTheme.typography.labelLarge)
                    }
                    quest.claimed -> Text(
                        stringResource(R.string.claimed),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    else -> Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = XpColor, modifier = Modifier.size(18.dp))
                        Text(
                            stringResource(R.string.xp_plus, quest.spec.rewardXp),
                            style = MaterialTheme.typography.labelLarge,
                            color = accentText(XpColor)
                        )
                    }
                }
            }
        }
        if (floatUp.value in 0.001f..0.999f) {
            Text(
                text = stringResource(R.string.xp_gain, quest.spec.rewardXp),
                style = MaterialTheme.typography.titleLarge,
                color = accentText(XpColor),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 24.dp)
                    .graphicsLayer {
                        translationY = -48.dp.toPx() * floatUp.value
                        alpha = 1f - floatUp.value
                    }
            )
        }
    }
}
