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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Games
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
import com.example.audio.SoundCue
import com.example.data.curriculum.ArabicExtendedCurriculum
import com.example.model.FurfurMood
import com.example.model.WordCategory
import com.example.model.WordEntry
import com.example.ui.components.BustanIllustration
import com.example.ui.components.FurfurSpeechBanner
import com.example.ui.theme.BustanTeal
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SoftOutline

private enum class WordsMode { EXPLORE, LISTEN_PICK_IMAGE, MATCH_WORD_TO_IMAGE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorldOfWordsScreen(
    onSpeak: (String, String?, Boolean) -> Unit,
    onPlayCue: (SoundCue) -> Unit,
    onRecordLesson: (String, String, Int, Float, Boolean) -> Unit,
    onRecordQuiz: (String, Int, Int) -> Unit,
    onBack: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf(WordCategory.ANIMALS) }
    var mode by remember { mutableStateOf(WordsMode.EXPLORE) }
    var furfurMood by remember { mutableStateOf(FurfurMood.HAPPY) }
    var furfurMsg by remember { mutableStateOf("اضْغَطْ عَلَى أَيِّ صُورَةٍ لِتَسْمَعَ اسْمَهَا بِالتَّشْكِيلِ الصَّحِيحِ!") }

    val allWords = ArabicExtendedCurriculum.worldWords
    val categoryWords = remember(selectedCategory) { allWords.filter { it.category == selectedCategory } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("عَالَمُ الْكَلِمَاتِ وَالْمُفْرَدَات", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = {
                        if (mode != WordsMode.EXPLORE) mode = WordsMode.EXPLORE else onBack()
                    }) {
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

            // Mode switcher (Explore vs 2 Games)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = mode == WordsMode.EXPLORE,
                    onClick = { mode = WordsMode.EXPLORE },
                    label = { Text("الْبِطَاقَات") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = mode == WordsMode.LISTEN_PICK_IMAGE,
                    onClick = {
                        mode = WordsMode.LISTEN_PICK_IMAGE
                        furfurMsg = "اسْمَعِ الْكَلِمَةَ ثُمَّ اخْتَرِ الصُّورَةَ الصَّحِيحَةَ!"
                    },
                    label = { Text("اسْمَعْ وَاخْتَرْ") },
                    modifier = Modifier.weight(1f).testTag("words_listen_game_btn")
                )
                FilterChip(
                    selected = mode == WordsMode.MATCH_WORD_TO_IMAGE,
                    onClick = {
                        mode = WordsMode.MATCH_WORD_TO_IMAGE
                        furfurMsg = "طَابِقِ الْكَلِمَةَ الْمَكْتُوبَةَ مَعَ الصُّورَةِ الْمُنَاسِبَةِ!"
                    },
                    label = { Text("طَابِقِ الْكَلِمَة") },
                    modifier = Modifier.weight(1f).testTag("words_match_game_btn")
                )
            }

            if (mode == WordsMode.EXPLORE) {
                // 9 Categories horizontal strip
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(WordCategory.entries, key = { it.id }) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = {
                                onPlayCue(SoundCue.TAP)
                                selectedCategory = cat
                                onSpeak(cat.titleAr, null, false)
                            },
                            label = { Text(cat.titleAr) }
                        )
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 148.dp),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(categoryWords, key = { it.id }) { word ->
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .border(1.5.dp, SoftOutline, RoundedCornerShape(24.dp))
                                .clip(RoundedCornerShape(24.dp))
                                .clickable {
                                    onPlayCue(SoundCue.TAP)
                                    furfurMood = FurfurMood.HAPPY
                                    furfurMsg = "هَذِهِ ${word.wordAr}!"
                                    onSpeak(word.wordAr, word.audioKey, false)
                                    onRecordLesson(word.id, "WORD", 1, 0f, true)
                                }
                                .testTag("word_card_${word.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                BustanIllustration(
                                    kind = word.illustration,
                                    contentDescription = word.wordAr,
                                    modifier = Modifier.size(98.dp)
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = word.wordAr,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = BustanTeal,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Icon(
                                        Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = null,
                                        tint = BustanTeal,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                WordsMiniGame(
                    words = allWords,
                    showWrittenWord = mode == WordsMode.MATCH_WORD_TO_IMAGE,
                    onSpeak = onSpeak,
                    onPlayCue = onPlayCue,
                    onMoodChange = { m, msg ->
                        furfurMood = m
                        furfurMsg = msg
                    },
                    onFinished = { correct, total ->
                        onRecordQuiz("WORDS", correct, total)
                        mode = WordsMode.EXPLORE
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun WordsMiniGame(
    words: List<WordEntry>,
    showWrittenWord: Boolean,
    onSpeak: (String, String?, Boolean) -> Unit,
    onPlayCue: (SoundCue) -> Unit,
    onMoodChange: (FurfurMood, String) -> Unit,
    onFinished: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val questions = remember(showWrittenWord) { words.shuffled().take(5) }
    var idx by remember(showWrittenWord) { mutableIntStateOf(0) }
    var correct by remember(showWrittenWord) { mutableIntStateOf(0) }

    if (idx >= questions.size) {
        Column(
            modifier = modifier.fillMaxWidth().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("أَحْسَنْتَ يَا بَطَل! ($correct / ${questions.size})", style = MaterialTheme.typography.headlineMedium, color = MeadowGreen)
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { onFinished(correct, questions.size) },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MeadowGreen)
            ) {
                Text("حِفْظُ النَّجْمَات")
            }
        }
        return
    }

    val target = questions[idx]
    val options = remember(idx, showWrittenWord) {
        (listOf(target) + words.filter { it.id != target.id }.shuffled().take(3)).shuffled()
    }

    LaunchedEffect(idx, showWrittenWord) {
        onSpeak("أين ${target.wordAr}؟", target.audioKey, false)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onSpeak(target.wordAr, target.audioKey, false) }
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = BustanTeal)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (showWrittenWord) "اخْتَرْ صُورَةَ: ${target.wordAr}" else "اضْغَطْ لِسَمَاعِ الْكَلِمَةِ (${idx + 1}/${questions.size})",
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
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .height(150.dp)
                        .border(2.dp, SoftOutline, RoundedCornerShape(22.dp))
                        .clip(RoundedCornerShape(22.dp))
                        .clickable {
                            if (opt.id == target.id) {
                                correct++
                                onPlayCue(SoundCue.SUCCESS)
                                onMoodChange(FurfurMood.CELEBRATING, "رَائِع! هَذِهِ هِيَ ${target.wordAr}!")
                                idx++
                            } else {
                                onPlayCue(SoundCue.GENTLE_NUDGE)
                                onMoodChange(FurfurMood.ENCOURAGING, "حَاوِلْ مَرَّةً أُخْرَى، هَذِهِ ${opt.wordAr}!")
                            }
                        }
                ) {
                    Box(modifier = Modifier.fillMaxSize().padding(14.dp), contentAlignment = Alignment.Center) {
                        BustanIllustration(
                            kind = opt.illustration,
                            contentDescription = opt.wordAr,
                            modifier = Modifier.size(110.dp)
                        )
                    }
                }
            }
        }
    }
}
