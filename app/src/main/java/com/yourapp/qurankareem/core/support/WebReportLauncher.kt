package com.yourapp.qurankareem.core.support

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.ColorInt
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent
import com.yourapp.qurankareem.BuildConfig

/**
 * Opens the private Google Form for problem reporting (text + optional screenshots ONLY).
 * Strictly zero device IDs, GPS coordinates, bookmarks, or personal notes are ever appended.
 * Falls back cleanly to standard browser ACTION_VIEW, then mailto draft if unavailable.
 */
object WebReportLauncher {
    // Replace entry IDs with the exact pre-fill IDs from your private Google Form.
    private const val ENTRY_CONTEXT_REF = "entry.1000000001"
    private const val ENTRY_APP_VERSION = "entry.1000000002"
    private const val SUPPORT_EMAIL = "support@example.com"

    fun launch(
        context: Context,
        @ColorInt toolbarColor: Int,
        contextReference: String? = null, // e.g., "Surah 1:7 (ps.abdulwali)"
        activeEditionId: String? = null
    ) {
        val versionInfo = buildString {
            append("v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
            if (!activeEditionId.isNullOrBlank()) append(" · $activeEditionId")
        }

        val formUri = Uri.parse(BuildConfig.SUPPORT_FORM_URL).buildUpon().apply {
            appendQueryParameter("usp", "pp_url")
            if (!contextReference.isNullOrBlank()) {
                appendQueryParameter(ENTRY_CONTEXT_REF, contextReference)
            }
            appendQueryParameter(ENTRY_APP_VERSION, versionInfo)
        }.build()

        // Primary: Chrome Custom Tab styled with the app's Quiet Emerald palette
        val customTabsIntent = CustomTabsIntent.Builder()
            .setShowTitle(true)
            .setDefaultColorSchemeParams(
                CustomTabColorSchemeParams.Builder()
                    .setToolbarColor(toolbarColor)
                    .build()
            )
            .build()

        try {
            customTabsIntent.launchUrl(context, formUri)
            return
        } catch (_: ActivityNotFoundException) {
            // Fall through to browser
        }

        // Fallback 1: generic browser ACTION_VIEW
        try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, formUri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
            return
        } catch (_: ActivityNotFoundException) {
            // Fall through to mailto
        }

        // Fallback 2: mailto draft with strictly non-personal context
        val mailIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$SUPPORT_EMAIL")
            putExtra(Intent.EXTRA_SUBJECT, "Quran Kareem Feedback — $versionInfo")
            putExtra(
                Intent.EXTRA_TEXT,
                buildString {
                    if (!contextReference.isNullOrBlank()) appendLine("Where: $contextReference")
                    appendLine("Version: $versionInfo")
                    appendLine()
                    appendLine("Description:")
                }
            )
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(mailIntent) }
    }
}
