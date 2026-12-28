package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Anchor
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.FlutterDash
import androidx.compose.material.icons.rounded.Forest
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Phishing
import androidx.compose.material.icons.rounded.Redeem
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Umbrella
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material.icons.rounded.AddRoad
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.RiceBowl
import androidx.compose.material.icons.rounded.SetMeal
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.CoinManager
import com.example.game.PersianText
import com.example.game.VisualPanelData
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldDark
import com.example.ui.theme.CoinGoldSoft
import com.example.ui.theme.LocalVisualConfig

@Composable
fun VisualClueRow(
    visuals: List<VisualPanelData>,
    bonusVisual: VisualPanelData?,
    bonusVisualUnlocked: Boolean,
    onUnlockBonusClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            visuals.forEachIndexed { idx, panel ->
                VisualTileCard(
                    panel = panel,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 3.dp)
                )
                if (idx < visuals.lastIndex && panel.connector.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .border(2.dp, MaterialTheme.colorScheme.outline, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = panel.connector,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }

        if (bonusVisual != null) {
            AnimatedVisibility(
                visible = bonusVisualUnlocked,
                enter = expandVertically(spring()) + fadeIn()
            ) {
                val accent = parseSafeColor(bonusVisual.colorHex)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = accent.copy(alpha = 0.14f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(accent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = visualIconFor(bonusVisual.icon),
                                contentDescription = bonusVisual.label,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "تصویر کمکی",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent
                            )
                            Text(
                                text = bonusVisual.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (!bonusVisualUnlocked) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CoinGoldSoft,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .border(1.5.dp, CoinGold, RoundedCornerShape(14.dp))
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onUnlockBonusClick)
                        .testTag("unlock_bonus_visual_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = CoinGoldDark,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "باز کردن تصویر کمکی (${PersianText.toPersianDigits(CoinManager.COST_SHOW_CLUE)} سکه یا ۱ سرنخ)",
                            style = MaterialTheme.typography.labelLarge,
                            color = CoinGoldDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VisualTileCard(
    panel: VisualPanelData,
    modifier: Modifier = Modifier
) {
    val visual = LocalVisualConfig.current
    val accent = parseSafeColor(panel.colorHex)
    val surfaceColor = MaterialTheme.colorScheme.surface
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = surfaceColor,
        shadowElevation = 4.dp,
        modifier = modifier
            .border(2.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            accent.copy(alpha = if (visual.isDark) 0.25f else 0.16f),
                            surfaceColor
                        )
                    )
                )
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                accent.copy(alpha = 0.9f),
                                accent
                            )
                        )
                    )
                    .border(2.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = visualIconFor(panel.icon),
                    contentDescription = panel.label,
                    tint = Color.White,
                    modifier = Modifier.size(34.dp)
                )
            }
            if (panel.label.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = panel.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun parseSafeColor(hex: String): Color = try {
    Color(android.graphics.Color.parseColor(hex))
} catch (_: Exception) {
    Color(0xFF0D9488)
}

fun visualIconFor(key: String): ImageVector = when (key.uppercase()) {
    "SUN" -> Icons.Rounded.WbSunny
    "MOON", "NIGHT" -> Icons.Rounded.Bedtime
    "STAR" -> Icons.Rounded.Star
    "FLOWER" -> Icons.Rounded.LocalFlorist
    "HONEY" -> Icons.Rounded.Spa
    "TEA" -> Icons.Rounded.LocalCafe
    "DIAMOND" -> Icons.Rounded.Diamond
    "RAIN" -> Icons.Rounded.Umbrella
    "PALETTE" -> Icons.Rounded.Palette
    "WATER" -> Icons.Rounded.WaterDrop
    "DROP_STAR" -> Icons.Rounded.Opacity
    "HEART" -> Icons.Rounded.Favorite
    "WAVES" -> Icons.Rounded.Waves
    "SMILE" -> Icons.Rounded.SentimentVerySatisfied
    "FISH" -> Icons.Rounded.Phishing
    "EYE" -> Icons.Rounded.RemoveRedEye
    "SHIELD" -> Icons.Rounded.Shield
    "FIRE" -> Icons.Rounded.LocalFireDepartment
    "HOME" -> Icons.Rounded.Home
    "MILK" -> Icons.Rounded.Science
    "BOWL" -> Icons.Rounded.RiceBowl
    "CLOCK" -> Icons.Rounded.Schedule
    "COIN" -> Icons.Rounded.MonetizationOn
    "CROWN" -> Icons.Rounded.WorkspacePremium
    "BOOK" -> Icons.Rounded.MenuBook
    "KEY" -> Icons.Rounded.Key
    "LOCK" -> Icons.Rounded.Lock
    "SNOW" -> Icons.Rounded.AcUnit
    "SHIP" -> Icons.Rounded.DirectionsBoat
    "WIND" -> Icons.Rounded.Air
    "ANCHOR" -> Icons.Rounded.Anchor
    "TREE" -> Icons.Rounded.Forest
    "APPLE" -> Icons.Rounded.Grain
    "BULB" -> Icons.Rounded.Lightbulb
    "ROAD" -> Icons.Rounded.AddRoad
    "COMPASS" -> Icons.Rounded.Explore
    "TROPHY" -> Icons.Rounded.EmojiEvents
    "MOUNTAIN" -> Icons.Rounded.Landscape
    "BOLT" -> Icons.Rounded.Bolt
    "BIRD" -> Icons.Rounded.FlutterDash
    "LEAF" -> Icons.Rounded.Eco
    "GIFT" -> Icons.Rounded.Redeem
    "MUSIC" -> Icons.Rounded.MusicNote
    "PLANE" -> Icons.Rounded.Flight
    "CAMERA" -> Icons.Rounded.CameraAlt
    "BELL" -> Icons.Rounded.NotificationsActive
    "SPARKLE" -> Icons.Rounded.AutoAwesome
    else -> Icons.Rounded.SetMeal
}
