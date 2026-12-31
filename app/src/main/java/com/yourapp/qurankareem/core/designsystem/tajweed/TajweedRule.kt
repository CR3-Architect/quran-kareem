package com.yourapp.qurankareem.core.designsystem.tajweed

/**
 * Semantic Tajweed rules used inside quran_base.db's `textTajweed` inline markers.
 * Never store hardcoded hex colors or brittle character offsets inside the database.
 */
enum class TajweedRule(
    val tag: String,
    val displayName: String,
    val shortExplanation: String
) {
    MADD_6("m6", "Madd Lazim (6 counts)", "Obligatory elongation held for 6 vowel counts."),
    MADD_4_5("m4", "Madd Wajib / Jaiz (4–5 counts)", "Elongation held for 4 to 5 vowel counts."),
    MADD_2("m2", "Madd Tabi'i (2 counts)", "Natural elongation held for 2 vowel counts."),
    GHUNNAH("gn", "Ghunnah (Nasalization)", "Hold the nasal sound for 2 counts on Noon/Meem Mushaddadah."),
    IDGHAM_GHUNNAH("ig", "Idgham with Ghunnah", "Merge sound with nasalization for 2 counts."),
    IKHFA("ik", "Ikhfa (Concealment)", "Partially conceal Noon Sakinah / Tanween with nasalization."),
    IQLAB("iq", "Iqlab (Conversion)", "Convert Noon Sakinah / Tanween into a light Meem sound before ب."),
    QALQALAH("qq", "Qalqalah (Echoing Bounce)", "Slight echoing bounce on ق ط ب ج د when carrying sukun."),
    TAFKHEEM("tk", "Tafkheem (Heavy Letter)", "Pronounce with a full, elevated heavy tongue."),
    SILENT("sl", "Silent / Unpronounced", "Written letter not pronounced during connected recitation."),
    HAMZAT_WASL("hw", "Hamzat al-Wasl", "Connecting hamzah dropped when reading continuously.");

    companion object {
        private val byTag = entries.associateBy { it.tag }
        fun fromTag(tag: String): TajweedRule? = byTag[tag]
    }
}
