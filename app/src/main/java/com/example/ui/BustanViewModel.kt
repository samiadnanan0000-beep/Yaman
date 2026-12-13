package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.audio.ArabicVoiceStatus
import com.example.audio.OfflineAudioCoordinator
import com.example.audio.SoundCue
import com.example.data.curriculum.ArabicExtendedCurriculum
import com.example.data.curriculum.ArabicLettersCurriculum
import com.example.data.local.AppSettings
import com.example.data.local.BustanDatabase
import com.example.data.local.LessonProgressEntity
import com.example.data.local.SettingsRepository
import com.example.data.local.UnlockedRewardEntity
import com.example.data.repository.BackupManager
import com.example.data.repository.BackupPreview
import com.example.data.repository.BackupValidationResult
import com.example.data.repository.ParentAnalyticsReport
import com.example.data.repository.ProgressRepository
import com.example.model.LearningLevel
import com.example.model.RoomDecorItem
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BustanViewModel(application: Application) : AndroidViewModel(application) {

    private val database: BustanDatabase = Room.databaseBuilder(
        application,
        BustanDatabase::class.java,
        "bustan_learning_db"
    ).build()

    private val settingsRepo = SettingsRepository(application)
    val audio = OfflineAudioCoordinator(application)

    private val repository = ProgressRepository(
        dao = database.bustanDao(),
        settingsRepo = settingsRepo,
        roomDecorCatalog = ArabicExtendedCurriculum.roomDecorCatalog,
        badgesCatalog = ArabicExtendedCurriculum.badgesCatalog
    )

    val backupManager = BackupManager(database.bustanDao(), settingsRepo)

    val settings: StateFlow<AppSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    val activeLevel: StateFlow<LearningLevel> = settings
        .map { LearningLevel.fromNumber(it.activeLevel) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, LearningLevel.LEVEL_1)

    val lessonProgressMap: StateFlow<Map<String, LessonProgressEntity>> = repository.lessonProgressFlow
        .map { list -> list.associateBy { it.itemId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val totalStars: StateFlow<Int> = repository.totalStarsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val availableStars: StateFlow<Int> = repository.availableStarsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val unlockedRewards: StateFlow<List<UnlockedRewardEntity>> = repository.unlockedRewardsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val parentReport: StateFlow<ParentAnalyticsReport> = repository
        .observeParentReport(ArabicLettersCurriculum.allLetters.map { it.id })
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            ParentAnalyticsReport(
                totalStars = 0,
                availableStars = 0,
                masteredLettersCount = 0,
                totalLettersCount = ArabicLettersCurriculum.allLetters.size,
                unmasteredLetterIds = ArabicLettersCurriculum.allLetters.map { it.id },
                learnedWordsCount = 0,
                readingActivitiesCount = 0,
                mathActivitiesCount = 0,
                mathAccuracyPercent = 0,
                overallQuizAccuracyPercent = 0,
                totalActivitiesCompleted = 0,
                todayStudySeconds = 0L,
                weeklyStudy = emptyList(),
                recentQuizzes = emptyList(),
                strengthsAr = emptyList(),
                focusAreasAr = emptyList()
            )
        )

    val ttsStatus: StateFlow<ArabicVoiceStatus> = audio.ttsStatus

    init {
        settings.onEach { s ->
            audio.speechEnabled = s.speechEnabled
            audio.soundEffects.enabled = s.soundEffectsEnabled
            audio.userSpeechSpeed = s.speechSpeed
        }.launchIn(viewModelScope)
    }

    fun speak(textAr: String, audioKey: String? = null, slow: Boolean = false, onComplete: (() -> Unit)? = null) {
        audio.speak(textAr, audioKey, slow, onComplete)
    }

    fun playCue(cue: SoundCue) {
        audio.playCue(cue)
    }

    fun stopSpeech() {
        audio.stopSpeech()
    }

    fun recheckVoice() {
        audio.recheckArabicVoice()
    }

    fun recordLessonActivity(
        itemId: String,
        itemType: String,
        earnedStars: Int,
        traceAccuracy: Float = 0f,
        markMastered: Boolean = false
    ) {
        viewModelScope.launch {
            repository.recordLearningActivity(
                itemId = itemId,
                itemType = itemType,
                level = activeLevel.value.levelNumber,
                earnedStars = earnedStars,
                traceAccuracy = traceAccuracy,
                markMastered = markMastered
            )
        }
    }

    fun recordQuizAttempt(section: String, correctCount: Int, totalCount: Int) {
        viewModelScope.launch {
            repository.recordQuizAttempt(
                section = section,
                level = activeLevel.value.levelNumber,
                correctCount = correctCount,
                totalCount = totalCount
            )
        }
    }

    fun addStudySeconds(seconds: Long) {
        viewModelScope.launch {
            repository.addStudySeconds(seconds)
        }
    }

    fun purchaseOrToggleRoomItem(item: RoomDecorItem, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val ok = repository.purchaseOrToggleRoomItem(item)
            if (ok) audio.playCue(SoundCue.STAR_EARNED) else audio.playCue(SoundCue.GENTLE_NUDGE)
            onResult(ok)
        }
    }

    fun setActiveLevel(level: Int) {
        viewModelScope.launch { settingsRepo.setActiveLevel(level) }
    }

    fun setDailyGoalMinutes(minutes: Int) {
        viewModelScope.launch { settingsRepo.setDailyGoalMinutes(minutes) }
    }

    fun setSpeechEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setSpeechEnabled(enabled) }
    }

    fun setSoundEffectsEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setSoundEffectsEnabled(enabled) }
    }

    fun setAutoSpeakEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setAutoSpeakEnabled(enabled) }
    }

    fun setSpeechSpeed(speed: Float) {
        viewModelScope.launch { settingsRepo.setSpeechSpeed(speed) }
    }

    fun setUseArabicIndicDigits(useIndic: Boolean) {
        viewModelScope.launch { settingsRepo.setUseArabicIndicDigits(useIndic) }
    }

    fun resetAllProgress() {
        viewModelScope.launch { repository.resetAllProgress() }
    }

    suspend fun exportBackupJson(): String = backupManager.exportJson()

    fun validateBackup(json: String): BackupValidationResult = backupManager.validateBackupJson(json)

    fun restoreBackup(preview: BackupPreview, onDone: () -> Unit) {
        viewModelScope.launch {
            backupManager.restoreVerifiedBackup(preview.payload)
            onDone()
        }
    }

    override fun onCleared() {
        super.onCleared()
        audio.release()
    }
}
