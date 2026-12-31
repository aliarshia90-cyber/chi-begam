package com.example.ui.components

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.ViewQuilt
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.Grid4x4
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameMode
import com.example.game.HubGameId
import com.example.game.PersianText
import com.example.game.ThemeMode
import com.example.ui.theme.ButtonMediumStyle
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldBright
import com.example.ui.theme.CoinGoldDark
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.LocalAppFontFamily
import com.example.ui.theme.LocalVisualConfig
import com.example.ui.theme.LuminousTurquoise
import com.example.ui.theme.NumericSemiBoldStyle
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SuccessGreen

/**
 * Multi-layer Glassmorphism backdrop with navy/purple gradient, soft glowing orbs
 * (hardware-accelerated RenderEffect blur on Android 12+ scaled by user blurIntensity),
 * and automatic crisp lightweight fallback for low-end devices.
 */
@Composable
fun WarmCartoonBackground(
    modifier: Modifier = Modifier,
    topColor: Color? = null,
    bottomColor: Color? = null,
    accentBlob: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val visual = LocalVisualConfig.current
    val bgStops = if (topColor != null && bottomColor != null) {
        listOf(topColor, bottomColor)
    } else {
        visual.bgGradient
    }
    val blob1 = accentBlob ?: when (visual.themeMode) {
        ThemeMode.CLASSIC -> Color(0xFFF59E0B)
        ThemeMode.MINIMAL -> Color(0xFFE2E8F0)
        ThemeMode.GLASS -> RoyalPurple
        ThemeMode.NIGHT -> Color(0xFFA855F7)
        ThemeMode.ADVENTURE -> Color(0xFF10B981)
    }
    val blob2 = when (visual.themeMode) {
        ThemeMode.CLASSIC -> Color(0xFF38BDF8)
        ThemeMode.MINIMAL -> Color(0xFFF1F5F9)
        ThemeMode.GLASS -> LuminousTurquoise
        ThemeMode.NIGHT -> Color(0xFF22D3EE)
        ThemeMode.ADVENTURE -> Color(0xFFF59E0B)
    }
    val blob3 = when (visual.themeMode) {
        ThemeMode.CLASSIC -> Color(0xFFFB7185)
        ThemeMode.MINIMAL -> Color(0xFFE0F2FE)
        ThemeMode.GLASS -> PremiumGold
        ThemeMode.NIGHT -> Color(0xFFEC4899)
        ThemeMode.ADVENTURE -> Color(0xFF38BDF8)
    }
    val blurRadiusDp = if (visual.highGraphics && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (visual.blurIntensity * 38f).dp
    } else 0.dp
    val equippedBackdropRes = when (visual.equippedBackdropId) {
        "bg_compass_photo" -> com.example.R.drawable.img_home_hero_photo_1798436673461
        "bg_isfahan_mosaic" -> com.example.R.drawable.img_puzzle_persian_mosaic_1798436675355
        "bg_journal_twilight" -> com.example.R.drawable.img_daily_banner_photo_1798436674231
        else -> null
    }
    val effectiveBlob3 = visual.effectAccentTint ?: blob3

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(bgStops))
    ) {
        if (equippedBackdropRes != null) {
            coil.compose.AsyncImage(
                model = equippedBackdropRes,
                contentDescription = null,
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                alpha = if (visual.isDark) 0.14f else 0.08f,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            bgStops.map { it.copy(alpha = if (visual.isDark) 0.72f else 0.80f) }
                        )
                    )
            )
        }
        if (visual.highGraphics && visual.showAmbientOrbs) {
            val orbModifier = if (blurRadiusDp > 2.dp) {
                Modifier.fillMaxSize().blur(blurRadiusDp)
            } else Modifier.fillMaxSize()
            Canvas(modifier = orbModifier) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(blob1.copy(alpha = if (visual.isDark) 0.34f else 0.50f), Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.08f),
                        radius = size.width * 0.68f
                    ),
                    radius = size.width * 0.68f,
                    center = Offset(size.width * 0.88f, size.height * 0.08f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(blob2.copy(alpha = if (visual.isDark) 0.24f else 0.44f), Color.Transparent),
                        center = Offset(size.width * 0.08f, size.height * 0.46f),
                        radius = size.width * 0.56f
                    ),
                    radius = size.width * 0.56f,
                    center = Offset(size.width * 0.08f, size.height * 0.46f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(effectiveBlob3.copy(alpha = if (visual.isDark) 0.21f else 0.38f), Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.88f),
                        radius = size.width * 0.54f
                    ),
                    radius = size.width * 0.54f,
                    center = Offset(size.width * 0.85f, size.height * 0.88f)
                )
            }
        }
        content()
    }
}

