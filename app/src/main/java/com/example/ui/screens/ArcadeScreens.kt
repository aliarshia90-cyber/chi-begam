package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.AudioManager
import com.example.game.BlitzEngine
import com.example.game.BlitzSession
import com.example.game.ContentPack
import com.example.game.DifferenceEngine
import com.example.game.DifferenceStage
import com.example.game.MemoryCard
import com.example.game.MemoryDifficulty
import com.example.game.MemoryEngine
import com.example.game.MemoryFlipKind
import com.example.game.MemorySession
import com.example.game.PersianText
import com.example.game.SaveData
import com.example.game.SceneObject
import com.example.game.SceneShape
import com.example.game.ShopCatalog
import com.example.game.TriviaQuestion
import com.example.game.arcadeBannerRes
import com.example.ui.components.ChunkyButton
import com.example.ui.components.GameTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.WarmCartoonBackground
import com.example.ui.theme.CoinGoldDark
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.LocalAppFontFamily
import com.example.ui.theme.LuminousTurquoise
import com.example.ui.theme.NumericSemiBoldStyle
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.SuccessGreen
import kotlinx.coroutines.delay

// ─── Shared decorative header ───────────────────────────────────────────────

@Composable
private fun ArcadeBanner(
    imageRes: Int,
    title: String,
    subtitle: String,
    accent: Color,
    height: androidx.compose.ui.unit.Dp = 156.dp
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .border(1.5.dp, accent.copy(alpha = 0.65f), shape)
            .testTag("arcade_banner")
    ) {
        AsyncImage(
            model = imageRes,
            contentDescription = title,
            placeholder = painterResource(imageRes),
            error = painterResource(imageRes),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x55070C1E), Color(0xCC070C1E), Color(0xF0070C1E))
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                fontFamily = LocalAppFontFamily.current,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFE2E8F0),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RulesButton(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = PremiumGold.copy(alpha = 0.20f),
        modifier = Modifier
            .size(44.dp)
            .testTag("arcade_rules_button")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.HelpOutline, contentDescription = "قوانین و راهنما", tint = PremiumGold, modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
private fun RulesDialog(title: String, lines: List<String>, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                fontFamily = LocalAppFontFamily.current,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                lines.forEach { line ->
                    Text(
                        text = "• $line",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("فهمیدم، شروع کنیم!") }
        }
    )
}

