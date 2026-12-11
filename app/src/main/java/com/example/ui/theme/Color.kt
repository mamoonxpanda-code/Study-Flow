package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// StudyFlow Redesigned "Obsidian Prism" Offline Palette
val ObsidianCanvas = Color(0xFF09090F)
val ObsidianSurface = Color(0xFF11111B)
val ObsidianCard = Color(0xFF161625)
val ObsidianElevated = Color(0xFF1F1F33)
val ObsidianBorder = Color(0xFF2B2B45)

val PrismViolet = Color(0xFF8B5CF6)
val PrismVioletBright = Color(0xFFA78BFA)
val PrismVioletSoft = Color(0xFF2A1D4D)
val PrismVioletGlow = Color(0x458B5CF6)

val CyberMint = Color(0xFF10E8B2)
val ElectricFuchsia = Color(0xFFD946EF)
val SolarAmber = Color(0xFFFFB03A)
val CrimsonCoral = Color(0xFFFF5C7C)

// Semantic aliases preserved for cross-screen visual harmony
val MidnightBlack = ObsidianCanvas
val MidnightOled = Color(0xFF050509)
val DeepSpaceBg = Color(0xFF070F0E)

val DeepNavy = ObsidianSurface
val DeepNavyElevated = ObsidianElevated
val DeepNavyCard = ObsidianCard
val DeepNavyBorder = ObsidianBorder

val ElectricBlue = PrismViolet
val ElectricBlueBright = PrismVioletBright
val ElectricBlueSoft = PrismVioletSoft
val ElectricBlueGlow = PrismVioletGlow

val CyanPulse = CyberMint
val IndigoAccent = ElectricFuchsia
val EmeraldSuccess = CyberMint
val AmberWarning = SolarAmber
val CoralDanger = CrimsonCoral

val TextPrimary = Color(0xFFF6F6FC)
val TextSecondary = Color(0xFFA5A6C4)
val TextMuted = Color(0xFF6B6D8E)

data class SubjectColorTheme(
    val idHex: String,
    val name: String,
    val start: Color,
    val end: Color
)

val SubjectColorThemes = listOf(
    SubjectColorTheme("#7C3AED", "Electric Violet", Color(0xFF7C3AED), Color(0xFFEC4899)),
    SubjectColorTheme("#0EA5E9", "Ocean Cyan", Color(0xFF2563EB), Color(0xFF06B6D4)),
    SubjectColorTheme("#10B981", "Emerald Mint", Color(0xFF059669), Color(0xFF14B8A6)),
    SubjectColorTheme("#F97316", "Sunset Amber", Color(0xFFEA580C), Color(0xFFF59E0B)),
    SubjectColorTheme("#EC4899", "Berry Rose", Color(0xFFDB2777), Color(0xFFF43F5E)),
    SubjectColorTheme("#6366F1", "Cosmic Indigo", Color(0xFF4F46E5), Color(0xFF8B5CF6)),
    SubjectColorTheme("#14B8A6", "Aurora Teal", Color(0xFF0D9488), Color(0xFF3B82F6)),
    SubjectColorTheme("#E11D48", "Crimson Flare", Color(0xFFE11D48), Color(0xFFF97316))
)

val SubjectPalette = SubjectColorThemes.map { it.idHex }

fun subjectGradientFor(hex: String): Pair<Color, Color> {
    val normalized = hex.trim().uppercase()
    SubjectColorThemes.firstOrNull { it.idHex.equals(normalized, ignoreCase = true) }?.let {
        return it.start to it.end
    }
    return when (normalized) {
        "#8B5CF6", "#A78BFA" -> Color(0xFF7C3AED) to Color(0xFFEC4899)
        "#10E8B2", "#2DD4BF" -> Color(0xFF059669) to Color(0xFF14B8A6)
        "#D946EF" -> Color(0xFFC026D3) to Color(0xFF6366F1)
        "#FFB03A" -> Color(0xFFEA580C) to Color(0xFFF59E0B)
        "#38BDF8", "#00A3FF" -> Color(0xFF2563EB) to Color(0xFF06B6D4)
        "#FF5C7C" -> Color(0xFFDB2777) to Color(0xFFF43F5E)
        else -> {
            val base = runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(Color(0xFF7C3AED))
            val shifted = Color(
                red = (base.red * 0.72f + 0.25f).coerceIn(0f, 1f),
                green = (base.green * 0.72f + 0.12f).coerceIn(0f, 1f),
                blue = (base.blue * 0.85f + 0.15f).coerceIn(0f, 1f),
                alpha = 1f
            )
            base to shifted
        }
    }
}

