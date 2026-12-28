package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Home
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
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
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.RoyalPurpleLight
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenDarkSoft
import com.example.ui.theme.SuccessGreenSoft
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun CelebrationOverlay(
    victory: VictoryInfo,
    onNextLevel: () -> Unit,
    onBackToLevels: () -> Unit,
    onStarRevealed: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val visual = LocalVisualConfig.current
    val animEnabled = !visual.reduceAnimations && visual.animationIntensity > 0.05f

    val overlayAlpha = remember { Animatable(if (animEnabled) 0f else 1f) }
    val cardScale = remember { Animatable(if (animEnabled) 0.78f else 1f) }
    val starScales = remember(victory.level.id) {
        List(3) { Animatable(if (animEnabled) 0f else 1f) }
    }
    val scoreAnim = remember(victory.level.id) { Animatable(if (animEnabled) 0f else victory.score.toFloat()) }
    val coinsAnim = remember(victory.level.id) { Animatable(if (animEnabled) 0f else victory.rewardEarned.toFloat()) }
    val xpAnim = remember(victory.level.id) { Animatable(if (animEnabled) 0f else victory.xpEarned.toFloat()) }
    val ctaAlpha = remember(victory.level.id) { Animatable(if (animEnabled) 0f else 1f) }

    LaunchedEffect(victory.level.id, animEnabled) {
        if (!animEnabled) return@LaunchedEffect
        launch { overlayAlpha.animateTo(1f, tween(240)) }
        launch {
            cardScale.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = 360f))
        }
        // Staggered star pop-in with ascending chimes
        for (i in 0 until 3) {
            launch {
                delay(180L + i * 190L)
                if (i < victory.stars) onStarRevealed(i + 1)
                starScales[i].animateTo(1f, spring(dampingRatio = 0.48f, stiffness = 420f))
            }
        }
        // Smooth count-up for Score, Coins, XP
        launch {
            delay(280L)
            scoreAnim.animateTo(victory.score.toFloat(), tween(680, easing = FastOutSlowInEasing))
        }
        launch {
            delay(360L)
            coinsAnim.animateTo(victory.rewardEarned.toFloat(), tween(650, easing = FastOutSlowInEasing))
        }
        launch {
            delay(400L)
            xpAnim.animateTo(victory.xpEarned.toFloat(), tween(600, easing = FastOutSlowInEasing))
        }
        // Subtle entrance for the Next Level button
        launch {
            delay(520L)
            ctaAlpha.animateTo(1f, tween(300))
        }
    }

    val goldenParticles = remember(victory.level.id) {
        val rng = Random(victory.level.id * 31)
        val palette = listOf(
            Color(0xFFFDE047), Color(0xFFF59E0B), Color(0xFF2DD4BF),
            Color(0xFFFEF3C7), Color(0xFFA78BFA)
        )
        List(32) {
            Triple(
                Offset(rng.nextFloat(), rng.nextFloat()),
                rng.nextFloat() * 0.45f + 0.25f,
                palette[rng.nextInt(palette.size)]
            )
        }
    }
    val infiniteTransition = rememberInfiniteTransition(label = "victory_glow")
    val particlePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle_phase"
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    val titleText = when {
        victory.wasSkipped -> "مرحله رد شد!"
        victory.stars == 3 -> "فوق‌العاده! بدون هیچ راهنمایی!"
        victory.stars == 2 -> "آفرین! عملکرد عالی بود!"
        else -> "احسنت! مرحله حل شد!"
    }
    val surfaceColor = MaterialTheme.colorScheme.surface
    val inkColor = MaterialTheme.colorScheme.onSurface
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .fillMaxSize()
            .alpha(overlayAlpha.value)
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xD91E1B4B), Color(0xEA050A18))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Golden shimmer particles layer (lightweight for mid-range phones)
        if (animEnabled) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Soft golden center halo
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(PremiumGold.copy(alpha = 0.26f), Color.Transparent),
                        center = Offset(size.width / 2f, size.height * 0.42f),
                        radius = size.minDimension * 0.48f * glowPulse
                    ),
                    radius = size.minDimension * 0.48f * glowPulse,
                    center = Offset(size.width / 2f, size.height * 0.42f)
                )
                goldenParticles.forEachIndexed { idx, (pos, speed, color) ->
                    val y = ((pos.y + particlePhase * speed) % 1.05f) * size.height
                    val x = (pos.x + sin((particlePhase * 6.28f + idx).toDouble()).toFloat() * 0.025f) * size.width
                    val r = (3.5f + (idx % 4) * 1.8f) * (0.7f + 0.3f * cos(particlePhase * 6.28f + idx))
                    drawCircle(
                        color = color.copy(alpha = (0.45f + 0.45f * sin(particlePhase * 6.28f + idx * 0.7f)).coerceIn(0.15f, 0.9f)),
                        radius = r,
                        center = Offset(x, y)
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(30.dp),
            color = Color.Transparent,
            shadowElevation = 20.dp,
            modifier = Modifier
                .padding(horizontal = 22.dp)
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .scale(cardScale.value)
                .clip(RoundedCornerShape(30.dp))
                .background(
                    Brush.verticalGradient(
                        if (visual.isDark) listOf(Color(0xEE1E293B), Color(0xF20F172A))
                        else listOf(Color(0xFCFFFFFF), Color(0xFAFFFBEB))
                    )
                )
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(
                        listOf(PremiumGold, LuminousTurquoise.copy(alpha = 0.75f), PremiumGold.copy(alpha = 0.85f))
                    ),
                    shape = RoundedCornerShape(30.dp)
                )
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_victory_trophy_photo_1798436675096)
                } else null
                Box(contentAlignment = Alignment.Center) {
                    AsyncImage(
                        model = R.drawable.img_victory_trophy_photo_1798436675096,
                        contentDescription = "جام پیروزی",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(116.dp)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(24.dp))
                            .border(2.dp, PremiumGold.copy(alpha = 0.7f), RoundedCornerShape(24.dp))
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = titleText,
                    fontFamily = EstedadFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 21.sp,
                    color = inkColor,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 0 until 3) {
                        val filled = i < victory.stars
                        Icon(
                            imageVector = if (filled) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = if (filled) "ستاره طلایی" else "ستاره خالی",
                            tint = if (filled) CoinGold else MaterialTheme.colorScheme.outline,
                            modifier = Modifier
                                .size(if (i == 1) 48.dp else 38.dp)
                                .scale(starScales[i].value)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (visual.isDark) SuccessGreenDarkSoft else SuccessGreenSoft,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.4.dp, SuccessGreen.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 11.dp, horizontal = 14.dp),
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
                            fontSize = 21.sp,
                            color = inkColor,
                            textAlign = TextAlign.Center
                        )
                        if (victory.level.explanation.isNotBlank()) {
                            Spacer(modifier = Modifier.height(5.dp))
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
                // Count-up rewards row: Coins | Score | XP
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (visual.isDark) PremiumGold.copy(alpha = 0.16f) else CoinGoldSoft,
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, PremiumGold.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            GlassCoinIcon(iconSize = 20.dp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = when {
                                    victory.wasSkipped -> "—"
                                    victory.wasAlreadyClaimed -> "گرفته‌شده"
                                    else -> "+${PersianText.toPersianDigits(coinsAnim.value.toInt())}"
                                },
                                style = NumericSemiBoldStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
                                color = if (visual.isDark) PremiumGold else CoinGoldDark
                            )
                            Text("سکه", style = MaterialTheme.typography.labelSmall, color = mutedColor)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (visual.isDark) RoyalPurpleLight.copy(alpha = 0.16f) else Color(0xFFEDE9FE),
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, RoyalPurpleLight.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = RoyalPurpleLight, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = PersianText.toPersianDigits(scoreAnim.value.toInt()),
                                style = NumericSemiBoldStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
                                color = if (visual.isDark) RoyalPurpleLight else Color(0xFF5B21B6)
                            )
                            Text("امتیاز", style = MaterialTheme.typography.labelSmall, color = mutedColor)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = LuminousTurquoise.copy(alpha = 0.16f),
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, LuminousTurquoise.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Rounded.Bolt, contentDescription = null, tint = LuminousTurquoise, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "+${PersianText.toPersianDigits(xpAnim.value.toInt())}",
                                style = NumericSemiBoldStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
                                color = LuminousTurquoise
                            )
                            Text("XP", style = MaterialTheme.typography.labelSmall, color = mutedColor)
                        }
                    }
                }

                // Bonus pills for streak / level-up
                if (victory.streakBonusCoins > 0 || victory.leveledUp) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (victory.streakBonusCoins > 0) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = PremiumGold.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "پاداش زنجیره‌ای +${PersianText.toPersianDigits(victory.streakBonusCoins)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = PremiumGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (victory.leveledUp) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SuccessGreen.copy(alpha = 0.22f)
                            ) {
                                Text(
                                    text = "ارتقای سطح! +${PersianText.toPersianDigits(victory.levelUpBonusCoins)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = SuccessGreen,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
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

                Spacer(modifier = Modifier.height(16.dp))
                Column(modifier = Modifier.fillMaxWidth().alpha(ctaAlpha.value)) {
                    ChunkyButton(
                        text = if (victory.hasNextLevel) "مرحله بعد" else "بازگشت به خانه",
                        onClick = onNextLevel,
                        containerColor = BrandCoral,
                        ledgeColor = BrandCoralDark,
                        contentColor = DeepNavy,
                        icon = if (victory.hasNextLevel) Icons.AutoMirrored.Rounded.ArrowBack else Icons.Rounded.Home,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "victory_next_button"
                    )
                    Spacer(modifier = Modifier.height(9.dp))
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
}
