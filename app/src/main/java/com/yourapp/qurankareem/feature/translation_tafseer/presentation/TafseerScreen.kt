package com.yourapp.qurankareem.feature.translation_tafseer.presentation

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yourapp.qurankareem.core.support.WebReportLauncher

data class TafseerPackOption(
    val id: String,
    val title: String,
    val language: String,
    val status: String,
    val sizeLabel: String
)

val DayOneTafseerPacks = listOf(
    TafseerPackOption("ur.ibn_kathir", "Tafseer Ibn Kathir", "Urdu", "Download", "18 MB"),
    TafseerPackOption("en.ibn_kathir", "Tafsir Ibn Kathir", "English", "Download", "16 MB"),
    TafseerPackOption("ar.muyassar", "Al-Muyassar", "Arabic", "Download", "7 MB"),
    TafseerPackOption("ar.ibn_kathir", "Tafsir Ibn Kathir", "Arabic", "Download", "24 MB"),
    TafseerPackOption("ps.pack", "Pashto Tafseer (CDN)", "Pashto", "Download", "14 MB")
)

/**
 * Native Compose Tafseer commentary screen (never uses WebView JS/local file access).
 * Verified downloadable packs are unpacked into Room via [PackArchiveInstaller].
 */
@Composable
fun TafseerScreen(
    selectedTafseerId: String,
    tafseerFontSizeSp: Float,
    surahNumber: Int,
    ayahNumber: Int,
    onSelectTafseer: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val toolbarColor = MaterialTheme.colorScheme.primary.toArgb()

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 8.dp, top = 50.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Column(Modifier.weight(1f)) {
                Text("Tafseer", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Surah $surahNumber · Ayah $ayahNumber", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(
                onClick = {
                    WebReportLauncher.launch(
                        context = context,
                        toolbarColor = toolbarColor,
                        contextReference = "Tafseer $surahNumber:$ayahNumber ($selectedTafseerId)",
                        activeEditionId = selectedTafseerId
                    )
                }
            ) {
                Icon(Icons.Rounded.BugReport, contentDescription = "Report Tafseer issue")
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DayOneTafseerPacks.forEach { pack ->
                FilterChip(
                    selected = pack.id == selectedTafseerId,
                    onClick = { onSelectTafseer(pack.id) },
                    label = { Text("${pack.language}: ${pack.title}") }
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 114.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Offline Pack Required",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "To keep the base APK lightweight and privacy-first, full Tafseer commentary packs are downloaded on demand over HTTPS with Ed25519 manifest signature verification and double SHA-256 checks.",
                            fontSize = tafseerFontSizeSp.sp,
                            lineHeight = (tafseerFontSizeSp * 1.6f).sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            items(DayOneTafseerPacks, key = { it.id }) { pack ->
                Surface(
                    onClick = { onSelectTafseer(pack.id) },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(pack.title, fontWeight = FontWeight.SemiBold)
                            Text("${pack.language} · ${pack.sizeLabel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (pack.id == selectedTafseerId) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = if (pack.id == selectedTafseerId) "Selected" else pack.status,
                                fontSize = 11.5.sp,
                                color = if (pack.id == selectedTafseerId) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
