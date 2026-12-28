package com.example.game

object AnswerChecker {

    data class CheckResult(
        val isCorrect: Boolean,
        val matchedCandidate: String? = null
    )

    /**
     * Strictly verifies a player's answer against the level's canonical answer
     * and explicitly curated alternative answers.
     * No fuzzy matching is performed, preventing false-positive wrong answers.
     */
    fun check(userInput: String, level: LevelData): CheckResult {
        val normalizedUser = PersianText.normalizeForMatch(userInput)
        if (normalizedUser.isEmpty()) return CheckResult(isCorrect = false)

        val candidates = buildList {
            add(level.answer)
            addAll(level.alternatives)
        }

        for (candidate in candidates) {
            val normalizedCandidate = PersianText.normalizeForMatch(candidate)
            if (normalizedCandidate.isNotEmpty() && normalizedUser == normalizedCandidate) {
                return CheckResult(isCorrect = true, matchedCandidate = candidate)
            }
        }
        return CheckResult(isCorrect = false)
    }

    /**
     * Strictly verifies tile-assembled word slots (each slot corresponds to a letter
     * inside exact word boundaries). Returns true if the assembled phrase matches
     * either the canonical answer or any allowed alternative.
     */
    fun checkFromSlots(slots: List<AnswerSlot>, level: LevelData): CheckResult {
        if (slots.any { it.placedLetter.isNullOrEmpty() }) {
            return CheckResult(isCorrect = false)
        }
        val assembledWords = slots
            .groupBy { it.wordIndex }
            .toSortedMap()
            .values
            .joinToString(" ") { wordSlots ->
                wordSlots.sortedBy { it.indexInWord }.joinToString("") { it.placedLetter.orEmpty() }
            }
        val strictCheck = check(assembledWords, level)
        if (strictCheck.isCorrect) return strictCheck

        // Also allow matching canonical target letter-by-letter after Arabic->Persian normalization
        val compactUser = PersianText.normalizeCompact(assembledWords)
        val candidates = listOf(level.answer) + level.alternatives
        for (candidate in candidates) {
            if (compactUser == PersianText.normalizeCompact(candidate)) {
                return CheckResult(isCorrect = true, matchedCandidate = candidate)
            }
        }
        return CheckResult(isCorrect = false)
    }
}
