package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.PersianText
import com.example.game.VictoryInfo
import com.example.ui.theme.BrandCoral
import com.example.ui.theme.BrandCoralDark
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrandTealDark
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldDark
import com.example.ui.theme.CoinGoldSoft
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EstedadFontFamily
import com.example.ui.theme.LocalVisualConfig
import com.example.ui.theme.LuminousTurquoise
import com.example.ui.theme.NumericSemiBoldStyle
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenDarkSoft
import com.example.ui.theme.SuccessGreenSoft
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun CelebrationOverlay(
    victory: VictoryInfo,
    onNextLevel: () -> Unit,
    onBackToLevels: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardScale = remember { Animatable(0.75f) }
    LaunchedEffect(victory.level.id) {
        cardScale.animateTo(1f, animationSpec = spring(dampingRatio = 0.58f, stiffness = 360f))
    }

    val confettiParticles = remember(victory.level.id) {
        val rng = Random(victory.level.id * 17)
        val palette = listOf(
            Color(0xFFFF6B35), Color(0xFF0D9488), Color(0xFFF59E0B),
            Color(0xFF7C3AED), Color(0xFFEC4899), Color(0xFF16A34A)
        )
        List(36) {
            Triple(
                Offset(rng.nextFloat(), rng.nextFloat()),
                rng.nextFloat() * 0.6f + 0.4f,
                palette[rng.nextInt(palette.size)]
            )
        }
    }
    val infiniteTransition = rememberInfiniteTransition(label = "confetti")
    val confettiPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    val visual = LocalVisualConfig.current
    val surfaceColor = MaterialTheme.colorScheme.surface
    val inkColor = MaterialTheme.colorScheme.onSurface
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xCC060B18)),
        contentAlignment = Alignment.Center
    ) {
        // Confetti burst layer
        if (!visual.reduceAnimations) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                confettiParticles.forEachIndexed { idx, (pos, speed, color) ->
                    val y = ((pos.y + confettiPhase * speed) % 1.1f) * size.height
                    val x = (pos.x + sin((confettiPhase * 6.28f + idx).toDouble()).toFloat() * 0.03f) * size.width
                    val w = 10f + (idx % 4) * 3f
                    val h = 16f + (idx % 3) * 4f
                    drawRect(
                        color = color,
                        topLeft = Offset(x, y),
                        size = Size(w * cos(confettiPhase * 3f + idx).let { if (it < 0) -it else it }.coerceAtLeast(0.35f), h)
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(30.dp),
            color = surfaceColor,
            shadowElevation = 16.dp,
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .scale(cardScale.value)
                .border(3.dp, CoinGold, RoundedCornerShape(30.dp))
        ) {
            Column(
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(
                            if (visual.isDark) listOf(Color(0xFF281F4A), surfaceColor)
                            else listOf(Color(0xFFFFFBEB), surfaceColor)
                        )
                    )
                    .padding(horizontal = 22.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_victory_art_1798406921552)
                } else null
                AsyncImage(
                    model = R.drawable.img_victory_art_1798406921552,
                    contentDescription = "جام پیروزی",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(124.dp)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .border(2.dp, CoinGold.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (victory.wasSkipped) "مرحله رد شد!" else "آفرین! درست گفتی!",
                    fontFamily = EstedadFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    color = inkColor,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 1..3) {
                        val filled = i <= victory.stars
                        Icon(
                            imageVector = if (filled) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = if (filled) "ستاره طلایی" else "ستاره خالی",
                            tint = if (filled) CoinGold else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(if (i == 2) 44.dp else 36.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (visual.isDark) SuccessGreenDarkSoft else SuccessGreenSoft,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, SuccessGreen.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "پاسخ صحیح",
                            style = MaterialTheme.typography.labelMedium,
                            color = SuccessGreen
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = victory.level.answer,
                            fontFamily = EstedadFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = inkColor,
                            textAlign = TextAlign.Center
                        )
                        if (victory.level.explanation.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = victory.level.explanation,
                                style = MaterialTheme.typography.bodySmall,
                                color = mutedColor,
                                textAlign = TextAlign.Center
                            )
                        }
                        if (victory.level.source.isNotBlank()) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "منبع: ${victory.level.source}",
                                style = MaterialTheme.typography.labelSmall,
                                color = LuminousTurquoise,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CoinGoldSoft,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            GlassCoinIcon(iconSize = 23.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when {
                                    victory.wasSkipped -> "بدون پاداش"
                                    victory.wasAlreadyClaimed -> "دریافت شده"
                                    else -> "+${PersianText.toPersianDigits(victory.rewardEarned)} سکه"
                                },
                                style = NumericSemiBoldStyle.copy(fontSize = 13.5.sp),
                                color = CoinGoldDark
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFEDE9FE),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "امتیاز: ${PersianText.toPersianDigits(victory.score)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFF5B21B6),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (victory.wasAlreadyClaimed && !victory.wasSkipped) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "پاداش سکه این مرحله قبلاً دریافت شده است.",
                        style = MaterialTheme.typography.labelSmall,
                        color = mutedColor,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))
                ChunkyButton(
                    text = if (victory.hasNextLevel) "مرحله بعد" else "بازگشت به خانه",
                    onClick = onNextLevel,
                    containerColor = BrandCoral,
                    ledgeColor = BrandCoralDark,
                    contentColor = DeepNavy,
                    icon = if (victory.hasNextLevel) Icons.Rounded.ArrowBack else Icons.Rounded.Home,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "victory_next_button"
                )
                Spacer(modifier = Modifier.height(10.dp))
                ChunkyButton(
                    text = if (victory.level.isDaily) "صفحه اصلی" else "لیست مراحل",
                    onClick = onBackToLevels,
                    containerColor = BrandTeal,
                    ledgeColor = BrandTealDark,
                    height = 48.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "victory_back_button"
                )
            }
        }
    }
}