@Composable
private fun ArcadeResultCard(
    title: String,
    scoreLabel: String,
    reward: Int,
    bestLabel: String?,
    onReplay: () -> Unit,
    onBack: () -> Unit
) {
    GlassCard(
        borderColor = PremiumGold.copy(alpha = 0.8f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("arcade_result_card")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(42.dp))
            Text(
                text = title,
                fontFamily = LocalAppFontFamily.current,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 21.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(text = scoreLabel, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (bestLabel != null) {
                Text(text = bestLabel, style = NumericSemiBoldStyle.copy(fontSize = 13.sp), color = SuccessGreen)
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = PremiumGold.copy(alpha = 0.18f)
            ) {
                Text(
                    text = "+${PersianText.toPersianDigits(reward)} سکه",
                    style = NumericSemiBoldStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                    color = PremiumGold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                ChunkyButton(
                    text = "بازی دوباره",
                    onClick = onReplay,
                    icon = Icons.Rounded.Refresh,
                    containerColor = PremiumGold,
                    ledgeColor = CoinGoldDark,
                    contentColor = DeepNavy,
                    modifier = Modifier.weight(1f),
                    height = 46.dp
                )
                ChunkyButton(
                    text = "بازگشت",
                    onClick = onBack,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    ledgeColor = MaterialTheme.colorScheme.outline,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                    height = 46.dp
                )
            }
        }
    }
}

// ─── 1. Memory Match ────────────────────────────────────────────────────────

@Composable
fun MemoryHubScreen(
    saveData: SaveData,
    onBack: () -> Unit,
    onShopClick: () -> Unit,
    onStart: (Int) -> Unit,
    audio: AudioManager
) {
    BackHandler(onBack = onBack)
    var showRules by remember { mutableStateOf(false) }
    if (showRules) {
        RulesDialog(
            title = "راهنمای چالش حافظه",
            lines = listOf(
                "دو کارت هم‌نماد را پیدا کنید تا یک جفت تشکیل شود.",
                "هر دو انتخاب نادرست یکی حرکت به شمار می‌آید؛ کم‌تر حرکت، امتیاز بیشتر.",
                "پیدا کردن همهٔ جفت‌ها پیش از پایان زمان، سکه و امتیاز تجربه دارد.",
                "۳ سطح دشواری با ۶، ۸ و ۱۰ جفت کارت و رکورد شخصی جداگانه."
            ),
            onDismiss = { showRules = false }
        )
    }
    WarmCartoonBackground(topColor = Color(0xFF1B0B3B), bottomColor = Color(0xFF0D1B3E), accentBlob = Color(0xFFA855F7)) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                title = "چالش حافظه",
                subtitle = "تقویت تمرکز و حافظهٔ دیداری",
                coins = saveData.coins,
                onBack = onBack,
                onCoinClick = onShopClick
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(modifier = Modifier.weight(1f)) {
                            ArcadeBanner(R.drawable.img_mode_memory, "جفت‌های پنهان", "هر جفت را با کمترین حرکت کشف کنید", Color(0xFFA855F7))
                        }
                        RulesButton { audio.playButtonClick(); showRules = true }
                    }
                }
                items(MemoryDifficulty.entries) { diff ->
                    val key = diff.ordinal
                    val bestMoves = saveData.memoryBestMoves[key]
                    val bestScore = saveData.memoryBestScores[key]
                    GlassCard(
                        borderColor = Color(0xFFA855F7).copy(alpha = 0.65f),
                        onClick = { audio.playLevelUnlock(); onStart(key) },
                        modifier = Modifier.fillMaxWidth().testTag("memory_difficulty_${diff.name}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(50.dp).clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFA855F7).copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = PersianText.toPersianDigits(diff.pairs),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp,
                                    color = Color(0xFFD8B4FE)
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = "سطح ${diff.titleFa}",
                                    fontFamily = LocalAppFontFamily.current,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(diff.descriptionFa, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (bestMoves != null) {
                                    Text(
                                        text = "بهترین: ${PersianText.toPersianDigits(bestMoves)} حرکت • ${PersianText.toPersianDigits(bestScore ?: 0)} امتیاز",
                                        style = NumericSemiBoldStyle.copy(fontSize = 11.5.sp),
                                        color = SuccessGreen
                                    )
                                }
                            }
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFFA855F7))
                        }
                    }
                }
                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
