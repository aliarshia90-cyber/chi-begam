package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameViewModel
import com.example.game.HintType
import com.example.game.PersianText
import com.example.game.SaveData
import com.example.game.SudokuEngine
import com.example.game.SudokuPuzzle
import com.example.game.SudokuSavedSession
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

@Composable
fun SudokuHubScreen(
    saveData: SaveData,
    onBack: () -> Unit,
    onShopClick: () -> Unit,
    onOpenPuzzle: (Int, Boolean) -> Unit
) {
    BackHandler(onBack = onBack)
    val fontFamily = LocalAppFontFamily.current
    val puzzles = remember { SudokuEngine.PUZZLES }
    val savedSession = remember(saveData.savedSudokuJson) { SudokuEngine.decodeSession(saveData.savedSudokuJson) }

    WarmCartoonBackground(accentBlob = Color(0xFF0EA5E9)) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                title = "سودوکو ۹×۹",
                subtitle = "${PersianText.toPersianDigits(saveData.completedSudokus.size)} از ${PersianText.toPersianDigits(puzzles.size)} جدول حل شده",
                coins = saveData.coins,
                onBack = onBack,
                onCoinClick = onShopClick
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (savedSession != null) {
                    val savedPuzzle = SudokuEngine.getPuzzleById(savedSession.puzzleId)
                    if (savedPuzzle != null) {
                        item {
                            GlassCard(
                                borderColor = LuminousTurquoise,
                                onClick = { onOpenPuzzle(savedPuzzle.id, true) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("sudoku_resume_card")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(
                                            text = "ادامه بازی نیمه‌تمام",
                                            fontFamily = fontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = LuminousTurquoise
                                        )
                                        Text(
                                            text = "${savedPuzzle.titleFa} • زمان: ${PersianText.toPersianDigits("%02d:%02d".format(savedSession.elapsedSec / 60, savedSession.elapsedSec % 60))}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "ادامه", tint = LuminousTurquoise, modifier = Modifier.size(32.dp))
                                }
                            }
                        }
                    }
                }

                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "تمامی جداول این بخش با الگوریتم Backtracking اعتبارسنجی شده‌اند و دقیقاً یک راه‌حل صحیح و یکتا دارند. اولویت با سطوح سخت، خیلی سخت و چالشی است.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                items(puzzles, key = { it.id }) { puzzle ->
                    val done = puzzle.id in saveData.completedSudokus
                    val diffColor = Color(puzzle.difficulty.badgeColorHex)
                    GlassCard(
                        borderColor = if (done) SuccessGreen else diffColor.copy(alpha = 0.55f),
                        onClick = { onOpenPuzzle(puzzle.id, false) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sudoku_item_${puzzle.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (done) SuccessGreen.copy(alpha = 0.2f) else diffColor.copy(alpha = 0.2f))
                                    .border(1.2.dp, if (done) SuccessGreen else diffColor, RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (done) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "حل شده", tint = SuccessGreen, modifier = Modifier.size(26.dp))
                                } else {
                                    Text(
                                        text = PersianText.toPersianDigits(puzzle.id),
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp,
                                        color = diffColor
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = puzzle.titleFa,
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.5.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Surface(shape = RoundedCornerShape(7.dp), color = diffColor.copy(alpha = 0.18f)) {
                                        Text(
                                            text = puzzle.difficulty.titleFa,
                                            color = diffColor,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "${PersianText.toPersianDigits(puzzle.clueCount)} سرنخ اولیه • شاخص منطقی: ${PersianText.toPersianDigits(puzzle.logicComplexityScore)} • راه‌حل یکتا",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = if (done) "حل شد" else "+${PersianText.toPersianDigits(puzzle.rewardCoins)}",
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (done) SuccessGreen else PremiumGold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SudokuPlayScreen(
    puzzle: SudokuPuzzle,
    resumeSaved: Boolean,
    saveData: SaveData,
    viewModel: GameViewModel,
    onBack: () -> Unit,
    onShopClick: () -> Unit,
    onNextPuzzle: (() -> Unit)?
) {
    BackHandler(onBack = onBack)
    val fontFamily = LocalAppFontFamily.current
    val visual = LocalVisualConfig.current

    val initialSession = remember(puzzle.id, resumeSaved) {
        if (resumeSaved) SudokuEngine.decodeSession(saveData.savedSudokuJson)?.takeIf { it.puzzleId == puzzle.id } else null
    }

    val board = remember(puzzle.id, resumeSaved) {
        mutableStateListOf<Int>().apply {
            val src = initialSession?.board ?: puzzle.given.toIntArray()
            src.forEach { add(it) }
        }
    }
    val notes = remember(puzzle.id, resumeSaved) {
        mutableStateListOf<Set<Int>>().apply {
            val src = initialSession?.notes ?: Array(81) { emptySet() }
            src.forEach { add(it) }
        }
    }
    val undoStack = remember(puzzle.id) { mutableStateListOf<Triple<Int, Int, Set<Int>>>() }

    var selectedIdx by remember(puzzle.id) { mutableIntStateOf(puzzle.given.indexOfFirst { it == 0 }.coerceAtLeast(0)) }
    var notesMode by remember(puzzle.id) { mutableStateOf(false) }
    var showMistakes by remember(puzzle.id) { mutableStateOf(true) }
    var hintsUsed by remember(puzzle.id) { mutableIntStateOf(initialSession?.hintsUsed ?: 0) }
    var mistakes by remember(puzzle.id) { mutableIntStateOf(initialSession?.mistakes ?: 0) }
    var elapsedSec by remember(puzzle.id) { mutableIntStateOf(initialSession?.elapsedSec ?: 0) }
    var solved by remember(puzzle.id) { mutableStateOf(false) }
    var flashBanner by remember(puzzle.id) { mutableStateOf<String?>(null) }

    LaunchedEffect(puzzle.id) {
        viewModel.audioManager.setTheme(com.example.game.MusicTheme.SUDOKU)
    }

    LaunchedEffect(puzzle.id, solved) {
        while (!solved) {
            delay(1000L)
            if (saveData.settings.showTimer) elapsedSec++
        }
    }

    fun persistProgress() {
        if (solved) {
            viewModel.saveSudokuSession("")
        } else {
            val encoded = SudokuEngine.encodeSession(
                SudokuSavedSession(
                    puzzleId = puzzle.id,
                    board = board.toIntArray(),
                    notes = notes.toTypedArray(),
                    elapsedSec = elapsedSec,
                    hintsUsed = hintsUsed,
                    mistakes = mistakes
                )
            )
            viewModel.saveSudokuSession(encoded)
        }
    }

    fun checkRowColBoxCompleted(idx: Int) {
        val r = idx / 9
        val c = idx % 9
        val br = (r / 3) * 3
        val bc = (c / 3) * 3
        val rowDone = (0 until 9).all { col -> board[r * 9 + col] == puzzle.solution[r * 9 + col] }
        val colDone = (0 until 9).all { row -> board[row * 9 + c] == puzzle.solution[row * 9 + c] }
        val boxDone = (br until br + 3).all { rr -> (bc until bc + 3).all { cc -> board[rr * 9 + cc] == puzzle.solution[rr * 9 + cc] } }
        if (rowDone || colDone || boxDone) {
            viewModel.audioManager.playLevelUnlock()
            flashBanner = when {
                boxDone -> "مربع ۳×۳ کامل شد!"
                rowDone -> "ردیف کامل شد!"
                else -> "ستون کامل شد!"
            }
        }
    }

    fun placeDigit(digit: Int) {
        if (solved || puzzle.given[selectedIdx] != 0) return
        if (notesMode) {
            val current = notes[selectedIdx]
            undoStack.add(Triple(selectedIdx, board[selectedIdx], current))
            notes[selectedIdx] = if (digit in current) current - digit else current + digit
            viewModel.audioManager.playLetterTap()
            persistProgress()
            return
        }
        val prevVal = board[selectedIdx]
        val prevNotes = notes[selectedIdx]
        undoStack.add(Triple(selectedIdx, prevVal, prevNotes))
        board[selectedIdx] = digit
        notes[selectedIdx] = emptySet()

        if (digit == puzzle.solution[selectedIdx]) {
            viewModel.audioManager.playLetterTap()
            checkRowColBoxCompleted(selectedIdx)
        } else {
            mistakes++
            viewModel.audioManager.playWrong()
        }

        if (SudokuEngine.isSolvedBoard(board.toIntArray())) {
            solved = true
            viewModel.recordSudokuCompleted(puzzle, hintsUsed, mistakes, elapsedSec)
            viewModel.saveSudokuSession("")
        } else {
            persistProgress()
        }
    }

    LaunchedEffect(flashBanner) {
        if (flashBanner != null) {
            delay(1600L)
            flashBanner = null
        }
    }

    val selRow = selectedIdx / 9
    val selCol = selectedIdx % 9
    val selVal = board[selectedIdx]

    WarmCartoonBackground(accentBlob = Color(0xFF0EA5E9)) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                title = puzzle.titleFa,
                subtitle = "${puzzle.difficulty.titleFa} • خطا: ${PersianText.toPersianDigits(mistakes)}",
                coins = saveData.coins,
                onBack = {
                    persistProgress()
                    onBack()
                },
                onCoinClick = onShopClick
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Status bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (saveData.settings.showTimer) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                            Text(
                                text = PersianText.toPersianDigits("%02d:%02d".format(elapsedSec / 60, elapsedSec % 60)),
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    if (flashBanner != null) {
                        Text(
                            text = flashBanner!!,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = SuccessGreen
                        )
                    } else {
                        Text(
                            text = "راه‌حل یکتا • خودذخیره فعال",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        onClick = { showMistakes = !showMistakes },
                        shape = RoundedCornerShape(10.dp),
                        color = if (showMistakes) ErrorRed.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.heightIn(min = 34.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                Icons.Rounded.ErrorOutline,
                                contentDescription = "نمایش خطا",
                                tint = if (showMistakes) ErrorRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "خطا",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (showMistakes) ErrorRed else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // 9x9 Sudoku Grid (LTR index order standard for math/numbers)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    BoxWithConstraints(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        val gridDp = minOf(maxWidth, 388.dp)
                        Column(
                            modifier = Modifier
                                .size(gridDp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (visual.isDark) Color(0xFF0A0F24) else Color(0xFF1E293B))
                                .border(2.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(14.dp))
                                .padding(2.dp)
                        ) {
                            for (r in 0 until 9) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                ) {
                                    for (c in 0 until 9) {
                                        val idx = r * 9 + c
                                        val valNum = board[idx]
                                        val isGiven = puzzle.given[idx] != 0
                                        val isSelected = idx == selectedIdx
                                        val isRelated = (r == selRow || c == selCol || (r / 3 == selRow / 3 && c / 3 == selCol / 3))
                                        val sameDigit = selVal != 0 && valNum == selVal && !isSelected
                                        val isWrong = showMistakes && !isGiven && valNum != 0 && valNum != puzzle.solution[idx]

                                        val bg by animateColorAsState(
                                            targetValue = when {
                                                isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = if (visual.isDark) 0.55f else 0.30f)
                                                isWrong -> ErrorRed.copy(alpha = 0.25f)
                                                sameDigit -> LuminousTurquoise.copy(alpha = if (visual.isDark) 0.35f else 0.26f)
                                                isRelated -> if (visual.isDark) Color(0xFF1D274D) else Color(0xFFE0ECFF)
                                                else -> if (visual.isDark) Color(0xFF111834) else Color.White
                                            },
                                            animationSpec = tween(140),
                                            label = "cell_bg"
                                        )
                                        val padEnd = if (c == 2 || c == 5) 2.5.dp else 0.6.dp
                                        val padBottom = if (r == 2 || r == 5) 2.5.dp else 0.6.dp

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxSize()
                                                .padding(end = padEnd, bottom = padBottom)
                                                .background(bg)
                                                .clickable {
                                                    selectedIdx = idx
                                                    viewModel.audioManager.playButtonClick()
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (valNum != 0) {
                                                Text(
                                                    text = PersianText.toPersianDigits(valNum),
                                                    fontFamily = fontFamily,
                                                    fontWeight = if (isGiven) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                    fontSize = 18.sp,
                                                    color = when {
                                                        isWrong -> ErrorRed
                                                        isGiven -> MaterialTheme.colorScheme.onSurface
                                                        else -> MaterialTheme.colorScheme.primary
                                                    }
                                                )
                                            } else if (notes[idx].isNotEmpty()) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .padding(1.dp),
                                                    verticalArrangement = Arrangement.SpaceEvenly
                                                ) {
                                                    for (nr in 0..2) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceEvenly
                                                        ) {
                                                            for (nc in 1..3) {
                                                                val n = nr * 3 + nc
                                                                Text(
                                                                    text = if (n in notes[idx]) PersianText.toPersianDigits(n) else " ",
                                                                    fontSize = 7.5.sp,
                                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                    lineHeight = 8.sp
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Action tools row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ToolChip(
                        icon = Icons.Rounded.EditNote,
                        label = if (notesMode) "یادداشت روشن" else "یادداشت",
                        active = notesMode,
                        modifier = Modifier.weight(1.2f)
                    ) {
                        notesMode = !notesMode
                        viewModel.audioManager.playButtonClick()
                    }
                    ToolChip(
                        icon = Icons.AutoMirrored.Rounded.Undo,
                        label = "برگشت",
                        active = false,
                        modifier = Modifier.weight(0.9f)
                    ) {
                        if (undoStack.isNotEmpty() && !solved) {
                            val (idx, oldVal, oldNotes) = undoStack.removeAt(undoStack.lastIndex)
                            board[idx] = oldVal
                            notes[idx] = oldNotes
                            viewModel.audioManager.playLetterErase()
                            persistProgress()
                        }
                    }
                    ToolChip(
                        icon = Icons.AutoMirrored.Rounded.Backspace,
                        label = "پاک",
                        active = false,
                        modifier = Modifier.weight(0.8f)
                    ) {
                        if (!solved && puzzle.given[selectedIdx] == 0) {
                            undoStack.add(Triple(selectedIdx, board[selectedIdx], notes[selectedIdx]))
                            board[selectedIdx] = 0
                            notes[selectedIdx] = emptySet()
                            viewModel.audioManager.playLetterErase()
                            persistProgress()
                        }
                    }
                    ToolChip(
                        icon = Icons.Rounded.Lightbulb,
                        label = "راهنما (${PersianText.toPersianDigits(HintType.REVEAL_LETTER.coinCost)})",
                        active = false,
                        tint = PremiumGold,
                        modifier = Modifier
                            .weight(1.1f)
                            .testTag("sudoku_hint_button")
                    ) {
                        if (!solved && puzzle.given[selectedIdx] == 0 && board[selectedIdx] != puzzle.solution[selectedIdx]) {
                            if (viewModel.spendSudokuHint()) {
                                board[selectedIdx] = puzzle.solution[selectedIdx]
                                notes[selectedIdx] = emptySet()
                                hintsUsed++
                                checkRowColBoxCompleted(selectedIdx)
                                if (SudokuEngine.isSolvedBoard(board.toIntArray())) {
                                    solved = true
                                    viewModel.recordSudokuCompleted(puzzle, hintsUsed, mistakes, elapsedSec)
                                    viewModel.saveSudokuSession("")
                                } else persistProgress()
                            }
                        }
                    }
                }

                // 1..9 Digit Pad
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        for (d in 1..9) {
                            val remaining = 9 - board.count { it == d && puzzle.solution.indices.any { i -> i == board.indexOf(d) } }
                            val countPlaced = board.count { it == d }
                            val isCompleteDigit = countPlaced >= 9 && (0 until 81).all { i -> board[i] != d || puzzle.solution[i] == d }
                            Surface(
                                onClick = { placeDigit(d) },
                                enabled = !isCompleteDigit,
                                shape = RoundedCornerShape(12.dp),
                                color = if (isCompleteDigit) SuccessGreen.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant,
                                shadowElevation = 3.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .border(
                                        1.dp,
                                        if (isCompleteDigit) SuccessGreen else MaterialTheme.colorScheme.outline,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .testTag("sudoku_digit_$d")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = PersianText.toPersianDigits(d),
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 20.sp,
                                        color = if (isCompleteDigit) SuccessGreen else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = solved,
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
                            text = "سودوکو حل شد!",
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp,
                            color = SuccessGreen
                        )
                        Text(
                            text = "زمان: ${PersianText.toPersianDigits("%02d:%02d".format(elapsedSec / 60, elapsedSec % 60))} • +${PersianText.toPersianDigits(puzzle.rewardCoins)} سکه • +${PersianText.toPersianDigits(puzzle.rewardXp)} تجربه",
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            color = PremiumGold
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ChunkyButton(
                                text = "فهرست جداول",
                                onClick = onBack,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                ledgeColor = MaterialTheme.colorScheme.outline,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            if (onNextPuzzle != null) {
                                ChunkyButton(
                                    text = "جدول بعدی",
                                    onClick = onNextPuzzle,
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
        }
    }
}

@Composable
private fun ToolChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    tint: Color? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val activeColor = tint ?: MaterialTheme.colorScheme.primary
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (active) activeColor.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
            .heightIn(min = 48.dp)
            .border(
                if (active) 1.5.dp else 1.dp,
                if (active) activeColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                RoundedCornerShape(12.dp)
            )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (active || tint != null) activeColor else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (active || tint != null) activeColor else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}
