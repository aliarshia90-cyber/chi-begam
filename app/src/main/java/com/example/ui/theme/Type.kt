package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

/**
 * 4 Real Bundled Persian Fonts (all SIL OFL 1.1, zero network dependency):
 * - Vazirmatn: modern, crisp, standard UI typography
 * - Estedad: balanced geometric Persian letterforms
 * - Lalezar: bold, playful display typography tailored for games
 * - Noto Sans Arabic: highly legible Persian/Arabic standard
 */
enum class AppFontChoice(val key: String, val titleFa: String, val subtitleFa: String) {
    VAZIRMATN("VAZIRMATN", "وزیرمتن (Vazirmatn)", "خوانا، مدرن و استاندارد"),
    ESTEDAD("ESTEDAD", "استعداد (Estedad)", "هندسی، شیک و متعادل"),
    LALEZAR("LALEZAR", "لاله‌زار (Lalezar)", "پرانرژی، بازی‌محور و ضخیم"),
    NOTO_SANS("NOTO_SANS", "نوتو سنس (Noto)", "شفاف، مینیمال و یکدست");

    companion object {
        fun fromKey(key: String?): AppFontChoice =
            entries.firstOrNull { it.key == key } ?: VAZIRMATN
    }
}

val VazirmatnRealFontFamily = FontFamily(
    Font(R.font.vazirmatn, FontWeight.Normal),
    Font(R.font.vazirmatn, FontWeight.Medium),
    Font(R.font.vazirmatn, FontWeight.SemiBold),
    Font(R.font.vazirmatn, FontWeight.Bold),
    Font(R.font.vazirmatn, FontWeight.ExtraBold)
)

val EstedadRealFontFamily = FontFamily(
    Font(R.font.estedad, FontWeight.Normal),
    Font(R.font.estedad, FontWeight.Medium),
    Font(R.font.estedad, FontWeight.SemiBold),
    Font(R.font.estedad, FontWeight.Bold),
    Font(R.font.estedad, FontWeight.ExtraBold)
)

val LalezarRealFontFamily = FontFamily(
    Font(R.font.lalezar, FontWeight.Normal),
    Font(R.font.lalezar, FontWeight.Medium),
    Font(R.font.lalezar, FontWeight.SemiBold),
    Font(R.font.lalezar, FontWeight.Bold),
    Font(R.font.lalezar, FontWeight.ExtraBold)
)

val NotoSansArabicFontFamily = FontFamily(
    Font(R.font.noto_sans_arabic, FontWeight.Normal),
    Font(R.font.noto_sans_arabic, FontWeight.Medium),
    Font(R.font.noto_sans_arabic, FontWeight.SemiBold),
    Font(R.font.noto_sans_arabic, FontWeight.Bold),
    Font(R.font.noto_sans_arabic, FontWeight.ExtraBold)
)

fun resolveFontFamily(choice: AppFontChoice): FontFamily = when (choice) {
    AppFontChoice.VAZIRMATN -> VazirmatnRealFontFamily
    AppFontChoice.ESTEDAD -> EstedadRealFontFamily
    AppFontChoice.LALEZAR -> LalezarRealFontFamily
    AppFontChoice.NOTO_SANS -> NotoSansArabicFontFamily
}

val LocalAppFontFamily = staticCompositionLocalOf { VazirmatnRealFontFamily }

// Legacy top-level references retained for compatibility with existing screens
val VazirmatnFontFamily = VazirmatnRealFontFamily
val LalezarFontFamily = LalezarRealFontFamily
val EstedadFontFamily = EstedadRealFontFamily

val NumericSemiBoldStyle = TextStyle(
    fontFamily = VazirmatnRealFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontFeatureSettings = "tnum"
)

val ButtonMediumStyle = TextStyle(
    fontFamily = VazirmatnRealFontFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 15.sp,
    lineHeight = 20.sp
)

val HeadingBoldStyle = TextStyle(
    fontFamily = VazirmatnRealFontFamily,
    fontWeight = FontWeight.Bold
)

fun buildAppTypography(scale: Float = 1f, fontChoice: AppFontChoice = AppFontChoice.VAZIRMATN): Typography {
    val s = scale.coerceIn(0.85f, 1.25f)
    val family = resolveFontFamily(fontChoice)
    val isDisplayHeavy = fontChoice == AppFontChoice.LALEZAR
    val bodyAdjust = if (isDisplayHeavy) 0.96f else 1.0f
    return Typography(
        displayLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (32 * s * bodyAdjust).sp,
            lineHeight = (42 * s).sp
        ),
        displayMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Bold,
            fontSize = (26 * s * bodyAdjust).sp,
            lineHeight = (34 * s).sp
        ),
        headlineLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Bold,
            fontSize = (22 * s * bodyAdjust).sp,
            lineHeight = (30 * s).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Bold,
            fontSize = (19 * s * bodyAdjust).sp,
            lineHeight = (27 * s).sp
        ),
        titleLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Bold,
            fontSize = (17 * s * bodyAdjust).sp,
            lineHeight = (25 * s).sp
        ),
        titleMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Bold,
            fontSize = (15 * s * bodyAdjust).sp,
            lineHeight = (22 * s).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Normal,
            fontSize = (14.5 * s * bodyAdjust).sp,
            lineHeight = (23 * s).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Normal,
            fontSize = (13 * s * bodyAdjust).sp,
            lineHeight = (20 * s).sp
        ),
        bodySmall = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Normal,
            fontSize = (12 * s * bodyAdjust).sp,
            lineHeight = (18 * s).sp
        ),
        labelLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Medium,
            fontSize = (13.5 * s * bodyAdjust).sp,
            lineHeight = (19 * s).sp
        ),
        labelMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.SemiBold,
            fontSize = (12 * s * bodyAdjust).sp,
            lineHeight = (17 * s).sp,
            fontFeatureSettings = "tnum"
        ),
        labelSmall = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Medium,
            fontSize = (10.5 * s * bodyAdjust).sp,
            lineHeight = (14 * s).sp
        )
    )
}

val AppTypography = buildAppTypography(1f)
