package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.AchievementDef
import com.example.game.MissionDef
import com.example.game.PersianText
import com.example.game.RewardsManager
import com.example.game.SaveData
import com.example.ui.components.ChunkyButton
import com.example.ui.components.CoinPill
import com.example.ui.components.GlassCalendarIcon
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassChestIcon
import com.example.ui.components.GlassRewardsIcon
import com.example.ui.components.WarmCartoonBackground
import com.example.ui.theme.CoinGoldDark
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EstedadFontFamily
import com.example.ui.theme.LocalVisualConfig
import com.example.ui.theme.LuminousTurquoise
import com.example.ui.theme.NumericSemiBoldStyle
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SuccessGreen

@Composable
fun RewardsScreen(
    saveData: SaveData,
    todayDateKey: String,
    totalClassicCompleted: Int,
    totalStars: Int,
    onClaimDailyLogin: () -> Unit,
    onOpenChest: () -> Unit,
    onClaimMission: (MissionDef) -> Unit,
    onClaimAchievement: (AchievementDef) -> Unit,
    onOpenLuckyWheel: () -> Unit,
    onOpenShop: () -> Unit
) {
    val visual = LocalVisualConfig.current
    val canClaimLogin = saveData.lastDailyRewardDate != todayDateKey
    val canOpenChest = saveData.lastChestOpenDate != todayDateKey
    val missions = RewardsManager.computeMissions(saveData, totalClassicCompleted)
    val achievements = RewardsManager.computeAchievements(saveData, totalClassicCompleted, totalStars)

    val pulseScale = if (canOpenChest && visual.animationIntensity > 0.05f) {
        val transition = rememberInfiniteTransition(label = "chest_pulse")
        val anim by transition.animateFloat(
            initialValue = 1f,
            targetValue = 1f + (0.06f * visual.animationIntensity),
            animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
            label = "chest_scale"
        )
        anim
    } else 1f

    WarmCartoonBackground(accentBlob = PremiumGold) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassRewardsIcon(iconSize = 32.dp, accent = PremiumGold)
                    Column {
                        Text(
                            text = "جوایز و دستاوردها",
                            fontFamily = EstedadFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 23.sp,
                            color = PremiumGold
                        )
                        Text(
                            text = "زنجیره حضور: ${PersianText.toPersianDigits(saveData.dailyLoginStreak)} روز",
                            style = NumericSemiBoldStyle.copy(fontSize = 12.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                CoinPill(coins = saveData.coins, onClick = onOpenShop)
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    val canSpin = com.example.game.LuckyWheelManager.canSpinToday(saveData, todayDateKey)
                    GlassCard(
                        borderColor = if (canSpin) PremiumGold else LuminousTurquoise.copy(alpha = 0.45f),
                        backgroundColor = if (canSpin) PremiumGold.copy(alpha = 0.14f) else null,
                        onClick = onOpenLuckyWheel,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            GlassRewardsIcon(iconSize = 40.dp, accent = if (canSpin) PremiumGold else LuminousTurquoise)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "گردونه شانس روزانه (رایگان)",
                                    fontFamily = EstedadFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (canSpin) "امروز می‌توانید رایگان بچرخانید و سکه، راهنما یا پوسته ببرید!" else "جایزه امروز دریافت شده • فردا برگردید",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (canSpin) PremiumGold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                        GlassCard(
                            borderColor = if (canClaimLogin) PremiumGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                if (canClaimLogin) {
                                    GlassCalendarIcon(iconSize = 46.dp)
                                } else {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(42.dp))
                                }
                                Text(
                                    text = "حضور روزانه",
                                    fontFamily = EstedadFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "+${PersianText.toPersianDigits(RewardsManager.DAILY_LOGIN_REWARD)} سکه",
                                    style = NumericSemiBoldStyle.copy(fontSize = 13.sp),
                                    color = PremiumGold
                                )
                                ChunkyButton(
                                    text = if (canClaimLogin) "دریافت" else "گرفته شد",
                                    enabled = canClaimLogin,
                                    onClick = onClaimDailyLogin,
                                    containerColor = PremiumGold,
                                    ledgeColor = CoinGoldDark,
                                    contentColor = DeepNavy,
                                    height = 42.dp,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "claim_daily_login_button"
                                )
                            }
                        }

                        GlassCard(
                            borderColor = if (canOpenChest) RoyalPurple else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                GlassChestIcon(
                                    iconSize = 46.dp,
                                    modifier = Modifier.graphicsLayer {
                                        scaleX = pulseScale
                                        scaleY = pulseScale
                                    }
                                )
                                Text(
                                    text = "صندوقچه اسرارآمیز",
                                    fontFamily = EstedadFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "+${PersianText.toPersianDigits(RewardsManager.CHEST_BASE_COINS)} سکه و راهنما",
                                    style = NumericSemiBoldStyle.copy(fontSize = 12.5.sp),
                                    color = LuminousTurquoise
                                )
                                ChunkyButton(
                                    text = if (canOpenChest) "باز کردن" else "باز شد",
                                    enabled = canOpenChest,
                                    onClick = onOpenChest,
                                    containerColor = RoyalPurple,
                                    ledgeColor = Color(0xFF4C1D95),
                                    contentColor = Color.White,
                                    height = 42.dp,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "open_mystery_chest_button"
                                )
                            }
                        }
                    }
                }

                item {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Flag, contentDescription = null, tint = LuminousTurquoise)
                        Text(
                            text = "مأموریت‌های فعال",
                            fontFamily = EstedadFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
                items(missions, key = { it.id }) { m ->
                    val claimed = m.id in saveData.claimedMissions
                    RewardProgressCard(
                        title = m.titleFa,
                        description = m.descriptionFa,
                        progress = m.progress,
                        target = m.target,
                        coinReward = m.coinReward,
                        xpReward = m.xpReward,
                        unlocked = m.isCompleted,
                        claimed = claimed,
                        accent = LuminousTurquoise,
                        onClaim = { onClaimMission(m) }
                    )
                }

                item {
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = PremiumGold)
                        Text(
                            text = "نشان‌ها و افتخارات",
                            fontFamily = EstedadFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
                items(achievements, key = { it.id }) { ach ->
                    val claimed = ach.id in saveData.claimedAchievements
                    RewardProgressCard(
                        title = ach.titleFa,
                        description = ach.descriptionFa,
                        progress = ach.progress,
                        target = ach.target,
                        coinReward = ach.coinReward,
                        xpReward = ach.xpReward,
                        unlocked = ach.isUnlocked,
                        claimed = claimed,
                        accent = PremiumGold,
                        onClaim = { onClaimAchievement(ach) }
                    )
                }
                item { Spacer(Modifier.height(14.dp)) }
            }
        }
    }
}

