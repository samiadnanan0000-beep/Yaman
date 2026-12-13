package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.TracePoint
import com.example.model.TraceStroke
import com.example.tracing.TraceEvaluationResult
import com.example.tracing.TracingEvaluator
import com.example.ui.theme.ApricotOrange
import com.example.ui.theme.BustanTeal
import com.example.ui.theme.CoralBerry
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SoftOutline
import com.example.ui.theme.StarGold
import com.example.ui.theme.StorybookPurple
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SmartTracingBoard(
    titleAr: String,
    strokes: List<TraceStroke>,
    onEvaluated: (TraceEvaluationResult) -> Unit,
    modifier: Modifier = Modifier
) {
    val completedPaths = remember(titleAr, strokes) { mutableStateListOf<List<TracePoint>>() }
    var activeStroke by remember(titleAr, strokes) { mutableStateOf<List<TracePoint>>(emptyList()) }
    var selectedInk by remember { mutableStateOf(BustanTeal) }
    var demoTrigger by remember(titleAr, strokes) { mutableIntStateOf(0) }
    var lastResult by remember(titleAr, strokes) { mutableStateOf<TraceEvaluationResult?>(null) }

    val demoProgress = remember { Animatable(0f) }
    LaunchedEffect(demoTrigger, strokes) {
        demoProgress.snapTo(0f)
        demoProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = (strokes.size * 1100).coerceIn(1100, 3200), easing = LinearEasing)
        )
    }

    val inkColors = listOf(BustanTeal, ApricotOrange, StorybookPurple, SkyBlue, CoralBerry)
    val activeStepIndex = completedPaths.size.coerceAtMost((strokes.size - 1).coerceAtLeast(0))

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Step indicator & color picker
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "المرحلة ${activeStepIndex + 1} من ${strokes.size.coerceAtLeast(1)}",
                style = MaterialTheme.typography.labelLarge,
                color = BustanTeal
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                inkColors.forEach { color ->
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (selectedInk == color) 3.dp else 1.dp,
                                color = if (selectedInk == color) MaterialTheme.colorScheme.onSurface else Color.White,
                                shape = CircleShape
                            )
                            .pointerInput(color) { detectTapGestures { selectedInk = color } }
                    )
                }
            }
        }

        // Tracing Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.08f)
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White)
                .border(2.dp, SoftOutline, RoundedCornerShape(28.dp))
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("smart_tracing_canvas")
                    .pointerInput(strokes) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                val norm = TracePoint(
                                    (offset.x / size.width).coerceIn(0f, 1f),
                                    (offset.y / size.height).coerceIn(0f, 1f)
                                )
                                activeStroke = listOf(norm)
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                val norm = TracePoint(
                                    (change.position.x / size.width).coerceIn(0f, 1f),
                                    (change.position.y / size.height).coerceIn(0f, 1f)
                                )
                                activeStroke = activeStroke + norm
                            },
                            onDragEnd = {
                                if (activeStroke.isNotEmpty()) {
                                    completedPaths.add(activeStroke)
                                    activeStroke = emptyList()
                                }
                            }
                        )
                    }
                    .pointerInput(strokes) {
                        detectTapGestures { offset ->
                            val norm = TracePoint(
                                (offset.x / size.width).coerceIn(0f, 1f),
                                (offset.y / size.height).coerceIn(0f, 1f)
                            )
                            completedPaths.add(listOf(norm))
                        }
                    }
            ) {
                val w = size.width
                val h = size.height

                // Subtle writing guide lines
                drawLine(Color(0xFFECEFF1), Offset(0f, h * 0.66f), Offset(w, h * 0.66f), strokeWidth = 3f)
                drawLine(
                    Color(0xFFE0F2F1),
                    Offset(0f, h * 0.34f),
                    Offset(w, h * 0.34f),
                    strokeWidth = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f))
                )

                // Expected dotted strokes + arrows + start dots
                strokes.forEachIndexed { idx, stroke ->
                    val isCurrent = idx == activeStepIndex
                    val guideColor = when {
                        idx < completedPaths.size -> MeadowGreen.copy(alpha = 0.35f)
                        isCurrent -> BustanTeal.copy(alpha = 0.5f)
                        else -> Color(0xFFB0BEC5).copy(alpha = 0.45f)
                    }

                    if (stroke.isDot && stroke.points.isNotEmpty()) {
                        val pt = stroke.points.first()
                        val c = Offset(pt.x * w, pt.y * h)
                        drawCircle(guideColor, radius = 20f, center = c, style = Stroke(width = 6f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))))
                        if (isCurrent) {
                            drawCircle(MeadowGreen, radius = 9f, center = c)
                        }
                    } else if (stroke.points.size >= 2) {
                        val path = Path().apply {
                            stroke.points.forEachIndexed { pIdx, pt ->
                                val px = pt.x * w
                                val py = pt.y * h
                                if (pIdx == 0) moveTo(px, py) else lineTo(px, py)
                            }
                        }
                        drawPath(
                            path = path,
                            color = guideColor,
                            style = Stroke(
                                width = if (isCurrent) 24f else 18f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 14f))
                            )
                        )
                        // Start point dot & direction arrow for current/upcoming strokes
                        val p0 = stroke.points.first()
                        val p1 = stroke.points[1]
                        val startOffset = Offset(p0.x * w, p0.y * h)
                        val nextOffset = Offset(p1.x * w, p1.y * h)
                        if (isCurrent) {
                            drawCircle(MeadowGreen.copy(alpha = 0.22f), radius = 22f, center = startOffset)
                            drawCircle(MeadowGreen, radius = 11f, center = startOffset)
                            val angle = atan2(nextOffset.y - startOffset.y, nextOffset.x - startOffset.x)
                            val arrowTip = Offset(
                                startOffset.x + cos(angle) * 34f,
                                startOffset.y + sin(angle) * 34f
                            )
                            drawLine(CoralBerry, startOffset, arrowTip, strokeWidth = 5f, cap = StrokeCap.Round)
                            val wing1 = Offset(
                                arrowTip.x - cos(angle - 0.55f) * 14f,
                                arrowTip.y - sin(angle - 0.55f) * 14f
                            )
                            val wing2 = Offset(
                                arrowTip.x - cos(angle + 0.55f) * 14f,
                                arrowTip.y - sin(angle + 0.55f) * 14f
                            )
                            drawLine(CoralBerry, arrowTip, wing1, strokeWidth = 5f, cap = StrokeCap.Round)
                            drawLine(CoralBerry, arrowTip, wing2, strokeWidth = 5f, cap = StrokeCap.Round)
                        }
                    }
                }

                // Animated demo pointer moving smoothly along strokes
                if (demoProgress.value in 0.01f..0.99f && strokes.isNotEmpty()) {
                    val total = strokes.size
                    val scaled = demoProgress.value * total
                    val sIdx = scaled.toInt().coerceIn(0, total - 1)
                    val localT = scaled - sIdx
                    val pts = strokes[sIdx].points
                    if (pts.isNotEmpty()) {
                        val pos = if (pts.size == 1) pts.first() else interpolatePolyline(pts, localT)
                        val center = Offset(pos.x * w, pos.y * h)
                        drawCircle(StarGold.copy(alpha = 0.35f), radius = 26f, center = center)
                        drawCircle(ApricotOrange, radius = 13f, center = center)
                    }
                }

                // User's drawn ink strokes
                val allToDraw = completedPaths + if (activeStroke.isNotEmpty()) listOf(activeStroke) else emptyList()
                allToDraw.forEach { pathPts ->
                    if (pathPts.size == 1) {
                        val pt = pathPts.first()
                        drawCircle(selectedInk, radius = 14f, center = Offset(pt.x * w, pt.y * h))
                    } else if (pathPts.size > 1) {
                        val p = Path().apply {
                            pathPts.forEachIndexed { idx, pt ->
                                val px = pt.x * w
                                val py = pt.y * h
                                if (idx == 0) moveTo(px, py) else lineTo(px, py)
                            }
                        }
                        drawPath(
                            path = p,
                            color = selectedInk,
                            style = Stroke(width = 22f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                }
            }
        }

        // Action buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = { demoTrigger++ },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("demo_trace_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("شاهد الطريقة")
            }
            OutlinedButton(
                onClick = {
                    completedPaths.clear()
                    activeStroke = emptyList()
                    lastResult = null
                },
                modifier = Modifier
                    .height(50.dp)
                    .testTag("clear_trace_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "مسح اللوحة")
                Spacer(Modifier.width(4.dp))
                Text("مسح")
            }
            Button(
                onClick = {
                    val result = TracingEvaluator.evaluate(completedPaths.toList(), strokes)
                    lastResult = result
                    onEvaluated(result)
                },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("check_trace_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MeadowGreen)
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("تحقّق")
            }
        }

        lastResult?.let { res ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (res.earnedStars > 0) Color(0xFFE8F5E9) else Color(0xFFFFF3E0),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = res.feedbackAr,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    if (res.earnedStars > 0) {
                        Row {
                            repeat(res.earnedStars) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = StarGold)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun interpolatePolyline(pts: List<TracePoint>, t: Float): TracePoint {
    val segCount = (pts.size - 1).coerceAtLeast(1)
    val scaled = t.coerceIn(0f, 1f) * segCount
    val idx = scaled.toInt().coerceIn(0, segCount - 1)
    val local = scaled - idx
    val a = pts[idx]
    val b = pts[(idx + 1).coerceAtMost(pts.lastIndex)]
    return TracePoint(a.x + (b.x - a.x) * local, a.y + (b.y - a.y) * local)
}
