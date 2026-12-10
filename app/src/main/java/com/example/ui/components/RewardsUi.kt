package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.RewardOutcome
import com.example.data.RewardsState
import com.example.game.RewardKind
import com.example.game.RewardLine
import com.example.game.Rewards
import com.example.ui.theme.Berry
import com.example.ui.theme.BerrySoft
import com.example.ui.theme.Coral
import com.example.ui.theme.Mint
import com.example.ui.theme.Sky
import com.example.ui.theme.Sunny
import com.example.ui.theme.Tangerine
import com.example.ui.theme.accentText
import com.example.ui.theme.inkOn
import com.example.ui.theme.lipFor
import com.example.game.Badge as Achievement

/** XP is shown in this colour everywhere so points read as one thing. */
val XpColor: Color = Sunny

private val PopEasing = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)

@Composable
fun XpPill(xp: Int, modifier: Modifier = Modifier) {
    StatPill(modifier = modifier) {
        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = XpColor, modifier = Modifier.size(22.dp))
        Text(
            text = stringResource(R.string.xp_amount, xp),
            style = MaterialTheme.typography.titleMedium,
            color = accentText(XpColor)
        )
    }
}

/** A round rank emblem with the rank number in the middle. */
@Composable
fun RankEmblem(number: Int, modifier: Modifier = Modifier, size: Dp = 56.dp) {
    val color = rankColor(number)
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(size)
                .padding(top = size * 0.06f)
                .background(lipFor(color), CircleShape)
        )
        Box(
            Modifier
                .padding(bottom = size * 0.06f)
                .size(size * 0.94f)
                .background(color, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$number",
                style = MaterialTheme.typography.titleLarge,
                color = inkOn(color)
            )
        }
    }
}

fun rankColor(number: Int): Color = when (number) {
    1 -> Sky
    2 -> Mint
    3 -> Tangerine
    4 -> Coral
    5 -> Berry
    6 -> Color(0xFFA48BFF)
    7 -> Color(0xFF5B9BFF)
    else -> Color(0xFFE0A100)
}

/** Home card: current rank, progress to the next and today's XP goal. */
@Composable
fun RankCard(rewards: RewardsState, modifier: Modifier = Modifier) {
    val rank = rewards.rank
    val next = rewards.nextRank
    ChunkyCard(modifier = modifier.testTag("rank_card")) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            RankEmblem(number = rank.number)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.rank_label, rank.number).uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(rank.title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(8.dp))
                ChunkyProgressBar(
                    fraction = rewards.rankProgress,
                    color = rankColor(rank.number),
                    height = 12.dp,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (next != null) {
                        stringResource(R.string.xp_to_rank, next.minXp - rewards.totalXp, next.title)
                    } else {
                        stringResource(R.string.top_rank)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(14.dp))
            DailyGoalRing(xpToday = rewards.xpToday)
        }
    }
}

