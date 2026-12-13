package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.IllustrationKind
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BustanIllustration(
    kind: IllustrationKind,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    when (kind) {
        IllustrationKind.STORY_GARDEN -> {
            Image(
                painter = painterResource(id = R.drawable.img_hero_garden),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier.clip(RoundedCornerShape(18.dp))
            )
        }
        IllustrationKind.STORY_MOON -> {
            Image(
                painter = painterResource(id = R.drawable.img_stories_banner),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier.clip(RoundedCornerShape(18.dp))
            )
        }
        else -> {
            val bgColors = bgPaletteFor(kind)
            Box(
                modifier = modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.radialGradient(bgColors))
                    .padding(6.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawIllustration(kind)
                }
            }
        }
    }
}

private fun bgPaletteFor(kind: IllustrationKind): List<Color> = when (kind) {
    IllustrationKind.MOON, IllustrationKind.CRESCENT -> listOf(Color(0xFF283593), Color(0xFF1A237E))
    IllustrationKind.ROCKET -> listOf(Color(0xFF3949AB), Color(0xFF1E2952))
    IllustrationKind.FISH, IllustrationKind.TRANS_BOAT, IllustrationKind.NATURE_RAIN -> listOf(Color(0xFFE0F7FA), Color(0xFFB2EBF2))
    IllustrationKind.COLOR_RED -> listOf(Color(0xFFFFEBEE), Color(0xFFFFCDD2))
    IllustrationKind.COLOR_BLUE -> listOf(Color(0xFFE3F2FD), Color(0xFFBBDEFB))
    IllustrationKind.COLOR_YELLOW -> listOf(Color(0xFFFFFDE7), Color(0xFFFFF59D))
    IllustrationKind.COLOR_GREEN -> listOf(Color(0xFFE8F5E9), Color(0xFFC8E6C9))
    IllustrationKind.COLOR_ORANGE -> listOf(Color(0xFFFFF3E0), Color(0xFFFFE0B2))
    IllustrationKind.COLOR_PURPLE -> listOf(Color(0xFFF3E5F5), Color(0xFFE1BEE7))
    else -> listOf(Color(0xFFFFFFFF), Color(0xFFFFF3DF))
}

