package com.example.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val itemId: String,
    val itemType: String, // LETTER, NUMBER, WORD, READING, STORY, BRAIN
    val level: Int,
    val stars: Int,
    val bestTraceAccuracy: Float,
    val mastered: Boolean,
    val attempts: Int,
    val lastPracticedAt: Long
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val section: String, // LETTERS, NUMBERS, MATH, READING, WORDS, STORY, BRAIN
    val level: Int,
    val correctCount: Int,
    val totalCount: Int,
    val timestamp: Long
)

@Entity(tableName = "daily_study")
data class DailyStudyEntity(
    @PrimaryKey val dateKey: String, // yyyy-MM-dd
    val secondsSpent: Long,
    val activitiesCompleted: Int
)

@Entity(tableName = "unlocked_rewards")
data class UnlockedRewardEntity(
    @PrimaryKey val rewardId: String,
    val rewardType: String, // BADGE, STICKER, ROOM_ITEM
    val isEquipped: Boolean,
    val unlockedAt: Long
)

@Dao
interface BustanDao {
    @Query("SELECT * FROM lesson_progress ORDER BY lastPracticedAt DESC")
    fun observeAllLessonProgress(): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress")
    suspend fun getAllLessonProgressOnce(): List<LessonProgressEntity>

    @Query("SELECT * FROM lesson_progress WHERE itemId = :itemId LIMIT 1")
    suspend fun getLessonProgressById(itemId: String): LessonProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLessonProgress(entity: LessonProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllLessonProgress(entities: List<LessonProgressEntity>)

    @Query("SELECT * FROM quiz_attempts ORDER BY timestamp DESC")
    fun observeAllQuizAttempts(): Flow<List<QuizAttemptEntity>>

    @Query("SELECT * FROM quiz_attempts ORDER BY timestamp DESC")
    suspend fun getAllQuizAttemptsOnce(): List<QuizAttemptEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizAttempt(entity: QuizAttemptEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllQuizAttempts(entities: List<QuizAttemptEntity>)

    @Query("SELECT * FROM daily_study ORDER BY dateKey DESC")
    fun observeDailyStudy(): Flow<List<DailyStudyEntity>>

    @Query("SELECT * FROM daily_study WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getDailyStudy(dateKey: String): DailyStudyEntity?

    @Query("SELECT * FROM daily_study ORDER BY dateKey DESC")
    suspend fun getAllDailyStudyOnce(): List<DailyStudyEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyStudy(entity: DailyStudyEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllDailyStudy(entities: List<DailyStudyEntity>)

    @Query("SELECT * FROM unlocked_rewards ORDER BY unlockedAt DESC")
    fun observeUnlockedRewards(): Flow<List<UnlockedRewardEntity>>

    @Query("SELECT * FROM unlocked_rewards")
    suspend fun getAllUnlockedRewardsOnce(): List<UnlockedRewardEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReward(entity: UnlockedRewardEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllRewards(entities: List<UnlockedRewardEntity>)

    @Query("DELETE FROM lesson_progress")
    suspend fun clearLessonProgress()

    @Query("DELETE FROM quiz_attempts")
    suspend fun clearQuizAttempts()

    @Query("DELETE FROM daily_study")
    suspend fun clearDailyStudy()

    @Query("DELETE FROM unlocked_rewards")
    suspend fun clearUnlockedRewards()
}

@Database(
    entities = [
        LessonProgressEntity::class,
        QuizAttemptEntity::class,
        DailyStudyEntity::class,
        UnlockedRewardEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BustanDatabase : RoomDatabase() {
    abstract fun bustanDao(): BustanDao
}
