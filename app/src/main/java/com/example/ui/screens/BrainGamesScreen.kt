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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.example.audio.SoundCue
import com.example.model.BrainGameType
import com.example.model.FurfurMood
import com.example.model.IllustrationKind
import com.example.model.LearningLevel
import com.example.ui.components.BustanIllustration
import com.example.ui.components.FurfurSpeechBanner
import com.example.ui.theme.BustanTeal
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SoftOutline
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrainGamesScreen(
    activeLevel: LearningLevel,
    onSpeak: (String, String?, Boolean) -> Unit,
    onPlayCue: (SoundCue) -> Unit,
    onRecordLesson: (String, String, Int, Float, Boolean) -> Unit,
    onRecordQuiz: (String, Int, Int) -> Unit,
    onBack: () -> Unit
) {
    var selectedGame by remember { mutableStateOf<BrainGameType?>(null) }
    var furfurMood by remember { mutableStateOf(FurfurMood.THINKING) }
    var furfurMsg by remember { mutableStateOf("اخْتَرْ لُعْبَةَ ذَكَاءٍ وَتَرْكِيزٍ مُنَاسِبَةً لِمُسْتَوَاكَ (${activeLevel.titleAr})!") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(selectedGame?.titleAr ?: "أَلْعَابُ الذَّكَاءِ وَالتَّرْكِيز", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = {
                        if (selectedGame != null) selectedGame = null else onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "العودة")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        val activeGame = selectedGame
        if (activeGame == null) {
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FurfurSpeechBanner(messageAr = furfurMsg, mood = furfurMood)
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 156.dp),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(BrainGameType.entries, key = { it.id }) { game ->
                        val recommended = game.minLevel.levelNumber <= activeLevel.levelNumber
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = if (recommended) Color(0xFFE2F7F4) else MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .height(132.dp)
                                .border(1.5.dp, if (recommended) BustanTeal.copy(alpha = 0.45f) else SoftOutline, RoundedCornerShape(22.dp))
                                .clip(RoundedCornerShape(22.dp))
                                .clickable {
                                    onPlayCue(SoundCue.TAP)
                                    selectedGame = game
                                    onSpeak(game.titleAr, null, false)
                                }
                                .testTag("brain_game_${game.id}")
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(game.minLevel.titleAr, style = MaterialTheme.typography.labelSmall, color = BustanTeal)
                                Column {
                                    Text(game.titleAr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(game.subtitleAr, style = MaterialTheme.typography.bodyMedium, maxLines = 2)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            BrainGameStage(
                game = activeGame,
                level = activeLevel,
                onPlayCue = onPlayCue,
                onSpeak = onSpeak,
                onComplete = { correct, total ->
                    onRecordLesson(activeGame.id, "BRAIN", 2, 1f, true)
                    onRecordQuiz("BRAIN", correct, total)
                    selectedGame = null
                    furfurMood = FurfurMood.CELEBRATING
                    furfurMsg = "عَبْقَرِي! أَنْهَيْتَ ${activeGame.titleAr} بِنَجَاحٍ!"
                },
                modifier = Modifier.fillMaxSize().padding(padding)
            )
        }
    }
}

@Composable
private fun BrainGameStage(
    game: BrainGameType,
    level: LearningLevel,
    onPlayCue: (SoundCue) -> Unit,
    onSpeak: (String, String?, Boolean) -> Unit,
    onComplete: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    when (game) {
        BrainGameType.MEMORY_CARDS -> MemoryGame(level, onPlayCue, onComplete, modifier)
        BrainGameType.PATTERN_COMPLETE -> PatternGame(onPlayCue, onComplete, modifier)
        BrainGameType.SPOT_DIFFERENCE -> SpotDifferenceGame(onPlayCue, onComplete, modifier)
        BrainGameType.VISUAL_MATCH -> VisualMatchGame(onPlayCue, onComplete, modifier)
        BrainGameType.COLOR_SHAPE_SORT -> SortColorShapeGame(onPlayCue, onComplete, modifier)
        BrainGameType.ORDER_SHAPES -> OrderShapesGame(onPlayCue, onComplete, modifier)
        BrainGameType.SEQUENCE_EVENTS -> SequenceEventsGame(onPlayCue, onSpeak, onComplete, modifier)
        BrainGameType.VISUAL_PUZZLE -> VisualPuzzleGame(onPlayCue, onComplete, modifier)
    }
}

@Composable
private fun MemoryGame(
    level: LearningLevel,
    onPlayCue: (SoundCue) -> Unit,
    onComplete: (Int, Int) -> Unit,
    modifier: Modifier
) {
    val pairCount = if (level.levelNumber <= 2) 3 else 4
    val baseIcons = remember(pairCount) {
        listOf(
            IllustrationKind.APPLE,
            IllustrationKind.RABBIT,
            IllustrationKind.SUN,
            IllustrationKind.FISH,
            IllustrationKind.BALLOON
        ).take(pairCount)
    }
    val deck = remember(pairCount) { (baseIcons + baseIcons).shuffled() }
    val matched = remember(pairCount) { mutableStateListOf<Int>() }
    var firstIdx by remember(pairCount) { mutableIntStateOf(-1) }
    var secondIdx by remember(pairCount) { mutableIntStateOf(-1) }
    var moves by remember(pairCount) { mutableIntStateOf(0) }

    LaunchedEffect(firstIdx, secondIdx) {
        if (firstIdx >= 0 && secondIdx >= 0) {
            delay(650L)
            if (deck[firstIdx] == deck[secondIdx]) {
                matched.add(firstIdx)
                matched.add(secondIdx)
                onPlayCue(SoundCue.SUCCESS)
            } else {
                onPlayCue(SoundCue.GENTLE_NUDGE)
            }
            firstIdx = -1
            secondIdx = -1
        }
    }

    Column(modifier = modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("اقْلِبْ بِطَاقَتَيْنِ مُتَطَابِقَتَيْنِ (المحاولات: $moves)", style = MaterialTheme.typography.titleMedium)
        LazyVerticalGrid(
            columns = GridCells.Fixed(if (pairCount == 3) 3 else 4),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(deck.size) { idx ->
                val revealed = idx in matched || idx == firstIdx || idx == secondIdx
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (idx in matched) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .height(105.dp)
                        .border(2.dp, if (revealed) BustanTeal else SoftOutline, RoundedCornerShape(18.dp))
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(enabled = !revealed && secondIdx == -1) {
                            onPlayCue(SoundCue.TAP)
                            if (firstIdx == -1) {
                                firstIdx = idx
                            } else {
                                secondIdx = idx
                                moves++
                            }
                        }
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(8.dp)) {
                        if (revealed) {
                            BustanIllustration(kind = deck[idx], modifier = Modifier.size(64.dp))
                        } else {
                            Icon(Icons.Default.HelpOutline, contentDescription = "بطاقة مغلقة", tint = BustanTeal, modifier = Modifier.size(34.dp))
                        }
                    }
                }
            }
        }
        if (matched.size == deck.size) {
            Button(
                onClick = { onComplete(pairCount, pairCount) },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MeadowGreen)
            ) {
                Text("أَحْسَنْتَ! احْفَظِ النَّجْمَات")
            }
        }
    }
}

