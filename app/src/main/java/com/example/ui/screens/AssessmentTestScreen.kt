package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.data.model.AssessmentQuestion
import com.example.data.model.CareerLevel
import com.example.data.model.LevelProgress
import com.example.data.model.TestAttempt
import com.example.data.model.TestType
import com.example.ui.components.VisualCueBanner
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.LavenderContainer
import com.example.ui.theme.MintContainer
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.OnCoralContainer
import com.example.ui.theme.OnLavenderContainer
import com.example.ui.theme.OnMintContainer
import com.example.ui.theme.OnPeachContainer
import com.example.ui.theme.OnSkyContainer
import com.example.ui.theme.PeachContainer
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SoftYellowContainer

@Composable
fun AssessmentTestScreen(
    selectedLevel: CareerLevel,
    initialTestType: TestType,
    passingScore: Long,
    levelProgress: LevelProgress,
    questionsProvider: (CareerLevel, TestType) -> List<AssessmentQuestion>,
    onSelectLevel: (CareerLevel) -> Unit,
    onSubmitTest: (CareerLevel, TestType, List<AssessmentQuestion>, Map<Int, Int>) -> TestAttempt,
    onOpenLearning: () -> Unit,
    onBackToReport: () -> Unit
) {
    var activeTestType by remember(initialTestType) { mutableStateOf(initialTestType) }
    var isTakingTest by remember { mutableStateOf(false) }
    var completedAttempt by remember { mutableStateOf<TestAttempt?>(null) }

    if (isTakingTest || completedAttempt != null) {
        BackHandler {
            isTakingTest = false
            completedAttempt = null
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        when {
            completedAttempt != null -> {
                TestSummaryView(
                    attempt = completedAttempt!!,
                    level = selectedLevel,
                    preTestPrevious = levelProgress.preTestScore,
                    passingScore = passingScore,
                    onGoLearn = {
                        completedAttempt = null
                        onOpenLearning()
                    },
                    onDone = {
                        completedAttempt = null
                        onBackToReport()
                    }
                )
            }
            isTakingTest -> {
                val questions = remember(selectedLevel, activeTestType) {
                    questionsProvider(selectedLevel, activeTestType)
                }
                ActiveQuizRunner(
                    level = selectedLevel,
                    testType = activeTestType,
                    questions = questions,
                    onExit = { isTakingTest = false },
                    onFinish = { answers ->
                        val result = onSubmitTest(selectedLevel, activeTestType, questions, answers)
                        isTakingTest = false
                        completedAttempt = result
                    }
                )
            }
            else -> {
                TestLauncherView(
                    selectedLevel = selectedLevel,
                    activeTestType = activeTestType,
                    passingScore = passingScore,
                    levelProgress = levelProgress,
                    onSelectLevel = onSelectLevel,
                    onSelectType = { activeTestType = it },
                    onStart = { isTakingTest = true },
                    onBack = onBackToReport
                )
            }
        }
    }
}

@Composable
private fun TestLauncherView(
    selectedLevel: CareerLevel,
    activeTestType: TestType,
    passingScore: Long,
    levelProgress: LevelProgress,
    onSelectLevel: (CareerLevel) -> Unit,
    onSelectType: (TestType) -> Unit,
    onStart: () -> Unit,
    onBack: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.widthIn(max = 840.dp).fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali") }
                Text("Pre-Test & Post-Test Kompetensi", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CareerLevel.entries.forEach { lvl ->
                    FilterChip(
                        selected = lvl == selectedLevel,
                        onClick = { onSelectLevel(lvl) },
                        label = { Text(lvl.title) }
                    )
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                TestType.entries.forEach { tt ->
                    val selected = tt == activeTestType
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSelectType(tt) },
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) MintPrimary else MaterialTheme.colorScheme.outline),
                        colors = CardDefaults.cardColors(containerColor = if (selected) MintContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(tt.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            val prev = if (tt == TestType.PRE_TEST) levelProgress.preTestScore else levelProgress.postTestScore
                            Text(
                                text = if (prev >= 0) "Skor terakhir: $prev%" else "Belum dikerjakan",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.Quiz, null, tint = MintPrimary, modifier = Modifier.size(28.dp))
                        Column {
                            Text("${activeTestType.label} — ${selectedLevel.title}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("15 Soal Berbasis Kompetensi & Visual Dapur", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Text(
                        text = if (activeTestType == TestType.PRE_TEST) {
                            "Mengukur pengetahuan awal, kesadaran food safety, serta mengidentifikasi gap kompetensi sebelum belajar."
                        } else {
                            "Mengukur peningkatan pengetahuan, pemahaman prosedur HACCP/FAT TOM, identifikasi hazard, dan keputusan kerja menggunakan soal baru yang berbeda dari Pre-Test."
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Surface(shape = RoundedCornerShape(12.dp), color = SoftYellowContainer) {
                        Text(
                            text = "Parameter ambang lulus internal saat ini: $passingScore% (dapat diatur di Profil, bukan klaim standar resmi BNSP).",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Button(
                        onClick = onStart,
                        modifier = Modifier.fillMaxWidth().height(54.dp).testTag("start_quiz_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MintPrimary)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Mulai ${activeTestType.label} (15 Soal)")
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveQuizRunner(
    level: CareerLevel,
    testType: TestType,
    questions: List<AssessmentQuestion>,
    onExit: () -> Unit,
    onFinish: (Map<Int, Int>) -> Unit
) {
    var currentIndex by remember { mutableIntStateOf(0) }
    val selectedAnswers = remember { mutableStateMapOf<Int, Int>() }
    var checkedCurrent by remember { mutableStateOf(false) }

    val q = questions[currentIndex]
    val currentPick = selectedAnswers[currentIndex]

    LazyColumn(
        modifier = Modifier.widthIn(max = 840.dp).fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onExit) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Keluar Tes") }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${testType.label} • ${level.title}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("Soal ${currentIndex + 1} dari ${questions.size}", style = MaterialTheme.typography.bodySmall)
                }
                Surface(shape = RoundedCornerShape(10.dp), color = LavenderContainer) {
                    Text(
                        q.domain.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = OnLavenderContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            LinearProgressIndicator(
                progress = { (currentIndex + 1f) / questions.size.coerceAtLeast(1) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(8.dp)),
                color = MintPrimary
            )
        }

        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(shape = RoundedCornerShape(8.dp), color = SkyContainer) {
                            Text(
                                q.format.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSkyContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Surface(shape = RoundedCornerShape(8.dp), color = MintContainer) {
                            Text(
                                q.topicTag,
                                style = MaterialTheme.typography.labelSmall,
                                color = OnMintContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    if (!q.visualCue.isNullOrBlank()) {
                        VisualCueBanner(q.visualCue)
                    }

                    Text(q.prompt, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                    q.options.forEachIndexed { optIdx, optText ->
                        val isPicked = currentPick == optIdx
                        val isCorrectOpt = optIdx == q.correctIndex
                        val bg = when {
                            checkedCurrent && isCorrectOpt -> MintContainer
                            checkedCurrent && isPicked && !isCorrectOpt -> CoralContainer
                            isPicked -> SkyContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !checkedCurrent) { selectedAnswers[currentIndex] = optIdx }
                                .testTag("quiz_opt_$optIdx"),
                            shape = RoundedCornerShape(14.dp),
                            color = bg,
                            border = if (isPicked) BorderStroke(1.5.dp, MintPrimary) else null
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (checkedCurrent && (isPicked || isCorrectOpt)) {
                                    Icon(
                                        imageVector = if (isCorrectOpt) Icons.Rounded.CheckCircle else Icons.Rounded.Close,
                                        contentDescription = null,
                                        tint = if (isCorrectOpt) MintPrimary else CoralDanger,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(optText, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    if (checkedCurrent) {
                        val isRight = currentPick == q.correctIndex
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isRight) MintContainer else CoralContainer
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = if (isRight) "Jawaban Benar!" else "Belum Tepat — Pelajari Alasannya:",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isRight) OnMintContainer else OnCoralContainer
                                )
                                Text(q.explanation, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = "Prinsip: ${q.foodSafetyPrinciple}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!checkedCurrent) {
                            Button(
                                onClick = { checkedCurrent = true },
                                enabled = currentPick != null,
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("check_answer_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = MintPrimary),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Periksa Jawaban")
                            }
                        } else {
                            Button(
                                onClick = {
                                    if (currentIndex < questions.lastIndex) {
                                        currentIndex++
                                        checkedCurrent = false
                                    } else {
                                        onFinish(selectedAnswers.toMap())
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("next_question_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = MintPrimary),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(if (currentIndex < questions.lastIndex) "Soal Berikutnya" else "Selesaikan & Lihat Hasil")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TestSummaryView(
    attempt: TestAttempt,
    level: CareerLevel,
    preTestPrevious: Long,
    passingScore: Long,
    onGoLearn: () -> Unit,
    onDone: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.widthIn(max = 840.dp).fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (attempt.passed) MintContainer.copy(alpha = 0.7f) else SoftYellowContainer
                )
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (attempt.passed) "LULUS AMBANG KOMPETENSI (${attempt.scorePercent}%)" else "PERLU PENGUATAN MATERI (${attempt.scorePercent}%)",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${TestType.fromId(attempt.testType).label} • ${level.title} • ${attempt.correctCount}/${attempt.totalQuestions} Benar",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (attempt.testType == TestType.POST_TEST.id && preTestPrevious >= 0) {
                        val delta = attempt.scorePercent - preTestPrevious
                        val sign = if (delta >= 0) "+" else ""
                        Text(
                            text = "Peningkatan Pengetahuan vs Pre-Test: $sign$delta%",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MintPrimary
                        )
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Surface(shape = RoundedCornerShape(16.dp), color = SkyContainer, modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Identifikasi Hazard", style = MaterialTheme.typography.labelSmall, color = OnSkyContainer)
                        Text("${attempt.hazardScore}%", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = OnSkyContainer)
                    }
                }
                Surface(shape = RoundedCornerShape(16.dp), color = PeachContainer, modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Pengambilan Keputusan", style = MaterialTheme.typography.labelSmall, color = OnPeachContainer)
                        Text("${attempt.decisionScore}%", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = OnPeachContainer)
                    }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Gap Kompetensi & Rekomendasi Belajar", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    if (attempt.weakTopics.isEmpty()) {
                        Text("Seluruh topik pada sesi ini dikuasai dengan sangat baik!", style = MaterialTheme.typography.bodySmall, color = MintPrimary)
                    } else {
                        attempt.weakTopics.forEach { topic ->
                            Text("• Perlu penguatan: $topic", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Text(
                        text = if (attempt.scorePercent < passingScore) {
                            "Rekomendasi: Pelajari kembali Modul A/B/C pada topik di atas, jalankan simulasi kasus, lalu ikuti Post-Test."
                        } else {
                            "Rekomendasi: Lanjutkan praktik simulasi & observasi langsung oleh Leader Cook / Trainer."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onGoLearn, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp)) {
                    Text("Buka Modul Belajar")
                }
                Button(
                    onClick = onDone,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MintPrimary),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Lihat Rapor Lengkap")
                }
            }
        }
    }
}
