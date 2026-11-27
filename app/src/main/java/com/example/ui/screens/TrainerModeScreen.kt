package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.SupervisorAccount
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import com.example.data.model.CustomAssessment
import com.example.data.model.LevelProgress
import com.example.data.model.TrainerAssessment
import com.example.ui.theme.CoralContainer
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
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SoftYellowContainer
import com.example.ui.viewmodel.DashboardAggregate
import kotlin.math.roundToLong

@Composable
fun TrainerModeScreen(
    data: DashboardAggregate,
    selectedLevel: CareerLevel,
    onSaveTrainerAssessment: (TrainerAssessment) -> Unit,
    onCreateCustomAssessment: (CustomAssessment) -> Unit
) {
    var activeTab by remember { mutableIntStateOf(0) }
    var editingAssessment by remember { mutableStateOf<TrainerAssessment?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = activeTab,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                text = { Text("Observasi 8 Dimensi") },
                icon = { Icon(Icons.Rounded.FactCheck, null, modifier = Modifier.size(18.dp)) }
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                text = { Text("Buat Asesmen") },
                icon = { Icon(Icons.Rounded.Create, null, modifier = Modifier.size(18.dp)) }
            )
            Tab(
                selected = activeTab == 2,
                onClick = { activeTab = 2 },
                text = { Text("Perbandingan & Hasil") },
                icon = { Icon(Icons.Rounded.CompareArrows, null, modifier = Modifier.size(18.dp)) }
            )
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            when (activeTab) {
                0 -> TrainerObservationTab(
                    initialLevel = selectedLevel,
                    customAssessments = data.customAssessments,
                    editingAssessment = editingAssessment,
                    onCancelEdit = { editingAssessment = null },
                    onSave = { assessment ->
                        onSaveTrainerAssessment(assessment)
                        editingAssessment = null
                    }
                )
                1 -> CustomAssessmentCreatorTab(
                    initialLevel = selectedLevel,
                    existingCustom = data.customAssessments,
                    onCreate = onCreateCustomAssessment
                )
                else -> TrainerResultsAndComparisonTab(
                    data = data,
                    onEditAssessment = { item ->
                        editingAssessment = item
                        activeTab = 0
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TrainerObservationTab(
    initialLevel: CareerLevel,
    customAssessments: List<CustomAssessment>,
    editingAssessment: TrainerAssessment?,
    onCancelEdit: () -> Unit,
    onSave: (TrainerAssessment) -> Unit
) {
    var targetLevel by remember(editingAssessment) {
        mutableStateOf(
            editingAssessment?.targetLevelId?.let { CareerLevel.fromId(it) } ?: initialLevel
        )
    }
    var candidateName by remember(editingAssessment) {
        mutableStateOf(editingAssessment?.candidateName ?: "")
    }
    var candidatePosition by remember(editingAssessment) {
        mutableStateOf(editingAssessment?.candidatePosition ?: initialLevel.title)
    }

    var knowledgeScore by remember(editingAssessment) { mutableFloatStateOf((editingAssessment?.knowledgeScore ?: 80L).toFloat()) }
    var skillScore by remember(editingAssessment) { mutableFloatStateOf((editingAssessment?.skillScore ?: 80L).toFloat()) }
    var attitudeScore by remember(editingAssessment) { mutableFloatStateOf((editingAssessment?.attitudeScore ?: 85L).toFloat()) }
    var complianceScore by remember(editingAssessment) { mutableFloatStateOf((editingAssessment?.complianceScore ?: 80L).toFloat()) }
    var foodSafetyScore by remember(editingAssessment) { mutableFloatStateOf((editingAssessment?.foodSafetyBehaviorScore ?: 85L).toFloat()) }
    var accuracyScore by remember(editingAssessment) { mutableFloatStateOf((editingAssessment?.accuracyScore ?: 80L).toFloat()) }
    var consistencyScore by remember(editingAssessment) { mutableFloatStateOf((editingAssessment?.consistencyScore ?: 80L).toFloat()) }
    var decisionScore by remember(editingAssessment) { mutableFloatStateOf((editingAssessment?.decisionMakingScore ?: 80L).toFloat()) }

    val passedCriteria = remember(editingAssessment) {
        mutableStateListOf<String>().apply {
            if (editingAssessment != null) addAll(editingAssessment.passedCriteria)
        }
    }
    val remedialModules = remember(editingAssessment) {
        mutableStateListOf<String>().apply {
            if (editingAssessment != null) addAll(editingAssessment.remedialModules)
        }
    }
    var coachingNotes by remember(editingAssessment) {
        mutableStateOf(editingAssessment?.coachingNotes ?: "")
    }
    var recommendation by remember(editingAssessment) {
        mutableStateOf(editingAssessment?.recommendation ?: "PERLU_COACHING")
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    val overall = (
        (knowledgeScore + skillScore + attitudeScore + complianceScore +
            foodSafetyScore + accuracyScore + consistencyScore + decisionScore) / 8f
        ).roundToLong().coerceIn(0L, 100L)

    val checklistItems = remember(targetLevel, customAssessments) {
        val base = CurriculumRepository.bnspCompetencyMaps
            .firstOrNull { it.level == targetLevel }
            ?.performanceCriteria
            .orEmpty()
        val extra = customAssessments
            .filter { it.targetLevelId == targetLevel.id }
            .flatMap { it.criteriaList }
        (base + extra).distinct().take(15)
    }

    val levelTopics = remember(targetLevel) {
        CurriculumRepository.learningTopics.filter { it.level == targetLevel }
    }

    LazyColumn(
        modifier = Modifier
            .widthIn(max = 840.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = LavenderContainer.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Rounded.SupervisorAccount, null, tint = OnLavenderContainer, modifier = Modifier.size(28.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (editingAssessment == null) {
                                "Mode Trainer, Chef & Assessor — Evaluasi Praktik"
                            } else {
                                "Mengedit Catatan Observasi: ${editingAssessment.candidateName}"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = OnLavenderContainer
                        )
                        Text(
                            text = "Nilai kandidat lintas 8 dimensi kompetensi: Knowledge, Skill, Attitude, Compliance, Perilaku Food Safety, Akurasi, Konsistensi, & Keputusan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnLavenderContainer
                        )
                    }
                    if (editingAssessment != null) {
                        OutlinedButton(onClick = onCancelEdit) { Text("Baru") }
                    }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Identitas Kandidat & Target Jenjang", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = candidateName,
                        onValueChange = { candidateName = it },
                        label = { Text("Nama Staf yang Dinilai") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("trainer_candidate_name")
                    )
                    OutlinedTextField(
                        value = candidatePosition,
                        onValueChange = { candidatePosition = it },
                        label = { Text("Posisi Saat Ini") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("trainer_candidate_position")
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CareerLevel.entries.forEach { lvl ->
                            FilterChip(
                                selected = lvl == targetLevel,
                                onClick = {
                                    targetLevel = lvl
                                    if (editingAssessment == null) candidatePosition = lvl.title
                                },
                                label = { Text(lvl.title) }
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("8 Dimensi Penilaian Kompetensi", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Surface(shape = RoundedCornerShape(10.dp), color = MintContainer) {
                            Text(
                                text = "Rata-rata: $overall%",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = OnMintContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    DimensionSlider("1. Knowledge (Pemahaman Prosedur)", knowledgeScore) { knowledgeScore = it }
                    DimensionSlider("2. Skill (Keterampilan Teknis Dapur)", skillScore) { skillScore = it }
                    DimensionSlider("3. Attitude (Sikap & Tanggung Jawab)", attitudeScore) { attitudeScore = it }
                    DimensionSlider("4. Kepatuhan SOP & Regulasi", complianceScore) { complianceScore = it }
                    DimensionSlider("5. Perilaku Food Safety Harian", foodSafetyScore) { foodSafetyScore = it }
                    DimensionSlider("6. Akurasi Resep, Takaran & Suhu", accuracyScore) { accuracyScore = it }
                    DimensionSlider("7. Konsistensi Mutu & Kecepatan", consistencyScore) { consistencyScore = it }
                    DimensionSlider("8. Pengambilan Keputusan Saat Sibuk", decisionScore) { decisionScore = it }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Checklist Observasi Praktik Dapur", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    checklistItems.forEach { crit ->
                        val checked = crit in passedCriteria
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (checked) passedCriteria.remove(crit) else passedCriteria.add(crit)
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = if (checked) MintContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = if (checked) MintPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(crit, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    HorizontalDivider()
                    Text("Tetapkan Modul Remedial (Jika Perlu):", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        levelTopics.forEach { topic ->
                            val picked = topic.title in remedialModules
                            FilterChip(
                                selected = picked,
                                onClick = {
                                    if (picked) remedialModules.remove(topic.title)
                                    else if (remedialModules.size < 20) remedialModules.add(topic.title)
                                },
                                label = { Text(topic.title.take(36)) }
                            )
                        }
                    }

                    Text("Keputusan Rekomendasi Assessor:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    val recOptions = listOf(
                        "SIAP_NAIK_LEVEL" to "Siap Naik Level",
                        "PERLU_COACHING" to "Perlu Coaching",
                        "REMEDIAL_WAJIB" to "Remedial Wajib"
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        recOptions.forEach { (key, label) ->
                            FilterChip(
                                selected = recommendation == key,
                                onClick = { recommendation = key },
                                label = { Text(label) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = coachingNotes,
                        onValueChange = { if (it.length <= 1000) coachingNotes = it },
                        label = { Text("Catatan Coaching & Rencana Tindak Lanjut") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("trainer_coaching_notes")
                    )

                    if (validationError != null) {
                        Text(validationError ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }

                    Button(
                        onClick = {
                            if (candidateName.isBlank() || candidatePosition.isBlank()) {
                                validationError = "Nama kandidat dan posisi wajib diisi."
                                return@Button
                            }
                            validationError = null
                            onSave(
                                TrainerAssessment(
                                    id = editingAssessment?.id ?: "",
                                    candidateName = candidateName.trim().take(80),
                                    candidatePosition = candidatePosition.trim().take(60),
                                    targetLevelId = targetLevel.id,
                                    knowledgeScore = knowledgeScore.roundToLong().coerceIn(0L, 100L),
                                    skillScore = skillScore.roundToLong().coerceIn(0L, 100L),
                                    attitudeScore = attitudeScore.roundToLong().coerceIn(0L, 100L),
                                    complianceScore = complianceScore.roundToLong().coerceIn(0L, 100L),
                                    foodSafetyBehaviorScore = foodSafetyScore.roundToLong().coerceIn(0L, 100L),
                                    accuracyScore = accuracyScore.roundToLong().coerceIn(0L, 100L),
                                    consistencyScore = consistencyScore.roundToLong().coerceIn(0L, 100L),
                                    decisionMakingScore = decisionScore.roundToLong().coerceIn(0L, 100L),
                                    overallScore = overall,
                                    recommendation = recommendation,
                                    coachingNotes = coachingNotes.trim().take(1000),
                                    remedialModules = remedialModules.toList().take(20),
                                    passedCriteria = passedCriteria.toList().take(20)
                                )
                            )
                            if (editingAssessment == null) {
                                candidateName = ""
                                coachingNotes = ""
                                passedCriteria.clear()
                                remedialModules.clear()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_trainer_assessment_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = MintPrimary),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.AssignmentTurnedIn, null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (editingAssessment == null) "Simpan Hasil Observasi" else "Perbarui Hasil Observasi")
                    }
                }
            }
        }
    }
}

@Composable
private fun DimensionSlider(label: String, value: Float, onValueChange: (Float) -> Unit) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
            Text("${value.roundToLong()}%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MintPrimary)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 40f..100f,
            steps = 11,
            colors = SliderDefaults.colors(thumbColor = MintPrimary, activeTrackColor = MintPrimary)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomAssessmentCreatorTab(
    initialLevel: CareerLevel,
    existingCustom: List<CustomAssessment>,
    onCreate: (CustomAssessment) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var targetLevel by remember { mutableStateOf(initialLevel) }
    var competencyUnit by remember { mutableStateOf("") }
    var focusArea by remember { mutableStateOf("FOOD_SAFETY") }
    var passingScore by remember { mutableFloatStateOf(80f) }
    var newCriterion by remember { mutableStateOf("") }
    val criteriaList = remember {
        mutableStateListOf(
            "Mencuci tangan 6 langkah sebelum menyentuh bahan siap saji",
            "Mengukur suhu inti produk dengan probe terkalibrasi"
        )
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.widthIn(max = 840.dp).fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Buat Instrumen Asesmen Kustom", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = "Trainer / Chef dapat membuat checklist asesmen khusus per outlet atau unit kompetensi SKKNI/BPOM.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = title,
                        onValueChange = { if (it.length <= 120) title = it },
                        label = { Text("Judul Asesmen (mis. Audit Chiller Pagi)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("custom_assessment_title")
                    )
                    OutlinedTextField(
                        value = competencyUnit,
                        onValueChange = { if (it.length <= 140) competencyUnit = it },
                        label = { Text("Unit Kompetensi / Standar Acuan") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("custom_assessment_unit")
                    )
                    Text("Target Jenjang:", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CareerLevel.entries.forEach { lvl ->
                            FilterChip(
                                selected = lvl == targetLevel,
                                onClick = { targetLevel = lvl },
                                label = { Text(lvl.title) }
                            )
                        }
                    }
                    Text("Fokus Area:", style = MaterialTheme.typography.labelLarge)
                    val focusOptions = listOf(
                        "FOOD_SAFETY" to "Food Safety",
                        "HACCP" to "HACCP & CCP",
                        "FAT_TOM" to "FAT TOM & Suhu",
                        "BPOM_COMPLIANCE" to "Kepatuhan BPOM"
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        focusOptions.forEach { (key, label) ->
                            FilterChip(
                                selected = focusArea == key,
                                onClick = { focusArea = key },
                                label = { Text(label) }
                            )
                        }
                    }
                    Text("Ambang Kelulusan Instrumen: ${passingScore.roundToLong()}%", style = MaterialTheme.typography.labelLarge)
                    Slider(
                        value = passingScore,
                        onValueChange = { passingScore = it },
                        valueRange = 50f..100f,
                        steps = 9
                    )

                    Text("Daftar Kriteria Observasi (maks 15):", style = MaterialTheme.typography.labelLarge)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newCriterion,
                            onValueChange = { newCriterion = it },
                            label = { Text("Tambah butir kriteria...") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = {
                                if (newCriterion.isNotBlank() && criteriaList.size < 15) {
                                    criteriaList.add(newCriterion.trim())
                                    newCriterion = ""
                                }
                            }
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Tambah Kriteria")
                        }
                    }
                    criteriaList.forEachIndexed { idx, crit ->
                        Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${idx + 1}. $crit", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                IconButton(onClick = { criteriaList.removeAt(idx) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Hapus", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    if (errorMsg != null) {
                        Text(errorMsg ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }

                    Button(
                        onClick = {
                            if (title.trim().length < 2 || competencyUnit.trim().length < 2) {
                                errorMsg = "Judul asesmen dan unit kompetensi minimal 2 karakter."
                                return@Button
                            }
                            errorMsg = null
                            onCreate(
                                CustomAssessment(
                                    title = title.trim().take(120),
                                    targetLevelId = targetLevel.id,
                                    competencyUnit = competencyUnit.trim().take(140),
                                    focusArea = focusArea,
                                    passingScore = passingScore.roundToLong().coerceIn(50L, 100L),
                                    criteriaList = criteriaList.toList().take(15)
                                )
                            )
                            title = ""
                            competencyUnit = ""
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("create_custom_assessment_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = MintPrimary),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Simpan Instrumen Asesmen")
                    }
                }
            }
        }

        if (existingCustom.isNotEmpty()) {
            item {
                Text("Daftar Instrumen Asesmen Tersimpan (${existingCustom.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            items(existingCustom) { custom ->
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(custom.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Surface(shape = RoundedCornerShape(8.dp), color = SkyContainer) {
                                Text(
                                    CareerLevel.fromId(custom.targetLevelId).title,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnSkyContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text("${custom.competencyUnit} • Fokus: ${custom.focusArea} • Lulus: ${custom.passingScore}%", style = MaterialTheme.typography.bodySmall)
                        custom.criteriaList.forEach { item ->
                            Text("• $item", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrainerResultsAndComparisonTab(
    data: DashboardAggregate,
    onEditAssessment: (TrainerAssessment) -> Unit
) {
    LazyColumn(
        modifier = Modifier.widthIn(max = 840.dp).fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Perbandingan Kesiapan Antar Level", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    CareerLevel.entries.forEach { lvl ->
                        val lp = data.progressByLevel[lvl.id] ?: LevelProgress(levelId = lvl.id)
                        val avgTrainer = data.trainerAssessments
                            .filter { it.targetLevelId == lvl.id }
                            .takeIf { it.isNotEmpty() }
                            ?.map { it.overallScore }
                            ?.average()
                            ?.roundToLong()

                        Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                            Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(lvl.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        lp.readinessStatus.replace("_", " "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MintPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = "Pre: ${if (lp.preTestScore >= 0) "${lp.preTestScore}%" else "-"} | Post: ${if (lp.postTestScore >= 0) "${lp.postTestScore}%" else "-"} | Simulasi: ${lp.simulationScore}% | Rata Observasi Trainer: ${avgTrainer?.let { "$it%" } ?: "-"}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                if (lp.weakCompetencies.isNotEmpty()) {
                                    Text(
                                        text = "Gap utama: ${lp.weakCompetencies.take(3).joinToString(", ")}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OnCoralContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Hasil Observasi & Coaching Kandidat (${data.trainerAssessments.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (data.trainerAssessments.isEmpty()) {
            item {
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                    Text(
                        text = "Belum ada catatan observasi Trainer. Buka tab 'Observasi 8 Dimensi' untuk menilai kandidat.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.fillMaxWidth().padding(16.dp)
                    )
                }
            }
        } else {
            items(data.trainerAssessments, key = { it.id.ifBlank { it.candidateName + it.overallScore } }) { eval ->
                val (badgeBg, badgeFg, recLabel) = when (eval.recommendation) {
                    "SIAP_NAIK_LEVEL" -> Triple(MintContainer, OnMintContainer, "Siap Naik Level")
                    "REMEDIAL_WAJIB" -> Triple(CoralContainer, OnCoralContainer, "Remedial Wajib")
                    else -> Triple(SoftYellowContainer, OnSoftYellowContainer, "Perlu Coaching")
                }
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(eval.candidateName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "${eval.candidatePosition} → Target ${CareerLevel.fromId(eval.targetLevelId).title}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(shape = RoundedCornerShape(10.dp), color = badgeBg) {
                                Text(
                                    "$recLabel (${eval.overallScore}%)",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = badgeFg,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = "K:${eval.knowledgeScore} • S:${eval.skillScore} • A:${eval.attitudeScore} • SOP:${eval.complianceScore} • FS:${eval.foodSafetyBehaviorScore} • Akurasi:${eval.accuracyScore} • Konsistensi:${eval.consistencyScore} • Keputusan:${eval.decisionMakingScore}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (eval.coachingNotes.isNotBlank()) {
                            Surface(shape = RoundedCornerShape(10.dp), color = PeachContainer.copy(alpha = 0.6f)) {
                                Text(
                                    text = "Catatan Coaching: ${eval.coachingNotes}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnPeachContainer,
                                    modifier = Modifier.fillMaxWidth().padding(10.dp)
                                )
                            }
                        }

                        if (eval.remedialModules.isNotEmpty()) {
                            Text(
                                text = "Remedial: ${eval.remedialModules.joinToString(" • ")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        OutlinedButton(
                            onClick = { onEditAssessment(eval) },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.Edit, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Perbarui Observasi / Coaching")
                        }
                    }
                }
            }
        }
    }
}
