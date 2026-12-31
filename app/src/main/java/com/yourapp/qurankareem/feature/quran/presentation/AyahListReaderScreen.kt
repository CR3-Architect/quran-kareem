package com.yourapp.qurankareem.feature.quran.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import com.yourapp.qurankareem.R
import com.yourapp.qurankareem.core.datastore.ArabicScript
import com.yourapp.qurankareem.core.datastore.ReaderPrefs
import com.yourapp.qurankareem.core.designsystem.skins.SurahBannerSkin
import com.yourapp.qurankareem.core.designsystem.skins.SurahBannerSkins
import com.yourapp.qurankareem.core.designsystem.skins.PageSurfaceTokens
import com.yourapp.qurankareem.core.designsystem.tajweed.TajweedColorScheme
import com.yourapp.qurankareem.core.designsystem.tajweed.TajweedRule
import com.yourapp.qurankareem.core.designsystem.tajweed.TajweedTextParser
import com.yourapp.qurankareem.core.support.WebReportLauncher

data class AyahReaderItem(
    val surahNumber: Int,
    val ayahNumber: Int,
    val juzNumber: Int,
    val hizbNumber: Int,
    val pageMadani: Int,
    val textPlain: String,
    val textTajweed: String,
    val textIndoPakPlain: String,
    val primaryTranslation: String,
    val primaryTranslationLabel: String,
    val secondaryTranslation: String? = null,
    val secondaryTranslationLabel: String? = null,
    val isBookmarked: Boolean = false,
    val hasNote: Boolean = false
)

data class SurahReaderHeaderState(
    val surahNumber: Int,
    val arabicName: String,
    val transliteratedName: String,
    val englishMeaning: String,
    val revelationType: String,
    val ayahCount: Int,
    val pageNumber: Int,
    val juzNumber: Int,
    val hizbNumber: Int,
    val showBismillah: Boolean = surahNumber != 1 && surahNumber != 9
)

