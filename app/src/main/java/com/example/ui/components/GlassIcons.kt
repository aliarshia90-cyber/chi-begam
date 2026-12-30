package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.game.GameMode
import com.example.game.HubGameId
import com.example.ui.theme.LuminousTurquoise
import com.example.ui.theme.LuminousTurquoiseBright
import com.example.ui.theme.ModeCluesAmber
import com.example.ui.theme.ModeCrosswordRose
import com.example.ui.theme.ModeDecoderEmerald
import com.example.ui.theme.ModeHiddenPurple
import com.example.ui.theme.ModeHybridBlue
import com.example.ui.theme.ModeMazeCyan
import com.example.ui.theme.ModePictureTeal
import com.example.ui.theme.ModePuzzleIndigo
import com.example.ui.theme.ModeTriviaGold
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.PremiumGoldBright
import com.example.ui.theme.PremiumGoldDark
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleLight
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom 3D Semi-Glassmorphic Icon System for «هوش برنده» (Hoosh-e Barandeh).
 * Every icon renders multi-layered translucent glass bodies, soft drop shadows,
 * beveled specular highlights, and luminous rim borders directly in Canvas.
 */

private fun DrawScope.drawGlassTileBase(
    topColor: Color,
    bottomColor: Color,
    glowColor: Color
) {
    val w = size.width
    val h = size.height
    val pad = w * 0.08f
    val corner = CornerRadius(w * 0.28f, w * 0.28f)

    // Soft ambient shadow
    drawRoundRect(
        color = glowColor.copy(alpha = 0.28f),
        topLeft = Offset(pad, pad + h * 0.06f),
        size = Size(w - pad * 2, h - pad * 2),
        cornerRadius = corner
    )
    // Main 3D glass gradient body
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(topColor, bottomColor),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        ),
        topLeft = Offset(pad, pad * 0.7f),
        size = Size(w - pad * 2, h - pad * 2),
        cornerRadius = corner
    )
    // Top specular glass sheen
    val sheenPath = Path().apply {
        moveTo(pad + w * 0.06f, pad * 0.85f)
        lineTo(w - pad - w * 0.06f, pad * 0.85f)
        quadraticTo(w - pad, pad * 0.85f, w - pad, pad * 0.85f + h * 0.24f)
        quadraticTo(w * 0.50f, h * 0.42f, pad, h * 0.30f)
        close()
    }
    drawPath(
        path = sheenPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color.White.copy(alpha = 0.42f), Color.White.copy(alpha = 0.04f))
        )
    )
    // Directional rim highlight
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color.White.copy(alpha = 0.72f), Color.White.copy(alpha = 0.14f)),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        ),
        topLeft = Offset(pad, pad * 0.7f),
        size = Size(w - pad * 2, h - pad * 2),
        cornerRadius = corner,
        style = Stroke(width = w * 0.032f)
    )
}

