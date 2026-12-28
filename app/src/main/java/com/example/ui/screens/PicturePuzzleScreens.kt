package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.DifficultyTier
import com.example.game.GameViewModel
import com.example.game.PersianText
import com.example.game.PicturePuzzleLevel
import com.example.game.PicturePuzzleMode
import com.example.game.SaveData
import com.example.ui.components.ChunkyButton
import com.example.ui.components.FullPuzzleArtwork
import com.example.ui.components.GameTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.PuzzleTileArtwork
import com.example.ui.components.WarmCartoonBackground
import com.example.ui.theme.EstedadFontFamily
import com.example.ui.theme.LocalVisualConfig
import com.example.ui.theme.LuminousTurquoise
import com.example.ui.theme.ModePuzzleIndigo
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenDark
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

@Composable
fun PuzzleHubScreen(
    levels: List<PicturePuzzleLevel>,
    saveData: SaveData,
    onBack: () -> Unit,
    onShopClick: () -> Unit,
    onOpenLevel: (Int) -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedMode by remember { mutableStateOf<PicturePuzzleMode?>(null) }
    val filtered = remember(selectedMode, levels) {
        if (selectedMode == null) levels else levels.filter { it.mode == selectedMode }
    }

    WarmCartoonBackground(accentBlob = ModePuzzleIndigo) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                title = "پازل تصویری",
                subtitle = "${PersianText.toPersianDigits(saveData.completedPuzzles.size)} از ${PersianText.toPersianDigits(levels.size)} تکمیل شده",
                coins = saveData.coins,
                onBack = onBack,
                onCoinClick = onShopClick
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChipButton("همه", selectedMode == null) { selectedMode = null }
                }
                items(PicturePuzzleMode.entries) { mode ->
                    FilterChipButton(mode.titleFa, selectedMode == mode) { selectedMode = mode }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { lvl ->
                    val done = lvl.id in saveData.completedPuzzles
                    val tier = DifficultyTier.fromLevel(lvl.difficulty)
                    GlassCard(
                        borderColor = if (done) SuccessGreen.copy(alpha = 0.65f) else null,
                        onClick = { onOpenLevel(lvl.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("puzzle_item_${lvl.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(1.2.dp, if (done) SuccessGreen else ModePuzzleIndigo, RoundedCornerShape(14.dp))
                            ) {
                                FullPuzzleArtwork(themeKey = lvl.themeKey)
                                if (done) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.Black.copy(alpha = 0.4f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = "تکمیل شده", tint = SuccessGreen, modifier = Modifier.size(28.dp))
                                    }
                                }
                            }

                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = lvl.titleFa,
                                    fontFamily = EstedadFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${PersianText.toPersianDigits(lvl.gridSize)}×${PersianText.toPersianDigits(lvl.gridSize)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ModePuzzleIndigo
                                    )
                                    Surface(shape = RoundedCornerShape(8.dp), color = tier.color.copy(alpha = 0.18f)) {
                                        Text(
                                            text = tier.titleFa,
                                            color = tier.color,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (done) SuccessGreen.copy(alpha = 0.16f) else PremiumGold.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = if (done) "حل شده" else "+${PersianText.toPersianDigits(lvl.reward)}",
                                    color = if (done) SuccessGreen else PremiumGold,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChipButton(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) ModePuzzleIndigo else MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .border(1.dp, if (selected) Color.White.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
            Text(
                text = label,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
fun PuzzlePlayScreen(
    level: PicturePuzzleLevel,
    saveData: SaveData,
    viewModel: GameViewModel,
    onBack: () -> Unit,
    onShopClick: () -> Unit,
    onNextLevel: (() -> Unit)?
) {
    BackHandler(onBack = onBack)
    val visual = LocalVisualConfig.current
    val n = level.gridSize
    val total = n * n
    val blankVal = total - 1

    fun makeSolvableSlide(seed: Int): List<Int> {
        val rng = Random(seed)
        val arr = MutableList(total) { it }
        var blankIdx = blankVal
        val steps = n * n * 8
        var prev = -1
        repeat(steps) {
            val br = blankIdx / n
            val bc = blankIdx % n
            val neighbors = mutableListOf<Int>()
            if (br > 0) neighbors.add((br - 1) * n + bc)
            if (br < n - 1) neighbors.add((br + 1) * n + bc)
            if (bc > 0) neighbors.add(br * n + (bc - 1))
            if (bc < n - 1) neighbors.add(br * n + (bc + 1))
            val pick = neighbors.filter { it != prev }.randomOrNull(rng) ?: neighbors.first()
            val tmp = arr[blankIdx]
            arr[blankIdx] = arr[pick]
            arr[pick] = tmp
            prev = blankIdx
            blankIdx = pick
        }
        return if (arr.indices.all { arr[it] == it }) makeSolvableSlide(seed + 17) else arr
    }

    fun makeShuffledSwap(seed: Int): List<Int> {
        val arr = (0 until total).shuffled(Random(seed))
        return if (arr.indices.all { arr[it] == it }) makeShuffledSwap(seed + 19) else arr
    }

    var board by remember(level.id) {
        mutableStateOf(
            when (level.mode) {
                PicturePuzzleMode.SLIDE -> makeSolvableSlide(1200 + level.id * 41)
                PicturePuzzleMode.SWAP -> makeShuffledSwap(2200 + level.id * 53)
                PicturePuzzleMode.MISSING_PIECE -> List(total) { it }
            }
        )
    }
    var selectedSwapIdx by remember(level.id) { mutableStateOf<Int?>(null) }
    val missingIdx = remember(level.id) { Random(3300 + level.id * 37).nextInt(total) }
    val missingOptions = remember(level.id) {
        val set = mutableSetOf(missingIdx)
        val rng = Random(4400 + level.id * 29)
        while (set.size < 4) set.add(rng.nextInt(total))
        set.toList().shuffled(rng)
    }
    var wrongChoice by remember(level.id) { mutableStateOf<Int?>(null) }
    var moves by remember(level.id) { mutableIntStateOf(0) }
    var elapsedSec by remember(level.id) { mutableIntStateOf(0) }
    var solved by remember(level.id) { mutableStateOf(false) }
    var showPreview by remember { mutableStateOf(false) }

    LaunchedEffect(level.id, solved) {
        while (!solved && saveData.settings.showTimer) {
            delay(1000L)
            elapsedSec++
        }
    }

    fun resetPuzzle() {
        moves = 0
        elapsedSec = 0
        solved = false
        selectedSwapIdx = null
        wrongChoice = null
        board = when (level.mode) {
            PicturePuzzleMode.SLIDE -> makeSolvableSlide(1200 + level.id * 41 + Random.nextInt(1, 500))
            PicturePuzzleMode.SWAP -> makeShuffledSwap(2200 + level.id * 53 + Random.nextInt(1, 500))
            PicturePuzzleMode.MISSING_PIECE -> List(total) { it }
        }
    }

    WarmCartoonBackground(accentBlob = ModePuzzleIndigo) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                title = level.mode.titleFa,
                subtitle = "${PersianText.toPersianDigits(n)}×${PersianText.toPersianDigits(n)} • ${level.titleFa.substringBefore(" •")}",
                coins = saveData.coins,
                onBack = onBack,
                onCoinClick = onShopClick
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = RoundedCornerShape(12.dp), color = ModePuzzleIndigo.copy(alpha = 0.2f)) {
                        Text(
                            text = "حرکت: ${PersianText.toPersianDigits(moves)}",
                            color = ModePuzzleIndigo,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    if (saveData.settings.showTimer) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                            Text(
                                text = PersianText.toPersianDigits("%02d:%02d".format(elapsedSec / 60, elapsedSec % 60)),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            onClick = { showPreview = true },
                            shape = RoundedCornerShape(12.dp),
                            color = LuminousTurquoise.copy(alpha = 0.2f),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Visibility, contentDescription = "پیش‌نمایش تصویر", tint = LuminousTurquoise)
                            }
                        }
                        Surface(
                            onClick = { resetPuzzle() },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "چینش دوباره", tint = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }

                // Puzzle board in LTR so (tileRow, tileCol) aligns identically with artwork slicing
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .shadow(14.dp, RoundedCornerShape(24.dp))
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.verticalGradient(
                                    if (visual.isDark) listOf(Color(0xFF1A1B4B), Color(0xFF070C1E))
                                    else listOf(Color(0xFFE0E7FF), Color(0xFFCBD5E1))
                                )
                            )
                            .border(
                                2.dp,
                                Brush.linearGradient(
                                    listOf(
                                        if (solved) SuccessGreen else ModePuzzleIndigo.copy(alpha = 0.90f),
                                        Color.White.copy(alpha = 0.35f)
                                    )
                                ),
                                RoundedCornerShape(24.dp)
                            )
                            .padding(9.dp)
                    ) {
                        val gap = 4.dp
                        val tileSize = (maxWidth - gap * (n - 1)) / n
                        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                            for (r in 0 until n) {
                                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                                    for (c in 0 until n) {
                                        val idx = r * n + c
                                        val tileId = board[idx]
                                        val isBlankSlide = level.mode == PicturePuzzleMode.SLIDE && tileId == blankVal && !solved
                                        val isMissingHole = level.mode == PicturePuzzleMode.MISSING_PIECE && idx == missingIdx && !solved
                                        val isSelectedSwap = selectedSwapIdx == idx

                                        if (isBlankSlide || isMissingHole) {
                                            Box(
                                                modifier = Modifier
                                                    .size(tileSize)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(Color.White.copy(alpha = if (isMissingHole) 0.14f else 0.06f))
                                                    .border(
                                                        1.5.dp,
                                                        if (isMissingHole) PremiumGold else Color.White.copy(alpha = 0.18f),
                                                        RoundedCornerShape(10.dp)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (isMissingHole) {
                                                    Icon(Icons.Rounded.HelpOutline, contentDescription = "قطعه گمشده", tint = PremiumGold, modifier = Modifier.size(30.dp))
                                                }
                                            }
                                        } else {
                                            val origR = tileId / n
                                            val origC = tileId % n
                                            Box(
                                                modifier = Modifier
                                                    .size(tileSize)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .border(
                                                        width = if (isSelectedSwap) 3.dp else 1.dp,
                                                        color = if (isSelectedSwap) PremiumGold else Color.White.copy(alpha = 0.3f),
                                                        shape = RoundedCornerShape(10.dp)
                                                    )
                                                    .clickable(enabled = !solved && level.mode != PicturePuzzleMode.MISSING_PIECE) {
                                                        when (level.mode) {
                                                            PicturePuzzleMode.SLIDE -> {
                                                                val blankPos = board.indexOf(blankVal)
                                                                val br = blankPos / n
                                                                val bc = blankPos % n
                                                                if (abs(br - r) + abs(bc - c) == 1) {
                                                                    val copy = board.toMutableList()
                                                                    copy[blankPos] = copy[idx]
                                                                    copy[idx] = blankVal
                                                                    board = copy
                                                                    moves++
                                                                    viewModel.audioManager.playLetterTap()
                                                                    if (copy.indices.all { copy[it] == it }) {
                                                                        solved = true
                                                                        viewModel.recordPuzzleCompleted(level, moves)
                                                                    }
                                                                }
                                                            }
                                                            PicturePuzzleMode.SWAP -> {
                                                                if (selectedSwapIdx == null) {
                                                                    selectedSwapIdx = idx
                                                                    viewModel.audioManager.playLetterTap()
                                                                } else if (selectedSwapIdx == idx) {
                                                                    selectedSwapIdx = null
                                                                } else {
                                                                    val prev = selectedSwapIdx!!
                                                                    val copy = board.toMutableList()
                                                                    val tmp = copy[prev]
                                                                    copy[prev] = copy[idx]
                                                                    copy[idx] = tmp
                                                                    board = copy
                                                                    selectedSwapIdx = null
                                                                    moves++
                                                                    viewModel.audioManager.playLetterTap()
                                                                    if (copy.indices.all { copy[it] == it }) {
                                                                        solved = true
                                                                        viewModel.recordPuzzleCompleted(level, moves)
                                                                    }
                                                                }
                                                            }
                                                            PicturePuzzleMode.MISSING_PIECE -> Unit
                                                        }
                                                    }
                                            ) {
                                                PuzzleTileArtwork(
                                                    themeKey = level.themeKey,
                                                    gridSize = n,
                                                    tileRow = origR,
                                                    tileCol = origC
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (level.mode == PicturePuzzleMode.MISSING_PIECE && !solved) {
                    Text(
                        text = "کدام قطعه جای خالی تصویر را کامل می‌کند؟",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            missingOptions.forEach { candidate ->
                                val cr = candidate / n
                                val cc = candidate % n
                                val isWrong = wrongChoice == candidate
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(
                                            width = if (isWrong) 3.dp else 1.5.dp,
                                            color = if (isWrong) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline,
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .clickable {
                                            moves++
                                            if (candidate == missingIdx) {
                                                solved = true
                                                wrongChoice = null
                                                viewModel.recordPuzzleCompleted(level, moves)
                                            } else {
                                                wrongChoice = candidate
                                                viewModel.audioManager.playWrong()
                                            }
                                        }
                                ) {
                                    PuzzleTileArtwork(level.themeKey, n, cr, cc)
                                }
                            }
                        }
                    }
                } else if (!solved) {
                    Text(
                        text = if (level.mode == PicturePuzzleMode.SLIDE) "روی هر قطعه کنار خانه خالی بزنید تا حرکت کند."
                        else "دو قطعه را پشت سر هم لمس کنید تا جایشان عوض شود.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (solved) {
                    GlassCard(borderColor = SuccessGreen, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(44.dp))
                            Text(
                                text = "تصویر با موفقیت کامل شد!",
                                fontFamily = EstedadFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 19.sp,
                                color = SuccessGreen
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                ChunkyButton(
                                    text = "فهرست پازل‌ها",
                                    onClick = onBack,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    ledgeColor = MaterialTheme.colorScheme.outline,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                if (onNextLevel != null) {
                                    ChunkyButton(
                                        text = "پازل بعدی",
                                        onClick = onNextLevel,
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
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    if (showPreview) {
        AlertDialog(
            onDismissRequest = { showPreview = false },
            title = { Text("پیش‌نمایش تصویر کامل", fontFamily = EstedadFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    FullPuzzleArtwork(level.themeKey)
                }
            },
            confirmButton = {
                TextButton(onClick = { showPreview = false }) { Text("بستن") }
            }
        )
    }
}
