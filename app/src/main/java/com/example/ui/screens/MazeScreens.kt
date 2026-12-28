package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.CoinManager
import com.example.game.GameViewModel
import com.example.game.InspectableClue
import com.example.game.MysteryChamber
import com.example.game.MysteryDifficulty
import com.example.game.MysteryLabyrinthRepository
import com.example.game.PersianText
import com.example.game.SaveData
import com.example.ui.components.ChunkyButton
import com.example.ui.components.GameTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.WarmCartoonBackground
import com.example.ui.theme.CoinGoldDark
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.LuminousTurquoise
import com.example.ui.theme.ModeMazeCyan
import com.example.ui.theme.NumericSemiBoldStyle
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenDark
import com.example.ui.theme.VazirmatnFontFamily
import kotlinx.coroutines.delay

private fun chamberBackdropRes(backdropKey: String): Int = when (backdropKey) {
    "DAILY_JOURNAL" -> R.drawable.img_daily_banner_photo_1798436674231
    "PERSIAN_MOSAIC" -> R.drawable.img_puzzle_persian_mosaic_1798436675355
    "SHOP_VAULT" -> R.drawable.img_shop_banner_photo_1798436674534
    "VICTORY_TROPHY" -> R.drawable.img_victory_trophy_photo_1798436675096
    else -> R.drawable.img_home_hero_photo_1798436673461
}

private fun clueVectorIcon(key: String): ImageVector = when (key) {
    "BOOK" -> Icons.Rounded.AutoStories
    "HOURGLASS" -> Icons.Rounded.HourglassEmpty
    "STAR" -> Icons.Rounded.Star
    "PATTERN" -> Icons.Rounded.Psychology
    "FRAME" -> Icons.Rounded.Visibility
    "COMPASS" -> Icons.Rounded.Explore
    "MAIL" -> Icons.Rounded.Mail
    "DIAMOND" -> Icons.Rounded.Diamond
    "LIGHT" -> Icons.Rounded.Lightbulb
    "CHEST" -> Icons.Rounded.Inventory2
    "CLOCK" -> Icons.Rounded.Schedule
    "KEY" -> Icons.Rounded.Key
    "SCALE" -> Icons.Rounded.Balance
    "COIN" -> Icons.Rounded.MonetizationOn
    "PERSON" -> Icons.Rounded.Person
    else -> Icons.Rounded.Search
}

