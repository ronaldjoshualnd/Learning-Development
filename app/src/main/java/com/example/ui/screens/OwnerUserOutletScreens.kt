package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.material3.OutlinedTextField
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
import com.example.data.model.Department
import com.example.data.model.Outlet
import com.example.data.model.StaffProfile
import com.example.data.model.TrainingLevelConfig
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.MintContainer
import com.example.ui.theme.OnCoralContainer
import com.example.ui.theme.OnMintContainer
import com.example.ui.theme.OnSkyContainer
import com.example.ui.theme.SkyContainer
import com.example.ui.viewmodel.OwnerControlUiState
import kotlin.math.roundToLong

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OwnerUserManagementSection(
    state: OwnerControlUiState,
    onSaveUser: (StaffProfile, Boolean) -> Unit,
    onDeleteUser: (StaffProfile) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var roleFilter by remember { mutableStateOf("ALL") }
    var editingUser by remember { mutableStateOf<Pair<StaffProfile, Boolean>?>(null) }
    var deletingUser by remember { mutableStateOf<StaffProfile?>(null) }

    val availableRoles = remember(state.roles) {
        val keys = state.roles.map { it.roleKey }.ifEmpty { listOf("OWNER", "ADMIN", "MANAGER", "STAFF") }
        keys
    }

    val filteredUsers = remember(state.users, search, roleFilter) {
        state.users.filter { u ->
            val matchesRole = roleFilter == "ALL" || u.role.equals(roleFilter, ignoreCase = true)
            val matchesQuery = search.isBlank() ||
                u.displayName.contains(search, ignoreCase = true) ||
                u.email.contains(search, ignoreCase = true) ||
                u.department.contains(search, ignoreCase = true)
            matchesRole && matchesQuery
        }.sortedBy { if (it.role == "OWNER") 0 else 1 }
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
                    Text("User Management", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("${state.users.size} akun terdaftar", style = MaterialTheme.typography.bodySmall)
                }
                Button(
                    onClick = { editingUser = StaffProfile(role = "STAFF") to true },
                    modifier = Modifier.testTag("add_user_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Tambah User")
                }
            }
        }

        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("Cari nama, email, atau departemen") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("user_search_input")
            )
        }

        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = roleFilter == "ALL",
                    onClick = { roleFilter = "ALL" },
                    label = { Text("Semua") }
                )
                availableRoles.forEach { role ->
                    FilterChip(
                        selected = roleFilter == role,
                        onClick = { roleFilter = role },
                        label = { Text(role) }
                    )
                }
            }
        }

        items(filteredUsers, key = { it.userId.ifBlank { it.id } }) { user ->
            val uid = user.userId.ifBlank { user.id }
            val isOwnerAccount = user.role == "OWNER"
            val canDelete = !isOwnerAccount && uid != state.actor.userId
            val canEdit = !isOwnerAccount || state.actor.role == "OWNER"

            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (isOwnerAccount) MaterialTheme.colorScheme.primaryContainer else SkyContainer
                            ) {
                                Text(
                                    text = user.role,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isOwnerAccount) MaterialTheme.colorScheme.onPrimaryContainer else OnSkyContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (user.accountStatus == "ACTIVE") MintContainer else CoralContainer
                            ) {
                                Text(
                                    text = user.accountStatus,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (user.accountStatus == "ACTIVE") OnMintContainer else OnCoralContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(user.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        if (user.email.isNotBlank()) {
                            Text(user.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            text = "${user.positionTitle} • ${user.department} • Outlet: ${user.outletId}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (canEdit) {
                        IconButton(
                            onClick = { editingUser = user to false },
                            modifier = Modifier.testTag("edit_user_$uid")
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit ${user.displayName}")
                        }
                    }
                    if (canDelete) {
                        IconButton(
                            onClick = { deletingUser = user },
                            modifier = Modifier.testTag("delete_user_$uid")
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Hapus ${user.displayName}", tint = CoralDanger)
                        }
                    } else {
                        IconButton(onClick = {}, enabled = false) {
                            Icon(Icons.Rounded.Lock, contentDescription = "Akun OWNER dilindungi")
                        }
                    }
                }
            }
        }
    }

    editingUser?.let { (user, isNew) ->
        UserEditorDialog(
            initial = user,
            isNew = isNew,
            roles = availableRoles,
            outlets = state.outlets,
            departments = state.departments.map { it.name }.ifEmpty { listOf("Kitchen", "Service", "Cashier", "Bar") },
            actorIsOwner = state.actor.role == "OWNER",
            onDismiss = { editingUser = null },
            onSave = { updated ->
                onSaveUser(updated, isNew)
                editingUser = null
            }
        )
    }

    deletingUser?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingUser = null },
            icon = { Icon(Icons.Rounded.Warning, contentDescription = null, tint = CoralDanger) },
            title = { Text("Konfirmasi Hapus User") },
            text = {
                Text(
                    "Anda akan menghapus akun '${target.displayName}' (${target.role}). " +
                        "Snapshot backup otomatis akan dibuat terlebih dahulu dan tindakan ini dicatat di Audit Log."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteUser(target)
                        deletingUser = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralDanger),
                    modifier = Modifier.testTag("confirm_delete_user_button")
                ) {
                    Text("Ya, Hapus User")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingUser = null }) { Text("Batal") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UserEditorDialog(
    initial: StaffProfile,
    isNew: Boolean,
    roles: List<String>,
    outlets: List<Outlet>,
    departments: List<String>,
    actorIsOwner: Boolean,
    onDismiss: () -> Unit,
    onSave: (StaffProfile) -> Unit
) {
    var name by remember { mutableStateOf(initial.displayName) }
    var email by remember { mutableStateOf(initial.email) }
    var position by remember { mutableStateOf(initial.positionTitle) }
    var role by remember { mutableStateOf(initial.role.ifBlank { "STAFF" }) }
    var outletId by remember { mutableStateOf(initial.outletId.ifBlank { outlets.firstOrNull()?.id ?: "outlet_pusat" }) }
    var department by remember { mutableStateOf(initial.department.ifBlank { departments.first() }) }
    var activeStatus by remember { mutableStateOf(initial.accountStatus != "INACTIVE") }
    var trainerMode by remember { mutableStateOf(initial.trainerModeEnabled) }

    val selectableRoles = remember(roles, actorIsOwner, initial.role) {
        if (actorIsOwner) roles else roles.filter { it != "OWNER" }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) "Tambah User Baru" else "Edit Data User") },
        text = {
            LazyColumn(
                modifier = Modifier.height(420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nama Lengkap") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Google") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = position,
                        onValueChange = { position = it },
                        label = { Text("Jabatan (Cook Helper / Cook / Manager)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Text("Role Akses", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        selectableRoles.forEach { r ->
                            FilterChip(
                                selected = role == r,
                                enabled = initial.role != "OWNER",
                                onClick = { role = r },
                                label = { Text(r) }
                            )
                        }
                    }
                }
                item {
                    Text("Departemen", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        departments.forEach { d ->
                            FilterChip(
                                selected = department == d,
                                onClick = { department = d },
                                label = { Text(d) }
                            )
                        }
                    }
                }
                if (outlets.isNotEmpty()) {
                    item {
                        Text("Outlet", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            outlets.forEach { o ->
                                FilterChip(
                                    selected = outletId == o.id,
                                    onClick = { outletId = o.id },
                                    label = { Text(o.name) }
                                )
                            }
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Status Akun Aktif")
                        Switch(checked = activeStatus, onCheckedChange = { activeStatus = it })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Akses Mode Trainer")
                        Switch(checked = trainerMode, onCheckedChange = { trainerMode = it })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        initial.copy(
                            displayName = name,
                            email = email,
                            positionTitle = position,
                            role = role,
                            outletId = outletId,
                            department = department,
                            accountStatus = if (activeStatus) "ACTIVE" else "INACTIVE",
                            trainerModeEnabled = trainerMode
                        )
                    )
                },
                enabled = name.isNotBlank()
            ) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
fun OwnerOutletDepartmentSection(
    state: OwnerControlUiState,
    onSaveOutlet: (Outlet) -> Unit,
    onDeleteOutlet: (Outlet) -> Unit,
    onSaveDepartment: (Department) -> Unit,
    onDeleteDepartment: (Department) -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) }
    var editingOutlet by remember { mutableStateOf<Outlet?>(null) }
    var deletingOutlet by remember { mutableStateOf<Outlet?>(null) }
    var editingDept by remember { mutableStateOf<Department?>(null) }
    var deletingDept by remember { mutableStateOf<Department?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = subTab) {
            Tab(selected = subTab == 0, onClick = { subTab = 0 }, text = { Text("Outlet (${state.outlets.size})") })
            Tab(selected = subTab == 1, onClick = { subTab = 1 }, text = { Text("Departemen (${state.departments.size})") })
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
                        Text("Daftar Cabang Restoran", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Button(onClick = { editingOutlet = Outlet() }, modifier = Modifier.testTag("add_outlet_button")) {
                            Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Tambah Outlet")
                        }
                    }
                }
                items(state.outlets, key = { it.id }) { outlet ->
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
                                Text("${outlet.code} • ${outlet.name}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("${outlet.city} (${outlet.region}) • ${outlet.managerTitle}", style = MaterialTheme.typography.bodySmall)
                                Text("Status: ${outlet.status}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { editingOutlet = outlet }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit Outlet")
                            }
                            IconButton(onClick = { deletingOutlet = outlet }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Hapus Outlet", tint = CoralDanger)
                            }
                        }
                    }
                }
            } else {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Departemen Operasional", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Button(onClick = { editingDept = Department() }, modifier = Modifier.testTag("add_dept_button")) {
                            Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Tambah Dept")
                        }
                    }
                }
                items(state.departments, key = { it.id }) { dept ->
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
                                Text("${dept.code} • ${dept.name}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(dept.description, style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { editingDept = dept }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit Departemen")
                            }
                            IconButton(onClick = { deletingDept = dept }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Hapus Departemen", tint = CoralDanger)
                            }
                        }
                    }
                }
            }
        }
    }

    editingOutlet?.let { initial ->
        OutletDialog(
            initial = initial,
            onDismiss = { editingOutlet = null },
            onSave = {
                onSaveOutlet(it)
                editingOutlet = null
            }
        )
    }

    deletingOutlet?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingOutlet = null },
            title = { Text("Hapus Outlet?") },
            text = { Text("Yakin ingin menghapus cabang '${target.name}'? Aktivitas ini akan dicatat di Audit Log.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteOutlet(target)
                        deletingOutlet = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralDanger)
                ) { Text("Hapus") }
            },
            dismissButton = { TextButton(onClick = { deletingOutlet = null }) { Text("Batal") } }
        )
    }

    editingDept?.let { initial ->
        DepartmentDialog(
            initial = initial,
            onDismiss = { editingDept = null },
            onSave = {
                onSaveDepartment(it)
                editingDept = null
            }
        )
    }

    deletingDept?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingDept = null },
            title = { Text("Hapus Departemen?") },
            text = { Text("Hapus departemen '${target.name}'?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteDepartment(target)
                        deletingDept = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralDanger)
                ) { Text("Hapus") }
            },
            dismissButton = { TextButton(onClick = { deletingDept = null }) { Text("Batal") } }
        )
    }
}