private fun DrawScope.drawStarPath(center: Offset, outerR: Float, innerR: Float, points: Int = 4): Path {
    val path = Path()
    val step = PI / points
    for (i in 0 until points * 2) {
        val r = if (i % 2 == 0) outerR else innerR
        val angle = i * step - PI / 2.0
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

@Composable
fun GlassLogoEmblem(modifier: Modifier = Modifier, iconSize: Dp = 54.dp) {
    Canvas(modifier = modifier.size(iconSize)) {
        val w = size.width
        val h = size.height
        drawGlassTileBase(
            topColor = RoyalPurple.copy(alpha = 0.94f),
            bottomColor = Color(0xFF311B78).copy(alpha = 0.94f),
            glowColor = RoyalPurple
        )
        // Speech bubble body in frosted glass
        val bubblePath = Path().apply {
            addRoundRect(
                androidx.compose.ui.geometry.RoundRect(
                    left = w * 0.22f,
                    top = h * 0.22f,
                    right = w * 0.78f,
                    bottom = h * 0.68f,
                    cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
                )
            )
            moveTo(w * 0.42f, h * 0.66f)
            lineTo(w * 0.34f, h * 0.80f)
            lineTo(w * 0.56f, h * 0.66f)
            close()
        }
        drawPath(
            path = bubblePath,
            brush = Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.96f), LuminousTurquoiseBright.copy(alpha = 0.88f))
            )
        )
        // Question / spark glyph inside bubble
        val qPath = Path().apply {
            moveTo(w * 0.42f, h * 0.39f)
            cubicTo(w * 0.42f, h * 0.29f, w * 0.58f, h * 0.29f, w * 0.58f, h * 0.40f)
            cubicTo(w * 0.58f, h * 0.46f, w * 0.50f, h * 0.47f, w * 0.50f, h * 0.53f)
        }
        drawPath(
            path = qPath,
            color = Color(0xFF311B78),
            style = Stroke(width = w * 0.068f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawCircle(color = PremiumGold, radius = w * 0.042f, center = Offset(w * 0.50f, h * 0.61f))
        // Corner gold sparkle
        drawPath(
            path = drawStarPath(Offset(w * 0.77f, h * 0.23f), w * 0.11f, w * 0.036f, 4),
            color = PremiumGoldBright
        )
    }
}

@Composable
fun GlassCoinIcon(modifier: Modifier = Modifier, iconSize: Dp = 26.dp) {
    Canvas(modifier = modifier.size(iconSize)) {
        val w = size.width
        val h = size.height
        val c = Offset(w * 0.5f, h * 0.5f)
        val r = w * 0.44f

        // Drop rim (3D coin thickness)
        drawCircle(
            color = PremiumGoldDark.copy(alpha = 0.92f),
            radius = r,
            center = Offset(c.x, c.y + h * 0.06f)
        )
        // Outer metallic gold ring
        drawCircle(
            brush = Brush.linearGradient(
                listOf(PremiumGoldBright, PremiumGold, PremiumGoldDark),
                start = Offset(w * 0.1f, h * 0.1f),
                end = Offset(w * 0.9f, h * 0.9f)
            ),
            radius = r,
            center = c
        )
        // Recessed inner face
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFFF4C2), PremiumGold, Color(0xFFD97706)),
                center = Offset(w * 0.38f, h * 0.34f),
                radius = r * 0.95f
            ),
            radius = r * 0.72f,
            center = c
        )
        // Center 4-point star emboss
        drawPath(
            path = drawStarPath(c, r * 0.46f, r * 0.20f, 4),
            brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.96f), PremiumGoldBright))
        )
        // Specular crescent sheen
        drawCircle(
            color = Color.White.copy(alpha = 0.52f),
            radius = r * 0.22f,
            center = Offset(c.x - r * 0.30f, c.y - r * 0.32f)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.65f),
            radius = r,
            center = c,
            style = Stroke(width = w * 0.045f)
        )
    }
}

@Composable
fun GlassChestIcon(modifier: Modifier = Modifier, iconSize: Dp = 44.dp) {
    Canvas(modifier = modifier.size(iconSize)) {
        val w = size.width
        val h = size.height
        // Soft gold aura underneath
        drawCircle(
            brush = Brush.radialGradient(
                listOf(PremiumGoldBright.copy(alpha = 0.45f), Color.Transparent)
            ),
            radius = w * 0.48f,
            center = Offset(w * 0.5f, h * 0.52f)
        )
        // Chest lower box
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFB45309), Color(0xFF78350F))),
            topLeft = Offset(w * 0.14f, h * 0.45f),
            size = Size(w * 0.72f, h * 0.40f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )
        // Chest arched lid
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFF59E0B), Color(0xFFB45309))),
            topLeft = Offset(w * 0.12f, h * 0.22f),
            size = Size(w * 0.76f, h * 0.28f),
            cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
        )
        // Vertical gold bands
        drawRect(color = PremiumGoldBright.copy(alpha = 0.9f), topLeft = Offset(w * 0.26f, h * 0.23f), size = Size(w * 0.07f, h * 0.60f))
        drawRect(color = PremiumGoldBright.copy(alpha = 0.9f), topLeft = Offset(w * 0.67f, h * 0.23f), size = Size(w * 0.07f, h * 0.60f))
        // Glowing seam
        drawLine(
            color = Color(0xFFFEF08A),
            start = Offset(w * 0.14f, h * 0.47f),
            end = Offset(w * 0.86f, h * 0.47f),
            strokeWidth = h * 0.045f
        )
        // Center lock medallion
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color.White, PremiumGoldBright, PremiumGoldDark)),
            topLeft = Offset(w * 0.41f, h * 0.39f),
            size = Size(w * 0.18f, h * 0.22f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )
        drawCircle(color = Color(0xFF451A03), radius = w * 0.032f, center = Offset(w * 0.50f, h * 0.49f))
        // Top highlight spark
        drawPath(
            path = drawStarPath(Offset(w * 0.78f, h * 0.18f), w * 0.10f, w * 0.03f, 4),
            color = Color.White
        )
    }
}

