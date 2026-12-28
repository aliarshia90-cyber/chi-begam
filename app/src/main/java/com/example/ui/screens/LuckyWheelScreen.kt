package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.LuckyWheelManager
import com.example.game.PersianText
import com.example.game.SaveData
import com.example.game.WheelSpinResult
import com.example.ui.components.ChunkyButton
import com.example.ui.components.GameTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.WarmCartoonBackground
import com.example.ui.theme.CoinGoldDark
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.LuminousTurquoise
import com.example.ui.theme.NumericSemiBoldStyle
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.VazirmatnFontFamily
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

@Composable
fun LuckyWheelScreen(
    saveData: SaveData,
    todayDateKey: String,
    onSpinRequest: () -> WheelSpinResult?,
    onTickSound: () -> Unit,
    onWinSound: () -> Unit,
    onBack: () -> Unit,
    onShopClick: () -> Unit
) {
    BackHandler(onBack = onBack)

    val scope = rememberCoroutineScope()
    val rotation = remember { Animatable(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var lastResult by remember { mutableStateOf<WheelSpinResult?>(null) }
    var burstSeed by remember { mutableIntStateOf(0) }

    val canSpin = LuckyWheelManager.canSpinToday(saveData, todayDateKey)
    val rollbackDetected = LuckyWheelManager.isClockRollbackDetected(saveData, todayDateKey)
    val segments = LuckyWheelManager.SEGMENTS
    val sweepAngle = 360f / segments.size

    val glowPulse by rememberInfiniteTransition(label = "wheel_glow").animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse),
        label = "glow_alpha"
    )

    fun startSpin() {
        if (isSpinning || !canSpin) return
        val result = onSpinRequest() ?: return
        isSpinning = true
        lastResult = null
        scope.launch {
            val targetCenterAngle = result.segmentIndex * sweepAngle + sweepAngle / 2f
            // Pointer sits at top (270° in Canvas space where 0° is 3 o'clock)
            val normalizedTarget = (270f - targetCenterAngle).mod(360f)
            val currentMod = rotation.value.mod(360f)
            val extraTurns = 6 * 360f
            val finalAngle = rotation.value + extraTurns + ((normalizedTarget - currentMod).mod(360f))
            var lastTickBucket = floor(rotation.value / sweepAngle).toInt()

            rotation.animateTo(
                targetValue = finalAngle,
                animationSpec = tween(
                    durationMillis = 4600,
                    easing = CubicBezierEasing(0.14f, 0.85f, 0.16f, 1.0f)
                )
            ) {
                val bucket = floor(value / sweepAngle).toInt()
                if (bucket != lastTickBucket) {
                    lastTickBucket = bucket
                    onTickSound()
                }
            }
            isSpinning = false
            lastResult = result
            burstSeed++
            onWinSound()
        }
    }

    WarmCartoonBackground(accentBlob = PremiumGold) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                title = "گردونه شانس روزانه",
                subtitle = "کاملاً رایگان • روزی یک بار",
                coins = saveData.coins,
                onBack = onBack,
                onCoinClick = onShopClick
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                GlassCard(
                    borderColor = PremiumGold.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (canSpin) Icons.Rounded.CardGiftcard else Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = if (canSpin) PremiumGold else LuminousTurquoise
                        )
                        Text(
                            text = when {
                                rollbackDetected -> "تغییر تاریخ دستگاه شناسایی شد؛ گردونه با بازگشت تاریخ درست فعال می‌شود."
                                canSpin -> "چرخش رایگان امروز شما آماده است! بدون هیچ پرداختی امتحان کنید."
                                else -> "جایزه امروز دریافت شده است. فردا دوباره برگردید!"
                            },
                            fontFamily = VazirmatnFontFamily,
                            fontSize = 12.5.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Wheel Container with Pointer + Glow + Particle Burst
                Box(
                    modifier = Modifier
                        .widthIn(max = 330.dp)
                        .fillMaxWidth()
                        .aspectRatio(1f),
                    contentAlignment = Alignment.Center
                ) {
                    // Ambient radial glow behind wheel
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(
                                    PremiumGold.copy(alpha = 0.28f * glowPulse),
                                    RoyalPurple.copy(alpha = 0.16f * glowPulse),
                                    Color.Transparent
                                )
                            ),
                            radius = size.minDimension * 0.52f
                        )
                    }

                    // Rotating Wheel Surface
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
                            .graphicsLayer { rotationZ = rotation.value }
                    ) {
                        val diameter = size.minDimension
                        val radius = diameter / 2f
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val arcTopLeft = Offset(center.x - radius, center.y - radius)
                        val arcSize = Size(diameter, diameter)

                        segments.forEachIndexed { idx, seg ->
                            val start = idx * sweepAngle
                            drawArc(
                                color = seg.color,
                                startAngle = start,
                                sweepAngle = sweepAngle,
                                useCenter = true,
                                topLeft = arcTopLeft,
                                size = arcSize
                            )
                            drawArc(
                                color = PremiumGold.copy(alpha = 0.55f),
                                startAngle = start,
                                sweepAngle = sweepAngle,
                                useCenter = true,
                                topLeft = arcTopLeft,
                                size = arcSize,
                                style = Stroke(width = 3f)
                            )
                            // Sector golden rim stud
                            val studAngle = Math.toRadians(start.toDouble())
                            val sx = center.x + cos(studAngle).toFloat() * (radius - 10f)
                            val sy = center.y + sin(studAngle).toFloat() * (radius - 10f)
                            drawCircle(
                                color = Color(0xFFFEF08A),
                                radius = 5.5f,
                                center = Offset(sx, sy)
                            )
                        }

                        // Outer metallic gold ring
                        drawCircle(
                            brush = Brush.sweepGradient(
                                listOf(PremiumGold, Color(0xFFFEF08A), CoinGoldDark, PremiumGold)
                            ),
                            radius = radius,
                            center = center,
                            style = Stroke(width = 14f)
                        )

                        // Inner core hub
                        drawCircle(
                            brush = Brush.radialGradient(listOf(Color(0xFFFEF08A), PremiumGold, CoinGoldDark)),
                            radius = radius * 0.22f,
                            center = center
                        )
                        drawCircle(
                            color = DeepNavy,
                            radius = radius * 0.14f,
                            center = center
                        )
                    }

                    // Crisp sector legend dots in center & top pointer arrow
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(DeepNavy)
                            .border(2.dp, PremiumGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(26.dp))
                    }

                    // Fixed top gold pointer needle
                    Canvas(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .size(width = 36.dp, height = 38.dp)
                    ) {
                        val p = Path().apply {
                            moveTo(size.width / 2f, size.height)
                            lineTo(4f, 4f)
                            lineTo(size.width - 4f, 4f)
                            close()
                        }
                        drawPath(p, PremiumGold)
                        drawPath(p, Color.White.copy(alpha = 0.7f), style = Stroke(width = 2.5f))
                    }

                    // Subtle golden confetti dots after winning
                    if (burstSeed > 0 && lastResult != null) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            for (i in 0 until 20) {
                                val a = (i * 18.0 + burstSeed * 13) * Math.PI / 180.0
                                val dist = size.minDimension * (0.34f + (i % 3) * 0.06f)
                                drawCircle(
                                    color = if (i % 2 == 0) PremiumGold else LuminousTurquoise,
                                    radius = if (i % 3 == 0) 6f else 4f,
                                    center = Offset(cx + cos(a).toFloat() * dist, cy + sin(a).toFloat() * dist)
                                )
                            }
                        }
                    }
                }

                // Spin CTA Button
                ChunkyButton(
                    text = when {
                        isSpinning -> "در حال چرخش..."
                        canSpin -> "چرخاندن رایگان گردونه"
                        else -> "فردا دوباره امتحان کنید"
                    },
                    icon = if (canSpin) Icons.Rounded.Refresh else Icons.Rounded.CheckCircle,
                    enabled = canSpin && !isSpinning,
                    onClick = { startSpin() },
                    containerColor = PremiumGold,
                    ledgeColor = CoinGoldDark,
                    contentColor = DeepNavy,
                    height = 54.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "lucky_wheel_spin_button"
                )

                // Win Prize Reveal Card
                AnimatedVisibility(
                    visible = lastResult != null,
                    enter = fadeIn() + scaleIn()
                ) {
                    lastResult?.let { res ->
                        GlassCard(
                            borderColor = SuccessGreen,
                            backgroundColor = SuccessGreen.copy(alpha = 0.14f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(38.dp))
                                Text(
                                    text = "تبریک! جایزه شما: ${res.segment.labelFa}",
                                    fontFamily = VazirmatnFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (res.grantedCosmeticAlreadyOwned) {
                                        "این پوسته را قبلاً داشتید؛ به‌جای آن ${PersianText.toPersianDigits(res.fallbackCoinsGranted)} سکه دریافت کردید!"
                                    } else {
                                        res.segment.descriptionFa
                                    },
                                    fontFamily = VazirmatnFontFamily,
                                    fontSize = 13.5.sp,
                                    color = Color(0xFFE2E8F0),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // Clear Prize Legend Grid
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Info, contentDescription = null, tint = LuminousTurquoise, modifier = Modifier.size(20.dp))
                            Text(
                                text = "فهرست جوایز گردونه روزانه",
                                fontFamily = VazirmatnFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        segments.chunked(2).forEach { pair ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                pair.forEach { seg ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = seg.color.copy(alpha = 0.25f),
                                        modifier = Modifier
                                            .weight(1f)
                                            .border(1.dp, seg.color.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .clip(CircleShape)
                                                    .background(seg.color)
                                            )
                                            Text(
                                                text = seg.labelFa,
                                                fontFamily = VazirmatnFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 12.5.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Text(
                            text = "تعداد کل چرخش‌های شما: ${PersianText.toPersianDigits(saveData.wheelSpinCount)} بار • بدون شرط‌بندی و کاملاً رایگان",
                            style = NumericSemiBoldStyle.copy(fontSize = 11.5.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
