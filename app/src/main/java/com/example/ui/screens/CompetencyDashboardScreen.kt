package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.content.CurriculumRepository
import com.example.data.model.CareerLevel
import com.example.data.model.LevelProgress
import com.example.data.model.TestType
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.LavenderAccent
import com.example.ui.theme.LavenderContainer
import com.example.ui.theme.MintContainer
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.OnCoralContainer
import com.example.ui.theme.OnLavenderContainer
import com.example.ui.theme.OnMintContainer
import com.example.ui.theme.OnPeachContainer
import com.example.ui.theme.OnSkyContainer
import com.example.ui.theme.OnSoftYellowContainer
import com.example.ui.theme.PeachContainer
import com.example.ui.theme.PeachTertiary
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SkySecondary
import com.example.ui.theme.SoftYellow
import com.example.ui.theme.SoftYellowContainer
import com.example.ui.viewmodel.DashboardAggregate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompetencyDashboardScreen(
    data: DashboardAggregate,
    selectedLevel: CareerLevel,
    onSelectLevel: (CareerLevel) -> Unit,
    onOpenTest: (TestType) -> Unit,
    onOpenLearning: () -> Unit,
    onOpenSimulation: () -> Unit
) {
    val progress = data.progressByLevel[selectedLevel.id] ?: LevelProgress(levelId = selectedLevel.id)
    val levelAttempts = remember(data.testAttempts, selectedLevel) {
        data.testAttempts.filter { it.levelId == selectedLevel.id }
    }
    val levelSims = remember(data.simulationLogs, selectedLevel) {
        data.simulationLogs.filter { it.levelId == selectedLevel.id }
    }
    val matchingTrainerEval = remember(data.trainerAssessments, selectedLevel) {
        data.trainerAssessments.firstOrNull { it.targetLevelId == selectedLevel.id }
    }
    val bnspMap = remember(selectedLevel) {
        CurriculumRepository.bnspCompetencyMaps.firstOrNull { it.level == selectedLevel }
    }
    var showCertificateDialog by remember { mutableStateOf(false) }

    val passing = data.profile.passingScore
    val knowledgeDelta = if (progress.preTestScore >= 0 && progress.postTestScore >= 0) {
        progress.postTestScore - progress.preTestScore
    } else null

    val hasTrainerPass = matchingTrainerEval?.recommendation == "SIAP_NAIK_LEVEL"
    val multiFactorReady = progress.postTestScore >= passing &&
        progress.simulationScore >= passing &&
        progress.completedSimulations.size >= 2 &&
        progress.completedModules.size >= 2

    val nextCareerSuggestion = when {
        !multiFactorReady -> "Selesaikan Post-Test (≥$passing%), minimal 2 simulasi dapur, dan modul inti pada jenjang ${selectedLevel.title}."
        matchingTrainerEval == null -> "Hasil digital memenuhi syarat! Lanjutkan observasi praktik langsung oleh Leader Cook / Trainer untuk validasi sikap kerja & konsistensi."
        !hasTrainerPass -> "Ikuti sesi coaching & remedial dari catatan Trainer agar siap promosi ke jenjang berikutnya."
        selectedLevel == CareerLevel.COOK_HELPER -> "Direkomendasikan siap melangkah ke Level 2: Cook (Food Production & HACCP)."
        selectedLevel == CareerLevel.COOK -> "Direkomendasikan siap melangkah ke Level 3: Leader Cook (Kitchen Leadership & Audit)."
        else -> "Siap menjadi mentor/coach internal bagi Cook Helper & Cook di operasional restoran."
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Rapor Kompetensi & Roadmap Karier",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${data.profile.displayName} • ${data.profile.positionTitle} • Ambang Internal $passing%",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Level Switcher
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CareerLevel.entries.forEach { lvl ->
                        FilterChip(
                            selected = lvl == selectedLevel,
                            onClick = { onSelectLevel(lvl) },
                            label = { Text(lvl.title) },
                            modifier = Modifier.testTag("report_level_${lvl.id}")
                        )
                    }
                }
            }

            // Pre-Test vs Post-Test + Delta Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Evaluasi Pengetahuan (${selectedLevel.title})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            ReadinessBadge(status = progress.readinessStatus)
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = SkyContainer,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Pre-Test Awal", style = MaterialTheme.typography.labelSmall, color = OnSkyContainer)
                                    Text(
                                        text = if (progress.preTestScore >= 0) "${progress.preTestScore}%" else "Belum",
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = OnSkyContainer
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MintContainer,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Post-Test Akhir", style = MaterialTheme.typography.labelSmall, color = OnMintContainer)
                                    Text(
                                        text = if (progress.postTestScore >= 0) "${progress.postTestScore}%" else "Belum",
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = OnMintContainer
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if ((knowledgeDelta ?: 0L) >= 0L) SoftYellowContainer else CoralContainer,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Peningkatan", style = MaterialTheme.typography.labelSmall)
                                    Text(
                                        text = when {
                                            knowledgeDelta == null -> "-"
                                            knowledgeDelta >= 0 -> "+$knowledgeDelta%"
                                            else -> "$knowledgeDelta%"
                                        },
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if ((knowledgeDelta ?: 0L) >= 0L) OnSoftYellowContainer else OnCoralContainer
                                    )
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = { onOpenTest(TestType.PRE_TEST) },
                                modifier = Modifier.weight(1f).testTag("launch_pretest_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.Quiz, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Pre-Test")
                            }
                            Button(
                                onClick = { onOpenTest(TestType.POST_TEST) },
                                modifier = Modifier.weight(1f).testTag("launch_posttest_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = MintPrimary),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.TrendingUp, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Post-Test")
                            }
                        }
                    }
                }
            }

            // 6 Competency Domain Breakdown
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Profil Skor per Dimensi Kompetensi",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        CompetencyMeter("Food Safety & Higiene", progress.foodSafetyScore, MintPrimary)
                        CompetencyMeter("Penerapan HACCP & CCP", progress.haccpScore, SkySecondary)
                        CompetencyMeter("Kontrol Mikroba FAT TOM", progress.fatTomScore, PeachTertiary)
                        CompetencyMeter("Identifikasi Hazard", progress.hazardScore, LavenderAccent)
                        CompetencyMeter("Pengambilan Keputusan Kerja", progress.decisionScore, SoftYellow)
                        CompetencyMeter("Skor Simulasi Interaktif", progress.simulationScore, MintPrimary)
                    }
                }
            }

            // Mastered vs Weak Competencies
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Pemetaan Penguasaan & Gap Belajar",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Materi selesai: ${progress.completedModules.size} topik • Simulasi selesai: ${progress.completedSimulations.size} skenario",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (progress.weakCompetencies.isEmpty()) {
                            Surface(shape = RoundedCornerShape(14.dp), color = MintContainer) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, null, tint = MintPrimary)
                                    Text(
                                        text = "Belum ada catatan gap kompetensi. Lakukan Pre-Test / Post-Test untuk pemetaan detail.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnMintContainer
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "Topik yang perlu penguatan:",
                                style = MaterialTheme.typography.labelLarge,
                                color = CoralDanger
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                progress.weakCompetencies.forEach { gap ->
                                    Surface(shape = RoundedCornerShape(10.dp), color = CoralContainer) {
                                        Text(
                                            text = gap,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OnCoralContainer,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(onClick = onOpenLearning, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                                    Icon(Icons.Rounded.MenuBook, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Review Modul")
                                }
                                OutlinedButton(onClick = onOpenSimulation, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                                    Icon(Icons.Rounded.Science, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Latihan Kasus")
                                }
                            }
                        }
                    }
                }
            }

            // Multi-Factor Career Progression Roadmap (Cook Helper -> Cook -> Leader Cook)
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Route, null, tint = MintPrimary)
                            Text(
                                text = "Roadmap Kesiapan Naik Level (Multi-Faktor)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Kesiapan naik level tidak ditentukan oleh skor kuis saja, melainkan gabungan Knowledge (Post-Test), Skill Simulasi, Penyelesaian Modul, Sikap Kerja, serta Observasi Langsung Supervisor/Trainer.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        CareerLevel.entries.forEach { lvl ->
                            val lp = data.progressByLevel[lvl.id] ?: LevelProgress(levelId = lvl.id)
                            val eval = data.trainerAssessments.firstOrNull { it.targetLevelId == lvl.id }
                            val isCurrent = lvl == selectedLevel
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectLevel(lvl) },
                                shape = RoundedCornerShape(16.dp),
                                color = if (isCurrent) MintContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceVariant,
                                border = if (isCurrent) BorderStroke(1.5.dp, MintPrimary) else null
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Jenjang ${lvl.orderIndex}: ${lvl.title}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        ReadinessBadge(status = lp.readinessStatus)
                                    }
                                    Text(
                                        text = "Post-Test: ${if (lp.postTestScore >= 0) "${lp.postTestScore}%" else "-"} • Simulasi: ${lp.simulationScore}% (${lp.completedSimulations.size}/2+) • Modul: ${lp.completedModules.size} • Observasi Trainer: ${eval?.overallScore?.let { "$it% (${eval.recommendation.replace("_", " ")})" } ?: "Belum dinilai"}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }

                        Surface(shape = RoundedCornerShape(14.dp), color = SkyContainer) {
                            Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Rekomendasi Pengembangan Berikutnya",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = OnSkyContainer
                                )
                                Text(
                                    text = nextCareerSuggestion,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSkyContainer
                                )
                            }
                        }
                    }
                }
            }

            // Internal Certificate Card
            item {
                val isEligible = progress.certificateIssued || multiFactorReady
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isEligible) SoftYellowContainer else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.5.dp, if (isEligible) SoftYellow else MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = if (isEligible) OnSoftYellowContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(30.dp)
                            )
                            Column {
                                Text(
                                    text = "Sertifikat Penyelesaian Internal",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isEligible) {
                                        "Terbit untuk jenjang ${selectedLevel.title}!"
                                    } else {
                                        "Syarat terbit: Post-Test ≥$passing%, Simulasi ≥$passing% (min. 2 kasus), & min. 2 modul selesai."
                                    },
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        Button(
                            onClick = { showCertificateDialog = true },
                            modifier = Modifier.fillMaxWidth().testTag("view_certificate_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isEligible) MintPrimary else MaterialTheme.colorScheme.secondary
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Verified, null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (isEligible) "Tampilkan Sertifikat Internal" else "Lihat Pratinjau Syarat Sertifikat")
                        }
                    }
                }
            }

            // BNSP / SKKNI Mapping Context Card
            if (bnspMap != null) {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = LavenderContainer.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = bnspMap.unitTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = OnLavenderContainer
                            )
                            Text(
                                text = bnspMap.skkniContext,
                                style = MaterialTheme.typography.bodySmall,
                                color = OnLavenderContainer
                            )
                            Text("Bukti Kompetensi Pendukung:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            bnspMap.evidenceTypes.forEach { ev ->
                                Text("• $ev", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            // History Log
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.History, null, tint = MintPrimary)
                    Text(
                        text = "Riwayat Tes & Simulasi (${selectedLevel.title})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (levelAttempts.isEmpty() && levelSims.isEmpty()) {
                item {
                    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                        Text(
                            text = "Belum ada riwayat tes atau simulasi pada jenjang ini.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.fillMaxWidth().padding(16.dp)
                        )
                    }
                }
            } else {
                items(levelAttempts.take(5)) { attempt ->
                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = TestType.fromId(attempt.testType).label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${attempt.correctCount}/${attempt.totalQuestions} benar • Hazard ${attempt.hazardScore}% • Keputusan ${attempt.decisionScore}%",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (attempt.passed) MintContainer else SoftYellowContainer
                            ) {
                                Text(
                                    text = "${attempt.scorePercent}%",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                items(levelSims.take(5)) { sim ->
                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = sim.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Kualitas: ${sim.decisionQuality.replace("_", " ")} • ${sim.notes}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(shape = RoundedCornerShape(10.dp), color = PeachContainer) {
                                Text(
                                    text = "${sim.scorePercent}%",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = OnPeachContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCertificateDialog) {
        InternalCertificateDialog(
            staffName = data.profile.displayName,
            positionTitle = data.profile.positionTitle,
            level = selectedLevel,
            progress = progress,
            passingScore = passing,
            isIssued = progress.certificateIssued || multiFactorReady,
            onDismiss = { showCertificateDialog = false }
        )
    }
}

@Composable
private fun CompetencyMeter(label: String, score: Long, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
            Text("$score%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = color)
        }
        LinearProgressIndicator(
            progress = { (score / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(8.dp)),
            color = color
        )
    }
}

@Composable
private fun ReadinessBadge(status: String) {
    val (bg, fg, label) = when (status) {
        "DIREKOMENDASIKAN" -> Triple(MintContainer, OnMintContainer, "Direkomendasikan")
        "SIAP_OBSERVASI" -> Triple(SkyContainer, OnSkyContainer, "Siap Observasi")
        "PERLU_COACHING" -> Triple(SoftYellowContainer, OnSoftYellowContainer, "Perlu Coaching")
        else -> Triple(CoralContainer, OnCoralContainer, "Belum Siap")
    }
    Surface(shape = RoundedCornerShape(10.dp), color = bg) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun InternalCertificateDialog(
    staffName: String,
    positionTitle: String,
    level: CareerLevel,
    progress: LevelProgress,
    passingScore: Long,
    isIssued: Boolean,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.WorkspacePremium, null, tint = MintPrimary)
                Text("Sertifikat Penyelesaian Internal")
            }
        },
        text = {
            Surface(
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(2.dp, if (isIssued) MintPrimary else MaterialTheme.colorScheme.outline),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(MintContainer.copy(alpha = 0.5f), Color.White)
                            )
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isIssued) "DIBERIKAN KEPADA:" else "STATUS: BELUM TERBIT (PRATINJAU)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isIssued) MintPrimary else CoralDanger
                    )
                    Text(
                        text = staffName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$positionTitle • Jenjang ${level.title}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    HorizontalDivider()
                    Text(
                        text = "Post-Test: ${if (progress.postTestScore >= 0) "${progress.postTestScore}%" else "-"} (Target ≥$passingScore%) • Simulasi: ${progress.simulationScore}% (${progress.completedSimulations.size}/2 kasus) • Modul: ${progress.completedModules.size}/2+",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (!isIssued) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.ErrorOutline, null, tint = CoralDanger, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Lengkapi syarat Post-Test, minimal 2 simulasi, dan 2 modul untuk mengesahkan sertifikat internal ini.",
                                style = MaterialTheme.typography.bodySmall,
                                color = CoralDanger
                            )
                        }
                    }
                    Surface(shape = RoundedCornerShape(10.dp), color = SoftYellowContainer) {
                        Text(
                            text = "Disclaimer: Sertifikat ini merupakan bukti penyelesaian pelatihan internal DapurSiap Academy berbasis prinsip BNSP/SKKNI & BPOM, bukan sertifikat kompetensi resmi BNSP/LSP.",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSoftYellowContainer,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tutup") }
        }
    )
}
