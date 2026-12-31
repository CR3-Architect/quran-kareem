package com.yourapp.qurankareem.core.util

import org.junit.Assert.assertEquals
import org.junit.Test

class ArabicNormalizerTest {
    @Test
    fun normalizeForSearch_stripsTashkeelAndTatweel() {
        val vocalized = "ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ"
        assertEquals("الحمد لله رب العلمين", ArabicNormalizer.normalizeForSearch(vocalized))
    }

    @Test
    fun normalizeForSearch_normalizesAlefHamzaYaAndTaMarbuta() {
        val variants = "أَإِآٱ ى ة ؤ ئ"
        assertEquals("اااا ي ه و ي", ArabicNormalizer.normalizeForSearch(variants))
    }

    @Test
    fun normalizeForSearch_matchesPlainAndVocalizedForms() {
        val a = ArabicNormalizer.normalizeForSearch("صِرَٰطَ ٱلْمُسْتَقِيمَ")
        val b = ArabicNormalizer.normalizeForSearch("صراط المستقيم")
        assertEquals(b, a)
    }
}
