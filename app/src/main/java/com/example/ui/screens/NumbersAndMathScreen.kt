package com.example.ui.screens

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Create
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundCue
import com.example.data.curriculum.ArabicExtendedCurriculum
import com.example.data.curriculum.ArabicLettersCurriculum
import com.example.model.FurfurMood
import com.example.model.LearningLevel
import com.example.model.MathOperation
import com.example.ui.components.BustanIllustration
import com.example.ui.components.FurfurSpeechBanner
import com.example.ui.components.SmartTracingBoard
import com.example.ui.theme.ApricotOrange
import com.example.ui.theme.BustanTeal
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SoftOutline

private enum class MathTab(val titleAr: String) {
    NUMBERS("الْأَرْقَامُ وَالْعَدّ"),
    TRACE_NUMBERS("كِتَابَةُ الْأَرْقَام"),
    MATH_ADVENTURE("مُغَامَرَةُ الْحِسَاب")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NumbersAndMathScreen(
    activeLevel: LearningLevel,
    useArabicIndic: Boolean,
    onSpeak: (String, String?, Boolean) -> Unit,
    onPlayCue: (SoundCue) -> Unit,
    onRecordLesson: (String, String, Int, Float, Boolean) -> Unit,
    onRecordQuiz: (String, Int, Int) -> Unit,
    onBack: () -> Unit
) {
    var activeTab by remember(activeLevel) {
        mutableStateOf(
            if (activeLevel.levelNumber >= 3) MathTab.MATH_ADVENTURE else MathTab.NUMBERS
        )
    }
    val maxNumber = if (activeLevel == LearningLevel.LEVEL_1) 10 else 20
    val numbers = remember(maxNumber) { ArabicLettersCurriculum.allNumbers.filter { it.value <= maxNumber } }
    var selectedNumber by remember { mutableStateOf(numbers[1]) }
    val countedIndices = remember(selectedNumber) { mutableStateListOf<Int>() }
    var furfurMood by remember { mutableStateOf(FurfurMood.EXPLAINING) }
    var furfurMsg by remember { mutableStateOf("اضْغَطْ عَلَى الْأَرْقَامِ وَعُدَّ الْعَنَاصِرَ بِنَفْسِكَ!") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("الْأَرْقَامُ وَالْحِسَاب", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "العودة")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MathTab.entries.forEach { tab ->
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = {
                            onPlayCue(SoundCue.TAP)
                            activeTab = tab
                        },
                        label = { Text(tab.titleAr, maxLines = 1) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            when (activeTab) {
                MathTab.NUMBERS -> {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Selected Number interactive counting card
                        Surface(
                            shape = RoundedCornerShape(26.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.5.dp, SoftOutline, RoundedCornerShape(26.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Text(
                                        text = ArabicLettersCurriculum.formatNumber(selectedNumber.value, useArabicIndic),
                                        fontSize = 62.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ApricotOrange
                                    )
                                    Column {
                                        Text(
                                            text = selectedNumber.spellingAr,
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = BustanTeal
                                        )
                                        Text(
                                            text = if (selectedNumber.value == 0) "لَا يُوجَدُ عَنَاصِر" else "الْمِسْ كُلَّ عُنْصُرٍ لِتَعُدَّهُ (${countedIndices.size}/${selectedNumber.value})",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }

                                if (selectedNumber.value > 0) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        repeat(selectedNumber.value) { idx ->
                                            val isCounted = idx in countedIndices
                                            Box(
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(if (isCounted) Color(0xFFE8F5E9) else Color(0xFFFFF8E8))
                                                    .border(
                                                        1.5.dp,
                                                        if (isCounted) MeadowGreen else SoftOutline,
                                                        RoundedCornerShape(14.dp)
                                                    )
                                                    .clickable {
                                                        if (!isCounted) countedIndices.add(idx)
                                                        onPlayCue(SoundCue.TAP)
                                                        val currentNum = countedIndices.size.coerceAtLeast(1)
                                                        onSpeak(ArabicLettersCurriculum.allNumbers[currentNum].spellingAr, "num_$currentNum", false)
                                                        if (countedIndices.size == selectedNumber.value) {
                                                            furfurMood = FurfurMood.CELEBRATING
                                                            furfurMsg = "أَحْسَنْتَ! عَدَدْتَ ${selectedNumber.spellingAr} بِنَجَاحٍ!"
                                                            onPlayCue(SoundCue.STAR_EARNED)
                                                            onRecordLesson("num_${selectedNumber.value}", "NUMBER", 2, 0f, true)
                                                        }
                                                    }
                                            ) {
                                                BustanIllustration(
                                                    kind = selectedNumber.illustration,
                                                    contentDescription = null,
                                                    modifier = Modifier.fillMaxSize().padding(4.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = { onSpeak(selectedNumber.spellingAr, selectedNumber.audioKey, false) },
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("اسْمَعِ الرَّقْمَ")
                                    }
                                    Button(
                                        onClick = { activeTab = MathTab.TRACE_NUMBERS },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = ApricotOrange)
                                    ) {
                                        Icon(Icons.Default.Create, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("اكْتُبِ الرَّقْمَ")
                                    }
                                }
                            }
                        }

                        // Numbers grid
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            numbers.forEach { n ->
                                val selected = n.value == selectedNumber.value
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) ApricotOrange else MaterialTheme.colorScheme.surface,
                                    modifier = Modifier
                                        .size(62.dp)
                                        .border(1.5.dp, if (selected) ApricotOrange else SoftOutline, RoundedCornerShape(16.dp))
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            selectedNumber = n
                                            countedIndices.clear()
                                            onPlayCue(SoundCue.TAP)
                                            onSpeak(n.spellingAr, n.audioKey, false)
                                            onRecordLesson("num_${n.value}", "NUMBER", 1, 0f, false)
                                        }
                                        .testTag("number_btn_${n.value}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = ArabicLettersCurriculum.formatNumber(n.value, useArabicIndic),
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                MathTab.TRACE_NUMBERS -> {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SmartTracingBoard(
                            titleAr = "num_${selectedNumber.value}",
                            strokes = selectedNumber.strokes,
                            onEvaluated = { res ->
                                furfurMsg = res.feedbackAr
                                if (res.earnedStars > 0) {
                                    furfurMood = FurfurMood.CELEBRATING
                                    onPlayCue(SoundCue.TRACE_COMPLETE)
                                    onRecordLesson("num_${selectedNumber.value}", "NUMBER", res.earnedStars, res.accuracy, res.earnedStars >= 2)
                                } else {
                                    furfurMood = FurfurMood.ENCOURAGING
                                    onPlayCue(SoundCue.GENTLE_NUDGE)
                                }
                            }
                        )
                    }
                }

                MathTab.MATH_ADVENTURE -> {
                    MathAdventureView(
                        level = activeLevel,
                        useArabicIndic = useArabicIndic,
                        onSpeak = onSpeak,
                        onPlayCue = onPlayCue,
                        onMoodChange = { m, msg ->
                            furfurMood = m
                            furfurMsg = msg
                        },
                        onFinished = { correct, total ->
                            onRecordQuiz("MATH", correct, total)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MathAdventureView(
    level: LearningLevel,
    useArabicIndic: Boolean,
    onSpeak: (String, String?, Boolean) -> Unit,
    onPlayCue: (SoundCue) -> Unit,
    onMoodChange: (FurfurMood, String) -> Unit,
    onFinished: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var roundSeed by remember(level) { mutableIntStateOf(0) }
    var qIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var correctCount by remember(roundSeed) { mutableIntStateOf(0) }
    val questions = remember(level, roundSeed, useArabicIndic) {
        List(5) { ArabicExtendedCurriculum.generateMathQuestion(level, useArabicIndic) }
    }

    if (qIndex >= questions.size) {
        Column(
            modifier = modifier.fillMaxWidth().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "بَطَلُ الْحِسَاب! ($correctCount / ${questions.size})",
                style = MaterialTheme.typography.headlineMedium,
                color = MeadowGreen
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    onFinished(correctCount, questions.size)
                    roundSeed++
                },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BustanTeal)
            ) {
                Text("جَوْلَةٌ جَدِيدَةٌ وَحِفْظُ النَّجْمَات")
            }
        }
        return
    }

    val q = questions[qIndex]
    LaunchedEffect(q.id) {
        onSpeak(q.spokenPromptAr, null, false)
    }

    Column(
        modifier = modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, SoftOutline, RoundedCornerShape(26.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "${q.operation.titleAr} (${qIndex + 1}/${questions.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = ApricotOrange
                )

                // Visual manipulatives row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text(
                            text = ArabicLettersCurriculum.formatNumber(q.leftOperand, useArabicIndic),
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Bold,
                            color = BustanTeal
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            repeat(q.leftOperand.coerceAtMost(10)) {
                                BustanIllustration(kind = q.visualKind, modifier = Modifier.size(26.dp))
                            }
                        }
                    }

                    Text(
                        text = q.operation.symbol,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = ApricotOrange
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text(
                            text = ArabicLettersCurriculum.formatNumber(q.rightOperand, useArabicIndic),
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Bold,
                            color = BustanTeal
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            repeat(q.rightOperand.coerceAtMost(10)) {
                                BustanIllustration(kind = q.visualKind, modifier = Modifier.size(26.dp))
                            }
                        }
                    }
                }

                Button(
                    onClick = { onSpeak(q.spokenPromptAr, null, false) },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("اسْمَعِ السُّؤَالَ")
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            q.options.forEachIndexed { oIdx, opt ->
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xFFFFF3DF),
                    modifier = Modifier
                        .weight(1f)
                        .height(82.dp)
                        .border(2.dp, ApricotOrange.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                        .clip(RoundedCornerShape(22.dp))
                        .clickable {
                            if (opt == q.correctOption) {
                                correctCount++
                                onPlayCue(SoundCue.STAR_EARNED)
                                onMoodChange(FurfurMood.CELEBRATING, "عَبْقَرِي! إِجَابَةٌ صَحِيحَةٌ: $opt")
                                qIndex++
                            } else {
                                onPlayCue(SoundCue.GENTLE_NUDGE)
                                onMoodChange(FurfurMood.ENCOURAGING, "عُدَّ الْأَشْكَالَ بِهُدُوءٍ وَحَاوِلْ مَرَّةً أُخْرَى!")
                            }
                        }
                        .testTag("math_option_$oIdx")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = opt,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF5D3A00)
                        )
                    }
                }
            }
        }
    }
}
