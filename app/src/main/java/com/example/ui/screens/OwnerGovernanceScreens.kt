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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import com.example.data.model.DatabaseBackup
import com.example.data.model.RoleDefinition
import com.example.data.model.RolePermissions
import com.example.data.model.SystemSettingDocument
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.LavenderContainer
import com.example.ui.theme.MintContainer
import com.example.ui.theme.OnCoralContainer
import com.example.ui.theme.OnLavenderContainer
import com.example.ui.theme.OnMintContainer
import com.example.ui.theme.OnPeachContainer
import com.example.ui.theme.OnSkyContainer
import com.example.ui.theme.PeachContainer
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SoftYellowContainer
import com.example.ui.viewmodel.OwnerControlUiState
import kotlin.math.roundToLong

// --- 6. Laporan & Analitik ---
@Composable
fun OwnerAnalyticsSection(state: OwnerControlUiState) {
    val totalAttempts = state.quizResults.size
    val avgScore = remember(state.quizResults) {
        if (state.quizResults.isEmpty()) 0 else state.quizResults.map { it.scorePercent }.average().toInt()
    }
    val passRate = remember(state.quizResults) {
        if (state.quizResults.isEmpty()) 0 else (state.quizResults.count { it.passed } * 100) / state.quizResults.size
    }

    val outletSummary = remember(state.outlets, state.users, state.quizResults) {
        state.outlets.map { outlet ->
            val staffCount = state.users.count { it.outletId == outlet.id }
            val results = state.quizResults.filter { it.outletId == outlet.id }
            val avg = if (results.isEmpty()) 0 else results.map { it.scorePercent }.average().toInt()
            Triple(outlet.name, staffCount, avg to results.size)
        }
    }

    val deptSummary = remember(state.departments, state.users, state.quizResults) {
        val deptNames = state.departments.map { it.name }.ifEmpty { listOf("Kitchen", "Service", "Cashier", "Bar") }
        deptNames.map { dept ->
            val staffCount = state.users.count { it.department.equals(dept, ignoreCase = true) }
            val results = state.quizResults.filter { it.department.equals(dept, ignoreCase = true) }
            val avg = if (results.isEmpty()) 0 else results.map { it.scorePercent }.average().toInt()
            Triple(dept, staffCount, avg to results.size)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Laporan & Analitik Restoran", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Statistik real-time dari ujian dan progres seluruh outlet", style = MaterialTheme.typography.bodySmall)
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AnalyticsMetricCard("Rata-rata Nilai", "$avgScore%", MintContainer, OnMintContainer, Modifier.weight(1f))
                AnalyticsMetricCard("Tingkat Lulus", "$passRate%", SkyContainer, OnSkyContainer, Modifier.weight(1f))
                AnalyticsMetricCard("Total Ujian", "$totalAttempts", PeachContainer, OnPeachContainer, Modifier.weight(1f))
            }
        }

        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Performa per Outlet", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    if (outletSummary.isEmpty()) {
                        Text("Belum ada data outlet.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        outletSummary.forEach { (name, staffCount, scoreAndCount) ->
                            val (avg, count) = scoreAndCount
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("$name ($staffCount staf)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                    Text("$avg% ($count tes)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                                LinearProgressIndicator(
                                    progress = { (avg / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(6.dp))
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Performa per Departemen", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    deptSummary.forEach { (dept, staffCount, scoreAndCount) ->
                        val (avg, count) = scoreAndCount
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("$dept ($staffCount staf)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                Text("$avg% ($count tes)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            LinearProgressIndicator(
                                progress = { (avg / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(6.dp))
                            )
                        }
                    }
                }
            }
        }

        item {
            Text("Riwayat Hasil Ujian Terbaru", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }

        if (state.quizResults.isEmpty()) {
            item {
                Text("Belum ada karyawan yang menyelesaikan Pre-test atau Post-test.", style = MaterialTheme.typography.bodySmall)
            }
        } else {
            items(state.quizResults.take(20), key = { it.id }) { res ->
                Card(
                    shape = MaterialTheme.shapes.small,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(res.userName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${res.testType} • ${res.levelId} • ${res.department}", style = MaterialTheme.typography.bodySmall)
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (res.passed) MintContainer else CoralContainer
                        ) {
                            Text(
                                text = "${res.scorePercent}%",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (res.passed) OnMintContainer else OnCoralContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalyticsMetricCard(title: String, value: String, bg: Color, fg: Color, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = bg)) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = fg)
            Text(title, style = MaterialTheme.typography.labelSmall, color = fg)
        }
    }
}

// --- 7. Desain & Tampilan ---
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OwnerDesignAppearanceSection(
    state: OwnerControlUiState,
    onSaveTheme: (SystemSettingDocument) -> Unit
) {
    val current = state.themeConfig
    var brandName by remember(current.brandName) { mutableStateOf(current.brandName) }
    var ccTitle by remember(current.controlCenterTitle) { mutableStateOf(current.controlCenterTitle) }
    var heroTitle by remember(current.heroTitle) { mutableStateOf(current.heroTitle) }
    var heroSubtitle by remember(current.heroSubtitle) { mutableStateOf(current.heroSubtitle) }
    var palette by remember(current.primaryPalette) { mutableStateOf(current.primaryPalette) }
    var radius by remember(current.cardRadiusDp) { mutableFloatStateOf(current.cardRadiusDp.toFloat()) }
    var darkDefault by remember(current.darkModeDefault) { mutableStateOf(current.darkModeDefault) }

    val palettes = listOf(
        "MINT" to Color(0xFF1E8E76),
        "OCEAN" to Color(0xFF0E7490),
        "TERRACOTTA" to Color(0xFFC2410C),
        "INDIGO" to Color(0xFF4338CA),
        "SLATE" to Color(0xFF334155)
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Desain & Tampilan Aplikasi", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Ubah branding, teks hero, palet warna & gaya kartu secara langsung", style = MaterialTheme.typography.bodySmall)
        }

        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(brandName, { brandName = it }, label = { Text("Nama Brand Header") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(ccTitle, { ccTitle = it }, label = { Text("Judul Control Center") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(heroTitle, { heroTitle = it }, label = { Text("Judul Banner Utama") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(heroSubtitle, { heroSubtitle = it }, label = { Text("Subjudul Overview") }, modifier = Modifier.fillMaxWidth())

                    Text("Palet Warna Utama", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        palettes.forEach { (key, swatch) ->
                            val selected = palette == key
                            FilterChip(
                                selected = selected,
                                onClick = { palette = key },
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(swatch)
                                    )
                                },
                                label = { Text(key) }
                            )
                        }
                    }

                    Text("Radius Sudut Kartu: ${radius.roundToLong()} dp", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Slider(value = radius, onValueChange = { radius = it }, valueRange = 8f..30f)

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Mode Gelap (Dark Mode)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Text("Terapkan tema gelap di seluruh aplikasi", style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(checked = darkDefault, onCheckedChange = { darkDefault = it })
                    }

                    Button(
                        onClick = {
                            onSaveTheme(
                                current.copy(
                                    brandName = brandName,
                                    controlCenterTitle = ccTitle,
                                    heroTitle = heroTitle,
                                    heroSubtitle = heroSubtitle,
                                    primaryPalette = palette,
                                    cardRadiusDp = radius.roundToLong(),
                                    darkModeDefault = darkDefault
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth().testTag("save_theme_button")
                    ) {
                        Icon(Icons.Rounded.Save, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Terapkan Desain ke Seluruh Aplikasi")
                    }
                }
            }
        }
    }
}

// --- 8. Role & Permissions ---
@Composable
fun OwnerRolePermissionsSection(
    state: OwnerControlUiState,
    onSaveRole: (RoleDefinition, RolePermissions) -> Unit,
    onDeleteRole: (RoleDefinition) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var deletingRole by remember { mutableStateOf<RoleDefinition?>(null) }
    val permMap = remember(state.rolePermissionsList) {
        state.rolePermissionsList.associateBy { it.roleKey.ifBlank { it.id } }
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
                    Text("Role & Permissions", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Buat role baru & atur izin akses (divalidasi di Firestore Rules)", style = MaterialTheme.typography.bodySmall)
                }
                Button(onClick = { showCreateDialog = true }, modifier = Modifier.testTag("add_role_button")) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Role Baru")
                }
            }
        }

        items(state.roles, key = { it.roleKey.ifBlank { it.id } }) { roleDef ->
            val key = roleDef.roleKey.ifBlank { roleDef.id }
            val isOwnerRole = key == "OWNER"
            val currentPerm = permMap[key] ?: RolePermissions.defaultForRole(key)
            var draftPerm by remember(currentPerm) { mutableStateOf(currentPerm) }

            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, if (isOwnerRole) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("$key • ${roleDef.name}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(roleDef.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (isOwnerRole) {
                            Icon(Icons.Rounded.Lock, contentDescription = "OWNER Protected", tint = MaterialTheme.colorScheme.primary)
                        } else if (!roleDef.systemProtected) {
                            IconButton(onClick = { deletingRole = roleDef }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Hapus Role", tint = CoralDanger)
                            }
                        }
                    }

                    if (isOwnerRole) {
                        Surface(shape = RoundedCornerShape(10.dp), color = MintContainer) {
                            Text(
                                text = "OWNER memiliki Full Access mutlak pada seluruh fitur & tidak dapat dihapus atau dibatasi.",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnMintContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    } else {
                        PermissionToggleRow("Kelola User (CRUD)", draftPerm.usersCrud) { draftPerm = draftPerm.copy(usersCrud = it) }
                        PermissionToggleRow("Kelola Outlet & Dept", draftPerm.outletsCrud) { draftPerm = draftPerm.copy(outletsCrud = it) }
                        PermissionToggleRow("Kelola Materi & Jenjang", draftPerm.modulesCrud) { draftPerm = draftPerm.copy(modulesCrud = it) }
                        PermissionToggleRow("Kelola Soal & Ujian", draftPerm.quizzesCrud) { draftPerm = draftPerm.copy(quizzesCrud = it) }
                        PermissionToggleRow("Lihat Laporan & Analitik", draftPerm.reportsView) { draftPerm = draftPerm.copy(reportsView = it) }
                        PermissionToggleRow("Ubah Desain Aplikasi", draftPerm.designConfig) { draftPerm = draftPerm.copy(designConfig = it) }
                        PermissionToggleRow("Kelola Role", draftPerm.rolesCrud) { draftPerm = draftPerm.copy(rolesCrud = it) }
                        PermissionToggleRow("Atur Permissions", draftPerm.permissionsConfig) { draftPerm = draftPerm.copy(permissionsConfig = it) }
                        PermissionToggleRow("Backup & Restore DB", draftPerm.backupRestore) { draftPerm = draftPerm.copy(backupRestore = it) }
                        PermissionToggleRow("System Settings", draftPerm.systemSettings) { draftPerm = draftPerm.copy(systemSettings = it) }
                        PermissionToggleRow("Lihat Audit Log", draftPerm.auditLogView) { draftPerm = draftPerm.copy(auditLogView = it) }

                        Button(
                            onClick = { onSaveRole(roleDef, draftPerm) },
                            modifier = Modifier.fillMaxWidth().testTag("save_perm_$key")
                        ) {
                            Text("Simpan Izin Role $key")
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var roleKey by remember { mutableStateOf("") }
        var roleName by remember { mutableStateOf("") }
        var roleDesc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Buat Role Baru") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(roleKey, { roleKey = it.uppercase() }, label = { Text("Kode Role (mis. AUDITOR)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(roleName, { roleName = it }, label = { Text("Nama Role") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(roleDesc, { roleDesc = it }, label = { Text("Deskripsi Tugas") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleaned = roleKey.trim().uppercase().replace(" ", "_")
                        onSaveRole(
                            RoleDefinition(roleKey = cleaned, name = roleName, description = roleDesc, systemProtected = false),
                            RolePermissions(roleKey = cleaned, reportsView = true)
                        )
                        showCreateDialog = false
                    },
                    enabled = roleKey.isNotBlank() && roleName.isNotBlank()
                ) { Text("Buat Role") }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text("Batal") } }
        )
    }

    deletingRole?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingRole = null },
            title = { Text("Hapus Role '${target.roleKey}'?") },
            text = { Text("Role kustom ini akan dihapus permanen.") },
            confirmButton = {
                Button(onClick = { onDeleteRole(target); deletingRole = null }, colors = ButtonDefaults.buttonColors(containerColor = CoralDanger)) { Text("Hapus") }
            },
            dismissButton = { TextButton(onClick = { deletingRole = null }) { Text("Batal") } }
        )
    }
}

@Composable
private fun PermissionToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

// --- 9. System Settings + Backup & Restore ---
@Composable
fun OwnerSystemSettingsBackupSection(
    state: OwnerControlUiState,
    onSaveAppConfig: (SystemSettingDocument) -> Unit,
    onCreateBackup: (String) -> Unit,
    onRestoreBackup: (DatabaseBackup) -> Unit
) {
    val cfg = state.appConfig
    var maintenance by remember(cfg.maintenanceMode) { mutableStateOf(cfg.maintenanceMode) }
    var autoBackup by remember(cfg.autoBackupBeforeDelete) { mutableStateOf(cfg.autoBackupBeforeDelete) }
    var simEnabled by remember(cfg.simulationEnabled) { mutableStateOf(cfg.simulationEnabled) }
    var trainerDefault by remember(cfg.trainerModeDefault) { mutableStateOf(cfg.trainerModeDefault) }
    var defaultPass by remember(cfg.defaultPassingScore) { mutableFloatStateOf(cfg.defaultPassingScore.toFloat()) }

    var backupReason by remember { mutableStateOf("") }
    var restoringTarget by remember { mutableStateOf<DatabaseBackup?>(null) }
    var restoreConfirmText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("System Settings & Backup", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Konfigurasi seluruh sistem, proteksi auto-backup & pemulihan database", style = MaterialTheme.typography.bodySmall)
        }

        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Konfigurasi Sistem", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    PermissionToggleRow("Auto-Backup Sebelum Hapus Data", autoBackup) { autoBackup = it }
                    PermissionToggleRow("Aktifkan Modul Simulasi Dapur", simEnabled) { simEnabled = it }
                    PermissionToggleRow("Mode Trainer Aktif Default", trainerDefault) { trainerDefault = it }
                    PermissionToggleRow("Mode Maintenance (Karyawan)", maintenance) { maintenance = it }
                    Text("Standar Passing Score Default: ${defaultPass.roundToLong()}%", style = MaterialTheme.typography.labelLarge)
                    Slider(defaultPass, { defaultPass = it }, valueRange = 50f..100f)
                    Button(
                        onClick = {
                            onSaveAppConfig(
                                cfg.copy(
                                    maintenanceMode = maintenance,
                                    autoBackupBeforeDelete = autoBackup,
                                    simulationEnabled = simEnabled,
                                    trainerModeDefault = trainerDefault,
                                    defaultPassingScore = defaultPass.roundToLong()
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth().testTag("save_app_config_button")
                    ) {
                        Text("Simpan Konfigurasi Sistem")
                    }
                }
            }
        }

        if (state.permissions.hasPermission("backupRestore")) {
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Backup, null, tint = MaterialTheme.colorScheme.primary)
                            Text("Backup & Restore Database", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        OutlinedTextField(
                            value = backupReason,
                            onValueChange = { backupReason = it },
                            label = { Text("Catatan Backup (mis. Sebelum update kurikulum Q2)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                onCreateBackup(backupReason.ifBlank { "Backup Manual Owner" })
                                backupReason = ""
                            },
                            modifier = Modifier.fillMaxWidth().testTag("create_backup_button")
                        ) {
                            Icon(Icons.Rounded.Backup, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Buat Snapshot Backup Sekarang")
                        }
                    }
                }
            }

            items(state.backups, key = { it.id }) { backup ->
                Card(
                    shape = MaterialTheme.shapes.small,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(backup.reason, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Oleh: ${backup.createdByName}", style = MaterialTheme.typography.labelSmall)
                            Text(backup.summaryCounts, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        OutlinedButton(
                            onClick = {
                                restoreConfirmText = ""
                                restoringTarget = backup
                            },
                            modifier = Modifier.testTag("restore_backup_${backup.id}")
                        ) {
                            Icon(Icons.Rounded.Restore, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Restore")
                        }
                    }
                }
            }
        }
    }

    restoringTarget?.let { backup ->
        AlertDialog(
            onDismissRequest = { restoringTarget = null },
            icon = { Icon(Icons.Rounded.Warning, null, tint = CoralDanger) },
            title = { Text("Konfirmasi Restore Database") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Tindakan ini akan memulihkan seluruh konfigurasi, modul, soal, outlet, departemen & role dari backup '${backup.reason}'. " +
                            "Backup keamanan kondisi saat ini akan dibuat otomatis terlebih dahulu."
                    )
                    OutlinedTextField(
                        value = restoreConfirmText,
                        onValueChange = { restoreConfirmText = it },
                        label = { Text("Ketik RESTORE untuk melanjutkan") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRestoreBackup(backup)
                        restoringTarget = null
                    },
                    enabled = restoreConfirmText.trim().equals("RESTORE", ignoreCase = true),
                    colors = ButtonDefaults.buttonColors(containerColor = CoralDanger),
                    modifier = Modifier.testTag("confirm_restore_button")
                ) {
                    Text("Pulihkan Database")
                }
            },
            dismissButton = { TextButton(onClick = { restoringTarget = null }) { Text("Batal") } }
        )
    }
}

// --- 10. Audit Log ---
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OwnerAuditLogSection(state: OwnerControlUiState) {
    var riskFilter by remember { mutableStateOf("ALL") }
    val filteredLogs = remember(state.auditLogs, riskFilter) {
        if (riskFilter == "ALL") state.auditLogs
        else state.auditLogs.filter { it.riskLevel == riskFilter }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Audit Log Aktivitas", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Catatan permanen perubahan data & aksi berisiko (tidak dapat diubah/dihapus)", style = MaterialTheme.typography.bodySmall)
        }

        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("ALL", "LOW", "MEDIUM", "HIGH", "CRITICAL").forEach { level ->
                    FilterChip(
                        selected = riskFilter == level,
                        onClick = { riskFilter = level },
                        label = { Text(if (level == "ALL") "Semua" else level) }
                    )
                }
            }
        }

        if (filteredLogs.isEmpty()) {
            item {
                Text("Belum ada log aktivitas untuk filter ini.", style = MaterialTheme.typography.bodySmall)
            }
        } else {
            items(filteredLogs, key = { it.id }) { log ->
                val (bg, fg) = when (log.riskLevel) {
                    "CRITICAL" -> CoralContainer to OnCoralContainer
                    "HIGH" -> PeachContainer to OnPeachContainer
                    "MEDIUM" -> SoftYellowContainer to Color(0xFF5D4004)
                    else -> SkyContainer to OnSkyContainer
                }
                Card(
                    shape = MaterialTheme.shapes.small,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${log.actionType} • ${log.targetCollection}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Surface(shape = RoundedCornerShape(6.dp), color = bg) {
                                Text(
                                    text = log.riskLevel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = fg,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(log.details, style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = "Oleh: ${log.actorName} (${log.actorRole}) • Target: ${log.targetLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
