package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.CoinManager
import com.example.game.DifficultyTier
import com.example.game.GameMode
import com.example.game.GameUiState
import com.example.game.GameplayState
import com.example.game.HintType
import com.example.game.LevelManager
import com.example.game.PersianText
import com.example.ui.components.AnswerSlotsBoard
import com.example.ui.components.CelebrationOverlay
import com.example.ui.components.ChunkyButton
import com.example.ui.components.FeedbackErrorBanner
import com.example.ui.components.GameTopBar
import com.example.ui.components.GlassCoinIcon
import com.example.ui.components.LetterTileKeyboard
import com.example.ui.components.VisualClueRow
import com.example.ui.components.WarmCartoonBackground
import com.example.ui.theme.BrandCoral
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldDark
import com.example.ui.theme.CoinGoldSoft
import com.example.ui.theme.EstedadFontFamily
import com.example.ui.theme.LocalVisualConfig
import com.example.ui.theme.NumericSemiBoldStyle
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenDark
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameplayScreen(
    uiState: GameUiState,
    gameplay: GameplayState,
    levelManager: LevelManager,
    onBack: () -> Unit,
    onShopClick: () -> Unit,
    onTileClick: (Int) -> Unit,
    onSlotClick: (Int) -> Unit,
    onEraseLast: () -> Unit,
    onClearAll: () -> Unit,
    onToggleKeyboard: () -> Unit,
    onTypedAnswerChange: (String) -> Unit,
    onSubmitAnswer: () -> Unit,
    onUseHint: (HintType) -> Unit,
    onNextLevel: () -> Unit,
    onStarRevealed: (Int) -> Unit = {}
) {
    BackHandler { onBack() }

    val level = gameplay.level
    val mode = level.mode
    var showHintSheet by remember { mutableStateOf(false) }
    var pendingHintConfirm by remember { mutableStateOf<HintType?>(null) }

    val requestHintWithConfirm: (HintType) -> Unit = { hintType ->
        val owned = uiState.saveData.inventory.countOf(hintType)
        if (owned > 0) {
            onUseHint(hintType)
        } else {
            pendingHintConfirm = hintType
        }
    }

    val modeLevels = levelManager.levelsForMode(mode)
    val indexInMode = modeLevels.indexOfFirst { it.id == level.id }.let { if (it >= 0) it + 1 else 1 }
    val headerTitle = if (level.isDaily) "چالش روزانه" else "مرحله ${PersianText.toPersianDigits(indexInMode)}"
    val headerSubtitle = "${mode.titleFa} • ${level.category.titleFa}"
    val progressRatio = if (level.isDaily) 1f else (indexInMode.toFloat() / modeLevels.size.coerceAtLeast(1))

    val visual = LocalVisualConfig.current
    val surfaceCol = MaterialTheme.colorScheme.surface
    val surfaceVarCol = MaterialTheme.colorScheme.surfaceVariant
    val borderCol = MaterialTheme.colorScheme.outline
    val inkCol = MaterialTheme.colorScheme.onSurface
    val mutedCol = MaterialTheme.colorScheme.onSurfaceVariant
    val tier = DifficultyTier.fromLevel(level.difficulty)

    // Live elapsed timer (matches the time bonus used by the scoring system)
    var nowMillis by remember(level.id) { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(level.id, gameplay.victory) {
        while (gameplay.victory == null) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }
    val elapsedSec = ((nowMillis - gameplay.startedAtMillis) / 1000L).coerceAtLeast(0L)
    val showLiveTimer = uiState.saveData.settings.showTimer && gameplay.victory == null
    val timerLabel = PersianText.toPersianDigits("%02d:%02d".format(elapsedSec / 60, elapsedSec % 60))

    WarmCartoonBackground(accentBlob = mode.primaryColor) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .widthIn(max = 580.dp)
                    .align(Alignment.TopCenter)
            ) {
                GameTopBar(
                    title = headerTitle,
                    subtitle = headerSubtitle,
                    coins = uiState.saveData.coins,
                    onBack = onBack,
                    onCoinClick = onShopClick
                )

                // Progress bar + 7-tier difficulty badge
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { progressRatio },
                        color = mode.primaryColor,
                        trackColor = mode.primaryColor.copy(alpha = 0.22f),
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    if (showLiveTimer) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = mode.primaryColor.copy(alpha = 0.16f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = "زمان سپری‌شده",
                                    tint = mode.primaryColor,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = timerLabel,
                                    style = NumericSemiBoldStyle.copy(fontSize = 12.sp),
                                    color = mode.primaryColor
                                )
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = tier.color.copy(alpha = 0.2f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = "سطح سختی",
                                tint = tier.color,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = tier.titleFa,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = tier.color
                            )
                        }
                    }
                }

                // Scrollable middle gameplay area
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Question Card
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = surfaceCol,
                        shadowElevation = 5.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(2.dp, mode.primaryColor.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = level.question,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = 19.sp,
                                    lineHeight = 29.sp
                                ),
                                color = inkCol,
                                textAlign = TextAlign.Center
                            )

                            // Picture panels for Picture Phrase & Hybrid modes
                            if (level.visuals.isNotEmpty()) {
                                VisualClueRow(
                                    visuals = level.visuals,
                                    bonusVisual = level.bonusVisual,
                                    bonusVisualUnlocked = gameplay.bonusVisualUnlocked,
                                    onUnlockBonusClick = { requestHintWithConfirm(HintType.SHOW_CLUE) }
                                )
                            }

                            // Progressive clues display
                            if (level.mode == GameMode.THREE_CLUES || gameplay.revealedClueCount > 0) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    level.clues.forEachIndexed { idx, clue ->
                                        val isUnlocked = idx < gameplay.revealedClueCount
                                        if (isUnlocked) {
                                            AnimatedVisibility(
                                                visible = true,
                                                enter = expandVertically() + fadeIn()
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = mode.primaryColor.copy(alpha = if (visual.isDark) 0.18f else 0.12f),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .border(1.dp, mode.primaryColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(26.dp)
                                                                .clip(CircleShape)
                                                                .background(mode.primaryColor),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                text = PersianText.toPersianDigits(idx + 1),
                                                                style = MaterialTheme.typography.labelLarge,
                                                                color = Color.White
                                                            )
                                                        }
                                                        Text(
                                                            text = clue,
                                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                                fontWeight = FontWeight.Medium,
                                                                fontSize = 13.5.sp
                                                            ),
                                                            color = inkCol,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                    }
                                                }
                                            }
                                        } else if (level.mode == GameMode.THREE_CLUES || idx == gameplay.revealedClueCount) {
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = surfaceVarCol,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 48.dp)
                                                    .border(1.dp, borderCol, RoundedCornerShape(14.dp))
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .clickable { requestHintWithConfirm(HintType.SHOW_CLUE) }
                                                    .testTag("unlock_clue_button_${idx + 1}")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Lock,
                                                            contentDescription = null,
                                                            tint = mutedCol,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                        Text(
                                                            text = "سرنخ ${PersianText.toPersianDigits(idx + 1)} قفل است",
                                                            style = MaterialTheme.typography.labelLarge,
                                                            color = mutedCol
                                                        )
                                                    }
                                                    Text(
                                                        text = "باز کردن (${PersianText.toPersianDigits(CoinManager.COST_SHOW_CLUE)} سکه)",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = CoinGold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Info banner after using hint
                    if (!gameplay.infoBanner.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CoinGoldSoft,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, CoinGold, RoundedCornerShape(14.dp))
                        ) {
                            Text(
                                text = gameplay.infoBanner,
                                style = MaterialTheme.typography.labelLarge,
                                color = CoinGoldDark,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    // Error feedback banner
                    FeedbackErrorBanner(message = gameplay.wrongMessage)

                    // Input mode toggle chip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = surfaceCol,
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .border(1.dp, borderCol, RoundedCornerShape(50))
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onToggleKeyboard)
                                .testTag("toggle_input_mode_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (gameplay.useKeyboardMode) Icons.Rounded.Spellcheck else Icons.Rounded.Keyboard,
                                    contentDescription = null,
                                    tint = mode.primaryColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (gameplay.useKeyboardMode) "حالت چیدن حروف" else "نوشتن با کیبورد فارسی",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = inkCol
                                )
                            }
                        }
                    }

                    if (gameplay.useKeyboardMode) {
                        OutlinedTextField(
                            value = gameplay.typedAnswer,
                            onValueChange = onTypedAnswerChange,
                            placeholder = { Text("پاسخ خود را به فارسی تایپ کنید...") },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = surfaceCol,
                                unfocusedContainerColor = surfaceCol,
                                focusedBorderColor = mode.primaryColor,
                                unfocusedBorderColor = borderCol
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { onSubmitAnswer() }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("persian_answer_input")
                        )
                    } else {
                        // Multi-word RTL phrase slot display
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = surfaceCol.copy(alpha = 0.88f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.5.dp, borderCol, RoundedCornerShape(22.dp))
                                .padding(horizontal = 10.dp, vertical = 14.dp)
                        ) {
                            AnswerSlotsBoard(
                                slots = gameplay.slots,
                                accentColor = mode.primaryColor,
                                wrongShakeTrigger = gameplay.wrongShakeTrigger,
                                onSlotClick = onSlotClick
                            )
                        }

                        // Selectable Persian letter tiles
                        LetterTileKeyboard(
                            tiles = gameplay.tiles,
                            accentColor = mode.primaryColor,
                            accentDark = mode.darkColor,
                            onTileClick = onTileClick,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }

                // Bottom tactile controls bar
                Surface(
                    shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
                    color = surfaceCol,
                    shadowElevation = 10.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Erase last letter
                            ActionIconPill(
                                icon = Icons.AutoMirrored.Rounded.Backspace,
                                label = "پاک",
                                tint = mutedCol,
                                bg = surfaceVarCol,
                                onClick = onEraseLast,
                                testTag = "erase_button"
                            )
                            // Clear all
                            ActionIconPill(
                                icon = Icons.Rounded.DeleteSweep,
                                label = "همه",
                                tint = mutedCol,
                                bg = surfaceVarCol,
                                onClick = onClearAll,
                                testTag = "clear_all_button"
                            )
                            // Hint button
                            ActionIconPill(
                                icon = Icons.Rounded.TipsAndUpdates,
                                label = "راهنما",
                                tint = CoinGoldDark,
                                bg = CoinGoldSoft,
                                onClick = { showHintSheet = true },
                                testTag = "open_hints_button"
                            )
                            // Primary Confirm button
                            ChunkyButton(
                                text = "تأیید",
                                onClick = onSubmitAnswer,
                                icon = Icons.Rounded.Check,
                                containerColor = SuccessGreen,
                                ledgeColor = SuccessGreenDark,
                                height = 48.dp,
                                modifier = Modifier.weight(1f),
                                testTag = "submit_answer_button"
                            )
                        }
                    }
                }
            }

            // Victory Celebration Overlay
            if (gameplay.victory != null) {
                CelebrationOverlay(
                    victory = gameplay.victory,
                    onNextLevel = onNextLevel,
                    onBackToLevels = onBack,
                    onStarRevealed = onStarRevealed
                )
            }
        }
    }

    if (showHintSheet) {
        ModalBottomSheet(
            onDismissRequest = { showHintSheet = false },
            containerColor = surfaceCol
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "راهنماهای هوشمند",
                        fontFamily = EstedadFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        color = inkCol
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CoinGoldSoft
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            GlassCoinIcon(iconSize = 20.dp)
                            Text(
                                text = PersianText.toPersianDigits(uiState.saveData.coins),
                                style = NumericSemiBoldStyle.copy(fontSize = 13.5.sp),
                                color = CoinGoldDark
                            )
                        }
                    }
                }

                HintOptionRow(
                    hintType = HintType.REVEAL_LETTER,
                    icon = Icons.Rounded.Spellcheck,
                    accent = Color(0xFF7C3AED),
                    ownedCount = uiState.saveData.inventory.countOf(HintType.REVEAL_LETTER),
                    onClick = {
                        showHintSheet = false
                        requestHintWithConfirm(HintType.REVEAL_LETTER)
                    }
                )
                HintOptionRow(
                    hintType = HintType.REMOVE_EXTRAS,
                    icon = Icons.Rounded.AutoFixHigh,
                    accent = Color(0xFF0D9488),
                    ownedCount = uiState.saveData.inventory.countOf(HintType.REMOVE_EXTRAS),
                    onClick = {
                        showHintSheet = false
                        requestHintWithConfirm(HintType.REMOVE_EXTRAS)
                    }
                )
                HintOptionRow(
                    hintType = HintType.SHOW_CLUE,
                    icon = Icons.Rounded.Lightbulb,
                    accent = Color(0xFFEA580C),
                    ownedCount = uiState.saveData.inventory.countOf(HintType.SHOW_CLUE),
                    onClick = {
                        showHintSheet = false
                        requestHintWithConfirm(HintType.SHOW_CLUE)
                    }
                )
                HintOptionRow(
                    hintType = HintType.SKIP_LEVEL,
                    icon = Icons.Rounded.FastForward,
                    accent = BrandCoral,
                    ownedCount = uiState.saveData.inventory.countOf(HintType.SKIP_LEVEL),
                    onClick = {
                        showHintSheet = false
                        requestHintWithConfirm(HintType.SKIP_LEVEL)
                    }
                )
            }
        }
    }

    pendingHintConfirm?.let { hintType ->
        val cost = hintType.coinCost
        val currentCoins = uiState.saveData.coins
        val remaining = (currentCoins - cost).coerceAtLeast(0)
        val canAfford = currentCoins >= cost
        AlertDialog(
            onDismissRequest = { pendingHintConfirm = null },
            title = {
                Text(
                    text = "تأیید استفاده از «${hintType.titleFa}»",
                    fontFamily = EstedadFontFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (canAfford) {
                        "برای این راهنما ${PersianText.toPersianDigits(cost)} سکه از موجودی شما (${PersianText.toPersianDigits(currentCoins)} سکه) کسر می‌شود.\nموجودی باقی‌مانده: ${PersianText.toPersianDigits(remaining)} سکه."
                    } else {
                        "سکه کافی نیست! هزینه این راهنما ${PersianText.toPersianDigits(cost)} سکه است اما موجودی فعلی شما ${PersianText.toPersianDigits(currentCoins)} سکه است."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingHintConfirm = null
                        if (canAfford) onUseHint(hintType) else onShopClick()
                    },
                    modifier = Modifier.testTag("confirm_hint_spend_button")
                ) {
                    Text(
                        text = if (canAfford) "تأیید و مصرف (${PersianText.toPersianDigits(cost)} سکه)" else "رفتن به فروشگاه",
                        fontWeight = FontWeight.Bold,
                        color = if (canAfford) CoinGoldDark else BrandCoral
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingHintConfirm = null }) {
                    Text("انصراف")
                }
            }
        )
    }
}

@Composable
private fun ActionIconPill(
    icon: ImageVector,
    label: String,
    tint: Color,
    bg: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bg,
        modifier = Modifier
            .heightIn(min = 52.dp)
            .border(1.5.dp, tint.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = tint,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HintOptionRow(
    hintType: HintType,
    icon: ImageVector,
    accent: Color,
    ownedCount: Int,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = accent.copy(alpha = 0.08f),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
            .border(1.5.dp, accent.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("hint_option_${hintType.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = hintType.titleFa,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = hintType.titleFa,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = hintType.descriptionFa,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (ownedCount > 0) SuccessGreen else CoinGoldSoft
            ) {
                Text(
                    text = if (ownedCount > 0) {
                        "رایگان (${PersianText.toPersianDigits(ownedCount)})"
                    } else {
                        "${PersianText.toPersianDigits(hintType.coinCost)} سکه"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (ownedCount > 0) Color.White else CoinGoldDark,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}
