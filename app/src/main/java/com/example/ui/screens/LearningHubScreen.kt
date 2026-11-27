package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.content.CurriculumRepository
import com.example.data.model.CareerLevel
import com.example.data.model.KitchenObjectItem
import com.example.data.model.LevelProgress
import com.example.ui.components.FatTomPetriVisualizer
import com.example.ui.components.KitchenObjectGraphic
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
import com.example.ui.theme.SkySecondary
import com.example.ui.theme.SoftYellow
import com.example.data.model.LessonItem
import com.example.data.model.LearningTopic
import com.example.data.model.TrainingModuleConfig
import com.example.ui.theme.SoftYellowContainer
import kotlin.math.roundToInt

@Composable
fun LearningHubScreen(
    selectedLevel: CareerLevel,
    initialSubTab: Int,
    levelProgress: LevelProgress,
    dynamicModules: List<TrainingModuleConfig> = emptyList(),
    dynamicLessons: List<LessonItem> = emptyList(),
    onSelectLevel: (CareerLevel) -> Unit,
    onMarkTopicDone: (CareerLevel, String, String) -> Unit,
    onRecordFatTomLab: (CareerLevel) -> Unit
) {
    var activeTab by remember(initialSubTab) { mutableIntStateOf(initialSubTab.coerceIn(0, 3)) }
    var showStandardsSheet by remember { mutableStateOf(false) }

    val tabs = listOf(
        "Materi Level",
        "Modul A: Benda Dapur",
        "Modul B: HACCP",
        "Modul C: FAT TOM"
    )

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize()
        ) {
            // Top Header & Standards trigger
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Pusat Pembelajaran Interaktif",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Jenjang: ${selectedLevel.title}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MintPrimary
                    )
                }
                OutlinedButton(
                    onClick = { showStandardsSheet = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("standards_button")
                ) {
                    Icon(Icons.Rounded.Gavel, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("SKKNI & BPOM")
                }
            }

            // Level switcher pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CareerLevel.entries.forEach { lvl ->
                    FilterChip(
                        selected = lvl == selectedLevel,
                        onClick = { onSelectLevel(lvl) },
                        label = { Text(lvl.title) }
                    )
                }
            }

            ScrollableTabRow(
                selectedTabIndex = activeTab,
                edgePadding = 16.dp,
                containerColor = MaterialTheme.colorScheme.background
            ) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = activeTab == idx,
                        onClick = { activeTab = idx },
                        text = { Text(label, fontWeight = if (activeTab == idx) FontWeight.Bold else FontWeight.Medium) }
                    )
                }
            }

            when (activeTab) {
                0 -> LevelTopicsTab(selectedLevel, levelProgress, dynamicModules, dynamicLessons, onMarkTopicDone)
                1 -> KitchenObjectsExplorerTab()
                2 -> HaccpInteractiveTab()
                3 -> FatTomInteractiveLabTab(selectedLevel, onRecordFatTomLab)
            }
        }
    }

    if (showStandardsSheet) {
        StandardsModalDialog(
            level = selectedLevel,
            onDismiss = { showStandardsSheet = false }
        )
    }
}

