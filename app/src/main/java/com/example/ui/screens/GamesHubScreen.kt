package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameMode
import com.example.game.HubGameId
import com.example.game.LevelManager
import com.example.game.PersianText
import com.example.game.ProContentRepository
import com.example.game.SaveData
import com.example.ui.components.CoinPill
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassGameIcon
import com.example.ui.components.WarmCartoonBackground
import com.example.game.SudokuEngine
import com.example.game.WordConnectEngine
import com.example.ui.theme.LocalAppFontFamily
import com.example.ui.theme.NumericSemiBoldStyle
import com.example.ui.theme.PremiumGold

@Composable
fun GamesHubScreen(
    levelManager: LevelManager,
    proRepo: ProContentRepository,
    saveData: SaveData,
    onOpenGame: (HubGameId) -> Unit,
    onOpenShop: () -> Unit
) {
    WarmCartoonBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "تالار بازی‌ها",
                        fontFamily = LocalAppFontFamily.current,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp,
                        color = PremiumGold
                    )
                    Text(
                        text = "اتصال حروف، سودوکو، حافظه، تفاوت‌ها و بازی‌های فکری • آفلاین",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                CoinPill(coins = saveData.coins, onClick = onOpenShop)
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(HubGameId.entries) { gameId ->
                    val (done, total) = when (gameId) {
                        HubGameId.WORD_CONNECT -> saveData.completedWordConnect.size to WordConnectEngine.STAGES.size
                        HubGameId.SUDOKU -> saveData.completedSudokus.size to SudokuEngine.PUZZLES.size
                        HubGameId.CROSSWORD -> saveData.completedCrosswords.size to proRepo.crosswordLevels.size
                        HubGameId.PICTURE_PUZZLE -> saveData.completedPuzzles.size to proRepo.puzzleLevels.size
                        HubGameId.TRIVIA -> saveData.stats.triviaCorrect to proRepo.triviaQuestions.size
                        HubGameId.DECODER -> saveData.completedDecoders.size to proRepo.decoderLevels.size
                        HubGameId.HIDDEN_LETTERS -> {
                            val list = levelManager.levelsForMode(GameMode.HIDDEN_LETTERS)
                            list.count { saveData.levelProgress[it.id]?.completed == true } to list.size
                        }
                        HubGameId.PICTURE_PHRASE -> {
                            val list = levelManager.levelsForMode(GameMode.PICTURE_PHRASE)
                            list.count { saveData.levelProgress[it.id]?.completed == true } to list.size
                        }
                        HubGameId.THREE_CLUES -> {
                            val list = levelManager.levelsForMode(GameMode.THREE_CLUES)
                            list.count { saveData.levelProgress[it.id]?.completed == true } to list.size
                        }
                        HubGameId.HYBRID -> {
                            val list = levelManager.levelsForMode(GameMode.HYBRID)
                            list.count { saveData.levelProgress[it.id]?.completed == true } to list.size
                        }
                        HubGameId.MEMORY_MATCH -> saveData.memoryBestScores.size to com.example.game.MemoryDifficulty.entries.size
                        HubGameId.SPOT_DIFFERENCE -> saveData.differenceCompleted.size to com.example.game.DifferenceEngine.stageCount()
                        HubGameId.BLITZ -> saveData.blitzGamesPlayed to 1
                    }
                    val progress = if (total > 0) (done.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f

                    GlassCard(
                        borderColor = gameId.accentColor.copy(alpha = 0.62f),
                        onClick = { onOpenGame(gameId) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("games_hub_${gameId.name}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            GlassGameIcon(gameId = gameId, iconSize = 58.dp)

                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = gameId.titleFa,
                                        fontFamily = LocalAppFontFamily.current,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(9.dp),
                                        color = gameId.accentColor.copy(alpha = 0.20f)
                                    ) {
                                        Text(
                                            text = gameId.badgeFa,
                                            color = gameId.accentColor,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = gameId.subtitleFa,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        color = gameId.accentColor,
                                        trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(50))
                                    )
                                    Text(
                                        text = "${PersianText.toPersianDigits(done)}/${PersianText.toPersianDigits(total)}",
                                        style = NumericSemiBoldStyle.copy(fontSize = 12.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
