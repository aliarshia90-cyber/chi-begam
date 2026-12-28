package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.R
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Renders any cropped sub-tile for Picture Puzzles.
 * PERSIAN_MOSAIC uses a real bundled Isfahan architectural mosaic photograph sliced precisely
 * across 3x3, 4x4, or 5x5 grids; the remaining 11 themes use procedural vector scenes.
 */
@Composable
fun PuzzleTileArtwork(
    themeKey: String,
    gridSize: Int,
    tileRow: Int,
    tileCol: Int,
    modifier: Modifier = Modifier
) {
    if (themeKey == "PERSIAN_MOSAIC") {
        val resources = LocalContext.current.resources
        val mosaicBitmap = remember(resources) {
            ImageBitmap.imageResource(resources, R.drawable.img_puzzle_persian_mosaic_1798436675355)
        }
        Canvas(modifier = modifier.fillMaxSize()) {
            val safeGrid = gridSize.coerceAtLeast(1)
            val srcTileW = mosaicBitmap.width / safeGrid
            val srcTileH = mosaicBitmap.height / safeGrid
            val srcX = (tileCol.coerceIn(0, safeGrid - 1) * srcTileW)
            val srcY = (tileRow.coerceIn(0, safeGrid - 1) * srcTileH)
            val actualW = if (tileCol == safeGrid - 1) mosaicBitmap.width - srcX else srcTileW
            val actualH = if (tileRow == safeGrid - 1) mosaicBitmap.height - srcY else srcTileH
            drawImage(
                image = mosaicBitmap,
                srcOffset = IntOffset(srcX, srcY),
                srcSize = IntSize(actualW.coerceAtLeast(1), actualH.coerceAtLeast(1)),
                dstOffset = IntOffset.Zero,
                dstSize = IntSize(size.width.roundToInt().coerceAtLeast(1), size.height.roundToInt().coerceAtLeast(1))
            )
        }
        return
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val fullW = size.width * gridSize
        val fullH = size.height * gridSize
        val offsetX = -tileCol * size.width
        val offsetY = -tileRow * size.height

        clipRect(0f, 0f, size.width, size.height) {
            translate(left = offsetX, top = offsetY) {
                drawFullThemeScene(themeKey, fullW, fullH)
            }
        }
    }
}