@Composable
private fun PatternGame(onPlayCue: (SoundCue) -> Unit, onComplete: (Int, Int) -> Unit, modifier: Modifier) {
    val rounds = remember {
        listOf(
            listOf(IllustrationKind.APPLE, IllustrationKind.BANANA, IllustrationKind.APPLE) to IllustrationKind.BANANA,
            listOf(IllustrationKind.SHAPE_CIRCLE, IllustrationKind.SHAPE_STAR, IllustrationKind.SHAPE_CIRCLE) to IllustrationKind.SHAPE_STAR,
            listOf(IllustrationKind.SUN, IllustrationKind.MOON, IllustrationKind.SUN) to IllustrationKind.MOON
        )
    }
    var rIdx by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }

    if (rIdx >= rounds.size) {
        GameFinishCard("بَطَلُ الْأَنْمَاط!", score, rounds.size, onComplete, modifier)
        return
    }
    val (seq, answer) = rounds[rIdx]
    val options = remember(rIdx) {
        (listOf(answer) + listOf(IllustrationKind.FISH, IllustrationKind.BEE, IllustrationKind.ROSE).filter { it != answer }.take(2)).shuffled()
    }
    Column(modifier = modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("مَا الشَّكْلُ النَّاقِصُ فِي النَّمَطِ؟", style = MaterialTheme.typography.headlineMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            seq.forEach { k -> BustanIllustration(kind = k, modifier = Modifier.size(68.dp)) }
            Box(
                modifier = Modifier.size(68.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFFFFF3C4)),
                contentAlignment = Alignment.Center
            ) { Text("؟", style = MaterialTheme.typography.displayMedium) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            options.forEach { opt ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.size(96.dp).border(2.dp, SoftOutline, RoundedCornerShape(20.dp)).clickable {
                        if (opt == answer) { score++; onPlayCue(SoundCue.STAR_EARNED); rIdx++ } else onPlayCue(SoundCue.GENTLE_NUDGE)
                    }
                ) { BustanIllustration(kind = opt, modifier = Modifier.fillMaxSize().padding(10.dp)) }
            }
        }
    }
}

