package com.yourapp.qurankareem.feature.materials.presentation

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

enum class MaterialDestination {
    PRAYER_AZAN,
    TAFSEER,
    DUA_AZKAR,
    MASAIL_HADITH
}

private data class MaterialCardItem(
    val destination: MaterialDestination,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val useGoldAccent: Boolean
)

/**
 * Clean 2x2 hub inside the "Materials" bottom-nav tab hosting the 4 core Islamic libraries:
 * 1. Prayer & Azan (times, alarms, Qibla compass)
 * 2. Tafseer (multi-language downloadable commentary)
 * 3. Dua & Azkar (Hisn al-Muslim & Tasbih counter)
 * 4. Masail & Hadith (madhhab-labeled Fiqh Q&A & Hadith packs)
 */
@Composable
fun MaterialsScreen(
    onOpen: (MaterialDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val cards = listOf(
        MaterialCardItem(
            destination = MaterialDestination.PRAYER_AZAN,
            title = "Prayer & Azan",
            subtitle = "Timings, alarms & Qibla",
            icon = Icons.Rounded.Schedule,
            useGoldAccent = false
        ),
        MaterialCardItem(
            destination = MaterialDestination.TAFSEER,
            title = "Tafseer",
            subtitle = "Multi-language commentary",
            icon = Icons.Rounded.MenuBook,
            useGoldAccent = true
        ),
        MaterialCardItem(
            destination = MaterialDestination.DUA_AZKAR,
            title = "Dua & Azkar",
            subtitle = "Hisn al-Muslim & Tasbih",
            icon = Icons.Rounded.Favorite,
            useGoldAccent = false
        ),
        MaterialCardItem(
            destination = MaterialDestination.MASAIL_HADITH,
            title = "Masail & Hadith",
            subtitle = "Fiqh Q&A & sourced rulings",
            icon = Icons.Rounded.Balance,
            useGoldAccent = true
        )
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 18.dp, end = 18.dp, top = 54.dp, bottom = 20.dp)
    ) {
        Text(
            text = "Materials",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Prayer timings, commentary, daily supplications & rulings",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp, bottom = 18.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 110.dp)
        ) {
            items(cards, key = { it.destination.name }) { item ->
                val accentBg = if (item.useGoldAccent) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                }
                val accentFg = if (item.useGoldAccent) {
                    MaterialTheme.colorScheme.secondary
                } else {
                    MaterialTheme.colorScheme.primary
                }

                Card(
                    onClick = { onOpen(item.destination) },
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(44.dp),
                            shape = RoundedCornerShape(13.dp),
                            color = accentBg
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = null,
                                    tint = accentFg,
                                    modifier = Modifier.size(23.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = item.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