@Composable
private fun RewardProgressCard(
    title: String,
    description: String,
    progress: Int,
    target: Int,
    coinReward: Int,
    xpReward: Int,
    unlocked: Boolean,
    claimed: Boolean,
    accent: Color,
    onClaim: () -> Unit
) {
    GlassCard(
        borderColor = when {
            claimed -> SuccessGreen.copy(alpha = 0.55f)
            unlocked -> accent
            else -> null
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontFamily = EstedadFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (claimed) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = "دریافت شده", tint = SuccessGreen, modifier = Modifier.size(22.dp))
                } else {
                    Surface(shape = RoundedCornerShape(9.dp), color = accent.copy(alpha = 0.20f)) {
                        Text(
                            text = "+${PersianText.toPersianDigits(coinReward)} سکه • +${PersianText.toPersianDigits(xpReward)} تجربه",
                            color = accent,
                            style = NumericSemiBoldStyle.copy(fontSize = 11.5.sp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LinearProgressIndicator(
                    progress = { (progress.toFloat() / target.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) },
                    color = if (claimed) SuccessGreen else accent,
                    trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f),
                    modifier = Modifier
                        .weight(1f)
                        .height(7.dp)
                        .clip(RoundedCornerShape(50))
                )
                Text(
                    text = "${PersianText.toPersianDigits(progress.coerceAtMost(target))}/${PersianText.toPersianDigits(target)}",
                    style = NumericSemiBoldStyle.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (unlocked && !claimed) {
                ChunkyButton(
                    text = "دریافت جایزه",
                    onClick = onClaim,
                    containerColor = accent,
                    ledgeColor = if (accent == PremiumGold) CoinGoldDark else Color(0xFF0F766E),
                    contentColor = DeepNavy,
                    height = 42.dp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
