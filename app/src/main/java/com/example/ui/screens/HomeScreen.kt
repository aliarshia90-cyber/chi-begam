package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.Explore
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
import com.example.game.LuckyWheelManager
import com.example.game.PersianText
import com.example.game.SaveData
import com.example.game.SudokuEngine
import com.example.game.ThemeMode
import com.example.game.WordConnectEngine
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
import com.example.ui.theme.LocalAppFontFamily
import com.example.ui.theme.LocalVisualConfig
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
    onOpenBlitz: () -> Unit = {}
) {
    val visual = LocalVisualConfig.current
    val fontFamily = LocalAppFontFamily.current
    val canClaimLogin = saveData.lastDailyRewardDate != dailyDateKey
    val canOpenChest = saveData.lastChestOpenDate != dailyDateKey
    val canSpinWheel = LuckyWheelManager.canSpinToday(saveData, dailyDateKey)
    val wordConnectDone = saveData.completedWordConnect.size
    val sudokuDone = saveData.completedSudokus.size
    val totalNewSolved = wordConnectDone + sudokuDone +
        saveData.completedCrosswords.size +
        saveData.completedPuzzles.size +
        saveData.completedDecoders.size

    val accentColor = when (visual.themeMode) {
        ThemeMode.NIGHT -> Color(0xFF22D3EE)
        ThemeMode.ADVENTURE -> Color(0xFF10B981)
        ThemeMode.MINIMAL -> MaterialTheme.colorScheme.primary
        else -> PremiumGold
    }

    WarmCartoonBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(if (visual.themeMode == ThemeMode.MINIMAL) 10.dp else 14.dp)
        ) {
            // Top Brand Header: هوش برنده (Hoosh-e Barandeh)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassLogoEmblem(iconSize = if (visual.themeMode == ThemeMode.MINIMAL) 42.dp else 48.dp)
                    Column {
                        Text(
                            text = "هوش برنده",
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = if (visual.themeMode == ThemeMode.MINIMAL) 22.sp else 24.sp,
                            color = visual.accentHeadlineColor
                        )
                        Text(
                            text = "Hoosh-e Barandeh • ${visual.themeMode.titleFa}",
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

            // Player Level & XP Strip (adapts geometry/density to active theme)
            GlassCard(borderColor = accentColor.copy(alpha = 0.55f), modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                    .clip(RoundedCornerShape(if (visual.themeMode == ThemeMode.MINIMAL) 8.dp else 10.dp))
                                    .background(Brush.linearGradient(listOf(accentColor, accentColor.copy(alpha = 0.72f)))),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = PersianText.toPersianDigits(saveData.playerLevel),
                                    style = NumericSemiBoldStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
                                    color = DeepNavy
                                )
                            }
                            Text(
                                text = if (visual.themeMode == ThemeMode.ADVENTURE) "مسیر قهرمان هوشمند" else "سطح بازیکن",
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "${PersianText.toPersianDigits(saveData.xpInCurrentLevel)} / ۲۵۰ تجربه",
                            style = NumericSemiBoldStyle.copy(fontSize = 12.5.sp),
                            color = if (visual.isDark) LuminousTurquoise else MaterialTheme.colorScheme.primary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (saveData.xpInCurrentLevel / 250f).coerceIn(0f, 1f) },
                        color = accentColor,
                        trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Text(
                        text = "اتصال حروف: ${PersianText.toPersianDigits(wordConnectDone)}/${PersianText.toPersianDigits(WordConnectEngine.STAGES.size)} • سودوکو: ${PersianText.toPersianDigits(sudokuDone)}/${PersianText.toPersianDigits(SudokuEngine.PUZZLES.size)} • کل معماهای حل‌شده: ${PersianText.toPersianDigits(totalNewSolved + totalClassicCompleted)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Flagship Hero Section — changes structure per theme!
            if (visual.themeMode == ThemeMode.MINIMAL) {
                // Minimal: crisp flat editorial card with no heavy photo overlay
                GlassCard(
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                    onClick = { onOpenGame(HubGameId.WORD_CONNECT) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_word_connect_hero")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        GlassGameIcon(gameId = HubGameId.WORD_CONNECT, iconSize = 56.dp)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "اتصال حروف فارسی",
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "چرخ دایره‌ای، خط اتصال زنده و ۲۴ مرحله پیشرونده",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "شروع", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                    }
                }
            } else {
                // Classic / Glass / Night / Adventure: full cinematic hero banner launching flagship Word Connect
                val heroShape = RoundedCornerShape(visual.cardCornerRadius)
                Surface(
                    shape = heroShape,
                    shadowElevation = visual.cardElevationDp,
                    color = DeepNavy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (visual.themeMode == ThemeMode.ADVENTURE) 190.dp else 178.dp)
                        .border(
                            visual.cardBorderWidthDp,
                            Brush.linearGradient(listOf(Color.White.copy(alpha = 0.45f), accentColor.copy(alpha = 0.72f))),
                            heroShape
                        )
                        .testTag("home_word_connect_hero")
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        val heroPreview = if (LocalInspectionMode.current) {
                            painterResource(id = R.drawable.img_home_hero_photo_1798436673461)
                        } else null
                        AsyncImage(
                            model = R.drawable.img_home_hero_photo_1798436673461,
                            contentDescription = "بنر اصلی هوش برنده",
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
                                        when (visual.themeMode) {
                                            ThemeMode.NIGHT -> listOf(Color(0xE6050816), Color(0xA61E1B4B), Color(0x30050816))
                                            ThemeMode.ADVENTURE -> listOf(Color(0xDC064E3B), Color(0x88047857), Color(0x28064E3B))
                                            else -> listOf(Color(0xD8070C1E), Color(0x991E1B4B), Color(0x28070C1E))
                                        }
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
                                    modifier = Modifier.border(1.dp, accentColor.copy(alpha = 0.75f), RoundedCornerShape(10.dp))
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    ) {
                                        if (visual.themeMode == ThemeMode.ADVENTURE) {
                                            Icon(Icons.Rounded.Explore, contentDescription = null, tint = accentColor, modifier = Modifier.size(14.dp))
                                        }
                                        Text(
                                            text = if (visual.themeMode == ThemeMode.ADVENTURE) "نقشه اصلی ماجراجویی" else "بازی اصلی • Word Connect",
                                            color = accentColor,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }
                                Text(
                                    text = "اتصال حروف فارسی",
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 22.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = "انگشت را روی دایره بکش، کلمات را کشف کن و پاداش بگیر!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFE2E8F0)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                ChunkyButton(
                                    text = "شروع اتصال حروف",
                                    icon = Icons.Rounded.PlayArrow,
                                    onClick = { onOpenGame(HubGameId.WORD_CONNECT) },
                                    containerColor = accentColor,
                                    ledgeColor = CoinGoldDark,
                                    contentColor = DeepNavy,
                                    modifier = Modifier.weight(1.25f),
                                    height = 46.dp,
                                    testTag = "home_play_word_connect"
                                )
                                ChunkyButton(
                                    text = "ادامه کلاسیک",
                                    onClick = onContinueClick,
                                    containerColor = Color.White.copy(alpha = 0.22f),
                                    ledgeColor = Color.Black.copy(alpha = 0.35f),
                                    contentColor = Color.White,
                                    modifier = Modifier.weight(0.95f),
                                    height = 46.dp,
                                    testTag = "home_continue_button"
                                )
                            }
                        }
                    }
                }
            }

            // Primary Dual Cards: Sudoku 9x9 + Daily Lucky Wheel (or vertical list in MINIMAL)
            if (visual.themeMode == ThemeMode.MINIMAL) {
                MinimalGameActionRow(
                    gameId = HubGameId.SUDOKU,
                    subtitle = "${PersianText.toPersianDigits(sudokuDone)}/${PersianText.toPersianDigits(SudokuEngine.PUZZLES.size)} جدول حل‌شده • پاسخ یکتا",
                    onClick = { onOpenGame(HubGameId.SUDOKU) },
                    testTag = "home_sudoku_card"
                )
                MinimalGameActionRow(
                    gameId = HubGameId.CROSSWORD,
                    subtitle = "${PersianText.toPersianDigits(saveData.completedCrosswords.size)} جدول روزنامه‌ای حل‌شده",
                    onClick = { onOpenGame(HubGameId.CROSSWORD) },
                    testTag = "home_crossword_card"
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassCard(
                        borderColor = Color(0xFF0EA5E9).copy(alpha = 0.72f),
                        onClick = { onOpenGame(HubGameId.SUDOKU) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_sudoku_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(13.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            GlassGameIcon(gameId = HubGameId.SUDOKU, iconSize = 42.dp)
                            Text(
                                text = "سودوکو ۹×۹",
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Text(
                                text = "${PersianText.toPersianDigits(sudokuDone)}/${PersianText.toPersianDigits(SudokuEngine.PUZZLES.size)} جدول چالشی",
                                style = NumericSemiBoldStyle.copy(fontSize = 11.5.sp),
                                color = Color(0xFF0EA5E9)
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
                                    modifier = Modifier.size(38.dp)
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
                                fontFamily = fontFamily,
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
            }

            // Rewards Alert Peek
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
                        GlassChestIcon(iconSize = 44.dp)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "جوایز امروز آماده دریافت است!",
                                fontFamily = fontFamily,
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

            // Daily Challenge Banner
            Surface(
                onClick = onOpenDaily,
                shape = RoundedCornerShape(visual.cardCornerRadius),
                color = DeepNavy,
                shadowElevation = visual.cardElevationDp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(98.dp)
                    .border(
                        visual.cardBorderWidthDp,
                        if (dailyCompletedToday) SuccessGreen.copy(alpha = 0.78f) else LuminousTurquoise.copy(alpha = 0.72f),
                        RoundedCornerShape(visual.cardCornerRadius)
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
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(SuccessGreen.copy(alpha = 0.28f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(28.dp))
                            }
                        } else {
                            GlassCalendarIcon(iconSize = 44.dp)
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "چالش روزانه آفلاین",
                                fontFamily = fontFamily,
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

            // Daily Intelligence & 60-second Personal Best Challenge
            Surface(
                onClick = onOpenBlitz,
                shape = RoundedCornerShape(visual.cardCornerRadius),
                color = DeepNavy,
                shadowElevation = visual.cardElevationDp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .border(
                        visual.cardBorderWidthDp,
                        PremiumGold.copy(alpha = 0.72f),
                        RoundedCornerShape(visual.cardCornerRadius)
                    )
                    .testTag("home_blitz_button")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AsyncImage(
                        model = R.drawable.img_mode_blitz,
                        contentDescription = "مسابقه رکورد ۶۰ ثانیه",
                        placeholder = painterResource(id = R.drawable.img_mode_blitz),
                        error = painterResource(id = R.drawable.img_mode_blitz),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.horizontalGradient(listOf(Color(0xE6070C1E), Color(0x991B1035), Color(0x33070C1E))))
                    )
                    Row(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(46.dp).clip(RoundedCornerShape(14.dp))
                                .background(PremiumGold.copy(alpha = 0.24f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(28.dp))
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "چالش هوش ۶۰ ثانیه‌ای",
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                            Text(
                                text = "به رکورد شخصی خود برسید و سکه بگیرید",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFDE68A)
                            )
                            if (saveData.blitzBestScore > 0) {
                                Text(
                                    text = "بهترین رکورد: ${PersianText.toPersianDigits(saveData.blitzBestScore)}",
                                    style = NumericSemiBoldStyle.copy(fontSize = 11.5.sp),
                                    color = SuccessGreen
                                )
                            }
                        }
                    }
                }
            }

            // Section Header: All Mind Games
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "مجموعه بازی‌های فکری هوش برنده",
                    fontFamily = fontFamily,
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

            val featuredGames = listOf(
                HubGameId.WORD_CONNECT,
                HubGameId.SUDOKU,
                HubGameId.MEMORY_MATCH,
                HubGameId.SPOT_DIFFERENCE,
                HubGameId.BLITZ,
                HubGameId.CROSSWORD,
                HubGameId.PICTURE_PUZZLE,
                HubGameId.TRIVIA,
                HubGameId.DECODER
            )

            if (visual.themeMode == ThemeMode.CLASSIC || visual.themeMode == ThemeMode.ADVENTURE) {
                // Classic / Adventure: playful 2-column arcade grid
                featuredGames.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { game ->
                            GlassCard(
                                borderColor = game.accentColor.copy(alpha = 0.65f),
                                onClick = { onOpenGame(game) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_quick_${game.name}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(13.dp),
                                    verticalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        GlassGameIcon(gameId = game, iconSize = 46.dp)
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = game.accentColor.copy(alpha = 0.18f)
                                        ) {
                                            Text(
                                                text = game.badgeFa,
                                                color = game.accentColor,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = game.titleFa,
                                        fontFamily = fontFamily,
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
                }
            } else {
                // Glass / Night / Minimal: sleek horizontal carousel
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(11.dp),
                    contentPadding = PaddingValues(end = 6.dp)
                ) {
                    items(featuredGames) { game ->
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
                                    fontFamily = fontFamily,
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
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun MinimalGameActionRow(
    gameId: HubGameId,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    GlassCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GlassGameIcon(gameId = gameId, iconSize = 42.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = gameId.titleFa,
                    fontFamily = LocalAppFontFamily.current,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = gameId.accentColor)
        }
    }
}
