package com.yourapp.qurankareem.feature.settings.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yourapp.qurankareem.core.datastore.ReaderPrefs
import com.yourapp.qurankareem.core.support.WebReportLauncher

/**
 * Clean Settings screen with top 2x2 quick utility tiles, grouped reader/editions rows,
 * and Privacy & Legal section. Strictly omits Upgrade to Premium & ad-consent items.
 */
@Composable
fun SettingsScreen(
    prefs: ReaderPrefs,
    onOpenNotifications: () -> Unit,
    onOpenTypography: () -> Unit,
    onOpenEditions: () -> Unit,
    onOpenReciters: () -> Unit,
    onOpenSkins: () -> Unit,
    onOpenBackup: () -> Unit,
    onOpenCredits: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val toolbarColor = MaterialTheme.colorScheme.primary.toArgb()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 54.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Settings", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        }

        // Top 2x2 Quick Utility Tiles
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickTile("Azan & Alerts", Icons.Rounded.Notifications, onOpenNotifications, Modifier.weight(1f))
                    QuickTile("Rate Us", Icons.Rounded.StarOutline, { /* Play Store link */ }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickTile("Share App", Icons.Rounded.Share, { /* Share sheet */ }, Modifier.weight(1f))
                    QuickTile(
                        title = "Report a Problem",
                        icon = Icons.Rounded.BugReport,
                        onClick = {
                            WebReportLauncher.launch(
                                context = context,
                                toolbarColor = toolbarColor,
                                contextReference = "Settings",
                                activeEditionId = prefs.primaryTranslationId
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            GroupCard {
                SettingRow("Quran Script & Lines", prefs.mushafLayout.label, onOpenTypography)
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                SettingRow("Languages, Translations & Tafseer", prefs.primaryTranslationId, onOpenEditions)
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                SettingRow("Reciter & Resume Mode", prefs.selectedReciterId, onOpenReciters)
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                SettingRow("Surah Banner Skins & Surface", prefs.surahBannerSkinId, onOpenSkins)
            }
        }

        item {
            Text(
                text = "Privacy & legal",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp, start = 4.dp)
            )
            GroupCard {
                SettingRow("Local Data & Auto Backup", "Device-only · Zero accounts", onOpenBackup)
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                SettingRow("Privacy Policy", "Opens external policy page", {})
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                SettingRow("Terms and Conditions", "Opens terms page", {})
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                SettingRow("Credits & Licences", "Scripture, fonts & datasets", onOpenCredits)
            }
        }
    }
}

@Composable
private fun QuickTile(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun GroupCard(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column { content() }
    }
}

@Composable
private fun SettingRow(title: String, subtitle: String, onClick: () -> Unit) {
    Surface(onClick = onClick, color = MaterialTheme.colorScheme.surface) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
