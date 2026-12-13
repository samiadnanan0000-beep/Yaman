package com.example.data.repository

import com.example.data.local.AppSettings
import com.example.data.local.BustanDao
import com.example.data.local.DailyStudyEntity
import com.example.data.local.LessonProgressEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.SettingsRepository
import com.example.data.local.UnlockedRewardEntity
import com.example.model.AchievementBadge
import com.example.model.RoomDecorItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ParentAnalyticsReport(
    val totalStars: Int,
    val availableStars: Int,
    val masteredLettersCount: Int,
    val totalLettersCount: Int,
    val unmasteredLetterIds: List<String>,
    val learnedWordsCount: Int,
    val readingActivitiesCount: Int,
    val mathActivitiesCount: Int,
    val mathAccuracyPercent: Int,
    val overallQuizAccuracyPercent: Int,
    val totalActivitiesCompleted: Int,
    val todayStudySeconds: Long,
    val weeklyStudy: List<DailyStudyEntity>,
    val recentQuizzes: List<QuizAttemptEntity>,
    val strengthsAr: List<String>,
    val focusAreasAr: List<String>
)

class ProgressRepository(
    private val dao: BustanDao,
    private val settingsRepo: SettingsRepository,
    private val roomDecorCatalog: List<RoomDecorItem>,
    private val badgesCatalog: List<AchievementBadge>
) {
    val lessonProgressFlow: Flow<List<LessonProgressEntity>> = dao.observeAllLessonProgress()
    val quizAttemptsFlow: Flow<List<QuizAttemptEntity>> = dao.observeAllQuizAttempts()
    val dailyStudyFlow: Flow<List<DailyStudyEntity>> = dao.observeDailyStudy()
    val unlockedRewardsFlow: Flow<List<UnlockedRewardEntity>> = dao.observeUnlockedRewards()
    val settingsFlow: Flow<AppSettings> = settingsRepo.settingsFlow

    val totalStarsFlow: Flow<Int> = lessonProgressFlow.map { list ->
        list.sumOf { it.stars }
    }

    val spentStarsFlow: Flow<Int> = unlockedRewardsFlow.map { unlocked ->
        val unlockedIds = unlocked.filter { it.rewardType == "ROOM_ITEM" }.map { it.rewardId }.toSet()
        roomDecorCatalog.filter { it.id in unlockedIds }.sumOf { it.costStars }
    }

    val availableStarsFlow: Flow<Int> = combine(totalStarsFlow, spentStarsFlow) { total, spent ->
        (total - spent).coerceAtLeast(0)
    }

    fun observeParentReport(allLetterIds: List<String>): Flow<ParentAnalyticsReport> {
        return combine(
            lessonProgressFlow,
            quizAttemptsFlow,
            dailyStudyFlow,
            availableStarsFlow
        ) { lessons, quizzes, dailyList, availableStars ->
            val totalStars = lessons.sumOf { it.stars }
            val masteredLetterIds = lessons
                .filter { it.itemType == "LETTER" && it.mastered }
                .map { it.itemId }
                .toSet()
            val unmasteredLetters = allLetterIds.filter { it !in masteredLetterIds }
            val wordsLearned = lessons.count { it.itemType == "WORD" && it.stars > 0 }
            val readingDone = lessons.count { (it.itemType == "READING" || it.itemType == "STORY") && it.stars > 0 }
            val mathDone = quizzes.count { it.section == "MATH" || it.section == "NUMBERS" }

            val mathQuizzes = quizzes.filter { it.section == "MATH" }
            val mathTotal = mathQuizzes.sumOf { it.totalCount }
            val mathCorrect = mathQuizzes.sumOf { it.correctCount }
            val mathAcc = if (mathTotal > 0) (mathCorrect * 100) / mathTotal else 0

            val allQTotal = quizzes.sumOf { it.totalCount }
            val allQCorrect = quizzes.sumOf { it.correctCount }
            val allQAcc = if (allQTotal > 0) (allQCorrect * 100) / allQTotal else 0

            val todayKey = todayDateKey()
            val todaySec = dailyList.firstOrNull { it.dateKey == todayKey }?.secondsSpent ?: 0L
            val totalActivities = dailyList.sumOf { it.activitiesCompleted }.coerceAtLeast(lessons.sumOf { it.attempts })

            val strengths = mutableListOf<String>()
            val focus = mutableListOf<String>()
            if (masteredLetterIds.size >= 5) {
                strengths += "إتقان ${masteredLetterIds.size} حرفاً عربياً"
            } else {
                focus += "الاستمرار في ممارسة تتبع ونطق الحروف العربية"
            }
            if (wordsLearned >= 6) {
                strengths += "تعلّم $wordsLearned مفردة جديدة من عالم الكلمات"
            } else {
                focus += "استكشاف المزيد من البطاقات المصورة في عالم الكلمات"
            }
            if (mathQuizzes.isNotEmpty()) {
                if (mathAcc >= 75) {
                    strengths += "دقة ممتازة في الحساب بنسبة $mathAcc%"
                } else {
                    focus += "التدرب على مسائل الجمع والطرح البصرية"
                }
            } else {
                focus += "تجربة تمارين الحساب والعدّ التفاعلي"
            }

            ParentAnalyticsReport(
                totalStars = totalStars,
                availableStars = availableStars,
                masteredLettersCount = masteredLetterIds.size,
                totalLettersCount = allLetterIds.size,
                unmasteredLetterIds = unmasteredLetters,
                learnedWordsCount = wordsLearned,
                readingActivitiesCount = readingDone,
                mathActivitiesCount = mathDone,
                mathAccuracyPercent = mathAcc,
                overallQuizAccuracyPercent = allQAcc,
                totalActivitiesCompleted = totalActivities,
                todayStudySeconds = todaySec,
                weeklyStudy = dailyList.take(7).reversed(),
                recentQuizzes = quizzes.take(10),
                strengthsAr = strengths,
                focusAreasAr = focus
            )
        }
    }

    /**
     * Zero-punishment progress recorder:
     * Never deducts stars or lowers mastery when a child makes mistakes.
     */
    suspend fun recordLearningActivity(
        itemId: String,
        itemType: String,
        level: Int,
        earnedStars: Int,
        traceAccuracy: Float = 0f,
        markMastered: Boolean = false
    ) {
        val now = System.currentTimeMillis()
        val existing = dao.getLessonProgressById(itemId)
        val updatedStars = maxOf(existing?.stars ?: 0, earnedStars.coerceIn(0, 3))
        val updatedAccuracy = maxOf(existing?.bestTraceAccuracy ?: 0f, traceAccuracy)
        val isMastered = (existing?.mastered == true) || markMastered || updatedStars >= 2 || updatedAccuracy >= 0.75f

        dao.upsertLessonProgress(
            LessonProgressEntity(
                itemId = itemId,
                itemType = itemType,
                level = level,
                stars = updatedStars,
                bestTraceAccuracy = updatedAccuracy,
                mastered = isMastered,
                attempts = (existing?.attempts ?: 0) + 1,
                lastPracticedAt = now
            )
        )
        incrementDailyActivity(completedDelta = 1)
        evaluateBadges(now)
    }

    suspend fun recordQuizAttempt(
        section: String,
        level: Int,
        correctCount: Int,
        totalCount: Int
    ) {
        val now = System.currentTimeMillis()
        dao.insertQuizAttempt(
            QuizAttemptEntity(
                section = section,
                level = level,
                correctCount = correctCount.coerceAtLeast(0),
                totalCount = totalCount.coerceAtLeast(1),
                timestamp = now
            )
        )
        // Reward effort (minimum 1 star for trying, up to 3 for high score)
        val stars = when {
            correctCount * 100 >= totalCount * 80 -> 3
            correctCount * 100 >= totalCount * 50 -> 2
            else -> 1
        }
        recordLearningActivity(
            itemId = "quiz_${section}_L${level}",
            itemType = section,
            level = level,
            earnedStars = stars,
            markMastered = correctCount * 100 >= totalCount * 75
        )
    }

    suspend fun addStudySeconds(deltaSeconds: Long) {
        if (deltaSeconds <= 0L) return
        val key = todayDateKey()
        val existing = dao.getDailyStudy(key)
        dao.upsertDailyStudy(
            DailyStudyEntity(
                dateKey = key,
                secondsSpent = (existing?.secondsSpent ?: 0L) + deltaSeconds,
                activitiesCompleted = existing?.activitiesCompleted ?: 0
            )
        )
    }

    private suspend fun incrementDailyActivity(completedDelta: Int) {
        val key = todayDateKey()
        val existing = dao.getDailyStudy(key)
        dao.upsertDailyStudy(
            DailyStudyEntity(
                dateKey = key,
                secondsSpent = existing?.secondsSpent ?: 0L,
                activitiesCompleted = (existing?.activitiesCompleted ?: 0) + completedDelta
            )
        )
    }

    private suspend fun evaluateBadges(now: Long) {
        val lessons = dao.getAllLessonProgressOnce()
        val totalStars = lessons.sumOf { it.stars }
        val masteredLetters = lessons.count { it.itemType == "LETTER" && it.mastered }
        val wordsLearned = lessons.count { it.itemType == "WORD" && it.stars > 0 }
        val existingIds = dao.getAllUnlockedRewardsOnce().map { it.rewardId }.toSet()

        for (badge in badgesCatalog) {
            if (badge.id in existingIds) continue
            val eligible = totalStars >= badge.requiredStars &&
                masteredLetters >= badge.requiredMasteredLetters &&
                wordsLearned >= badge.requiredWordsLearned
            if (eligible) {
                dao.upsertReward(
                    UnlockedRewardEntity(
                        rewardId = badge.id,
                        rewardType = "BADGE",
                        isEquipped = true,
                        unlockedAt = now
                    )
                )
            }
        }
    }

    suspend fun purchaseOrToggleRoomItem(item: RoomDecorItem): Boolean {
        val unlocked = dao.getAllUnlockedRewardsOnce()
        val existing = unlocked.firstOrNull { it.rewardId == item.id }
        if (existing != null) {
            dao.upsertReward(existing.copy(isEquipped = !existing.isEquipped))
            return true
        }
        val lessons = dao.getAllLessonProgressOnce()
        val totalStars = lessons.sumOf { it.stars }
        val spentIds = unlocked.filter { it.rewardType == "ROOM_ITEM" }.map { it.rewardId }.toSet()
        val spent = roomDecorCatalog.filter { it.id in spentIds }.sumOf { it.costStars }
        val available = (totalStars - spent).coerceAtLeast(0)
        if (available < item.costStars) return false

        dao.upsertReward(
            UnlockedRewardEntity(
                rewardId = item.id,
                rewardType = "ROOM_ITEM",
                isEquipped = true,
                unlockedAt = System.currentTimeMillis()
            )
        )
        return true
    }

    suspend fun resetAllProgress() {
        dao.clearLessonProgress()
        dao.clearQuizAttempts()
        dao.clearDailyStudy()
        dao.clearUnlockedRewards()
    }

    private fun todayDateKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }
}
