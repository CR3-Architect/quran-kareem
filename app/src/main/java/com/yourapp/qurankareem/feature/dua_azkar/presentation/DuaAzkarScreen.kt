package com.yourapp.qurankareem.feature.dua_azkar.presentation

import android.view.HapticFeedbackConstants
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yourapp.qurankareem.core.database.content.CoreDuaEntity

val StarterCoreDuas = listOf(
    CoreDuaEntity(
        stableKey = "dua:morning_1",
        categoryId = "Morning & Evening",
        arabicText = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
        transliteration = "Asbahna wa-asbahal-mulku lillah, walhamdu lillah, la ilaha illallahu wahdahu la sharika lah.",
        englishTranslation = "We have reached the morning and at this very time all sovereignty belongs to Allah, and all praise is for Allah. None has the right to be worshipped except Allah alone, without partner.",
        repeatCount = 1,
        sourceReference = "Hisn al-Muslim · Sahih Muslim"
    ),
    CoreDuaEntity(
        stableKey = "dua:protection_1",
        categoryId = "Morning & Evening",
        arabicText = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
        transliteration = "Bismillahil-ladhi la yadurru ma'as-mihi shay'un fil-ardi wa la fis-sama'i wa huwas-Sami'ul-'Alim.",
        englishTranslation = "In the name of Allah, with whose name nothing can cause harm on earth or in the heavens, and He is the All-Hearing, All-Knowing.",
        repeatCount = 3,
        sourceReference = "Hisn al-Muslim · Abu Dawud & Tirmidhi"
    ),
    CoreDuaEntity(
        stableKey = "dua:after_prayer_1",
        categoryId = "After Prayer",
        arabicText = "أَسْتَغْفِرُ اللَّهَ (ثلاثاً) اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ",
        transliteration = "Astaghfirullah (3x). Allahumma Antas-Salam wa minkas-salam, tabarakta ya Dhal-Jalali wal-Ikram.",
        englishTranslation = "I seek Allah's forgiveness (three times). O Allah, You are Peace and from You comes peace. Blessed are You, O Possessor of majesty and honor.",
        repeatCount = 1,
        sourceReference = "Hisn al-Muslim · Sahih Muslim"
    )
)

/**
 * Dua & Azkar screen featuring Hisn al-Muslim chapters with repeat tracking
 * and an interactive haptic Tasbih counter (33 / 99 / infinite targets).
 */
@Composable
fun DuaAzkarScreen(
    duas: List<CoreDuaEntity> = StarterCoreDuas,
    startOnTasbih: Boolean = false,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    var showTasbih by remember { mutableStateOf(startOnTasbih) }
    var tasbihCount by remember { mutableIntStateOf(0) }
    var tasbihTarget by remember { mutableIntStateOf(33) }
    var selectedDhikr by remember { mutableStateOf("سُبْحَانَ اللَّهِ") }
    val remainingMap = remember { mutableStateMapOf<String, Int>() }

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
                Text("Dua & Azkar", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Hisn al-Muslim & Tasbih counter", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(selected = !showTasbih, onClick = { showTasbih = false }, label = { Text("Hisn al-Muslim") })
            FilterChip(selected = showTasbih, onClick = { showTasbih = true }, label = { Text("Tasbih Counter") })
        }

        if (showTasbih) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("سُبْحَانَ اللَّهِ", "الْحَمْدُ لِلَّهِ", "اللَّهُ أَكْبَرُ").forEach { phrase ->
                        FilterChip(selected = selectedDhikr == phrase, onClick = { selectedDhikr = phrase }, label = { Text(phrase) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(33 to "33", 99 to "99", 0 to "∞").forEach { (target, label) ->
                        FilterChip(selected = tasbihTarget == target, onClick = { tasbihTarget = target; tasbihCount = 0 }, label = { Text(label) })
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(selectedDhikr, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Surface(
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        tasbihCount = if (tasbihTarget > 0 && tasbihCount >= tasbihTarget) 0 else tasbihCount + 1
                    },
                    modifier = Modifier.size(210.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shadowElevation = 6.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(tasbihCount.toString(), fontSize = 54.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(
                                text = if (tasbihTarget > 0) "of $tasbihTarget · tap" else "tap to count",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                IconButton(onClick = { tasbihCount = 0 }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Reset counter")
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 114.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(duas, key = { it.stableKey }) { dua ->
                    val remaining = remainingMap[dua.stableKey] ?: dua.repeatCount
                    Card(
                        onClick = {
                            if (remaining > 0) {
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                remainingMap[dua.stableKey] = remaining - 1
                            }
                        },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(dua.categoryId, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (remaining == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = if (remaining == 0) "Done" else "${remaining}× left",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (remaining == 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = dua.arabicText,
                                    fontSize = 22.sp,
                                    lineHeight = 40.sp,
                                    textAlign = TextAlign.Start,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Text(dua.englishTranslation, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(dua.sourceReference, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}