@Composable
fun FullPuzzleArtwork(
    themeKey: String,
    modifier: Modifier = Modifier
) {
    if (themeKey == "PERSIAN_MOSAIC") {
        Image(
            painter = painterResource(id = R.drawable.img_puzzle_persian_mosaic_1798436675355),
            contentDescription = "تصویر واقعی کاشی‌کاری ایرانی اصفهان",
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        return
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        drawFullThemeScene(themeKey, size.width, size.height)
    }
}

private fun DrawScope.drawFullThemeScene(themeKey: String, w: Float, h: Float) {
    when (themeKey) {
        "COSMIC_GALAXY" -> {
            drawRect(Brush.linearGradient(listOf(Color(0xFF090D24), Color(0xFF4C1D95), Color(0xFF0F766E))), size = Size(w, h))
            drawCircle(Color(0xFFFCD34D).copy(alpha = 0.25f), w * 0.36f, Offset(w * 0.5f, h * 0.5f))
            drawCircle(Brush.radialGradient(listOf(Color(0xFFFDE68A), Color(0xFFF59E0B), Color(0xFF7C3AED))), w * 0.19f, Offset(w * 0.5f, h * 0.5f))
            drawOval(Color(0xFF2DD4BF).copy(alpha = 0.65f), Offset(w * 0.14f, h * 0.42f), Size(w * 0.72f, h * 0.16f))
            drawCircle(Color.White, w * 0.025f, Offset(w * 0.2f, h * 0.2f))
            drawCircle(Color(0xFFFCD34D), w * 0.02f, Offset(w * 0.8f, h * 0.25f))
            drawCircle(Color(0xFF2DD4BF), w * 0.03f, Offset(w * 0.78f, h * 0.8f))
            drawCircle(Color(0xFFA78BFA), w * 0.04f, Offset(w * 0.22f, h * 0.76f))
        }
        "PERSIAN_MOSAIC" -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF134E4A))), size = Size(w, h))
            val cx = w / 2f
            val cy = h / 2f
            for (i in 0 until 8) {
                val angle = i * (Math.PI / 4.0)
                val r = w * 0.36f
                drawCircle(
                    color = if (i % 2 == 0) Color(0xFF14B8A6) else Color(0xFFF59E0B),
                    radius = w * 0.14f,
                    center = Offset(cx + cos(angle).toFloat() * r, cy + sin(angle).toFloat() * r)
                )
            }
            drawCircle(Color(0xFF7C3AED), w * 0.26f, Offset(cx, cy))
            drawCircle(Color(0xFFFCD34D), w * 0.15f, Offset(cx, cy))
            drawCircle(Color(0xFF2DD4BF), w * 0.07f, Offset(cx, cy))
        }
        "MOUNTAIN_SUNSET" -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF312E81), Color(0xFFDB2777), Color(0xFFF59E0B))), size = Size(w, h))
            drawCircle(Color(0xFFFEF08A), w * 0.20f, Offset(w * 0.5f, h * 0.36f))
            val p1 = Path().apply {
                moveTo(0f, h); lineTo(w * 0.28f, h * 0.45f); lineTo(w * 0.62f, h); close()
            }
            val p2 = Path().apply {
                moveTo(w * 0.35f, h); lineTo(w * 0.74f, h * 0.38f); lineTo(w, h); close()
            }
            drawPath(p1, Color(0xFF1E1B4B))
            drawPath(p2, Color(0xFF0F172A))
            drawRect(Color(0xFF0D9488).copy(alpha = 0.6f), Offset(0f, h * 0.84f), Size(w, h * 0.16f))
        }
        "LANTERN_NIGHT" -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF0A1024), Color(0xFF1E1B4B), Color(0xFF3B0764))), size = Size(w, h))
            val spots = listOf(0.24f to 0.3f, 0.54f to 0.24f, 0.78f to 0.46f, 0.36f to 0.64f, 0.68f to 0.74f)
            spots.forEachIndexed { idx, (fx, fy) ->
                drawCircle(Color(0xFFF59E0B).copy(alpha = 0.22f), w * 0.14f, Offset(w * fx, h * fy))
                drawRoundRect(
                    color = if (idx % 2 == 0) Color(0xFFFCD34D) else Color(0xFFFB923C),
                    topLeft = Offset(w * fx - w * 0.06f, h * fy - h * 0.07f),
                    size = Size(w * 0.12f, h * 0.14f),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                )
            }
        }
        "OCEAN_REEF" -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF0284C7), Color(0xFF0F766E), Color(0xFF082F49))), size = Size(w, h))
            drawCircle(Color(0xFF38BDF8).copy(alpha = 0.4f), w * 0.24f, Offset(w * 0.3f, h * 0.22f))
            drawCircle(Color(0xFF2DD4BF).copy(alpha = 0.3f), w * 0.18f, Offset(w * 0.72f, h * 0.36f))
            drawOval(Color(0xFFF59E0B), Offset(w * 0.26f, h * 0.50f), Size(w * 0.38f, h * 0.22f))
            val tail = Path().apply {
                moveTo(w * 0.62f, h * 0.61f); lineTo(w * 0.80f, h * 0.48f); lineTo(w * 0.80f, h * 0.74f); close()
            }
            drawPath(tail, Color(0xFFFB923C))
            drawCircle(Color.White, w * 0.035f, Offset(w * 0.36f, h * 0.58f))
            drawCircle(Color(0xFF0F172A), w * 0.018f, Offset(w * 0.35f, h * 0.58f))
        }
        "DESERT_OASIS" -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF1E1B4B), Color(0xFF6D28D9), Color(0xFFF59E0B))), size = Size(w, h))
            drawCircle(Color(0xFFFEF08A), w * 0.14f, Offset(w * 0.76f, h * 0.22f))
            drawOval(Color(0xFFD97706), Offset(-w * 0.1f, h * 0.52f), Size(w * 0.9f, h * 0.55f))
            drawOval(Color(0xFFF59E0B), Offset(w * 0.25f, h * 0.60f), Size(w * 0.9f, h * 0.5f))
            drawOval(Color(0xFF14B8A6), Offset(w * 0.28f, h * 0.74f), Size(w * 0.44f, h * 0.14f))
        }
        "ROYAL_MANDALA" -> {
            drawRect(Brush.radialGradient(listOf(Color(0xFF4C1D95), Color(0xFF0B1228))), size = Size(w, h))
            val cx = w / 2f
            val cy = h / 2f
            for (r in listOf(0.44f, 0.34f, 0.24f, 0.13f)) {
                drawCircle(
                    color = when (r) {
                        0.44f -> Color(0xFF14B8A6)
                        0.34f -> Color(0xFFF59E0B)
                        0.24f -> Color(0xFF8B5CF6)
                        else -> Color(0xFFFCD34D)
                    },
                    radius = w * r,
                    center = Offset(cx, cy)
                )
            }
            for (i in 0 until 12) {
                val ang = i * (Math.PI / 6.0)
                drawCircle(
                    color = Color.White.copy(alpha = 0.85f),
                    radius = w * 0.03f,
                    center = Offset(cx + cos(ang).toFloat() * w * 0.39f, cy + sin(ang).toFloat() * w * 0.39f)
                )
            }
        }
        "FOREST_CAMP" -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF065F46), Color(0xFF047857))), size = Size(w, h))
            drawCircle(Color(0xFFFDE68A), w * 0.13f, Offset(w * 0.22f, h * 0.20f))
            listOf(0.18f, 0.50f, 0.82f).forEachIndexed { idx, fx ->
                val tree = Path().apply {
                    moveTo(w * fx, h * (0.28f + idx * 0.05f))
                    lineTo(w * (fx - 0.18f), h * 0.82f)
                    lineTo(w * (fx + 0.18f), h * 0.82f)
                    close()
                }
                drawPath(tree, if (idx == 1) Color(0xFF10B981) else Color(0xFF064E3B))
            }
            drawCircle(Color(0xFFF97316), w * 0.10f, Offset(w * 0.5f, h * 0.82f))
            drawCircle(Color(0xFFFCD34D), w * 0.05f, Offset(w * 0.5f, h * 0.83f))
        }
        "AURORA_PEAKS" -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF0B1228), Color(0xFF0F766E), Color(0xFF4C1D95))), size = Size(w, h))
            drawOval(Color(0xFF2DD4BF).copy(alpha = 0.5f), Offset(w * 0.05f, h * 0.14f), Size(w * 0.9f, h * 0.26f))
            drawOval(Color(0xFFA78BFA).copy(alpha = 0.45f), Offset(w * 0.15f, h * 0.24f), Size(w * 0.78f, h * 0.18f))
            val m1 = Path().apply { moveTo(0f, h); lineTo(w * 0.35f, h * 0.42f); lineTo(w * 0.75f, h); close() }
            val m2 = Path().apply { moveTo(w * 0.38f, h); lineTo(w * 0.78f, h * 0.36f); lineTo(w, h); close() }
            drawPath(m1, Color(0xFF1E293B))
            drawPath(m2, Color(0xFF0F172A))
        }
        "SUNFLOWER_FIELD" -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF0EA5E9), Color(0xFF38BDF8), Color(0xFF16A34A))), size = Size(w, h))
            drawCircle(Color(0xFFFDE047), w * 0.16f, Offset(w * 0.82f, h * 0.18f))
            val cx = w * 0.5f
            val cy = h * 0.58f
            for (i in 0 until 12) {
                val ang = i * (Math.PI / 6.0)
                drawCircle(Color(0xFFFACC15), w * 0.10f, Offset(cx + cos(ang).toFloat() * w * 0.20f, cy + sin(ang).toFloat() * w * 0.20f))
            }
            drawCircle(Color(0xFF78350F), w * 0.16f, Offset(cx, cy))
        }
        "SPACE_ROCKET" -> {
            drawRect(Brush.linearGradient(listOf(Color(0xFF0A1024), Color(0xFF312E81), Color(0xFF1D4ED8))), size = Size(w, h))
            drawCircle(Color(0xFF2DD4BF), w * 0.18f, Offset(w * 0.24f, h * 0.24f))
            drawCircle(Color(0xFFFCD34D), w * 0.11f, Offset(w * 0.8f, h * 0.72f))
            val body = Path().apply {
                moveTo(w * 0.5f, h * 0.14f)
                lineTo(w * 0.64f, h * 0.52f)
                lineTo(w * 0.64f, h * 0.74f)
                lineTo(w * 0.36f, h * 0.74f)
                lineTo(w * 0.36f, h * 0.52f)
                close()
            }
            drawPath(body, Color(0xFFF8FAFC))
            drawCircle(Color(0xFF38BDF8), w * 0.08f, Offset(w * 0.5f, h * 0.48f))
            drawOval(Color(0xFFF59E0B), Offset(w * 0.42f, h * 0.74f), Size(w * 0.16f, h * 0.20f))
        }
        else -> {
            // RAINBOW_BRIDGE
            drawRect(Brush.verticalGradient(listOf(Color(0xFF1E3A8A), Color(0xFF0D9488), Color(0xFF0B1228))), size = Size(w, h))
            val bands = listOf(
                Color(0xFFEF4444), Color(0xFFF97316), Color(0xFFFCD34D),
                Color(0xFF22C55E), Color(0xFF38BDF8), Color(0xFF8B5CF6)
            )
            bands.forEachIndexed { idx, color ->
                drawCircle(color, w * (0.48f - idx * 0.055f), Offset(w * 0.5f, h * 0.88f))
            }
            drawCircle(Color(0xFF0B1228), w * 0.14f, Offset(w * 0.5f, h * 0.88f))
        }
    }
}
