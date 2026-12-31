package com.yourapp.qurankareem.core.designsystem.tajweed

import androidx.compose.ui.graphics.Color
import com.yourapp.qurankareem.core.datastore.TajweedPaletteId

/**
 * True color-coded Tajweed palettes mapped strictly from semantic rules.
 * Ensures legibility on White, Parchment, Sepia, and Dark reader surfaces.
 */
data class TajweedColorScheme(
    val id: TajweedPaletteId,
    val colors: Map<TajweedRule, Color>
) {
    fun colorFor(rule: TajweedRule): Color = colors[rule] ?: Color.Unspecified

    companion object {
        val Standard = TajweedColorScheme(
            id = TajweedPaletteId.STANDARD,
            colors = mapOf(
                TajweedRule.MADD_6 to Color(0xFFA81212),
                TajweedRule.MADD_4_5 to Color(0xFFD14900),
                TajweedRule.MADD_2 to Color(0xFFD97706),
                TajweedRule.GHUNNAH to Color(0xFF15803D),
                TajweedRule.IDGHAM_GHUNNAH to Color(0xFF16A34A),
                TajweedRule.IKHFA to Color(0xFF047857),
                TajweedRule.IQLAB to Color(0xFF0F766E),
                TajweedRule.QALQALAH to Color(0xFF1D4ED8),
                TajweedRule.TAFKHEEM to Color(0xFF5C4B28),
                TajweedRule.SILENT to Color(0xFF8B9490),
                TajweedRule.HAMZAT_WASL to Color(0xFF9CA3AF)
            )
        )

        val HighContrast = TajweedColorScheme(
            id = TajweedPaletteId.HIGH_CONTRAST,
            colors = mapOf(
                TajweedRule.MADD_6 to Color(0xFF8A0000),
                TajweedRule.MADD_4_5 to Color(0xFFBF360C),
                TajweedRule.MADD_2 to Color(0xFFB45309),
                TajweedRule.GHUNNAH to Color(0xFF0B5E2B),
                TajweedRule.IDGHAM_GHUNNAH to Color(0xFF117A37),
                TajweedRule.IKHFA to Color(0xFF005B45),
                TajweedRule.IQLAB to Color(0xFF004D40),
                TajweedRule.QALQALAH to Color(0xFF0D47A1),
                TajweedRule.TAFKHEEM to Color(0xFF4A3728),
                TajweedRule.SILENT to Color(0xFF6B7280),
                TajweedRule.HAMZAT_WASL to Color(0xFF737373)
            )
        )

        // Okabe-Ito-inspired palette distinguishing Madd, Ghunnah, Qalqalah, and Silent without red/green reliance.
        val Colorblind = TajweedColorScheme(
            id = TajweedPaletteId.COLORBLIND,
            colors = mapOf(
                TajweedRule.MADD_6 to Color(0xFFD55E00),
                TajweedRule.MADD_4_5 to Color(0xFFE69F00),
                TajweedRule.MADD_2 to Color(0xFFB87A00),
                TajweedRule.GHUNNAH to Color(0xFF009E73),
                TajweedRule.IDGHAM_GHUNNAH to Color(0xFF007B5F),
                TajweedRule.IKHFA to Color(0xFF56B4E9),
                TajweedRule.IQLAB to Color(0xFF2B8CBE),
                TajweedRule.QALQALAH to Color(0xFF0052A3),
                TajweedRule.TAFKHEEM to Color(0xFF6B4C35),
                TajweedRule.SILENT to Color(0xFF8C8C8C),
                TajweedRule.HAMZAT_WASL to Color(0xFF9E9E9E)
            )
        )

        val DarkAdapted = TajweedColorScheme(
            id = TajweedPaletteId.DARK_ADAPTED,
            colors = mapOf(
                TajweedRule.MADD_6 to Color(0xFFFF6B6B),
                TajweedRule.MADD_4_5 to Color(0xFFFF9A56),
                TajweedRule.MADD_2 to Color(0xFFF6C453),
                TajweedRule.GHUNNAH to Color(0xFF5EE397),
                TajweedRule.IDGHAM_GHUNNAH to Color(0xFF7CE8AA),
                TajweedRule.IKHFA to Color(0xFF4FD1C5),
                TajweedRule.IQLAB to Color(0xFF38BDF8),
                TajweedRule.QALQALAH to Color(0xFF6EA8FE),
                TajweedRule.TAFKHEEM to Color(0xFFD6B980),
                TajweedRule.SILENT to Color(0xFF7D8882),
                TajweedRule.HAMZAT_WASL to Color(0xFF6F7A74)
            )
        )

        fun resolve(paletteId: TajweedPaletteId, isDarkSurface: Boolean): TajweedColorScheme {
            if (isDarkSurface && paletteId == TajweedPaletteId.STANDARD) return DarkAdapted
            return when (paletteId) {
                TajweedPaletteId.STANDARD -> Standard
                TajweedPaletteId.HIGH_CONTRAST -> HighContrast
                TajweedPaletteId.COLORBLIND -> Colorblind
                TajweedPaletteId.DARK_ADAPTED -> DarkAdapted
            }
        }
    }
}