@Composable
private fun LevelTopicsTab(
    level: CareerLevel,
    progress: LevelProgress,
    dynamicModules: List<TrainingModuleConfig>,
    dynamicLessons: List<LessonItem>,
    onMarkDone: (CareerLevel, String, String) -> Unit
) {
    val topics = remember(level, dynamicModules) {
        val builtin = CurriculumRepository.learningTopics.filter { it.level == level }
        val fromDb = dynamicModules
            .filter { it.levelId == level.id }
            .map { m ->
                LearningTopic(
                    id = m.id,
                    level = CareerLevel.fromId(m.levelId),
                    moduleCode = m.moduleCode,
                    title = m.title,
                    summary = m.summary,
                    whyItMatters = m.whyItMatters,
                    howToDoIt = m.howToDoIt,
                    riskIfWrong = m.riskIfWrong,
                    bpomOrSkkniRef = m.bpomOrSkkniRef
                )
            }
        if (fromDb.isEmpty()) builtin
        else {
            val map = LinkedHashMap<String, LearningTopic>()
            builtin.forEach { map[it.id] = it }
            fromDb.forEach { map[it.id] = it }
            map.values.toList()
        }
    }
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(topics, key = { it.id }) { topic ->
            var expanded by remember { mutableStateOf(false) }
            val isDone = topic.id in progress.completedModules
            val attachedLessons = remember(dynamicLessons, topic.id) {
                dynamicLessons.filter { it.moduleId == topic.id }
            }
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDone) MintContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, if (isDone) MintPrimary else MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expanded = !expanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = topic.moduleCode,
                                style = MaterialTheme.typography.labelSmall,
                                color = MintPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = topic.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Icon(
                            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Buka materi"
                        )
                    }
                    Text(topic.summary, style = MaterialTheme.typography.bodyMedium)

                    AnimatedVisibility(visible = expanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SkyContainer.copy(alpha = 0.6f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Mengapa Prosedur Ini Penting?", style = MaterialTheme.typography.labelLarge, color = OnSkyContainer, fontWeight = FontWeight.Bold)
                                    Text(topic.whyItMatters, style = MaterialTheme.typography.bodySmall, color = OnSkyContainer)
                                }
                            }
                            Text("Langkah Kerja Praktis:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            topic.howToDoIt.forEach { step ->
                                Text("• $step", style = MaterialTheme.typography.bodySmall)
                            }
                            if (attachedLessons.isNotEmpty()) {
                                Text("Lesson Tambahan (${attachedLessons.size}):", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                attachedLessons.forEach { les ->
                                    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                                        Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                                            Text("${les.contentType} • ${les.durationMinutes} mnt — ${les.title}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                            if (les.contentBody.isNotBlank()) {
                                                Text(les.contentBody, style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                    }
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = CoralContainer.copy(alpha = 0.7f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Dampak Jika Salah:", style = MaterialTheme.typography.labelLarge, color = OnCoralContainer, fontWeight = FontWeight.Bold)
                                    Text(topic.riskIfWrong, style = MaterialTheme.typography.bodySmall, color = OnCoralContainer)
                                }
                            }
                            Text(
                                text = "Referensi: ${topic.bpomOrSkkniRef}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { expanded = !expanded }) {
                            Text(if (expanded) "Tutup Detail" else "Pelajari Alasan & Langkah")
                        }
                        Button(
                            onClick = { onMarkDone(level, topic.id, topic.moduleCode) },
                            enabled = !isDone,
                            colors = ButtonDefaults.buttonColors(containerColor = MintPrimary),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isDone) "Sudah Dipahami" else "Tandai Selesai (+25 XP)")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KitchenObjectsExplorerTab() {
    var selectedCategory by remember { mutableStateOf("Semua") }
    var inspectedItem by remember { mutableStateOf<KitchenObjectItem?>(null) }
    val categories = listOf("Semua", "Peralatan Prep", "APD Kitchen", "Alat Ukur CCP", "Penyimpanan Dingin", "Penyimpanan Beku", "Bahan Berisiko Tinggi", "Sanitasi & Kimia")

    val filtered = remember(selectedCategory) {
        if (selectedCategory == "Semua") CurriculumRepository.kitchenObjects
        else CurriculumRepository.kitchenObjects.filter { it.category.contains(selectedCategory.take(6), ignoreCase = true) }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MintContainer.copy(alpha = 0.6f)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Info, null, tint = OnMintContainer)
                    Text(
                        text = "Ketuk setiap benda dapur di bawah untuk melihat visual, alasan prosedur, risiko ke pelanggan, dan cara pakai benarnya (17 Benda Nyata Modul A).",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnMintContainer
                    )
                }
            }
        }
        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }
        items(filtered, key = { it.id }) { obj ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { inspectedItem = obj }
                    .testTag("kitchen_obj_${obj.id}"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    KitchenObjectGraphic(
                        visualType = obj.visualType,
                        modifier = Modifier.size(68.dp)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(shape = RoundedCornerShape(8.dp), color = SkyContainer) {
                                Text(
                                    obj.colorBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnSkyContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(obj.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            obj.functionDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                    }
                }
            }
        }
    }

    if (inspectedItem != null) {
        val item = inspectedItem!!
        AlertDialog(
            onDismissRequest = { inspectedItem = null },
            title = { Text(item.name, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        KitchenObjectGraphic(item.visualType, modifier = Modifier.size(96.dp))
                    }
                    Text("Fungsi & Penggunaan:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Text(item.functionDesc, style = MaterialTheme.typography.bodySmall)
                    Surface(shape = RoundedCornerShape(12.dp), color = SkyContainer.copy(alpha = 0.6f)) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Alasan Prosedur (Why):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = OnSkyContainer)
                            Text(item.whyMatters, style = MaterialTheme.typography.bodySmall, color = OnSkyContainer)
                        }
                    }
                    Surface(shape = RoundedCornerShape(12.dp), color = CoralContainer.copy(alpha = 0.7f)) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Risiko Terhadap Pelanggan:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = OnCoralContainer)
                            Text(item.customerRisk, style = MaterialTheme.typography.bodySmall, color = OnCoralContainer)
                        }
                    }
                    Surface(shape = RoundedCornerShape(12.dp), color = MintContainer.copy(alpha = 0.7f)) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Praktik Terbaik di Dapur:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = OnMintContainer)
                            Text(item.correctPractice, style = MaterialTheme.typography.bodySmall, color = OnMintContainer)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { inspectedItem = null }, colors = ButtonDefaults.buttonColors(containerColor = MintPrimary)) {
                    Text("Mengerti")
                }
            }
        )
    }
}

