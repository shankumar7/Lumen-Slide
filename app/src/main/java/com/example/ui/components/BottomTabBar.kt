package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.MainTab
import com.example.ui.theme.Berry
import com.example.ui.theme.Coral
import com.example.ui.theme.Mint
import com.example.ui.theme.Sky
import com.example.ui.theme.Tangerine
import com.example.ui.theme.accentText
import com.example.ui.theme.inkOn

private data class TabSpec(val tab: MainTab, val icon: ImageVector, val label: Int, val color: Color)

private val Tabs = listOf(
    TabSpec(MainTab.HOME, Icons.Rounded.Home, R.string.tab_home, Coral),
    TabSpec(MainTab.LEVELS, Icons.Rounded.Map, R.string.tab_levels, Sky),
    TabSpec(MainTab.QUESTS, Icons.Rounded.EmojiEvents, R.string.tab_quests, Tangerine),
    TabSpec(MainTab.PROFILE, Icons.Rounded.Person, R.string.tab_profile, Mint)
)

/**
 * The app's main navigation. Each tab has its own candy colour; the selected one lifts into a
 * chunky pill. [questBadge] shows how many quests are ready to claim.
 */
@Composable
fun BottomTabBar(
    selected: MainTab,
    onSelect: (MainTab) -> Unit,
    questBadge: Int,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
    ) {
        HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Tabs.forEach { spec ->
                TabItem(
                    spec = spec,
                    selected = spec.tab == selected,
                    badge = if (spec.tab == MainTab.QUESTS) questBadge else 0,
                    onClick = {
                        if (spec.tab != selected) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(spec.tab)
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun TabItem(spec: TabSpec, selected: Boolean, badge: Int, onClick: () -> Unit, modifier: Modifier) {
    val label = stringResource(spec.label)
    val pill by animateColorAsState(
        if (selected) spec.color else Color.Transparent,
        tween(180),
        label = "tab_pill"
    )
    val iconTint by animateColorAsState(
        if (selected) inkOn(spec.color) else MaterialTheme.colorScheme.onSurfaceVariant,
        tween(180),
        label = "tab_icon"
    )
    val lift by animateFloatAsState(
        if (selected) 1f else 0f,
        spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow),
        label = "tab_lift"
    )
    val labelColor = if (selected) accentText(spec.color) else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
                onClick = onClick
            )
            .semantics {
                this.selected = selected
                contentDescription = label
            }
            .testTag("tab_${spec.tab.name.lowercase()}")
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .widthIn(min = 60.dp)
                    .height(36.dp)
                    .graphicsLayer {
                        val s = 0.85f + 0.15f * lift
                        scaleX = s
                        scaleY = s
                    }
                    .background(pill, RoundedCornerShape(50)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    spec.icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier
                        .size(26.dp)
                        .graphicsLayer { translationY = -2.dp.toPx() * lift }
                )
            }
            if (badge > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 4.dp, y = (-4).dp)
                        .size(20.dp)
                        .background(Berry, CircleShape)
                        .testTag("quest_badge"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$badge",
                        style = MaterialTheme.typography.labelSmall,
                        color = inkOn(Berry),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = labelColor)
    }
}
