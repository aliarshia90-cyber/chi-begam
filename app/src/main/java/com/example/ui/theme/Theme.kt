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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.game.ThemeMode

// 1. Classic Playful Game Palette (vibrant royal indigo + warm gold + coral + aqua)
private val ClassicColorScheme = lightColorScheme(
    primary = Color(0xFF4F46E5),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E7FF),
    onPrimaryContainer = Color(0xFF1E1B4B),
    secondary = Color(0xFF0D9488),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = Color(0xFF134E4A),
    tertiary = Color(0xFFF59E0B),
    onTertiary = Color(0xFF1E1B4B),
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF78350F),
    background = Color(0xFFF0F4FF),
    onBackground = Color(0xFF1E1B4B),
    surface = Color.White,
    onSurface = Color(0xFF1E1B4B),
    surfaceVariant = Color(0xFFE5EAFA),
    onSurfaceVariant = Color(0xFF4338CA),
    outline = Color(0xFFC7D2FE),
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorRedSoft,
    onErrorContainer = ErrorRedDark
)

// 2. Minimal Airy Palette (crisp slate, muted indigo, whisper borders)
private val MinimalColorScheme = lightColorScheme(
    primary = Color(0xFF0F172A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE2E8F0),
    onPrimaryContainer = Color(0xFF0F172A),
    secondary = Color(0xFF0284C7),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF0C4A6E),
    tertiary = Color(0xFFD97706),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF78350F),
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF0F172A),
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF64748B),
    outline = Color(0xFFE2E8F0),
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorRedSoft,
    onErrorContainer = ErrorRedDark
)

// 3. Frosted Glass Palette (deep navy + purple + luminous gold & turquoise)
private val GlassColorScheme = darkColorScheme(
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

// 4. Night Neon Palette (obsidian midnight + electric cyan & magenta)
private val NightColorScheme = darkColorScheme(
    primary = Color(0xFF22D3EE),
    onPrimary = Color(0xFF060414),
    primaryContainer = Color(0xFF162244),
    onPrimaryContainer = Color(0xFFCFFAFE),
    secondary = Color(0xFFE879F9),
    onSecondary = Color(0xFF060414),
    secondaryContainer = Color(0xFF34105D),
    onSecondaryContainer = Color(0xFFF5D0FE),
    tertiary = Color(0xFFFACC15),
    onTertiary = Color(0xFF060414),
    tertiaryContainer = Color(0xFF422006),
    onTertiaryContainer = Color(0xFFFEF08A),
    background = Color(0xFF060414),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF0E0926),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1A1140),
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF4C2F91),
    error = Color(0xFFFB7185),
    onError = Color(0xFF060414),
    errorContainer = ErrorRedDarkSoft,
    onErrorContainer = Color(0xFFFDA4AF)
)

// 5. Adventure Expedition Palette (warm emerald-teal forest + antique parchment gold)
private val AdventureColorScheme = lightColorScheme(
    primary = Color(0xFF0F766E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCCFBF1),
    onPrimaryContainer = Color(0xFF134E4A),
    secondary = Color(0xFFB45309),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = Color(0xFF9A3412),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFEDD5),
    onTertiaryContainer = Color(0xFF7C2D12),
    background = Color(0xFFFBF6EA),
    onBackground = Color(0xFF292014),
    surface = Color(0xFFFFFBF2),
    onSurface = Color(0xFF292014),
    surfaceVariant = Color(0xFFF3E8CE),
    onSurfaceVariant = Color(0xFF6B5335),
    outline = Color(0xFFDCC9A1),
    error = Color(0xFFB91C1C),
    onError = Color.White,
    errorContainer = ErrorRedSoft,
    onErrorContainer = ErrorRedDark
)

val AppShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

/**
 * Rich structural design configuration passed down via CompositionLocal
 * so every theme alters layout, corner radii, elevation, button style, and icons.
 */
