package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SupervisorAccount
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CareerLevel
import com.example.data.model.LevelProgress
import com.example.data.model.TestType
import com.example.ui.theme.LavenderAccent
import com.example.ui.theme.LavenderContainer
import com.example.ui.theme.MintContainer
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.OnLavenderContainer
import com.example.ui.theme.OnMintContainer
import com.example.ui.theme.OnPeachContainer
import com.example.ui.theme.OnSkyContainer
import com.example.ui.theme.PeachContainer
import com.example.ui.theme.PeachTertiary
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SkySecondary
import com.example.ui.theme.SoftYellow
import com.example.ui.theme.SoftYellowContainer
import androidx.compose.material.icons.rounded.AdminPanelSettings
import com.example.data.model.RolePermissions
import com.example.data.model.SystemSettingDocument
import com.example.ui.viewmodel.DashboardAggregate
import kotlin.math.roundToLong

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    data: DashboardAggregate,
    selectedLevel: CareerLevel,
    rolePermissions: RolePermissions = RolePermissions(),
    themeConfig: SystemSettingDocument = SystemSettingDocument(),
    onSelectLevel: (CareerLevel) -> Unit,
    onOpenLearning: (Int) -> Unit, // 0=Materi, 1=Benda Dapur, 2=HACCP, 3=FAT TOM
    onOpenSimulation: () -> Unit,
    onOpenTest: (TestType) -> Unit,
    onOpenReport: () -> Unit,
    onOpenTrainer: () -> Unit,
    onOpenOwnerControl: () -> Unit = {},
    onUpdateProfile: (String, String, Long, Boolean) -> Unit,
    onSignOut: () -> Unit
) {
    val activeProgress = data.progressByLevel[selectedLevel.id] ?: LevelProgress(levelId = selectedLevel.id)
    var showProfileDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Staff Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = themeConfig.brandName.ifBlank { "RESTO LEARNING CENTER" },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Halo, ${data.profile.displayName}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${data.profile.role} • ${data.profile.positionTitle} • Ambang ${data.profile.passingScore}%",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SoftYellowContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Star, null, tint = SoftYellow, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "${data.profile.xpPoints} XP",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        IconButton(
                            onClick = { showProfileDialog = true },
                            modifier = Modifier.testTag("edit_profile_button")
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Pengaturan Profil")
                        }
                        IconButton(
                            onClick = onSignOut,
                            modifier = Modifier.testTag("sign_out_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Keluar Akun")
                        }
                    }
                }
            }

            if (rolePermissions.hasAnyControlAccess()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenOwnerControl() }
                            .testTag("open_owner_control_card"),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.AdminPanelSettings,
                                        contentDescription = "Owner Control Center",
                                        tint = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = themeConfig.controlCenterTitle.ifBlank { "OWNER CONTROL CENTER" },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "Kelola User, Outlet, Materi, Ujian, Desain, Role & Backup (${data.profile.role})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Buka Control Center",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            // Hero Card
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Box {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_kitchen),
                            contentDescription = "Suasana dapur restoran higienis",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(168.dp),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(168.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color(0xCC0D2E26))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MintContainer
                            ) {
                                Text(
                                    text = selectedLevel.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = OnMintContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = themeConfig.heroTitle.ifBlank { "Kuasai Food Safety, HACCP & FAT TOM" },
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Level Career Selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Pilih Jenjang Karier Dapur",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(CareerLevel.entries) { _, level ->
                            val lp = data.progressByLevel[level.id] ?: LevelProgress(levelId = level.id)
                            val isSelected = level == selectedLevel
                            val (accentColor, containerColor, imageRes) = when (level) {
                                CareerLevel.COOK_HELPER -> Triple(MintPrimary, MintContainer, R.drawable.img_level_helper)
                                CareerLevel.COOK -> Triple(PeachTertiary, PeachContainer, R.drawable.img_level_cook)
                                CareerLevel.LEADER_COOK -> Triple(LavenderAccent, LavenderContainer, R.drawable.img_level_leader)
                            }
                            Card(
                                modifier = Modifier
                                    .width(250.dp)
                                    .clickable { onSelectLevel(level) }
                                    .testTag("level_card_${level.id}"),
                                shape = RoundedCornerShape(20.dp),
                                border = if (isSelected) BorderStroke(2.5.dp, accentColor) else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) containerColor.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Column {
                                    Image(
                                        painter = painterResource(id = imageRes),
                                        contentDescription = level.title,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(110.dp)
                                            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Level ${level.orderIndex}: ${level.title}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (isSelected) {
                                                Icon(Icons.Rounded.CheckCircle, null, tint = accentColor, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                        Text(
                                            text = level.themeSummary,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            ScorePill("Pre: ${if (lp.preTestScore >= 0) "${lp.preTestScore}%" else "-"}", SkyContainer, OnSkyContainer)
                                            ScorePill("Post: ${if (lp.postTestScore >= 0) "${lp.postTestScore}%" else "-"}", MintContainer, OnMintContainer)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Guided Learning Flow Stepper
            item {
                val flowSteps = listOf(
                    Triple("1. Pre-Test", if (activeProgress.preTestScore >= 0) "${activeProgress.preTestScore}%" else "Belum", { onOpenTest(TestType.PRE_TEST) }),
                    Triple("2. Modul Belajar", "${activeProgress.completedModules.size} selesai", { onOpenLearning(0) }),
                    Triple("3. Simulasi Kerja", "${activeProgress.completedSimulations.size} kasus", onOpenSimulation),
                    Triple("4. Post-Test", if (activeProgress.postTestScore >= 0) "${activeProgress.postTestScore}%" else "Belum", { onOpenTest(TestType.POST_TEST) }),
                    Triple("5. Rapor & Level", activeProgress.readinessStatus.replace("_", " "), onOpenReport)
                )
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Alur Pembelajaran ${selectedLevel.title}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            val pct = ((activeProgress.completedModules.size.coerceAtMost(4) * 25) +
                                (if (activeProgress.preTestScore >= 0) 20 else 0) +
                                (if (activeProgress.postTestScore >= 0) 30 else 0) +
                                (activeProgress.completedSimulations.size.coerceAtMost(2) * 15)).coerceAtMost(100)
                            Text(
                                text = "$pct%",
                                style = MaterialTheme.typography.labelLarge,
                                color = MintPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        val progressFloat = (((activeProgress.completedModules.size.coerceAtMost(4) * 25) +
                            (if (activeProgress.preTestScore >= 0) 20 else 0) +
                            (if (activeProgress.postTestScore >= 0) 30 else 0) +
                            (activeProgress.completedSimulations.size.coerceAtMost(2) * 15)).coerceAtMost(100)) / 100f
                        LinearProgressIndicator(
                            progress = { progressFloat },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            color = MintPrimary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            flowSteps.forEach { (stepTitle, status, action) ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.clickable(onClick = action)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Column {
                                            Text(stepTitle, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                            Text(status, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3 Core Modules + Assessment Shortcuts
            item {
                Text(
                    text = "Modul Utama & Asesmen Interaktif",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DashboardModuleCard(
                            title = "Modul A: Food Safety",
                            subtitle = "17 Benda Dapur & Sanitasi",
                            icon = Icons.Rounded.MenuBook,
                            bg = MintContainer,
                            tint = OnMintContainer,
                            modifier = Modifier.weight(1f).testTag("card_modul_a"),
                            onClick = { onOpenLearning(1) }
                        )
                        DashboardModuleCard(
                            title = "Modul B: HACCP",
                            subtitle = "7 Prinsip & Alur CCP",
                            icon = Icons.Rounded.Security,
                            bg = SkyContainer,
                            tint = OnSkyContainer,
                            modifier = Modifier.weight(1f).testTag("card_modul_b"),
                            onClick = { onOpenLearning(2) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DashboardModuleCard(
                            title = "Modul C: FAT TOM",
                            subtitle = "Lab Mikroba Interaktif",
                            icon = Icons.Rounded.Thermostat,
                            bg = PeachContainer,
                            tint = OnPeachContainer,
                            modifier = Modifier.weight(1f).testTag("card_modul_c"),
                            onClick = { onOpenLearning(3) }
                        )
                        DashboardModuleCard(
                            title = "Simulasi Dapur",
                            subtitle = "Lab Visual & Studi Kasus",
                            icon = Icons.Rounded.Science,
                            bg = SoftYellowContainer,
                            tint = Color(0xFF5D4004),
                            modifier = Modifier.weight(1f).testTag("card_simulasi"),
                            onClick = onOpenSimulation
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DashboardModuleCard(
                            title = "Pre & Post-Test",
                            subtitle = "15 Soal / Jenjang",
                            icon = Icons.Rounded.Quiz,
                            bg = LavenderContainer,
                            tint = OnLavenderContainer,
                            modifier = Modifier.weight(1f).testTag("card_test"),
                            onClick = {
                                val nextType = if (activeProgress.preTestScore < 0) TestType.PRE_TEST else TestType.POST_TEST
                                onOpenTest(nextType)
                            }
                        )
                        DashboardModuleCard(
                            title = "Mode Trainer",
                            subtitle = "Observasi & Remedial",
                            icon = Icons.Rounded.SupervisorAccount,
                            bg = MaterialTheme.colorScheme.surfaceVariant,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f).testTag("card_trainer"),
                            onClick = onOpenTrainer
                        )
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = onOpenReport,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("open_report_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.AutoGraph, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Lihat Rapor Kompetensi, Roadmap & Sertifikat Internal")
                }
            }
        }
    }

    if (showProfileDialog) {
        ProfileSettingsDialog(
            currentName = data.profile.displayName,
            currentPosition = data.profile.positionTitle,
            currentPassingScore = data.profile.passingScore,
            currentTrainerMode = data.profile.trainerModeEnabled,
            onDismiss = { showProfileDialog = false },
            onSave = { name, pos, pass, trainer ->
                onUpdateProfile(name, pos, pass, trainer)
                showProfileDialog = false
            }
        )
    }
}

@Composable
private fun ScorePill(text: String, bg: Color, fg: Color) {
    Surface(shape = RoundedCornerShape(8.dp), color = bg) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun DashboardModuleCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    bg: Color,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = bg)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.72f),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(20.dp))
                }
            }
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = tint)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = tint.copy(alpha = 0.82f))
        }
    }
}

@Composable
private fun ProfileSettingsDialog(
    currentName: String,
    currentPosition: String,
    currentPassingScore: Long,
    currentTrainerMode: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, Long, Boolean) -> Unit
) {
    var name by remember { mutableStateOf(currentName) }
    var position by remember { mutableStateOf(currentPosition) }
    var passing by remember { mutableFloatStateOf(currentPassingScore.toFloat()) }
    var trainerMode by remember { mutableStateOf(currentTrainerMode) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Profil & Parameter Penilaian") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Staf / Trainer") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = position,
                    onValueChange = { position = it },
                    label = { Text("Posisi (Cook Helper / Cook / Leader Cook)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Column {
                    Text(
                        text = "Ambang Batas Kelulusan Internal: ${passing.roundToLong()}%",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = "Parameter pembelajaran internal yang dapat disesuaikan (default 80%, bukan klaim standar resmi BNSP).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Slider(
                        value = passing,
                        onValueChange = { passing = it },
                        valueRange = 60f..95f,
                        steps = 6
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Aktifkan Sorotan Mode Trainer", style = MaterialTheme.typography.labelLarge)
                        Text("Untuk Chef, Supervisor & Assessor", style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(checked = trainerMode, onCheckedChange = { trainerMode = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, position, passing.roundToLong(), trainerMode) },
                colors = ButtonDefaults.buttonColors(containerColor = MintPrimary)
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