@Composable
fun GlassCalendarIcon(modifier: Modifier = Modifier, iconSize: Dp = 42.dp) {
    Canvas(modifier = modifier.size(iconSize)) {
        val w = size.width
        val h = size.height
        drawGlassTileBase(
            topColor = Color(0xFF818CF8).copy(alpha = 0.94f),
            bottomColor = Color(0xFF3730A3).copy(alpha = 0.94f),
            glowColor = Color(0xFF6366F1)
        )
        // Gold header bar
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(PremiumGoldBright, PremiumGold)),
            topLeft = Offset(w * 0.22f, h * 0.24f),
            size = Size(w * 0.56f, h * 0.16f),
            cornerRadius = CornerRadius(w * 0.07f, w * 0.07f)
        )
        // Frosted inner calendar body
        drawRoundRect(
            color = Color.White.copy(alpha = 0.90f),
            topLeft = Offset(w * 0.22f, h * 0.38f),
            size = Size(w * 0.56f, h * 0.39f),
            cornerRadius = CornerRadius(w * 0.07f, w * 0.07f)
        )
        // Rings
        drawRoundRect(color = Color.White, topLeft = Offset(w * 0.32f, h * 0.16f), size = Size(w * 0.08f, h * 0.14f), cornerRadius = CornerRadius(4f, 4f))
        drawRoundRect(color = Color.White, topLeft = Offset(w * 0.60f, h * 0.16f), size = Size(w * 0.08f, h * 0.14f), cornerRadius = CornerRadius(4f, 4f))
        // Star mark inside
        drawPath(
            path = drawStarPath(Offset(w * 0.50f, h * 0.57f), w * 0.14f, w * 0.055f, 5),
            color = Color(0xFF4F46E5)
        )
    }
}

@Composable
fun GlassShopIcon(modifier: Modifier = Modifier, iconSize: Dp = 28.dp, tintAccent: Color = PremiumGold) {
    Canvas(modifier = modifier.size(iconSize)) {
        val w = size.width
        val h = size.height
        // Handle arc
        drawArc(
            color = tintAccent.copy(alpha = 0.95f),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.30f, h * 0.12f),
            size = Size(w * 0.40f, h * 0.34f),
            style = Stroke(width = w * 0.08f, cap = StrokeCap.Round)
        )
        // Translucent bag body
        val bag = Path().apply {
            moveTo(w * 0.22f, h * 0.32f)
            lineTo(w * 0.78f, h * 0.32f)
            lineTo(w * 0.85f, h * 0.86f)
            lineTo(w * 0.15f, h * 0.86f)
            close()
        }
        drawPath(
            path = bag,
            brush = Brush.verticalGradient(listOf(tintAccent.copy(alpha = 0.95f), PremiumGoldDark))
        )
        drawPath(
            path = bag,
            color = Color.White.copy(alpha = 0.6f),
            style = Stroke(width = w * 0.04f, join = StrokeJoin.Round)
        )
        // Specular glint
        drawPath(
            path = drawStarPath(Offset(w * 0.50f, h * 0.59f), w * 0.13f, w * 0.05f, 4),
            color = Color.White.copy(alpha = 0.92f)
        )
    }
}

