package com.kanapath.app.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kanapath.app.audio.JapaneseAudioManager
import com.kanapath.app.data.model.UserProgress
import com.kanapath.app.ui.components.DuoButton
import com.kanapath.app.ui.components.DuoCard3D
import com.kanapath.app.ui.components.PiplupMascot
import com.kanapath.app.ui.components.PiplupMood
import com.kanapath.app.ui.theme.BeakGold
import com.kanapath.app.ui.theme.BeakGoldShadow
import com.kanapath.app.ui.theme.CardinalRed
import com.kanapath.app.ui.theme.CardinalRedShadow
import com.kanapath.app.ui.theme.LocalPenguinColors
import com.kanapath.app.ui.theme.PiplupBlue
import com.kanapath.app.ui.theme.PiplupBlueShadow
import com.kanapath.app.ui.theme.PiplupCobalt
import com.kanapath.app.ui.theme.PiplupCobaltShadow

@Composable
fun PracticeScreen(
    dueSrsCount: Int,
    mistakeCount: Int,
    masteredChars: Int,
    streak: Int,
    dailyXpEarned: Int,
    dailyXpGoal: Int,
    hearts: Int,
    audioManager: JapaneseAudioManager,
    onRefillHearts: () -> Unit,
    onStartDueSrsReview: () -> Unit,
    onStartMistakesReview: () -> Unit,
    onStartMixedReview: () -> Unit,
    onStartListeningDrill: () -> Unit,
    onStartSpeedMatch: () -> Unit
) {
    val colors = LocalPenguinColors.current
    val safeGoal = dailyXpGoal.coerceAtLeast(1)
    val dailyFraction = (dailyXpEarned.toFloat() / safeGoal.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PiplupMascot(size = 48.dp, mood = PiplupMood.ENCOURAGING)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = "Practice", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "$streak day streak · $masteredChars characters mastered",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.subtleText
                )
            }
        }
        HorizontalDivider(color = colors.cardBorder, thickness = 1.5.dp)

        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.recessedBackground)
                        .border(1.5.dp, colors.cardBorder, RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Today's XP Goal",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "$dailyXpEarned / $safeGoal XP",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (dailyXpEarned >= safeGoal) colors.accessibleGoldText else colors.accessibleBlueText
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { dailyFraction },
                        modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(999.dp)),
                        color = if (dailyXpEarned >= safeGoal) BeakGold else PiplupBlue,
                        trackColor = colors.cardBorder,
                        strokeCap = StrokeCap.Round
                    )
                    if (hearts < UserProgress.MAX_HEARTS) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Favorite, contentDescription = null, tint = colors.accessibleRedText, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "$hearts / ${UserProgress.MAX_HEARTS} hearts left",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.subtleText
                                )
                            }
                            DuoButton(
                                text = "REFILL",
                                onClick = {
                                    audioManager.playCorrect()
                                    onRefillHearts()
                                },
                                lipHeight = 2.dp
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "DAILY REVIEW",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.subtleText
                )
            }

            item {
                val hasDue = dueSrsCount > 0
                PracticeActionCard(
                    title = "Spaced Repetition",
                    subtitle = if (hasDue) {
                        "Items scheduled for review today before they fade."
                    } else {
                        "No items due today — complete lessons to build your SRS deck."
                    },
                    badgeText = if (hasDue) {
                        if (dueSrsCount == 1) "1 due" else "$dueSrsCount due"
                    } else {
                        "Up to date"
                    },
                    badgeColor = colors.accessibleBlueText,
                    icon = Icons.Rounded.Schedule,
                    accentColor = PiplupBlue,
                    accentShadow = PiplupBlueShadow,
                    iconTint = Color.White,
                    enabled = hasDue,
                    onClick = {
                        audioManager.playTap()
                        onStartDueSrsReview()
                    }
                )
            }

            item {
                val hasMistakes = mistakeCount > 0
                PracticeActionCard(
                    title = "Mistakes Review",
                    subtitle = if (hasMistakes) {
                        "Revisit words and sentences you missed earlier."
                    } else {
                        "No missed exercises right now — great accuracy!"
                    },
                    badgeText = if (hasMistakes) {
                        if (mistakeCount == 1) "1 item" else "$mistakeCount items"
                    } else {
                        "Clear"
                    },
                    badgeColor = if (hasMistakes) colors.accessibleRedText else colors.accessibleBlueText,
                    icon = if (hasMistakes) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle,
                    accentColor = if (hasMistakes) CardinalRed else PiplupBlue,
                    accentShadow = if (hasMistakes) CardinalRedShadow else PiplupBlueShadow,
                    iconTint = Color.White,
                    enabled = hasMistakes,
                    onClick = {
                        audioManager.playTap()
                        onStartMistakesReview()
                    }
                )
            }

            item {
                PracticeActionCard(
                    title = "Mixed Review",
                    subtitle = "Fresh shuffled questions across all lessons — no hearts lost.",
                    badgeText = "+20 XP",
                    badgeColor = colors.accessibleBlueText,
                    icon = Icons.Rounded.AutoAwesome,
                    accentColor = PiplupCobalt,
                    accentShadow = PiplupCobaltShadow,
                    iconTint = Color.White,
                    onClick = {
                        audioManager.playTap()
                        onStartMixedReview()
                    }
                )
            }

            item {
                PracticeActionCard(
                    title = "Listening Practice",
                    subtitle = "Train your ear with spoken Japanese phrases.",
                    badgeText = "+15 XP",
                    badgeColor = colors.accessibleBlueText,
                    icon = Icons.Rounded.Headphones,
                    accentColor = PiplupBlue,
                    accentShadow = PiplupBlueShadow,
                    iconTint = Color.White,
                    onClick = {
                        audioManager.playTap()
                        onStartListeningDrill()
                    }
                )
            }

            item {
                PracticeActionCard(
                    title = "Quick Match",
                    subtitle = "Pair Japanese characters and words with their meanings.",
                    badgeText = "+20 XP",
                    badgeColor = colors.accessibleGoldText,
                    icon = Icons.Rounded.Bolt,
                    accentColor = BeakGold,
                    accentShadow = BeakGoldShadow,
                    iconTint = Color(0xFF1E293B),
                    onClick = {
                        audioManager.playTap()
                        onStartSpeedMatch()
                    }
                )
            }
            }
        }
    }
}

@Composable
private fun PracticeActionCard(
    title: String,
    subtitle: String,
    badgeText: String,
    badgeColor: Color,
    icon: ImageVector,
    accentColor: Color,
    accentShadow: Color,
    iconTint: Color,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val colors = LocalPenguinColors.current

    DuoCard3D(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.alpha(if (enabled) 1f else 0.7f),
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(52.dp)) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(top = 3.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accentShadow)
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 3.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accentColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(26.dp))
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = badgeColor
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.subtleText
                )
            }

            if (enabled) {
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.subtleText)
            }
        }
    }
}
