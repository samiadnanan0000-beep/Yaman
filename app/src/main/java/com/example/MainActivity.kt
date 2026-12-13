package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.BustanViewModel
import com.example.ui.screens.BrainGamesScreen
import com.example.ui.screens.FurfurRoomScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LettersScreen
import com.example.ui.screens.NumbersAndMathScreen
import com.example.ui.screens.ParentsPortalScreen
import com.example.ui.screens.ReadingScreen
import com.example.ui.screens.StoriesScreen
import com.example.ui.screens.WorldOfWordsScreen
import com.example.ui.theme.BustanTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BustanTheme {
                BustanAppRoot()
            }
        }
    }
}

@Composable
fun BustanAppRoot(viewModel: BustanViewModel = viewModel()) {
    val navController = rememberNavController()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val activeLevel by viewModel.activeLevel.collectAsStateWithLifecycle()
    val progressMap by viewModel.lessonProgressMap.collectAsStateWithLifecycle()
    val totalStars by viewModel.totalStars.collectAsStateWithLifecycle()
    val availableStars by viewModel.availableStars.collectAsStateWithLifecycle()
    val unlockedRewards by viewModel.unlockedRewards.collectAsStateWithLifecycle()
    val report by viewModel.parentReport.collectAsStateWithLifecycle()
    val ttsStatus by viewModel.ttsStatus.collectAsStateWithLifecycle()

    // Track real active study time every 10 seconds while app is resumed
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        while (true) {
            delay(10_000L)
            if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                viewModel.addStudySeconds(10L)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        NavHost(navController = navController, startDestination = "home") {
            composable("home") {
                HomeScreen(
                    activeLevel = activeLevel,
                    totalStars = totalStars,
                    availableStars = availableStars,
                    useArabicIndic = settings.useArabicIndicDigits,
                    autoSpeak = settings.autoSpeakEnabled,
                    onSpeak = { text, key -> viewModel.speak(text, key, false) },
                    onPlayCue = viewModel::playCue,
                    onNavigate = { route -> navController.navigate(route) }
                )
            }
            composable("letters") {
                LettersScreen(
                    activeLevel = activeLevel,
                    progressMap = progressMap,
                    autoSpeak = settings.autoSpeakEnabled,
                    onSpeak = { text, key, slow -> viewModel.speak(text, key, slow) },
                    onPlayCue = viewModel::playCue,
                    onRecordLesson = viewModel::recordLessonActivity,
                    onRecordQuiz = viewModel::recordQuizAttempt,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("reading") {
                ReadingScreen(
                    activeLevel = activeLevel,
                    onSpeak = { text, key, slow -> viewModel.speak(text, key, slow) },
                    onPlayCue = viewModel::playCue,
                    onRecordLesson = viewModel::recordLessonActivity,
                    onRecordQuiz = viewModel::recordQuizAttempt,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("words") {
                WorldOfWordsScreen(
                    onSpeak = { text, key, slow -> viewModel.speak(text, key, slow) },
                    onPlayCue = viewModel::playCue,
                    onRecordLesson = viewModel::recordLessonActivity,
                    onRecordQuiz = viewModel::recordQuizAttempt,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("math") {
                NumbersAndMathScreen(
                    activeLevel = activeLevel,
                    useArabicIndic = settings.useArabicIndicDigits,
                    onSpeak = { text, key, slow -> viewModel.speak(text, key, slow) },
                    onPlayCue = viewModel::playCue,
                    onRecordLesson = viewModel::recordLessonActivity,
                    onRecordQuiz = viewModel::recordQuizAttempt,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("stories") {
                StoriesScreen(
                    activeLevel = activeLevel,
                    onSpeak = { text, key, slow -> viewModel.speak(text, key, slow) },
                    onStopSpeech = viewModel::stopSpeech,
                    onPlayCue = viewModel::playCue,
                    onRecordLesson = viewModel::recordLessonActivity,
                    onRecordQuiz = viewModel::recordQuizAttempt,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("brain") {
                BrainGamesScreen(
                    activeLevel = activeLevel,
                    onSpeak = { text, key, slow -> viewModel.speak(text, key, slow) },
                    onPlayCue = viewModel::playCue,
                    onRecordLesson = viewModel::recordLessonActivity,
                    onRecordQuiz = viewModel::recordQuizAttempt,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("room") {
                FurfurRoomScreen(
                    totalStars = totalStars,
                    availableStars = availableStars,
                    useArabicIndic = settings.useArabicIndicDigits,
                    unlockedRewards = unlockedRewards,
                    onPurchaseOrToggle = viewModel::purchaseOrToggleRoomItem,
                    onSpeak = { text, key, slow -> viewModel.speak(text, key, slow) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable("parents") {
                ParentsPortalScreen(
                    settings = settings,
                    report = report,
                    ttsStatus = ttsStatus,
                    onSetActiveLevel = viewModel::setActiveLevel,
                    onSetDailyGoalMinutes = viewModel::setDailyGoalMinutes,
                    onSetSpeechEnabled = viewModel::setSpeechEnabled,
                    onSetSoundEffectsEnabled = viewModel::setSoundEffectsEnabled,
                    onSetAutoSpeakEnabled = viewModel::setAutoSpeakEnabled,
                    onSetSpeechSpeed = viewModel::setSpeechSpeed,
                    onSetUseArabicIndic = viewModel::setUseArabicIndicDigits,
                    onRecheckVoice = viewModel::recheckVoice,
                    onExportBackupJson = viewModel::exportBackupJson,
                    onValidateBackupJson = viewModel::validateBackup,
                    onRestoreBackup = viewModel::restoreBackup,
                    onResetProgress = viewModel::resetAllProgress,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