/**
 * Default Ayah-by-Ayah scrolling Quran reader with:
 * - True color-coded Tajweed parsed from semantic rule tags (never plain black/blue only).
 * - Single-vector tinted [SurahHeaderBanner] bound to the exact same active state as the toolbar.
 * - Stacked primary + optional secondary translation views.
 * - Inline Play, Tafseer, Bookmark, Note & contextual Report a Problem actions.
 * - Tap-to-open [TajweedLegendSheet].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AyahListReaderScreen(
    header: SurahReaderHeaderState,
    ayahs: List<AyahReaderItem>,
    prefs: ReaderPrefs,
    activeAyahNumber: Int?,
    onSwitchToMushaf: () -> Unit,
    onToggleTajweed: () -> Unit,
    onPlayAyah: (Int) -> Unit,
    onOpenTafseer: (Int) -> Unit,
    onToggleBookmark: (Int) -> Unit,
    onAddNote: (Int) -> Unit,
    onOpenQuickSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val toolbarColor = MaterialTheme.colorScheme.primary.toArgb()
    val surfaceColors = PageSurfaceTokens.resolve(prefs.pageSurfaceTheme)
    val bannerSkin = SurahBannerSkins.byId(prefs.surahBannerSkinId)
    val tajweedPalette = TajweedColorScheme.resolve(prefs.tajweedPalette, surfaceColors.isDark)
    var showLegend by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(surfaceColors.background)
    ) {
        // Section B.6: Reader top toolbar driven by the exact same active header state as the banner.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 50.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${header.surahNumber}. ${header.transliteratedName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = surfaceColors.textPrimary
                )
                Text(
                    text = "Page ${header.pageNumber} · Juz ${header.juzNumber} · Hizb ${header.hizbNumber}",
                    style = MaterialTheme.typography.labelSmall,
                    color = surfaceColors.textSecondary
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { showLegend = true }) {
                    Icon(Icons.Rounded.HelpOutline, contentDescription = "Tajweed legend", tint = surfaceColors.textSecondary)
                }
                IconButton(onClick = onOpenQuickSettings) {
                    Icon(Icons.Rounded.Tune, contentDescription = "Quick reader settings", tint = surfaceColors.textPrimary)
                }
            }
        }

        // Mode & Tajweed toggle strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = true,
                onClick = {},
                label = { Text("Ayah List") },
                leadingIcon = { Icon(Icons.Rounded.AutoStories, contentDescription = null, modifier = Modifier.size(16.dp)) }
            )
            FilterChip(
                selected = false,
                onClick = onSwitchToMushaf,
                label = { Text("Mushaf Pages") }
            )
            FilterChip(
                selected = prefs.tajweedEnabled,
                onClick = onToggleTajweed,
                label = { Text(if (prefs.tajweedEnabled) "Tajweed ON" else "Tajweed OFF") }
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 114.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "surah_header_${header.surahNumber}") {
                SurahHeaderBanner(header = header, skin = bannerSkin)
            }

            if (header.showBismillah) {
                item(key = "bismillah_${header.surahNumber}") {
                    Text(
                        text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                        color = surfaceColors.textPrimary,
                        fontSize = (prefs.arabicFontSizeSp - 2f).sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    )
                }
            }

            items(ayahs, key = { "${it.surahNumber}:${it.ayahNumber}" }) { ayah ->
                val isPlayingAyah = activeAyahNumber == ayah.ayahNumber
                val rawSource = when {
                    prefs.arabicScript == ArabicScript.INDOPAK && !prefs.tajweedEnabled -> ayah.textIndoPakPlain
                    prefs.tajweedEnabled -> ayah.textTajweed
                    else -> ayah.textPlain
                }
                val styledArabic = remember(rawSource, prefs.tajweedEnabled, prefs.tajweedPalette, surfaceColors.isDark) {
                    TajweedTextParser.parse(
                        taggedText = rawSource,
                        palette = tajweedPalette,
                        tajweedEnabled = prefs.tajweedEnabled
                    )
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isPlayingAyah) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (surfaceColors.isDark) 0.35f else 0.65f)
                    } else {
                        surfaceColors.surface
                    },
                    border = if (isPlayingAyah) BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)) else null
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Top metadata & ornate ayah badge row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AyahMarkerBadge(
                                number = ayah.ayahNumber,
                                accentColor = bannerSkin.frameTint,
                                textColor = surfaceColors.textPrimary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onPlayAyah(ayah.ayahNumber) }, modifier = Modifier.size(34.dp)) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Play Ayah", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                }
                                IconButton(onClick = { onOpenTafseer(ayah.ayahNumber) }, modifier = Modifier.size(34.dp)) {
                                    Icon(Icons.Rounded.MenuBook, contentDescription = "Open Tafseer", tint = surfaceColors.textSecondary, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onToggleBookmark(ayah.ayahNumber) }, modifier = Modifier.size(34.dp)) {
                                    Icon(
                                        imageVector = if (ayah.isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                        contentDescription = "Bookmark Ayah",
                                        tint = if (ayah.isBookmarked) MaterialTheme.colorScheme.secondary else surfaceColors.textSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(onClick = { onAddNote(ayah.ayahNumber) }, modifier = Modifier.size(34.dp)) {
                                    Icon(
                                        Icons.Outlined.EditNote,
                                        contentDescription = "Add note",
                                        tint = if (ayah.hasNote) MaterialTheme.colorScheme.primary else surfaceColors.textSecondary,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        WebReportLauncher.launch(
                                            context = context,
                                            toolbarColor = toolbarColor,
                                            contextReference = "Surah ${ayah.surahNumber}:${ayah.ayahNumber}",
                                            activeEditionId = prefs.primaryTranslationId
                                        )
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(Icons.Rounded.BugReport, contentDescription = "Report error", tint = surfaceColors.textSecondary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        // Arabic Quran text (forced RTL direction)
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = styledArabic,
                                fontSize = prefs.arabicFontSizeSp.sp,
                                lineHeight = (prefs.arabicFontSizeSp * prefs.arabicLineHeightMultiplier).sp,
                                color = surfaceColors.textPrimary,
                                textAlign = TextAlign.Start,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (prefs.showPrimaryTranslation) {
                            HorizontalDivider(color = surfaceColors.divider)
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = ayah.primaryTranslationLabel,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = ayah.primaryTranslation,
                                    fontSize = prefs.translationFontSizeSp.sp,
                                    lineHeight = (prefs.translationFontSizeSp * 1.55f).sp,
                                    color = surfaceColors.textSecondary
                                )
                            }
                        }

                        if (prefs.showSecondaryTranslation && !ayah.secondaryTranslation.isNullOrBlank()) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = ayah.secondaryTranslationLabel.orEmpty(),
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = ayah.secondaryTranslation,
                                    fontSize = (prefs.translationFontSizeSp - 0.5f).sp,
                                    lineHeight = (prefs.translationFontSizeSp * 1.5f).sp,
                                    color = surfaceColors.textSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLegend) {
        ModalBottomSheet(onDismissRequest = { showLegend = false }) {
            TajweedLegendSheet(palette = tajweedPalette)
        }
    }
}

@Composable
fun SurahHeaderBanner(
    header: SurahReaderHeaderState,
    skin: SurahBannerSkin,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(82.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(skin.backgroundTint),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.bg_surah_banner_frame),
            contentDescription = null,
            colorFilter = ColorFilter.tint(skin.frameTint),
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize().padding(4.dp)
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = header.arabicName,
                color = skin.titleColor,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${header.transliteratedName} · ${header.englishMeaning} · ${header.ayahCount} ayahs",
                color = skin.titleColor.copy(alpha = 0.78f),
                fontSize = 11.5.sp
            )
        }
    }
}

@Composable
fun AyahMarkerBadge(
    number: Int,
    accentColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(30.dp)
            .clip(CircleShape)
            .border(1.5.dp, accentColor.copy(alpha = 0.65f), CircleShape)
            .background(accentColor.copy(alpha = 0.10f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = number.toString(),
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}

@Composable
fun TajweedLegendSheet(
    palette: TajweedColorScheme,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Tajweed Color Guide",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Colors are theme-adaptive and derived from semantic rule markers so Arabic text stays unaltered and searchable.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(4.dp))
        TajweedRule.entries.forEach { rule ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(palette.colorFor(rule))
                )
                Column(Modifier.weight(1f)) {
                    Text(rule.displayName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text(rule.shortExplanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}