@Composable
private fun SpotDifferenceGame(onPlayCue: (SoundCue) -> Unit, onComplete: (Int, Int) -> Unit, modifier: Modifier) {
    val rounds = remember {
        listOf(
            listOf(IllustrationKind.APPLE, IllustrationKind.APPLE, IllustrationKind.BANANA, IllustrationKind.APPLE) to 2,
            listOf(IllustrationKind.SHAPE_CIRCLE, IllustrationKind.SHAPE_STAR, IllustrationKind.SHAPE_CIRCLE, IllustrationKind.SHAPE_CIRCLE) to 1
        )
    }
    var idx by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    if (idx >= rounds.size) { GameFinishCard("عَيْنُ الصَّقْر!", score, rounds.size, onComplete, modifier); return }
    val (items, oddIdx) = rounds[idx]
    Column(modifier = modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("اخْتَرِ الصُّورَةَ الْمُخْتَلِفَةَ عَنِ الْبَقِيَّةِ:", style = MaterialTheme.typography.headlineMedium)
        LazyVerticalGrid(columns = GridCells.Fixed(2), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(items.size) { i ->
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.height(140.dp).border(2.dp, SoftOutline, RoundedCornerShape(22.dp)).clickable {
                        if (i == oddIdx) { score++; onPlayCue(SoundCue.STAR_EARNED); idx++ } else onPlayCue(SoundCue.GENTLE_NUDGE)
                    }
                ) { BustanIllustration(kind = items[i], modifier = Modifier.fillMaxSize().padding(18.dp)) }
            }
        }
    }
}

@Composable
private fun VisualMatchGame(onPlayCue: (SoundCue) -> Unit, onComplete: (Int, Int) -> Unit, modifier: Modifier) {
    val target = IllustrationKind.BUTTERFLY
    val choices = remember { listOf(IllustrationKind.BEE, IllustrationKind.BUTTERFLY, IllustrationKind.BIRD, IllustrationKind.DUCK).shuffled() }
    var done by remember { mutableStateOf(false) }
    if (done) { GameFinishCard("مُطَابَقَةٌ رَائِعَة!", 1, 1, onComplete, modifier); return }
    Column(modifier = modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("ابْحَثْ عَنِ الصُّورَةِ الْمُطَابِقَةِ:", style = MaterialTheme.typography.headlineMedium)
        BustanIllustration(kind = target, modifier = Modifier.size(110.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            choices.forEach { c ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.size(82.dp).border(2.dp, SoftOutline, RoundedCornerShape(18.dp)).clickable {
                        if (c == target) { onPlayCue(SoundCue.STAR_EARNED); done = true } else onPlayCue(SoundCue.GENTLE_NUDGE)
                    }
                ) { BustanIllustration(kind = c, modifier = Modifier.fillMaxSize().padding(8.dp)) }
            }
        }
    }
}

@Composable
private fun SortColorShapeGame(onPlayCue: (SoundCue) -> Unit, onComplete: (Int, Int) -> Unit, modifier: Modifier) {
    val items = remember {
        listOf(
            IllustrationKind.APPLE to "فَوَاكِه",
            IllustrationKind.TRANS_CAR to "نَقْل",
            IllustrationKind.BANANA to "فَوَاكِه",
            IllustrationKind.TRANS_BUS to "نَقْل"
        )
    }
    var idx by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    if (idx >= items.size) { GameFinishCard("تَصْنِيفٌ ذَكِيّ!", score, items.size, onComplete, modifier); return }
    val (kind, group) = items[idx]
    Column(modifier = modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text("صَنِّفْ هَذَا الشَّيْءَ فِي مَجْمُوعَتِهِ:", style = MaterialTheme.typography.headlineMedium)
        BustanIllustration(kind = kind, modifier = Modifier.size(120.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            listOf("فَوَاكِه", "نَقْل").forEach { g ->
                Button(
                    onClick = {
                        if (g == group) { score++; onPlayCue(SoundCue.SUCCESS); idx++ } else onPlayCue(SoundCue.GENTLE_NUDGE)
                    },
                    modifier = Modifier.weight(1f).height(58.dp),
                    shape = RoundedCornerShape(18.dp)
                ) { Text(g, style = MaterialTheme.typography.titleLarge) }
            }
        }
    }
}

@Composable
private fun OrderShapesGame(onPlayCue: (SoundCue) -> Unit, onComplete: (Int, Int) -> Unit, modifier: Modifier) {
    val sizes = remember { listOf(42, 68, 96) }
    val shuffled = remember { listOf(96, 42, 68) }
    val picked = remember { mutableStateListOf<Int>() }
    if (picked.size == sizes.size) { GameFinishCard("تَرْتِيبٌ دَقِيق!", 1, 1, onComplete, modifier); return }
    Column(modifier = modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text("اضْغَطْ عَلَى النَّجْمَةِ مِنَ الْأَصْغَرِ إِلَى الْأَكْبَرِ:", style = MaterialTheme.typography.titleLarge)
        Row(horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            shuffled.forEach { sz ->
                val isDone = sz in picked
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isDone) Color(0xFFE8F5E9) else Color.White)
                        .border(2.dp, SoftOutline, RoundedCornerShape(20.dp))
                        .clickable(enabled = !isDone) {
                            val expected = sizes[picked.size]
                            if (sz == expected) {
                                picked.add(sz)
                                onPlayCue(SoundCue.STAR_EARNED)
                            } else {
                                onPlayCue(SoundCue.GENTLE_NUDGE)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    BustanIllustration(kind = IllustrationKind.SHAPE_STAR, modifier = Modifier.size(sz.dp))
                }
            }
        }
    }
}

