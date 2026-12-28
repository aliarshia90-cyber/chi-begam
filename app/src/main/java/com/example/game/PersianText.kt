package com.example.game

object PersianText {
    private val PUNCTUATION_REGEX = Regex("[.,،؛;:!?؟!ـ«»\"'()\\[\\]{}\\-–—_/\\\\•…+*^~`<>|]+")
    private val MULTIPLE_SPACES_REGEX = Regex("\\s+")
    private val DIACRITICS_REGEX = Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED]")

    // Safe everyday Persian letters used to generate plausible distractors
    val PERSIAN_ALPHABET: List<String> = listOf(
        "ا", "ب", "پ", "ت", "ث", "ج", "چ", "ح", "خ", "د", "ذ", "ر", "ز", "ژ",
        "س", "ش", "ص", "ض", "ط", "ظ", "ع", "غ", "ف", "ق", "ک", "گ", "ل", "م",
        "ن", "و", "ه", "ی"
    )

    fun normalize(input: String): String {
        if (input.isBlank()) return ""
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                // Arabic Yeh variants -> Persian Yeh
                '\u064A', '\u0649', '\u06CC', '\u06CD', '\u06D0', '\u06D2', '\u06D3' -> sb.append('ی')
                // Arabic Kaf variants -> Persian Kaf
                '\u0643', '\u06AA', '\u06A9' -> sb.append('ک')
                // Teh Marbuta -> Heh
                '\u0629', '\u06C0', '\u06C1', '\u06C2' -> sb.append('ه')
                // Alef variants -> keep آ normalized as آ in display, or plain ا during strict match
                '\u0623', '\u0625', '\u0671' -> sb.append('ا')
                // ZWNJ (نیم‌فاصله) & invisible direction marks -> single space
                '\u200C', '\u200D', '\u200E', '\u200F', '\uFEFF', '\u00A0' -> sb.append(' ')
                // Tatweel (کشیده)
                '\u0640' -> Unit
                // Persian & Arabic digits -> ASCII digits
                in '\u06F0'..'\u06F9' -> sb.append('0' + (ch - '\u06F0'))
                in '\u0660'..'\u0669' -> sb.append('0' + (ch - '\u0660'))
                else -> sb.append(ch)
            }
        }
        return sb.toString()
            .replace(DIACRITICS_REGEX, "")
            .replace(PUNCTUATION_REGEX, " ")
            .replace(MULTIPLE_SPACES_REGEX, " ")
            .trim()
    }

    /**
     * Normalizes specifically for strict exact comparison so common Android keyboard variations
     * (like آ vs ا, ي vs ی, ك vs ک, half-space) never block a correct answer,
     * while NEVER doing dangerous fuzzy guessing.
     */
    fun normalizeForMatch(input: String): String =
        normalize(input).replace('آ', 'ا')

    /**
     * Removes whitespace for tile-assembled comparison so multi-word phrases
     * with optional compound forms (e.g., "دل نازک" vs "دلنازک") match safely.
     */
    fun normalizeCompact(input: String): String =
        normalizeForMatch(input).replace(" ", "")

    fun splitWordsForBoard(phrase: String): List<List<String>> {
        val cleaned = normalize(phrase)
        if (cleaned.isEmpty()) return emptyList()
        return cleaned.split(" ")
            .filter { it.isNotBlank() }
            .map { word ->
                word.map { it.toString() }
            }
    }

    fun toPersianDigits(value: Int): String = toPersianDigits(value.toString())

    fun toPersianDigits(value: String): String {
        val sb = StringBuilder(value.length)
        for (ch in value) {
            if (ch in '0'..'9') {
                sb.append('\u06F0' + (ch - '0'))
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }
}
