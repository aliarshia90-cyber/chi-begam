package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.HubGameId
import com.example.game.PersianText
import com.example.game.SaveData
import com.example.ui.components.ChunkyButton
import com.example.ui.components.CoinPill
import com.example.ui.components.GlassCalendarIcon
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassChestIcon
import com.example.ui.components.GlassGameIcon
import com.example.ui.components.GlassLogoEmblem
import com.example.ui.components.GlassSettingsIcon
import com.example.ui.components.WarmCartoonBackground
import com.example.ui.theme.CoinGoldDark
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EstedadFontFamily
import com.example.ui.theme.LuminousTurquoise
import com.example.ui.theme.NumericSemiBoldStyle
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SuccessGreen

@Composable
fun HomeScreen(
    saveData: SaveData,
    totalClassicCompleted: Int,
    totalClassicCount: Int,
    dailyDateKey: String,
    dailyCompletedToday: Boolean,
    onContinueClick: () -> Unit,
    onOpenGame: (HubGameId) -> Unit,
    onOpenAllGames: () -> Unit,
    onOpenDaily: () -> Unit,
    onOpenLuckyWheel: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenRewards: () -> Unit,
    onOpenSettings: () -> Unit,
    totalMysteryChambers: Int = 20
) {
    val canClaimLogin = saveData.lastDailyRewardDate != dailyDateKey
    val canOpenChest = saveData.lastChestOpenDate != dailyDateKey
    val canSpinWheel = com.example.game.LuckyWheelManager.canSpinToday(saveData, dailyDateKey)
    val totalNewSolved = saveData.completedCrosswords.size +
        saveData.completedPuzzles.size +
        saveData.completedMazes.size +
        saveData.completedDecoders.size

    WarmCartoonBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Glass Brand Header with custom 3D Logo Emblem & 3D Coin Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassLogoEmblem(iconSize = 48.dp)
                    Column {
                        Text(
                            text = "چی می‌گه؟",
                            fontFamily = EstedadFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp,
                            color = PremiumGold
                        )
                        Text(
                            text = "مجموعه ۹ بازی فکری آفلاین",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CoinPill(coins = saveData.coins, onClick = onOpenShop)
                    GlassCard(
                        cornerRadius = 50.dp,
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("home_settings_button")
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            GlassSettingsIcon(iconSize = 24.dp, accent = LuminousTurquoise)
                        }
                    }
                }
            }

            // Glass Player Level & XP Strip
            GlassCard(borderColor = RoyalPurple.copy(alpha = 0.60f), modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Brush.linearGradient(listOf(PremiumGold, Color(0xFFD97706)))),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = PersianText.toPersianDigits(saveData.playerLevel),
                                    style = NumericSemiBoldStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
                                    color = DeepNavy
                                )
                            }
                            Text(
                                text = "سطح بازیکن",
                                fontFamily = EstedadFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "${PersianText.toPersianDigits(saveData.xpInCurrentLevel)} / ۲۵۰ تجربه",
                            style = NumericSemiBoldStyle.copy(fontSize = 12.5.sp),
                            color = LuminousTurquoise
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (saveData.xpInCurrentLevel / 250f).coerceIn(0f, 1f) },
                        color = PremiumGold,
                        trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.30f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Text(
                        text = "پیشرفت: ${PersianText.toPersianDigits(totalClassicCompleted)} از ${PersianText.toPersianDigits(totalClassicCount)} کلاسیک • ${PersianText.toPersianDigits(totalNewSolved)} مرحله بازی‌های جدید",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Glass Hero Continue Card
            Surface(
                shape = RoundedCornerShape(26.dp),
                shadowElevation = 10.dp,
                color = DeepNavy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(178.dp)
                    .border(
                        1.4.dp,
                        Brush.linearGradient(listOf(Color.White.copy(alpha = 0.45f), PremiumGold.copy(alpha = 0.55f))),
                        RoundedCornerShape(26.dp)
                    )
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    val heroPreview = if (LocalInspectionMode.current) {
                        painterResource(id = R.drawable.img_home_hero_photo_1798436673461)
                    } else null
                    AsyncImage(
                        model = R.drawable.img_home_hero_photo_1798436673461,
                        contentDescription = "بنر اصلی چی می‌گه؟",
                        placeholder = heroPreview,
                        error = heroPreview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xD8070C1E),
                                        Color(0x991E1B4B),
                                        Color(0x28070C1E)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White.copy(alpha = 0.16f),
                                modifier = Modifier.border(1.dp, PremiumGold.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                            ) {
                                Text(
                                    text = "چالش ذهن • آفلاین",
                                    color = PremiumGold,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = "ادامه ماجراجویی معمایی",
                                fontFamily = EstedadFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = Color.White
                            )
                            Text(
                                text = "۵۱۰ مرحله و سؤال علمی در ۷ سطح سختی",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE2E8F0)
                            )
                        }
                        ChunkyButton(
                            text = "ادامه بازی",
                            icon = Icons.Rounded.PlayArrow,
                            onClick = onContinueClick,
                            containerColor = PremiumGold,
                            ledgeColor = CoinGoldDark,
                            contentColor = DeepNavy,
                            modifier = Modifier.width(172.dp),
                            height = 46.dp,
                            testTag = "home_continue_button"
                        )
                    }
                }
            }

            // Quick Access Row: Mystery Labyrinth & Daily Lucky Wheel
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassCard(
                    borderColor = LuminousTurquoise.copy(alpha = 0.72f),
                    onClick = { onOpenGame(HubGameId.MAZE) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_mystery_labyrinth_card")
                ) {
                    Column(
                        modifier = Modifier.padding(13.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        GlassGameIcon(gameId = HubGameId.MAZE, iconSize = 40.dp)
                        Text(
                            text = "هزارتو و معماها",
                            fontFamily = EstedadFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${PersianText.toPersianDigits(saveData.completedMysteryChambers.size)}/${PersianText.toPersianDigits(totalMysteryChambers)} اتاق فتح‌شده",
                            style = NumericSemiBoldStyle.copy(fontSize = 11.5.sp),
                            color = LuminousTurquoise
                        )
                    }
                }

                GlassCard(
                    borderColor = if (canSpinWheel) PremiumGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                    backgroundColor = if (canSpinWheel) PremiumGold.copy(alpha = 0.12f) else null,
                    onClick = onOpenLuckyWheel,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_lucky_wheel_card")
                ) {
                    Column(
                        modifier = Modifier.padding(13.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "گردونه شانس",
                                tint = PremiumGold,
                                modifier = Modifier.size(36.dp)
                            )
                            if (canSpinWheel) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = PremiumGold.copy(alpha = 0.25f)
                                ) {
                                    Text(
                                        text = "رایگان!",
                                        color = PremiumGold,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "گردونه شانس روزانه",
                            fontFamily = EstedadFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (canSpinWheel) "چرخش امروز آماده است" else "فردا دوباره امتحان کنید",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (canSpinWheel) PremiumGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Rewards Alert Peek with 3D Chest Icon
            if (canClaimLogin || canOpenChest) {
                GlassCard(
                    borderColor = PremiumGold.copy(alpha = 0.78f),
                    onClick = onOpenRewards,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_rewards_peek")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GlassChestIcon(iconSize = 46.dp)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "جوایز امروز آماده دریافت است!",
                                fontFamily = EstedadFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = buildList {
                                    if (canClaimLogin) add("پاداش حضور روزانه")
                                    if (canOpenChest) add("صندوقچه اسرارآمیز")
                                }.joinToString(" • "),
                                style = MaterialTheme.typography.bodySmall,
                                color = PremiumGold
                            )
                        }
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = PremiumGold)
                    }
                }
            }

            // Daily Challenge Glass Card
            Surface(
                onClick = onOpenDaily,
                shape = RoundedCornerShape(22.dp),
                color = DeepNavy,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .border(
                        1.4.dp,
                        if (dailyCompletedToday) SuccessGreen.copy(alpha = 0.78f) else LuminousTurquoise.copy(alpha = 0.72f),
                        RoundedCornerShape(22.dp)
                    )
                    .testTag("home_daily_button")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    val dailyPreview = if (LocalInspectionMode.current) {
                        painterResource(id = R.drawable.img_daily_banner_photo_1798436674231)
                    } else null
                    AsyncImage(
                        model = R.drawable.img_daily_banner_photo_1798436674231,
                        contentDescription = "چالش روزانه",
                        placeholder = dailyPreview,
                        error = dailyPreview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.horizontalGradient(listOf(Color(0xD6070C1E), Color(0x70134E4A))))
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (dailyCompletedToday) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(SuccessGreen.copy(alpha = 0.28f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(28.dp))
                            }
                        } else {
                            GlassCalendarIcon(iconSize = 46.dp)
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "چالش روزانه آفلاین",
                                fontFamily = EstedadFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                            Text(
                                text = if (dailyCompletedToday) "امروز تکمیل شد!" else "+۲۰ سکه و ۸۰ تجربه جایزه",
                                style = NumericSemiBoldStyle.copy(fontSize = 12.5.sp),
                                color = if (dailyCompletedToday) SuccessGreen else Color(0xFFCCFBF1)
                            )
                        }
                    }
                }
            }

            // Large Category Cards: 5 New Pro Games
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "بازی‌های ویژه نسخه حرفه‌ای",
                    fontFamily = EstedadFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Surface(
                    onClick = onOpenAllGames,
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Transparent,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                        Text(
                            text = "مشاهده همه",
                            color = LuminousTurquoise,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            val newGames = listOf(
                HubGameId.CROSSWORD,
                HubGameId.PICTURE_PUZZLE,
                HubGameId.MAZE,
                HubGameId.DECODER,
                HubGameId.TRIVIA
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(11.dp),
                contentPadding = PaddingValues(end = 6.dp)
            ) {
                items(newGames) { game ->
                    GlassCard(
                        borderColor = game.accentColor.copy(alpha = 0.62f),
                        onClick = { onOpenGame(game) },
                        modifier = Modifier
                            .width(146.dp)
                            .testTag("home_quick_${game.name}")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            GlassGameIcon(gameId = game, iconSize = 50.dp)
                            Text(
                                text = game.titleFa,
                                fontFamily = EstedadFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = game.subtitleFa,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