/**
 * True multi-layer frosted GlassCard with:
 * - Soft layered shadow
 * - Optical vertical frosted tint gradient
 * - Subtle diagonal specular glass sheen across the upper bevel
 * - Directional luminous rim border (top-left bright, bottom-right subtle)
 * - Tactile spring press scale respecting user animationIntensity
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = Dp.Unspecified,
    borderColor: Color? = null,
    backgroundColor: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val visual = LocalVisualConfig.current
    val effectiveRadius = if (cornerRadius != Dp.Unspecified) cornerRadius else visual.cardCornerRadius
    val shape = RoundedCornerShape(effectiveRadius)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scaleTarget = if (onClick != null && isPressed && visual.animationIntensity > 0.05f) {
        1f - (0.028f * visual.animationIntensity)
    } else 1f
    val scale by animateFloatAsState(
        targetValue = scaleTarget,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 550f),
        label = "glass_press"
    )

    val topFill = if (backgroundColor != null) {
        backgroundColor.copy(alpha = (backgroundColor.alpha + 0.06f).coerceAtMost(0.96f))
    } else visual.glassTopTint
    val bottomFill = backgroundColor ?: visual.glassBottomTint

    val rimBrush = if (borderColor != null) {
        Brush.linearGradient(
            listOf(borderColor.copy(alpha = 0.88f), borderColor.copy(alpha = 0.30f)),
            start = Offset.Zero,
            end = Offset(600f, 600f)
        )
    } else {
        Brush.linearGradient(
            listOf(visual.glassRimLight, visual.glassRimDark),
            start = Offset.Zero,
            end = Offset(600f, 600f)
        )
    }

    val shadowColor = if (visual.isDark) Color.Black.copy(alpha = 0.36f) else Color(0xFF475569).copy(alpha = 0.14f)

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (visual.highGraphics) visual.cardElevationDp else 1.dp,
                shape = shape,
                ambientColor = shadowColor,
                spotColor = shadowColor
            )
            .clip(shape)
            .background(Brush.verticalGradient(listOf(topFill, bottomFill)))
            .drawBehind {
                if (visual.highGraphics && visual.showAmbientOrbs) {
                    // Upper frosted specular sheen (Glass / Night / Classic / Adventure)
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (visual.isDark) 0.14f else 0.42f),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = size.height * 0.42f
                        ),
                        cornerRadius = CornerRadius(effectiveRadius.toPx(), effectiveRadius.toPx())
                    )
                    drawLine(
                        brush = Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = if (visual.isDark) 0.42f else 0.78f),
                                Color.Transparent
                            )
                        ),
                        start = Offset(size.width * 0.08f, 1.2f),
                        end = Offset(size.width * 0.92f, 1.2f),
                        strokeWidth = 2.0f
                    )
                }
            }
            .border(visual.cardBorderWidthDp, rimBrush, shape)
            .let {
                if (onClick != null) {
                    it.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else it
            }
    ) {
        content()
    }
}

/**
 * Raised 3D semi-glassmorphic button with specular top rim, soft bottom ledge,
 * Vazirmatn Medium typography, and spring press feedback.
 */
