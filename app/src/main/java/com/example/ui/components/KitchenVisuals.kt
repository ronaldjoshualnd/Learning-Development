package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DinnerDining
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.SetMeal
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.LavenderContainer
import com.example.ui.theme.MintContainer
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.PeachContainer
import com.example.ui.theme.PeachTertiary
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SkySecondary
import com.example.ui.theme.SoftYellow
import com.example.ui.theme.SoftYellowContainer
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun KitchenObjectGraphic(
    visualType: String,
    modifier: Modifier = Modifier
) {
    when (visualType) {
        "CUTTING_BOARD" -> {
            Canvas(modifier = modifier) {
                val colors = listOf(
                    Color(0xFFE05260), // Merah
                    Color(0xFFF2B63D), // Kuning
                    Color(0xFF2D89C8), // Biru
                    Color(0xFF28A776), // Hijau
                    Color(0xFFF3F6F5), // Putih
                    Color(0xFF8C624A)  // Cokelat
                )
                val bw = size.width * 0.28f
                val bh = size.height * 0.36f
                colors.forEachIndexed { idx, col ->
                    val colIdx = idx % 3
                    val rowIdx = idx / 3
                    val x = size.width * (0.06f + colIdx * 0.31f)
                    val y = size.height * (0.10f + rowIdx * 0.44f)
                    drawRoundRect(
                        color = col,
                        topLeft = Offset(x, y),
                        size = Size(bw, bh),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    drawRoundRect(
                        color = Color(0x33000000),
                        topLeft = Offset(x, y),
                        size = Size(bw, bh),
                        cornerRadius = CornerRadius(10f, 10f),
                        style = Stroke(width = 2f)
                    )
                    // Handle slot
                    drawRoundRect(
                        color = Color(0x55FFFFFF),
                        topLeft = Offset(x + bw * 0.28f, y + bh * 0.14f),
                        size = Size(bw * 0.44f, bh * 0.14f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
            }
        }
        "THERMOMETER" -> {
            Canvas(modifier = modifier) {
                val cx = size.width * 0.5f
                // Probe stem
                drawLine(
                    color = Color(0xFF6B7F7A),
                    start = Offset(cx - 28f, size.height * 0.85f),
                    end = Offset(cx + 10f, size.height * 0.42f),
                    strokeWidth = 10f,
                    cap = StrokeCap.Round
                )
                // Digital head
                drawRoundRect(
                    color = PeachTertiary,
                    topLeft = Offset(cx - 4f, size.height * 0.10f),
                    size = Size(size.width * 0.44f, size.height * 0.40f),
                    cornerRadius = CornerRadius(18f, 18f)
                )
                drawRoundRect(
                    color = MintContainer,
                    topLeft = Offset(cx + 6f, size.height * 0.16f),
                    size = Size(size.width * 0.28f, size.height * 0.18f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
            }
        }
        "REFRIGERATOR" -> {
            Canvas(modifier = modifier) {
                val left = size.width * 0.16f
                val top = size.height * 0.08f
                val w = size.width * 0.68f
                val h = size.height * 0.84f
                drawRoundRect(
                    color = Color(0xFFE8F4F8),
                    topLeft = Offset(left, top),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(16f, 16f)
                )
                drawRoundRect(
                    color = SkySecondary,
                    topLeft = Offset(left, top),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(16f, 16f),
                    style = Stroke(width = 4f)
                )
                val shelfColors = listOf(
                    MintPrimary,      // RTE top
                    Color(0xFF39A96B),// Sayur
                    SkySecondary,     // Seafood
                    PeachTertiary,    // Beef
                    CoralDanger       // Poultry bottom
                )
                shelfColors.forEachIndexed { i, c ->
                    val sy = top + (h * 0.12f) + i * (h * 0.165f)
                    drawLine(
                        color = Color(0xFF9AB8C4),
                        start = Offset(left + 12f, sy + 18f),
                        end = Offset(left + w - 12f, sy + 18f),
                        strokeWidth = 3f
                    )
                    drawRoundRect(
                        color = c.copy(alpha = 0.85f),
                        topLeft = Offset(left + 18f, sy),
                        size = Size(w - 36f, 14f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
            }
        }
        else -> {
            val (bg, tint, icon) = when (visualType) {
                "KNIFE" -> Triple(SkyContainer, SkySecondary, Icons.Rounded.ContentCut)
                "GLOVES" -> Triple(SkyContainer, SkySecondary, Icons.Rounded.PanTool)
                "APRON" -> Triple(MintContainer, MintPrimary, Icons.Rounded.Kitchen)
                "FREEZER" -> Triple(SkyContainer, SkySecondary, Icons.Rounded.AcUnit)
                "CONTAINER" -> Triple(LavenderContainer, Color(0xFF7461CC), Icons.Rounded.Inventory2)
                "SANITIZER" -> Triple(SoftYellowContainer, SoftYellow, Icons.Rounded.CleaningServices)
                "RAW_CHICKEN" -> Triple(SoftYellowContainer, SoftYellow, Icons.Rounded.SetMeal)
                "RAW_MEAT" -> Triple(CoralContainer, CoralDanger, Icons.Rounded.SetMeal)
                "SEAFOOD" -> Triple(SkyContainer, SkySecondary, Icons.Rounded.SetMeal)
                "VEGETABLES" -> Triple(MintContainer, MintPrimary, Icons.Rounded.Eco)
                "COOKED_FOOD" -> Triple(PeachContainer, PeachTertiary, Icons.Rounded.DinnerDining)
                "STORAGE_RACK" -> Triple(MintContainer, MintPrimary, Icons.Rounded.ViewAgenda)
                "FOOD_LABEL" -> Triple(SoftYellowContainer, SoftYellow, Icons.Rounded.Label)
                "TRASH_BIN" -> Triple(CoralContainer, CoralDanger, Icons.Rounded.DeleteOutline)
                else -> Triple(MintContainer, MintPrimary, Icons.Rounded.Thermostat)
            }
            Surface(
                modifier = modifier,
                shape = RoundedCornerShape(18.dp),
                color = bg
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = icon,
                        contentDescription = visualType,
                        tint = tint,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun VisualCueBanner(cue: String) {
    when {
        cue.startsWith("BOARD_") -> {
            val (boardColor, label) = when (cue) {
                "BOARD_YELLOW" -> SoftYellow to "Talenan Kode Warna: KUNING"
                "BOARD_BLUE" -> SkySecondary to "Talenan Kode Warna: BIRU"
                else -> MintPrimary to "Talenan Kode Warna"
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Canvas(modifier = Modifier.size(64.dp, 44.dp)) {
                        drawRoundRect(
                            color = boardColor,
                            size = size,
                            cornerRadius = CornerRadius(12f, 12f)
                        )
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.65f),
                            topLeft = Offset(size.width * 0.25f, size.height * 0.16f),
                            size = Size(size.width * 0.5f, size.height * 0.18f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                    }
                    Column {
                        Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "Identifikasi bahan yang tepat untuk talenan ini",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        cue.startsWith("THERMOMETER_") -> {
            val (reading, accent, desc) = when (cue) {
                "THERMOMETER_POULTRY" -> Triple("Probe: Dada Ayam", PeachTertiary, "Cek batas kritis suhu inti unggas")
                "THERMOMETER_REHEAT" -> Triple("Probe: 60.0°C", SoftYellow, "Status Reheating dari Chiller")
                "THERMOMETER_HOLDING" -> Triple("Hot Hold: 53.0°C", CoralDanger, "Menyimpang di bawah 60°C (1 jam)")
                else -> Triple("5°C – 60°C", CoralDanger, "Zona Bahaya Pertumbuhan Bakteri")
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = accent.copy(alpha = 0.12f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KitchenObjectGraphic("THERMOMETER", modifier = Modifier.size(56.dp))
                    Column {
                        Text(reading, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = accent)
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        cue == "FRIDGE_ZONE" -> {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SkyContainer.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    KitchenObjectGraphic("REFRIGERATOR", modifier = Modifier.size(56.dp))
                    Column {
                        Text("Visual Chiller 5 Rak Vertikal", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "Perhatikan urutan bahan siap saji hingga unggas mentah agar aman dari tetesan",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        else -> {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MintContainer.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Kitchen, contentDescription = null, tint = MintPrimary, modifier = Modifier.size(20.dp))
                    Text(
                        text = "Konteks Visual: $cue",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun FatTomPetriVisualizer(
    riskScore: Int, // 0..100
    temperatureC: Int,
    modifier: Modifier = Modifier
) {
    val riskColor = when {
        riskScore >= 70 -> CoralDanger
        riskScore >= 40 -> SoftYellow
        else -> MintPrimary
    }
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(168.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val r = size.minDimension / 2f - 8f
                val center = Offset(size.width / 2f, size.height / 2f)

                // Petri dish rim
                drawCircle(
                    color = riskColor.copy(alpha = 0.14f),
                    radius = r,
                    center = center
                )
                drawCircle(
                    color = riskColor,
                    radius = r,
                    center = center,
                    style = Stroke(width = 6f)
                )

                // Conceptual bacterial colonies proportional to riskScore
                val colonyCount = (riskScore / 6).coerceIn(1, 18)
                for (i in 0 until colonyCount) {
                    val angle = (i * 137.5) * (Math.PI / 180.0)
                    val dist = r * 0.72f * kotlin.math.sqrt((i + 1) / 18f)
                    val px = center.x + (cos(angle) * dist).toFloat()
                    val py = center.y + (sin(angle) * dist).toFloat()
                    val dotRadius = 5f + (riskScore / 20f)
                    drawCircle(
                        color = riskColor.copy(alpha = 0.78f),
                        radius = dotRadius,
                        center = Offset(px, py)
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "$riskScore%",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = riskColor
                    )
                    Text(
                        text = "${temperatureC}°C",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
