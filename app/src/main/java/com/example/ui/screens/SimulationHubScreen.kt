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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Wash
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.content.SimulationBank
import com.example.data.model.BranchingOption
import com.example.data.model.CareerLevel
import com.example.data.model.KitchenCaseScenario
import com.example.data.model.LevelProgress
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
import com.example.ui.theme.SoftYellowContainer

private enum class ActiveSimulationMode {
    HUB,
    LAB_HANDWASH_APD,
    LAB_CHILLER_FEFO,
    LAB_TEMP_ACTION,
    BRANCHING_CASE
}

@Composable
fun SimulationHubScreen(
    selectedLevel: CareerLevel,
    levelProgress: LevelProgress,
    onSelectLevel: (CareerLevel) -> Unit,
    onSaveSimulation: (CareerLevel, String, String, Long, String, String) -> Unit
) {
    var mode by remember { mutableStateOf(ActiveSimulationMode.HUB) }
    var activeCase by remember { mutableStateOf<KitchenCaseScenario?>(null) }

    if (mode != ActiveSimulationMode.HUB) {
        BackHandler {
            mode = ActiveSimulationMode.HUB
            activeCase = null
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        when (mode) {
            ActiveSimulationMode.HUB -> {
                SimulationHubList(
                    selectedLevel = selectedLevel,
                    levelProgress = levelProgress,
                    onSelectLevel = onSelectLevel,
                    onOpenLab = { mode = it },
                    onOpenCase = { scenario ->
                        activeCase = scenario
                        mode = ActiveSimulationMode.BRANCHING_CASE
                    }
                )
            }
            ActiveSimulationMode.LAB_HANDWASH_APD -> {
                HandwashAndApdLab(
                    onBack = { mode = ActiveSimulationMode.HUB },
                    onComplete = { score, notes ->
                        onSaveSimulation(
                            selectedLevel,
                            "lab_handwash_apd",
                            "Lab Cuci Tangan 6 Langkah & APD",
                            score,
                            if (score >= 80) "TEPAT" else "PERLU_KOREKSI",
                            notes
                        )
                        mode = ActiveSimulationMode.HUB
                    }
                )
            }
            ActiveSimulationMode.LAB_CHILLER_FEFO -> {
                ChillerAndFefoLab(
                    onBack = { mode = ActiveSimulationMode.HUB },
                    onComplete = { score, notes ->
                        onSaveSimulation(
                            selectedLevel,
                            "lab_chiller_fefo",
                            "Lab Zonasi Chiller & FEFO",
                            score,
                            if (score >= 80) "TEPAT" else "PERLU_KOREKSI",
                            notes
                        )
                        mode = ActiveSimulationMode.HUB
                    }
                )
            }
            ActiveSimulationMode.LAB_TEMP_ACTION -> {
                TemperatureCcpActionLab(
                    onBack = { mode = ActiveSimulationMode.HUB },
                    onComplete = { score, notes ->
                        onSaveSimulation(
                            selectedLevel,
                            "lab_temp_ccp",
                            "Lab Suhu & Keputusan CCP",
                            score,
                            if (score >= 80) "TEPAT" else "PERLU_KOREKSI",
                            notes
                        )
                        mode = ActiveSimulationMode.HUB
                    }
                )
            }
            ActiveSimulationMode.BRANCHING_CASE -> {
                val scenario = activeCase
                if (scenario != null) {
                    BranchingCaseRunner(
                        scenario = scenario,
                        onBack = {
                            mode = ActiveSimulationMode.HUB
                            activeCase = null
                        },
                        onComplete = { option ->
                            val quality = when {
                                option.isBestChoice -> "TEPAT"
                                option.scoreImpact >= 40 -> "PERLU_KOREKSI"
                                else -> "BERISIKO"
                            }
                            onSaveSimulation(
                                scenario.level,
                                scenario.id,
                                scenario.title,
                                option.scoreImpact.toLong(),
                                quality,
                                "${option.actionCategory}: ${option.feedbackTitle}"
                            )
                            mode = ActiveSimulationMode.HUB
                            activeCase = null
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SimulationHubList(
    selectedLevel: CareerLevel,
    levelProgress: LevelProgress,
    onSelectLevel: (CareerLevel) -> Unit,
    onOpenLab: (ActiveSimulationMode) -> Unit,
    onOpenCase: (KitchenCaseScenario) -> Unit
) {
    val levelCases = remember(selectedLevel) { SimulationBank.scenariosForLevel(selectedLevel) }

    LazyColumn(
        modifier = Modifier
            .widthIn(max = 840.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Simulasi Kerja Dapur Interaktif", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    "Praktikkan prosedur, identifikasi kesalahan, ambil keputusan operasional, dan lihat konsekuensinya secara langsung.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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
        }

        item {
            Text("Lab Praktik Visual Interaktif", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        item {
            LabCard(
                id = "lab_handwash_apd",
                title = "Lab 1: Urutan Cuci Tangan 6 Langkah & Pilih APD",
                subtitle = "Susun urutan cuci tangan yang benar & pilih APD aman tanpa kontaminasi fisik.",
                badge = "Interaktif Urutan & Seleksi",
                icon = Icons.Rounded.Wash,
                bg = MintContainer,
                fg = OnMintContainer,
                completed = "lab_handwash_apd" in levelProgress.completedSimulations,
                onClick = { onOpenLab(ActiveSimulationMode.LAB_HANDWASH_APD) }
            )
        }
        item {
            LabCard(
                id = "lab_chiller_fefo",
                title = "Lab 2: Zonasi Rak Chiller & Penyusunan FEFO",
                subtitle = "Tempatkan bahan siap saji hingga ayam mentah ke rak kulkas yang tepat + urutkan stok FEFO.",
                badge = "Simulasi Storage & Receiving",
                icon = Icons.Rounded.Kitchen,
                bg = SkyContainer,
                fg = OnSkyContainer,
                completed = "lab_chiller_fefo" in levelProgress.completedSimulations,
                onClick = { onOpenLab(ActiveSimulationMode.LAB_CHILLER_FEFO) }
            )
        }
        item {
            LabCard(
                id = "lab_temp_ccp",
                title = "Lab 3: Termometer Probe & Keputusan CCP",
                subtitle = "Uji keputusan Continue, Corrective Action, Hold, atau Discard saat suhu menyimpang.",
                badge = "Simulasi HACCP & Peak Hour",
                icon = Icons.Rounded.Thermostat,
                bg = PeachContainer,
                fg = OnPeachContainer,
                completed = "lab_temp_ccp" in levelProgress.completedSimulations,
                onClick = { onOpenLab(ActiveSimulationMode.LAB_TEMP_ACTION) }
            )
        }

        item {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Studi Kasus Nyata (${selectedLevel.title} — ${levelCases.size} Skenario)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(levelCases, key = { it.id }) { scenario ->
            val isDone = scenario.id in levelProgress.completedSimulations
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenCase(scenario) }
                    .testTag("scenario_card_${scenario.id}"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDone) MintContainer.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, if (isDone) MintPrimary else MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = RoundedCornerShape(8.dp), color = LavenderContainer) {
                            Text(
                                text = scenario.station,
                                style = MaterialTheme.typography.labelSmall,
                                color = OnLavenderContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        if (isDone) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Rounded.CheckCircle, null, tint = MintPrimary, modifier = Modifier.size(16.dp))
                                Text("Selesai", style = MaterialTheme.typography.labelSmall, color = MintPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Text(scenario.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(scenario.situation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = { onOpenCase(scenario) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MintPrimary)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isDone) "Ulangi Kasus" else "Mulai Simulasi")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LabCard(
    id: String,
    title: String,
    subtitle: String,
    badge: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    bg: Color,
    fg: Color,
    completed: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(id),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = bg.copy(alpha = 0.55f)),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(shape = RoundedCornerShape(16.dp), color = Color.White, modifier = Modifier.size(52.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = fg, modifier = Modifier.size(28.dp))
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(badge, style = MaterialTheme.typography.labelSmall, color = fg, fontWeight = FontWeight.Bold)
                    if (completed) {
                        Icon(Icons.Rounded.CheckCircle, null, tint = MintPrimary, modifier = Modifier.size(14.dp))
                    }
                }
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = fg)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.85f))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HandwashAndApdLab(
    onBack: () -> Unit,
    onComplete: (Long, String) -> Unit
) {
    val correctOrder = remember {
        listOf(
            "1. Gosok kedua telapak tangan dengan sabun",
            "2. Gosok punggung dan sela-sela jari luar",
            "3. Gosok kedua telapak dan sela jari dalam",
            "4. Kunci jari sisi dalam kedua tangan",
            "5. Putar ibu jari kiri dan kanan bergantian",
            "6. Putar ujung kuku pada telapak tangan lalu bilas"
        )
    }
    val shuffledSteps = remember {
        listOf(
            correctOrder[2],
            correctOrder[0],
            correctOrder[4],
            correctOrder[1],
            correctOrder[5],
            correctOrder[3]
        )
    }
    val pickedSteps = remember { mutableStateListOf<String>() }

    val apdOptions = remember {
        listOf(
            "Hairnet menutup penuh rambut" to true,
            "Apron bersih khusus produksi" to true,
            "Cincin permata & jam tangan" to false,
            "Sarung tangan nitril biru food-grade" to true,
            "Sepatu tertutup anti-selip" to true,
            "Kuku panjang berkutek" to false
        )
    }
    val selectedApd = remember { mutableStateListOf<String>() }
    var evaluated by remember { mutableStateOf(false) }
    var computedScore by remember { mutableIntStateOf(0) }

    LazyColumn(
        modifier = Modifier.widthIn(max = 840.dp).fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali") }
                Text("Lab 1: Cuci Tangan 6 Langkah & APD", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Bagian A: Ketuk langkah sesuai urutan (1→6)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { pickedSteps.clear(); evaluated = false }) {
                            Icon(Icons.Rounded.Refresh, "Reset urutan")
                        }
                    }
                    shuffledSteps.forEach { step ->
                        val orderIdx = pickedSteps.indexOf(step)
                        val isPicked = orderIdx >= 0
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !evaluated) {
                                    if (isPicked) pickedSteps.remove(step) else pickedSteps.add(step)
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isPicked) MintContainer else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(step.substringAfter(". "), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                if (isPicked) {
                                    Surface(shape = RoundedCornerShape(8.dp), color = MintPrimary) {
                                        Text(
                                            text = "Langkah ${orderIdx + 1}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Bagian B: Pilih HANYA APD & Kondisi Kerja yang Aman", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        apdOptions.forEach { (label, _) ->
                            val isSel = label in selectedApd
                            FilterChip(
                                selected = isSel,
                                onClick = {
                                    if (!evaluated) {
                                        if (isSel) selectedApd.remove(label) else selectedApd.add(label)
                                    }
                                },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }
        }

        if (evaluated) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (computedScore >= 80) MintContainer else CoralContainer
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Skor Lab Anda: $computedScore%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Alasan: Urutan 6 langkah memastikan sela jari, ibu jari, dan kuku tidak terlewat. Cincin dan kutek dilarang keras karena berisiko jatuh sebagai bahaya fisik & menyimpan bakteri.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Button(
                            onClick = { onComplete(computedScore.toLong(), "Cuci tangan 6 langkah & seleksi APD") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MintPrimary)
                        ) {
                            Text("Simpan Hasil Lab ke Rapor")
                        }
                    }
                }
            }
        } else {
            item {
                Button(
                    onClick = {
                        var stepMatches = 0
                        for (i in correctOrder.indices) {
                            if (pickedSteps.getOrNull(i) == correctOrder[i]) stepMatches++
                        }
                        val stepScore = (stepMatches * 50) / 6
                        var apdScore = 0
                        apdOptions.forEach { (label, shouldPick) ->
                            val picked = label in selectedApd
                            if (picked == shouldPick) apdScore += 8
                        }
                        computedScore = (stepScore + apdScore.coerceAtMost(50)).coerceIn(0, 100)
                        evaluated = true
                    },
                    enabled = pickedSteps.size == 6 && selectedApd.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("submit_lab1_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MintPrimary),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Periksa Praktik Cuci Tangan & APD")
                }
            }
        }
    }
}

@Composable
private fun ChillerAndFefoLab(
    onBack: () -> Unit,
    onComplete: (Long, String) -> Unit
) {
    // 4 items to place in chiller shelves: Rak 1 (Paling Atas) .. Rak 4 (Paling Bawah)
    val itemsToPlace = remember {
        listOf(
            "Puding & Buah Siap Saji (RTE)" to 1,
            "Sayuran Salad Segar" to 2,
            "Daging Sapi Mentah" to 3,
            "Ayam Mentah (Raw Poultry)" to 4
        )
    }
    var assignments by remember { mutableStateOf(mapOf<String, Int>()) }
    var fefoChoice by remember { mutableIntStateOf(-1) }
    var evaluated by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }

    LazyColumn(
        modifier = Modifier.widthIn(max = 840.dp).fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali") }
                Text("Lab 2: Zonasi Chiller & FEFO", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        KitchenObjectGraphic("REFRIGERATOR", modifier = Modifier.size(64.dp))
                        Column {
                            Text("Bagian A: Penataan Chiller (Rak 1 Atas → Rak 4 Bawah)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Ketuk nomor rak yang paling aman agar tidak terjadi tetesan kontaminasi.", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    itemsToPlace.forEach { (itemName, _) ->
                        val chosenRack = assignments[itemName]
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(itemName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                (1..4).forEach { rack ->
                                    FilterChip(
                                        selected = chosenRack == rack,
                                        onClick = {
                                            if (!evaluated) {
                                                assignments = assignments + (itemName to rack)
                                            }
                                        },
                                        label = { Text("Rak $rack ${if (rack == 1) "(Atas)" else if (rack == 4) "(Bawah)" else ""}") }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Bagian B: Penataan Stok FEFO", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("Terdapat 3 kotak keju krim di chiller: Kotak A (Exp 2 Des), Kotak B (Exp 18 Des), Kotak C (Exp 29 Nov). Mana yang ditaruh di baris paling DEPAN?", style = MaterialTheme.typography.bodySmall)
                    val choices = listOf(
                        "Kotak C (Exp 29 Nov) di paling depan → lalu Kotak A → lalu Kotak B",
                        "Kotak B (Exp 18 Des) di paling depan karena paling baru datang",
                        "Acak saja karena semuanya masih di dalam chiller"
                    )
                    choices.forEachIndexed { idx, txt ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !evaluated) { fefoChoice = idx },
                            shape = RoundedCornerShape(12.dp),
                            color = if (fefoChoice == idx) SkyContainer else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(txt, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                        }
                    }
                }
            }
        }

        if (evaluated) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (score >= 80) MintContainer else CoralContainer
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Skor Lab Storage & FEFO: $score%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Prinsip: Makanan siap saji (Rak 1 Atas) tidak boleh berada di bawah daging/ayam mentah. Ayam mentah (suhu masak ≥74°C) wajib di Rak 4 Bawah dalam wadah tertutup. FEFO mendahulukan tanggal kedaluwarsa terdekat (29 Nov).",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Button(
                            onClick = { onComplete(score.toLong(), "Penataan zonasi chiller & FEFO") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MintPrimary)
                        ) {
                            Text("Simpan Hasil Lab ke Rapor")
                        }
                    }
                }
            }
        } else {
            item {
                Button(
                    onClick = {
                        var rackCorrect = 0
                        itemsToPlace.forEach { (name, expectedRack) ->
                            if (assignments[name] == expectedRack) rackCorrect++
                        }
                        val rackPts = rackCorrect * 18
                        val fefoPts = if (fefoChoice == 0) 28 else 0
                        score = (rackPts + fefoPts).coerceIn(0, 100)
                        evaluated = true
                    },
                    enabled = assignments.size == 4 && fefoChoice >= 0,
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("submit_lab2_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MintPrimary),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Periksa Penataan Chiller & FEFO")
                }
            }
        }
    }
}

@Composable
private fun TemperatureCcpActionLab(
    onBack: () -> Unit,
    onComplete: (Long, String) -> Unit
) {
    data class TempCase(
        val title: String,
        val reading: String,
        val context: String,
        val bestDecision: Int, // 0=Continue, 1=Corrective Action (Reheat/Cook more), 2=Hold & Inspect, 3=Discard
        val explanation: String
    )
    val cases = remember {
        listOf(
            TempCase(
                "Kasus 1: Dada Ayam Panggang",
                "Probe Inti: 63°C",
                "Ayam baru diangkat dari grill selama 12 menit, bagian dalam dekat tulang baru 63°C.",
                1,
                "CORRECTIVE ACTION: Lanjutkan memasak hingga suhu inti mencapai ≥74°C selama ≥15 detik."
            ),
            TempCase(
                "Kasus 2: Sup Krim di Bain-Marie",
                "Suhu: 46°C (Sudah 5 Jam)",
                "Sup krim berada di penghangat yang rusak pada suhu 46°C selama 5 jam sejak pagi.",
                3,
                "DISCARD (Buang): Sudah >4 jam di Danger Zone; bakteri berisiko menghasilkan toksin tahan panas."
            ),
            TempCase(
                "Kasus 3: Ayam Goreng di Hot Pass",
                "Probe Inti: 77°C • Hot Hold: 64°C",
                "Ayam goreng baru selesai digoreng dengan suhu inti 77°C dan masuk ke lampu penghangat 64°C.",
                0,
                "CONTINUE PROCESS: Kedua parameter memenuhi batas kritis (≥74°C masak & ≥60°C hot holding)."
            )
        )
    }
    val actions = listOf("Continue Process", "Corrective Action", "Hold & Verifikasi", "Discard (Buang)")
    var currentIdx by remember { mutableIntStateOf(0) }
    var picked by remember { mutableIntStateOf(-1) }
    var showFeedback by remember { mutableStateOf(false) }
    var correctCount by remember { mutableIntStateOf(0) }

    val c = cases[currentIdx]

    LazyColumn(
        modifier = Modifier.widthIn(max = 840.dp).fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali") }
                Text("Lab 3: Keputusan CCP Suhu (${currentIdx + 1}/${cases.size})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }
        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        KitchenObjectGraphic("THERMOMETER", modifier = Modifier.size(60.dp))
                        Column {
                            Text(c.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Surface(shape = RoundedCornerShape(8.dp), color = PeachContainer) {
                                Text(
                                    c.reading,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = OnPeachContainer,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    Text(c.context, style = MaterialTheme.typography.bodyMedium)
                    actions.forEachIndexed { idx, label ->
                        val isSelected = picked == idx
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !showFeedback) { picked = idx },
                            shape = RoundedCornerShape(14.dp),
                            color = when {
                                showFeedback && idx == c.bestDecision -> MintContainer
                                showFeedback && isSelected && idx != c.bestDecision -> CoralContainer
                                isSelected -> SkyContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                        ) {
                            Text(label, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(14.dp))
                        }
                    }

                    if (showFeedback) {
                        val isRight = picked == c.bestDecision
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isRight) MintContainer else SoftYellowContainer
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(if (isRight) "Tepat!" else "Perlu Koreksi!", fontWeight = FontWeight.Bold)
                                Text(c.explanation, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Button(
                            onClick = {
                                if (currentIdx < cases.lastIndex) {
                                    currentIdx++
                                    picked = -1
                                    showFeedback = false
                                } else {
                                    val finalScore = ((correctCount * 100) / cases.size).toLong()
                                    onComplete(finalScore, "Lab CCP Suhu ($correctCount/${cases.size} tepat)")
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MintPrimary)
                        ) {
                            Text(if (currentIdx < cases.lastIndex) "Kasus Berikutnya" else "Selesaikan Lab & Simpan Skor")
                        }
                    } else {
                        Button(
                            onClick = {
                                if (picked == c.bestDecision) correctCount++
                                showFeedback = true
                            },
                            enabled = picked >= 0,
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MintPrimary)
                        ) {
                            Text("Konfirmasi Keputusan")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BranchingCaseRunner(
    scenario: KitchenCaseScenario,
    onBack: () -> Unit,
    onComplete: (BranchingOption) -> Unit
) {
    var selectedOption by remember { mutableStateOf<BranchingOption?>(null) }

    LazyColumn(
        modifier = Modifier.widthIn(max = 840.dp).fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali") }
                Column {
                    Text(scenario.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(scenario.visualSceneTag, style = MaterialTheme.typography.bodySmall, color = MintPrimary)
                }
            }
        }

        // 1. Situation & 2. Visual Condition & 3. Problem Identification
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = RoundedCornerShape(10.dp), color = PeachContainer) {
                        Text(
                            text = "Situasi Lapangan (${scenario.station})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = OnPeachContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(scenario.situation, style = MaterialTheme.typography.bodyMedium)
                    Surface(shape = RoundedCornerShape(12.dp), color = SoftYellowContainer) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Identifikasi Masalah Utama:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Text(scenario.problemToIdentify, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        // 4. Decision Options
        item {
            Text("Pilih Keputusan Tindakanmu:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        items(scenario.options, key = { it.id }) { opt ->
            val isChosen = selectedOption?.id == opt.id
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = selectedOption == null) { selectedOption = opt }
                    .testTag("option_${opt.id}"),
                shape = RoundedCornerShape(16.dp),
                color = when {
                    selectedOption == null -> MaterialTheme.colorScheme.surface
                    isChosen && opt.isBestChoice -> MintContainer
                    isChosen && !opt.isBestChoice -> CoralContainer
                    opt.isBestChoice -> MintContainer.copy(alpha = 0.4f)
                    else -> MaterialTheme.colorScheme.surfaceVariant
                },
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (isChosen) {
                        Icon(
                            imageVector = if (opt.isBestChoice) Icons.Rounded.CheckCircle else Icons.Rounded.Close,
                            contentDescription = null,
                            tint = if (opt.isBestChoice) MintPrimary else CoralDanger
                        )
                    }
                    Text(opt.actionLabel, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // 5-10. Consequence, Feedback, Why, Best Practice, Principle, Competency Mapping
        if (selectedOption != null) {
            val opt = selectedOption!!
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, if (opt.isBestChoice) MintPrimary else CoralDanger)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "${opt.feedbackTitle} (Skor: ${opt.scoreImpact}%)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (opt.isBestChoice) MintPrimary else CoralDanger
                        )
                        Surface(shape = RoundedCornerShape(12.dp), color = PeachContainer.copy(alpha = 0.6f)) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Konsekuensi Keputusan:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = OnPeachContainer)
                                Text(opt.consequence, style = MaterialTheme.typography.bodySmall, color = OnPeachContainer)
                            }
                        }
                        Text("Penjelasan Mengapa Benar/Salah:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Text(opt.whyRightOrWrong, style = MaterialTheme.typography.bodySmall)

                        Surface(shape = RoundedCornerShape(12.dp), color = MintContainer.copy(alpha = 0.6f)) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Best Practice di Dapur:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = OnMintContainer)
                                Text(opt.bestPractice, style = MaterialTheme.typography.bodySmall, color = OnMintContainer)
                            }
                        }
                        Text("Prinsip Keamanan Pangan: ${scenario.foodSafetyPrinciple}", style = MaterialTheme.typography.labelMedium, color = MintPrimary, fontWeight = FontWeight.Bold)
                        Text("Pemetaan SKKNI: ${scenario.competencyMapping}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { selectedOption = null },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Coba Opsi Lain")
                            }
                            Button(
                                onClick = { onComplete(opt) },
                                modifier = Modifier.weight(1f).testTag("save_case_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = MintPrimary),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Simpan Hasil")
                            }
                        }
                    }
                }
            }
        }
    }
}
