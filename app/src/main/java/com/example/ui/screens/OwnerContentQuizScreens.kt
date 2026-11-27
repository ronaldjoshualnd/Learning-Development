package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CareerLevel
import com.example.data.model.CompetencyDomain
import com.example.data.model.LessonItem
import com.example.data.model.QuestionFormat
import com.example.data.model.QuizConfig
import com.example.data.model.QuizQuestionConfig
import com.example.data.model.TestType
import com.example.data.model.TrainingModuleConfig
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.MintContainer
import com.example.ui.theme.OnMintContainer
import com.example.ui.theme.OnSkyContainer
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SoftYellowContainer
import com.example.ui.viewmodel.OwnerControlUiState
import kotlin.math.roundToLong

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OwnerModulesLessonsSection(
    state: OwnerControlUiState,
    onSaveModule: (TrainingModuleConfig) -> Unit,
    onDeleteModule: (TrainingModuleConfig) -> Unit,
    onSaveLesson: (LessonItem) -> Unit,
    onDeleteLesson: (LessonItem) -> Unit
) {
    var levelFilter by remember { mutableStateOf("ALL") }
    var editingModule by remember { mutableStateOf<TrainingModuleConfig?>(null) }
    var deletingModule by remember { mutableStateOf<TrainingModuleConfig?>(null) }
    var editingLesson by remember { mutableStateOf<LessonItem?>(null) }
    var deletingLesson by remember { mutableStateOf<LessonItem?>(null) }

    val filteredModules = remember(state.modules, levelFilter) {
        state.modules
            .filter { levelFilter == "ALL" || it.levelId == levelFilter }
            .sortedBy { it.orderIndex }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Materi Training & Lesson", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("${state.modules.size} modul • ${state.lessons.size} lesson (video/teks/gambar/simulasi)", style = MaterialTheme.typography.bodySmall)
                }
                Button(
                    onClick = { editingModule = TrainingModuleConfig(orderIndex = state.modules.size.toLong()) },
                    modifier = Modifier.testTag("add_module_button")
                ) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Tambah Modul")
                }
            }
        }

        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = levelFilter == "ALL", onClick = { levelFilter = "ALL" }, label = { Text("Semua Level") })
                CareerLevel.entries.forEach { lvl ->
                    FilterChip(
                        selected = levelFilter == lvl.id,
                        onClick = { levelFilter = lvl.id },
                        label = { Text(lvl.title) }
                    )
                }
            }
        }

        items(filteredModules, key = { it.id }) { mod ->
            var expanded by remember { mutableStateOf(false) }
            val moduleLessons = remember(state.lessons, mod.id) {
                state.lessons.filter { it.moduleId == mod.id }.sortedBy { it.orderIndex }
            }

            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(shape = RoundedCornerShape(6.dp), color = SkyContainer) {
                                    Text(
                                        text = "${mod.moduleCode} • ${mod.department}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OnSkyContainer,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (mod.status == "PUBLISHED") MintContainer else SoftYellowContainer
                                ) {
                                    Text(
                                        text = mod.status,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OnMintContainer,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(mod.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(mod.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { editingModule = mod }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit Modul")
                        }
                        IconButton(onClick = { deletingModule = mod }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Hapus Modul", tint = CoralDanger)
                        }
                        Icon(
                            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Lihat Lessons"
                        )
                    }

                    AnimatedVisibility(visible = expanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Daftar Lesson (${moduleLessons.size})", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                TextButton(onClick = {
                                    editingLesson = LessonItem(moduleId = mod.id, orderIndex = (moduleLessons.size + 1).toLong())
                                }) {
                                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Tambah Lesson")
                                }
                            }
                            moduleLessons.forEach { les ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${les.contentType} • ${les.durationMinutes} mnt", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                            Text(les.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        }
                                        IconButton(onClick = { editingLesson = les }) {
                                            Icon(Icons.Rounded.Edit, contentDescription = "Edit Lesson", modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { deletingLesson = les }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Hapus Lesson", tint = CoralDanger, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingModule?.let { initial ->
        ModuleEditorDialog(
            initial = initial,
            departments = state.departments.map { it.name }.ifEmpty { listOf("Kitchen", "Service", "Cashier", "Bar") },
            onDismiss = { editingModule = null },
            onSave = {
                onSaveModule(it)
                editingModule = null
            }
        )
    }

    deletingModule?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingModule = null },
            icon = { Icon(Icons.Rounded.Warning, null, tint = CoralDanger) },
            title = { Text("Hapus Modul Training?") },
            text = { Text("Menghapus modul '${target.title}' akan membuat auto-backup dan tercatat di Audit Log.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteModule(target)
                        deletingModule = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralDanger)
                ) { Text("Hapus Modul") }
            },
            dismissButton = { TextButton(onClick = { deletingModule = null }) { Text("Batal") } }
        )
    }

    editingLesson?.let { initial ->
        LessonEditorDialog(
            initial = initial,
            onDismiss = { editingLesson = null },
            onSave = {
                onSaveLesson(it)
                editingLesson = null
            }
        )
    }

    deletingLesson?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingLesson = null },
            title = { Text("Hapus Lesson?") },
            text = { Text("Hapus lesson '${target.title}'?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteLesson(target)
                        deletingLesson = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralDanger)
                ) { Text("Hapus") }
            },
            dismissButton = { TextButton(onClick = { deletingLesson = null }) { Text("Batal") } }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ModuleEditorDialog(
    initial: TrainingModuleConfig,
    departments: List<String>,
    onDismiss: () -> Unit,
    onSave: (TrainingModuleConfig) -> Unit
) {
    var code by remember { mutableStateOf(initial.moduleCode) }
    var title by remember { mutableStateOf(initial.title) }
    var levelId by remember { mutableStateOf(initial.levelId) }
    var dept by remember { mutableStateOf(initial.department) }
    var summary by remember { mutableStateOf(initial.summary) }
    var why by remember { mutableStateOf(initial.whyItMatters) }
    var stepsRaw by remember { mutableStateOf(initial.howToDoIt.joinToString("\n")) }
    var risk by remember { mutableStateOf(initial.riskIfWrong) }
    var ref by remember { mutableStateOf(initial.bpomOrSkkniRef) }
    var published by remember { mutableStateOf(initial.status != "DRAFT") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id.isBlank()) "Tambah Modul Training" else "Edit Modul Training") },
        text = {
            LazyColumn(
                modifier = Modifier.height(430.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    OutlinedTextField(code, { code = it }, label = { Text("Kode Modul (mis. MODUL A-1)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(title, { title = it }, label = { Text("Judul Modul") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                item {
                    Text("Jenjang Target", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CareerLevel.entries.forEach { lvl ->
                            FilterChip(selected = levelId == lvl.id, onClick = { levelId = lvl.id }, label = { Text(lvl.title) })
                        }
                    }
                    Text("Departemen", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        departments.forEach { d ->
                            FilterChip(selected = dept == d, onClick = { dept = d }, label = { Text(d) })
                        }
                    }
                }
                item {
                    OutlinedTextField(summary, { summary = it }, label = { Text("Ringkasan Materi") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(why, { why = it }, label = { Text("Mengapa Penting?") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(stepsRaw, { stepsRaw = it }, label = { Text("Langkah Praktis (1 baris per langkah)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(risk, { risk = it }, label = { Text("Risiko Jika Salah") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(ref, { ref = it }, label = { Text("Referensi BPOM / SKKNI") }, modifier = Modifier.fillMaxWidth())
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Publikasikan ke Karyawan (PUBLISHED)")
                        Switch(published, { published = it })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val steps = stepsRaw.lines().map { it.trim() }.filter { it.isNotBlank() }
                    onSave(
                        initial.copy(
                            moduleCode = code,
                            title = title,
                            levelId = levelId,
                            department = dept,
                            summary = summary,
                            whyItMatters = why,
                            howToDoIt = steps,
                            riskIfWrong = risk,
                            bpomOrSkkniRef = ref,
                            status = if (published) "PUBLISHED" else "DRAFT"
                        )
                    )
                },
                enabled = title.isNotBlank()
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LessonEditorDialog(
    initial: LessonItem,
    onDismiss: () -> Unit,
    onSave: (LessonItem) -> Unit
) {
    var title by remember { mutableStateOf(initial.title) }
    var contentType by remember { mutableStateOf(initial.contentType) }
    var body by remember { mutableStateOf(initial.contentBody) }
    var mediaUrl by remember { mutableStateOf(initial.mediaUrl) }
    var duration by remember { mutableStateOf(initial.durationMinutes.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id.isBlank()) "Tambah Lesson" else "Edit Lesson") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Judul Lesson") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("TEXT", "VIDEO", "IMAGE", "SIMULATION").forEach { t ->
                        FilterChip(selected = contentType == t, onClick = { contentType = t }, label = { Text(t) })
                    }
                }
                OutlinedTextField(body, { body = it }, label = { Text("Isi / Panduan Lesson") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(mediaUrl, { mediaUrl = it }, label = { Text("URL Video/Gambar (opsional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(duration, { duration = it }, label = { Text("Estimasi Durasi (menit)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        initial.copy(
                            title = title,
                            contentType = contentType,
                            contentBody = body,
                            mediaUrl = mediaUrl,
                            durationMinutes = duration.toLongOrNull() ?: 10L
                        )
                    )
                },
                enabled = title.isNotBlank()
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OwnerQuizzesQuestionsSection(
    state: OwnerControlUiState,
    onSaveQuiz: (QuizConfig) -> Unit,
    onDeleteQuiz: (QuizConfig) -> Unit,
    onSaveQuestion: (QuizQuestionConfig) -> Unit,
    onDeleteQuestion: (QuizQuestionConfig) -> Unit,
    onSyncBuiltin: (CareerLevel, TestType, String) -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) }
    var selectedLevel by remember { mutableStateOf(CareerLevel.COOK_HELPER) }
    var selectedType by remember { mutableStateOf(TestType.PRE_TEST) }
    var editingQuiz by remember { mutableStateOf<QuizConfig?>(null) }
    var deletingQuiz by remember { mutableStateOf<QuizConfig?>(null) }
    var editingQuestion by remember { mutableStateOf<QuizQuestionConfig?>(null) }
    var deletingQuestion by remember { mutableStateOf<QuizQuestionConfig?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = subTab) {
            Tab(selected = subTab == 0, onClick = { subTab = 0 }, text = { Text("Paket Ujian (${state.quizzes.size})") })
            Tab(selected = subTab == 1, onClick = { subTab = 1 }, text = { Text("Bank Soal (${state.questions.size})") })
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (subTab == 0) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Konfigurasi Pre-test & Post-test", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Button(onClick = { editingQuiz = QuizConfig() }, modifier = Modifier.testTag("add_quiz_button")) {
                            Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Buat Ujian")
                        }
                    }
                }
                items(state.quizzes, key = { it.id }) { quiz ->
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(quiz.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "${quiz.testType} • Level: ${quiz.levelId} • Lulus: ${quiz.passingScore}% • ${quiz.timeLimitMinutes} mnt",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            IconButton(onClick = { editingQuiz = quiz }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit Ujian")
                            }
                            IconButton(onClick = { deletingQuiz = quiz }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Hapus Ujian", tint = CoralDanger)
                            }
                        }
                    }
                }
            } else {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            CareerLevel.entries.forEach { lvl ->
                                FilterChip(selected = selectedLevel == lvl, onClick = { selectedLevel = lvl }, label = { Text(lvl.title) })
                            }
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TestType.entries.forEach { tt ->
                                FilterChip(selected = selectedType == tt, onClick = { selectedType = tt }, label = { Text(tt.label) })
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = {
                                    val quizId = state.quizzes.firstOrNull { it.levelId == selectedLevel.id && it.testType == selectedType.id }?.id.orEmpty()
                                    onSyncBuiltin(selectedLevel, selectedType, quizId)
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Sync, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Impor Soal Bawaan")
                            }
                            Button(
                                onClick = {
                                    editingQuestion = QuizQuestionConfig(
                                        levelId = selectedLevel.id,
                                        testType = selectedType.id
                                    )
                                },
                                modifier = Modifier.weight(1f).testTag("add_question_button")
                            ) {
                                Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Tambah Soal")
                            }
                        }
                    }
                }
                val filteredQuestions = state.questions.filter {
                    it.levelId == selectedLevel.id && it.testType == selectedType.id
                }
                items(filteredQuestions, key = { it.id }) { q ->
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${q.domain} • ${q.topicTag}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                Row {
                                    IconButton(onClick = { editingQuestion = q }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit Soal", modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { deletingQuestion = q }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Hapus Soal", tint = CoralDanger, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            Text(q.prompt, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            q.options.forEachIndexed { idx, opt ->
                                val prefix = if (idx.toLong() == q.correctIndex) "[BENAR] " else "• "
                                Text("$prefix$opt", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }

    editingQuiz?.let { initial ->
        var title by remember { mutableStateOf(initial.title) }
        var levelId by remember { mutableStateOf(initial.levelId) }
        var testType by remember { mutableStateOf(initial.testType) }
        var passing by remember { mutableFloatStateOf(initial.passingScore.toFloat()) }
        var minutes by remember { mutableStateOf(initial.timeLimitMinutes.toString()) }

        AlertDialog(
            onDismissRequest = { editingQuiz = null },
            title = { Text(if (initial.id.isBlank()) "Buat Paket Ujian" else "Edit Paket Ujian") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("Judul Ujian") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CareerLevel.entries.forEach { lvl ->
                            FilterChip(selected = levelId == lvl.id, onClick = { levelId = lvl.id }, label = { Text(lvl.title) })
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TestType.entries.forEach { tt ->
                            FilterChip(selected = testType == tt.id, onClick = { testType = tt.id }, label = { Text(tt.label) })
                        }
                    }
                    Text("Nilai Lulus: ${passing.roundToLong()}%", style = MaterialTheme.typography.labelLarge)
                    Slider(passing, { passing = it }, valueRange = 50f..100f)
                    OutlinedTextField(minutes, { minutes = it }, label = { Text("Batas Waktu (menit)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveQuiz(initial.copy(title = title, levelId = levelId, testType = testType, passingScore = passing.roundToLong(), timeLimitMinutes = minutes.toLongOrNull() ?: 20L))
                        editingQuiz = null
                    },
                    enabled = title.isNotBlank()
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { editingQuiz = null }) { Text("Batal") } }
        )
    }

    deletingQuiz?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingQuiz = null },
            title = { Text("Hapus Paket Ujian?") },
            text = { Text("Menghapus '${target.title}' membuat backup otomatis & tercatat di Audit Log.") },
            confirmButton = {
                Button(onClick = { onDeleteQuiz(target); deletingQuiz = null }, colors = ButtonDefaults.buttonColors(containerColor = CoralDanger)) { Text("Hapus") }
            },
            dismissButton = { TextButton(onClick = { deletingQuiz = null }) { Text("Batal") } }
        )
    }

    editingQuestion?.let { initial ->
        QuestionEditorDialog(
            initial = initial,
            onDismiss = { editingQuestion = null },
            onSave = {
                onSaveQuestion(it)
                editingQuestion = null
            }
        )
    }

    deletingQuestion?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingQuestion = null },
            title = { Text("Hapus Soal?") },
            text = { Text("Yakin hapus soal '${target.prompt.take(60)}'?") },
            confirmButton = {
                Button(onClick = { onDeleteQuestion(target); deletingQuestion = null }, colors = ButtonDefaults.buttonColors(containerColor = CoralDanger)) { Text("Hapus") }
            },
            dismissButton = { TextButton(onClick = { deletingQuestion = null }) { Text("Batal") } }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuestionEditorDialog(
    initial: QuizQuestionConfig,
    onDismiss: () -> Unit,
    onSave: (QuizQuestionConfig) -> Unit
) {
    var prompt by remember { mutableStateOf(initial.prompt) }
    var topicTag by remember { mutableStateOf(initial.topicTag.ifBlank { "Food Safety" }) }
    var domain by remember { mutableStateOf(initial.domain) }
    var opt0 by remember { mutableStateOf(initial.options.getOrElse(0) { "" }) }
    var opt1 by remember { mutableStateOf(initial.options.getOrElse(1) { "" }) }
    var opt2 by remember { mutableStateOf(initial.options.getOrElse(2) { "" }) }
    var opt3 by remember { mutableStateOf(initial.options.getOrElse(3) { "" }) }
    var correctIdx by remember { mutableIntStateOf(initial.correctIndex.toInt().coerceIn(0, 3)) }
    var explanation by remember { mutableStateOf(initial.explanation) }
    var principle by remember { mutableStateOf(initial.foodSafetyPrinciple) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id.isBlank()) "Tambah Soal Ujian" else "Edit Soal Ujian") },
        text = {
            LazyColumn(modifier = Modifier.height(430.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    OutlinedTextField(prompt, { prompt = it }, label = { Text("Pertanyaan (min 4 karakter)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(topicTag, { topicTag = it }, label = { Text("Topik (mis. Danger Zone)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CompetencyDomain.entries.forEach { d ->
                            FilterChip(selected = domain == d.name, onClick = { domain = d.name }, label = { Text(d.label) })
                        }
                    }
                }
                item {
                    Text("Opsi Jawaban (pilih tombol radio untuk jawaban benar)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    listOf(
                        0 to (opt0 to { v: String -> opt0 = v }),
                        1 to (opt1 to { v: String -> opt1 = v }),
                        2 to (opt2 to { v: String -> opt2 = v }),
                        3 to (opt3 to { v: String -> opt3 = v })
                    ).forEach { (idx, pair) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = correctIdx == idx, onClick = { correctIdx = idx })
                            OutlinedTextField(
                                value = pair.first,
                                onValueChange = pair.second,
                                label = { Text("Opsi ${idx + 1}") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                item {
                    OutlinedTextField(explanation, { explanation = it }, label = { Text("Penjelasan Jawaban") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(principle, { principle = it }, label = { Text("Prinsip Keamanan Pangan") }, modifier = Modifier.fillMaxWidth())
                }
            }
        },
        confirmButton = {
            val opts = listOf(opt0, opt1, opt2, opt3).filter { it.isNotBlank() }
            Button(
                onClick = {
                    onSave(
                        initial.copy(
                            prompt = prompt,
                            topicTag = topicTag,
                            domain = domain,
                            format = QuestionFormat.MULTIPLE_CHOICE.name,
                            options = opts,
                            correctIndex = correctIdx.toLong().coerceIn(0L, (opts.size - 1).coerceAtLeast(0).toLong()),
                            explanation = explanation,
                            foodSafetyPrinciple = principle
                        )
                    )
                },
                enabled = prompt.length >= 4 && opts.size >= 2
            ) { Text("Simpan Soal") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