@Composable
fun GlassRewardsIcon(modifier: Modifier = Modifier, iconSize: Dp = 28.dp, accent: Color = ModeTriviaGold) {
    Canvas(modifier = modifier.size(iconSize)) {
        val w = size.width
        val h = size.height
        // Handles
        drawArc(
            color = accent,
            startAngle = 90f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.12f, h * 0.24f),
            size = Size(w * 0.26f, h * 0.28f),
            style = Stroke(width = w * 0.065f)
        )
        drawArc(
            color = accent,
            startAngle = 270f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.62f, h * 0.24f),
            size = Size(w * 0.26f, h * 0.28f),
            style = Stroke(width = w * 0.065f)
        )
        // Cup
        val cup = Path().apply {
            moveTo(w * 0.26f, h * 0.18f)
            lineTo(w * 0.74f, h * 0.18f)
            lineTo(w * 0.64f, h * 0.58f)
            quadraticTo(w * 0.50f, h * 0.68f, w * 0.36f, h * 0.58f)
            close()
        }
        drawPath(path = cup, brush = Brush.verticalGradient(listOf(Color(0xFFFFF4C2), accent, PremiumGoldDark)))
        // Stem + Base
        drawRect(color = accent, topLeft = Offset(w * 0.44f, h * 0.60f), size = Size(w * 0.12f, h * 0.16f))
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(PremiumGoldDark, accent, PremiumGoldBright)),
            topLeft = Offset(w * 0.28f, h * 0.74f),
            size = Size(w * 0.44f, h * 0.13f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )
        drawPath(
            path = drawStarPath(Offset(w * 0.50f, h * 0.37f), w * 0.10f, w * 0.04f, 5),
            color = Color.White.copy(alpha = 0.90f)
        )
    }
}

@Composable
fun GlassProfileIcon(modifier: Modifier = Modifier, iconSize: Dp = 44.dp, accent: Color = RoyalPurple) {
    Canvas(modifier = modifier.size(iconSize)) {
        val w = size.width
        val h = size.height
        drawGlassTileBase(
            topColor = accent.copy(alpha = 0.95f),
            bottomColor = Color(0xFF311B78).copy(alpha = 0.95f),
            glowColor = accent
        )
        // Head
        drawCircle(
            brush = Brush.verticalGradient(listOf(Color.White, LuminousTurquoiseBright.copy(alpha = 0.85f))),
            radius = w * 0.145f,
            center = Offset(w * 0.50f, h * 0.39f)
        )
        // Shoulders arc
        val body = Path().apply {
            moveTo(w * 0.26f, h * 0.76f)
            cubicTo(w * 0.26f, h * 0.55f, w * 0.74f, h * 0.55f, w * 0.74f, h * 0.76f)
            close()
        }
        drawPath(
            path = body,
            brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.95f), LuminousTurquoiseBright.copy(alpha = 0.75f)))
        )
    }
}

@Composable
fun GlassSettingsIcon(modifier: Modifier = Modifier, iconSize: Dp = 28.dp, accent: Color = LuminousTurquoise) {
    Canvas(modifier = modifier.size(iconSize)) {
        val w = size.width
        val h = size.height
        val c = Offset(w * 0.5f, h * 0.5f)
        val r = w * 0.38f
        // 8 rounded gear teeth
        for (i in 0 until 8) {
            val angle = i * (PI / 4.0)
            val tx = c.x + (r * 0.82f * cos(angle)).toFloat()
            val ty = c.y + (r * 0.82f * sin(angle)).toFloat()
            drawCircle(color = accent, radius = w * 0.11f, center = Offset(tx, ty))
        }
        drawCircle(
            brush = Brush.radialGradient(listOf(Color.White.copy(alpha = 0.95f), accent)),
            radius = r * 0.76f,
            center = c
        )
        drawCircle(color = Color(0xFF0F172A).copy(alpha = 0.75f), radius = r * 0.34f, center = c)
        drawCircle(color = Color.White.copy(alpha = 0.7f), radius = r * 0.34f, center = c, style = Stroke(width = w * 0.04f))
    }
}

@Composable
fun GlassHomeIcon(modifier: Modifier = Modifier, iconSize: Dp = 24.dp, accent: Color = LuminousTurquoiseBright) {
    Canvas(modifier = modifier.size(iconSize)) {
        val w = size.width
        val h = size.height
        val roof = Path().apply {
            moveTo(w * 0.12f, h * 0.48f)
            lineTo(w * 0.50f, h * 0.16f)
            lineTo(w * 0.88f, h * 0.48f)
            close()
        }
        drawPath(path = roof, brush = Brush.verticalGradient(listOf(Color.White, accent)))
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(accent.copy(alpha = 0.9f), accent.copy(alpha = 0.55f))),
            topLeft = Offset(w * 0.22f, h * 0.44f),
            size = Size(w * 0.56f, h * 0.40f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.85f),
            topLeft = Offset(w * 0.42f, h * 0.58f),
            size = Size(w * 0.16f, h * 0.26f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )
    }
}

