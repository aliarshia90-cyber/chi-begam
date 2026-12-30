package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.ClassicSessionCodec
import com.example.game.GameMode
import com.example.game.GameUiState
import com.example.game.LevelData
import com.example.game.LevelManager
import com.example.game.PersianText
import com.example.ui.components.GameTopBar
import com.example.ui.components.WarmCartoonBackground
import com.example.ui.components.iconVector
import com.example.ui.theme.CoinGold
import com.example.ui.theme.LocalVisualConfig
import com.example.ui.theme.NumericSemiBoldStyle
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.SuccessGreen

@Composable
fun LevelSelectScreen(
    mode: GameMode,
    uiState: GameUiState,
    levelManager: LevelManager,
    onLevelClick: (LevelData) -> Unit,
    onBack: () -> Unit,
    onShopClick: () -> Unit
) {
    BackHandler { onBack() }

    val levels = levelManager.levelsForMode(mode)
    val progressMap = uiState.saveData.levelProgress
    val completedCount = levelManager.completedCountForMode(mode, progressMap)
    val modeStars = levels.sumOf { progressMap[it.id]?.stars ?: 0 }
    val progressRatio = (completedCount.toFloat() / levels.size.coerceAtLeast(1)).coerceIn(0f, 1f)
    val todayKey = uiState.dailyDateKey.ifBlank { levelManager.todayDateKey() }
    val inProgressLevelIds = remember(uiState.saveData.savedClassicSessions, todayKey) {
        uiState.saveData.savedClassicSessions.values
            .mapNotNull { ClassicSessionCodec.decode(it) }
            .filter { it.hasProgress && it.isValidFor(todayKey) && !it.isDaily }
            .map { it.levelId }
            .toSet()
    }

    val visual = LocalVisualConfig.current
    val cardSurface = MaterialTheme.colorScheme.surface
    val cardInk = MaterialTheme.colorScheme.onSurface
    val cardMuted = MaterialTheme.colorScheme.onSurfaceVariant

    WarmCartoonBackground(accentBlob = mode.primaryColor) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            GameTopBar(
                title = mode.titleFa,
                coins = uiState.saveData.coins,
                onBack = onBack,
                onCoinClick = onShopClick
            )

            // Mode Progress Header Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = cardSurface,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .border(2.dp, mode.primaryColor.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                listOf(mode.primaryColor.copy(alpha = if (visual.isDark) 0.22f else 0.14f), cardSurface)
                            )
                        )
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(mode.primaryColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = mode.iconVector(),
                                    contentDescription = mode.titleFa,
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = mode.subtitleFa,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = cardInk
                                )
                                Text(
                                    text = "تکمیل‌شده: ${PersianText.toPersianDigits(completedCount)} از ${PersianText.toPersianDigits(levels.size)} مرحله",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = cardMuted
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = CoinGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = PersianText.toPersianDigits(modeStars),
                                style = MaterialTheme.typography.titleMedium,
                                color = cardInk
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { progressRatio },
                        color = mode.primaryColor,
                        trackColor = mode.primaryColor.copy(alpha = 0.2f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50))
                    )
                }
            }

            // Stage grid
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 68.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(levels, key = { _, lvl -> lvl.id }) { index, level ->
                    val progress = progressMap[level.id]
                    val unlocked = levelManager.isLevelUnlocked(level, progressMap)
                    val completed = progress?.completed == true
                    val stars = progress?.stars ?: 0
                    val inProgress = !completed && unlocked && level.id in inProgressLevelIds

                    LevelTile(
                        number = index + 1,
                        mode = mode,
                        unlocked = unlocked,
                        completed = completed,
                        stars = stars,
                        inProgress = inProgress,
                        onClick = { onLevelClick(level) },
                        modifier = Modifier.testTag("level_tile_${level.id}")
                    )
                }
            }
        }
    }
}

@Composable
private fun LevelTile(
    number: Int,
    mode: GameMode,
    unlocked: Boolean,
    completed: Boolean,
    stars: Int,
    inProgress: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visual = LocalVisualConfig.current
    val bgColor = when {
        completed -> if (visual.isDark) SuccessGreen.copy(alpha = 0.22f) else mode.softColor
        inProgress -> PremiumGold.copy(alpha = if (visual.isDark) 0.24f else 0.18f)
        unlocked -> MaterialTheme.colorScheme.surface
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    }
    val borderColor = when {
        completed -> SuccessGreen
        inProgress -> PremiumGold
        unlocked -> mode.primaryColor
        else -> MaterialTheme.colorScheme.outline
    }
    val textColor = when {
        completed -> if (visual.isDark) Color.White else mode.darkColor
        unlocked -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = modifier
            .aspectRatio(0.95f)
            .clip(RoundedCornerShape(18.dp))
            .background(if (unlocked) borderColor.copy(alpha = 0.85f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
            .clickable(onClick = onClick)
            .padding(bottom = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
                .background(bgColor)
                .border(1.5.dp, borderColor.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                .padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (!unlocked) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "قفل",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = PersianText.toPersianDigits(number),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = PersianText.toPersianDigits(number),
                    style = NumericSemiBoldStyle.copy(fontSize = 21.sp, fontWeight = FontWeight.Bold),
                    color = textColor
                )
                if (completed) {
                    Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                        for (i in 1..3) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = if (i <= stars) CoinGold else MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                } else if (inProgress) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "در حال انجام — برای ادامه بزنید",
                        tint = PremiumGold,
                        modifier = Modifier.size(15.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "باز",
                        tint = mode.primaryColor.copy(alpha = 0.45f),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