@Composable
private fun HaccpInteractiveTab() {
    var selectedStageIdx by remember { mutableIntStateOf(3) } // Default highlight Cooking CCP
    var showPrinciples by remember { mutableStateOf(false) }
    val stages = CurriculumRepository.haccpFlowStages
    val stage = stages[selectedStageIdx]

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SkyContainer.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("7 Prinsip HACCP (Codex)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = OnSkyContainer)
                        TextButton(onClick = { showPrinciples = !showPrinciples }) {
                            Text(if (showPrinciples) "Tutup" else "Lihat 7 Prinsip")
                        }
                    }
                    AnimatedVisibility(visible = showPrinciples) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            CurriculumRepository.haccpPrinciples.forEach { (title, desc) ->
                                Surface(shape = RoundedCornerShape(12.dp), color = Color.White.copy(alpha = 0.85f)) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                        Text(desc, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Alur Proses Pangan (Ketuk Tahap untuk Analisis Hazard & CCP)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                stages.forEachIndexed { idx, item ->
                    val isSelected = idx == selectedStageIdx
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedStageIdx = idx }
                            .testTag("haccp_stage_${item.id}"),
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) (if (item.isCcp) PeachContainer else MintContainer) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) (if (item.isCcp) Color(0xFFEB7D52) else MintPrimary) else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(item.stageName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (item.isCcp) CoralContainer else SkyContainer
                            ) {
                                Text(
                                    text = if (item.isCcp) "CCP" else "PRP / OPRP",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (item.isCcp) OnCoralContainer else OnSkyContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, if (stage.isCcp) Color(0xFFEB7D52) else MintPrimary)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stage.stageName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (stage.isCcp) PeachContainer else SkyContainer
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = if (stage.isCcp) "Status: CRITICAL CONTROL POINT (CCP)" else "Status: Program Prasyarat (Bukan CCP Tunggal)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (stage.isCcp) OnPeachContainer else OnSkyContainer
                            )
                            Text(stage.ccpReason, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    HazardRow("Bahaya Biologis", stage.biologicalHazard, CoralContainer, OnCoralContainer)
                    HazardRow("Bahaya Kimia", stage.chemicalHazard, SoftYellowContainer, Color(0xFF5D4004))
                    HazardRow("Bahaya Fisik", stage.physicalHazard, LavenderContainer, OnLavenderContainer)
                    HazardRow("Risiko Cross-Contamination", stage.crossContamRisk, PeachContainer, OnPeachContainer)
                    HazardRow("Tindakan Pengendalian", stage.controlMeasure, MintContainer, OnMintContainer)
                    Text("Batas Kritis: ${stage.criticalLimit}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    Text("Monitoring: ${stage.monitoringProcedure}", style = MaterialTheme.typography.bodySmall)
                    Text("Corrective Action: ${stage.correctiveAction}", style = MaterialTheme.typography.bodySmall, color = CoralDanger, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun HazardRow(title: String, detail: String, bg: Color, fg: Color) {
    Surface(shape = RoundedCornerShape(12.dp), color = bg.copy(alpha = 0.65f), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = fg)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = fg)
        }
    }
}

@Composable
private fun FatTomInteractiveLabTab(
    level: CareerLevel,
    onRecordLab: (CareerLevel) -> Unit
) {
    var highProteinFood by remember { mutableStateOf(true) } // F
    var phValue by remember { mutableFloatStateOf(6.6f) }     // A
    var minutesExposed by remember { mutableFloatStateOf(90f) } // T (Time)
    var tempC by remember { mutableFloatStateOf(32f) }        // T (Temp)
    var oxygenOpen by remember { mutableStateOf(true) }       // O
    var highMoisture by remember { mutableStateOf(true) }     // M

    val inDangerZoneTemp = tempC in 5f..60f
    val neutralPh = phValue in 4.6f..7.5f

    // Conceptual risk index (0..100) — never hits 0 to educate that single-factor changes don't guarantee zero risk
    val riskScore = remember(highProteinFood, phValue, minutesExposed, tempC, oxygenOpen, highMoisture) {
        var score = 12
        if (highProteinFood) score += 16
        if (neutralPh) score += 18 else if (phValue in 4.0f..8.2f) score += 6
        if (inDangerZoneTemp) {
            val peakProximity = 1f - (kotlin.math.abs(tempC - 37f) / 35f).coerceIn(0f, 1f)
            score += (16 + (peakProximity * 14)).roundToInt()
        } else if (tempC > 60f) {
            score -= 6
        }
        score += ((minutesExposed / 240f) * 24f).roundToInt()
        if (highMoisture) score += 14
        if (!oxygenOpen && neutralPh && tempC > 4f && highMoisture) {
            // Anaerobic risk warning (Clostridium botulinum)
            score += 6
        }
        score.coerceIn(8, 99)
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Simulasi Pertumbuhan Mikroba (FAT TOM)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    FatTomPetriVisualizer(riskScore = riskScore, temperatureC = tempC.roundToInt())

                    val statusText = when {
                        riskScore >= 70 -> "RISIKO TINGGI: Bakteri berkembang biak sangat cepat!"
                        riskScore >= 40 -> "RISIKO SEDANG: Waspadai paparan waktu & suhu!"
                        else -> "RISIKO TERKENDALI: Tetap pantau kepatuhan seluruh faktor."
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = when {
                            riskScore >= 70 -> CoralContainer
                            riskScore >= 40 -> SoftYellowContainer
                            else -> MintContainer
                        }
                    ) {
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }

                    // Mandatory educational disclaimer
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SkyContainer.copy(alpha = 0.6f)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.WarningAmber, null, tint = OnSkyContainer, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Prinsip Penting: Mengubah satu faktor saja (misalnya kemasan vakum tanpa oksigen atau mendinginkan sebentar) TIDAK otomatis menjamin makanan aman. Pengendalian harus terpadu!",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSkyContainer
                            )
                        }
                    }
                }
            }
        }

        // Controls for F A T T O M
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // F - Food
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("F — Food (Nutrisi)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(if (highProteinFood) "Protein & karbohidrat tinggi (Ayam, Susu, Nasi)" else "Rendah protein (Gula murni / Minyak)", style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(checked = highProteinFood, onCheckedChange = { highProteinFood = it })
                    }

                    // A - Acidity
                    Column {
                        Text("A — Acidity (pH): ${"%.1f".format(phValue)} ${if (neutralPh) "(Zona Rawan 4.6–7.5)" else "(Asam/Basa menghambat sebagian bakteri)"}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Slider(value = phValue, onValueChange = { phValue = it }, valueRange = 2.0f..9.0f)
                    }

                    // T - Time
                    Column {
                        Text("T — Time (Durasi Paparan): ${minutesExposed.roundToInt()} menit", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Slider(value = minutesExposed, onValueChange = { minutesExposed = it }, valueRange = 0f..240f)
                    }

                    // T - Temperature
                    Column {
                        Text(
                            text = "T — Temperature: ${tempC.roundToInt()}°C ${if (inDangerZoneTemp) "(DANGER ZONE 5–60°C!)" else if (tempC <= 4f) "(Zona Dingin/Beku)" else "(Zona Panas Aman ≥60°C)"}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (inDangerZoneTemp) CoralDanger else MintPrimary
                        )
                        Slider(
                            value = tempC,
                            onValueChange = { tempC = it },
                            valueRange = -18f..95f,
                            colors = SliderDefaults.colors(thumbColor = if (inDangerZoneTemp) CoralDanger else MintPrimary)
                        )
                    }

                    // O - Oxygen
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("O — Oxygen (Oksigen)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(if (oxygenOpen) "Terbuka (bakteri aerob tumbuh)" else "Vakum / Kedap (waspada anaerob C. botulinum bila tidak dingin!)", style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(checked = oxygenOpen, onCheckedChange = { oxygenOpen = it })
                    }

                    // M - Moisture
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("M — Moisture (Kadar Air / Aw)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(if (highMoisture) "Tinggi (Aw > 0.85: saus, daging segar, kuah)" else "Kering (Aw < 0.85: kerupuk, tepung kering)", style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(checked = highMoisture, onCheckedChange = { highMoisture = it })
                    }

                    Button(
                        onClick = { onRecordLab(level) },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_fattom_lab_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = MintPrimary),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Science, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Selesaikan Eksperimen FAT TOM (+30 XP)")
                    }
                }
            }
        }
    }
}