private fun DrawScope.drawIllustration(kind: IllustrationKind) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val r = minOf(w, h) * 0.36f

    when (kind) {
        IllustrationKind.APPLE, IllustrationKind.FOOD_TOMATO -> {
            drawCircle(Color(0xFFE53935), radius = r, center = Offset(cx, cy + r * 0.12f))
            drawCircle(Color(0xFFEF5350), radius = r * 0.55f, center = Offset(cx - r * 0.2f, cy))
            drawLine(Color(0xFF6D4C41), Offset(cx, cy - r * 0.72f), Offset(cx + r * 0.08f, cy - r * 1.15f), strokeWidth = r * 0.16f, cap = StrokeCap.Round)
            drawOval(Color(0xFF43A047), topLeft = Offset(cx + r * 0.06f, cy - r * 1.12f), size = Size(r * 0.55f, r * 0.3f))
            drawCircle(Color.White.copy(alpha = 0.5f), radius = r * 0.14f, center = Offset(cx - r * 0.35f, cy - r * 0.15f))
        }
        IllustrationKind.BANANA -> {
            val p = Path().apply {
                moveTo(cx - r * 0.9f, cy + r * 0.2f)
                quadraticBezierTo(cx, cy + r * 0.95f, cx + r * 0.9f, cy - r * 0.4f)
                quadraticBezierTo(cx + r * 0.1f, cy + r * 0.35f, cx - r * 0.9f, cy + r * 0.2f)
                close()
            }
            drawPath(p, Color(0xFFFFD54F))
            drawPath(p, Color(0xFFFBC02D), style = Stroke(width = r * 0.08f, join = StrokeJoin.Round))
        }
        IllustrationKind.LEMON -> {
            drawOval(Color(0xFFFDD835), topLeft = Offset(cx - r, cy - r * 0.65f), size = Size(r * 2f, r * 1.3f))
            drawCircle(Color(0xFFFBC02D), radius = r * 0.22f, center = Offset(cx - r * 0.96f, cy))
            drawCircle(Color(0xFFFBC02D), radius = r * 0.22f, center = Offset(cx + r * 0.96f, cy))
            drawOval(Color(0xFF43A047), topLeft = Offset(cx, cy - r * 0.95f), size = Size(r * 0.5f, r * 0.28f))
        }
        IllustrationKind.POMEGRANATE -> {
            drawCircle(Color(0xFFC62828), radius = r * 0.92f, center = Offset(cx, cy + r * 0.15f))
            val crown = Path().apply {
                moveTo(cx - r * 0.35f, cy - r * 0.65f)
                lineTo(cx - r * 0.25f, cy - r * 1.05f)
                lineTo(cx, cy - r * 0.8f)
                lineTo(cx + r * 0.25f, cy - r * 1.05f)
                lineTo(cx + r * 0.35f, cy - r * 0.65f)
                close()
            }
            drawPath(crown, Color(0xFFB71C1C))
            drawCircle(Color(0xFFFFCDD2).copy(alpha = 0.45f), radius = r * 0.18f, center = Offset(cx - r * 0.3f, cy))
        }
        IllustrationKind.FOOD_GRAPES -> {
            val grapeColor = Color(0xFF7B1FA2)
            val offsets = listOf(-0.45f to -0.25f, 0f to -0.25f, 0.45f to -0.25f, -0.25f to 0.15f, 0.25f to 0.15f, 0f to 0.55f)
            offsets.forEach { (dx, dy) ->
                drawCircle(grapeColor, radius = r * 0.28f, center = Offset(cx + dx * r, cy + dy * r))
                drawCircle(Color.White.copy(alpha = 0.35f), radius = r * 0.08f, center = Offset(cx + dx * r - r * 0.08f, cy + dy * r - r * 0.08f))
            }
            drawLine(Color(0xFF5D4037), Offset(cx, cy - r * 0.5f), Offset(cx, cy - r * 0.95f), strokeWidth = r * 0.12f, cap = StrokeCap.Round)
            drawOval(Color(0xFF43A047), topLeft = Offset(cx + r * 0.05f, cy - r * 0.92f), size = Size(r * 0.48f, r * 0.26f))
        }
        IllustrationKind.FOOD_CARROT -> {
            val body = Path().apply {
                moveTo(cx - r * 0.45f, cy - r * 0.55f)
                lineTo(cx + r * 0.45f, cy - r * 0.55f)
                lineTo(cx, cy + r * 0.95f)
                close()
            }
            drawPath(body, Color(0xFFFF7043))
            drawLine(Color(0xFF43A047), Offset(cx, cy - r * 0.55f), Offset(cx - r * 0.25f, cy - r * 1.05f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
            drawLine(Color(0xFF43A047), Offset(cx, cy - r * 0.55f), Offset(cx + r * 0.25f, cy - r * 1.05f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
            drawLine(Color(0xFF66BB6A), Offset(cx, cy - r * 0.55f), Offset(cx, cy - r * 1.12f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
        }
        IllustrationKind.FOOD_WATERMELON -> {
            drawArc(Color(0xFF2E7D32), startAngle = 0f, sweepAngle = 180f, useCenter = true, topLeft = Offset(cx - r, cy - r * 0.4f), size = Size(r * 2f, r * 1.5f))
            drawArc(Color(0xFFE53935), startAngle = 0f, sweepAngle = 180f, useCenter = true, topLeft = Offset(cx - r * 0.84f, cy - r * 0.34f), size = Size(r * 1.68f, r * 1.25f))
            listOf(-0.35f to 0.25f, 0f to 0.4f, 0.35f to 0.25f).forEach { (dx, dy) ->
                drawCircle(Color(0xFF212121), radius = r * 0.06f, center = Offset(cx + dx * r, cy + dy * r))
            }
        }
        IllustrationKind.FOOD_STRAWBERRY -> {
            val berry = Path().apply {
                moveTo(cx, cy + r * 0.9f)
                cubicTo(cx - r * 1.0f, cy + r * 0.2f, cx - r * 0.85f, cy - r * 0.7f, cx, cy - r * 0.55f)
                cubicTo(cx + r * 0.85f, cy - r * 0.7f, cx + r * 1.0f, cy + r * 0.2f, cx, cy + r * 0.9f)
                close()
            }
            drawPath(berry, Color(0xFFE53935))
            drawOval(Color(0xFF43A047), topLeft = Offset(cx - r * 0.45f, cy - r * 0.85f), size = Size(r * 0.9f, r * 0.35f))
            listOf(-0.25f to -0.1f, 0.25f to -0.1f, 0f to 0.2f, -0.2f to 0.4f, 0.2f to 0.4f).forEach { (dx, dy) ->
                drawCircle(Color(0xFFFFF59D), radius = r * 0.05f, center = Offset(cx + dx * r, cy + dy * r))
            }
        }
        IllustrationKind.RABBIT -> {
            // Ears
            drawOval(Color(0xFFF5F5F5), topLeft = Offset(cx - r * 0.55f, cy - r * 1.25f), size = Size(r * 0.4f, r * 0.95f))
            drawOval(Color(0xFFF8BBD0), topLeft = Offset(cx - r * 0.47f, cy - r * 1.1f), size = Size(r * 0.24f, r * 0.65f))
            drawOval(Color(0xFFF5F5F5), topLeft = Offset(cx + r * 0.15f, cy - r * 1.25f), size = Size(r * 0.4f, r * 0.95f))
            drawOval(Color(0xFFF8BBD0), topLeft = Offset(cx + r * 0.23f, cy - r * 1.1f), size = Size(r * 0.24f, r * 0.65f))
            // Face
            drawCircle(Color(0xFFFFFFFF), radius = r * 0.78f, center = Offset(cx, cy + r * 0.18f))
            drawCircle(Color(0xFF263238), radius = r * 0.09f, center = Offset(cx - r * 0.26f, cy + r * 0.05f))
            drawCircle(Color(0xFF263238), radius = r * 0.09f, center = Offset(cx + r * 0.26f, cy + r * 0.05f))
            drawCircle(Color(0xFFF48FB1), radius = r * 0.11f, center = Offset(cx, cy + r * 0.25f))
        }
        IllustrationKind.DUCK -> {
            drawCircle(Color(0xFFFFD54F), radius = r * 0.65f, center = Offset(cx, cy + r * 0.15f))
            drawCircle(Color(0xFFFFE082), radius = r * 0.5f, center = Offset(cx + r * 0.15f, cy - r * 0.42f))
            drawOval(Color(0xFFFF8F00), topLeft = Offset(cx + r * 0.5f, cy - r * 0.45f), size = Size(r * 0.5f, r * 0.24f))
            drawCircle(Color(0xFF263238), radius = r * 0.08f, center = Offset(cx + r * 0.28f, cy - r * 0.5f))
        }
        IllustrationKind.FOX, IllustrationKind.WOLF -> {
            val mainColor = if (kind == IllustrationKind.FOX) Color(0xFFFF7043) else Color(0xFF78909C)
            val earL = Path().apply { moveTo(cx - r * 0.75f, cy - r * 0.2f); lineTo(cx - r * 0.65f, cy - r * 1.0f); lineTo(cx - r * 0.15f, cy - r * 0.5f); close() }
            val earR = Path().apply { moveTo(cx + r * 0.75f, cy - r * 0.2f); lineTo(cx + r * 0.65f, cy - r * 1.0f); lineTo(cx + r * 0.15f, cy - r * 0.5f); close() }
            drawPath(earL, mainColor); drawPath(earR, mainColor)
            val face = Path().apply { moveTo(cx - r * 0.8f, cy - r * 0.25f); lineTo(cx + r * 0.8f, cy - r * 0.25f); lineTo(cx, cy + r * 0.8f); close() }
            drawPath(face, mainColor)
            drawCircle(Color(0xFF263238), radius = r * 0.09f, center = Offset(cx - r * 0.25f, cy))
            drawCircle(Color(0xFF263238), radius = r * 0.09f, center = Offset(cx + r * 0.25f, cy))
            drawCircle(Color(0xFF212121), radius = r * 0.11f, center = Offset(cx, cy + r * 0.62f))
        }
        IllustrationKind.CAMEL, IllustrationKind.HORSE, IllustrationKind.GIRAFFE, IllustrationKind.GAZELLE -> {
            val color = when (kind) {
                IllustrationKind.CAMEL -> Color(0xFFD7A86E)
                IllustrationKind.HORSE -> Color(0xFF8D6E63)
                IllustrationKind.GIRAFFE -> Color(0xFFFFCA28)
                else -> Color(0xFFBC8A5F)
            }
            drawRoundRect(color, topLeft = Offset(cx - r * 0.65f, cy - r * 0.15f), size = Size(r * 1.2f, r * 0.65f), cornerRadius = CornerRadius(r * 0.25f, r * 0.25f))
            if (kind == IllustrationKind.CAMEL) {
                drawCircle(color, radius = r * 0.36f, center = Offset(cx - r * 0.05f, cy - r * 0.25f))
            }
            val neckH = if (kind == IllustrationKind.GIRAFFE) r * 1.15f else r * 0.7f
            drawRoundRect(color, topLeft = Offset(cx + r * 0.25f, cy - neckH), size = Size(r * 0.32f, neckH), cornerRadius = CornerRadius(r * 0.15f, r * 0.15f))
            drawCircle(color, radius = r * 0.28f, center = Offset(cx + r * 0.5f, cy - neckH))
            drawCircle(Color(0xFF263238), radius = r * 0.06f, center = Offset(cx + r * 0.56f, cy - neckH - r * 0.04f))
            // Legs
            drawLine(color, Offset(cx - r * 0.45f, cy + r * 0.45f), Offset(cx - r * 0.45f, cy + r * 0.92f), strokeWidth = r * 0.16f, cap = StrokeCap.Round)
            drawLine(color, Offset(cx + r * 0.35f, cy + r * 0.45f), Offset(cx + r * 0.35f, cy + r * 0.92f), strokeWidth = r * 0.16f, cap = StrokeCap.Round)
        }
        IllustrationKind.SHEEP, IllustrationKind.BEAR -> {
            val isSheep = kind == IllustrationKind.SHEEP
            val coat = if (isSheep) Color(0xFFFAFAFA) else Color(0xFF8D6E63)
            drawCircle(coat, radius = r * 0.3f, center = Offset(cx - r * 0.55f, cy - r * 0.55f))
            drawCircle(coat, radius = r * 0.3f, center = Offset(cx + r * 0.55f, cy - r * 0.55f))
            drawCircle(coat, radius = r * 0.78f, center = Offset(cx, cy + r * 0.05f))
            drawCircle(if (isSheep) Color(0xFFFFCCBC) else Color(0xFFD7CCC8), radius = r * 0.42f, center = Offset(cx, cy + r * 0.18f))
            drawCircle(Color(0xFF263238), radius = r * 0.08f, center = Offset(cx - r * 0.22f, cy - r * 0.05f))
            drawCircle(Color(0xFF263238), radius = r * 0.08f, center = Offset(cx + r * 0.22f, cy - r * 0.05f))
            drawCircle(Color(0xFF3E2723), radius = r * 0.1f, center = Offset(cx, cy + r * 0.18f))
        }
        IllustrationKind.FISH -> {
            val tail = Path().apply { moveTo(cx - r * 0.45f, cy); lineTo(cx - r * 1.0f, cy - r * 0.45f); lineTo(cx - r * 1.0f, cy + r * 0.45f); close() }
            drawPath(tail, Color(0xFFFF8F00))
            drawOval(Color(0xFF29B6F6), topLeft = Offset(cx - r * 0.65f, cy - r * 0.5f), size = Size(r * 1.55f, r * 1.0f))
            drawCircle(Color.White, radius = r * 0.15f, center = Offset(cx + r * 0.48f, cy - r * 0.12f))
            drawCircle(Color(0xFF263238), radius = r * 0.08f, center = Offset(cx + r * 0.51f, cy - r * 0.12f))
        }
        IllustrationKind.SUN -> {
            for (i in 0 until 8) {
                val angle = (i * 45.0) * PI / 180.0
                drawLine(
                    Color(0xFFFFB300),
                    Offset(cx + (r * 0.72f * cos(angle)).toFloat(), cy + (r * 0.72f * sin(angle)).toFloat()),
                    Offset(cx + (r * 1.08f * cos(angle)).toFloat(), cy + (r * 1.08f * sin(angle)).toFloat()),
                    strokeWidth = r * 0.14f,
                    cap = StrokeCap.Round
                )
            }
            drawCircle(Color(0xFFFFCA28), radius = r * 0.62f, center = Offset(cx, cy))
            drawCircle(Color(0xFF5D4037), radius = r * 0.07f, center = Offset(cx - r * 0.2f, cy - r * 0.1f))
            drawCircle(Color(0xFF5D4037), radius = r * 0.07f, center = Offset(cx + r * 0.2f, cy - r * 0.1f))
        }
        IllustrationKind.MOON, IllustrationKind.CRESCENT -> {
            drawCircle(Color(0xFFFFF176), radius = r * 0.78f, center = Offset(cx, cy))
            if (kind == IllustrationKind.CRESCENT) {
                drawCircle(Color(0xFF1A237E), radius = r * 0.65f, center = Offset(cx + r * 0.3f, cy - r * 0.12f))
            } else {
                drawCircle(Color(0xFFFDD835), radius = r * 0.16f, center = Offset(cx - r * 0.25f, cy - r * 0.2f))
                drawCircle(Color(0xFFFDD835), radius = r * 0.12f, center = Offset(cx + r * 0.22f, cy + r * 0.25f))
            }
        }
        IllustrationKind.ROCKET, IllustrationKind.AIRPLANE -> {
            val bodyColor = if (kind == IllustrationKind.ROCKET) Color(0xFFECEFF1) else Color(0xFF42A5F5)
            drawOval(bodyColor, topLeft = Offset(cx - r * 0.42f, cy - r * 0.9f), size = Size(r * 0.84f, r * 1.6f))
            val nose = Path().apply { moveTo(cx - r * 0.35f, cy - r * 0.5f); lineTo(cx, cy - r * 1.15f); lineTo(cx + r * 0.35f, cy - r * 0.5f); close() }
            drawPath(nose, Color(0xFFEF5350))
            drawCircle(Color(0xFF4FC3F7), radius = r * 0.2f, center = Offset(cx, cy - r * 0.15f))
            val flame = Path().apply { moveTo(cx - r * 0.22f, cy + r * 0.68f); lineTo(cx, cy + r * 1.12f); lineTo(cx + r * 0.22f, cy + r * 0.68f); close() }
            drawPath(flame, Color(0xFFFF9800))
        }
        IllustrationKind.FROG -> {
            drawCircle(Color(0xFF66BB6A), radius = r * 0.3f, center = Offset(cx - r * 0.42f, cy - r * 0.45f))
            drawCircle(Color(0xFF66BB6A), radius = r * 0.3f, center = Offset(cx + r * 0.42f, cy - r * 0.45f))
            drawOval(Color(0xFF66BB6A), topLeft = Offset(cx - r * 0.82f, cy - r * 0.4f), size = Size(r * 1.64f, r * 1.1f))
            drawCircle(Color.White, radius = r * 0.18f, center = Offset(cx - r * 0.42f, cy - r * 0.45f))
            drawCircle(Color.White, radius = r * 0.18f, center = Offset(cx + r * 0.42f, cy - r * 0.45f))
            drawCircle(Color(0xFF263238), radius = r * 0.08f, center = Offset(cx - r * 0.42f, cy - r * 0.45f))
            drawCircle(Color(0xFF263238), radius = r * 0.08f, center = Offset(cx + r * 0.42f, cy - r * 0.45f))
        }
        IllustrationKind.ENVELOPE, IllustrationKind.BOOK -> {
            val rectColor = if (kind == IllustrationKind.ENVELOPE) Color(0xFFFFF8E1) else Color(0xFF00897B)
            drawRoundRect(rectColor, topLeft = Offset(cx - r * 0.9f, cy - r * 0.65f), size = Size(r * 1.8f, r * 1.3f), cornerRadius = CornerRadius(r * 0.16f, r * 0.16f))
            if (kind == IllustrationKind.ENVELOPE) {
                drawLine(Color(0xFFFFB300), Offset(cx - r * 0.9f, cy - r * 0.6f), Offset(cx, cy + r * 0.05f), strokeWidth = r * 0.1f)
                drawLine(Color(0xFFFFB300), Offset(cx + r * 0.9f, cy - r * 0.6f), Offset(cx, cy + r * 0.05f), strokeWidth = r * 0.1f)
            } else {
                drawRoundRect(Color.White, topLeft = Offset(cx - r * 0.7f, cy - r * 0.45f), size = Size(r * 1.4f, r * 0.9f), cornerRadius = CornerRadius(r * 0.08f, r * 0.08f))
                drawLine(Color(0xFF00897B), Offset(cx, cy - r * 0.45f), Offset(cx, cy + r * 0.45f), strokeWidth = r * 0.08f)
            }
        }
        IllustrationKind.BIRD -> {
            drawCircle(Color(0xFF42A5F5), radius = r * 0.62f, center = Offset(cx, cy + r * 0.1f))
            drawCircle(Color(0xFF64B5F6), radius = r * 0.42f, center = Offset(cx + r * 0.35f, cy - r * 0.32f))
            val beak = Path().apply { moveTo(cx + r * 0.72f, cy - r * 0.36f); lineTo(cx + r * 1.05f, cy - r * 0.25f); lineTo(cx + r * 0.72f, cy - r * 0.15f); close() }
            drawPath(beak, Color(0xFFFFB300))
            drawCircle(Color(0xFF263238), radius = r * 0.07f, center = Offset(cx + r * 0.46f, cy - r * 0.38f))
        }
        IllustrationKind.BUTTERFLY -> {
            drawCircle(Color(0xFFEC407A), radius = r * 0.5f, center = Offset(cx - r * 0.48f, cy - r * 0.22f))
            drawCircle(Color(0xFFEC407A), radius = r * 0.5f, center = Offset(cx + r * 0.48f, cy - r * 0.22f))
            drawCircle(Color(0xFFAB47BC), radius = r * 0.38f, center = Offset(cx - r * 0.38f, cy + r * 0.35f))
            drawCircle(Color(0xFFAB47BC), radius = r * 0.38f, center = Offset(cx + r * 0.38f, cy + r * 0.35f))
            drawRoundRect(Color(0xFF4E342E), topLeft = Offset(cx - r * 0.12f, cy - r * 0.6f), size = Size(r * 0.24f, r * 1.25f), cornerRadius = CornerRadius(r * 0.12f, r * 0.12f))
        }
        IllustrationKind.BEE -> {
            drawCircle(Color.White.copy(alpha = 0.85f), radius = r * 0.36f, center = Offset(cx - r * 0.26f, cy - r * 0.48f))
            drawCircle(Color.White.copy(alpha = 0.85f), radius = r * 0.36f, center = Offset(cx + r * 0.26f, cy - r * 0.48f))
            drawOval(Color(0xFFFFCA28), topLeft = Offset(cx - r * 0.75f, cy - r * 0.35f), size = Size(r * 1.5f, r * 0.9f))
            drawLine(Color(0xFF212121), Offset(cx - r * 0.18f, cy - r * 0.32f), Offset(cx - r * 0.18f, cy + r * 0.52f), strokeWidth = r * 0.16f)
            drawLine(Color(0xFF212121), Offset(cx + r * 0.22f, cy - r * 0.32f), Offset(cx + r * 0.22f, cy + r * 0.52f), strokeWidth = r * 0.16f)
        }
        IllustrationKind.ROSE, IllustrationKind.NATURE_FLOWER -> {
            drawLine(Color(0xFF43A047), Offset(cx, cy), Offset(cx, cy + r * 1.0f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
            val petalColor = if (kind == IllustrationKind.ROSE) Color(0xFFE91E63) else Color(0xFFFF7043)
            for (i in 0 until 5) {
                val a = (i * 72.0) * PI / 180.0
                drawCircle(petalColor, radius = r * 0.34f, center = Offset(cx + (r * 0.36f * cos(a)).toFloat(), cy - r * 0.22f + (r * 0.36f * sin(a)).toFloat()))
            }
            drawCircle(Color(0xFFFFCA28), radius = r * 0.25f, center = Offset(cx, cy - r * 0.22f))
        }
        IllustrationKind.HAND -> {
            drawRoundRect(Color(0xFFFFCC80), topLeft = Offset(cx - r * 0.45f, cy - r * 0.15f), size = Size(r * 0.9f, r * 0.85f), cornerRadius = CornerRadius(r * 0.28f, r * 0.28f))
            for (i in -1..2) {
                drawRoundRect(Color(0xFFFFCC80), topLeft = Offset(cx + i * r * 0.24f - r * 0.14f, cy - r * 0.78f), size = Size(r * 0.18f, r * 0.7f), cornerRadius = CornerRadius(r * 0.09f, r * 0.09f))
            }
            drawRoundRect(Color(0xFFFFB74D), topLeft = Offset(cx - r * 0.72f, cy + r * 0.08f), size = Size(r * 0.35f, r * 0.2f), cornerRadius = CornerRadius(r * 0.1f, r * 0.1f))
        }
        IllustrationKind.COLOR_RED, IllustrationKind.COLOR_BLUE, IllustrationKind.COLOR_YELLOW,
        IllustrationKind.COLOR_GREEN, IllustrationKind.COLOR_ORANGE, IllustrationKind.COLOR_PURPLE -> {
            val c = when (kind) {
                IllustrationKind.COLOR_RED -> Color(0xFFE53935)
                IllustrationKind.COLOR_BLUE -> Color(0xFF1E88E5)
                IllustrationKind.COLOR_YELLOW -> Color(0xFFFDD835)
                IllustrationKind.COLOR_GREEN -> Color(0xFF43A047)
                IllustrationKind.COLOR_ORANGE -> Color(0xFFFB8C00)
                else -> Color(0xFF8E24AA)
            }
            drawCircle(c, radius = r * 0.85f, center = Offset(cx, cy))
            drawCircle(Color.White.copy(alpha = 0.4f), radius = r * 0.22f, center = Offset(cx - r * 0.32f, cy - r * 0.32f))
        }
        IllustrationKind.SHAPE_CIRCLE -> drawCircle(Color(0xFF00897B), radius = r * 0.82f, center = Offset(cx, cy))
        IllustrationKind.SHAPE_SQUARE -> drawRoundRect(Color(0xFF1E88E5), topLeft = Offset(cx - r * 0.75f, cy - r * 0.75f), size = Size(r * 1.5f, r * 1.5f), cornerRadius = CornerRadius(r * 0.14f, r * 0.14f))
        IllustrationKind.SHAPE_TRIANGLE -> {
            val tri = Path().apply { moveTo(cx, cy - r * 0.85f); lineTo(cx + r * 0.85f, cy + r * 0.72f); lineTo(cx - r * 0.85f, cy + r * 0.72f); close() }
            drawPath(tri, Color(0xFFFF8F00))
        }
        IllustrationKind.SHAPE_STAR, IllustrationKind.STAR_ITEM -> {
            val star = Path()
            for (i in 0 until 10) {
                val rad = if (i % 2 == 0) r * 0.92f else r * 0.42f
                val angle = (i * 36.0 - 90.0) * PI / 180.0
                val x = cx + (rad * cos(angle)).toFloat()
                val y = cy + (rad * sin(angle)).toFloat()
                if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
            }
            star.close()
            drawPath(star, Color(0xFFFFB300))
        }
        IllustrationKind.SHAPE_HEART -> {
            val heart = Path().apply {
                moveTo(cx, cy + r * 0.75f)
                cubicTo(cx - r * 1.2f, cy + r * 0.1f, cx - r * 0.8f, cy - r * 0.85f, cx, cy - r * 0.25f)
                cubicTo(cx + r * 0.8f, cy - r * 0.85f, cx + r * 1.2f, cy + r * 0.1f, cx, cy + r * 0.75f)
                close()
            }
            drawPath(heart, Color(0xFFE91E63))
        }
        IllustrationKind.BALLOON -> {
            drawOval(Color(0xFFEF5350), topLeft = Offset(cx - r * 0.65f, cy - r * 0.95f), size = Size(r * 1.3f, r * 1.5f))
            drawLine(Color(0xFF8D6E63), Offset(cx, cy + r * 0.55f), Offset(cx, cy + r * 1.08f), strokeWidth = r * 0.08f)
            drawCircle(Color.White.copy(alpha = 0.45f), radius = r * 0.16f, center = Offset(cx - r * 0.25f, cy - r * 0.45f))
        }
        IllustrationKind.FAMILY_MOTHER, IllustrationKind.FAMILY_FATHER, IllustrationKind.FAMILY_BOY,
        IllustrationKind.FAMILY_GIRL, IllustrationKind.FAMILY_GRANDMA -> {
            val shirt = when (kind) {
                IllustrationKind.FAMILY_MOTHER -> Color(0xFFEC407A)
                IllustrationKind.FAMILY_FATHER -> Color(0xFF1E88E5)
                IllustrationKind.FAMILY_BOY -> Color(0xFF43A047)
                IllustrationKind.FAMILY_GIRL -> Color(0xFFAB47BC)
                else -> Color(0xFF8D6E63)
            }
            drawRoundRect(shirt, topLeft = Offset(cx - r * 0.6f, cy + r * 0.12f), size = Size(r * 1.2f, r * 0.8f), cornerRadius = CornerRadius(r * 0.35f, r * 0.35f))
            drawCircle(Color(0xFFFFCC80), radius = r * 0.52f, center = Offset(cx, cy - r * 0.26f))
            drawCircle(Color(0xFF263238), radius = r * 0.07f, center = Offset(cx - r * 0.18f, cy - r * 0.3f))
            drawCircle(Color(0xFF263238), radius = r * 0.07f, center = Offset(cx + r * 0.18f, cy - r * 0.3f))
        }
        IllustrationKind.TRANS_CAR, IllustrationKind.TRANS_BUS, IllustrationKind.TRANS_TRAIN -> {
            val body = when (kind) {
                IllustrationKind.TRANS_CAR -> Color(0xFFEF5350)
                IllustrationKind.TRANS_BUS -> Color(0xFFFFCA28)
                else -> Color(0xFF00897B)
            }
            drawRoundRect(body, topLeft = Offset(cx - r * 0.95f, cy - r * 0.25f), size = Size(r * 1.9f, r * 0.72f), cornerRadius = CornerRadius(r * 0.2f, r * 0.2f))
            drawRoundRect(body, topLeft = Offset(cx - r * 0.6f, cy - r * 0.68f), size = Size(r * 1.2f, r * 0.5f), cornerRadius = CornerRadius(r * 0.16f, r * 0.16f))
            drawRoundRect(Color(0xFFE0F7FA), topLeft = Offset(cx - r * 0.45f, cy - r * 0.56f), size = Size(r * 0.9f, r * 0.3f), cornerRadius = CornerRadius(r * 0.08f, r * 0.08f))
            drawCircle(Color(0xFF263238), radius = r * 0.26f, center = Offset(cx - r * 0.52f, cy + r * 0.5f))
            drawCircle(Color(0xFF263238), radius = r * 0.26f, center = Offset(cx + r * 0.52f, cy + r * 0.5f))
        }
        IllustrationKind.TRANS_BOAT -> {
            val sail = Path().apply { moveTo(cx, cy - r * 0.85f); lineTo(cx + r * 0.65f, cy + r * 0.1f); lineTo(cx, cy + r * 0.1f); close() }
            drawPath(sail, Color(0xFFFF7043))
            val hull = Path().apply { moveTo(cx - r * 0.9f, cy + r * 0.2f); lineTo(cx + r * 0.9f, cy + r * 0.2f); lineTo(cx + r * 0.6f, cy + r * 0.72f); lineTo(cx - r * 0.6f, cy + r * 0.72f); close() }
            drawPath(hull, Color(0xFF6D4C41))
        }
        IllustrationKind.TRANS_BIKE -> {
            drawCircle(Color(0xFF1E88E5), radius = r * 0.35f, center = Offset(cx - r * 0.55f, cy + r * 0.35f), style = Stroke(r * 0.1f))
            drawCircle(Color(0xFF1E88E5), radius = r * 0.35f, center = Offset(cx + r * 0.55f, cy + r * 0.35f), style = Stroke(r * 0.1f))
            drawLine(Color(0xFFEF5350), Offset(cx - r * 0.55f, cy + r * 0.35f), Offset(cx, cy - r * 0.15f), strokeWidth = r * 0.1f)
            drawLine(Color(0xFFEF5350), Offset(cx, cy - r * 0.15f), Offset(cx + r * 0.55f, cy + r * 0.35f), strokeWidth = r * 0.1f)
        }
        IllustrationKind.NATURE_TREE -> {
            drawRoundRect(Color(0xFF6D4C41), topLeft = Offset(cx - r * 0.2f, cy + r * 0.1f), size = Size(r * 0.4f, r * 0.85f), cornerRadius = CornerRadius(r * 0.08f, r * 0.08f))
            drawCircle(Color(0xFF43A047), radius = r * 0.68f, center = Offset(cx, cy - r * 0.25f))
            drawCircle(Color(0xFF66BB6A), radius = r * 0.48f, center = Offset(cx - r * 0.25f, cy - r * 0.4f))
        }
        IllustrationKind.NATURE_CLOUD, IllustrationKind.NATURE_RAIN -> {
            drawCircle(Color(0xFFE3F2FD), radius = r * 0.42f, center = Offset(cx - r * 0.42f, cy))
            drawCircle(Color(0xFFE3F2FD), radius = r * 0.52f, center = Offset(cx, cy - r * 0.18f))
            drawCircle(Color(0xFFE3F2FD), radius = r * 0.42f, center = Offset(cx + r * 0.42f, cy))
            if (kind == IllustrationKind.NATURE_RAIN) {
                listOf(-0.35f, 0f, 0.35f).forEach { dx ->
                    drawLine(Color(0xFF29B6F6), Offset(cx + dx * r, cy + r * 0.42f), Offset(cx + dx * r - r * 0.1f, cy + r * 0.82f), strokeWidth = r * 0.1f, cap = StrokeCap.Round)
                }
            }
        }
        IllustrationKind.NATURE_MOUNTAIN -> {
            val m = Path().apply { moveTo(cx - r * 0.95f, cy + r * 0.75f); lineTo(cx, cy - r * 0.75f); lineTo(cx + r * 0.95f, cy + r * 0.75f); close() }
            drawPath(m, Color(0xFF78909C))
            val cap = Path().apply { moveTo(cx - r * 0.32f, cy - r * 0.25f); lineTo(cx, cy - r * 0.75f); lineTo(cx + r * 0.32f, cy - r * 0.25f); close() }
            drawPath(cap, Color.White)
        }
        IllustrationKind.STORY_RAINBOW -> {
            val colors = listOf(Color(0xFFEF5350), Color(0xFFFF9800), Color(0xFFFFEB3B), Color(0xFF66BB6A), Color(0xFF42A5F5))
            colors.forEachIndexed { idx, col ->
                val pad = idx * r * 0.15f
                drawArc(col, 180f, 180f, false, topLeft = Offset(cx - r + pad, cy - r * 0.4f + pad), size = Size((r - pad) * 2f, (r - pad) * 1.8f), style = Stroke(r * 0.14f, cap = StrokeCap.Round))
            }
        }
        IllustrationKind.HOME_LAMP -> {
            val shade = Path().apply { moveTo(cx - r * 0.5f, cy - r * 0.75f); lineTo(cx + r * 0.5f, cy - r * 0.75f); lineTo(cx + r * 0.78f, cy - r * 0.05f); lineTo(cx - r * 0.78f, cy - r * 0.05f); close() }
            drawPath(shade, Color(0xFFFFB300))
            drawLine(Color(0xFF5D4037), Offset(cx, cy - r * 0.05f), Offset(cx, cy + r * 0.72f), strokeWidth = r * 0.16f)
            drawRoundRect(Color(0xFF5D4037), topLeft = Offset(cx - r * 0.4f, cy + r * 0.68f), size = Size(r * 0.8f, r * 0.18f), cornerRadius = CornerRadius(r * 0.08f, r * 0.08f))
        }
        IllustrationKind.HOME_CLOCK -> {
            drawCircle(Color(0xFF00897B), radius = r * 0.85f, center = Offset(cx, cy))
            drawCircle(Color.White, radius = r * 0.7f, center = Offset(cx, cy))
            drawLine(Color(0xFF263238), Offset(cx, cy), Offset(cx, cy - r * 0.45f), strokeWidth = r * 0.1f, cap = StrokeCap.Round)
            drawLine(Color(0xFFEF5350), Offset(cx, cy), Offset(cx + r * 0.35f, cy + r * 0.12f), strokeWidth = r * 0.08f, cap = StrokeCap.Round)
        }
        IllustrationKind.HOME_BED, IllustrationKind.HOME_CHAIR, IllustrationKind.HOME_DOOR, IllustrationKind.CUBE_ITEM -> {
            drawRoundRect(Color(0xFF8D6E63), topLeft = Offset(cx - r * 0.75f, cy - r * 0.55f), size = Size(r * 1.5f, r * 1.25f), cornerRadius = CornerRadius(r * 0.18f, r * 0.18f))
            drawCircle(Color(0xFFFFD54F), radius = r * 0.14f, center = Offset(cx + r * 0.4f, cy + r * 0.1f))
        }
        IllustrationKind.BODY_EYE, IllustrationKind.BODY_EAR, IllustrationKind.BODY_NOSE,
        IllustrationKind.BODY_MOUTH, IllustrationKind.BODY_FOOT -> {
            drawOval(Color.White, topLeft = Offset(cx - r * 0.85f, cy - r * 0.45f), size = Size(r * 1.7f, r * 0.9f))
            drawCircle(Color(0xFF1E88E5), radius = r * 0.34f, center = Offset(cx, cy))
            drawCircle(Color(0xFF212121), radius = r * 0.16f, center = Offset(cx, cy))
            drawCircle(Color.White, radius = r * 0.07f, center = Offset(cx - r * 0.1f, cy - r * 0.1f))
        }
        else -> drawCircle(Color(0xFF00897B), radius = r * 0.7f, center = Offset(cx, cy))
    }
}