@Composable
fun MysteryLabyrinthHubScreen(
    chambers: List<MysteryChamber>,
    saveData: SaveData,
    onBack: () -> Unit,
    onShopClick: () -> Unit,
    onOpenChamber: (Int) -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedDifficulty by remember { mutableStateOf<MysteryDifficulty?>(null) }
    val filtered = remember(chambers, selectedDifficulty) {
        if (selectedDifficulty == null) chambers else chambers.filter { it.difficulty == selectedDifficulty }
    }
    val completedCount = chambers.count { it.id in saveData.completedMysteryChambers }
    val overallProgress = if (chambers.isNotEmpty()) completedCount.toFloat() / chambers.size else 0f

    WarmCartoonBackground(accentBlob = ModeMazeCyan) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                title = "هزارتوی معماها",
                subtitle = "${PersianText.toPersianDigits(completedCount)} از ${PersianText.toPersianDigits(chambers.size)} اتاق فتح شده",
                coins = saveData.coins,
                onBack = onBack,
                onCoinClick = onShopClick
            )

            // Difficulty Filter Strip
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    val active = selectedDifficulty == null
                    Surface(
                        onClick = { selectedDifficulty = null },
                        shape = RoundedCornerShape(14.dp),
                        color = if (active) PremiumGold else Color.White.copy(alpha = 0.08f),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                            Text(
                                text = "همه",
                                fontFamily = VazirmatnFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (active) DeepNavy else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                items(MysteryDifficulty.entries) { diff ->
                    val active = selectedDifficulty == diff
                    Surface(
                        onClick = { selectedDifficulty = diff },
                        shape = RoundedCornerShape(14.dp),
                        color = if (active) diff.color else Color.White.copy(alpha = 0.08f),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .border(1.dp, diff.color.copy(alpha = if (active) 1f else 0.4f), RoundedCornerShape(14.dp))
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                            Text(
                                text = diff.titleFa,
                                fontFamily = VazirmatnFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (active) DeepNavy else diff.color
                            )
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Overall Progress Banner
                item {
                    GlassCard(borderColor = ModeMazeCyan.copy(alpha = 0.55f), modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "۱۰ گونه معمای ترکیبی و چندلایه",
                                    fontFamily = VazirmatnFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${PersianText.toPersianDigits((overallProgress * 100).toInt())}٪",
                                    style = NumericSemiBoldStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                                    color = LuminousTurquoise
                                )
                            }
                            LinearProgressIndicator(
                                progress = { overallProgress },
                                color = LuminousTurquoise,
                                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                            Text(
                                text = "اشیای هر اتاق را بررسی کنید، سرنخ‌ها را کنار هم بگذارید و قفل‌های زنجیره‌ای را باز کنید.",
                                fontFamily = VazirmatnFontFamily,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                items(filtered, key = { it.id }) { chamber ->
                    val done = chamber.id in saveData.completedMysteryChambers
                    val unlocked = MysteryLabyrinthRepository.isChamberUnlocked(chamber, chambers, saveData.completedMysteryChambers)
                    val resId = chamberBackdropRes(chamber.backdropKey)
                    val preview = if (LocalInspectionMode.current) painterResource(resId) else null

                    Surface(
                        onClick = { if (unlocked) onOpenChamber(chamber.id) },
                        shape = RoundedCornerShape(22.dp),
                        color = DeepNavy,
                        shadowElevation = 8.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(112.dp)
                            .border(
                                1.3.dp,
                                when {
                                    done -> SuccessGreen.copy(alpha = 0.78f)
                                    unlocked -> chamber.type.accent.copy(alpha = 0.65f)
                                    else -> Color.White.copy(alpha = 0.16f)
                                },
                                RoundedCornerShape(22.dp)
                            )
                            .testTag("mystery_chamber_${chamber.id}")
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            AsyncImage(
                                model = resId,
                                contentDescription = chamber.titleFa,
                                placeholder = preview,
                                error = preview,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                if (unlocked) Color(0xEA070C1E) else Color(0xF5070C1E),
                                                if (unlocked) Color(0xA60F172A) else Color(0xDE0F172A),
                                                if (unlocked) Color(0x45070C1E) else Color(0xCC070C1E)
                                            )
                                        )
                                    )
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 15.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(RoundedCornerShape(15.dp))
                                        .background(
                                            when {
                                                done -> SuccessGreen.copy(alpha = 0.28f)
                                                unlocked -> chamber.type.accent.copy(alpha = 0.25f)
                                                else -> Color.White.copy(alpha = 0.10f)
                                            }
                                        )
                                        .border(
                                            1.2.dp,
                                            if (done) SuccessGreen else if (unlocked) chamber.type.accent else Color.White.copy(alpha = 0.25f),
                                            RoundedCornerShape(15.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    when {
                                        done -> Icon(Icons.Rounded.CheckCircle, contentDescription = "فتح شده", tint = SuccessGreen, modifier = Modifier.size(28.dp))
                                        !unlocked -> Icon(Icons.Rounded.Lock, contentDescription = "قفل شده", tint = Color(0xFF94A3B8), modifier = Modifier.size(24.dp))
                                        else -> Text(
                                            text = PersianText.toPersianDigits(chamber.id),
                                            fontFamily = VazirmatnFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 18.sp,
                                            color = chamber.type.accent
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = chamber.titleFa,
                                        fontFamily = VazirmatnFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.5.sp,
                                        color = if (unlocked) Color.White else Color(0xFF94A3B8)
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Surface(shape = RoundedCornerShape(8.dp), color = chamber.type.accent.copy(alpha = 0.22f)) {
                                            Text(
                                                text = chamber.type.titleFa,
                                                color = chamber.type.accent,
                                                fontFamily = VazirmatnFontFamily,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                        Surface(shape = RoundedCornerShape(8.dp), color = chamber.difficulty.color.copy(alpha = 0.22f)) {
                                            Text(
                                                text = chamber.difficulty.titleFa,
                                                color = chamber.difficulty.color,
                                                fontFamily = VazirmatnFontFamily,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                        if (chamber.isMultiLayer) {
                                            Surface(shape = RoundedCornerShape(8.dp), color = PremiumGold.copy(alpha = 0.24f)) {
                                                Text(
                                                    text = "${PersianText.toPersianDigits(chamber.steps.size)} لایه",
                                                    color = PremiumGold,
                                                    fontFamily = VazirmatnFontFamily,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (done) SuccessGreen.copy(alpha = 0.20f) else PremiumGold.copy(alpha = 0.20f)
                                ) {
                                    Text(
                                        text = if (done) "حل شد" else "+${PersianText.toPersianDigits(chamber.rewardCoins)}",
                                        color = if (done) SuccessGreen else PremiumGold,
                                        style = NumericSemiBoldStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(14.dp)) }
            }
        }
    }
}

@Composable
fun MysteryChamberPlayScreen(
    chamber: MysteryChamber,
    saveData: SaveData,
    viewModel: GameViewModel,
    onBack: () -> Unit,
    onShopClick: () -> Unit,
    onNextChamber: (() -> Unit)?
) {
    BackHandler(onBack = onBack)

    var discoveredIds by remember(chamber.id) { mutableStateOf(emptySet<String>()) }
    var activeClue by remember(chamber.id) { mutableStateOf<InspectableClue?>(null) }
    var currentStepIdx by remember(chamber.id) { mutableIntStateOf(0) }
    var typedAnswer by remember(chamber.id) { mutableStateOf("") }
    var showHint by remember(chamber.id) { mutableStateOf(false) }
    var askHintConfirm by remember(chamber.id) { mutableStateOf(false) }
    var hintsUsed by remember(chamber.id) { mutableIntStateOf(0) }
    var wrongAttempts by remember(chamber.id) { mutableIntStateOf(0) }
    var feedbackMsg by remember(chamber.id) { mutableStateOf<String?>(null) }
    var feedbackIsError by remember(chamber.id) { mutableStateOf(false) }
    var unlockedStepBanner by remember(chamber.id) { mutableStateOf<String?>(null) }
    var solvedResult by remember(chamber.id) { mutableStateOf<Triple<Int, Int, Int>?>(null) }

    val step = chamber.steps[currentStepIdx.coerceIn(0, chamber.steps.lastIndex)]
    var memorySecondsLeft by remember(chamber.id, currentStepIdx) {
        mutableIntStateOf(step.memoryDurationSec)
    }
    var memoryReplaySeed by remember(chamber.id, currentStepIdx) { mutableIntStateOf(0) }

    LaunchedEffect(chamber.id, currentStepIdx, memoryReplaySeed) {
        if (step.memoryPreviewFa.isNotBlank() && step.memoryDurationSec > 0) {
            memorySecondsLeft = step.memoryDurationSec
            while (memorySecondsLeft > 0) {
                delay(1000L)
                memorySecondsLeft--
            }
        }
    }

    fun submitStepAnswer(answer: String) {
        if (solvedResult != null) return
        if (MysteryLabyrinthRepository.checkStepAnswer(answer, step)) {
            if (currentStepIdx + 1 < chamber.steps.size) {
                viewModel.audioManager.playDoorUnlock()
                unlockedStepBanner = step.unlockMessageFa.ifBlank { "قفل باز شد! مرحله بعدی در دسترس است." }
                currentStepIdx++
                typedAnswer = ""
                showHint = false
                feedbackMsg = null
                feedbackIsError = false
            } else {
                val perf = MysteryLabyrinthRepository.calculateChamberPerformance(
                    chamber = chamber,
                    hintsUsed = hintsUsed,
                    wrongAttempts = wrongAttempts,
                    cluesDiscovered = discoveredIds.size
                )
                solvedResult = perf
                viewModel.audioManager.playDoorUnlock()
                viewModel.recordMysteryChamberCompleted(chamber, perf.first, perf.second, perf.third)
            }
        } else {
            wrongAttempts++
            feedbackMsg = "این پاسخ قفل را باز نکرد! اشیای اتاق را با دقت بیشتری بررسی کنید."
            feedbackIsError = true
            viewModel.audioManager.playWrong()
        }
    }

    val resId = chamberBackdropRes(chamber.backdropKey)
    val preview = if (LocalInspectionMode.current) painterResource(resId) else null

    WarmCartoonBackground(
        topColor = Color(0xFF060B1A),
        bottomColor = Color(0xFF0B162C),
        accentBlob = chamber.type.accent
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                title = chamber.titleFa,
                subtitle = "${chamber.type.titleFa} • ${chamber.difficulty.titleFa}",
                coins = saveData.coins,
                onBack = onBack,
                onCoinClick = onShopClick
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Atmospheric Room Photo Header
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = DeepNavy,
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(166.dp)
                        .border(1.4.dp, chamber.type.accent.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AsyncImage(
                            model = resId,
                            contentDescription = chamber.titleFa,
                            placeholder = preview,
                            error = preview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0x45070C1E), Color(0xC8070C1E))
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(shape = RoundedCornerShape(10.dp), color = DeepNavy.copy(alpha = 0.78f)) {
                                Text(
                                    text = "اتاق ${PersianText.toPersianDigits(chamber.id)}",
                                    color = PremiumGold,
                                    style = NumericSemiBoldStyle.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                            if (chamber.isMultiLayer) {
                                Surface(shape = RoundedCornerShape(10.dp), color = DeepNavy.copy(alpha = 0.78f)) {
                                    Text(
                                        text = "قفل ${PersianText.toPersianDigits(currentStepIdx + 1)} از ${PersianText.toPersianDigits(chamber.steps.size)}",
                                        color = LuminousTurquoise,
                                        style = NumericSemiBoldStyle.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = chamber.storyFa,
                            fontFamily = VazirmatnFontFamily,
                            fontSize = 13.sp,
                            lineHeight = 21.sp,
                            color = Color.White,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp)
                        )
                    }
                }

                // Multi-layer Lock Bar
                if (chamber.isMultiLayer) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        chamber.steps.indices.forEach { idx ->
                            val unlocked = idx < currentStepIdx || solvedResult != null
                            val active = idx == currentStepIdx && solvedResult == null
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = when {
                                    unlocked -> SuccessGreen.copy(alpha = 0.24f)
                                    active -> PremiumGold.copy(alpha = 0.22f)
                                    else -> Color.White.copy(alpha = 0.06f)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .border(
                                        1.dp,
                                        when {
                                            unlocked -> SuccessGreen
                                            active -> PremiumGold
                                            else -> Color.White.copy(alpha = 0.14f)
                                        },
                                        RoundedCornerShape(12.dp)
                                    )
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (unlocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = if (unlocked) SuccessGreen else if (active) PremiumGold else Color(0xFF94A3B8),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = " لایه ${PersianText.toPersianDigits(idx + 1)}",
                                        fontFamily = VazirmatnFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = if (unlocked) SuccessGreen else if (active) PremiumGold else Color(0xFF94A3B8)
                                    )
                                }
                            }
                        }
                    }
                }

                // Unlocked step banner
                AnimatedVisibility(visible = unlockedStepBanner != null && solvedResult == null) {
                    unlockedStepBanner?.let { banner ->
                        GlassCard(borderColor = SuccessGreen, backgroundColor = SuccessGreen.copy(alpha = 0.16f)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.LockOpen, contentDescription = null, tint = SuccessGreen)
                                Text(banner, fontFamily = VazirmatnFontFamily, color = Color.White, fontSize = 13.sp)
                            }
                        }
                    }
                }

                // Interactive Inspectable Objects in the Room
                GlassCard(borderColor = chamber.type.accent.copy(alpha = 0.50f), modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "اشیای قابل بررسی اتاق",
                                fontFamily = VazirmatnFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                color = Color.White
                            )
                            Text(
                                text = "${PersianText.toPersianDigits(discoveredIds.size)}/${PersianText.toPersianDigits(chamber.inspectables.size)} کشف شده",
                                style = NumericSemiBoldStyle.copy(fontSize = 12.sp),
                                color = LuminousTurquoise
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            chamber.inspectables.forEach { item ->
                                val discovered = item.id in discoveredIds
                                Surface(
                                    onClick = {
                                        if (!discovered) {
                                            discoveredIds = discoveredIds + item.id
                                            viewModel.audioManager.playClueDiscovered()
                                        } else {
                                            viewModel.audioManager.playButtonClick()
                                        }
                                        activeClue = item
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (discovered) LuminousTurquoise.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.08f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 74.dp)
                                        .border(
                                            1.2.dp,
                                            if (discovered) LuminousTurquoise else PremiumGold.copy(alpha = 0.45f),
                                            RoundedCornerShape(14.dp)
                                        )
                                        .testTag("inspect_${item.id}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = clueVectorIcon(item.iconKey),
                                            contentDescription = item.labelFa,
                                            tint = if (discovered) LuminousTurquoise else PremiumGold,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = item.labelFa,
                                            fontFamily = VazirmatnFontFamily,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 11.5.sp,
                                            color = Color.White,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(visible = activeClue != null) {
                            activeClue?.let { clue ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0xFF0A192F),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, LuminousTurquoise.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(16.dp))
                                            Text(clue.labelFa, fontFamily = VazirmatnFontFamily, fontWeight = FontWeight.Bold, color = PremiumGold, fontSize = 13.sp)
                                        }
                                        Text(clue.discoveryTextFa, fontFamily = VazirmatnFontFamily, color = Color(0xFFE2E8F0), fontSize = 13.sp, lineHeight = 21.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                // Memory Preview Flashcard (for MEMORY chambers)
                if (step.memoryPreviewFa.isNotBlank() && solvedResult == null) {
                    GlassCard(
                        borderColor = PremiumGold.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (memorySecondsLeft > 0) {
                                Text(
                                    text = "این رمز را به خاطر بسپار! (${PersianText.toPersianDigits(memorySecondsLeft)} ثانیه)",
                                    style = NumericSemiBoldStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                                    color = PremiumGold
                                )
                                Text(
                                    text = step.memoryPreviewFa,
                                    fontFamily = VazirmatnFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                            } else {
                                Text(
                                    text = "کد پنهان شد! حالا از حافظه‌ات پاسخ بده.",
                                    fontFamily = VazirmatnFontFamily,
                                    color = LuminousTurquoise,
                                    fontSize = 13.sp
                                )
                                TextButton(onClick = { memoryReplaySeed++ }) {
                                    Text("نمایش دوباره رمز", fontFamily = VazirmatnFontFamily, color = PremiumGold)
                                }
                            }
                        }
                    }
                }

                // Active Question Card or Victory Reveal
                if (solvedResult != null) {
                    val (stars, score, coins) = solvedResult!!
                    AnimatedVisibility(visible = true, enter = fadeIn() + scaleIn()) {
                        GlassCard(
                            borderColor = SuccessGreen,
                            backgroundColor = SuccessGreen.copy(alpha = 0.14f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.Inventory2, contentDescription = "صندوق گشوده شد", tint = PremiumGold, modifier = Modifier.size(44.dp))
                                Text(
                                    text = "آفرین! اتاق فتح شد",
                                    fontFamily = VazirmatnFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp,
                                    color = Color.White
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    for (i in 0 until 3) {
                                        Icon(
                                            imageVector = if (i < stars) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                            contentDescription = null,
                                            tint = if (i < stars) PremiumGold else Color(0xFF64748B),
                                            modifier = Modifier.size(34.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "+${PersianText.toPersianDigits(coins)} سکه • +${PersianText.toPersianDigits(chamber.rewardXp)} تجربه • امتیاز ${PersianText.toPersianDigits(score)}",
                                    style = NumericSemiBoldStyle.copy(fontSize = 13.5.sp, fontWeight = FontWeight.Bold),
                                    color = PremiumGold
                                )
                                if (chamber.finalExplanationFa.isNotBlank()) {
                                    Text(
                                        text = chamber.finalExplanationFa,
                                        fontFamily = VazirmatnFontFamily,
                                        fontSize = 13.sp,
                                        lineHeight = 21.sp,
                                        color = Color(0xFFE2E8F0),
                                        textAlign = TextAlign.Center
                                    )
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    ChunkyButton(
                                        text = "فهرست اتاق‌ها",
                                        onClick = onBack,
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        ledgeColor = MaterialTheme.colorScheme.outline,
                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (onNextChamber != null) {
                                        ChunkyButton(
                                            text = "اتاق بعدی",
                                            onClick = onNextChamber,
                                            containerColor = SuccessGreen,
                                            ledgeColor = SuccessGreenDark,
                                            contentColor = Color.White,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = step.promptFa,
                                fontFamily = VazirmatnFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.5.sp,
                                lineHeight = 24.sp,
                                color = Color.White
                            )

                            if (step.isMultipleChoice) {
                                step.options.forEachIndexed { idx, opt ->
                                    Surface(
                                        onClick = { submitStepAnswer(opt) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = Color.White.copy(alpha = 0.08f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 50.dp)
                                            .border(1.dp, LuminousTurquoise.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                            .testTag("mystery_opt_$idx")
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                            contentAlignment = Alignment.CenterStart
                                        ) {
                                            Text(
                                                text = opt,
                                                fontFamily = VazirmatnFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 14.5.sp,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            } else {
                                OutlinedTextField(
                                    value = typedAnswer,
                                    onValueChange = {
                                        typedAnswer = it
                                        feedbackMsg = null
                                    },
                                    label = { Text("پاسخ خود را بنویسید...", fontFamily = VazirmatnFontFamily) },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = LuminousTurquoise,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.35f)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                ChunkyButton(
                                    text = "بررسی و باز کردن قفل",
                                    icon = Icons.Rounded.LockOpen,
                                    onClick = { submitStepAnswer(typedAnswer) },
                                    containerColor = PremiumGold,
                                    ledgeColor = CoinGoldDark,
                                    contentColor = DeepNavy,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            feedbackMsg?.let { msg ->
                                Text(
                                    text = msg,
                                    fontFamily = VazirmatnFontFamily,
                                    fontSize = 12.5.sp,
                                    color = if (feedbackIsError) MaterialTheme.colorScheme.error else SuccessGreen
                                )
                            }

                            if (showHint && step.hintFa.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = PremiumGold.copy(alpha = 0.16f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "راهنما: ${step.hintFa}",
                                        fontFamily = VazirmatnFontFamily,
                                        fontSize = 13.sp,
                                        color = PremiumGold,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            } else if (step.hintFa.isNotBlank()) {
                                TextButton(
                                    onClick = { askHintConfirm = true },
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = " دریافت راهنمایی (${PersianText.toPersianDigits(CoinManager.COST_SHOW_CLUE)} سکه)",
                                        fontFamily = VazirmatnFontFamily,
                                        color = PremiumGold,
                                        fontWeight = FontWeight.SemiBold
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

    if (askHintConfirm) {
        AlertDialog(
            onDismissRequest = { askHintConfirm = false },
            title = { Text("دریافت راهنمایی", fontFamily = VazirmatnFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "برای نمایش راهنمای این معما ${PersianText.toPersianDigits(CoinManager.COST_SHOW_CLUE)} سکه مصرف می‌شود.\nموجودی فعلی: ${PersianText.toPersianDigits(saveData.coins)} سکه.",
                    fontFamily = VazirmatnFontFamily
                )
            },
            confirmButton = {
                Button(onClick = {
                    askHintConfirm = false
                    if (viewModel.spendMysteryHint(CoinManager.COST_SHOW_CLUE)) {
                        hintsUsed++
                        showHint = true
                    }
                }) {
                    Text("تأیید", fontFamily = VazirmatnFontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { askHintConfirm = false }) {
                    Text("انصراف", fontFamily = VazirmatnFontFamily)
                }
            }
        )
    }
}
