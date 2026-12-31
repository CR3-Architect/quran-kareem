package com.yourapp.qurankareem.feature.quran.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.yourapp.qurankareem.core.database.content.MushafPageLineEntity
import com.yourapp.qurankareem.core.datastore.MushafLayout
import com.yourapp.qurankareem.core.datastore.PageSurfaceTheme
import com.yourapp.qurankareem.core.datastore.TajweedPaletteId
import com.yourapp.qurankareem.core.designsystem.skins.PageSurfaceTokens
import com.yourapp.qurankareem.core.designsystem.skins.SurahBannerSkins
import com.yourapp.qurankareem.core.designsystem.tajweed.TajweedColorScheme
import com.yourapp.qurankareem.core.designsystem.tajweed.TajweedTextParser

/**
 * Multi-layout Mushaf page-swipe reader supporting 15-line Madani, 15-line IndoPak,
 * 16-line IndoPak, 13-line IndoPak, and 14-line IndoPak layouts.
 *
 * Section B.1 invariant: ALWAYS forces RTL page-swipe direction regardless of the
 * selected app UI language (English, French, Turkish, etc.) so pages turn like a printed Mushaf.
 */
@Composable
fun MushafReaderScreen(
    selectedLayout: MushafLayout,
    initialPageNumber: Int,
    pageSurfaceTheme: PageSurfaceTheme,
    bannerSkinId: String,
    tajweedEnabled: Boolean,
    tajweedPaletteId: TajweedPaletteId,
    activeSurahName: String,
    activeJuz: Int,
    activeHizb: Int,
    onSelectLayout: (MushafLayout) -> Unit,
    onPageChanged: (Int) -> Unit,
    pageLinesProvider: (layoutId: String, pageNumber: Int) -> List<MushafPageLineEntity>,
    modifier: Modifier = Modifier
) {
    val pageCount = selectedLayout.defaultPageCount.coerceAtLeast(1)
    val surfaceColors = PageSurfaceTokens.resolve(pageSurfaceTheme)
    val bannerSkin = SurahBannerSkins.byId(bannerSkinId)
    val tajweedPalette = TajweedColorScheme.resolve(tajweedPaletteId, surfaceColors.isDark)
    val pagerState = rememberPagerState(
        initialPage = (initialPageNumber - 1).coerceIn(0, pageCount - 1),
        pageCount = { pageCount }
    )

    LaunchedEffect(pagerState.currentPage) {
        onPageChanged(pagerState.currentPage + 1)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(surfaceColors.background)
    ) {
        // Section B.6: Single-source top toolbar bound to exact same active state as the Surah banner.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 50.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = activeSurahName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = surfaceColors.textPrimary
            )
            Text(
                text = "Page ${pagerState.currentPage + 1}/$pageCount · Juz $activeJuz · Hizb $activeHizb",
                style = MaterialTheme.typography.labelMedium,
                color = surfaceColors.textSecondary
            )
        }

        // Quick 13 / 14 / 15 / 16-line Mushaf layout selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MushafLayout.entries
                .filter { it != MushafLayout.AYAH_LIST }
                .forEach { layout ->
                    FilterChip(
                        selected = layout == selectedLayout,
                        onClick = { onSelectLayout(layout) },
                        label = { Text(layout.label) }
                    )
                }
        }

        // FORCE RTL LayoutDirection exclusively for the Mushaf pager regardless of app UI locale!
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { pageIdx ->
                val pageNumber = pageIdx + 1
                val lines = pageLinesProvider(selectedLayout.id, pageNumber)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    if (lines.isEmpty()) {
                        // Single-vector tinted banner preview when downloadable line pack is not yet installed.
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = bannerSkin.backgroundTint
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 14.dp, horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$activeSurahName · ${selectedLayout.linesPerPage}-Line Layout",
                                    color = bannerSkin.titleColor,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Box(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Download the ${selectedLayout.label} pack from Settings → Editions to view page $pageNumber offline.",
                                color = surfaceColors.textSecondary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    } else {
                        lines.forEach { line ->
                            val styled = TajweedTextParser.parse(
                                taggedText = line.lineText,
                                palette = tajweedPalette,
                                tajweedEnabled = tajweedEnabled
                            )
                            Text(
                                text = styled,
                                modifier = Modifier.fillMaxWidth(),
                                color = surfaceColors.textPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}
