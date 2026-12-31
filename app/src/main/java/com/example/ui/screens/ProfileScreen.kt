package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.HubGameId
import com.example.game.PersianText
import com.example.game.RewardsManager
import com.example.game.SaveData
import com.example.ui.components.ChunkyButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassGameIcon
import com.example.ui.components.GlassProfileIcon
import com.example.ui.components.GlassSettingsIcon
import com.example.ui.components.WarmCartoonBackground
import com.example.ui.theme.LocalAppFontFamily
import com.example.ui.theme.LuminousTurquoise
import com.example.ui.theme.ModeCrosswordRose
import com.example.ui.theme.ModeDecoderEmerald
import com.example.ui.theme.ModePuzzleIndigo
import com.example.ui.theme.ModeTriviaGold
import com.example.ui.theme.NumericSemiBoldStyle
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SuccessGreen

@Composable
fun ProfileScreen(
    saveData: SaveData,
    totalClassicCompleted: Int,
    totalClassicCount: Int,
    totalStars: Int,
    onOpenSettings: () -> Unit
) {
    val attempts = saveData.stats.totalCorrect + saveData.stats.totalWrongAttempts
    val accuracy = if (attempts > 0) ((saveData.stats.totalCorrect * 100) / attempts) else 0
    val triviaAccuracy = if (saveData.stats.triviaAnswered > 0)
        (saveData.stats.triviaCorrect * 100) / saveData.stats.triviaAnswered else 0
    val achievements = RewardsManager.computeAchievements(saveData, totalClassicCompleted, totalStars)
    val unlockedBadges = achievements.count { it.isUnlocked }

    WarmCartoonBackground(accentBlob = RoyalPurple) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "پروفایل هوشمند",
                    fontFamily = LocalAppFontFamily.current,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    color = PremiumGold
                )
                GlassCard(
                    cornerRadius = 50.dp,
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("profile_settings_button")
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        GlassSettingsIcon(iconSize = 24.dp, accent = LuminousTurquoise)
                    }
                }
            }

            // Player Glass Hero Crest
            GlassCard(borderColor = PremiumGold.copy(alpha = 0.65f), modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        GlassProfileIcon(iconSize = 62.dp, accent = RoyalPurple)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "قهرمان هوش برنده • سطح ${PersianText.toPersianDigits(saveData.playerLevel)}",
                                fontFamily = LocalAppFontFamily.current,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "امتیاز کل: ${PersianText.toPersianDigits(saveData.stats.totalScore)} • تجربه کل: ${PersianText.toPersianDigits(saveData.xp)}",
                                style = NumericSemiBoldStyle.copy(fontSize = 12.5.sp),
                                color = LuminousTurquoise
                            )
                            com.example.game.ShopCatalog.getItemById(saveData.equippedAvatarId)?.let { badge ->
                                Text(
                                    text = "نشان: ${badge.titleFa}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PremiumGold
                                )
                            }
                        }
                    }
                    LinearProgressIndicator(
                        progress = { (saveData.xpInCurrentLevel / 250f).coerceIn(0f, 1f) },
                        color = PremiumGold,
                        trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                    )
                }
            }

            // Glass Stat Tiles
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile("ستاره‌ها", PersianText.toPersianDigits(totalStars), PremiumGold, Modifier.weight(1f))
                StatTile("دقت کلاسیک", "${PersianText.toPersianDigits(accuracy)}٪", SuccessGreen, Modifier.weight(1f))
                StatTile("نشان‌ها", "${PersianText.toPersianDigits(unlockedBadges)}/${PersianText.toPersianDigits(achievements.size)}", RoyalPurple, Modifier.weight(1f))
            }

            // Per-Game Records with custom 3D mini icons
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "عملکرد در بازی‌های هوش برنده",
                        fontFamily = LocalAppFontFamily.current,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    GameRecordRow(HubGameId.WORD_CONNECT, "اتصال حروف", "${PersianText.toPersianDigits(saveData.completedWordConnect.size)} مرحله", Color(0xFFF59E0B))
                    GameRecordRow(HubGameId.SUDOKU, "سودوکو ۹×۹", "${PersianText.toPersianDigits(saveData.completedSudokus.size)} جدول", Color(0xFF0EA5E9))
                    GameRecordRow(HubGameId.CROSSWORD, "جدول کلمات", "${PersianText.toPersianDigits(saveData.completedCrosswords.size)} جدول", ModeCrosswordRose)
                    GameRecordRow(HubGameId.PICTURE_PUZZLE, "پازل تصویری", "${PersianText.toPersianDigits(saveData.completedPuzzles.size)} پازل", ModePuzzleIndigo)
                    GameRecordRow(HubGameId.DECODER, "رمزگشا", "${PersianText.toPersianDigits(saveData.completedDecoders.size)} رمز", ModeDecoderEmerald)
                    GameRecordRow(HubGameId.TRIVIA, "اطلاعات عمومی (دقت ${PersianText.toPersianDigits(triviaAccuracy)}٪)", "رگبار: ${PersianText.toPersianDigits(saveData.stats.triviaBestStreak)}", ModeTriviaGold)
                    GameRecordRow(HubGameId.HIDDEN_LETTERS, "معماهای کلاسیک (۴ حالت)", "${PersianText.toPersianDigits(totalClassicCompleted)} از ${PersianText.toPersianDigits(totalClassicCount)}", PremiumGold)
                    GameRecordRow(
                        HubGameId.MEMORY_MATCH,
                        "چالش حافظه",
                        if (saveData.memoryBestMoves.isEmpty()) {
                            "هنوز بازی نشده"
                        } else {
                            "${PersianText.toPersianDigits(saveData.memoryBestMoves.size)} سطح • بهترین ${PersianText.toPersianDigits(saveData.memoryBestMoves.values.min())} حرکت"
                        },
                        Color(0xFFA855F7)
                    )
                    GameRecordRow(
                        HubGameId.SPOT_DIFFERENCE,
                        "پیدا کردن تفاوت‌ها",
                        "${PersianText.toPersianDigits(saveData.differenceCompleted.size)} از ${PersianText.toPersianDigits(com.example.game.DifferenceEngine.stageCount())} صحنه",
                        Color(0xFF14B8A6)
                    )
                    GameRecordRow(
                        HubGameId.BLITZ,
                        "مسابقه رکورد ۶۰ ثانیه",
                        if (saveData.blitzGamesPlayed == 0) {
                            "هنوز بازی نشده"
                        } else {
                            "بهترین ${PersianText.toPersianDigits(saveData.blitzBestScore)} • ${PersianText.toPersianDigits(saveData.blitzGamesPlayed)} بازی"
                        },
                        Color(0xFFF59E0B)
                    )
                }
            }

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = PremiumGold)
                        Text(
                            text = "خلاصه فعالیت",
                            fontFamily = LocalAppFontFamily.current,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    PlainRecordRow("حل بدون راهنما", "${PersianText.toPersianDigits(saveData.stats.totalNoHintWins)} بار", SuccessGreen)
                    PlainRecordRow("چالش‌های روزانه", "${PersianText.toPersianDigits(saveData.completedDailyDates.size)} روز", LuminousTurquoise)
                    PlainRecordRow("کل سکه کسب‌شده", PersianText.toPersianDigits(saveData.stats.totalCoinsEarned), PremiumGold)
                    PlainRecordRow("کل سکه مصرف‌شده", PersianText.toPersianDigits(saveData.stats.totalCoinsSpent), MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            ChunkyButton(
                text = "باز کردن تنظیمات گرافیکی و صوتی",
                icon = Icons.Rounded.Settings,
                onClick = onOpenSettings,
                containerColor = RoyalPurple,
                ledgeColor = Color(0xFF4C1D95),
                contentColor = Color.White,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    GlassCard(borderColor = color.copy(alpha = 0.55f), modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(Icons.Rounded.Star, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            Text(
                text = value,
                style = NumericSemiBoldStyle.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun GameRecordRow(gameId: HubGameId, title: String, value: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassGameIcon(gameId = gameId, iconSize = 28.dp)
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            text = value,
            style = NumericSemiBoldStyle.copy(fontSize = 13.sp),
            color = color
        )
    }
}

@Composable
private fun PlainRecordRow(title: String, value: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = value,
            style = NumericSemiBoldStyle.copy(fontSize = 13.sp),
            color = color
        )
    }
}