/** A ring that fills as today's XP approaches the daily goal. */
@Composable
fun DailyGoalRing(xpToday: Int, modifier: Modifier = Modifier, size: Dp = 64.dp) {
    val goal = Rewards.DAILY_GOAL_XP
    val fraction = (xpToday.toFloat() / goal).coerceIn(0f, 1f)
    val done = xpToday >= goal
    val track = MaterialTheme.colorScheme.surfaceContainerHigh
    val ringColor = if (done) Mint else XpColor
    Column(modifier = modifier.testTag("daily_goal_ring"), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(size), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(size)) {
                val stroke = this.size.minDimension * 0.14f
                val inset = stroke / 2
                val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
                drawArc(track, 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
                if (fraction > 0f) {
                    drawArc(
                        ringColor, -90f, 360f * fraction, false, Offset(inset, inset), arcSize,
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                }
            }
            Icon(
                imageVector = if (done) Icons.Rounded.EmojiEvents else Icons.Rounded.Bolt,
                contentDescription = null,
                tint = ringColor,
                modifier = Modifier.size(size * 0.42f)
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = stringResource(R.string.daily_goal_short, minOf(xpToday, goal), goal),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

fun achievementIcon(badge: Achievement): ImageVector = when (badge) {
    Achievement.FIRST_SLIDE -> Icons.Rounded.Flag
    Achievement.WARMED_UP -> Icons.AutoMirrored.Rounded.TrendingUp
    Achievement.HALFWAY -> Icons.Rounded.Speed
    Achievement.SHEET_MASTER -> Icons.Rounded.EmojiEvents
    Achievement.STAR_COLLECTOR -> Icons.Rounded.Star
    Achievement.FLAWLESS -> Icons.Rounded.Diamond
    Achievement.ON_FIRE -> Icons.Rounded.LocalFireDepartment
    Achievement.REGULAR -> Icons.Rounded.CalendarMonth
    Achievement.DEVOTED -> Icons.Rounded.EventAvailable
    Achievement.HIGH_ROLLER -> Icons.Rounded.Bolt
}

fun achievementColor(badge: Achievement): Color = when (badge) {
    Achievement.FIRST_SLIDE -> Coral
    Achievement.WARMED_UP -> Mint
    Achievement.HALFWAY -> Sky
    Achievement.SHEET_MASTER -> Sunny
    Achievement.STAR_COLLECTOR -> Sunny
    Achievement.FLAWLESS -> Sky
    Achievement.ON_FIRE -> Tangerine
    Achievement.REGULAR -> Mint
    Achievement.DEVOTED -> Berry
    Achievement.HIGH_ROLLER -> Coral
}

/** A chunky round medal; locked medals are greyed out with a padlock. */
@Composable
fun AchievementMedal(badge: Achievement, earned: Boolean, modifier: Modifier = Modifier, size: Dp = 52.dp) {
    val face = if (earned) achievementColor(badge) else MaterialTheme.colorScheme.surfaceContainerHigh
    val lip = if (earned) lipFor(face) else MaterialTheme.colorScheme.outlineVariant
    Box(modifier = modifier.size(size), contentAlignment = Alignment.TopCenter) {
        Box(
            Modifier
                .padding(top = 4.dp)
                .size(size - 4.dp)
                .background(lip, CircleShape)
        )
        Box(
            Modifier
                .size(size - 4.dp)
                .background(face, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (earned) achievementIcon(badge) else Icons.Rounded.Lock,
                contentDescription = null,
                tint = if (earned) inkOn(face) else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(size * 0.48f)
            )
        }
    }
}

/** Home: every badge, earned first, so there is always a next one to chase. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BadgeShelf(earned: Set<Achievement>, modifier: Modifier = Modifier) {
    val ordered = Achievement.entries.sortedBy { if (it in earned) 0 else 1 }
    val nextGoal = Achievement.entries.firstOrNull { it !in earned }
    ChunkyCard(modifier = modifier.testTag("badge_shelf")) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.badges_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = stringResource(R.string.badges_count, earned.size, Achievement.entries.size),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                maxItemsInEachRow = 5,
                modifier = Modifier.fillMaxWidth()
            ) {
                ordered.forEach { AchievementMedal(it, earned = it in earned) }
            }
            if (nextGoal != null) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.next_badge, nextGoal.title, nextGoal.description),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun rewardLabel(line: RewardLine, combo: Int): String = when (line.kind) {
    RewardKind.FIRST_CLEAR -> stringResource(R.string.reward_first_clear)
    RewardKind.REPLAY -> stringResource(R.string.reward_replay)
    RewardKind.STARS -> stringResource(R.string.reward_stars)
    RewardKind.UNDER_PAR -> stringResource(R.string.reward_under_par)
    RewardKind.ON_PAR -> stringResource(R.string.reward_on_par)
    RewardKind.NO_HINT -> stringResource(R.string.reward_no_hint)
    RewardKind.COMBO -> stringResource(R.string.reward_combo, combo)
    RewardKind.NEW_BEST -> stringResource(R.string.reward_new_best)
    RewardKind.DAILY_DOUBLE -> stringResource(R.string.reward_daily_double)
}

/**
 * The points part of the result sheet: the XP total counts up, each bonus pops in,
 * then the rank bar fills and any rank-up, daily goal or new badge lands last.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RewardPanel(
    outcome: RewardOutcome,
    modifier: Modifier = Modifier,
    startDelayMillis: Int = 450,
    maxCards: Int = 2,
    compact: Boolean = false
) {
    val count = remember(outcome) { Animatable(0f) }
    LaunchedEffect(outcome) {
        count.animateTo(
            outcome.total.toFloat(),
            tween(durationMillis = 900, delayMillis = startDelayMillis, easing = FastOutSlowInEasing)
        )
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("reward_panel"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Bolt, contentDescription = null, tint = XpColor, modifier = Modifier.size(if (compact) 28.dp else 34.dp))
            Text(
                text = stringResource(R.string.xp_gain, count.value.toInt()),
                style = if (compact) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.displaySmall,
                color = accentText(XpColor)
            )
        }
        Spacer(Modifier.height(if (compact) 6.dp else 8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            outcome.lines.forEachIndexed { i, line ->
                val scale = remember(outcome) { Animatable(0f) }
                LaunchedEffect(outcome) {
                    scale.animateTo(1f, tween(260, delayMillis = startDelayMillis + 120 + i * 90, easing = PopEasing))
                }
                RewardChip(
                    label = rewardLabel(line, outcome.combo),
                    points = line.points,
                    highlight = line.kind == RewardKind.COMBO || line.kind == RewardKind.DAILY_DOUBLE,
                    modifier = Modifier.graphicsLayer {
                        scaleX = scale.value
                        scaleY = scale.value
                    }
                )
            }
        }
        Spacer(Modifier.height(if (compact) 8.dp else 12.dp))
        RankProgressRow(outcome, startDelayMillis = startDelayMillis + 500)
        val extrasDelay = startDelayMillis + 1100
        val unlocks = buildList {
            if (outcome.rankedUp) {
                add(
                    UnlockSpec(
                        rankColor(outcome.rankAfter.number), Icons.Rounded.MilitaryTech,
                        stringResource(R.string.rank_up_title, outcome.rankAfter.title),
                        stringResource(R.string.rank_up_body, outcome.rankAfter.number), "rank_up_banner"
                    )
                )
            }
            if (outcome.dailyGoalJustMet) {
                add(
                    UnlockSpec(
                        Mint, Icons.Rounded.EmojiEvents, stringResource(R.string.daily_goal_met_title),
                        stringResource(R.string.daily_goal_met_body, Rewards.DAILY_GOAL_XP), "daily_goal_banner"
                    )
                )
            }
            outcome.newBadges.forEach { badge ->
                add(
                    UnlockSpec(
                        achievementColor(badge), achievementIcon(badge),
                        stringResource(R.string.badge_unlocked, badge.title), badge.description,
                        "badge_unlocked_${badge.name.lowercase()}"
                    )
                )
            }
            outcome.questsCompleted.forEach { quest ->
                add(
                    UnlockSpec(
                        Sky, Icons.Rounded.TaskAlt,
                        stringResource(R.string.quest_complete_title, com.example.ui.screens.questTitle(quest.kind, quest.target)),
                        stringResource(R.string.quest_complete_body, quest.rewardXp), "quest_done_${quest.kind.name.lowercase()}"
                    )
                )
            }
        }
        if (unlocks.isNotEmpty()) {
            Spacer(Modifier.height(if (compact) 8.dp else 10.dp))
            // At most [maxCards] cards (fewer on short screens) so the sheet fits; the rest are summed up.
            val cards = maxCards.coerceIn(0, MAX_UNLOCK_CARDS)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                unlocks.take(cards).forEachIndexed { i, spec ->
                    Unlock(delay = extrasDelay + 150 * i, spec = spec)
                }
                if (unlocks.size > cards) {
                    val rest = unlocks.drop(cards).joinToString("  ·  ") { it.title }
                    Text(
                        text = if (cards == 0) rest else stringResource(R.string.more_unlocks, unlocks.size - cards) + "  ·  " + rest,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = if (cards == 0) 3 else 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

private const val MAX_UNLOCK_CARDS = 2

private class UnlockSpec(val color: Color, val icon: ImageVector, val title: String, val body: String, val tag: String)

@Composable
private fun RewardChip(label: String, points: Int, highlight: Boolean, modifier: Modifier = Modifier) {
    val bg = if (highlight) BerrySoft else MaterialTheme.colorScheme.surfaceContainerHigh
    val fg = if (highlight) inkOn(Berry) else MaterialTheme.colorScheme.onSurface
    Row(
        modifier = modifier
            .background(bg, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = fg)
        Spacer(Modifier.width(4.dp))
        Text(
            stringResource(R.string.xp_plus, points),
            style = MaterialTheme.typography.labelLarge,
            color = if (highlight) fg else accentText(XpColor)
        )
    }
}

/** The rank bar slides from where it was before this clear to where it is now. */
@Composable
private fun RankProgressRow(outcome: RewardOutcome, startDelayMillis: Int) {
    val before = if (outcome.rankedUp) 0f else Rewards.rankProgress(outcome.xpBefore)
    val after = Rewards.rankProgress(outcome.xpAfter)
    val fill = remember(outcome) { Animatable(before) }
    LaunchedEffect(outcome) {
        fill.animateTo(after, tween(700, delayMillis = startDelayMillis, easing = FastOutSlowInEasing))
    }
    val rank = outcome.rankAfter
    val next = Rewards.nextRank(rank)
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        RankEmblem(number = rank.number, size = 40.dp)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row {
                Text(
                    rank.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = if (next != null) {
                        stringResource(R.string.xp_progress, outcome.xpAfter, next.minXp)
                    } else {
                        stringResource(R.string.xp_amount, outcome.xpAfter)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(4.dp))
            ChunkyProgressBar(
                fraction = fill.value,
                color = rankColor(rank.number),
                height = 12.dp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun Unlock(delay: Int, spec: UnlockSpec) {
    val color = spec.color
    val icon = spec.icon
    val title = spec.title
    val body = spec.body
    val tag = spec.tag
    val scale = remember { Animatable(0.6f) }
    val alpha = remember { Animatable(0f) }
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(Unit) {
        alpha.animateTo(1f, tween(160, delayMillis = delay))
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }
    LaunchedEffect(Unit) {
        scale.animateTo(1f, tween(320, delayMillis = delay, easing = PopEasing))
    }
    ChunkyCard(
        color = color,
        edge = lipFor(color),
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                this.alpha = alpha.value
            }
            .testTag(tag)
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Badge(color = Color.White.copy(alpha = 0.25f), modifier = Modifier.size(40.dp), shape = CircleShape) {
                Icon(icon, contentDescription = null, tint = inkOn(color), modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = inkOn(color))
                Text(
                    body,
                    style = MaterialTheme.typography.bodySmall,
                    color = inkOn(color).copy(alpha = 0.85f),
                    textAlign = TextAlign.Start
                )
            }
        }
    }
}
