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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SlowMotionVideo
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
import com.example.model.FurfurMood
import com.example.model.LearningLevel
import com.example.ui.components.BustanIllustration
import com.example.ui.components.FurfurSpeechBanner
import com.example.ui.theme.BustanTeal
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SoftOutline

private enum class ReadingTab(val titleAr: String) {
    SYLLABLES("الْمَقَاطِعُ وَالْمُدُود"),
    WORD_BUILDER("تَرْكِيبُ الْكَلِمَات"),
    SENTENCES("الْجُمَلُ وَالْفَهْم")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReadingScreen(
    activeLevel: LearningLevel,
    onSpeak: (String, String?, Boolean) -> Unit,
    onPlayCue: (SoundCue) -> Unit,
    onRecordLesson: (String, String, Int, Float, Boolean) -> Unit,
    onRecordQuiz: (String, Int, Int) -> Unit,
    onBack: () -> Unit
) {
    var activeTab by remember(activeLevel) {
        mutableStateOf(
            when (activeLevel) {
                LearningLevel.LEVEL_1, LearningLevel.LEVEL_2 -> ReadingTab.SYLLABLES
                LearningLevel.LEVEL_3 -> ReadingTab.WORD_BUILDER
                LearningLevel.LEVEL_4 -> ReadingTab.SENTENCES
            }
        )
    }
    var furfurMood by remember { mutableStateOf(FurfurMood.EXPLAINING) }
    var furfurMsg by remember { mutableStateOf("هَيَّا نَدْمِجُ الْحُرُوفَ وَنَقْرَأُ كَلِمَاتٍ وَجُمَلاً جَمِيلَةً!") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("الْقِرَاءَةُ وَالْمَقَاطِع", style = MaterialTheme.typography.titleLarge) },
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
                .padding(horizontal = 16.dp),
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
                ReadingTab.entries.forEach { tab ->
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
                ReadingTab.SYLLABLES -> {
                    val syllables = ArabicExtendedCurriculum.syllables
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 150.dp),
                        contentPadding = PaddingValues(bottom = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(syllables, key = { it.id }) { syl ->
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .border(1.5.dp, SoftOutline, RoundedCornerShape(22.dp))
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable {
                                        onPlayCue(SoundCue.TAP)
                                        furfurMood = FurfurMood.HAPPY
                                        furfurMsg = "نَدْمِجُ ${syl.letter} مَعَ ${syl.vowelPart} لِنَنْطِقَ: ${syl.combined}"
                                        onSpeak(syl.combined, syl.audioKey, false)
                                        onRecordLesson(syl.id, "READING", 1, 0f, true)
                                    }
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = syl.combined,
                                        fontSize = 42.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SkyBlue
                                    )
                                    Text(
                                        text = syl.labelAr,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                ReadingTab.WORD_BUILDER -> {
                    val words = ArabicExtendedCurriculum.readingWords
                    var wordIdx by remember { mutableIntStateOf(0) }
                    val currentWord = words[wordIdx % words.size]
                    val builtPieces = remember(wordIdx) { mutableStateListOf<String>() }
                    val shuffledChoices = remember(wordIdx) { currentWord.letters.shuffled() }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = RoundedCornerShape(26.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.5.dp, SoftOutline, RoundedCornerShape(26.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                BustanIllustration(
                                    kind = currentWord.illustration,
                                    contentDescription = currentWord.wordWithTashkeel,
                                    modifier = Modifier.size(118.dp)
                                )
                                Text(
                                    text = currentWord.wordWithTashkeel,
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BustanTeal
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = { onSpeak(currentWord.wordWithTashkeel, currentWord.audioKey, false) },
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("اسْمَعْ")
                                    }
                                    OutlinedButton(
                                        onClick = { onSpeak(currentWord.wordWithTashkeel, currentWord.audioKey, true) },
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Icon(Icons.Default.SlowMotionVideo, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("بَطِيء")
                                    }
                                }
                            }
                        }

                        // Built slots
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            currentWord.letters.forEachIndexed { idx, _ ->
                                val filled = builtPieces.getOrNull(idx)
                                Box(
                                    modifier = Modifier
                                        .size(62.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (filled != null) Color(0xFFE8F5E9) else Color.White)
                                        .border(2.dp, if (filled != null) MeadowGreen else SoftOutline, RoundedCornerShape(16.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = filled ?: "؟",
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (filled != null) MeadowGreen else Color.LightGray
                                    )
                                }
                            }
                        }

                        // Letter tile choices
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            shuffledChoices.forEachIndexed { cIdx, piece ->
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = Color(0xFFE7F4FF),
                                    modifier = Modifier
                                        .size(64.dp)
                                        .border(1.5.dp, SkyBlue, RoundedCornerShape(18.dp))
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable {
                                            val nextNeededIndex = builtPieces.size
                                            if (nextNeededIndex < currentWord.letters.size) {
                                                val expected = currentWord.letters[nextNeededIndex]
                                                if (piece == expected) {
                                                    builtPieces.add(piece)
                                                    onPlayCue(SoundCue.TAP)
                                                    onSpeak(piece, null, false)
                                                    if (builtPieces.size == currentWord.letters.size) {
                                                        furfurMood = FurfurMood.CELEBRATING
                                                        furfurMsg = "مُمْتَاز! رَكَّبْتَ كَلِمَةَ ${currentWord.wordWithTashkeel} بِنجَاحٍ!"
                                                        onPlayCue(SoundCue.SUCCESS)
                                                        onSpeak(currentWord.wordWithTashkeel, currentWord.audioKey, false)
                                                        onRecordLesson(currentWord.id, "READING", 2, 0f, true)
                                                    }
                                                } else {
                                                    furfurMood = FurfurMood.ENCOURAGING
                                                    furfurMsg = "جَرِّبْ قِطْعَةً أُخْرَى يَا بَطَل!"
                                                    onPlayCue(SoundCue.GENTLE_NUDGE)
                                                }
                                            }
                                        }
                                        .testTag("word_tile_$cIdx")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(piece, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = SkyBlue)
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { builtPieces.clear() },
                                modifier = Modifier.weight(1f).height(50.dp),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("إِعَادَة")
                            }
                            Button(
                                onClick = {
                                    onPlayCue(SoundCue.TAP)
                                    wordIdx = (wordIdx + 1) % words.size
                                },
                                modifier = Modifier.weight(1f).height(50.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BustanTeal)
                            ) {
                                Text("الْكَلِمَةُ التَّالِيَة")
                            }
                        }
                    }
                }

                ReadingTab.SENTENCES -> {
                    val sentences = ArabicExtendedCurriculum.sentences
                    var sIdx by remember { mutableIntStateOf(0) }
                    val current = sentences[sIdx % sentences.size]
                    var activeWordIdx by remember(sIdx) { mutableIntStateOf(-1) }
                    var answeredCorrectly by remember(sIdx) { mutableStateOf(false) }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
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
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                BustanIllustration(
                                    kind = current.illustration,
                                    contentDescription = current.words.joinToString(" "),
                                    modifier = Modifier.size(110.dp)
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    current.words.forEachIndexed { idx, w ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (activeWordIdx == idx) Color(0xFFFFF3C4) else Color.Transparent,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable {
                                                    activeWordIdx = idx
                                                    onSpeak(w, null, false)
                                                }
                                        ) {
                                            Text(
                                                text = w,
                                                fontSize = 26.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = BustanTeal,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                                Button(
                                    onClick = {
                                        onSpeak(current.words.joinToString(" "), current.audioKey, false)
                                    },
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("اقْرَأِ الْجُمْلَةَ كَامِلَةً")
                                }
                            }
                        }

                        Text(
                            text = "سُؤَالُ الْفَهْمِ: ${current.questionAr}",
                            style = MaterialTheme.typography.titleMedium
                        )

                        current.options.forEachIndexed { oIdx, opt ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (answeredCorrectly && oIdx == current.correctOptionIndex) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        1.5.dp,
                                        if (answeredCorrectly && oIdx == current.correctOptionIndex) MeadowGreen else SoftOutline,
                                        RoundedCornerShape(18.dp)
                                    )
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable {
                                        if (oIdx == current.correctOptionIndex) {
                                            answeredCorrectly = true
                                            furfurMood = FurfurMood.CELEBRATING
                                            furfurMsg = "رَائِع! إِجَابَةٌ صَحِيحَةٌ، أَنْتَ قَارِئٌ ذَكِيٌّ!"
                                            onPlayCue(SoundCue.STAR_EARNED)
                                            onRecordLesson(current.id, "READING", 2, 0f, true)
                                            onRecordQuiz("READING", 1, 1)
                                        } else {
                                            furfurMood = FurfurMood.ENCOURAGING
                                            furfurMsg = "اقْرَأِ الْجُمْلَةَ مَرَّةً أُخْرَى ثُمَّ اخْتَرِ الْإِجَابَةَ الصَّحِيحَةَ!"
                                            onPlayCue(SoundCue.GENTLE_NUDGE)
                                        }
                                    }
                            ) {
                                Text(
                                    text = opt,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }

                        Button(
                            onClick = { sIdx = (sIdx + 1) % sentences.size },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("الْجُمْلَةُ التَّالِيَة")
                        }
                    }
                }
            }
        }
    }
}
