package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.OwnerMenuSection
import com.example.ui.theme.CoralContainer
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
import com.example.ui.viewmodel.OwnerControlViewModel

@Composable
fun OwnerControlCenterScreen(
    state: OwnerControlUiState,
    isBusy: Boolean,
    viewModel: OwnerControlViewModel,
    onBackToDashboard: () -> Unit
) {
    var activeSection by remember { mutableStateOf(OwnerMenuSection.OVERVIEW) }

    if (activeSection != OwnerMenuSection.OVERVIEW) {
        BackHandler { activeSection = OwnerMenuSection.OVERVIEW }
    } else {
        BackHandler { onBackToDashboard() }
    }

    val accessibleSections = remember(state.permissions) {
        OwnerMenuSection.entries.filter { section ->
            section == OwnerMenuSection.OVERVIEW || state.permissions.hasPermission(section.permKey)
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 920.dp)
                .fillMaxSize()
        ) {
            // Top Control Center Brand Header
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(
                                onClick = {
                                    if (activeSection != OwnerMenuSection.OVERVIEW) {
                                        activeSection = OwnerMenuSection.OVERVIEW
                                    } else {
                                        onBackToDashboard()
                                    }
                                },
                                modifier = Modifier.testTag("owner_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Kembali"
                                )
                            }
                            Column {
                                Text(
                                    text = state.themeConfig.brandName.ifBlank { "RESTO LEARNING CENTER" },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = state.themeConfig.controlCenterTitle.ifBlank { "OWNER CONTROL CENTER" },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (state.actor.role == "OWNER") MaterialTheme.colorScheme.primaryContainer else SkyContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AdminPanelSettings,
                                    contentDescription = "Role Aktif",
                                    tint = if (state.actor.role == "OWNER") MaterialTheme.colorScheme.onPrimaryContainer else OnSkyContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = state.actor.role.ifBlank { "STAFF" },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (state.actor.role == "OWNER") MaterialTheme.colorScheme.onPrimaryContainer else OnSkyContainer
                                )
                            }
                        }
                    }

                    if (isBusy) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Quick Section Switcher Tabs
                    ScrollableTabRow(
                        selectedTabIndex = accessibleSections.indexOf(activeSection).coerceAtLeast(0),
                        edgePadding = 12.dp,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        accessibleSections.forEach { section ->
                            val selected = section == activeSection
                            Tab(
                                selected = selected,
                                onClick = { activeSection = section },
                                text = {
                                    Text(
                                        text = section.title,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                modifier = Modifier.testTag("owner_tab_${section.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            // Section Router
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (activeSection) {
                    OwnerMenuSection.OVERVIEW -> OwnerOverviewContent(
                        state = state,
                        onSelectSection = { activeSection = it },
                        onSeedCatalog = { viewModel.triggerSeedCatalog() }
                    )
                    OwnerMenuSection.USERS -> OwnerUserManagementSection(
                        state = state,
                        onSaveUser = { user, isNew -> viewModel.saveUser(user, isNew) },
                        onDeleteUser = { user -> viewModel.deleteUser(user) }
                    )
                    OwnerMenuSection.MODULES -> OwnerModulesLessonsSection(
                        state = state,
                        onSaveModule = { viewModel.saveModule(it) },
                        onDeleteModule = { viewModel.deleteModule(it) },
                        onSaveLesson = { viewModel.saveLesson(it) },
                        onDeleteLesson = { viewModel.deleteLesson(it) }
                    )
                    OwnerMenuSection.QUIZZES -> OwnerQuizzesQuestionsSection(
                        state = state,
                        onSaveQuiz = { viewModel.saveQuiz(it) },
                        onDeleteQuiz = { viewModel.deleteQuiz(it) },
                        onSaveQuestion = { viewModel.saveQuestion(it) },
                        onDeleteQuestion = { viewModel.deleteQuestion(it) },
                        onSyncBuiltin = { lvl, tt, qid -> viewModel.syncBuiltinQuestions(lvl, tt, qid) }
                    )
                    OwnerMenuSection.OUTLETS -> OwnerOutletDepartmentSection(
                        state = state,
                        onSaveOutlet = { viewModel.saveOutlet(it) },
                        onDeleteOutlet = { viewModel.deleteOutlet(it) },
                        onSaveDepartment = { viewModel.saveDepartment(it) },
                        onDeleteDepartment = { viewModel.deleteDepartment(it) }
                    )
                    OwnerMenuSection.LEVELS -> OwnerTrainingLevelsSection(
                        state = state,
                        onSaveLevel = { viewModel.saveTrainingLevel(it) },
                        onDeleteLevel = { viewModel.deleteTrainingLevel(it) }
                    )
                    OwnerMenuSection.ANALYTICS -> OwnerAnalyticsSection(state = state)
                    OwnerMenuSection.DESIGN -> OwnerDesignAppearanceSection(
                        state = state,
                        onSaveTheme = { viewModel.saveThemeConfig(it) }
                    )
                    OwnerMenuSection.ROLES -> OwnerRolePermissionsSection(
                        state = state,
                        onSaveRole = { def, perms -> viewModel.saveRoleAndPermissions(def, perms) },
                        onDeleteRole = { def -> viewModel.deleteRole(def) }
                    )
                    OwnerMenuSection.SETTINGS -> OwnerSystemSettingsBackupSection(
                        state = state,
                        onSaveAppConfig = { viewModel.saveAppConfig(it) },
                        onCreateBackup = { reason -> viewModel.createBackup(reason) },
                        onRestoreBackup = { backup -> viewModel.restoreBackup(backup) }
                    )
                    OwnerMenuSection.AUDIT_LOG -> OwnerAuditLogSection(state = state)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OwnerOverviewContent(
    state: OwnerControlUiState,
    onSelectSection: (OwnerMenuSection) -> Unit,
    onSeedCatalog: () -> Unit
) {
    val menuItems = remember {
        listOf(
            MenuMeta(OwnerMenuSection.USERS, Icons.Rounded.Group, MintContainer, OnMintContainer),
            MenuMeta(OwnerMenuSection.MODULES, Icons.Rounded.MenuBook, SkyContainer, OnSkyContainer),
            MenuMeta(OwnerMenuSection.QUIZZES, Icons.Rounded.Quiz, PeachContainer, OnPeachContainer),
            MenuMeta(OwnerMenuSection.OUTLETS, Icons.Rounded.Storefront, SoftYellowContainer, Color(0xFF5D4004)),
            MenuMeta(OwnerMenuSection.LEVELS, Icons.Rounded.Layers, LavenderContainer, OnLavenderContainer),
            MenuMeta(OwnerMenuSection.ANALYTICS, Icons.Rounded.Analytics, MintContainer, OnMintContainer),
            MenuMeta(OwnerMenuSection.DESIGN, Icons.Rounded.ColorLens, PeachContainer, OnPeachContainer),
            MenuMeta(OwnerMenuSection.ROLES, Icons.Rounded.Security, SkyContainer, OnSkyContainer),
            MenuMeta(OwnerMenuSection.SETTINGS, Icons.Rounded.Settings, LavenderContainer, OnLavenderContainer),
            MenuMeta(OwnerMenuSection.AUDIT_LOG, Icons.Rounded.History, CoralContainer, OnCoralContainer)
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Overview Banner
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Dashboard Overview",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = state.themeConfig.heroSubtitle.ifBlank { "Pusat kendali seluruh sistem training restoran" },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Text(
                                text = "Data Realtime Firestore • ${state.actor.displayName}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // 4 Real-Time KPI Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OwnerKpiCard(
                        value = state.users.size.toString(),
                        label = "Total Karyawan",
                        bg = MintContainer,
                        fg = OnMintContainer,
                        modifier = Modifier.weight(1f).testTag("kpi_total_users")
                    )
                    OwnerKpiCard(
                        value = state.modules.size.toString(),
                        label = "Modul Training",
                        bg = SkyContainer,
                        fg = OnSkyContainer,
                        modifier = Modifier.weight(1f).testTag("kpi_total_modules")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OwnerKpiCard(
                        value = state.outlets.size.toString(),
                        label = "Outlet",
                        bg = PeachContainer,
                        fg = OnPeachContainer,
                        modifier = Modifier.weight(1f).testTag("kpi_total_outlets")
                    )
                    OwnerKpiCard(
                        value = state.trainingLevels.size.toString(),
                        label = "Program Training",
                        bg = LavenderContainer,
                        fg = OnLavenderContainer,
                        modifier = Modifier.weight(1f).testTag("kpi_total_programs")
                    )
                }
            }
        }

        // Sync Catalog if needed
        if (state.actor.role == "OWNER") {
            item {
                OutlinedButton(
                    onClick = onSeedCatalog,
                    modifier = Modifier.fillMaxWidth().testTag("seed_catalog_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Sinkronkan Data Master Awal (Outlet, Dept, Modul, Role)")
                }
            }
        }

        // Security Guarantees Info Card
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Proteksi Keamanan & Audit Aktif", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "• Akun OWNER dilindungi di backend dan tidak dapat dihapus oleh Admin.\n" +
                            "• Seluruh izin diperiksa di Firestore Security Rules.\n" +
                            "• Penghapusan berisiko membuat backup otomatis & tercatat di Audit Log.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 10 MENU KONTROL OWNER
        item {
            Text(
                text = "MENU KONTROL OWNER",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                menuItems.forEach { item ->
                    val permitted = state.permissions.hasPermission(item.section.permKey)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = permitted) { onSelectSection(item.section) }
                            .testTag("owner_menu_${item.section.name.lowercase()}"),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(
                            containerColor = if (permitted) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = item.bg,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(item.icon, contentDescription = item.section.title, tint = item.fg)
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.section.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = item.section.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (permitted) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "Buka ${item.section.title}",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Tidak memiliki izin",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OwnerKpiCard(
    value: String,
    label: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = bg)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = fg
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = fg.copy(alpha = 0.85f)
            )
        }
    }
}

private data class MenuMeta(
    val section: OwnerMenuSection,
    val icon: ImageVector,
    val bg: Color,
    val fg: Color
)
