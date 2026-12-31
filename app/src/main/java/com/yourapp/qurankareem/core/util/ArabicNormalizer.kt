package com.yourapp.qurankareem.core.util

/**
 * Strips Arabic diacritics (tashkeel), tatweel, and normalizes Alef/Hamza/Ya/Ta-Marbuta
 * variants for reliable FTS5 search without altering the stored display text.
 */
object ArabicNormalizer {
    private val TASHKEEL_REGEX = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")
    private val ALEF_REGEX = Regex("[\\u0622\\u0623\\u0625\\u0671]")

    fun normalizeForSearch(input: String): String = input
        .replace(TASHKEEL_REGEX, "")
        .replace(ALEF_REGEX, "\u0627") // ا
        .replace('\u0649', '\u064A')   // ى -> ي
        .replace('\u0629', '\u0647')   // ة -> ه
        .replace('\u0624', '\u0648')   // ؤ -> و
        .replace('\u0626', '\u064A')   // ئ -> ي
        .trim()
}
