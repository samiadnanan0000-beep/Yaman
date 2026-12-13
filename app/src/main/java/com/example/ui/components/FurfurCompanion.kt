package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.FurfurMood
import com.example.ui.theme.ApricotOrange
import com.example.ui.theme.BustanTeal
import com.example.ui.theme.SoftOutline
import com.example.ui.theme.StarGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Lightweight, interactive animated companion ("فرفور الهدهد") with dynamic facial expressions
 * and zero heavy video/Lottie overhead so it runs smoothly on low-end Android devices.
 */
@Composable
fun FurfurAvatar(
    mood: FurfurMood,
    modifier: Modifier = Modifier,
    avatarSize: Dp = 74.dp
) {
    val transition = rememberInfiniteTransition(label = "furfur_motion")
    val bobOffset by transition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )
    val celebrateScale by transition.animateFloat(
        initialValue = 1f,
        targetValue = if (mood == FurfurMood.CELEBRATING) 1.08f else 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (mood == FurfurMood.CELEBRATING) 420 else 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Canvas(
        modifier = modifier
            .size(avatarSize)
            .graphicsLayer {
                translationY = bobOffset
                scaleX = celebrateScale
                scaleY = celebrateScale
            }
            .semantics { contentDescription = "فرفور الهدهد - ${mood.labelAr}" }
    ) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h * 0.56f
        val r = minOf(w, h) * 0.34f

        // Halo aura
        val auraColor = when (mood) {
            FurfurMood.CELEBRATING -> StarGold.copy(alpha = 0.25f)
            FurfurMood.ENCOURAGING -> ApricotOrange.copy(alpha = 0.20f)
            else -> BustanTeal.copy(alpha = 0.14f)
        }
        drawCircle(auraColor, radius = r * 1.4f, center = Offset(cx, cy))

        // Hoopoe fanned crown feathers
        val crestAngles = listOf(-42f, -22f, 0f, 22f, 42f)
        crestAngles.forEach { deg ->
            val rad = (deg - 90.0) * PI / 180.0
            val start = Offset(cx, cy - r * 0.55f)
            val end = Offset(
                cx + (r * 1.25f * cos(rad)).toFloat(),
                cy - r * 0.2f + (r * 1.25f * sin(rad)).toFloat()
            )
            drawLine(Color(0xFFFB8C00), start, end, strokeWidth = r * 0.22f, cap = StrokeCap.Round)
            drawCircle(Color(0xFF263238), radius = r * 0.1f, center = end)
        }

        // Body & Head
        drawCircle(Color(0xFFF5A65B), radius = r * 0.9f, center = Offset(cx, cy))
        drawOval(Color(0xFFFFF8EE), topLeft = Offset(cx - r * 0.52f, cy + r * 0.12f), size = Size(r * 1.04f, r * 0.72f))

        // Wings
        val wingLift = if (mood == FurfurMood.CELEBRATING || mood == FurfurMood.WELCOMING) -r * 0.25f else 0f
        drawOval(Color(0xFF37474F), topLeft = Offset(cx - r * 1.08f, cy - r * 0.05f + wingLift), size = Size(r * 0.42f, r * 0.68f))
        drawOval(Color(0xFF37474F), topLeft = Offset(cx + r * 0.66f, cy - r * 0.05f + wingLift), size = Size(r * 0.42f, r * 0.68f))

        // Rosy cheeks
        drawCircle(Color(0xFFFF8A80).copy(alpha = 0.55f), radius = r * 0.15f, center = Offset(cx - r * 0.45f, cy + r * 0.04f))
        drawCircle(Color(0xFFFF8A80).copy(alpha = 0.55f), radius = r * 0.15f, center = Offset(cx + r * 0.45f, cy + r * 0.04f))

        // Eyes by mood
        when (mood) {
            FurfurMood.CELEBRATING, FurfurMood.PROUD -> {
                drawArc(Color(0xFF263238), 190f, 160f, false, topLeft = Offset(cx - r * 0.46f, cy - r * 0.32f), size = Size(r * 0.3f, r * 0.24f), style = Stroke(r * 0.08f, cap = StrokeCap.Round))
                drawArc(Color(0xFF263238), 190f, 160f, false, topLeft = Offset(cx + r * 0.16f, cy - r * 0.32f), size = Size(r * 0.3f, r * 0.24f), style = Stroke(r * 0.08f, cap = StrokeCap.Round))
            }
            FurfurMood.THINKING -> {
                drawCircle(Color(0xFF263238), radius = r * 0.12f, center = Offset(cx - r * 0.28f, cy - r * 0.24f))
                drawCircle(Color(0xFF263238), radius = r * 0.12f, center = Offset(cx + r * 0.28f, cy - r * 0.18f))
                drawLine(Color(0xFF5D4037), Offset(cx + r * 0.12f, cy - r * 0.42f), Offset(cx + r * 0.45f, cy - r * 0.48f), strokeWidth = r * 0.07f, cap = StrokeCap.Round)
            }
            else -> {
                drawCircle(Color.White, radius = r * 0.17f, center = Offset(cx - r * 0.28f, cy - r * 0.2f))
                drawCircle(Color.White, radius = r * 0.17f, center = Offset(cx + r * 0.28f, cy - r * 0.2f))
                drawCircle(Color(0xFF263238), radius = r * 0.1f, center = Offset(cx - r * 0.26f, cy - r * 0.2f))
                drawCircle(Color(0xFF263238), radius = r * 0.1f, center = Offset(cx + r * 0.26f, cy - r * 0.2f))
                drawCircle(Color.White, radius = r * 0.035f, center = Offset(cx - r * 0.3f, cy - r * 0.24f))
                drawCircle(Color.White, radius = r * 0.035f, center = Offset(cx + r * 0.22f, cy - r * 0.24f))
            }
        }

        // Smiling beak
        val beak = Path().apply {
            moveTo(cx - r * 0.14f, cy - r * 0.02f)
            lineTo(cx + r * 0.14f, cy - r * 0.02f)
            lineTo(cx, cy + r * 0.26f)
            close()
        }
        drawPath(beak, Color(0xFF455A64))
    }
}

@Composable
fun FurfurSpeechBanner(
    messageAr: String,
    mood: FurfurMood,
    onSpeakClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.5.dp, SoftOutline, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FurfurAvatar(mood = mood, avatarSize = 62.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "فَرْفُور الهُدْهُد",
                    style = MaterialTheme.typography.labelSmall,
                    color = BustanTeal,
                    fontWeight = FontWeight.Bold
                )
                AnimatedContent(targetState = messageAr, label = "furfur_msg") { text ->
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            if (onSpeakClick != null) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .clickable { onSpeakClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "استمع إلى فرفور",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}