@Composable
private fun StandardsModalDialog(
    level: CareerLevel,
    onDismiss: () -> Unit
) {
    val bnsp = remember(level) {
        CurriculumRepository.bnspCompetencyMaps.first { it.level == level }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Verified, null, tint = MintPrimary)
                Text("Integrasi SKKNI/BNSP & BPOM", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier.height(420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Surface(shape = RoundedCornerShape(12.dp), color = SoftYellowContainer) {
                        Text(
                            text = bnsp.skkniContext,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                item {
                    Text(bnsp.unitTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text("Elemen Kompetensi:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    bnsp.elements.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                }
                item {
                    Text("Kriteria Unjuk Kerja:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    bnsp.performanceCriteria.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                }
                item {
                    Text("Pengetahuan, Keterampilan & Sikap Kerja:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    bnsp.requiredKnowledge.forEach { Text("• [Pengetahuan] $it", style = MaterialTheme.typography.bodySmall) }
                    bnsp.requiredSkills.forEach { Text("• [Keterampilan] $it", style = MaterialTheme.typography.bodySmall) }
                    bnsp.workAttitude.forEach { Text("• [Sikap] $it", style = MaterialTheme.typography.bodySmall) }
                }
                item {
                    Text("Bukti Kompetensi:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Text(bnsp.evidenceTypes.joinToString(" • "), style = MaterialTheme.typography.bodySmall, color = MintPrimary)
                }
                item {
                    Text("Prinsip Keamanan Pangan BPOM:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                items(CurriculumRepository.bpomGuidelines) { g ->
                    Surface(shape = RoundedCornerShape(12.dp), color = SkyContainer.copy(alpha = 0.45f)) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("${g.pillar}: ${g.title}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Text(g.keyRequirement, style = MaterialTheme.typography.bodySmall)
                            Text("Contoh: ${g.practicalExample}", style = MaterialTheme.typography.bodySmall, color = OnSkyContainer)
                            Text("Sumber: ${g.sourceReference} (${g.statusNote})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = MintPrimary)) {
                Text("Tutup")
            }
        }
    )
}