@Composable
fun GlassGamesHubIcon(modifier: Modifier = Modifier, iconSize: Dp = 24.dp, accent: Color = RoyalPurpleLight) {
    Canvas(modifier = modifier.size(iconSize)) {
        val w = size.width
        val h = size.height
        val s = w * 0.32f
        val r = CornerRadius(w * 0.10f, w * 0.10f)
        drawRoundRect(color = accent, topLeft = Offset(w * 0.14f, h * 0.14f), size = Size(s, s), cornerRadius = r)
        drawRoundRect(color = PremiumGold, topLeft = Offset(w * 0.54f, h * 0.14f), size = Size(s, s), cornerRadius = r)
        drawRoundRect(color = LuminousTurquoiseBright, topLeft = Offset(w * 0.14f, h * 0.54f), size = Size(s, s), cornerRadius = r)
        drawRoundRect(color = Color.White.copy(alpha = 0.85f), topLeft = Offset(w * 0.54f, h * 0.54f), size = Size(s, s), cornerRadius = r)
    }
}

@Composable
fun GlassModeIcon(mode: GameMode, modifier: Modifier = Modifier, iconSize: Dp = 44.dp) {
    val hub = when (mode) {
        GameMode.HIDDEN_LETTERS -> HubGameId.HIDDEN_LETTERS
        GameMode.PICTURE_PHRASE -> HubGameId.PICTURE_PHRASE
        GameMode.THREE_CLUES -> HubGameId.THREE_CLUES
        GameMode.HYBRID -> HubGameId.HYBRID
        GameMode.MEMORY_MATCH -> HubGameId.MEMORY_MATCH
        GameMode.SPOT_DIFFERENCE -> HubGameId.SPOT_DIFFERENCE
        GameMode.BLITZ -> HubGameId.BLITZ
    }
    GlassGameIcon(gameId = hub, modifier = modifier, iconSize = iconSize)
}

