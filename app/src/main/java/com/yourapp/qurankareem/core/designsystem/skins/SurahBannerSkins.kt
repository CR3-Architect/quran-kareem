package com.yourapp.qurankareem.core.designsystem.skins

import androidx.compose.ui.graphics.Color
import com.yourapp.qurankareem.core.datastore.PageSurfaceTheme

/**
 * 6 ornamental Surah Title Banner color presets rendered from ONE tintable vector frame.
 * Zero heavy PNGs, zero lock/crown badges.
 */
data class SurahBannerSkin(
    val id: String,
    val label: String,
    val frameTint: Color,
    val backgroundTint: Color,
    val titleColor: Color
)

object SurahBannerSkins {
    val All = listOf(
        SurahBannerSkin("emerald", "Emerald", Color(0xFF1B6B4A), Color(0xFFE9F4EE), Color(0xFF113F2C)),
        SurahBannerSkin("cream_gold", "Cream Gold", Color(0xFFA98245), Color(0xFFF8F1E1), Color(0xFF3E2F16)),
        SurahBannerSkin("coral", "Terracotta", Color(0xFFB35342), Color(0xFFFBEEEC), Color(0xFF4F221A)),
        SurahBannerSkin("sky", "Sapphire Sky", Color(0xFF28668C), Color(0xFFEBF3F8), Color(0xFF13364B)),
        SurahBannerSkin("mint", "Sage Mint", Color(0xFF2E7D6B), Color(0xFFEBF6F3), Color(0xFF144238)),
        SurahBannerSkin("violet", "Plum Slate", Color(0xFF5D4B7A), Color(0xFFF2EFF7), Color(0xFF2F2540))
    )

    fun byId(id: String): SurahBannerSkin = All.firstOrNull { it.id == id } ?: All.first()
}

data class PageSurfaceColors(
    val background: Color,
    val surface: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val divider: Color,
    val isDark: Boolean
)

object PageSurfaceTokens {
    fun resolve(theme: PageSurfaceTheme): PageSurfaceColors = when (theme) {
        PageSurfaceTheme.WHITE -> PageSurfaceColors(
            background = Color(0xFFFFFFFF),
            surface = Color(0xFFF8F9FA),
            textPrimary = Color(0xFF141816),
            textSecondary = Color(0xFF56605B),
            divider = Color(0x14000000),
            isDark = false
        )
        PageSurfaceTheme.PARCHMENT -> PageSurfaceColors(
            background = Color(0xFFF6F4EF),
            surface = Color(0xFFFFFFFF),
            textPrimary = Color(0xFF151B18),
            textSecondary = Color(0xFF5C6761),
            divider = Color(0x16141C18),
            isDark = false
        )
        PageSurfaceTheme.SEPIA -> PageSurfaceColors(
            background = Color(0xFFF2E6CF),
            surface = Color(0xFFF8EFE0),
            textPrimary = Color(0xFF2D2315),
            textSecondary = Color(0xFF6A583E),
            divider = Color(0x1F4A361C),
            isDark = false
        )
        PageSurfaceTheme.DARK -> PageSurfaceColors(
            background = Color(0xFF0A0D0C),
            surface = Color(0xFF131916),
            textPrimary = Color(0xFFF1F4F2),
            textSecondary = Color(0xFF93A099),
            divider = Color(0x14FFFFFF),
            isDark = true
        )
    }
}
