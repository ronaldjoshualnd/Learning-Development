package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private fun buildLightScheme(paletteKey: String): ColorScheme {
    val (primary, primaryContainer, onPrimaryContainer, secondary) = when (paletteKey.uppercase()) {
        "OCEAN" -> QuadColors(Color(0xFF0E7490), Color(0xFFCFFAFE), Color(0xFF083344), Color(0xFF2563EB))
        "TERRACOTTA" -> QuadColors(Color(0xFFC2410C), Color(0xFFFFEDD5), Color(0xFF431407), Color(0xFFB45309))
        "INDIGO" -> QuadColors(Color(0xFF4338CA), Color(0xFFE0E7FF), Color(0xFF1E1B4B), Color(0xFF7C3AED))
        "SLATE" -> QuadColors(Color(0xFF334155), Color(0xFFE2E8F0), Color(0xFF0F172A), Color(0xFF0F766E))
        else -> QuadColors(MintPrimary, MintContainer, OnMintContainer, SkySecondary)
    }
    return lightColorScheme(
        primary = primary,
        onPrimary = Color.White,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = secondary,
        onSecondary = Color.White,
        secondaryContainer = SkyContainer,
        onSecondaryContainer = OnSkyContainer,
        tertiary = PeachTertiary,
        onTertiary = Color.White,
        tertiaryContainer = PeachContainer,
        onTertiaryContainer = OnPeachContainer,
        error = CoralDanger,
        onError = Color.White,
        errorContainer = CoralContainer,
        onErrorContainer = OnCoralContainer,
        background = CreamBackground,
        onBackground = InkDark,
        surface = SurfaceWhite,
        onSurface = InkDark,
        surfaceVariant = SurfaceSubtle,
        onSurfaceVariant = InkMuted,
        outline = OutlineSoft,
        outlineVariant = OutlineSoft
    )
}

private fun buildDarkScheme(paletteKey: String): ColorScheme {
    val (primary, container) = when (paletteKey.uppercase()) {
        "OCEAN" -> Color(0xFF67E8F9) to Color(0xFF164E63)
        "TERRACOTTA" -> Color(0xFFFDBA74) to Color(0xFF7C2D12)
        "INDIGO" -> Color(0xFFA5B4FC) to Color(0xFF312E81)
        "SLATE" -> Color(0xFFCBD5E1) to Color(0xFF334155)
        else -> DarkMintPrimary to Color(0xFF155143)
    }
    return darkColorScheme(
        primary = primary,
        onPrimary = Color(0xFF062922),
        primaryContainer = container,
        onPrimaryContainer = Color(0xFFE6FAF5),
        secondary = Color(0xFF8CCDF9),
        onSecondary = Color(0xFF083554),
        secondaryContainer = Color(0xFF164A70),
        onSecondaryContainer = SkyContainer,
        tertiary = Color(0xFFFFB598),
        onTertiary = Color(0xFF562008),
        tertiaryContainer = Color(0xFF7A3519),
        onTertiaryContainer = PeachContainer,
        error = Color(0xFFFFB3BA),
        onError = Color(0xFF680013),
        errorContainer = Color(0xFF911B29),
        onErrorContainer = CoralContainer,
        background = DarkBackground,
        onBackground = Color(0xFFE4F2EE),
        surface = DarkSurface,
        onSurface = Color(0xFFE4F2EE),
        surfaceVariant = DarkSurfaceVariant,
        onSurfaceVariant = Color(0xFFAEC5BE),
        outline = Color(0xFF2D453E),
        outlineVariant = Color(0xFF263B35)
    )
}

private data class QuadColors(
    val primary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color
)

@Composable
fun DapurSiapTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    paletteKey: String = "MINT",
    cardRadiusDp: Int = 20,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) buildDarkScheme(paletteKey) else buildLightScheme(paletteKey)
    val safeRadius = cardRadiusDp.coerceIn(8, 32)
    val dynamicShapes = Shapes(
        small = RoundedCornerShape((safeRadius - 6).coerceAtLeast(6).dp),
        medium = RoundedCornerShape(safeRadius.dp),
        large = RoundedCornerShape((safeRadius + 6).coerceAtMost(32).dp),
        extraLarge = RoundedCornerShape((safeRadius + 10).coerceAtMost(36).dp)
    )
    MaterialTheme(
        colorScheme = colorScheme,
        typography = DapurSiapTypography,
        shapes = dynamicShapes,
        content = content
    )
}