@Composable
fun ChunkyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = PremiumGold,
    ledgeColor: Color = CoinGoldDark,
    contentColor: Color = DeepNavy,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    cornerRadius: Dp = 18.dp,
    depth: Dp = 4.dp,
    height: Dp = 50.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp),
    testTag: String? = null
) {
    val visual = LocalVisualConfig.current
    val effectiveDepth = if (visual.useChunky3DButtons) depth else 0.dp
    val effectiveCorner = when (visual.themeMode) {
        ThemeMode.MINIMAL -> 12.dp
        ThemeMode.NIGHT -> 14.dp
        ThemeMode.ADVENTURE -> 22.dp
        else -> cornerRadius
    }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val animatePress = visual.animationIntensity > 0.05f && isPressed && enabled && visual.useChunky3DButtons
    val pressOffset by animateDpAsState(
        targetValue = if (animatePress) effectiveDepth else 0.dp,
        animationSpec = spring(stiffness = 700f),
        label = "glass_btn_press"
    )
    val effectiveContainer = if (enabled) containerColor else Color(0xFF475569)
    val effectiveLedge = if (enabled) ledgeColor else Color(0xFF334155)
    val effectiveContent = if (enabled) contentColor else Color(0xFFCBD5E1)
    val shape = RoundedCornerShape(effectiveCorner)

    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .heightIn(min = 48.dp)
            .height(height + effectiveDepth)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        if (effectiveDepth > 0.dp) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height)
                    .align(Alignment.BottomCenter)
                    .clip(shape)
                    .background(effectiveLedge.copy(alpha = 0.90f))
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .offset(y = pressOffset)
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.22f).compositeOverSafe(effectiveContainer),
                            effectiveContainer.copy(alpha = 0.96f)
                        )
                    )
                )
                .border(
                    1.2.dp,
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.14f))
                    ),
                    shape
                )
                .padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = effectiveContent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                }
                Text(
                    text = text,
                    color = effectiveContent,
                    style = ButtonMediumStyle.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun Color.compositeOverSafe(background: Color): Color {
    val a = this.alpha
    return Color(
        red = (red * a + background.red * (1 - a)).coerceIn(0f, 1f),
        green = (green * a + background.green * (1 - a)).coerceIn(0f, 1f),
        blue = (blue * a + background.blue * (1 - a)).coerceIn(0f, 1f),
        alpha = 1f
    )
}

@Composable
fun CoinPill(
    coins: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visual = LocalVisualConfig.current
    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag("coin_pill_button"),
        shape = RoundedCornerShape(50),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.horizontalGradient(
                        if (visual.isDark) {
                            listOf(Color(0xFF47310D).copy(alpha = 0.88f), Color(0xFF2B200B).copy(alpha = 0.88f))
                        } else {
                            listOf(CoinGoldBright, CoinGold.copy(alpha = 0.90f))
                        }
                    )
                )
                .border(
                    1.3.dp,
                    Brush.linearGradient(
                        listOf(CoinGoldBright.copy(alpha = 0.92f), CoinGold.copy(alpha = 0.48f))
                    ),
                    RoundedCornerShape(50)
                )
                .padding(horizontal = 11.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            GlassCoinIcon(iconSize = 23.dp)
            Text(
                text = PersianText.toPersianDigits(coins),
                color = if (visual.isDark) CoinGoldBright else DeepNavy,
                style = NumericSemiBoldStyle.copy(fontSize = 14.5.sp),
                maxLines = 1
            )
        }
    }
}

@Composable
fun GameTopBar(
    title: String,
    coins: Int,
    onBack: () -> Unit,
    onCoinClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        GlassCard(
            cornerRadius = 50.dp,
            onClick = onBack,
            modifier = Modifier
                .size(48.dp)
                .testTag("top_bar_back_button")
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "بازگشت",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            if (subtitle == null) {
                Text(
                    text = title,
                    fontFamily = LocalAppFontFamily.current,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = title,
                        fontFamily = LocalAppFontFamily.current,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.5.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        CoinPill(coins = coins, onClick = onCoinClick)
    }
}

fun GameMode.iconVector(): ImageVector = when (this) {
    GameMode.HIDDEN_LETTERS -> Icons.Rounded.Spellcheck
    GameMode.PICTURE_PHRASE -> Icons.Rounded.Image
    GameMode.THREE_CLUES -> Icons.Rounded.Lightbulb
    GameMode.HYBRID -> Icons.Rounded.Extension
    GameMode.MEMORY_MATCH -> Icons.Rounded.Grid4x4
    GameMode.SPOT_DIFFERENCE -> Icons.Rounded.Search
    GameMode.BLITZ -> Icons.Rounded.Bolt
}

fun HubGameId.iconVector(): ImageVector = when (this) {
    HubGameId.WORD_CONNECT -> Icons.Rounded.DonutLarge
    HubGameId.SUDOKU -> Icons.Rounded.Grid4x4
    HubGameId.CROSSWORD -> Icons.Rounded.GridOn
    HubGameId.PICTURE_PUZZLE -> Icons.Rounded.ViewQuilt
    HubGameId.TRIVIA -> Icons.Rounded.Psychology
    HubGameId.DECODER -> Icons.Rounded.LockOpen
    HubGameId.HIDDEN_LETTERS -> Icons.Rounded.Spellcheck
    HubGameId.PICTURE_PHRASE -> Icons.Rounded.Image
    HubGameId.THREE_CLUES -> Icons.Rounded.Lightbulb
    HubGameId.HYBRID -> Icons.Rounded.Extension
    HubGameId.MEMORY_MATCH -> Icons.Rounded.GridOn
    HubGameId.SPOT_DIFFERENCE -> Icons.Rounded.Search
    HubGameId.BLITZ -> Icons.Rounded.Bolt
}

@Composable
fun FloatingToast(
    message: String?,
    isError: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = message != null,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
        modifier = modifier
    ) {
        if (message != null) {
            val accent = if (isError) ErrorRed else SuccessGreen
            GlassCard(
                cornerRadius = 18.dp,
                borderColor = accent.copy(alpha = 0.85f),
                backgroundColor = accent.copy(alpha = 0.88f),
                onClick = onDismiss,
                modifier = Modifier
                    .padding(horizontal = 18.dp, vertical = 10.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = message,
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