@Composable
fun GlassGameIcon(
    gameId: HubGameId,
    modifier: Modifier = Modifier,
    iconSize: Dp = 48.dp
) {
    Canvas(modifier = modifier.size(iconSize)) {
        val w = size.width
        val h = size.height
        when (gameId) {
            HubGameId.HIDDEN_LETTERS -> {
                drawGlassTileBase(Color(0xFFA78BFA), Color(0xFF5B21B6), ModeHiddenPurple)
                // Two layered 3D letter tiles
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.92f),
                    topLeft = Offset(w * 0.20f, h * 0.30f),
                    size = Size(w * 0.32f, h * 0.36f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                )
                drawRoundRect(
                    color = PremiumGoldBright.copy(alpha = 0.95f),
                    topLeft = Offset(w * 0.46f, h * 0.38f),
                    size = Size(w * 0.34f, h * 0.36f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                )
                drawLine(color = Color(0xFF5B21B6), start = Offset(w * 0.36f, h * 0.40f), end = Offset(w * 0.36f, h * 0.56f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
                drawLine(color = Color(0xFF78350F), start = Offset(w * 0.56f, h * 0.56f), end = Offset(w * 0.70f, h * 0.56f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
                drawPath(drawStarPath(Offset(w * 0.73f, h * 0.24f), w * 0.09f, w * 0.03f, 4), color = Color.White)
            }
            HubGameId.PICTURE_PHRASE -> {
                drawGlassTileBase(Color(0xFF2DD4BF), Color(0xFF0F766E), ModePictureTeal)
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.92f),
                    topLeft = Offset(w * 0.20f, h * 0.25f),
                    size = Size(w * 0.60f, h * 0.50f),
                    cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
                )
                // Sun
                drawCircle(color = PremiumGold, radius = w * 0.09f, center = Offset(w * 0.36f, h * 0.40f))
                // Mountains
                val mt = Path().apply {
                    moveTo(w * 0.25f, h * 0.68f)
                    lineTo(w * 0.46f, h * 0.46f)
                    lineTo(w * 0.60f, h * 0.60f)
                    lineTo(w * 0.69f, h * 0.50f)
                    lineTo(w * 0.76f, h * 0.68f)
                    close()
                }
                drawPath(mt, brush = Brush.verticalGradient(listOf(Color(0xFF0D9488), Color(0xFF115E59))))
            }
            HubGameId.THREE_CLUES -> {
                drawGlassTileBase(Color(0xFFFCD34D), Color(0xFFD97706), ModeCluesAmber)
                // Bulb glow
                drawCircle(color = Color.White.copy(alpha = 0.92f), radius = w * 0.19f, center = Offset(w * 0.50f, h * 0.43f))
                drawRoundRect(
                    color = Color(0xFF78350F).copy(alpha = 0.85f),
                    topLeft = Offset(w * 0.40f, h * 0.60f),
                    size = Size(w * 0.20f, h * 0.14f),
                    cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
                )
                // Three clue sparks orbiting bulb
                drawCircle(color = Color.White, radius = w * 0.055f, center = Offset(w * 0.24f, h * 0.28f))
                drawCircle(color = Color.White, radius = w * 0.055f, center = Offset(w * 0.50f, h * 0.19f))
                drawCircle(color = Color.White, radius = w * 0.055f, center = Offset(w * 0.76f, h * 0.28f))
            }
            HubGameId.HYBRID -> {
                drawGlassTileBase(Color(0xFF7DD3FC), Color(0xFF0369A1), ModeHybridBlue)
                // Interlocking diamond puzzle shapes
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.92f),
                    topLeft = Offset(w * 0.22f, h * 0.26f),
                    size = Size(w * 0.30f, h * 0.30f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                )
                drawRoundRect(
                    color = PremiumGoldBright.copy(alpha = 0.92f),
                    topLeft = Offset(w * 0.48f, h * 0.44f),
                    size = Size(w * 0.30f, h * 0.30f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                )
                drawCircle(color = Color.White.copy(alpha = 0.95f), radius = w * 0.09f, center = Offset(w * 0.54f, h * 0.41f))
                drawCircle(color = Color(0xFF0284C7), radius = w * 0.06f, center = Offset(w * 0.46f, h * 0.58f))
            }
            HubGameId.CROSSWORD -> {
                drawGlassTileBase(Color(0xFFF9A8D4), Color(0xFFBE185D), ModeCrosswordRose)
                val start = w * 0.22f
                val cell = w * 0.17f
                val gap = w * 0.025f
                for (r in 0..2) {
                    for (c in 0..2) {
                        val isFilled = (r == 1) || (c == 1)
                        val isBlock = (r == 0 && c == 2) || (r == 2 && c == 0)
                        val color = when {
                            isBlock -> Color(0xFF831843).copy(alpha = 0.55f)
                            r == 1 -> PremiumGoldBright
                            isFilled -> Color.White.copy(alpha = 0.94f)
                            else -> Color.White.copy(alpha = 0.65f)
                        }
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(start + c * (cell + gap), start + r * (cell + gap)),
                            size = Size(cell, cell),
                            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                        )
                    }
                }
            }
            HubGameId.PICTURE_PUZZLE -> {
                drawGlassTileBase(Color(0xFFA5B4FC), Color(0xFF4338CA), ModePuzzleIndigo)
                val s = w * 0.26f
                drawRoundRect(color = Color.White.copy(alpha = 0.95f), topLeft = Offset(w * 0.21f, h * 0.21f), size = Size(s, s), cornerRadius = CornerRadius(w * 0.07f, w * 0.07f))
                drawRoundRect(color = LuminousTurquoiseBright, topLeft = Offset(w * 0.52f, h * 0.21f), size = Size(s, s), cornerRadius = CornerRadius(w * 0.07f, w * 0.07f))
                drawRoundRect(color = PremiumGoldBright, topLeft = Offset(w * 0.21f, h * 0.52f), size = Size(s, s), cornerRadius = CornerRadius(w * 0.07f, w * 0.07f))
                drawRoundRect(color = Color.White.copy(alpha = 0.22f), topLeft = Offset(w * 0.55f, h * 0.55f), size = Size(s * 0.85f, s * 0.85f), cornerRadius = CornerRadius(w * 0.07f, w * 0.07f), style = Stroke(w * 0.04f))
            }
            HubGameId.WORD_CONNECT -> {
                drawGlassTileBase(Color(0xFFFDE68A), Color(0xFFD97706), Color(0xFFF59E0B))
                val c = Offset(w * 0.50f, h * 0.50f)
                val ringR = w * 0.25f
                drawCircle(
                    color = Color.White.copy(alpha = 0.28f),
                    radius = ringR,
                    center = c,
                    style = Stroke(width = w * 0.045f)
                )
                val nodeOffsets = listOf(
                    Offset(c.x, c.y - ringR),
                    Offset(c.x + ringR * 0.95f, c.y - ringR * 0.30f),
                    Offset(c.x + ringR * 0.60f, c.y + ringR * 0.80f),
                    Offset(c.x - ringR * 0.60f, c.y + ringR * 0.80f),
                    Offset(c.x - ringR * 0.95f, c.y - ringR * 0.30f)
                )
                // Active connector line linking 3 nodes
                val link = Path().apply {
                    moveTo(nodeOffsets[0].x, nodeOffsets[0].y)
                    lineTo(nodeOffsets[1].x, nodeOffsets[1].y)
                    lineTo(nodeOffsets[3].x, nodeOffsets[3].y)
                }
                drawPath(link, color = Color(0xFFFEF08A), style = Stroke(width = w * 0.065f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                nodeOffsets.forEachIndexed { i, pos ->
                    drawCircle(
                        color = if (i == 0 || i == 1 || i == 3) Color.White else Color.White.copy(alpha = 0.72f),
                        radius = w * 0.095f,
                        center = pos
                    )
                }
            }
            HubGameId.SUDOKU -> {
                drawGlassTileBase(Color(0xFF7DD3FC), Color(0xFF0369A1), Color(0xFF0EA5E9))
                val pad = w * 0.20f
                val grid = w * 0.60f
                val cell = grid / 3f
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.94f),
                    topLeft = Offset(pad, pad),
                    size = Size(grid, grid),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                )
                // Highlighted cells
                drawRect(color = PremiumGoldBright.copy(alpha = 0.85f), topLeft = Offset(pad + cell, pad), size = Size(cell, cell))
                drawRect(color = Color(0xFF38BDF8).copy(alpha = 0.45f), topLeft = Offset(pad, pad + cell * 2), size = Size(cell, cell))
                // 3x3 internal lines
                for (i in 1..2) {
                    drawLine(
                        color = Color(0xFF0369A1),
                        start = Offset(pad + cell * i, pad),
                        end = Offset(pad + cell * i, pad + grid),
                        strokeWidth = w * 0.036f
                    )
                    drawLine(
                        color = Color(0xFF0369A1),
                        start = Offset(pad, pad + cell * i),
                        end = Offset(pad + grid, pad + cell * i),
                        strokeWidth = w * 0.036f
                    )
                }
                // Mini digit dots representing filled clues
                drawCircle(color = Color(0xFF0C4A6E), radius = w * 0.048f, center = Offset(pad + cell * 0.5f, pad + cell * 0.5f))
                drawCircle(color = Color(0xFF0C4A6E), radius = w * 0.048f, center = Offset(pad + cell * 1.5f, pad + cell * 1.5f))
                drawCircle(color = Color(0xFF0C4A6E), radius = w * 0.048f, center = Offset(pad + cell * 2.5f, pad + cell * 0.5f))
                drawCircle(color = Color(0xFF0C4A6E), radius = w * 0.048f, center = Offset(pad + cell * 2.5f, pad + cell * 2.5f))
            }
            HubGameId.DECODER -> {
                drawGlassTileBase(Color(0xFF6EE7B7), Color(0xFF047857), ModeDecoderEmerald)
                // Futuristic padlock + waveform
                drawArc(
                    color = Color.White,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.35f, h * 0.20f),
                    size = Size(w * 0.30f, h * 0.30f),
                    style = Stroke(width = w * 0.075f, cap = StrokeCap.Round)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.94f),
                    topLeft = Offset(w * 0.26f, h * 0.42f),
                    size = Size(w * 0.48f, h * 0.34f),
                    cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
                )
                drawCircle(color = Color(0xFF047857), radius = w * 0.06f, center = Offset(w * 0.50f, h * 0.57f))
                drawRect(color = Color(0xFF047857), topLeft = Offset(w * 0.475f, h * 0.59f), size = Size(w * 0.05f, h * 0.10f))
            }
            HubGameId.TRIVIA -> {
                drawGlassTileBase(Color(0xFFFDE047), Color(0xFFB45309), ModeTriviaGold)
                // Quiz-stage shield & star
                val shield = Path().apply {
                    moveTo(w * 0.50f, h * 0.19f)
                    lineTo(w * 0.78f, h * 0.30f)
                    lineTo(w * 0.72f, h * 0.62f)
                    lineTo(w * 0.50f, h * 0.80f)
                    lineTo(w * 0.28f, h * 0.62f)
                    lineTo(w * 0.22f, h * 0.30f)
                    close()
                }
                drawPath(shield, brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.96f), Color(0xFFFEF08A))))
                drawPath(drawStarPath(Offset(w * 0.50f, h * 0.48f), w * 0.18f, w * 0.08f, 5), color = Color(0xFFB45309))
            }
            HubGameId.MEMORY_MATCH -> {
                drawGlassTileBase(Color(0xFFD8B4FE), Color(0xFF7E22CE), Color(0xFFA855F7))
                drawRoundRect(color = Color.White.copy(alpha = 0.95f), topLeft = Offset(w * 0.20f, h * 0.24f), size = Size(w * 0.26f, h * 0.34f), cornerRadius = CornerRadius(w * 0.06f, w * 0.06f))
                drawRoundRect(color = Color(0xFFFDE68A), topLeft = Offset(w * 0.54f, h * 0.24f), size = Size(w * 0.26f, h * 0.34f), cornerRadius = CornerRadius(w * 0.06f, w * 0.06f))
                drawRoundRect(color = Color(0xFFC4B5FD), topLeft = Offset(w * 0.20f, h * 0.62f), size = Size(w * 0.26f, h * 0.18f), cornerRadius = CornerRadius(w * 0.06f, w * 0.06f))
                drawRoundRect(color = Color(0xFFC4B5FD), topLeft = Offset(w * 0.54f, h * 0.62f), size = Size(w * 0.26f, h * 0.18f), cornerRadius = CornerRadius(w * 0.06f, w * 0.06f))
                drawPath(drawStarPath(Offset(w * 0.33f, h * 0.41f), w * 0.09f, w * 0.04f, 5), color = Color(0xFF7E22CE))
            }
            HubGameId.SPOT_DIFFERENCE -> {
                drawGlassTileBase(Color(0xFF99F6E4), Color(0xFF0F766E), LuminousTurquoise)
                drawRoundRect(color = Color.White.copy(alpha = 0.92f), topLeft = Offset(w * 0.16f, h * 0.26f), size = Size(w * 0.30f, h * 0.40f), cornerRadius = CornerRadius(w * 0.05f, w * 0.05f))
                drawRoundRect(color = Color(0xFFCCFBF1), topLeft = Offset(w * 0.54f, h * 0.26f), size = Size(w * 0.30f, h * 0.40f), cornerRadius = CornerRadius(w * 0.05f, w * 0.05f))
                drawCircle(color = Color(0xFF0F766E), radius = w * 0.075f, center = Offset(w * 0.31f, h * 0.46f))
                drawCircle(color = Color(0xFFF59E0B), radius = w * 0.075f, center = Offset(w * 0.69f, h * 0.46f))
            }
            HubGameId.BLITZ -> {
                drawGlassTileBase(Color(0xFFFDE68A), Color(0xFFB45309), PremiumGold)
                val bolt = Path().apply {
                    moveTo(w * 0.58f, h * 0.14f)
                    lineTo(w * 0.30f, h * 0.54f)
                    lineTo(w * 0.48f, h * 0.54f)
                    lineTo(w * 0.42f, h * 0.86f)
                    lineTo(w * 0.72f, h * 0.44f)
                    lineTo(w * 0.54f, h * 0.44f)
                    close()
                }
                drawPath(bolt, brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFF59E0B))))
            }
        }
    }
}
