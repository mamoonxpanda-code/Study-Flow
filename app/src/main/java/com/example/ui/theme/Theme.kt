package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class StudyFlowExtendedColors(
    val glowPrimary: Color = PrismVioletGlow,
    val accentSecondary: Color = CyberMint,
    val cyanAccent: Color = CyberMint,
    val success: Color = CyberMint,
    val warning: Color = SolarAmber,
    val danger: Color = CrimsonCoral,
    val cardSurface: Color = ObsidianCard,
    val cardElevated: Color = ObsidianElevated,
    val cardBorder: Color = ObsidianBorder,
    val navDockSurface: Color = Color(0xFF141422),
    val textMuted: Color = TextMuted
)

val LocalStudyFlowColors = staticCompositionLocalOf { StudyFlowExtendedColors() }

enum class StudyFlowThemeVariant(val label: String, val chipTitle: String) {
    OBSIDIAN_PRISM("Obsidian Prism", "Obsidian"),
    EMERALD_CARBON("Emerald Carbon", "Emerald"),
    SOLAR_EMBER("Solar Ember", "Solar");

    companion object {
        fun fromRaw(raw: String?): StudyFlowThemeVariant = when (raw?.uppercase()) {
            "OBSIDIAN_PRISM", "MIDNIGHT" -> OBSIDIAN_PRISM
            "EMERALD_CARBON", "DEEP_SPACE" -> EMERALD_CARBON
            "SOLAR_EMBER", "OLED_BLUE" -> SOLAR_EMBER
            else -> OBSIDIAN_PRISM
        }
    }
}

private fun colorSchemeFor(variant: StudyFlowThemeVariant) = when (variant) {
    StudyFlowThemeVariant.OBSIDIAN_PRISM -> darkColorScheme(
        primary = PrismViolet,
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = PrismVioletSoft,
        onPrimaryContainer = TextPrimary,
        secondary = CyberMint,
        onSecondary = Color(0xFF002018),
        secondaryContainer = Color(0xFF0F352E),
        onSecondaryContainer = TextPrimary,
        tertiary = ElectricFuchsia,
        onTertiary = Color(0xFFFFFFFF),
        background = ObsidianCanvas,
        onBackground = TextPrimary,
        surface = ObsidianSurface,
        onSurface = TextPrimary,
        surfaceVariant = ObsidianCard,
        onSurfaceVariant = TextSecondary,
        surfaceContainerLowest = MidnightOled,
        surfaceContainerLow = Color(0xFF0E0E17),
        surfaceContainer = ObsidianSurface,
        surfaceContainerHigh = ObsidianCard,
        surfaceContainerHighest = ObsidianElevated,
        outline = ObsidianBorder,
        outlineVariant = Color(0xFF212138),
        error = CrimsonCoral,
        onError = Color(0xFF28000A)
    )
    StudyFlowThemeVariant.EMERALD_CARBON -> darkColorScheme(
        primary = Color(0xFF10E8A8),
        onPrimary = Color(0xFF002016),
        primaryContainer = Color(0xFF0E382C),
        onPrimaryContainer = TextPrimary,
        secondary = Color(0xFF38BDF8),
        onSecondary = Color(0xFF001C28),
        secondaryContainer = Color(0xFF102E42),
        onSecondaryContainer = TextPrimary,
        tertiary = PrismVioletBright,
        onTertiary = Color(0xFF1B0B38),
        background = Color(0xFF060E0D),
        onBackground = TextPrimary,
        surface = Color(0xFF0B1615),
        onSurface = TextPrimary,
        surfaceVariant = Color(0xFF101F1E),
        onSurfaceVariant = Color(0xFF96B8B3),
        surfaceContainerLowest = Color(0xFF030807),
        surfaceContainerLow = Color(0xFF091312),
        surfaceContainer = Color(0xFF0D1A19),
        surfaceContainerHigh = Color(0xFF122422),
        surfaceContainerHighest = Color(0xFF19302D),
        outline = Color(0xFF21423E),
        outlineVariant = Color(0xFF162E2B),
        error = CrimsonCoral,
        onError = Color(0xFF28000A)
    )
    StudyFlowThemeVariant.SOLAR_EMBER -> darkColorScheme(
        primary = Color(0xFFFF9F43),
        onPrimary = Color(0xFF261200),
        primaryContainer = Color(0xFF42250C),
        onPrimaryContainer = TextPrimary,
        secondary = Color(0xFFFF5E7E),
        onSecondary = Color(0xFF2B000D),
        secondaryContainer = Color(0xFF421422),
        onSecondaryContainer = TextPrimary,
        tertiary = Color(0xFF38BDF8),
        onTertiary = Color(0xFF001C28),
        background = Color(0xFF0D090A),
        onBackground = TextPrimary,
        surface = Color(0xFF161012),
        onSurface = TextPrimary,
        surfaceVariant = Color(0xFF1E1619),
        onSurfaceVariant = Color(0xFFC4A7AE),
        surfaceContainerLowest = Color(0xFF070506),
        surfaceContainerLow = Color(0xFF120C0E),
        surfaceContainer = Color(0xFF191215),
        surfaceContainerHigh = Color(0xFF23191D),
        surfaceContainerHighest = Color(0xFF2E2126),
        outline = Color(0xFF422F36),
        outlineVariant = Color(0xFF2E2025),
        error = CrimsonCoral,
        onError = Color(0xFF28000A)
    )
}

val StudyFlowShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun StudyFlowTheme(
    variant: StudyFlowThemeVariant = StudyFlowThemeVariant.OBSIDIAN_PRISM,
    content: @Composable () -> Unit
) {
    val extendedColors = when (variant) {
        StudyFlowThemeVariant.OBSIDIAN_PRISM -> StudyFlowExtendedColors()
        StudyFlowThemeVariant.EMERALD_CARBON -> StudyFlowExtendedColors(
            glowPrimary = Color(0x4010E8A8),
            accentSecondary = Color(0xFF38BDF8),
            cardSurface = Color(0xFF101F1E),
            cardElevated = Color(0xFF172D2B),
            cardBorder = Color(0xFF21423E),
            navDockSurface = Color(0xFF0E1D1B)
        )
        StudyFlowThemeVariant.SOLAR_EMBER -> StudyFlowExtendedColors(
            glowPrimary = Color(0x45FF9F43),
            accentSecondary = Color(0xFFFF5E7E),
            cardSurface = Color(0xFF1D1518),
            cardElevated = Color(0xFF2A1E22),
            cardBorder = Color(0xFF402D34),
            navDockSurface = Color(0xFF1A1215)
        )
    }

    CompositionLocalProvider(LocalStudyFlowColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorSchemeFor(variant),
            typography = StudyFlowTypography,
            shapes = StudyFlowShapes,
            content = content
        )
    }
}
