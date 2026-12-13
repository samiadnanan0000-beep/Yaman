package com.example.tracing

import com.example.model.TracePoint
import com.example.model.TraceStroke
import kotlin.math.hypot

data class TraceEvaluationResult(
    val accuracy: Float,
    val isScribble: Boolean,
    val hitRatio: Float,
    val offPathRatio: Float,
    val earnedStars: Int,
    val feedbackAr: String
)

/**
 * Pure Kotlin stroke evaluator that verifies path coverage, directional proximity,
 * and rejects random scribbling across the tracing canvas.
 */
object TracingEvaluator {

    fun evaluate(
        userPaths: List<List<TracePoint>>,
        expectedStrokes: List<TraceStroke>,
        hitRadius: Float = 0.145f
    ): TraceEvaluationResult {
        if (expectedStrokes.isEmpty()) {
            return TraceEvaluationResult(1f, false, 1f, 0f, 3, "رائع جداً!")
        }

        val allUserPoints = userPaths.flatten()
        if (allUserPoints.size < 4) {
            return TraceEvaluationResult(
                accuracy = 0f,
                isScribble = false,
                hitRatio = 0f,
                offPathRatio = 0f,
                earnedStars = 0,
                feedbackAr = "اتبع المسار المنقّط من نقطة البداية حتى النهاية!"
            )
        }

        // Expand expected strokes into dense target checkpoints
        val checkpoints = mutableListOf<TracePoint>()
        var expectedLength = 0f
        for (stroke in expectedStrokes) {
            if (stroke.isDot && stroke.points.isNotEmpty()) {
                checkpoints.add(stroke.points.first())
                continue
            }
            val pts = stroke.points
            for (i in 0 until pts.size - 1) {
                val a = pts[i]
                val b = pts[i + 1]
                expectedLength += hypot(b.x - a.x, b.y - a.y)
                val steps = 6
                for (s in 0..steps) {
                    val t = s.toFloat() / steps
                    checkpoints.add(TracePoint(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t))
                }
            }
        }
        if (checkpoints.isEmpty()) {
            return TraceEvaluationResult(1f, false, 1f, 0f, 3, "أحسنت!")
        }

        // 1) Coverage: how many expected checkpoints are within hitRadius of any user point
        val hitCount = checkpoints.count { cp ->
            allUserPoints.any { up -> hypot(up.x - cp.x, up.y - cp.y) <= hitRadius }
        }
        val hitRatio = hitCount.toFloat() / checkpoints.size

        // 2) Precision: how many user points stay near the expected guide vs wandering randomly
        val onPathUserPoints = allUserPoints.count { up ->
            checkpoints.any { cp -> hypot(up.x - cp.x, up.y - cp.y) <= hitRadius * 1.25f }
        }
        val offPathRatio = 1f - (onPathUserPoints.toFloat() / allUserPoints.size)

        // 3) User ink length vs expected path length (scribbling produces huge ink length)
        var userLength = 0f
        for (path in userPaths) {
            for (i in 0 until path.size - 1) {
                userLength += hypot(path[i + 1].x - path[i].x, path[i + 1].y - path[i].y)
            }
        }
        val excessiveLength = expectedLength > 0.1f && userLength > expectedLength * 3.2f

        val isScribble = offPathRatio > 0.45f || excessiveLength || (allUserPoints.size > 220 && hitRatio < 0.55f)
        val rawAccuracy = (hitRatio * 0.7f + (1f - offPathRatio) * 0.3f).coerceIn(0f, 1f)

        return when {
            isScribble -> TraceEvaluationResult(
                accuracy = rawAccuracy * 0.4f,
                isScribble = true,
                hitRatio = hitRatio,
                offPathRatio = offPathRatio,
                earnedStars = 0,
                feedbackAr = "مهلاً يا بطل! حاول تتبّع الخط المنقّط بهدوء دون رسم عشوائي."
            )
            hitRatio >= 0.78f && offPathRatio <= 0.25f -> TraceEvaluationResult(
                accuracy = rawAccuracy,
                isScribble = false,
                hitRatio = hitRatio,
                offPathRatio = offPathRatio,
                earnedStars = 3,
                feedbackAr = "ممتاز يا بطل! كتابة دقيقة ورائعة، حصلت على ٣ نجوم!"
            )
            hitRatio >= 0.58f -> TraceEvaluationResult(
                accuracy = rawAccuracy,
                isScribble = false,
                hitRatio = hitRatio,
                offPathRatio = offPathRatio,
                earnedStars = 2,
                feedbackAr = "أحسنت! محاولة جميلة جداً، حصلت على نجمتين!"
            )
            hitRatio >= 0.38f -> TraceEvaluationResult(
                accuracy = rawAccuracy,
                isScribble = false,
                hitRatio = hitRatio,
                offPathRatio = offPathRatio,
                earnedStars = 1,
                feedbackAr = "بداية طيبة! أكمل تتبّع باقي الأجزاء لتحصل على نجوم أكثر."
            )
            else -> TraceEvaluationResult(
                accuracy = rawAccuracy,
                isScribble = false,
                hitRatio = hitRatio,
                offPathRatio = offPathRatio,
                earnedStars = 0,
                feedbackAr = "ابدأ من النقطة الخضراء واتّبع الأسهم الحمراء."
            )
        }
    }
}
