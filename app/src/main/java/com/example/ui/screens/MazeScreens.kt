package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.DifficultyTier
import com.example.game.GameViewModel
import com.example.game.MazeLevel
import com.example.game.MazePos
import com.example.game.PersianText
import com.example.game.SaveData
import com.example.ui.components.ChunkyButton
import com.example.ui.components.GameTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.WarmCartoonBackground
import com.example.ui.theme.EstedadFontFamily
import com.example.ui.theme.LuminousTurquoise
import com.example.ui.theme.ModeMazeCyan
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenDark
import kotlinx.coroutines.delay
import kotlin.math.abs

@Composable
fun MazeHubScreen(
    levels: List<MazeLevel>,
    saveData: SaveData,
    onBack: () -> Unit,
    onShopClick: () -> Unit,
    onOpenLevel: (Int) -> Unit
) {
    BackHandler(onBack = onBack)
    WarmCartoonBackground(accentBlob = ModeMazeCyan) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                title = "هزار تو",
                subtitle = "${PersianText.toPersianDigits(saveData.completedMazes.size)} از ${PersianText.toPersianDigits(levels.size)} فتح شده",
                coins = saveData.coins,
                onBack = onBack,
                onCoinClick = onShopClick
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                items(levels, key = { it.id }) { lvl ->
                    val done = lvl.id in saveData.completedMazes
                    val hasKey = lvl.grid.any { it.contains('K') }
                    val tier = DifficultyTier.fromLevel(lvl.difficulty)
                    GlassCard(
                        borderColor = if (done) SuccessGreen.copy(alpha = 0.65f) else null,
                        onClick = { onOpenLevel(lvl.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("maze_item_${lvl.id}")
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
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (done) SuccessGreen.copy(alpha = 0.2f) else ModeMazeCyan.copy(alpha = 0.2f))
                                    .border(1.2.dp, if (done) SuccessGreen else ModeMazeCyan, RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (done) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "فتح شده", tint = SuccessGreen, modifier = Modifier.size(26.dp))
                                } else {
                                    Text(
                                        text = PersianText.toPersianDigits(lvl.id),
                                        fontFamily = EstedadFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp,
                                        color = ModeMazeCyan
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
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${PersianText.toPersianDigits(lvl.rows)}×${PersianText.toPersianDigits(lvl.cols)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (hasKey) {
                                        Icon(Icons.Rounded.VpnKey, contentDescription = "دارای کلید و در", tint = PremiumGold, modifier = Modifier.size(14.dp))
                                    }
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
fun MazePlayScreen(
    level: MazeLevel,
    saveData: SaveData,
    viewModel: GameViewModel,
    onBack: () -> Unit,
    onShopClick: () -> Unit,
    onNextLevel: (() -> Unit)?
) {
    BackHandler(onBack = onBack)

    val startPos = remember(level.id) {
        var found = MazePos(1, 1)
        level.grid.forEachIndexed { r, row ->
            val c = row.indexOf('S')
            if (c >= 0) found = MazePos(r, c)
        }
        found
    }
    val hasKeyInLevel = remember(level.id) { level.grid.any { it.contains('K') } }

    var player by remember(level.id) { mutableStateOf(startPos) }
    var hasKey by remember(level.id) { mutableStateOf(!hasKeyInLevel) }
    var steps by remember(level.id) { mutableIntStateOf(0) }
    var solved by remember(level.id) { mutableStateOf(false) }
    var timeLeft by remember(level.id) { mutableIntStateOf(level.timeLimitSec) }
    var timedOut by remember(level.id) { mutableStateOf(false) }

    LaunchedEffect(level.id, solved, timedOut) {
        if (level.timeLimitSec > 0 && saveData.settings.showTimer) {
            while (!solved && !timedOut && timeLeft > 0) {
                delay(1000L)
                timeLeft--
                if (timeLeft <= 0) timedOut = true
            }
        }
    }

    fun resetMaze() {
        player = startPos
        hasKey = !hasKeyInLevel
        steps = 0
        solved = false
        timedOut = false
        timeLeft = level.timeLimitSec
    }

    fun tryMove(dr: Int, dc: Int) {
        if (solved || timedOut) return
        val nr = player.row + dr
        val nc = player.col + dc
        if (nr !in 0 until level.rows || nc !in 0 until level.cols) return
        val cell = level.grid[nr][nc]
        if (cell == '#') return
        if (cell == 'D' && !hasKey) {
            viewModel.audioManager.playWrong()
            return
        }
        player = MazePos(nr, nc)
        steps++
        viewModel.audioManager.playLetterTap()
        if (cell == 'K' && !hasKey) {
            hasKey = true
            viewModel.audioManager.playCoin()
        }
        if (cell == 'E') {
            solved = true
            viewModel.recordMazeCompleted(level)
        }
    }

    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }

    WarmCartoonBackground(
        topColor = Color(0xFF060B1A),
        bottomColor = Color(0xFF0B1733),
        accentBlob = ModeMazeCyan
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                title = level.titleFa,
                subtitle = "گام‌ها: ${PersianText.toPersianDigits(steps)}",
                coins = saveData.coins,
                onBack = onBack,
                onCoinClick = onShopClick
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (hasKeyInLevel) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (hasKey) SuccessGreen.copy(alpha = 0.22f) else PremiumGold.copy(alpha = 0.22f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = if (hasKey) Icons.Rounded.VpnKey else Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = if (hasKey) SuccessGreen else PremiumGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (hasKey) "کلید پیدا شد!" else "ابتدا کلید را بردار",
                                    color = if (hasKey) SuccessGreen else PremiumGold,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "به خروجی فیروزه‌ای برسید",
                            color = ModeMazeCyan,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    if (level.timeLimitSec > 0 && saveData.settings.showTimer) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.Timer, contentDescription = null, tint = if (timeLeft < 15) MaterialTheme.colorScheme.error else ModeMazeCyan, modifier = Modifier.size(18.dp))
                            Text(
                                text = PersianText.toPersianDigits("%02d:%02d".format(timeLeft / 60, timeLeft % 60)),
                                color = if (timeLeft < 15) MaterialTheme.colorScheme.error else Color.White,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    Surface(
                        onClick = { resetMaze() },
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.1f),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "شروع مجدد", tint = Color.White)
                        }
                    }
                }

                // Glowing Maze Canvas (LTR so row/col match D-pad left/right!)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color(0xFF060B18))
                            .border(2.dp, ModeMazeCyan.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
                            .pointerInput(level.id, solved, timedOut) {
                                detectDragGestures(
                                    onDragStart = { dragX = 0f; dragY = 0f },
                                    onDragEnd = {
                                        val threshold = 24f
                                        if (abs(dragX) > abs(dragY) && abs(dragX) > threshold) {
                                            tryMove(0, if (dragX > 0) 1 else -1)
                                        } else if (abs(dragY) > threshold) {
                                            tryMove(if (dragY > 0) 1 else -1, 0)
                                        }
                                        dragX = 0f; dragY = 0f
                                    }
                                ) { change, dragAmount ->
                                    change.consume()
                                    dragX += dragAmount.x
                                    dragY += dragAmount.y
                                }
                            }
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                            val cellW = size.width / level.cols
                            val cellH = size.height / level.rows
                            for (r in 0 until level.rows) {
                                for (c in 0 until level.cols) {
                                    val ch = level.grid[r][c]
                                    val topLeft = Offset(c * cellW, r * cellH)
                                    val cellSize = Size(cellW, cellH)
                                    val center = Offset(c * cellW + cellW / 2f, r * cellH + cellH / 2f)
                                    when (ch) {
                                        '#' -> {
                                            drawRoundRect(
                                                brush = Brush.verticalGradient(listOf(Color(0xFF1D4E89), Color(0xFF11224E))),
                                                topLeft = topLeft + Offset(1f, 1f),
                                                size = Size(cellW - 2f, cellH - 2f),
                                                cornerRadius = CornerRadius(5f, 5f)
                                            )
                                            drawRoundRect(
                                                color = ModeMazeCyan.copy(alpha = 0.24f),
                                                topLeft = topLeft + Offset(2f, 2f),
                                                size = Size(cellW - 4f, cellH * 0.28f),
                                                cornerRadius = CornerRadius(4f, 4f)
                                            )
                                        }
                                        'E' -> {
                                            drawCircle(LuminousTurquoise.copy(alpha = 0.28f), cellW * 0.48f, center)
                                            drawCircle(LuminousTurquoise, cellW * 0.32f, center)
                                        }
                                        'K' -> {
                                            if (!hasKey) {
                                                drawCircle(PremiumGold.copy(alpha = 0.3f), cellW * 0.46f, center)
                                                drawCircle(PremiumGold, cellW * 0.26f, center)
                                            }
                                        }
                                        'D' -> {
                                            if (!hasKey) {
                                                drawRoundRect(
                                                    color = Color(0xFFEF4444),
                                                    topLeft = topLeft + Offset(3f, 3f),
                                                    size = Size(cellW - 6f, cellH - 6f),
                                                    cornerRadius = CornerRadius(6f, 6f)
                                                )
                                            } else {
                                                drawRoundRect(
                                                    color = SuccessGreen.copy(alpha = 0.28f),
                                                    topLeft = topLeft + Offset(4f, 4f),
                                                    size = Size(cellW - 8f, cellH - 8f),
                                                    cornerRadius = CornerRadius(6f, 6f)
                                                )
                                            }
                                        }
                                        else -> {
                                            drawRect(Color(0xFF0A142C), topLeft, cellSize)
                                        }
                                    }
                                }
                            }
                            // Glowing player orb
                            val px = player.col * cellW + cellW / 2f
                            val py = player.row * cellH + cellH / 2f
                            drawCircle(Color(0xFF7C3AED).copy(alpha = 0.45f), cellW * 0.52f, Offset(px, py))
                            drawCircle(
                                Brush.radialGradient(listOf(Color.White, Color(0xFF2DD4BF), Color(0xFF7C3AED))),
                                radius = cellW * 0.33f,
                                center = Offset(px, py)
                            )
                        }
                    }
                }

                if (solved || timedOut) {
                    GlassCard(
                        borderColor = if (solved) SuccessGreen else MaterialTheme.colorScheme.error,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = if (solved) "آفرین! از هزارتو خارج شدید" else "زمان به پایان رسید!",
                                fontFamily = EstedadFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                color = if (solved) SuccessGreen else MaterialTheme.colorScheme.error
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                ChunkyButton(
                                    text = if (solved) "فهرست" else "تلاش دوباره",
                                    onClick = if (solved) onBack else ::resetMaze,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    ledgeColor = MaterialTheme.colorScheme.outline,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                if (solved && onNextLevel != null) {
                                    ChunkyButton(
                                        text = "هزارتوی بعدی",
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
                    // Tactile D-Pad (LTR so arrows point true screen directions!)
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            DPadButton(Icons.Rounded.KeyboardArrowUp, "بالا", "maze_up") { tryMove(-1, 0) }
                            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                DPadButton(Icons.Rounded.KeyboardArrowLeft, "چپ", "maze_left") { tryMove(0, -1) }
                                Spacer(Modifier.width(48.dp))
                                DPadButton(Icons.Rounded.KeyboardArrowRight, "راست", "maze_right") { tryMove(0, 1) }
                            }
                            DPadButton(Icons.Rounded.KeyboardArrowDown, "پایین", "maze_down") { tryMove(1, 0) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DPadButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDesc: String,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(17.dp),
        color = Color(0xFF122347).copy(alpha = 0.88f),
        shadowElevation = 8.dp,
        modifier = Modifier
            .size(58.dp)
            .border(
                1.5.dp,
                Brush.linearGradient(listOf(ModeMazeCyan.copy(alpha = 0.85f), Color.White.copy(alpha = 0.20f))),
                RoundedCornerShape(17.dp)
            )
            .testTag(tag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDesc, tint = Color(0xFFA5F3FC), modifier = Modifier.size(30.dp))
        }
    }
}