data class HooshBarandehVisualConfig(
    val themeMode: ThemeMode = ThemeMode.CLASSIC,
    val fontChoice: AppFontChoice = AppFontChoice.VAZIRMATN,
    val isDark: Boolean = false,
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
            ThemeMode.CLASSIC -> listOf(Color(0xFFEEF2FF), Color(0xFFE0E7FF), Color(0xFFFEF3C7))
            ThemeMode.MINIMAL -> listOf(Color(0xFFF8FAFC), Color(0xFFF8FAFC), Color(0xFFF1F5F9))
            ThemeMode.GLASS -> listOf(DeepNavy, DeepNavyMid, DeepNavyPurple)
            ThemeMode.NIGHT -> listOf(Color(0xFF04020F), Color(0xFF0E0728), Color(0xFF1D0840))
            ThemeMode.ADVENTURE -> listOf(Color(0xFFFAF3E0), Color(0xFFF2E6C9), Color(0xFFE2F1EB))
        }

    val cardCornerRadius: Dp
        get() = when (themeMode) {
            ThemeMode.CLASSIC -> 24.dp
            ThemeMode.MINIMAL -> 12.dp
            ThemeMode.GLASS -> 22.dp
            ThemeMode.NIGHT -> 18.dp
            ThemeMode.ADVENTURE -> 16.dp
        }

    val useChunky3DButtons: Boolean
        get() = themeMode == ThemeMode.CLASSIC || themeMode == ThemeMode.ADVENTURE

    val showAmbientOrbs: Boolean
        get() = themeMode == ThemeMode.GLASS || themeMode == ThemeMode.NIGHT || themeMode == ThemeMode.CLASSIC

    val cardElevationDp: Dp
        get() = when (themeMode) {
            ThemeMode.CLASSIC -> 8.dp
            ThemeMode.MINIMAL -> 0.dp
            ThemeMode.GLASS -> 12.dp
            ThemeMode.NIGHT -> 10.dp
            ThemeMode.ADVENTURE -> 5.dp
        }

    val cardBorderWidthDp: Dp
        get() = when (themeMode) {
            ThemeMode.CLASSIC -> 1.6.dp
            ThemeMode.MINIMAL -> 1.0.dp
            ThemeMode.GLASS -> 1.25.dp
            ThemeMode.NIGHT -> 1.5.dp
            ThemeMode.ADVENTURE -> 1.6.dp
        }

    val glassTopTint: Color
        get() = when (themeMode) {
            ThemeMode.CLASSIC -> Color.White.copy(alpha = 0.96f)
            ThemeMode.MINIMAL -> Color.White
            ThemeMode.GLASS -> Color.White.copy(alpha = 0.14f + blurIntensity * 0.06f)
            ThemeMode.NIGHT -> Color(0xFF171038).copy(alpha = 0.88f)
            ThemeMode.ADVENTURE -> Color(0xFFFFFCF3)
        }

    val glassBottomTint: Color
        get() = when (themeMode) {
            ThemeMode.CLASSIC -> Color(0xFFF7F9FF)
            ThemeMode.MINIMAL -> Color(0xFFFCFDFF)
            ThemeMode.GLASS -> Color(0xFF151E44).copy(alpha = 0.62f + blurIntensity * 0.18f)
            ThemeMode.NIGHT -> Color(0xFF0C0722).copy(alpha = 0.94f)
            ThemeMode.ADVENTURE -> Color(0xFFF6EBD2)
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
        get() = frameAccentTint?.copy(alpha = if (isDark) 0.62f else 0.80f)
            ?: when (themeMode) {
                ThemeMode.CLASSIC -> Color(0xFFC7D2FE)
                ThemeMode.MINIMAL -> Color(0xFFE2E8F0)
                ThemeMode.GLASS -> Color.White.copy(alpha = 0.30f)
                ThemeMode.NIGHT -> Color(0xFF22D3EE).copy(alpha = 0.50f)
                ThemeMode.ADVENTURE -> Color(0xFFD97706).copy(alpha = 0.45f)
            }

    val glassRimDark: Color
        get() = frameAccentTint?.copy(alpha = if (isDark) 0.22f else 0.32f)
            ?: when (themeMode) {
                ThemeMode.CLASSIC -> Color(0xFF93C5FD).copy(alpha = 0.65f)
                ThemeMode.MINIMAL -> Color(0xFFE2E8F0)
                ThemeMode.GLASS -> Color.White.copy(alpha = 0.08f)
                ThemeMode.NIGHT -> Color(0xFFE879F9).copy(alpha = 0.28f)
                ThemeMode.ADVENTURE -> Color(0xFF0F766E).copy(alpha = 0.35f)
            }

    val accentHeadlineColor: Color
        get() = when (themeMode) {
            ThemeMode.CLASSIC -> Color(0xFF4338CA)
            ThemeMode.MINIMAL -> Color(0xFF0F172A)
            ThemeMode.GLASS -> PremiumGold
            ThemeMode.NIGHT -> Color(0xFF22D3EE)
            ThemeMode.ADVENTURE -> Color(0xFF0F766E)
        }
}

val LocalVisualConfig = staticCompositionLocalOf { HooshBarandehVisualConfig() }

@Composable
fun HooshBarandehTheme(
    themeMode: ThemeMode = ThemeMode.CLASSIC,
    fontChoice: AppFontChoice = AppFontChoice.VAZIRMATN,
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
    val isDark = themeMode == ThemeMode.GLASS || themeMode == ThemeMode.NIGHT
    val colorScheme = when (themeMode) {
        ThemeMode.CLASSIC -> ClassicColorScheme
        ThemeMode.MINIMAL -> MinimalColorScheme
        ThemeMode.GLASS -> GlassColorScheme
        ThemeMode.NIGHT -> NightColorScheme
        ThemeMode.ADVENTURE -> AdventureColorScheme
    }
    val typography = buildAppTypography(scale = fontScale, fontChoice = fontChoice)
    val fontFamily = resolveFontFamily(fontChoice)
    val visualConfig = HooshBarandehVisualConfig(
        themeMode = themeMode,
        fontChoice = fontChoice,
        isDark = isDark,
        reduceAnimations = reduceAnimations,
        highGraphics = highGraphics,
        blurIntensity = blurIntensity.coerceIn(0f, 1f),
        animationIntensity = if (reduceAnimations) 0f else animationIntensity.coerceIn(0f, 1f),
        equippedFrameId = equippedFrameId,
        equippedEffectId = equippedEffectId,
        equippedBackdropId = equippedBackdropId
    )
    val themeShapes = Shapes(
        small = RoundedCornerShape((visualConfig.cardCornerRadius * 0.65f).coerceAtLeast(8.dp)),
        medium = RoundedCornerShape(visualConfig.cardCornerRadius),
        large = RoundedCornerShape(visualConfig.cardCornerRadius + 4.dp),
        extraLarge = RoundedCornerShape(visualConfig.cardCornerRadius + 8.dp)
    )

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalVisualConfig provides visualConfig,
        LocalAppFontFamily provides fontFamily
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = themeShapes,
            content = content
        )
    }
}