@Composable
private fun OutletDialog(
    initial: Outlet,
    onDismiss: () -> Unit,
    onSave: (Outlet) -> Unit
) {
    var code by remember { mutableStateOf(initial.code) }
    var name by remember { mutableStateOf(initial.name) }
    var city by remember { mutableStateOf(initial.city) }
    var region by remember { mutableStateOf(initial.region) }
    var manager by remember { mutableStateOf(initial.managerTitle) }
    var active by remember { mutableStateOf(initial.status != "INACTIVE") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id.isBlank()) "Tambah Outlet" else "Edit Outlet") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(code, { code = it }, label = { Text("Kode Outlet (mis. JKS-04)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(name, { name = it }, label = { Text("Nama Outlet") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(city, { city = it }, label = { Text("Kota") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(region, { region = it }, label = { Text("Wilayah") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(manager, { manager = it }, label = { Text("Penanggung Jawab") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Outlet Aktif")
                    Switch(active, { active = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(initial.copy(code = code, name = name, city = city, region = region, managerTitle = manager, status = if (active) "ACTIVE" else "INACTIVE"))
                },
                enabled = name.isNotBlank() && city.isNotBlank()
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
private fun DepartmentDialog(
    initial: Department,
    onDismiss: () -> Unit,
    onSave: (Department) -> Unit
) {
    var code by remember { mutableStateOf(initial.code) }
    var name by remember { mutableStateOf(initial.name) }
    var desc by remember { mutableStateOf(initial.description) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id.isBlank()) "Tambah Departemen" else "Edit Departemen") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(code, { code = it }, label = { Text("Kode (mis. KIT)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(name, { name = it }, label = { Text("Nama Departemen") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(desc, { desc = it }, label = { Text("Deskripsi Ruang Lingkup") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { onSave(initial.copy(code = code, name = name, description = desc)) }, enabled = name.isNotBlank()) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
fun OwnerTrainingLevelsSection(
    state: OwnerControlUiState,
    onSaveLevel: (TrainingLevelConfig) -> Unit,
    onDeleteLevel: (TrainingLevelConfig) -> Unit
) {
    var editingLevel by remember { mutableStateOf<TrainingLevelConfig?>(null) }
    var deletingLevel by remember { mutableStateOf<TrainingLevelConfig?>(null) }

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
                    Text("Jenjang Training", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Atur level karier, urutan & standar nilai kelulusan", style = MaterialTheme.typography.bodySmall)
                }
                Button(
                    onClick = {
                        editingLevel = TrainingLevelConfig(
                            orderIndex = (state.trainingLevels.size + 1).toLong()
                        )
                    },
                    modifier = Modifier.testTag("add_level_button")
                ) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Tambah Jenjang")
                }
            }
        }

        items(state.trainingLevels, key = { it.levelKey.ifBlank { it.id } }) { lvl ->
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
                        Text("Level ${lvl.orderIndex}: ${lvl.title}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(lvl.subtitle, style = MaterialTheme.typography.bodySmall)
                        Text(lvl.themeSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Passing Score: ${lvl.passingScore}% • Status: ${lvl.status}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { editingLevel = lvl }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit Jenjang")
                    }
                    if (lvl.levelKey !in CareerLevel.entries.map { it.id }) {
                        IconButton(onClick = { deletingLevel = lvl }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Hapus Jenjang", tint = CoralDanger)
                        }
                    }
                }
            }
        }
    }

    editingLevel?.let { initial ->
        var key by remember { mutableStateOf(initial.levelKey) }
        var title by remember { mutableStateOf(initial.title) }
        var subtitle by remember { mutableStateOf(initial.subtitle) }
        var summary by remember { mutableStateOf(initial.themeSummary) }
        var passing by remember { mutableFloatStateOf(initial.passingScore.toFloat()) }
        var order by remember { mutableStateOf(initial.orderIndex.toString()) }

        AlertDialog(
            onDismissRequest = { editingLevel = null },
            title = { Text(if (initial.id.isBlank()) "Tambah Jenjang Training" else "Edit Jenjang Training") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (initial.id.isBlank()) {
                        OutlinedTextField(key, { key = it }, label = { Text("Key ID (mis. sous_chef)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    }
                    OutlinedTextField(title, { title = it }, label = { Text("Nama Jenjang") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(subtitle, { subtitle = it }, label = { Text("Subjudul") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(summary, { summary = it }, label = { Text("Ringkasan Kompetensi") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(order, { order = it }, label = { Text("Urutan Level") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text("Passing Score: ${passing.roundToLong()}%", style = MaterialTheme.typography.labelLarge)
                    Slider(value = passing, onValueChange = { passing = it }, valueRange = 50f..100f)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveLevel(
                            initial.copy(
                                levelKey = key.ifBlank { initial.levelKey },
                                title = title,
                                subtitle = subtitle,
                                themeSummary = summary,
                                orderIndex = order.toLongOrNull() ?: initial.orderIndex,
                                passingScore = passing.roundToLong()
                            )
                        )
                        editingLevel = null
                    },
                    enabled = title.isNotBlank()
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { editingLevel = null }) { Text("Batal") } }
        )
    }

    deletingLevel?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingLevel = null },
            title = { Text("Hapus Jenjang Training?") },
            text = { Text("Yakin menghapus jenjang '${target.title}'?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteLevel(target)
                        deletingLevel = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralDanger)
                ) { Text("Hapus") }
            },
            dismissButton = { TextButton(onClick = { deletingLevel = null }) { Text("Batal") } }
        )
    }
}
