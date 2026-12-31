package com.yourapp.qurankareem.feature.masail_hadith.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yourapp.qurankareem.core.database.localstate.entity.MasailPackEntity
import com.yourapp.qurankareem.core.support.WebReportLauncher

data class HadithPreviewItem(
    val stableKey: String,
    val collection: String,
    val number: String,
    val text: String,
    val grading: String
)

private val StarterMasail = listOf(
    MasailPackEntity(
        stableKey = "masail:hanafi_wudu_1",
        languageTag = "en",
        madhhab = "HANAFI",
        question = "Starter schema example: What are the obligatory (fard) acts of Wudu?",
        answer = "Replace this starter placeholder with scholar-verified pack entries before release. In the Hanafi school, classical manuals list four obligatory acts: washing the face, washing both arms including the elbows, wiping a quarter of the head, and washing both feet including the ankles.",
        scholarSource = "Pending scholar review pack",
        referenceCitation = "al-Hidayah / Nur al-Idah",
        verifiedDate = "2026-12-29",
        verificationStatus = "DRAFT"
    )
)

private val StarterHadithPacks = listOf(
    HadithPreviewItem(
        stableKey = "hadith:bukhari_1",
        collection = "Sahih al-Bukhari (Downloadable Pack)",
        number = "Pack placeholder · Book 1",
        text = "Connect the verified fawazahmed0/hadith-api or HadeethEnc downloadable SQLite pack via manifest.json to populate full multilingual Hadith collections offline.",
        grading = "Edition license checked before publish"
    ),
    HadithPreviewItem(
        stableKey = "hadith:muslim_1",
        collection = "Sahih Muslim (Downloadable Pack)",
        number = "Pack placeholder · Book 1",
        text = "Independently updatable pack so Hadith and Masail can ship and update separately from the base Quran APK.",
        grading = "Edition license checked before publish"
    )
)

/**
 * Masail (Fiqh Q&A) & Hadith screen with explicit madhhab labels, scholar sources,
 * verification status badges, and contextual Report a Problem action.
 */
@Composable
fun MasailHadithScreen(
    masailEntries: List<MasailPackEntity> = StarterMasail,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val toolbarColor = MaterialTheme.colorScheme.primary.toArgb()
    var showHadith by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 18.dp, top = 50.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Column(Modifier.weight(1f)) {
                Text("Masail & Hadith", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Sourced rulings & separate Hadith packs", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(selected = !showHadith, onClick = { showHadith = false }, label = { Text("Masail (Fiqh Q&A)") })
            FilterChip(selected = showHadith, onClick = { showHadith = true }, label = { Text("Hadith Packs") })
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 114.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Mandatory scholarly disclaimer
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
                        Text(
                            text = "Educational reference only. Rulings differ across madhhabs — always confirm personal legal cases with a qualified local scholar or mufti.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            if (!showHadith) {
                items(masailEntries, key = { it.stableKey }) { item ->
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer) {
                                        Text(
                                            item.madhhab,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.surfaceVariant) {
                                        Text(
                                            item.verificationStatus,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        WebReportLauncher.launch(
                                            context = context,
                                            toolbarColor = toolbarColor,
                                            contextReference = "Masail ${item.stableKey} (${item.madhhab})",
                                            activeEditionId = item.languageTag
                                        )
                                    },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(Icons.Rounded.BugReport, contentDescription = "Report ruling issue", modifier = Modifier.size(16.dp))
                                }
                            }
                            Text(item.question, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(item.answer, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = "Source: ${item.scholarSource} · Ref: ${item.referenceCitation} · Verified: ${item.verifiedDate}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            } else {
                items(StarterHadithPacks, key = { it.stableKey }) { hadith ->
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(hadith.collection, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(hadith.number, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            Text(hadith.text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(hadith.grading, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
