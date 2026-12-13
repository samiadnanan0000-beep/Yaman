package com.example.data.repository

import com.example.data.local.AppSettings
import com.example.data.local.BustanDao
import com.example.data.local.DailyStudyEntity
import com.example.data.local.LessonProgressEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.SettingsRepository
import com.example.data.local.UnlockedRewardEntity
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

data class BackupPayload(
    val schemaVersion: Int,
    val exportedAt: Long,
    val settings: AppSettings,
    val lessons: List<LessonProgressEntity>,
    val quizzes: List<QuizAttemptEntity>,
    val dailyStudy: List<DailyStudyEntity>,
    val rewards: List<UnlockedRewardEntity>
)

data class BackupPreview(
    val exportedAt: Long,
    val activeLevel: Int,
    val totalStars: Int,
    val lessonCount: Int,
    val quizCount: Int,
    val payload: BackupPayload
)

sealed class BackupValidationResult {
    data class Valid(val preview: BackupPreview) : BackupValidationResult()
    data class Invalid(val errorMessageAr: String) : BackupValidationResult()
}

/**
 * Fully offline local JSON backup & restore manager with SHA-256 integrity verification.
 */
class BackupManager(
    private val dao: BustanDao,
    private val settingsRepo: SettingsRepository
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
    }

    suspend fun exportJson(): String {
        val payload = BackupPayload(
            schemaVersion = CURRENT_SCHEMA_VERSION,
            exportedAt = System.currentTimeMillis(),
            settings = settingsRepo.getSettingsOnce(),
            lessons = dao.getAllLessonProgressOnce(),
            quizzes = dao.getAllQuizAttemptsOnce(),
            dailyStudy = dao.getAllDailyStudyOnce(),
            rewards = dao.getAllUnlockedRewardsOnce()
        )
        return serializePayload(payload)
    }

    fun serializePayload(payload: BackupPayload): String {
        val body = JSONObject().apply {
            put("schemaVersion", payload.schemaVersion)
            put("exportedAt", payload.exportedAt)
            put("settings", JSONObject().apply {
                put("activeLevel", payload.settings.activeLevel)
                put("dailyGoalMinutes", payload.settings.dailyGoalMinutes)
                put("speechEnabled", payload.settings.speechEnabled)
                put("soundEffectsEnabled", payload.settings.soundEffectsEnabled)
                put("autoSpeakEnabled", payload.settings.autoSpeakEnabled)
                put("speechSpeed", payload.settings.speechSpeed.toDouble())
                put("useArabicIndicDigits", payload.settings.useArabicIndicDigits)
            })
            put("lessons", JSONArray().apply {
                payload.lessons.forEach { l ->
                    put(JSONObject().apply {
                        put("itemId", l.itemId)
                        put("itemType", l.itemType)
                        put("level", l.level)
                        put("stars", l.stars)
                        put("bestTraceAccuracy", l.bestTraceAccuracy.toDouble())
                        put("mastered", l.mastered)
                        put("attempts", l.attempts)
                        put("lastPracticedAt", l.lastPracticedAt)
                    })
                }
            })
            put("quizzes", JSONArray().apply {
                payload.quizzes.forEach { q ->
                    put(JSONObject().apply {
                        put("section", q.section)
                        put("level", q.level)
                        put("correctCount", q.correctCount)
                        put("totalCount", q.totalCount)
                        put("timestamp", q.timestamp)
                    })
                }
            })
            put("dailyStudy", JSONArray().apply {
                payload.dailyStudy.forEach { d ->
                    put(JSONObject().apply {
                        put("dateKey", d.dateKey)
                        put("secondsSpent", d.secondsSpent)
                        put("activitiesCompleted", d.activitiesCompleted)
                    })
                }
            })
            put("rewards", JSONArray().apply {
                payload.rewards.forEach { r ->
                    put(JSONObject().apply {
                        put("rewardId", r.rewardId)
                        put("rewardType", r.rewardType)
                        put("isEquipped", r.isEquipped)
                        put("unlockedAt", r.unlockedAt)
                    })
                }
            })
        }

        val canonicalBody = body.toString()
        val checksum = sha256(canonicalBody)
        return JSONObject().apply {
            put("app", "BustanAlTaalum")
            put("checksum", checksum)
            put("data", body)
        }.toString(2)
    }

    fun validateBackupJson(rawJson: String): BackupValidationResult {
        return try {
            val root = JSONObject(rawJson)
            if (root.optString("app") != "BustanAlTaalum") {
                return BackupValidationResult.Invalid("هذا الملف لا يخص تطبيق بستان التعلم.")
            }
            val expectedChecksum = root.optString("checksum", "")
            val body = root.optJSONObject("data")
                ?: return BackupValidationResult.Invalid("بنية ملف النسخة الاحتياطية غير مكتملة.")
            if (sha256(body.toString()) != expectedChecksum) {
                return BackupValidationResult.Invalid("تم تعديل الملف أو تلفه؛ فشل التحقق من السلامة.")
            }
            val schemaVersion = body.optInt("schemaVersion", -1)
            if (schemaVersion !in 1..CURRENT_SCHEMA_VERSION) {
                return BackupValidationResult.Invalid("إصدار النسخة الاحتياطية غير مدعوم.")
            }

            val exportedAt = body.getLong("exportedAt")
            val sObj = body.getJSONObject("settings")
            val settings = AppSettings(
                activeLevel = sObj.optInt("activeLevel", 1).coerceIn(1, 4),
                dailyGoalMinutes = sObj.optInt("dailyGoalMinutes", 15).coerceIn(5, 60),
                speechEnabled = sObj.optBoolean("speechEnabled", true),
                soundEffectsEnabled = sObj.optBoolean("soundEffectsEnabled", true),
                autoSpeakEnabled = sObj.optBoolean("autoSpeakEnabled", true),
                speechSpeed = sObj.optDouble("speechSpeed", 0.95).toFloat().coerceIn(0.65f, 1.3f),
                useArabicIndicDigits = sObj.optBoolean("useArabicIndicDigits", true)
            )

            val lessons = mutableListOf<LessonProgressEntity>()
            val lessonsArr = body.getJSONArray("lessons")
            for (i in 0 until lessonsArr.length()) {
                val o = lessonsArr.getJSONObject(i)
                lessons += LessonProgressEntity(
                    itemId = o.getString("itemId"),
                    itemType = o.getString("itemType"),
                    level = o.getInt("level"),
                    stars = o.getInt("stars").coerceIn(0, 3),
                    bestTraceAccuracy = o.getDouble("bestTraceAccuracy").toFloat().coerceIn(0f, 1f),
                    mastered = o.getBoolean("mastered"),
                    attempts = o.getInt("attempts").coerceAtLeast(0),
                    lastPracticedAt = o.getLong("lastPracticedAt")
                )
            }

            val quizzes = mutableListOf<QuizAttemptEntity>()
            val quizzesArr = body.getJSONArray("quizzes")
            for (i in 0 until quizzesArr.length()) {
                val o = quizzesArr.getJSONObject(i)
                quizzes += QuizAttemptEntity(
                    section = o.getString("section"),
                    level = o.getInt("level"),
                    correctCount = o.getInt("correctCount").coerceAtLeast(0),
                    totalCount = o.getInt("totalCount").coerceAtLeast(1),
                    timestamp = o.getLong("timestamp")
                )
            }

            val dailyStudy = mutableListOf<DailyStudyEntity>()
            val dailyArr = body.getJSONArray("dailyStudy")
            for (i in 0 until dailyArr.length()) {
                val o = dailyArr.getJSONObject(i)
                dailyStudy += DailyStudyEntity(
                    dateKey = o.getString("dateKey"),
                    secondsSpent = o.getLong("secondsSpent").coerceAtLeast(0L),
                    activitiesCompleted = o.getInt("activitiesCompleted").coerceAtLeast(0)
                )
            }

            val rewards = mutableListOf<UnlockedRewardEntity>()
            val rewardsArr = body.getJSONArray("rewards")
            for (i in 0 until rewardsArr.length()) {
                val o = rewardsArr.getJSONObject(i)
                rewards += UnlockedRewardEntity(
                    rewardId = o.getString("rewardId"),
                    rewardType = o.getString("rewardType"),
                    isEquipped = o.getBoolean("isEquipped"),
                    unlockedAt = o.getLong("unlockedAt")
                )
            }

            val payload = BackupPayload(
                schemaVersion = schemaVersion,
                exportedAt = exportedAt,
                settings = settings,
                lessons = lessons,
                quizzes = quizzes,
                dailyStudy = dailyStudy,
                rewards = rewards
            )
            val totalStars = lessons.sumOf { it.stars }
            BackupValidationResult.Valid(
                BackupPreview(
                    exportedAt = exportedAt,
                    activeLevel = settings.activeLevel,
                    totalStars = totalStars,
                    lessonCount = lessons.size,
                    quizCount = quizzes.size,
                    payload = payload
                )
            )
        } catch (_: Throwable) {
            BackupValidationResult.Invalid("تعذر قراءة الملف؛ تأكد من اختيار ملف نسخة احتياطية صالح.")
        }
    }

    suspend fun restoreVerifiedBackup(payload: BackupPayload) {
        dao.clearLessonProgress()
        dao.clearQuizAttempts()
        dao.clearDailyStudy()
        dao.clearUnlockedRewards()

        if (payload.lessons.isNotEmpty()) dao.insertAllLessonProgress(payload.lessons)
        if (payload.quizzes.isNotEmpty()) dao.insertAllQuizAttempts(payload.quizzes)
        if (payload.dailyStudy.isNotEmpty()) dao.insertAllDailyStudy(payload.dailyStudy)
        if (payload.rewards.isNotEmpty()) dao.insertAllRewards(payload.rewards)
        settingsRepo.replaceAllSettings(payload.settings)
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
