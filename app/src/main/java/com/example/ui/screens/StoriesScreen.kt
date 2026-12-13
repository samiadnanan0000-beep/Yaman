package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.SoundCue
import com.example.data.curriculum.ArabicExtendedCurriculum
import com.example.model.FurfurMood
import com.example.model.LearningLevel
import com.example.model.StoryItem
import com.example.ui.components.BustanIllustration
import com.example.ui.components.FurfurSpeechBanner
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SoftOutline
import com.example.ui.theme.StorybookPurple
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StoriesScreen(
    activeLevel: LearningLevel,
    onSpeak: (String, String?, Boolean) -> Unit,
    onStopSpeech: () -> Unit,
    onPlayCue: (SoundCue) -> Unit,
    onRecordLesson: (String, String, Int, Float, Boolean) -> Unit,
    onRecordQuiz: (String, Int, Int) -> Unit,
    onBack: () -> Unit
) {
    val stories = remember(activeLevel) {
        val sorted = ArabicExtendedCurriculum.stories.sortedBy {
            if (it.minLevel == activeLevel) 0 else it.minLevel.levelNumber
        }
        sorted
    }
    var selectedStory by remember { mutableStateOf<StoryItem?>(null) }

    DisposableEffect(Unit) {
        onDispose { onStopSpeech() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = selectedStory?.titleAr ?: "حِكَايَاتُ فَرْفُور التَّفَاعُلِيَّة",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        onStopSpeech()
                        if (selectedStory != null) selectedStory = null else onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "العودة")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        val activeStory = selectedStory
        if (activeStory == null) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize().padding(padding)
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(RoundedCornerShape(26.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_stories_banner),
                            contentDescription = "حكايات فرفور",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                item {
                    FurfurSpeechBanner(
                        messageAr = "اخْتَرْ حِكَايَةً جَمِيلَةً لِنَقْرَأَهَا مَعاً مَعَ تَظْلِيلِ الْكَلِمَاتِ وَأَسْئِلَةِ الْفَهْمِ!",
                        mood = FurfurMood.HAPPY,
                        onSpeakClick = { onSpeak("اختر حكاية جميلة لنقرأها معاً!", null, false) }
                    )
                }
                items(stories, key = { it.id }) { story ->
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, SoftOutline, RoundedCornerShape(24.dp))
                            .clip(RoundedCornerShape(24.dp))
                            .clickable {
                                onPlayCue(SoundCue.TAP)
                                selectedStory = story
                            }
                            .testTag("story_card_${story.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            BustanIllustration(
                                kind = story.coverIllustration,
                                contentDescription = story.titleAr,
                                modifier = Modifier.size(84.dp)
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(story.titleAr, style = MaterialTheme.typography.titleLarge, color = StorybookPurple)
                                Text(
                                    text = "${story.minLevel.titleAr} • ${story.scenes.size} مشاهد",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        } else {
            StoryReaderView(
                story = activeStory,
                onSpeak = onSpeak,
                onStopSpeech = onStopSpeech,
                onPlayCue = onPlayCue,
                onCompleted = { correct, total ->
                    onRecordLesson(activeStory.id, "STORY", 3, 1f, true)
                    onRecordQuiz("STORY", correct, total)
                    selectedStory = null
                },
                modifier = Modifier.fillMaxSize().padding(padding)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StoryReaderView(
    story: StoryItem,
    onSpeak: (String, String?, Boolean) -> Unit,
    onStopSpeech: () -> Unit,
    onPlayCue: (SoundCue) -> Unit,
    onCompleted: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var sceneIdx by remember(story.id) { mutableIntStateOf(0) }
    var isPlaying by remember(story.id) { mutableStateOf(true) }
    var highlightedWordIdx by remember(story.id, sceneIdx) { mutableIntStateOf(-1) }
    var inQuestions by remember(story.id) { mutableStateOf(false) }
    var qIdx by remember(story.id) { mutableIntStateOf(0) }
    var qCorrect by remember(story.id) { mutableIntStateOf(0) }
    var furfurMood by remember { mutableStateOf(FurfurMood.EXPLAINING) }
    var furfurMsg by remember { mutableStateOf("اسْتَمِعْ إِلَى الْقِصَّةِ وَتَابِعِ الْكَلِمَاتِ الْمُضِيئَةَ!") }

    if (!inQuestions) {
        val scene = story.scenes[sceneIdx]

        LaunchedEffect(sceneIdx, isPlaying) {
            if (isPlaying) {
                onSpeak(scene.words.joinToString(" "), scene.audioKey, false)
                for (i in scene.words.indices) {
                    if (!isPlaying) break
                    highlightedWordIdx = i
                    delay(620L)
                }
                highlightedWordIdx = -1
            } else {
                onStopSpeech()
            }
        }

        Column(
            modifier = modifier
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            FurfurSpeechBanner(messageAr = furfurMsg, mood = furfurMood)

            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, SoftOutline, RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "الْمَشْهَدُ ${scene.sceneNumber} مِنْ ${story.scenes.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = StorybookPurple
                    )
                    BustanIllustration(
                        kind = scene.illustration,
                        contentDescription = null,
                        modifier = Modifier.fillMaxWidth().height(175.dp)
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        scene.words.forEachIndexed { wIdx, word ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (highlightedWordIdx == wIdx) Color(0xFFFFF3C4) else Color.Transparent)
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = word,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (highlightedWordIdx == wIdx) StorybookPurple else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { isPlaying = !isPlaying },
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text(if (isPlaying) "إِيقَاف" else "تَشْغِيل")
                }
                OutlinedButton(
                    onClick = {
                        isPlaying = false
                        highlightedWordIdx = -1
                        isPlaying = true
                    },
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Replay, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("إِعَادَة")
                }
            }

            Button(
                onClick = {
                    onPlayCue(SoundCue.TAP)
                    onStopSpeech()
                    if (sceneIdx < story.scenes.lastIndex) {
                        sceneIdx++
                    } else {
                        inQuestions = true
                        furfurMood = FurfurMood.THINKING
                        furfurMsg = "أَحْسَنْتَ! الْآنَ هَيَّا نُجِبْ عَنْ أَسْئِلَةِ الْقِصَّةِ!"
                    }
                },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = StorybookPurple)
            ) {
                Text(if (sceneIdx < story.scenes.lastIndex) "الْمَشْهَدُ التَّالِي" else "أَسْئِلَةُ الْقِصَّة")
            }
        }
    } else {
        if (qIdx >= story.comprehensionQuestions.size) {
            Column(
                modifier = modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                FurfurSpeechBanner(
                    messageAr = "بَطَلُ الْحِكَايَات! أَجَبْتَ عَنْ $qCorrect مِنْ ${story.comprehensionQuestions.size} أَسْئِلَةٍ!",
                    mood = FurfurMood.CELEBRATING
                )
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = { onCompleted(qCorrect, story.comprehensionQuestions.size) },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MeadowGreen)
                ) {
                    Text("حِفْظُ النَّجْمَاتِ وَالْعَوْدَةُ")
                }
            }
        } else {
            val q = story.comprehensionQuestions[qIdx]
            LaunchedEffect(qIdx) {
                onSpeak(q.questionAr, null, false)
            }
            Column(
                modifier = modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                FurfurSpeechBanner(messageAr = furfurMsg, mood = furfurMood)
                Text(q.questionAr, style = MaterialTheme.typography.headlineMedium, color = StorybookPurple)
                q.options.forEachIndexed { oIdx, opt ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, SoftOutline, RoundedCornerShape(18.dp))
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                if (oIdx == q.correctIndex) {
                                    qCorrect++
                                    onPlayCue(SoundCue.STAR_EARNED)
                                    furfurMood = FurfurMood.CELEBRATING
                                    furfurMsg = "مُمْتَاز! إِجَابَةٌ صَحِيحَةٌ."
                                    qIdx++
                                } else {
                                    onPlayCue(SoundCue.GENTLE_NUDGE)
                                    furfurMood = FurfurMood.ENCOURAGING
                                    furfurMsg = "حَاوِلْ مَرَّةً أُخْرَى يَا ذَكِيّ!"
                                }
                            }
                    ) {
                        Text(opt, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp))
                    }
                }
            }
        }
    }
}
