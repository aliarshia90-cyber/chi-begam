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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapHoriz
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
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.CrosswordLevel
import com.example.game.CrosswordWord
import com.example.game.DifficultyTier
import com.example.game.GameViewModel
import com.example.game.HintManager
import com.example.game.HintType
import com.example.game.HubGameId
import com.example.game.PersianText
import com.example.game.SaveData
import com.example.ui.components.ChunkyButton
import com.example.ui.components.GameTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassGameIcon
import com.example.ui.components.WarmCartoonBackground
import com.example.ui.theme.CoinGoldDark
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EstedadFontFamily
import com.example.ui.theme.LocalVisualConfig
import com.example.ui.theme.LuminousTurquoise
import com.example.ui.theme.ModeCrosswordRose
import com.example.ui.theme.NumericSemiBoldStyle
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenDark
import kotlinx.coroutines.delay

@Composable
fun CrosswordHubScreen(
    levels: List<CrosswordLevel>,
    saveData: SaveData,
    onBack: () -> Unit,
    onShopClick: () -> Unit,
    onOpenLevel: (Int) -> Unit
) {
    BackHandler(onBack = onBack)
    WarmCartoonBackground(accentBlob = ModeCrosswordRose) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                title = "جدول هوش",
                subtitle = "${PersianText.toPersianDigits(saveData.completedCrosswords.size)} از ${PersianText.toPersianDigits(levels.size)} تکمیل شده",
                coins = saveData.coins,
                onBack = onBack,
                onCoinClick = onShopClick
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(levels, key = { it.id }) { lvl ->
                    val done = lvl.id in saveData.completedCrosswords
                    val tier = DifficultyTier.fromLevel(lvl.difficulty)
                    GlassCard(
                        borderColor = if (done) SuccessGreen.copy(alpha = 0.65f) else null,
                        onClick = { onOpenLevel(lvl.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("crossword_item_${lvl.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (done) SuccessGreen.copy(alpha = 0.2f) else ModeCrosswordRose.copy(alpha = 0.2f))
                                    .border(1.2.dp, if (done) SuccessGreen else ModeCrosswordRose, RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (done) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "تکمیل شده", tint = SuccessGreen, modifier = Modifier.size(26.dp))
                                } else {
                                    Text(
                                        text = PersianText.toPersianDigits(lvl.id),
                                        fontFamily = EstedadFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp,
                                        color = ModeCrosswordRose
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = lvl.titleFa,
                                    fontFamily = EstedadFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "${PersianText.toPersianDigits(lvl.words.size)} کلمه • ${lvl.category.titleFa}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = tier.color.copy(alpha = 0.18f)
                                    ) {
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
                                    text = if (done) "حل شده" else "+${PersianText.toPersianDigits(lvl.reward)} سکه",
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

private data class GridCellMeta(
    val expected: Char,
    val numberBadge: Int? = null,
    val wordRefs: List<CrosswordWord> = emptyList()
)

private val PERSIAN_KEY_ROWS = listOf(
    listOf("آ", "ا", "ب", "پ", "ت", "ث", "ج", "چ", "ح", "خ"),
    listOf("د", "ذ", "ر", "ز", "ژ", "س", "ش", "ص", "ض", "ط", "ظ"),
    listOf("ع", "غ", "ف", "ق", "ک", "گ", "ل", "م", "ن", "و", "ه", "ی")
)

@Composable
fun CrosswordPlayScreen(
    level: CrosswordLevel,
    saveData: SaveData,
    viewModel: GameViewModel,
    onBack: () -> Unit,
    onShopClick: () -> Unit,
    onNextLevel: (() -> Unit)?
) {
    BackHandler(onBack = onBack)
    val visual = LocalVisualConfig.current

    val cellMeta = remember(level.id) {
        val map = mutableMapOf<Pair<Int, Int>, GridCellMeta>()
        level.words.forEach { w ->
            w.answer.forEachIndexed { idx, ch ->
                val r = if (w.direction == "ACROSS") w.row else w.row + idx
                val c = if (w.direction == "ACROSS") w.col + idx else w.col
                val key = r to c
                val existing = map[key]
                map[key] = GridCellMeta(
                    expected = ch,
                    numberBadge = if (idx == 0) (existing?.numberBadge ?: w.number) else existing?.numberBadge,
                    wordRefs = (existing?.wordRefs ?: emptyList()) + w
                )
            }
        }
        map
    }

    val entries = remember(level.id) { mutableStateMapOf<Pair<Int, Int>, Char>() }
    var activeWord by remember(level.id) { mutableStateOf(level.words.first()) }
    var selectedCell by remember(level.id) { mutableStateOf(level.words.first().row to level.words.first().col) }
    var solved by remember(level.id) { mutableStateOf(false) }
    var hintsUsed by remember(level.id) { mutableIntStateOf(0) }
    var elapsedSec by remember(level.id) { mutableIntStateOf(0) }

    LaunchedEffect(level.id, solved) {
        while (!solved && saveData.settings.showTimer) {
            delay(1000L)
            elapsedSec++
        }
    }

    fun wordCells(w: CrosswordWord): List<Pair<Int, Int>> =
        w.answer.indices.map { i -> if (w.direction == "ACROSS") w.row to (w.col + i) else (w.row + i) to w.col }

    val activeCells = remember(activeWord) { wordCells(activeWord).toSet() }

    fun checkSolved() {
        val allCorrect = cellMeta.all { (pos, meta) ->
            val entered = entries[pos]
            entered != null && PersianText.normalizeForMatch(entered.toString()) == PersianText.normalizeForMatch(meta.expected.toString())
        }
        if (allCorrect && !solved) {
            solved = true
            viewModel.recordCrosswordCompleted(level, hintsUsed)
        }
    }

    fun typeLetter(letter: String) {
        if (solved) return
        val ch = letter.firstOrNull() ?: return
        viewModel.audioManager.playLetterTap()
        entries[selectedCell] = ch
        checkSolved()
        if (!solved) {
            val cells = wordCells(activeWord)
            val idx = cells.indexOf(selectedCell)
            if (idx in 0 until cells.lastIndex) {
                selectedCell = cells[idx + 1]
            }
        }
    }

    fun eraseLetter() {
        if (solved) return
        viewModel.audioManager.playLetterErase()
        if (entries.containsKey(selectedCell)) {
            entries.remove(selectedCell)
        } else {
            val cells = wordCells(activeWord)
            val idx = cells.indexOf(selectedCell)
            if (idx > 0) {
                selectedCell = cells[idx - 1]
                entries.remove(selectedCell)
            }
        }
    }

    WarmCartoonBackground(accentBlob = ModeCrosswordRose) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                title = level.titleFa,
                subtitle = level.category.titleFa,
                coins = saveData.coins,
                onBack = onBack,
                onCoinClick = onShopClick
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Status bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = RoundedCornerShape(12.dp), color = ModeCrosswordRose.copy(alpha = 0.2f)) {
                        Text(
                            text = if (activeWord.direction == "ACROSS") "افقی ←" else "عمودی ↓",
                            color = ModeCrosswordRose,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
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
                    Text(
                        text = "${PersianText.toPersianDigits(entries.size)}/${PersianText.toPersianDigits(cellMeta.size)} خانه",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Real intersecting RTL Persian crossword grid (col 0 on the right)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val gap = 4.dp
                        val cellSize = ((maxWidth - gap * (level.cols - 1) - 16.dp) / level.cols).coerceIn(30.dp, 50.dp)
                        Column(
                            modifier = Modifier
                                .shadow(12.dp, RoundedCornerShape(22.dp))
                                .clip(RoundedCornerShape(22.dp))
                                .background(
                                    Brush.verticalGradient(
                                        if (visual.isDark) listOf(Color(0xFF1A173B).copy(alpha = 0.90f), Color(0xFF0A0F24).copy(alpha = 0.96f))
                                        else listOf(Color(0xFFF3E8FF).copy(alpha = 0.92f), Color(0xFFE2E8F0).copy(alpha = 0.92f))
                                    )
                                )
                                .border(1.5.dp, ModeCrosswordRose.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(gap)
                        ) {
                            for (r in 0 until level.rows) {
                                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                                    for (c in 0 until level.cols) {
                                        val meta = cellMeta[r to c]
                                        if (meta == null) {
                                            Box(
                                                modifier = Modifier
                                                    .size(cellSize)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (visual.isDark) Color(0xFF0E1530).copy(alpha = 0.45f) else Color(0xFFCBD5E1).copy(alpha = 0.35f))
                                            )
                                        } else {
                                            val isSelected = (r to c) == selectedCell
                                            val inActiveWord = (r to c) in activeCells
                                            val entered = entries[r to c]
                                            val isCorrectChar = entered != null &&
                                                PersianText.normalizeForMatch(entered.toString()) == PersianText.normalizeForMatch(meta.expected.toString())
                                            val bgBrush = when {
                                                solved || (isCorrectChar && entered != null && !isSelected) ->
                                                    Brush.verticalGradient(listOf(SuccessGreen.copy(alpha = 0.42f), SuccessGreen.copy(alpha = 0.24f)))
                                                isSelected ->
                                                    Brush.verticalGradient(listOf(Color(0xFFFEF08A), PremiumGold))
                                                inActiveWord ->
                                                    Brush.verticalGradient(listOf(ModeCrosswordRose.copy(alpha = if (visual.isDark) 0.44f else 0.28f), RoyalPurple.copy(alpha = if (visual.isDark) 0.38f else 0.20f)))
                                                else ->
                                                    Brush.verticalGradient(
                                                        if (visual.isDark) listOf(Color(0xFF283568), Color(0xFF1A244D))
                                                        else listOf(Color.White, Color(0xFFF1F5F9))
                                                    )
                                            }
                                            val borderCol = when {
                                                isSelected -> Color.White
                                                inActiveWord -> PremiumGold.copy(alpha = 0.80f)
                                                else -> if (visual.isDark) Color.White.copy(alpha = 0.22f) else MaterialTheme.colorScheme.outline
                                            }
                                            val textColor = when {
                                                isSelected -> DeepNavy
                                                else -> MaterialTheme.colorScheme.onSurface
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .size(cellSize)
                                                    .shadow(if (isSelected) 6.dp else 2.dp, RoundedCornerShape(10.dp))
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(bgBrush)
                                                    .border(if (isSelected) 2.dp else 1.1.dp, borderCol, RoundedCornerShape(10.dp))
                                                    .clickable {
                                                        val pos = r to c
                                                        if (selectedCell == pos && meta.wordRefs.size > 1) {
                                                            activeWord = meta.wordRefs.firstOrNull { it != activeWord } ?: activeWord
                                                        } else if (activeWord !in meta.wordRefs) {
                                                            activeWord = meta.wordRefs.first()
                                                        }
                                                        selectedCell = pos
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (meta.numberBadge != null) {
                                                    Text(
                                                        text = PersianText.toPersianDigits(meta.numberBadge),
                                                        fontSize = 9.sp,
                                                        color = if (isSelected) DeepNavy else MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier
                                                            .align(Alignment.TopEnd)
                                                            .padding(end = 3.dp, top = 1.dp)
                                                    )
                                                }
                                                Text(
                                                    text = entered?.toString().orEmpty(),
                                                    fontFamily = EstedadFontFamily,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 18.sp,
                                                    color = textColor
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Active clue card
                GlassCard(
                    borderColor = ModeCrosswordRose.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "سرنخ ${PersianText.toPersianDigits(activeWord.number)} (${if (activeWord.direction == "ACROSS") "افقی" else "عمودی"}) • ${PersianText.toPersianDigits(activeWord.answer.length)} حرف",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = PremiumGold
                            )
                        }
                        Text(
                            text = activeWord.clue,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Word switcher chips
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(level.words) { w ->
                        val isActive = w == activeWord
                        val wordDone = wordCells(w).all { pos ->
                            val c = entries[pos]
                            val expected = cellMeta[pos]?.expected
                            c != null && expected != null && PersianText.normalizeForMatch(c.toString()) == PersianText.normalizeForMatch(expected.toString())
                        }
                        Surface(
                            onClick = {
                                activeWord = w
                                selectedCell = w.row to w.col
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                isActive -> ModeCrosswordRose
                                wordDone -> SuccessGreen.copy(alpha = 0.2f)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                Text(
                                    text = "${PersianText.toPersianDigits(w.number)}. ${if (w.direction == "ACROSS") "افقی" else "عمودی"}",
                                    color = if (isActive) Color.White else if (wordDone) SuccessGreen else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }

                if (solved) {
                    GlassCard(
                        borderColor = SuccessGreen,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(44.dp))
                            Text(
                                text = "آفرین! جدول کامل شد",
                                fontFamily = EstedadFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                color = SuccessGreen
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                ChunkyButton(
                                    text = "فهرست جداول",
                                    onClick = onBack,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    ledgeColor = MaterialTheme.colorScheme.outline,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                if (onNextLevel != null) {
                                    ChunkyButton(
                                        text = "جدول بعدی",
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
                } else {
                    // Action buttons (Hint, Direction, Erase)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            onClick = {
                                val target = wordCells(activeWord).firstOrNull { pos ->
                                    val c = entries[pos]
                                    val exp = cellMeta[pos]?.expected
                                    c == null || exp == null || PersianText.normalizeForMatch(c.toString()) != PersianText.normalizeForMatch(exp.toString())
                                } ?: cellMeta.keys.firstOrNull { pos ->
                                    val c = entries[pos]
                                    val exp = cellMeta[pos]?.expected
                                    c == null || exp == null || PersianText.normalizeForMatch(c.toString()) != PersianText.normalizeForMatch(exp.toString())
                                }
                                if (target != null && viewModel.spendCrosswordHint()) {
                                    entries[target] = cellMeta[target]!!.expected
                                    selectedCell = target
                                    hintsUsed++
                                    checkSolved()
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = PremiumGold.copy(alpha = 0.2f),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("crossword_hint_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "راهنما (${PersianText.toPersianDigits(HintType.REVEAL_LETTER.coinCost)})",
                                    color = PremiumGold,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }

                        Surface(
                            onClick = {
                                val refs = cellMeta[selectedCell]?.wordRefs ?: emptyList()
                                if (refs.size > 1) {
                                    activeWord = refs.firstOrNull { it != activeWord } ?: activeWord
                                } else {
                                    val idx = level.words.indexOf(activeWord)
                                    val next = level.words[(idx + 1) % level.words.size]
                                    activeWord = next
                                    selectedCell = next.row to next.col
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = LuminousTurquoise.copy(alpha = 0.2f),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .width(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.SwapHoriz, contentDescription = "تغییر کلمه", tint = LuminousTurquoise)
                            }
                        }

                        Surface(
                            onClick = { eraseLetter() },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .width(56.dp)
                                .testTag("crossword_erase_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "پاک کردن", tint = MaterialTheme.colorScheme.onErrorContainer)
                            }
                        }

                        Surface(
                            onClick = { entries.clear() },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .width(52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "شروع مجدد", tint = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }

                    // Compact custom Persian keyboard
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        PERSIAN_KEY_ROWS.forEach { rowKeys ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                rowKeys.forEach { key ->
                                    Surface(
                                        onClick = { typeLetter(key) },
                                        shape = RoundedCornerShape(9.dp),
                                        color = if (visual.isDark) Color(0xFF1F2B56) else Color.White,
                                        shadowElevation = 2.dp,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .border(0.8.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(9.dp))
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = key,
                                                fontFamily = EstedadFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 16.sp,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