@Composable
private fun SequenceEventsGame(
    onPlayCue: (SoundCue) -> Unit,
    onSpeak: (String, String?, Boolean) -> Unit,
    onComplete: (Int, Int) -> Unit,
    modifier: Modifier
) {
    val orderedSteps = remember {
        listOf(
            "١. تَجَمُّعُ السُّحُبِ" to IllustrationKind.NATURE_CLOUD,
            "٢. نُزُولُ الْمَطَرِ" to IllustrationKind.NATURE_RAIN,
            "٣. تَفَتُّحُ الزَّهْرَةِ" to IllustrationKind.NATURE_FLOWER
        )
    }
    val shuffled = remember { listOf(orderedSteps[2], orderedSteps[0], orderedSteps[1]) }
    val picked = remember { mutableStateListOf<String>() }
    if (picked.size == orderedSteps.size) { GameFinishCard("مُرَتِّبُ الْأَحْدَاث!", 1, 1, onComplete, modifier); return }
    Column(modifier = modifier.padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("رَتِّبِ الْأَحْدَاثَ مِنْ الْبِدَايَةِ لِلنِّهَايَةِ:", style = MaterialTheme.typography.titleLarge)
        shuffled.forEach { (label, kind) ->
            val selected = label in picked
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (selected) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, if (selected) MeadowGreen else SoftOutline, RoundedCornerShape(20.dp))
                    .clickable(enabled = !selected) {
                        if (label == orderedSteps[picked.size].first) {
                            picked.add(label)
                            onPlayCue(SoundCue.SUCCESS)
                            onSpeak(label, null, false)
                        } else {
                            onPlayCue(SoundCue.GENTLE_NUDGE)
                        }
                    }
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    BustanIllustration(kind = kind, modifier = Modifier.size(64.dp))
                    Text(label, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
private fun VisualPuzzleGame(onPlayCue: (SoundCue) -> Unit, onComplete: (Int, Int) -> Unit, modifier: Modifier) {
    var done by remember { mutableStateOf(false) }
    if (done) { GameFinishCard("لُغْزٌ مُكْتَمِل!", 1, 1, onComplete, modifier); return }
    Column(modifier = modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("أَيُّ قِطْعَةٍ تُكْمِلُ حَدِيقَةَ السَّمَاءِ؟", style = MaterialTheme.typography.titleLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BustanIllustration(kind = IllustrationKind.SUN, modifier = Modifier.size(72.dp))
            BustanIllustration(kind = IllustrationKind.NATURE_CLOUD, modifier = Modifier.size(72.dp))
            Box(
                modifier = Modifier.size(72.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFFFFF3C4)),
                contentAlignment = Alignment.Center
            ) { Text("؟", style = MaterialTheme.typography.displayMedium) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf(IllustrationKind.STORY_RAINBOW, IllustrationKind.HOME_CHAIR, IllustrationKind.TRANS_CAR).forEach { opt ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.size(94.dp).border(2.dp, SoftOutline, RoundedCornerShape(20.dp)).clickable {
                        if (opt == IllustrationKind.STORY_RAINBOW) { onPlayCue(SoundCue.STAR_EARNED); done = true } else onPlayCue(SoundCue.GENTLE_NUDGE)
                    }
                ) { BustanIllustration(kind = opt, modifier = Modifier.fillMaxSize().padding(10.dp)) }
            }
        }
    }
}

@Composable
private fun GameFinishCard(
    titleAr: String,
    correct: Int,
    total: Int,
    onComplete: (Int, Int) -> Unit,
    modifier: Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(titleAr, style = MaterialTheme.typography.displayMedium, color = MeadowGreen)
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { onComplete(correct, total) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MeadowGreen)
        ) {
            Text("حِفْظُ النَّجْمَاتِ وَالْعَوْدَة")
        }
    }
}
