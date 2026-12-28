package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.AnswerSlot
import com.example.game.LetterTile
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.LocalVisualConfig
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenDark
import com.example.ui.theme.SuccessGreenDarkSoft
import com.example.ui.theme.SuccessGreenSoft
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnswerSlotsBoard(
    slots: List<AnswerSlot>,
    accentColor: Color,
    wrongShakeTrigger: Int,
    onSlotClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(wrongShakeTrigger) {
        if (wrongShakeTrigger > 0) {
            for (delta in listOf(18f, -18f, 12f, -12f, 6f, 0f)) {
                shakeOffset.animateTo(delta, animationSpec = tween(42))
            }
        }
    }

    val groupedByWord = remember(slots) {
        slots.groupBy { it.wordIndex }.toSortedMap().values.toList()
    }
    val totalLetters = slots.size
    val slotSize = when {
        totalLetters <= 6 -> 46.dp
        totalLetters <= 10 -> 40.dp
        totalLetters <= 14 -> 35.dp
        else -> 31.dp
    }
    val slotFontSize = when {
        totalLetters <= 6 -> 22.sp
        totalLetters <= 10 -> 19.sp
        else -> 16.sp
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            groupedByWord.forEach { wordSlots ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    wordSlots.sortedBy { it.indexInWord }.forEach { slot ->
                        val visual = LocalVisualConfig.current
                        val isFilled = !slot.placedLetter.isNullOrEmpty()
                        val bgColor by animateColorAsState(
                            targetValue = when {
                                slot.isLockedHint -> if (visual.isDark) SuccessGreenDarkSoft else SuccessGreenSoft
                                isFilled -> MaterialTheme.colorScheme.surface
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            animationSpec = spring(),
                            label = "slot_bg"
                        )
                        val borderColor by animateColorAsState(
                            targetValue = when {
                                slot.isLockedHint -> SuccessGreen
                                isFilled -> accentColor
                                else -> MaterialTheme.colorScheme.outline
                            },
                            animationSpec = spring(),
                            label = "slot_border"
                        )

                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(width = slotSize, height = slotSize + 4.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(bgColor)
                                .border(2.dp, borderColor, RoundedCornerShape(12.dp))
                                .clickable(
                                    enabled = isFilled && !slot.isLockedHint,
                                    onClick = { onSlotClick(slot.globalIndex) }
                                )
                                .testTag("answer_slot_${slot.globalIndex}"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isFilled) {
                                Text(
                                    text = slot.placedLetter.orEmpty(),
                                    color = if (slot.isLockedHint) {
                                        if (visual.isDark) SuccessGreen else SuccessGreenDark
                                    } else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = slotFontSize,
                                    textAlign = TextAlign.Center
                                )
                                if (slot.isLockedHint) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = "حرف ثابت",
                                        tint = (if (visual.isDark) SuccessGreen else SuccessGreenDark).copy(alpha = 0.7f),
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(2.dp)
                                            .size(10.dp)
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .widthIn(min = 14.dp)
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(accentColor.copy(alpha = 0.3f))
                                        .align(Alignment.BottomCenter)
                                        .offset(y = (-8).dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LetterTileKeyboard(
    tiles: List<LetterTile>,
    accentColor: Color,
    accentDark: Color,
    onTileClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        tiles.forEach { tile ->
            val visual = LocalVisualConfig.current
            val hidden = tile.isSelected || tile.isRemoved
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(width = 48.dp, height = 52.dp)
                    .alpha(if (hidden) 0.16f else 1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (hidden) MaterialTheme.colorScheme.outline else accentDark)
                    .clickable(
                        enabled = !hidden,
                        onClick = { onTileClick(tile.id) }
                    )
                    .testTag("letter_tile_${tile.id}"),
                contentAlignment = Alignment.TopCenter
            ) {
                if (!hidden) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(47.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.verticalGradient(
                                    if (visual.isDark) listOf(Color(0xFF233060), Color(0xFF19244B))
                                    else listOf(Color.White, Color(0xFFF1F5F9))
                                )
                            )
                            .border(2.dp, accentColor.copy(alpha = 0.6f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tile.letter,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FeedbackErrorBanner(
    message: String?,
    modifier: Modifier = Modifier
) {
    if (!message.isNullOrBlank()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(ErrorRed.copy(alpha = 0.12f))
                .border(1.5.dp, ErrorRed.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp, vertical = 9.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.labelLarge,
                color = ErrorRed,
                textAlign = TextAlign.Center
            )
        }
    }
}
