package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.DecoderKind
import com.example.game.DecoderLevel
import com.example.game.DifficultyTier
import com.example.game.GameViewModel
import com.example.game.PersianText
import com.example.game.SaveData
import com.example.ui.components.ChunkyButton
import com.example.ui.components.GameTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.WarmCartoonBackground
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.EstedadFontFamily
import com.example.ui.theme.LuminousTurquoise
import com.example.ui.theme.ModeDecoderEmerald
import com.example.ui.theme.NumericSemiBoldStyle
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenDark

@Composable
fun DecoderHubScreen(
    levels: List<DecoderLevel>,
    saveData: SaveData,
    onBack: () -> Unit,
    onShopClick: () -> Unit,
    onOpenLevel: (Int) -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedKind by remember { mutableStateOf<DecoderKind?>(null) }
    val filtered = remember(selectedKind, levels) {
        if (selectedKind == null) levels else levels.filter { it.kind == selectedKind }
    }

    val visual = com.example.ui.theme.LocalVisualConfig.current
    WarmCartoonBackground(
        topColor = if (visual.isDark) Color(0xFF04151B) else null,
        bottomColor = if (visual.isDark) Color(0xFF07232A) else null,
        accentBlob = ModeDecoderEmerald
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                title = "رمزگشا",
                subtitle = "${PersianText.toPersianDigits(saveData.completedDecoders.size)} از ${PersianText.toPersianDigits(levels.size)} کشف شده",
                coins = saveData.coins,
                onBack = onBack,
                onCoinClick = onShopClick
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    DecoderFilterChip("همه", selectedKind == null) { selectedKind = null }
                }
                items(DecoderKind.entries) { kind ->
                    DecoderFilterChip(kind.titleFa, selectedKind == kind) { selectedKind = kind }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { lvl ->
                    val done = lvl.id in saveData.completedDecoders
                    val tier = DifficultyTier.fromLevel(lvl.difficulty)
                    GlassCard(
                        borderColor = if (done) SuccessGreen.copy(alpha = 0.6f) else null,
                        onClick = { onOpenLevel(lvl.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("decoder_item_${lvl.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 15.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(if (done) SuccessGreen.copy(alpha = 0.2f) else ModeDecoderEmerald.copy(alpha = 0.2f))
                                    .border(1.2.dp, if (done) SuccessGreen else ModeDecoderEmerald, RoundedCornerShape(13.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (done) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "حل شده", tint = SuccessGreen, modifier = Modifier.size(24.dp))
                                } else {
                                    Text(
                                        text = PersianText.toPersianDigits(lvl.id),
                                        fontFamily = EstedadFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 16.sp,
                                        color = ModeDecoderEmerald
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = lvl.kind.titleFa,
                                    fontFamily = EstedadFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Surface(shape = RoundedCornerShape(8.dp), color = tier.color.copy(alpha = 0.18f)) {
                                        Text(
                                            text = tier.titleFa,
                                            color = tier.color,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = "${PersianText.toPersianDigits(lvl.tokens.size)} نشانه",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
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
private fun DecoderFilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) ModeDecoderEmerald else MaterialTheme.colorScheme.surfaceVariant,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DecoderPlayScreen(
    level: DecoderLevel,
    saveData: SaveData,
    viewModel: GameViewModel,
    onBack: () -> Unit,
    onShopClick: () -> Unit,
    onNextLevel: (() -> Unit)?
) {
    BackHandler(onBack = onBack)
    var selectedIdx by remember(level.id) { mutableStateOf<Int?>(null) }
    var showHint by remember(level.id) { mutableStateOf(false) }
    var solved by remember(level.id) { mutableStateOf(false) }
    val tier = DifficultyTier.fromLevel(level.difficulty)
    val visual = com.example.ui.theme.LocalVisualConfig.current

    WarmCartoonBackground(accentBlob = ModeDecoderEmerald) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                title = "رمزگشا • ${PersianText.toPersianDigits(level.id)}",
                subtitle = level.kind.titleFa,
                coins = saveData.coins,
                onBack = onBack,
                onCoinClick = onShopClick
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = RoundedCornerShape(10.dp), color = tier.color.copy(alpha = 0.18f)) {
                        Text(
                            text = "سطح ${tier.titleFa}",
                            color = tier.color,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Surface(
                        onClick = { showHint = !showHint },
                        shape = RoundedCornerShape(12.dp),
                        color = PremiumGold.copy(alpha = 0.2f),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Icon(Icons.Rounded.Lightbulb, contentDescription = "راهنما", tint = PremiumGold, modifier = Modifier.size(18.dp))
                            Text(
                                text = if (showHint) "مخفی کردن سرنخ" else "سرنخ رایگان",
                                color = PremiumGold,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }

                GlassCard(borderColor = ModeDecoderEmerald.copy(alpha = 0.55f), modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = level.prompt,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )

                        // Render mathematical/sequence tokens in LTR order so sequences read logically
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                level.tokens.forEach { token ->
                                    val isUnknown = token.contains("؟")
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = Color.Transparent,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                Brush.verticalGradient(
                                                    if (isUnknown) listOf(PremiumGold.copy(alpha = 0.34f), PremiumGold.copy(alpha = 0.16f))
                                                    else listOf(ModeDecoderEmerald.copy(alpha = 0.28f), Color(0xFF064E3B).copy(alpha = 0.45f))
                                                )
                                            )
                                            .border(
                                                1.5.dp,
                                                if (isUnknown) PremiumGold else ModeDecoderEmerald.copy(alpha = 0.78f),
                                                RoundedCornerShape(14.dp)
                                            )
                                    ) {
                                        Text(
                                            text = token,
                                            style = NumericSemiBoldStyle.copy(fontSize = 21.sp, fontWeight = FontWeight.Bold),
                                            color = if (isUnknown) PremiumGold else if (visual.isDark) Color(0xFFD1FAE5) else Color(0xFF065F46),
                                            modifier = Modifier.padding(horizontal = 15.dp, vertical = 11.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (showHint && level.hint.isNotBlank()) {
                    GlassCard(borderColor = PremiumGold.copy(alpha = 0.6f), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = PremiumGold)
                            Text(
                                text = level.hint,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // 4 choice buttons
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    level.options.forEachIndexed { idx, opt ->
                        val isChosen = selectedIdx == idx
                        val isRight = idx == level.correctOptionIndex
                        val bgColor = when {
                            solved && isRight -> SuccessGreen.copy(alpha = 0.25f)
                            isChosen && !isRight -> ErrorRed.copy(alpha = 0.22f)
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        val borderColor = when {
                            solved && isRight -> SuccessGreen
                            isChosen && !isRight -> ErrorRed
                            else -> MaterialTheme.colorScheme.outline
                        }
                        Surface(
                            onClick = {
                                if (solved) return@Surface
                                selectedIdx = idx
                                if (idx == level.correctOptionIndex) {
                                    solved = true
                                    viewModel.recordDecoderCompleted(level)
                                } else {
                                    viewModel.audioManager.playWrong()
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = bgColor,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
                                .testTag("decoder_option_$idx")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = opt,
                                    fontFamily = EstedadFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (solved && isRight) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "پاسخ صحیح", tint = SuccessGreen)
                                }
                            }
                        }
                    }
                }

                if (solved) {
                    GlassCard(borderColor = SuccessGreen, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "تحلیل رمز:",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = LuminousTurquoise
                            )
                            Text(
                                text = level.explanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                ChunkyButton(
                                    text = "فهرست رمزها",
                                    onClick = onBack,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    ledgeColor = MaterialTheme.colorScheme.outline,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                if (onNextLevel != null) {
                                    ChunkyButton(
                                        text = "رمز بعدی",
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
}
