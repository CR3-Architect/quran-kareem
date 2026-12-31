package com.yourapp.qurankareem.core.designsystem.tajweed

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Section B.6 mandatory scripture integrity tests:
 * Verifies that stripping inline Tajweed semantic rule markers matches the pure,
 * unaltered Arabic text character-for-character (including every diacritic & sukun).
 */
class TajweedTextParserTest {

    @Test
    fun stripTags_preservesEveryArabicLetterAndDiacriticExactly() {
        val plain = "وَلَا ٱلضَّآلِّينَ"
        val tagged = "وَلَا [hw]ٱ[/hw][sl]ل[/sl][m6]ضَّآ[/m6]لِّينَ"

        assertEquals(plain, TajweedTextParser.stripTags(tagged))
    }

    @Test
    fun parse_whenTajweedEnabled_appliesSemanticColorsAndPreservesPlainText() {
        val plain = "ٱلْمُسْتَقِيمَ"
        val tagged = "[hw]ٱ[/hw]لْمُسْتَقِ[m2]ي[/m2]مَ"

        val result = TajweedTextParser.parse(tagged, TajweedColorScheme.Standard, tajweedEnabled = true)

        assertEquals(plain, result.text)
        assertTrue(result.spanStyles.isNotEmpty())
        assertTrue(result.getStringAnnotations("tajweed_rule", 0, result.length).any { it.item == "m2" })
    }

    @Test
    fun parse_whenTajweedDisabled_returnsPlainUnstyledText() {
        val plain = "بِسْمِ ٱللَّهِ"
        val tagged = "بِسْمِ [hw]ٱ[/hw][tk]للَّ[/tk]هِ"

        val result = TajweedTextParser.parse(tagged, TajweedColorScheme.Standard, tajweedEnabled = false)

        assertEquals(plain, result.text)
        assertTrue(result.spanStyles.isEmpty())
    }
}
