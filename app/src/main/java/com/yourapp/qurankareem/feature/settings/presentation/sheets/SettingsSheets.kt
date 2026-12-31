package com.yourapp.qurankareem.feature.settings.presentation.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yourapp.qurankareem.core.datastore.ArabicScript
import com.yourapp.qurankareem.core.datastore.AudioResumeBehavior
import com.yourapp.qurankareem.core.datastore.MushafLayout
import com.yourapp.qurankareem.core.datastore.PageSurfaceTheme
import com.yourapp.qurankareem.core.datastore.ReaderPrefs
import com.yourapp.qurankareem.core.datastore.TajweedPaletteId
import com.yourapp.qurankareem.core.designsystem.skins.PageSurfaceTokens
import com.yourapp.qurankareem.core.designsystem.skins.SurahBannerSkins
import com.yourapp.qurankareem.core.designsystem.tajweed.TajweedColorScheme
import com.yourapp.qurankareem.core.designsystem.tajweed.TajweedTextParser

private const val PREVIEW_TAJWEED_AYAH = "[m2]بِسْمِ[/m2] [tk]ٱللَّهِ[/tk] [gn]ٱلرَّحْمَٰنِ[/gn] [m2]ٱلرَّحِيمِ[/m2]"

/**
 * TypographySheet: tabs for Arabic / Translation / Tafseer, script & 13/14/15/16-line Mushaf
 * picker, font size + line-spacing sliders, Tajweed palette picker, and live Tajweed preview.
 */
