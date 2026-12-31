package com.yourapp.qurankareem.core.designsystem.tajweed

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString

/**
 * Parses inline semantic Tajweed markers like `[m6]الضَّآلِّينَ[/m6]` into a sharp,
 * selectable, theme-adaptive Compose [AnnotatedString].
 *
 * Also exposes [stripTags] so unit tests guarantee that stripping rule markers matches
 * the pure unaltered `textPlain` Arabic column character-for-character.
 */
object TajweedTextParser {
    private val TAG_REGEX = Regex("\\[(/?)([a-z0-9]+)]")

    fun parse(
        taggedText: String,
        palette: TajweedColorScheme,
        tajweedEnabled: Boolean = true
    ): AnnotatedString {
        if (!tajweedEnabled || !taggedText.contains('[')) {
            return AnnotatedString(stripTags(taggedText))
        }

        val ruleStack = ArrayDeque<Pair<TajweedRule, Int>>()
        return buildAnnotatedString {
            var cursor = 0
            for (match in TAG_REGEX.findAll(taggedText)) {
                val before = taggedText.substring(cursor, match.range.first)
                if (before.isNotEmpty()) append(before)

                val isClose = match.groupValues[1] == "/"
                val tag = match.groupValues[2]
                val rule = TajweedRule.fromTag(tag)

                if (rule != null) {
                    if (!isClose) {
                        ruleStack.addLast(rule to length)
                    } else {
                        val openIndex = ruleStack.indexOfLast { it.first == rule }
                        if (openIndex >= 0) {
                            val (matchedRule, start) = ruleStack.removeAt(openIndex)
                            val color = palette.colorFor(matchedRule)
                            if (length > start) {
                                addStyle(
                                    style = SpanStyle(color = color),
                                    start = start,
                                    end = length
                                )
                                addStringAnnotation(
                                    tag = "tajweed_rule",
                                    annotation = matchedRule.tag,
                                    start = start,
                                    end = length
                                )
                            }
                        }
                    }
                }
                cursor = match.range.last + 1
            }

            if (cursor < taggedText.length) {
                append(taggedText.substring(cursor))
            }
        }
    }

    /** Strips all inline semantic rule markers without altering Arabic letters or diacritics. */
    fun stripTags(taggedText: String): String = TAG_REGEX.replace(taggedText, "")
}
