package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameViewModel
import com.example.game.HintType
import com.example.game.PersianText
import com.example.game.SaveData
import com.example.game.WordCheckOutcome
import com.example.game.WordConnectEngine
import com.example.game.WordConnectStage
import com.example.ui.components.ChunkyButton
import com.example.ui.components.GameTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.WarmCartoonBackground
import com.example.ui.theme.CoinGoldDark
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.LocalAppFontFamily
import com.example.ui.theme.LocalVisualConfig
import com.example.ui.theme.LuminousTurquoise
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenDark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun WordConnectHubScreen(
    saveData: SaveData,
    onBack: () -> Unit,
    onShopClick: () -> Unit,
    onOpenStage: (Int) -> Unit
) {
    BackHandler(onBack = onBack)
    val fontFamily = LocalAppFontFamily.current
    val stages = WordConnectEngine.STAGES
    val doneCount = saveData.completedWordConnect.size
    val progress = (doneCount.toFloat() / stages.size.coerceAtLeast(1)).coerceIn(0f, 1f)

    WarmCartoonBackground(accentBlob = PremiumGold) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                title = "اتصال حروف",
                subtitle = "${PersianText.toPersianDigits(doneCount)} از ${PersianText.toPersianDigits(stages.size)} مرحله",
                coins = saveData.coins,
                onBack = onBack,
                onCoinClick = onShopClick
            )

            GlassCard(
                borderColor = PremiumGold.copy(alpha = 0.55f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "مسیر اصلی هوش برنده",
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${PersianText.toPersianDigits((progress * 100).toInt())}٪",
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = PremiumGold
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        color = PremiumGold,
                        trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.30f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Text(
                        text = "انگشت خود را روی حروف دایره بکشید و تمام کلمات پنهان را بسازید. موسیقی با سختی مراحل پرانرژی‌تر می‌شود!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 104.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(stages, key = { it.id }) { stage ->
                    val completed = stage.id in saveData.completedWordConnect
                    val unlocked = WordConnectEngine.isStageUnlocked(stage.id, saveData.completedWordConnect)
                    val tier = stage.difficultyTier

                    GlassCard(
                        borderColor = when {
                            completed -> SuccessGreen
                            unlocked -> tier.color.copy(alpha = 0.72f)
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        },
                        onClick = if (unlocked) ({ onOpenStage(stage.id) }) else null,
                        modifier = Modifier
                            .heightIn(min = 108.dp)
                            .testTag("wc_stage_${stage.id}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = when {
                                    completed -> SuccessGreen.copy(alpha = 0.22f)
                                    unlocked -> tier.color.copy(alpha = 0.20f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                },
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    when {
                                        completed -> Icon(Icons.Rounded.CheckCircle, contentDescription = "حل شده", tint = SuccessGreen, modifier = Modifier.size(22.dp))
                                        unlocked -> Text(
                                            text = PersianText.toPersianDigits(stage.id),
                                            fontFamily = fontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 16.sp,
                                            color = tier.color
                                        )
                                        else -> Icon(Icons.Rounded.Lock, contentDescription = "قفل", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            Text(
                                text = stage.titleFa,
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = if (unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                            Text(
                                text = "${tier.titleFa} • ${PersianText.toPersianDigits(stage.targets.size)} کلمه",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (completed) SuccessGreen else tier.color
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordConnectPlayScreen(
    stage: WordConnectStage,
    saveData: SaveData,
    viewModel: GameViewModel,
    onBack: () -> Unit,
    onShopClick: () -> Unit,
    onNextStage: (() -> Unit)?
) {
    BackHandler(onBack = onBack)
    val fontFamily = LocalAppFontFamily.current
    val visual = LocalVisualConfig.current
    val scope = rememberCoroutineScope()

    // Shuffle-able wheel letter array
    var wheelOrder by remember(stage.id) { mutableStateOf(stage.wheelLetters.indices.toList()) }
    val selectedIndices = remember(stage.id) { mutableStateListOf<Int>() }
    var dragFingerPos by remember(stage.id) { mutableStateOf<Offset?>(null) }

    var foundTargets by remember(stage.id) { mutableStateOf(setOf<String>()) }
    var foundBonus by remember(stage.id) { mutableStateOf(setOf<String>()) }
    var hintsUsed by remember(stage.id) { mutableIntStateOf(0) }
    var revealedLettersCount by remember(stage.id) { mutableStateOf(mapOf<String, Int>()) }
    var statusBanner by remember(stage.id) { mutableStateOf<String?>(null) }
    var statusIsError by remember(stage.id) { mutableStateOf(false) }
    var stageSolved by remember(stage.id) { mutableStateOf(false) }

    val shakeOffset = remember { Animatable(0f) }

    // Switch music energy smoothly based on stage difficulty
    LaunchedEffect(stage.id) {
        viewModel.audioManager.setTheme(WordConnectEngine.musicThemeForDifficulty(stage.difficulty))
    }

    val currentWord = selectedIndices.joinToString("") { wheelOrder[it].let(stage.wheelLetters::get) }

    fun submitCurrentWord() {
        val word = currentWord
        if (word.isEmpty()) {
            selectedIndices.clear()
            dragFingerPos = null
            return
        }
        val (outcome, matched) = WordConnectEngine.evaluateWord(word, stage, foundTargets, foundBonus)
        when (outcome) {
            WordCheckOutcome.TARGET_FOUND -> if (matched != null) {
                foundTargets = foundTargets + matched
                viewModel.audioManager.playCorrect()
                statusIsError = false
                statusBanner = "آفرین! «$matched» کشف شد"
                if (foundTargets.size == stage.targets.size && !stageSolved) {
                    stageSolved = true
                    viewModel.recordWordConnectCompleted(stage, foundBonus.size, hintsUsed)
                }
            }
            WordCheckOutcome.BONUS_FOUND -> if (matched != null) {
                foundBonus = foundBonus + matched
                viewModel.audioManager.playCoin()
                statusIsError = false
                statusBanner = "کلمه امتیازی! «$matched» (+۳ سکه)"
                viewModel.grantWordConnectBonusCoin(3, "کلمه امتیازی «$matched»")
            }
            WordCheckOutcome.ALREADY_FOUND -> {
                statusIsError = false
                statusBanner = "قبلاً این کلمه را پیدا کرده‌اید!"
                viewModel.audioManager.playLetterErase()
            }
            WordCheckOutcome.INVALID -> {
                viewModel.audioManager.playWrong()
                statusIsError = true
                statusBanner = "کلمه «$word» در فهرست این مرحله نیست"
                scope.launch {
                    shakeOffset.snapTo(0f)
                    repeat(3) {
                        shakeOffset.animateTo(16f, tween(45))
                        shakeOffset.animateTo(-16f, tween(45))
                    }
                    shakeOffset.animateTo(0f, tween(45))
                }
            }
        }
        selectedIndices.clear()
        dragFingerPos = null
    }

    LaunchedEffect(statusBanner) {
        if (statusBanner != null) {
            delay(2200L)
            statusBanner = null
        }
    }

    WarmCartoonBackground(accentBlob = stage.difficultyTier.color) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                title = stage.titleFa,
                subtitle = "مرحله ${PersianText.toPersianDigits(stage.id)} • ${stage.difficultyTier.titleFa}",
                coins = saveData.coins,
                onBack = onBack,
                onCoinClick = onShopClick
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Target words grid card
                GlassCard(
                    borderColor = stage.difficultyTier.color.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "کلمات هدف: ${PersianText.toPersianDigits(foundTargets.size)} / ${PersianText.toPersianDigits(stage.targets.size)}",
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = PremiumGold.copy(alpha = 0.18f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = "امتیازی: ${PersianText.toPersianDigits(foundBonus.size)}",
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = PremiumGold
                                    )
                                }
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            stage.targets.forEach { target ->
                                val isFound = target.word in foundTargets
                                val revealed = revealedLettersCount[target.word] ?: 0
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isFound) SuccessGreen.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                                    modifier = Modifier.border(
                                        1.2.dp,
                                        if (isFound) SuccessGreen else MaterialTheme.colorScheme.outline,
                                        RoundedCornerShape(14.dp)
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            target.word.forEachIndexed { idx, ch ->
                                                val showChar = isFound || idx < revealed
                                                Box(
                                                    modifier = Modifier
                                                        .size(26.dp)
                                                        .clip(RoundedCornerShape(7.dp))
                                                        .background(
                                                            if (showChar) {
                                                                if (isFound) SuccessGreen else PremiumGold.copy(alpha = 0.30f)
                                                            } else MaterialTheme.colorScheme.surface
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = if (showChar) ch.toString() else "؟",
                                                        fontFamily = fontFamily,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 14.sp,
                                                        color = if (isFound) Color.White else MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                        }
                                        if (isFound) {
                                            Text(
                                                text = target.meaningFa,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SuccessGreenDark,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Live word preview pill + shake on wrong
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = when {
                            currentWord.isNotEmpty() -> MaterialTheme.colorScheme.primary
                            statusIsError -> ErrorRed.copy(alpha = 0.22f)
                            statusBanner != null -> SuccessGreen.copy(alpha = 0.22f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        },
                        shadowElevation = if (currentWord.isNotEmpty()) 6.dp else 0.dp,
                        modifier = Modifier
                            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                            .heightIn(min = 48.dp)
                            .testTag("wc_preview_pill")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = when {
                                    currentWord.isNotEmpty() -> currentWord
                                    statusBanner != null -> statusBanner!!
                                    else -> "انگشت را روی حروف بکشید"
                                },
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (currentWord.isNotEmpty()) 21.sp else 13.5.sp,
                                color = when {
                                    currentWord.isNotEmpty() -> MaterialTheme.colorScheme.onPrimary
                                    statusIsError -> ErrorRed
                                    statusBanner != null -> SuccessGreen
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }

                // Circular Interactive Letter Wheel
                var wheelSize by remember { mutableStateOf(IntSize.Zero) }
                val accentColor = MaterialTheme.colorScheme.primary
                val secondaryColor = MaterialTheme.colorScheme.secondary

                Box(
                    modifier = Modifier
                        .size(278.dp)
                        .onSizeChanged { wheelSize = it }
                        .pointerInput(stage.id, wheelOrder, stageSolved) {
                            if (stageSolved) return@pointerInput

                            fun nodeCenter(slotIdx: Int): Offset {
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val orbit = (minOf(size.width, size.height) * 0.355f)
                                val angle = -PI / 2.0 + (2.0 * PI * slotIdx / stage.wheelLetters.size)
                                return Offset(
                                    x = cx + (orbit * cos(angle)).toFloat(),
                                    y = cy + (orbit * sin(angle)).toFloat()
                                )
                            }

                            fun findHitNode(pos: Offset): Int? {
                                val hitRadius = minOf(size.width, size.height) * 0.145f
                                for (idx in stage.wheelLetters.indices) {
                                    val c = nodeCenter(idx)
                                    if (hypot(pos.x - c.x, pos.y - c.y) <= hitRadius) return idx
                                }
                                return null
                            }

                            detectDragGestures(
                                onDragStart = { start ->
                                    selectedIndices.clear()
                                    dragFingerPos = start
                                    val hit = findHitNode(start)
                                    if (hit != null) {
                                        selectedIndices.add(hit)
                                        viewModel.audioManager.playLetterConnect(1)
                                    }
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    val pos = change.position
                                    dragFingerPos = pos
                                    val hit = findHitNode(pos)
                                    if (hit != null) {
                                        val existingIdx = selectedIndices.indexOf(hit)
                                        if (existingIdx == -1) {
                                            selectedIndices.add(hit)
                                            viewModel.audioManager.playLetterConnect(selectedIndices.size)
                                        } else if (existingIdx == selectedIndices.lastIndex - 1) {
                                            // Smooth backtrack deselect
                                            selectedIndices.removeAt(selectedIndices.lastIndex)
                                            viewModel.audioManager.playLetterErase()
                                        }
                                    }
                                },
                                onDragEnd = {
                                    submitCurrentWord()
                                },
                                onDragCancel = {
                                    selectedIndices.clear()
                                    dragFingerPos = null
                                }
                            )
                        }
                        .testTag("wc_wheel"),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val outerR = minOf(size.width, size.height) * 0.47f
                        val orbit = minOf(size.width, size.height) * 0.355f
                        val nodeR = minOf(size.width, size.height) * 0.115f

                        // Wheel disc base
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(
                                    if (visual.isDark) Color(0xFF1F2B58) else Color.White,
                                    if (visual.isDark) Color(0xFF0E1430) else Color(0xFFE5EAFA)
                                )
                            ),
                            radius = outerR,
                            center = Offset(cx, cy)
                        )
                        drawCircle(
                            color = accentColor.copy(alpha = 0.42f),
                            radius = outerR,
                            center = Offset(cx, cy),
                            style = Stroke(width = 4.dp.toPx())
                        )

                        // Compute node positions
                        val centers = stage.wheelLetters.indices.map { idx ->
                            val angle = -PI / 2.0 + (2.0 * PI * idx / stage.wheelLetters.size)
                            Offset(
                                x = cx + (orbit * cos(angle)).toFloat(),
                                y = cy + (orbit * sin(angle)).toFloat()
                            )
                        }

                        // Glowing live connector line following finger drag
                        if (selectedIndices.isNotEmpty()) {
                            for (i in 0 until selectedIndices.lastIndex) {
                                val from = centers[selectedIndices[i]]
                                val to = centers[selectedIndices[i + 1]]
                                drawLine(
                                    color = PremiumGold.copy(alpha = 0.35f),
                                    start = from,
                                    end = to,
                                    strokeWidth = 18.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = PremiumGold,
                                    start = from,
                                    end = to,
                                    strokeWidth = 7.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                            dragFingerPos?.let { finger ->
                                val last = centers[selectedIndices.last()]
                                drawLine(
                                    color = secondaryColor.copy(alpha = 0.85f),
                                    start = last,
                                    end = finger,
                                    strokeWidth = 6.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                        }

                        // Draw subtle orbit guide ring
                        drawCircle(
                            color = accentColor.copy(alpha = 0.14f),
                            radius = orbit,
                            center = Offset(cx, cy),
                            style = Stroke(width = 2.dp.toPx())
                        )

                        // Draw node discs
                        centers.forEachIndexed { idx, center ->
                            val isSelected = idx in selectedIndices
                            val r = if (isSelected) nodeR * 1.12f else nodeR
                            drawCircle(
                                color = if (isSelected) PremiumGold else if (visual.isDark) Color(0xFF283568) else Color.White,
                                radius = r,
                                center = center
                            )
                            drawCircle(
                                color = if (isSelected) Color.White else accentColor.copy(alpha = 0.50f),
                                radius = r,
                                center = center,
                                style = Stroke(width = if (isSelected) 3.dp.toPx() else 1.8.dp.toPx())
                            )
                        }
                    }

                    // Overlay crisp Persian letter glyphs centered on wheel nodes
                    if (wheelSize.width > 0) {
                        val sizePx = minOf(wheelSize.width, wheelSize.height)
                        val orbitPx = sizePx * 0.355f
                        stage.wheelLetters.indices.forEach { slotIdx ->
                            val letter = stage.wheelLetters[wheelOrder[slotIdx]]
                            val isSelected = slotIdx in selectedIndices
                            val angle = -PI / 2.0 + (2.0 * PI * slotIdx / stage.wheelLetters.size)
                            val dx = (orbitPx * cos(angle)).roundToInt()
                            val dy = (orbitPx * sin(angle)).roundToInt()
                            Box(
                                modifier = Modifier
                                    .offset { IntOffset(dx, dy) }
                                    .size(48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = letter,
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = if (isSelected) 25.sp else 22.sp,
                                    color = if (isSelected) DeepNavy else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Controls row: Shuffle, Hint, Clear
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = {
                            wheelOrder = wheelOrder.shuffled()
                            selectedIndices.clear()
                            viewModel.audioManager.playButtonClick()
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .heightIn(min = 50.dp)
                            .width(56.dp)
                            .testTag("wc_shuffle_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Shuffle, contentDescription = "به‌هم ریختن حروف", tint = MaterialTheme.colorScheme.onSurface)
                        }
                    }

                    ChunkyButton(
                        text = "راهنما (${PersianText.toPersianDigits(HintType.REVEAL_LETTER.coinCost)} سکه)",
                        icon = Icons.Rounded.Lightbulb,
                        onClick = {
                            val target = stage.targets.firstOrNull { it.word !in foundTargets } ?: return@ChunkyButton
                            if (viewModel.spendWordConnectHint()) {
                                val nextRev = (revealedLettersCount[target.word] ?: 0) + 1
                                revealedLettersCount = revealedLettersCount + (target.word to nextRev)
                                hintsUsed++
                                if (nextRev >= target.word.length) {
                                    foundTargets = foundTargets + target.word
                                    if (foundTargets.size == stage.targets.size && !stageSolved) {
                                        stageSolved = true
                                        viewModel.recordWordConnectCompleted(stage, foundBonus.size, hintsUsed)
                                    }
                                }
                            }
                        },
                        containerColor = PremiumGold,
                        ledgeColor = CoinGoldDark,
                        contentColor = DeepNavy,
                        modifier = Modifier.weight(1f),
                        testTag = "wc_hint_button"
                    )

                    Surface(
                        onClick = {
                            selectedIndices.clear()
                            dragFingerPos = null
                            viewModel.audioManager.playLetterErase()
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier
                            .heightIn(min = 50.dp)
                            .width(56.dp)
                            .testTag("wc_clear_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Clear, contentDescription = "پاک کردن انتخاب", tint = MaterialTheme.colorScheme.onErrorContainer)
                        }
                    }
                }
            }
        }

        // Celebratory stage victory overlay
        AnimatedVisibility(
            visible = stageSolved,
            enter = fadeIn(tween(240)) + scaleIn(tween(300))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.62f))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                GlassCard(borderColor = SuccessGreen, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(48.dp))
                        Text(
                            text = "مرحله تکمیل شد!",
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp,
                            color = SuccessGreen
                        )
                        Text(
                            text = "+${PersianText.toPersianDigits(stage.rewardCoins)} سکه • +${PersianText.toPersianDigits(stage.rewardXp)} تجربه",
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = PremiumGold
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ChunkyButton(
                                text = "فهرست مراحل",
                                onClick = onBack,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                ledgeColor = MaterialTheme.colorScheme.outline,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            if (onNextStage != null) {
                                ChunkyButton(
                                    text = "مرحله بعدی",
                                    onClick = onNextStage,
                                    containerColor = SuccessGreen,
                                    ledgeColor = SuccessGreenDark,
                                    contentColor = Color.White,
                                    modifier = Modifier.weight(1f),
                                    testTag = "wc_next_stage_button"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
