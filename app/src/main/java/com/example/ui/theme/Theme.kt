package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.game.ThemeMode

private val DarkGlassColorScheme = darkColorScheme(
    primary = PremiumGold,
    onPrimary = DeepNavy,
    primaryContainer = RoyalPurpleSoft,
    onPrimaryContainer = SoftWhite,
    secondary = LuminousTurquoise,
    onSecondary = DeepNavy,
    secondaryContainer = LuminousTurquoiseSoft,
    onSecondaryContainer = LuminousTurquoiseBright,
    tertiary = RoyalPurpleLight,
    onTertiary = DeepNavy,
    tertiaryContainer = PremiumGoldSoft,
    onTertiaryContainer = PremiumGoldBright,
    background = DeepNavy,
    onBackground = SoftWhite,
    surface = DeepNavySurface,
    onSurface = SoftWhite,
    surfaceVariant = DeepNavyCard,
    onSurfaceVariant = SoftWhiteMuted,
    outline = DeepNavyBorder,
    error = ErrorRed,
    onError = SoftWhite,
    errorContainer = ErrorRedDarkSoft,
    onErrorContainer = Color(0xFFFDA4AF)
)

private val MidnightPurpleColorScheme = darkColorScheme(
    primary = PremiumGoldBright,
    onPrimary = MidnightBase,
    primaryContainer = Color(0xFF3E1C80),
    onPrimaryContainer = SoftWhite,
    secondary = Color(0xFF22D3EE),
    onSecondary = MidnightBase,
    secondaryContainer = Color(0xFF172D4B),
    onSecondaryContainer = Color(0xFFA5F3FC),
    tertiary = Color(0xFFE879F9),
    onTertiary = MidnightBase,
    tertiaryContainer = Color(0xFF431554),
    onTertiaryContainer = Color(0xFFF5D0FE),
    background = MidnightBase,
    onBackground = SoftWhite,
    surface = MidnightSurface,
    onSurface = SoftWhite,
    surfaceVariant = MidnightCard,
    onSurfaceVariant = Color(0xFFE2D8FB),
    outline = MidnightBorder,
    error = ErrorRed,
    onError = SoftWhite,
    errorContainer = ErrorRedDarkSoft,
    onErrorContainer = Color(0xFFFDA4AF)
)

private val LightGlassColorScheme = lightColorScheme(
    primary = RoyalPurple,
    onPrimary = LightSurface,
    primaryContainer = ModeHiddenPurpleSoft,
    onPrimaryContainer = RoyalPurpleDark,
    secondary = LuminousTurquoiseDark,
    onSecondary = LightSurface,
    secondaryContainer = BrandTealSoft,
    onSecondaryContainer = LuminousTurquoiseDark,
    tertiary = PremiumGold,
    onTertiary = LightInk,
    tertiaryContainer = CoinGoldSoft,
    onTertiaryContainer = PremiumGoldDark,
    background = LightCanvas,
    onBackground = LightInk,
    surface = LightSurface,
    onSurface = LightInk,
    surfaceVariant = LightCardAlt,
    onSurfaceVariant = LightInkSecondary,
    outline = LightBorder,
    error = ErrorRed,
    onError = LightSurface,
    errorContainer = ErrorRedSoft,
    onErrorContainer = ErrorRedDark
)

val AppShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

data class ChiMigeVisualConfig(
    val themeMode: ThemeMode = ThemeMode.DARK_GLASS,
    val isDark: Boolean = true,
    val reduceAnimations: Boolean = false,
    val highGraphics: Boolean = true,
    val blurIntensity: Float = 0.70f,
    val animationIntensity: Float = 0.85f,
    val equippedFrameId: String = "frame_default",
    val equippedEffectId: String = "fx_default",
    val equippedBackdropId: String = "bg_default"
) {
    val bgGradient: List<Color>
        get() = when (themeMode) {
            ThemeMode.DARK_GLASS -> listOf(DeepNavy, DeepNavyMid, DeepNavyPurple)
            ThemeMode.MIDNIGHT_PURPLE -> listOf(MidnightBase, MidnightMid, MidnightViolet)
            ThemeMode.LIGHT_GLASS -> listOf(LightCanvas, LightCanvasMid, LightCanvasAqua)
        }

    val glassTopTint: Color
        get() = when {
            isDark -> Color.White.copy(alpha = 0.14f + blurIntensity * 0.06f)
            else -> Color.White.copy(alpha = 0.88f)
        }

    val glassBottomTint: Color
        get() = when (themeMode) {
            ThemeMode.DARK_GLASS -> Color(0xFF151E44).copy(alpha = 0.62f + blurIntensity * 0.18f)
            ThemeMode.MIDNIGHT_PURPLE -> Color(0xFF23104C).copy(alpha = 0.60f + blurIntensity * 0.20f)
            ThemeMode.LIGHT_GLASS -> Color(0xFFF6F8FF).copy(alpha = 0.72f + blurIntensity * 0.15f)
        }

    val frameAccentTint: Color?
        get() = when (equippedFrameId) {
            "frame_royal_gold" -> PremiumGold
            "frame_turquoise_glow" -> LuminousTurquoise
            "frame_ruby_velvet" -> Color(0xFFF43F5E)
            else -> null
        }

    val effectAccentTint: Color?
        get() = when (equippedEffectId) {
            "fx_gold_sparks" -> Color(0xFFFBBF24)
            "fx_teal_aurora" -> Color(0xFF14B8A6)
            else -> null
        }

    val glassRimLight: Color
        get() = frameAccentTint?.copy(alpha = if (isDark) 0.56f else 0.72f)
            ?: if (isDark) Color.White.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.95f)

    val glassRimDark: Color
        get() = frameAccentTint?.copy(alpha = if (isDark) 0.18f else 0.24f)
            ?: if (isDark) Color.White.copy(alpha = 0.06f) else Color(0xFF94A3B8).copy(alpha = 0.26f)
}

val LocalVisualConfig = staticCompositionLocalOf { ChiMigeVisualConfig() }

@Composable
fun ChiMigeTheme(
    themeMode: ThemeMode = ThemeMode.DARK_GLASS,
    fontScale: Float = 1f,
    reduceAnimations: Boolean = false,
    highGraphics: Boolean = true,
    blurIntensity: Float = 0.70f,
    animationIntensity: Float = 0.85f,
    equippedFrameId: String = "frame_default",
    equippedEffectId: String = "fx_default",
    equippedBackdropId: String = "bg_default",
    content: @Composable () -> Unit
) {
    val isDark = themeMode != ThemeMode.LIGHT_GLASS
    val colorScheme = when (themeMode) {
        ThemeMode.DARK_GLASS -> DarkGlassColorScheme
        ThemeMode.MIDNIGHT_PURPLE -> MidnightPurpleColorScheme
        ThemeMode.LIGHT_GLASS -> LightGlassColorScheme
    }
    val typography = buildAppTypography(fontScale)
    val visualConfig = ChiMigeVisualConfig(
        themeMode = themeMode,
        isDark = isDark,
        reduceAnimations = reduceAnimations,
        highGraphics = highGraphics,
        blurIntensity = blurIntensity.coerceIn(0f, 1f),
        animationIntensity = if (reduceAnimations) 0f else animationIntensity.coerceIn(0f, 1f),
        equippedFrameId = equippedFrameId,
        equippedEffectId = equippedEffectId,
        equippedBackdropId = equippedBackdropId
    )

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalVisualConfig provides visualConfig
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = AppShapes,
            content = content
        )
    }
}