@Composable
fun TypographySheet(
    prefs: ReaderPrefs,
    onSelectLayout: (MushafLayout) -> Unit,
    onSelectScript: (ArabicScript) -> Unit,
    onToggleTajweed: (Boolean) -> Unit,
    onSelectPalette: (TajweedPaletteId) -> Unit,
    onChangeArabicSize: (Float) -> Unit,
    onChangeTranslationSize: (Float) -> Unit,
    onChangeTafseerSize: (Float) -> Unit,
    onChangeLineMultiplier: (Float) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val surface = PageSurfaceTokens.resolve(prefs.pageSurfaceTheme)
    val palette = TajweedColorScheme.resolve(prefs.tajweedPalette, surface.isDark)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Quran Script & Typography", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        // Live Tajweed Preview
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = surface.background,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = TajweedTextParser.parse(PREVIEW_TAJWEED_AYAH, palette, prefs.tajweedEnabled),
                    fontSize = prefs.arabicFontSizeSp.sp,
                    lineHeight = (prefs.arabicFontSizeSp * prefs.arabicLineHeightMultiplier).sp,
                    textAlign = TextAlign.Center,
                    color = surface.textPrimary,
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                )
            }
        }

        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Arabic") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Translation") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Tafseer") })
        }

        when (selectedTab) {
            0 -> {
                Text("Mushaf Layout & Line Count", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MushafLayout.entries.forEach { layout ->
                        FilterChip(
                            selected = layout == prefs.mushafLayout,
                            onClick = { onSelectLayout(layout) },
                            label = { Text(layout.label) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = prefs.arabicScript == ArabicScript.UTHMANI_HAFS,
                        onClick = { onSelectScript(ArabicScript.UTHMANI_HAFS) },
                        label = { Text("Uthmani Hafs") }
                    )
                    FilterChip(
                        selected = prefs.arabicScript == ArabicScript.INDOPAK,
                        onClick = { onSelectScript(ArabicScript.INDOPAK) },
                        label = { Text("IndoPak") }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Color-coded Tajweed")
                    Switch(checked = prefs.tajweedEnabled, onCheckedChange = onToggleTajweed)
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TajweedPaletteId.entries.forEach { p ->
                        FilterChip(
                            selected = p == prefs.tajweedPalette,
                            onClick = { onSelectPalette(p) },
                            label = { Text(p.name.replace('_', ' ')) }
                        )
                    }
                }
                Text("Arabic size: ${prefs.arabicFontSizeSp.toInt()} sp")
                Slider(value = prefs.arabicFontSizeSp, onValueChange = onChangeArabicSize, valueRange = 20f..44f)
                Text("Line height: ${"%.2f".format(prefs.arabicLineHeightMultiplier)}×")
                Slider(value = prefs.arabicLineHeightMultiplier, onValueChange = onChangeLineMultiplier, valueRange = 1.6f..2.8f)
            }
            1 -> {
                Text("Translation font size: ${prefs.translationFontSizeSp.toInt()} sp")
                Slider(value = prefs.translationFontSizeSp, onValueChange = onChangeTranslationSize, valueRange = 13f..24f)
                Text("Pashto, Urdu & Persian use Vazirmatn / Nastaleeq font packs.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            2 -> {
                Text("Tafseer font size: ${prefs.tafseerFontSizeSp.toInt()} sp")
                Slider(value = prefs.tafseerFontSizeSp, onValueChange = onChangeTafseerSize, valueRange = 13f..24f)
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

private data class EditionRow(val id: String, val language: String, val title: String, val size: String, val status: String)

private val DayOneEditions = listOf(
    EditionRow("ps.abdulwali", "Pashto", "Abdul Wali Khan", "3.4 MB", "Download"),
    EditionRow("ur.jalandhry", "Urdu", "Fateh Muhammad Jalandhry", "3.8 MB", "Download"),
    EditionRow("ur.maududi", "Urdu", "Tafhim-ul-Quran (Maududi)", "4.2 MB", "Download"),
    EditionRow("en.sahih", "English", "Sahih International", "2.9 MB", "Download"),
    EditionRow("en.itani", "English", "Talal Itani", "2.6 MB", "Download"),
    EditionRow("id.indonesian", "Indonesian", "Kemenag RI", "3.1 MB", "Download"),
    EditionRow("bn.bengali", "Bengali", "Muhiuddin Khan", "4.0 MB", "Download"),
    EditionRow("fr.hamidullah", "French", "Muhammad Hamidullah", "3.0 MB", "Download")
)

private val LaunchUiLanguages = listOf(
    "en" to "English", "ar" to "العربية", "ur" to "اردو", "ps" to "پښتو",
    "fa" to "فارسی", "id" to "Bahasa Indonesia", "bn" to "বাংলা",
    "tr" to "Türkçe", "fr" to "Français"
)

@Composable
fun EditionsPickerSheet(
    prefs: ReaderPrefs,
    onSelectUiLanguage: (String) -> Unit,
    onSelectPrimaryTranslation: (String) -> Unit,
    onToggleSecondaryTranslation: (Boolean) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = DayOneEditions.filter {
        query.isBlank() || it.language.contains(query, true) || it.title.contains(query, true)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Languages & Editions", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("App UI Language (9 launch locales)", style = MaterialTheme.typography.labelLarge)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LaunchUiLanguages.forEach { (tag, label) ->
                FilterChip(selected = prefs.uiLanguageTag == tag, onClick = { onSelectUiLanguage(tag) }, label = { Text(label) })
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Show secondary translation stacked")
            Switch(checked = prefs.showSecondaryTranslation, onCheckedChange = onToggleSecondaryTranslation)
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search translation or language") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        filtered.forEach { row ->
            Surface(
                onClick = { onSelectPrimaryTranslation(row.id) },
                shape = RoundedCornerShape(14.dp),
                color = if (prefs.primaryTranslationId == row.id) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(row.title, fontWeight = FontWeight.SemiBold)
                        Text("${row.language} · ${row.size}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        if (prefs.primaryTranslationId == row.id) "Selected" else row.status,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

private data class ReciterRow(val id: String, val name: String, val style: String, val mode: String)

private val DayOneReciters = listOf(
    ReciterRow("ar.alafasy", "Mishary Rashid Alafasy", "Murattal", "Verse-by-verse"),
    ReciterRow("ar.abdulbasitmurattal", "Abdul Basit Abdus Samad", "Murattal", "Verse-by-verse"),
    ReciterRow("ar.abdurrahmaansudais", "Abdurrahman As-Sudais", "Murattal", "Verse-by-verse"),
    ReciterRow("ar.husary", "Mahmoud Khalil Al-Husary", "Murattal", "Verse-by-verse"),
    ReciterRow("ar.minshawi", "Muhammad Siddiq Al-Minshawi", "Murattal", "Verse-by-verse")
)

@Composable
fun ReciterPickerSheet(
    prefs: ReaderPrefs,
    onSelectReciter: (String) -> Unit,
    onSelectResumeBehavior: (AudioResumeBehavior) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = DayOneReciters.filter { query.isBlank() || it.name.contains(query, true) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Reciter & Resume Mode", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Resume listening behavior", style = MaterialTheme.typography.labelLarge)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                AudioResumeBehavior.ASK to "Ask every time",
                AudioResumeBehavior.AUTO_RESUME to "Auto-resume",
                AudioResumeBehavior.RESTART to "Always start fresh"
            ).forEach { (mode, label) ->
                FilterChip(selected = prefs.audioResumeBehavior == mode, onClick = { onSelectResumeBehavior(mode) }, label = { Text(label) })
            }
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search reciters") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        filtered.forEach { reciter ->
            Surface(
                onClick = { onSelectReciter(reciter.id) },
                shape = RoundedCornerShape(14.dp),
                color = if (prefs.selectedReciterId == reciter.id) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(reciter.name, fontWeight = FontWeight.SemiBold)
                        Text("${reciter.style} · ${reciter.mode}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(if (prefs.selectedReciterId == reciter.id) "Active" else "Select", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
fun SkinsPickerSection(
    prefs: ReaderPrefs,
    onSelectSkin: (String) -> Unit,
    onSelectSurface: (PageSurfaceTheme) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Surah Banner Skins & Surface", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("6 tintable banner presets from a single vector frame", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SurahBannerSkins.All.forEach { skin ->
                val selected = prefs.surahBannerSkinId == skin.id
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { onSelectSkin(skin.id) }
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(skin.frameTint)
                            .padding(if (selected) 3.dp else 0.dp)
                    ) {
                        if (selected) {
                            Box(Modifier.size(40.dp).clip(CircleShape).background(skin.backgroundTint))
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(skin.label, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }

        HorizontalDivider()
        Text("Reader Page Surface", style = MaterialTheme.typography.labelLarge)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PageSurfaceTheme.entries.forEach { theme ->
                FilterChip(
                    selected = prefs.pageSurfaceTheme == theme,
                    onClick = { onSelectSurface(theme) },
                    label = { Text(theme.name.lowercase().replaceFirstChar { it.uppercase() }) }
                )
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
fun BackupInfoSheet() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Local Data & Auto Backup", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(
            "Zero accounts, zero cloud database, and zero analytics SDKs. Only your small local_state.db (bookmarks, tags, notes, reading progress — with WAL checkpointing on app stop) and DataStore preferences are included in encrypted Android Auto Backup.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            "Excluded from backup: bundled quran_base.db, downloaded content packs, and audio cache.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary
        )
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
fun CreditsLicensesSheet() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Credits & Licences", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("• Arabic Text & Layouts: QUL by Tarteel / Tanzil (verify license per edition before release).")
        Text("• Translations & Tafseer: fawazahmed0/quran-api, AlQuran Cloud, QuranEnc (credit each translator individually).")
        Text("• Audio Recitations: EveryAyah / MP3Quran.")
        Text("• Prayer Math: batoulapps/adhan-kotlin (adhan2, MIT License).")
        Text("• Dua & Azkar: Hisn al-Muslim open JSON datasets.")
        Text("• Fonts: Amiri Quran, Uthmani, Vazirmatn (OFL — bundle TTF/OTF files).")
        Text("• Security: Google Tink Ed25519 signature verification (Apache 2.0).")
        Text("• Verify CC-BY vs CC-BY-ND terms and any printed Tajweed color restrictions before shipping.", color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(20.dp))
    }
}