fun MemoryPlayScreen(
    difficultyIndex: Int,
    saveData: SaveData,
    onBack: () -> Unit,
    onShopClick: () -> Unit,
    onComplete: (MemoryDifficulty, Int, Int, Int, Int) -> Unit,
    audio: AudioManager
) {
    BackHandler(onBack = onBack)
    val difficulty = MemoryDifficulty.entries.getOrElse(difficultyIndex) { MemoryDifficulty.EASY }
    var session by remember(difficulty) { mutableStateOf(MemoryEngine.createSession(difficulty)) }
    var pendingMismatch by remember(difficulty) { mutableStateOf<Set<Int>>(emptySet()) }
    var elapsedSec by remember(difficulty) { mutableIntStateOf(0) }
    var showRules by remember { mutableStateOf(session.moves == 0 && session.flippedIds.isEmpty()) }
    var recorded by remember(difficulty) { mutableStateOf(false) }

    if (showRules) {
        RulesDialog(
            title = "چگونه بازی کنیم؟",
            lines = listOf(
                "روی یک کارت بزنید و سپس کارت هم‌نماد آن را پیدا کنید.",
                "با هر جفت درست، نمادها روشن می‌مانند.",
                "همهٔ ${PersianText.toPersianDigits(difficulty.pairs)} جفت را پیدا کنید تا برنده شوید."
            ),
            onDismiss = { showRules = false }
        )
    }

    // The clock only runs once the player has dismissed the rules sheet.
    LaunchedEffect(session.completed, showRules) {
        if (!session.completed && !showRules) {
            while (true) {
                delay(1000)
                elapsedSec += 1
            }
        }
    }
    LaunchedEffect(pendingMismatch) {
        if (pendingMismatch.isNotEmpty()) {
            delay(720)
            session = MemoryEngine.clearMismatch(session)
            pendingMismatch = emptySet()
        }
    }
    val reward = if (session.completed) MemoryEngine.rewardFor(session, elapsedSec) else 0
    LaunchedEffect(session.completed) {
        if (session.completed && !recorded) {
            recorded = true
            audio.playPuzzleComplete()
            audio.playCoin()
            onComplete(
                difficulty,
                session.moves,
                session.mismatches,
                elapsedSec,
                MemoryEngine.scoreFor(session, elapsedSec)
            )
        }
    }

    WarmCartoonBackground(topColor = Color(0xFF1B0B3B), bottomColor = Color(0xFF0D1B3E), accentBlob = Color(0xFFA855F7)) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                title = "چالش حافظه • ${difficulty.titleFa}",
                subtitle = "جفت یافته: ${PersianText.toPersianDigits(session.matchedPairs.size)}/${PersianText.toPersianDigits(difficulty.pairs)}",
                coins = saveData.coins,
                onBack = onBack,
                onCoinClick = onShopClick
            )
            LinearProgressIndicator(
                progress = { session.progress },
                color = Color(0xFFA855F7),
                trackColor = Color(0xFFA855F7).copy(alpha = 0.2f),
                modifier = Modifier.fillMaxWidth().height(6.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "حرکت‌ها: ${PersianText.toPersianDigits(session.moves)}",
                    style = NumericSemiBoldStyle.copy(fontSize = 13.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.Timer, contentDescription = null, tint = Color(0xFFA855F7), modifier = Modifier.size(16.dp))
                    Text(
                        text = PersianText.toPersianDigits(elapsedSec) + " ثانیه",
                        style = NumericSemiBoldStyle.copy(fontSize = 13.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (session.completed) {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    ArcadeResultCard(
                        title = "حافظهٔ درخشان!",
                        scoreLabel = "امتیاز ${PersianText.toPersianDigits(MemoryEngine.scoreFor(session, elapsedSec))} • ${PersianText.toPersianDigits(session.moves)} حرکت",
                        reward = reward,
                        bestLabel = saveData.memoryBestMoves[difficulty.ordinal]?.let {
                            "رکورد بهترین حرکت: ${PersianText.toPersianDigits(it)}"
                        },
                        onReplay = {
                            session = MemoryEngine.createSession(difficulty, difficulty.pairs * 1301 + 7 + (System.currentTimeMillis() % 97).toInt())
                            pendingMismatch = emptySet(); elapsedSec = 0; recorded = false
                            audio.playLevelUnlock()
                        },
                        onBack = onBack
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(difficulty.columns),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    items(session.cards, key = { it.id }) { card ->
                        MemoryCardView(
                            card = card,
                            isRevealed = card.id in session.flippedIds || card.pairId in session.matchedPairs,
                            isMismatch = card.id in pendingMismatch,
                            onClick = {
                                val result = MemoryEngine.flip(session, card.id)
                                when (result.kind) {
                                    MemoryFlipKind.IGNORED -> Unit
                                    MemoryFlipKind.FIRST -> audio.playLetterTap()
                                    MemoryFlipKind.MATCH, MemoryFlipKind.COMPLETED -> audio.playCorrect()
                                    MemoryFlipKind.MISMATCH -> { audio.playWrong(); pendingMismatch = result.pendingMismatchIds }
                                }
                                session = result.session
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MemoryCardView(
    card: MemoryCard,
    isRevealed: Boolean,
    isMismatch: Boolean,
    onClick: () -> Unit
) {
    val accent = Color(card.colorHex)
    val scale by animateFloatAsState(if (isRevealed) 1f else 0.96f, animationSpec = tween(180))
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = Modifier
            .aspectRatio(0.86f)
            .scale(scale)
            .clip(shape)
            .border(
                1.5.dp,
                if (isMismatch) ErrorRed else if (isRevealed) accent else accent.copy(alpha = 0.35f),
                shape
            )
            .background(
                if (isRevealed) {
                    Brush.verticalGradient(listOf(accent.copy(alpha = 0.90f), accent.copy(alpha = 0.62f)))
                } else {
                    Brush.verticalGradient(listOf(Color(0xFF2E1B5E), Color(0xFF1C123F)))
                }
            )
            .clickable(onClick = onClick)
            .testTag("memory_card_${card.id}"),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(visible = isRevealed, enter = fadeIn(tween(160))) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                Text(
                    text = card.labelFa,
                    fontFamily = LocalAppFontFamily.current,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (card.labelFa.length > 6) 11.sp else 13.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (!isRevealed) {
            Text(
                text = "؟",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 26.sp,
                color = accent.copy(alpha = 0.85f)
            )
        }
    }
}

// ─── 2. Spot the Difference ─────────────────────────────────────────────────

@Composable
fun DifferenceHubScreen(
    saveData: SaveData,
    onBack: () -> Unit,
    onShopClick: () -> Unit,
    onStart: (Int) -> Unit,
    audio: AudioManager
) {
    BackHandler(onBack = onBack)
    var showRules by remember { mutableStateOf(false) }
    if (showRules) {
        RulesDialog(
            title = "راهنمای پیدا کردن تفاوت‌ها",
            lines = listOf(
                "دو تصویر شبیه به هم را با دقت مقایسه کنید.",
                "روی محل تفاوت در هر یک از دو تصویر ضربه بزنید.",
                "تفاوت‌ها می‌توانند رنگ، اندازه، جایگاه یا نبود یک شکل باشند.",
                "هر مرحله ۴ تا ۶ تفاوت دارد و راهنما می‌تواند یک مورد را آشکار کند."
            ),
            onDismiss = { showRules = false }
        )
    }
    WarmCartoonBackground(topColor = Color(0xFF062B2E), bottomColor = Color(0xFF0B1A3A), accentBlob = LuminousTurquoise) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                title = "پیدا کردن تفاوت‌ها",
                subtitle = "${PersianText.toPersianDigits(DifferenceEngine.stageCount())} صحنهٔ دیداری",
                coins = saveData.coins,
                onBack = onBack,
                onCoinClick = onShopClick
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(modifier = Modifier.weight(1f)) {
                            ArcadeBanner(R.drawable.img_mode_difference, "چشم تیزبین", "تفاوت‌های پنهان را در دو صحنه بیابید", LuminousTurquoise)
                        }
                        RulesButton { audio.playButtonClick(); showRules = true }
                    }
                }
                items((1..DifferenceEngine.stageCount()).toList()) { stageId ->
                    val stage = DifferenceEngine.createStage(stageId)
                    val done = stageId in saveData.differenceCompleted
                    GlassCard(
                        borderColor = (if (done) SuccessGreen else LuminousTurquoise).copy(alpha = 0.65f),
                        onClick = { audio.playLevelUnlock(); onStart(stageId) },
                        modifier = Modifier.fillMaxWidth().testTag("difference_stage_$stageId")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(46.dp).clip(RoundedCornerShape(14.dp))
                                    .background(LuminousTurquoise.copy(alpha = 0.20f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(PersianText.toPersianDigits(stageId), fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = LuminousTurquoise)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stage.titleFa,
                                    fontFamily = LocalAppFontFamily.current,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${PersianText.toPersianDigits(stage.differences.size)} تفاوت • سختی ${PersianText.toPersianDigits(stage.difficulty)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (done) Icon(Icons.Rounded.CheckCircle, contentDescription = "تکمیل‌شده", tint = SuccessGreen)
                        }
                    }
                }
                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
fun DifferencePlayScreen(
    stageId: Int,
    saveData: SaveData,
    onBack: () -> Unit,
    onShopClick: () -> Unit,
    onComplete: (DifferenceStage, Int, Int, Int) -> Unit,
    audio: AudioManager
) {
    BackHandler(onBack = onBack)
    val stage = remember(stageId) { DifferenceEngine.createStage(stageId) }
    var foundIds by remember(stageId) { mutableStateOf<Set<Int>>(emptySet()) }
    var wrongTaps by remember(stageId) { mutableIntStateOf(0) }
    var elapsedSec by remember(stageId) { mutableIntStateOf(0) }
    var hintUsed by remember(stageId) { mutableStateOf(false) }
    var hintDiffId by remember(stageId) { mutableStateOf<Int?>(null) }
    var showRules by remember { mutableStateOf(true) }
    var recorded by remember(stageId) { mutableStateOf(false) }
    val completed = foundIds.size >= stage.differences.size || elapsedSec >= stage.timeLimitSec
    val success = foundIds.size >= stage.differences.size
    // A hint highlights (without crediting) one difference and costs 5 coins of reward.
    val reward = if (success) {
        (DifferenceEngine.rewardFor(stage, wrongTaps, elapsedSec) - if (hintUsed) 5 else 0).coerceAtLeast(5)
    } else 0
    val score = foundIds.size * 120 + (stage.timeLimitSec - elapsedSec).coerceAtLeast(0) * 2 - wrongTaps * 15

    if (showRules) {
        RulesDialog(
            title = stage.titleFa,
            lines = listOf(
                "بین دو تصویر ${PersianText.toPersianDigits(stage.differences.size)} تفاوت پنهان است.",
                "برای ثبت هر تفاوت، روی جای آن در هر تصویر ضربه بزنید.",
                "زمان محدود: ${PersianText.toPersianDigits(stage.timeLimitSec)} ثانیه. دکمهٔ راهنما یک تفاوت را نشان می‌دهد."
            ),
            onDismiss = { showRules = false }
        )
    }
    LaunchedEffect(completed, showRules) {
        if (!completed && !showRules) {
            while (true) { delay(1000); elapsedSec += 1 }
        }
    }
    LaunchedEffect(completed) {
        if (completed && !recorded) {
            recorded = true
            if (success) {
                audio.playPuzzleComplete(); audio.playCoin()
                onComplete(stage, wrongTaps, elapsedSec, score.coerceAtLeast(0))
            } else audio.playDefeat()
        }
    }

    WarmCartoonBackground(topColor = Color(0xFF062B2E), bottomColor = Color(0xFF0B1A3A), accentBlob = LuminousTurquoise) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                title = stage.titleFa,
                subtitle = "یافته‌شده: ${PersianText.toPersianDigits(foundIds.size)}/${PersianText.toPersianDigits(stage.differences.size)}",
                coins = saveData.coins,
                onBack = onBack,
                onCoinClick = onShopClick
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "زمان: ${PersianText.toPersianDigits((stage.timeLimitSec - elapsedSec).coerceAtLeast(0))} ثانیه",
                    style = NumericSemiBoldStyle.copy(fontSize = 13.sp),
                    color = if (stage.timeLimitSec - elapsedSec < 20) ErrorRed else MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(
                    onClick = {
                        if (!hintUsed) {
                            val target = stage.differences.firstOrNull { it.id !in foundIds }
                            if (target != null) {
                                hintUsed = true
                                hintDiffId = target.id
                                audio.playClueDiscovered()
                            }
                        }
                    },
                    enabled = !completed && !hintUsed
                ) {
                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.size(4.dp))
                    Text("راهنما", style = NumericSemiBoldStyle.copy(fontSize = 12.sp))
                }
            }
            LinearProgressIndicator(
                progress = { foundIds.size.toFloat() / stage.differences.size.coerceAtLeast(1) },
                color = LuminousTurquoise,
                trackColor = LuminousTurquoise.copy(alpha = 0.2f),
                modifier = Modifier.fillMaxWidth().height(6.dp)
            )
            if (completed) {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    ArcadeResultCard(
                        title = if (success) "چشم‌های تیزبین!" else "زمان به پایان رسید",
                        scoreLabel = "${PersianText.toPersianDigits(foundIds.size)} از ${PersianText.toPersianDigits(stage.differences.size)} تفاوت یافت شد",
                        reward = reward,
                        bestLabel = saveData.differenceBestScores[stageId]?.let {
                            "بهترین امتیاز: ${PersianText.toPersianDigits(it)}"
                        },
                        onReplay = {
                            foundIds = emptySet(); wrongTaps = 0; elapsedSec = 0
                            hintUsed = false; hintDiffId = null; recorded = false
                            audio.playLevelUnlock()
                        },
                        onBack = onBack
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val highlightDiffs = stage.differences.filter { it.id in foundIds || it.id == hintDiffId }
                    DifferencePanel(
                        label = "تصویر اول",
                        objects = stage.objects,
                        highlightDiffs = highlightDiffs,
                        accent = LuminousTurquoise,
                        modifier = Modifier.weight(1f)
                    ) { x, y -> handleDifferenceTap(stage, foundIds, x, y, audio, onFound = { foundIds = it }, onWrong = { wrongTaps += 1 }) }
                    DifferencePanel(
                        label = "تصویر دوم",
                        objects = stage.modifiedObjects,
                        highlightDiffs = highlightDiffs,
                        accent = PremiumGold,
                        modifier = Modifier.weight(1f)
                    ) { x, y -> handleDifferenceTap(stage, foundIds, x, y, audio, onFound = { foundIds = it }, onWrong = { wrongTaps += 1 }) }
                }
            }
        }
    }
}

private fun handleDifferenceTap(
    stage: DifferenceStage,
    foundIds: Set<Int>,
    x: Float,
    y: Float,
    audio: AudioManager,
    onFound: (Set<Int>) -> Unit,
    onWrong: () -> Unit
) {
    val result = DifferenceEngine.tap(stage, foundIds, x, y)
    if (result.isNew && result.foundId != null) {
        audio.playCorrect()
        onFound(foundIds + result.foundId)
    } else if (result.isWrong) {
        audio.playWrong()
        onWrong()
    }
}

@Composable
private fun DifferencePanel(
    label: String,
    objects: List<SceneObject>,
    highlightDiffs: List<com.example.game.SceneDifference>,
    accent: Color,
    modifier: Modifier,
    onTap: (Float, Float) -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .border(1.5.dp, accent.copy(alpha = 0.55f), shape)
            .background(Brush.linearGradient(listOf(Color(0xFF0F2B3D), Color(0xFF14224A))))
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    if (offset.x >= 0 && offset.y >= 0 && size.width > 0 && size.height > 0) {
                        onTap((offset.x / size.width).coerceIn(0f, 1f), (offset.y / size.height).coerceIn(0f, 1f))
                    }
                }
            }
            .testTag("difference_panel_$label")
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            objects.forEach { obj -> drawSceneObject(obj, w, h) }
            highlightDiffs.forEach { diff ->
                val target = if (objects.any { it.id == diff.objectId }) {
                    objects.first { it.id == diff.objectId }
                } else null
                if (target != null) {
                    drawCircle(
                        color = PremiumGold,
                        radius = target.size * w * 0.66f,
                        center = androidx.compose.ui.geometry.Offset(target.x * w, target.y * h),
                        style = Stroke(width = 3.dp.toPx())
                    )
                }
            }
        }
        Surface(
            shape = RoundedCornerShape(bottomEnd = 16.dp, topStart = 16.dp),
            color = Color(0xAA070C1E),
            modifier = Modifier.padding(8.dp).align(Alignment.TopStart)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}

private fun DrawScope.drawSceneObject(obj: SceneObject, w: Float, h: Float) {
    val cx = obj.x * w
    val cy = obj.y * h
    val r = obj.size * w * 0.5f
    val color = Color(obj.colorHex)
    when (obj.shape) {
        SceneShape.CIRCLE -> drawCircle(color = color, radius = r, center = androidx.compose.ui.geometry.Offset(cx, cy))
        SceneShape.SQUARE -> drawRoundRect(
            color = color,
            topLeft = androidx.compose.ui.geometry.Offset(cx - r, cy - r),
            size = androidx.compose.ui.geometry.Size(r * 2, r * 2),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(r * 0.22f, r * 0.22f)
        )
        SceneShape.DIAMOND -> {
            val path = Path().apply {
                moveTo(cx, cy - r); lineTo(cx + r, cy); lineTo(cx, cy + r); lineTo(cx - r, cy); close()
            }
            drawPath(path, color)
        }
        SceneShape.TRIANGLE -> {
            val path = Path().apply {
                moveTo(cx, cy - r); lineTo(cx + r, cy + r * 0.85f); lineTo(cx - r, cy + r * 0.85f); close()
            }
            drawPath(path, color)
        }
        SceneShape.STAR -> {
            val path = Path().apply {
                for (i in 0 until 10) {
                    val angle = Math.toRadians((i * 36 - 90).toDouble())
                    val rad = if (i % 2 == 0) r else r * 0.45f
                    val px = cx + (kotlin.math.cos(angle) * rad).toFloat()
                    val py = cy + (kotlin.math.sin(angle) * rad).toFloat()
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            drawPath(path, color)
        }
        SceneShape.FLOWER -> {
            for (i in 0 until 6) {
                val angle = Math.toRadians((i * 60).toDouble())
                drawCircle(
                    color = color,
                    radius = r * 0.48f,
                    center = androidx.compose.ui.geometry.Offset(
                        cx + (kotlin.math.cos(angle) * r * 0.52f).toFloat(),
                        cy + (kotlin.math.sin(angle) * r * 0.52f).toFloat()
                    )
                )
            }
            drawCircle(color = PremiumGold, radius = r * 0.28f, center = androidx.compose.ui.geometry.Offset(cx, cy))
        }
    }
    drawCircle(
        color = Color.White.copy(alpha = 0.28f),
        radius = r * 0.16f,
        center = androidx.compose.ui.geometry.Offset(cx - r * 0.28f, cy - r * 0.28f)
    )
    drawArc(
        color = Color.Black.copy(alpha = 0.16f),
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = androidx.compose.ui.geometry.Offset(cx - r * 0.92f, cy - r * 0.92f),
        size = androidx.compose.ui.geometry.Size(r * 1.84f, r * 1.84f),
        style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
    )
}

// ─── 3. 60-Second Personal Best Blitz ───────────────────────────────────────

@Composable
fun BlitzPlayScreen(
    questions: List<TriviaQuestion>,
    saveData: SaveData,
    todayDateKey: String,
    onBack: () -> Unit,
    onShopClick: () -> Unit,
    onComplete: (BlitzSession, Boolean) -> Unit,
    audio: AudioManager
) {
    BackHandler(onBack = onBack)
    val isDaily = remember { saveData.dailyBlitzDate != todayDateKey }
    var session by remember { mutableStateOf(BlitzEngine.start(questions)) }
    var showRules by remember { mutableStateOf(true) }
    var recorded by remember { mutableStateOf(false) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }

    if (showRules) {
        RulesDialog(
            title = "مسابقه رکورد ۶۰ ثانیه",
            lines = listOf(
                "در ۶۰ ثانیه تا جایی که می‌توانید به سؤالات چهارگزینه‌ای پاسخ دهید.",
                "هر پاسخ درست امتیاز بیشتری دارد و با رشتهٔ ۳ پاسخ درست، ۱٫۵ ثانیه زمان جایزه می‌گیرید.",
                "پاسخ‌های این مسابقه از بانک منبع‌دار و تأییدشده انتخاب می‌شوند.",
                "رکورد شخصی شما ذخیره می‌شود و می‌توانید هر روز آن را بشکنید."
            ),
            onDismiss = { showRules = false }
        )
    }
    LaunchedEffect(session.finished, showRules) {
        if (!session.finished && !showRules) {
            var last = System.currentTimeMillis()
            while (true) {
                delay(200)
                val now = System.currentTimeMillis()
                session = BlitzEngine.tick(session, now - last)
                last = now
                if (session.finished) break
            }
        }
    }
    // Clear the per-question feedback highlight so the next card starts neutral.
    LaunchedEffect(session.index) { selectedOption = null }
    LaunchedEffect(session.finished) {
        if (session.finished && !recorded) {
            recorded = true
            if (session.correct > 0) { audio.playPuzzleComplete(); audio.playCoin() } else audio.playDefeat()
            onComplete(session, isDaily)
        }
    }

    WarmCartoonBackground(topColor = Color(0xFF2A1606), bottomColor = Color(0xFF1B1035), accentBlob = PremiumGold) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                title = "مسابقه رکورد",
                subtitle = if (isDaily) "چالش رکورد روزانه" else "شکستن رکورد شخصی",
                coins = saveData.coins,
                onBack = onBack,
                onCoinClick = onShopClick
            )
            val timerProgress = session.remainingMillis.toFloat() / BlitzEngine.ROUND_DURATION_MILLIS
            LinearProgressIndicator(
                progress = { timerProgress.coerceIn(0f, 1f) },
                color = if (timerProgress < 0.2f) ErrorRed else PremiumGold,
                trackColor = PremiumGold.copy(alpha = 0.18f),
                modifier = Modifier.fillMaxWidth().height(8.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "امتیاز: ${PersianText.toPersianDigits(session.score)}",
                    style = NumericSemiBoldStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                    color = PremiumGold
                )
                Text(
                    text = "رشته: ${PersianText.toPersianDigits(session.streak)} 🔥",
                    style = NumericSemiBoldStyle.copy(fontSize = 13.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${PersianText.toPersianDigits((session.remainingMillis / 1000).toInt())} ث",
                    style = NumericSemiBoldStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                    color = if (timerProgress < 0.2f) ErrorRed else MaterialTheme.colorScheme.onSurface
                )
            }
            if (session.finished) {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    ArcadeResultCard(
                        title = "مسابقه تمام شد!",
                        scoreLabel = "${PersianText.toPersianDigits(session.score)} امتیاز • ${PersianText.toPersianDigits(session.correct)} درست از ${PersianText.toPersianDigits(session.answered)}",
                        reward = BlitzEngine.coinReward(session),
                        bestLabel = "بهترین رکورد: ${PersianText.toPersianDigits(maxOf(saveData.blitzBestScore, session.score))}",
                        onReplay = {
                            session = BlitzEngine.start(questions.shuffled())
                            recorded = false; selectedOption = null
                            audio.playLevelUnlock()
                        },
                        onBack = onBack
                    )
                }
            } else {
                val q = session.current
                if (q != null) {
                    Column(
                        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (q.imageKey.isNotBlank()) {
                            val art = q.arcadeBannerRes()
                            if (art != 0) {
                                Box(
                                    modifier = Modifier.fillMaxWidth().height(108.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .border(1.dp, PremiumGold.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                ) {
                                    AsyncImage(
                                        model = art,
                                        contentDescription = "تصویر موضوع سؤال",
                                        placeholder = painterResource(art),
                                        error = painterResource(art),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                        GlassCard(borderColor = PremiumGold.copy(alpha = 0.6f), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "سؤال ${PersianText.toPersianDigits(session.index + 1)}/${PersianText.toPersianDigits(session.questions.size)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PremiumGold
                                )
                                Text(
                                    text = q.question,
                                    fontFamily = LocalAppFontFamily.current,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (q.source.isNotBlank()) {
                                    Text(text = "منبع: ${q.source}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        q.options.forEachIndexed { idx, option ->
                            val isCorrect = session.lastFeedbackCorrect == true && selectedOption == idx
                            val isWrong = session.lastFeedbackCorrect == false && selectedOption == idx
                            val border = when {
                                isCorrect -> SuccessGreen
                                isWrong -> ErrorRed
                                else -> PremiumGold.copy(alpha = 0.3f)
                            }
                            GlassCard(
                                borderColor = border,
                                backgroundColor = if (isCorrect) SuccessGreen.copy(alpha = 0.20f)
                                    else if (isWrong) ErrorRed.copy(alpha = 0.20f) else null,
                                onClick = {
                                    if (!session.finished) {
                                        selectedOption = idx
                                        val next = BlitzEngine.answer(session, idx)
                                        if (next.lastFeedbackCorrect == true) audio.playCorrect() else audio.playWrong()
                                        session = next
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().testTag("blitz_option_$idx")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.size(26.dp).clip(CircleShape)
                                            .background(PremiumGold.copy(alpha = 0.20f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = listOf("الف", "ب", "ج", "د").getOrElse(idx) { (idx + 1).toString() },
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = PremiumGold
                                        )
                                    }
                                    Text(
                                        text = option,
                                        fontFamily = LocalAppFontFamily.current,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        if (session.lastFeedbackCorrect != null) {
                            AnimatedVisibility(visible = true, enter = fadeIn(tween(150))) {
                                val wasCorrect = session.lastFeedbackCorrect == true
                                Text(
                                    text = if (wasCorrect) "+${PersianText.toPersianDigits(session.lastGain)} امتیاز" else "پاسخ درست نبود",
                                    style = NumericSemiBoldStyle.copy(fontSize = 13.sp),
                                    color = if (wasCorrect) SuccessGreen else ErrorRed
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─── Content Packs section (shown in Trivia Hub & Shop) ─────────────────────

@Composable
fun ContentPacksSection(
    saveData: SaveData,
    onBuyPack: (ContentPack) -> Unit,
    onOpenPack: (ContentPack) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "بسته‌های موضوعی منبع‌دار",
            fontFamily = LocalAppFontFamily.current,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        ShopCatalog.CONTENT_PACKS.forEach { pack ->
            val owned = ShopCatalog.isPackOwned(saveData, pack)
            GlassCard(
                borderColor = pack.accent.copy(alpha = 0.65f),
                onClick = { if (owned) onOpenPack(pack) else onBuyPack(pack) },
                modifier = Modifier.fillMaxWidth().testTag("content_pack_${pack.id}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().height(92.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier.size(80.dp).clip(RoundedCornerShape(14.dp))
                    ) {
                        AsyncImage(
                            model = pack.artworkRes,
                            contentDescription = pack.titleFa,
                            placeholder = painterResource(pack.artworkRes),
                            error = painterResource(pack.artworkRes),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = pack.titleFa,
                            fontFamily = LocalAppFontFamily.current,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = pack.descriptionFa,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (owned) "باز شده ✓ • آمادهٔ بازی" else "قیمت: ${PersianText.toPersianDigits(pack.coinCost)} سکه",
                            style = NumericSemiBoldStyle.copy(fontSize = 12.sp),
                            color = if (owned) SuccessGreen else PremiumGold
                        )
                    }
                }
            }
        }
    }
}
