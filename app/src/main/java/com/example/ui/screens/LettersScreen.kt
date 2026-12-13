package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundCue
import com.example.data.curriculum.ArabicLettersCurriculum
import com.example.data.local.LessonProgressEntity
import com.example.model.ArabicLetterItem
import com.example.model.FurfurMood
import com.example.model.HarakaType
import com.example.model.LearningLevel
import com.example.model.LetterFormType
import com.example.ui.components.BustanIllustration
import com.example.ui.components.FurfurSpeechBanner
import com.example.ui.components.SmartTracingBoard
import com.example.ui.theme.ApricotOrange
import com.example.ui.theme.BustanTeal
import com.example.ui.theme.CoralBerry
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SoftOutline
import com.example.ui.theme.StarGold
import com.example.ui.theme.StorybookPurple

private enum class LettersSubMode { GRID, DETAIL, TRACE, QUIZ }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LettersScreen(
    activeLevel: LearningLevel,
    progressMap: Map<String, LessonProgressEntity>,
    autoSpeak: Boolean,
    onSpeak: (String, String?, Boolean) -> Unit,
    onPlayCue: (SoundCue) -> Unit,
    onRecordLesson: (String, String, Int, Float, Boolean) -> Unit,
    onRecordQuiz: (String, Int, Int) -> Unit,
    onBack: () -> Unit
) {
    val letters = ArabicLettersCurriculum.allLetters
    var subMode by remember { mutableStateOf(LettersSubMode.GRID) }
    var selectedLetter by remember { mutableStateOf(letters.first()) }
    var selectedHaraka by remember { mutableStateOf(HarakaType.FATHA) }
    var selectedForm by remember { mutableStateOf(LetterFormType.ISOLATED) }
    var furfurMood by remember { mutableStateOf(FurfurMood.EXPLAINING) }
    var furfurMsg by remember { mutableStateOf("اخْتَرْ أَيَّ حَرْفٍ لِنَسْمَعَ صَوْتَهُ وَنَتَعَلَّمَ كِتَابَتَهُ!") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (subMode) {
                            LettersSubMode.GRID -> "عَالَمُ الْحُرُوفِ الْعَرَبِيَّة"
                            LettersSubMode.DETAIL -> "حَرْفُ ${selectedLetter.nameAr}"
                            LettersSubMode.TRACE -> "تَتَبُّعُ وَكِتَابَةُ ${selectedLetter.letter}"
                            LettersSubMode.QUIZ -> "اخْتِبَارُ الْحُرُوف"
                        },
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (subMode != LettersSubMode.GRID) {
                            subMode = LettersSubMode.GRID
                        } else {
                            onBack()
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "العودة")
                    }
                },
                actions = {
                    if (subMode == LettersSubMode.GRID) {
                        IconButton(
                            onClick = {
                                onPlayCue(SoundCue.TAP)
                                subMode = LettersSubMode.QUIZ
                            },
                            modifier = Modifier.testTag("letters_quiz_button")
                        ) {
                            Icon(Icons.Default.Quiz, contentDescription = "اختبار الحروف", tint = StorybookPurple)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        when (subMode) {
            LettersSubMode.GRID -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FurfurSpeechBanner(
                        messageAr = furfurMsg,
                        mood = furfurMood,
                        onSpeakClick = { onSpeak(furfurMsg, null, false) }
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 96.dp),
                        contentPadding = PaddingValues(bottom = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(letters, key = { it.id }) { item ->
                            val prog = progressMap[item.id]
                            val stars = prog?.stars ?: 0
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = if (prog?.mastered == true) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .height(112.dp)
                                    .border(
                                        1.5.dp,
                                        if (prog?.mastered == true) MeadowGreen else SoftOutline,
                                        RoundedCornerShape(22.dp)
                                    )
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable {
                                        onPlayCue(SoundCue.TAP)
                                        selectedLetter = item
                                        selectedForm = LetterFormType.ISOLATED
                                        furfurMood = FurfurMood.HAPPY
                                        furfurMsg = "هَذَا حَرْفُ ${item.nameAr}، مِثْلُ كَلِمَةِ ${item.exampleWord}!"
                                        subMode = LettersSubMode.DETAIL
                                        if (autoSpeak) {
                                            onSpeak("${item.nameAr}، ${item.exampleWord}", item.audioKey, false)
                                        }
                                    }
                                    .testTag("letter_card_${item.id}")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = item.letter,
                                        fontSize = 36.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CoralBerry
                                    )
                                    Text(
                                        text = item.nameAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        repeat(3) { idx ->
                                            Icon(
                                                Icons.Default.Star,
                                                contentDescription = null,
                                                tint = if (idx < stars) StarGold else Color(0xFFE0E0E0),
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            LettersSubMode.DETAIL -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    FurfurSpeechBanner(
                        messageAr = furfurMsg,
                        mood = furfurMood,
                        onSpeakClick = { onSpeak(furfurMsg, null, false) }
                    )

                    // Big Letter + Example Illustration Card
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, SoftOutline, RoundedCornerShape(28.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                val displayed = if (activeLevel == LearningLevel.LEVEL_1) {
                                    selectedLetter.letter
                                } else {
                                    selectedLetter.withHaraka(selectedHaraka)
                                }
                                Text(
                                    text = displayed,
                                    fontSize = 78.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CoralBerry
                                )
                                Text(
                                    text = "${selectedLetter.nameAr} • ${selectedLetter.exampleWord}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            BustanIllustration(
                                kind = selectedLetter.exampleIllustration,
                                contentDescription = selectedLetter.exampleWord,
                                modifier = Modifier.size(120.dp)
                            )
                        }
                    }

                    // Normal vs Slow Human/Fallback Speech Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val text = "${selectedLetter.withHaraka(selectedHaraka)}، ${selectedLetter.nameAr}، ${selectedLetter.exampleWord}"
                                onSpeak(text, "${selectedLetter.audioKey}_${selectedHaraka.name.lowercase()}", false)
                                onRecordLesson(selectedLetter.id, "LETTER", 1, 0f, false)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("letter_speak_normal"),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BustanTeal)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("نُطْقٌ عَادِي")
                        }

                        OutlinedButton(
                            onClick = {
                                val text = "${selectedLetter.nameAr}... ${selectedLetter.withHaraka(selectedHaraka)}... ${selectedLetter.exampleWord}"
                                onSpeak(text, "${selectedLetter.audioKey}_${selectedHaraka.name.lowercase()}", true)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("letter_speak_slow"),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Icon(Icons.Default.SlowMotionVideo, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("نُطْقٌ بَطِيء")
                        }
                    }

                    // Four Harakat selector (Level 2+ or always accessible for exploration)
                    Text(
                        text = "الحركات الأربع (التشكيل):",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HarakaType.entries.forEach { haraka ->
                            FilterChip(
                                selected = selectedHaraka == haraka,
                                onClick = {
                                    onPlayCue(SoundCue.TAP)
                                    selectedHaraka = haraka
                                    val spoken = selectedLetter.withHaraka(haraka)
                                    furfurMood = FurfurMood.EXPLAINING
                                    furfurMsg = "${haraka.titleAr}: ${haraka.descriptionAr}"
                                    onSpeak(spoken, "${selectedLetter.audioKey}_${haraka.name.lowercase()}", false)
                                },
                                label = {
                                    Text("${selectedLetter.withHaraka(haraka)} ${haraka.titleAr}")
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Positional Forms (Isolated, Initial, Medial, Final)
                    Text(
                        text = "أشكال الحرف في الكلمة:",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LetterFormType.entries.forEach { form ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (selectedForm == form) Color(0xFFFFF3DF) else MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .weight(1f)
                                    .border(
                                        1.5.dp,
                                        if (selectedForm == form) ApricotOrange else SoftOutline,
                                        RoundedCornerShape(18.dp)
                                    )
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable {
                                        onPlayCue(SoundCue.TAP)
                                        selectedForm = form
                                    }
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = selectedLetter.formText(form),
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BustanTeal
                                    )
                                    Text(
                                        text = form.titleAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    // Trace Button
                    Button(
                        onClick = {
                            onPlayCue(SoundCue.TAP)
                            furfurMood = FurfurMood.ENCOURAGING
                            furfurMsg = "شَاهِدْ طَرِيقَةَ الْكِتَابَةِ أَوَّلاً، ثُمَّ تَتَبَّعِ الْخَطَّ مِنَ النُّقْطَةِ الْخَضْرَاء!"
                            subMode = LettersSubMode.TRACE
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .testTag("open_trace_letter_button"),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ApricotOrange)
                    ) {
                        Icon(Icons.Default.Create, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("اكْتُبْ وَتَتَبَّعِ الْحَرْفَ (${selectedLetter.formText(selectedForm)})", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            LettersSubMode.TRACE -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FurfurSpeechBanner(
                        messageAr = furfurMsg,
                        mood = furfurMood,
                        onSpeakClick = { onSpeak(furfurMsg, null, false) }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(LetterFormType.ISOLATED, LetterFormType.INITIAL).forEach { f ->
                            FilterChip(
                                selected = selectedForm == f,
                                onClick = { selectedForm = f },
                                label = { Text("${f.titleAr}: ${selectedLetter.formText(f)}") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    val strokes = if (selectedForm == LetterFormType.INITIAL) {
                        selectedLetter.initialFormStrokes
                    } else {
                        selectedLetter.strokes
                    }

                    SmartTracingBoard(
                        titleAr = "${selectedLetter.id}_${selectedForm.name}",
                        strokes = strokes,
                        onEvaluated = { res ->
                            furfurMsg = res.feedbackAr
                            if (res.earnedStars > 0) {
                                furfurMood = FurfurMood.CELEBRATING
                                onPlayCue(SoundCue.TRACE_COMPLETE)
                                onRecordLesson(
                                    selectedLetter.id,
                                    "LETTER",
                                    res.earnedStars,
                                    res.accuracy,
                                    res.earnedStars >= 2
                                )
                                onSpeak("أحسنت يا بطل! كتابة جميلة!", "furfur_great", false)
                            } else {
                                furfurMood = FurfurMood.ENCOURAGING
                                onPlayCue(SoundCue.GENTLE_NUDGE)
                                onSpeak(res.feedbackAr, "furfur_try_again", false)
                            }
                        }
                    )
                }
            }

            LettersSubMode.QUIZ -> {
                LettersQuizView(
                    letters = letters,
                    onSpeak = onSpeak,
                    onPlayCue = onPlayCue,
                    onFinished = { correct, total ->
                        onRecordQuiz("LETTERS", correct, total)
                        subMode = LettersSubMode.GRID
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )
            }
        }
    }
}

@Composable
private fun LettersQuizView(
    letters: List<ArabicLetterItem>,
    onSpeak: (String, String?, Boolean) -> Unit,
    onPlayCue: (SoundCue) -> Unit,
    onFinished: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val questions = remember(letters) { letters.shuffled().take(5) }
    var index by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var mood by remember { mutableStateOf(FurfurMood.THINKING) }
    var promptMsg by remember { mutableStateOf("اسْمَعِ الصَّوْتَ ثُمَّ اخْتَرِ الْحَرْفَ الصَّحِيحَ!") }

    if (index >= questions.size) {
        Column(
            modifier = modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            FurfurSpeechBanner(
                messageAr = "رَائِعٌ يَا بَطَل! أَجَبْتَ عَنْ $correctCount مِنْ ${questions.size} أَسْئِلَةٍ بِشَجَاعَةٍ!",
                mood = FurfurMood.CELEBRATING
            )
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = { onFinished(correctCount, questions.size) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text("حِفْظُ النَّجْمَاتِ وَالْعَوْدَةُ", style = MaterialTheme.typography.titleMedium)
            }
        }
        return
    }

    val target = questions[index]
    val options = remember(index) {
        (listOf(target) + letters.filter { it.id != target.id }.shuffled().take(3)).shuffled()
    }

    LaunchedEffect(index) {
        onSpeak("أين حرف ${target.nameAr}؟", target.audioKey, false)
    }

    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        FurfurSpeechBanner(
            messageAr = promptMsg,
            mood = mood,
            onSpeakClick = { onSpeak("أين حرف ${target.nameAr}؟", target.audioKey, false) }
        )

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onSpeak("أين حرف ${target.nameAr}؟", target.audioKey, false) }
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = BustanTeal)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "اضْغَطْ لِسَمَاعِ الْحَرْفِ (${index + 1}/${questions.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(options, key = { it.id }) { opt ->
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .height(140.dp)
                        .border(2.dp, SoftOutline, RoundedCornerShape(24.dp))
                        .clip(RoundedCornerShape(24.dp))
                        .clickable {
                            if (opt.id == target.id) {
                                correctCount++
                                mood = FurfurMood.CELEBRATING
                                promptMsg = "مُمْتَاز! هَذَا هُوَ حَرْفُ ${target.nameAr}."
                                onPlayCue(SoundCue.SUCCESS)
                                index++
                            } else {
                                mood = FurfurMood.ENCOURAGING
                                promptMsg = "حَاوِلْ مَرَّةً أُخْرَى يَا بَطَل! لَا تَقْلَقْ."
                                onPlayCue(SoundCue.GENTLE_NUDGE)
                            }
                        }
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(opt.letter, fontSize = 52.sp, fontWeight = FontWeight.Bold, color = CoralBerry)
                        Text(opt.nameAr, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
