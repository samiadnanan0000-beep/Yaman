package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.audio.ArabicVoiceStatus
import com.example.data.curriculum.ArabicLettersCurriculum
import com.example.data.local.AppSettings
import com.example.data.repository.BackupPreview
import com.example.data.repository.BackupValidationResult
import com.example.data.repository.ParentAnalyticsReport
import com.example.model.LearningLevel
import com.example.ui.theme.BustanTeal
import com.example.ui.theme.CoralBerry
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SoftOutline
import com.example.ui.theme.StarGold
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ParentsPortalScreen(
    settings: AppSettings,
    report: ParentAnalyticsReport,
    ttsStatus: ArabicVoiceStatus,
    onSetActiveLevel: (Int) -> Unit,
    onSetDailyGoalMinutes: (Int) -> Unit,
    onSetSpeechEnabled: (Boolean) -> Unit,
    onSetSoundEffectsEnabled: (Boolean) -> Unit,
    onSetAutoSpeakEnabled: (Boolean) -> Unit,
    onSetSpeechSpeed: (Float) -> Unit,
    onSetUseArabicIndic: (Boolean) -> Unit,
    onRecheckVoice: () -> Unit,
    onExportBackupJson: suspend () -> String,
    onValidateBackupJson: (String) -> BackupValidationResult,
    onRestoreBackup: (BackupPreview, () -> Unit) -> Unit,
    onResetProgress: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Parent Gate (e.g. 7 x 4 = 28)
    var unlocked by remember { mutableStateOf(false) }
    val gateLeft = remember { 7 }
    val gateRight = remember { 4 }
    var gateInput by remember { mutableStateOf("") }
    var gateError by remember { mutableStateOf(false) }

    var showResetConfirm by remember { mutableStateOf(false) }
    var pendingRestorePreview by remember { mutableStateOf<BackupPreview?>(null) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        val json = onExportBackupJson()
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(Charsets.UTF_8))
                        }
                    }.isSuccess
                }
                statusBanner = if (ok) {
                    "تَمَّ حِفْظُ النُّسْخَةِ الِاحْتِيَاطِيَّةِ بِنَجَاحٍ."
                } else {
                    "تَعَذَّرَ حِفْظُ مَلَفِّ النُّسْخَةِ الِاحْتِيَاطِيَّةِ."
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val raw = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                    }.getOrNull()
                }
                if (raw == null) {
                    statusBanner = "تَعَذَّرَتْ قِرَاءَةُ الْمَلَفِّ الْمُخْتَارِ."
                } else {
                    when (val validation = onValidateBackupJson(raw)) {
                        is BackupValidationResult.Valid -> pendingRestorePreview = validation.preview
                        is BackupValidationResult.Invalid -> statusBanner = validation.errorMessageAr
                    }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("بَوَّابَةُ الْوَالِدَيْن وَالتَّقَارِير", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "العودة")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        if (!unlocked) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = BustanTeal)
                Spacer(Modifier.height(10.dp))
                Text("مِنْطَقَةُ الْوَالِدَيْن", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(6.dp))
                Text("لِلْمُتَابَعَةِ، أَجِبْ عَنِ السُّؤَالِ التَّالِي: $gateLeft × $gateRight = ؟", style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = gateInput,
                    onValueChange = {
                        gateInput = it
                        gateError = false
                    },
                    label = { Text("الْإِجَابَة") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = gateError,
                    modifier = Modifier.fillMaxWidth().testTag("parent_gate_input")
                )
                if (gateError) {
                    Text("الْإِجَابَةُ غَيْرُ صَحِيحَةٍ، حَاوِلْ مَرَّةً أُخْرَى.", color = CoralBerry)
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        val parsed = gateInput.trim().toIntOrNull()
                        if (parsed == gateLeft * gateRight) {
                            unlocked = true
                        } else {
                            gateError = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("parent_gate_unlock_button"),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text("دُخُولٌ إِلَى بَوَّابَةِ الْوَالِدَيْن")
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize().padding(padding).testTag("parents_portal_list")
            ) {
                statusBanner?.let { msg ->
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFE8F5E9),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(msg, modifier = Modifier.padding(14.dp), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }

                // 1. Real Usage Summary Cards
                item {
                    SectionCard("مُلَخَّصُ التَّقَدُّمِ الْفِعْلِي") {
                        val letterRatio = if (report.totalLettersCount > 0) {
                            report.masteredLettersCount.toFloat() / report.totalLettersCount
                        } else 0f
                        val letterPct = (letterRatio * 100).toInt()
                        val todayMinutes = (report.todayStudySeconds / 60).toInt()

                        Text("إتقان الحروف العربية: ${report.masteredLettersCount} من ${report.totalLettersCount} ($letterPct%)", fontWeight = FontWeight.Bold)
                        LinearProgressIndicator(
                            progress = { letterRatio },
                            modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(8.dp)),
                            color = BustanTeal
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            MetricMiniBox("النُّجُومُ الْكُلِّيَّة", "${report.totalStars}")
                            MetricMiniBox("الْكَلِمَاتُ الْمُتَعَلَّمَة", "${report.learnedWordsCount}")
                            MetricMiniBox("دِقَّةُ الْحِسَاب", "${report.mathAccuracyPercent}%")
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            MetricMiniBox("الْأَنْشِطَةُ الْمُنْجَزَة", "${report.totalActivitiesCompleted}")
                            MetricMiniBox("مُدَّةُ التَّعَلُّمِ الْيَوْم", "$todayMinutes د / ${settings.dailyGoalMinutes} د")
                            MetricMiniBox("دِقَّةُ الِاخْتِبَارَات", "${report.overallQuizAccuracyPercent}%")
                        }
                    }
                }

                // 2. Unmastered letters + Strengths & Focus areas
                item {
                    SectionCard("نِقَاطُ الْقُوَّةِ وَالْجَوَانِبُ الَّتِي تَحْتَاجُ تَدْرِيباً") {
                        if (report.strengthsAr.isNotEmpty()) {
                            Text("نِقَاطُ الْقُوَّةِ (مِنَ النَّشَاطِ الْفِعْلِي):", fontWeight = FontWeight.Bold, color = MeadowGreen)
                            report.strengthsAr.forEach { Text("• $it") }
                        }
                        if (report.focusAreasAr.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            Text("تَوْصِيَاتُ التَّدْرِيبِ:", fontWeight = FontWeight.Bold, color = BustanTeal)
                            report.focusAreasAr.forEach { Text("• $it") }
                        }
                        val letterLookup = ArabicLettersCurriculum.allLetters.associateBy { it.id }
                        if (report.unmasteredLetterIds.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            Text("الْحُرُوفُ الَّتِي لَمْ تُتْقَنْ بَعْد:", fontWeight = FontWeight.Bold)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                report.unmasteredLetterIds.take(14).forEach { id ->
                                    val ltr = letterLookup[id]?.letter ?: id
                                    Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFFFF3E0)) {
                                        Text(ltr, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Weekly Study Chart
                item {
                    SectionCard("سِجِلُّ التَّقَدُّمِ الْأُسْبُوعِي") {
                        if (report.weeklyStudy.isEmpty()) {
                            Text("لَا يُوجَدُ سِجِلُّ جَلَسَاتٍ بَعْدُ، تَبْدَأُ الْمُتَابَعَةُ تِلْقَائِيّاً مَعَ أَوَّلِ نَشَاطٍ.")
                        } else {
                            val maxSec = (report.weeklyStudy.maxOfOrNull { it.secondsSpent } ?: 60L).coerceAtLeast(60L)
                            Row(
                                modifier = Modifier.fillMaxWidth().height(110.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                report.weeklyStudy.forEach { day ->
                                    val ratio = (day.secondsSpent.toFloat() / maxSec).coerceIn(0.08f, 1f)
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("${(day.secondsSpent / 60).toInt()}د", style = MaterialTheme.typography.labelSmall)
                                        Box(
                                            modifier = Modifier
                                                .width(24.dp)
                                                .height((68f * ratio).dp)
                                                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                                .background(BustanTeal)
                                        )
                                        Text(day.dateKey.takeLast(5), style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. Manual Educational Level & Daily Goal
                item {
                    SectionCard("الْمُسْتَوَى التَّعْلِيمِيُّ وَالْوَقْتُ الْيَوْمِي") {
                        Text("اخْتِيَارُ الْمُسْتَوَى يَدَوِيّاً (لَا يَرْتَبِطُ بِالْعُمْرِ فَقَطْ):", fontWeight = FontWeight.Bold)
                        LearningLevel.entries.forEach { lvl ->
                            val selected = settings.activeLevel == lvl.levelNumber
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, if (selected) BustanTeal else SoftOutline, RoundedCornerShape(14.dp))
                                    .clickable { onSetActiveLevel(lvl.levelNumber) }
                                    .testTag("level_select_${lvl.levelNumber}")
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("${lvl.titleAr} (${lvl.ageRangeAr})", fontWeight = FontWeight.Bold)
                                    Text(lvl.subtitleAr, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }

                        Spacer(Modifier.height(6.dp))
                        Text("الْوَقْتُ الْيَوْمِيُّ الْمُقْتَرَحُ: ${settings.dailyGoalMinutes} دَقِيقَةً")
                        Slider(
                            value = settings.dailyGoalMinutes.toFloat(),
                            onValueChange = { onSetDailyGoalMinutes(it.toInt()) },
                            valueRange = 5f..60f
                        )
                    }
                }

                // 5. Audio & Arabic TTS Diagnostics
                item {
                    SectionCard("إِعْدَادَاتُ الصَّوْتِ وَالنُّطْقِ الْعَرَبِي") {
                        SettingSwitchRow("تَفْعِيلُ النُّطْقِ الصَّوْتِي", settings.speechEnabled, onSetSpeechEnabled)
                        SettingSwitchRow("تَفْعِيلُ الْمُؤَثِّرَاتِ الصَّوْتِيَّة", settings.soundEffectsEnabled, onSetSoundEffectsEnabled)
                        SettingSwitchRow("النُّطْقُ التِّلْقَائِيُّ عِنْدَ فَتْحِ الْبِطَاقَة", settings.autoSpeakEnabled, onSetAutoSpeakEnabled)
                        SettingSwitchRow("اسْتِخْدَامُ الْأَرْقَامِ الْعَرَبِيَّةِ (١٢٣)", settings.useArabicIndicDigits, onSetUseArabicIndic)

                        Text("سُرْعَةُ النُّطْقِ: ${"%.2f".format(settings.speechSpeed)}x")
                        Slider(
                            value = settings.speechSpeed,
                            onValueChange = onSetSpeechSpeed,
                            valueRange = 0.7f..1.2f
                        )

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(ttsStatus.titleAr, fontWeight = FontWeight.Bold)
                                Text(ttsStatus.detailAr, style = MaterialTheme.typography.bodyMedium)
                                TextButton(onClick = onRecheckVoice) {
                                    Icon(Icons.Default.Refresh, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("إِعَادَةُ فَحْصِ حُزْمَةِ النُّطْقِ")
                                }
                            }
                        }
                    }
                }

                // 6. Local Offline Backup & Restore + Reset
                item {
                    SectionCard("النَّسْخُ الِاحْتِيَاطِيُّ وَالِاسْتِعَادَةُ (دُونَ إِنْتَرْنِت)") {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
                                    exportLauncher.launch("bustan_backup_$stamp.json")
                                },
                                modifier = Modifier.weight(1f).height(50.dp).testTag("export_backup_btn"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Default.Backup, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("تَصْدِيرُ نُسْخَة")
                            }
                            OutlinedButton(
                                onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                                modifier = Modifier.weight(1f).height(50.dp).testTag("import_backup_btn"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Default.Restore, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("اسْتِعَادَةُ نُسْخَة")
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { showResetConfirm = true },
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("reset_progress_btn"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralBerry)
                        ) {
                            Icon(Icons.Default.DeleteForever, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("إِعَادَةُ ضَبْطِ التَّقَدُّمِ بِالْكَامِل")
                        }
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("تَأْكِيدُ إِعَادَةِ الضَّبْط") },
            text = { Text("هَلْ أَنْتَ مُتَأَكِّدٌ مِنْ حَذْفِ جَمِيعِ النُّجُومِ وَسِجِلِّ التَّقَدُّمِ وَغُرْفَةِ فَرْفُور؟ لَا يُمْكِنُ التَّرَاجُعُ بَعْدَ التَّأْكِيد.") },
            confirmButton = {
                Button(
                    onClick = {
                        onResetProgress()
                        showResetConfirm = false
                        statusBanner = "تَمَّتْ إِعَادَةُ ضَبْطِ التَّقَدُّمِ بِنَجَاحٍ."
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralBerry)
                ) { Text("نَعَمْ، احْذِفْ") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("إِلْغَاء") }
            }
        )
    }

    pendingRestorePreview?.let { preview ->
        AlertDialog(
            onDismissRequest = { pendingRestorePreview = null },
            title = { Text("تَأْكِيدُ اسْتِعَادَةِ النُّسْخَةِ") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("تَمَّ التَّحَقُّقُ مِنْ سَلَامَةِ الْمَلَفِّ بِنَجَاحٍ:")
                    Text("• الْمُسْتَوَى: ${preview.activeLevel}")
                    Text("• مَجْمُوعُ النُّجُوم: ${preview.totalStars}")
                    Text("• سِجِلَّاتُ الدُّرُوس: ${preview.lessonCount}")
                    Text("• نَتَائِجُ الِاخْتِبَارَات: ${preview.quizCount}")
                    Spacer(Modifier.height(4.dp))
                    Text("سَيَتِمُّ اسْتِبْدَالُ الْبَيَانَاتِ الْحَالِيَّةِ عِنْدَ التَّأْكِيد.", color = CoralBerry)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onRestoreBackup(preview) {
                        pendingRestorePreview = null
                        statusBanner = "تَمَّتِ اسْتِعَادَةُ النُّسْخَةِ الِاحْتِيَاطِيَّةِ بِنَجَاحٍ!"
                    }
                }) { Text("تَأْكِيدُ الِاسْتِعَادَة") }
            },
            dismissButton = {
                TextButton(onClick = { pendingRestorePreview = null }) { Text("إِلْغَاء") }
            }
        )
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, SoftOutline, RoundedCornerShape(22.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = BustanTeal)
            content()
        }
    }
}

@Composable
private fun MetricMiniBox(label: String, value: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.width(104.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = BustanTeal)
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun SettingSwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
