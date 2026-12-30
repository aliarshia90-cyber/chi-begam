package com.example.game

import org.json.JSONArray
import org.json.JSONObject

/**
 * Immutable snapshot of an in-progress classic phrase level
 * (حروف پنهان / تصویر گویا / سه سرنخ / معمای ترکیبی).
 *
 * Classic levels used to lose every placed letter the moment a player left the
 * level or closed the app. The snapshot is persisted (per level) inside [SaveData.savedClassicSessions]
 * so the exact board, clues, typed answer and elapsed time can be restored later.
 */
data class ClassicSessionSnapshot(
    val levelId: Int,
    val isDaily: Boolean,
    val dateKey: String,
    val slots: List<AnswerSlot>,
    val tiles: List<LetterTile>,
    val typedAnswer: String = "",
    val useKeyboardMode: Boolean = false,
    val revealedClueCount: Int = 0,
    val bonusVisualUnlocked: Boolean = false,
    val extrasRemoved: Boolean = false,
    val hintsUsedThisAttempt: Int = 0,
    val wrongAttemptsThisRun: Int = 0,
    val elapsedMillis: Long = 0L,
    val savedAtMillis: Long = 0L
) {
    /** True only when the player actually did something worth restoring. */
    val hasProgress: Boolean
        get() = typedAnswer.isNotBlank() ||
            slots.any { it.placedTileId != null || it.isLockedHint } ||
            tiles.any { it.isSelected || it.isRemoved } ||
            revealedClueCount > 0 ||
            bonusVisualUnlocked ||
            extrasRemoved ||
            hintsUsedThisAttempt > 0 ||
            wrongAttemptsThisRun > 0

    /** Daily sessions are only valid on the day they were created; classic ones never expire. */
    fun isValidFor(todayKey: String): Boolean =
        if (isDaily) dateKey.isNotBlank() && dateKey == todayKey else true
}

object ClassicSessionCodec {

    fun encode(snapshot: ClassicSessionSnapshot): String {
        val root = JSONObject()
        root.put("levelId", snapshot.levelId)
        root.put("isDaily", snapshot.isDaily)
        root.put("dateKey", snapshot.dateKey)
        root.put("typedAnswer", snapshot.typedAnswer)
        root.put("useKeyboardMode", snapshot.useKeyboardMode)
        root.put("revealedClueCount", snapshot.revealedClueCount)
        root.put("bonusVisualUnlocked", snapshot.bonusVisualUnlocked)
        root.put("extrasRemoved", snapshot.extrasRemoved)
        root.put("hintsUsedThisAttempt", snapshot.hintsUsedThisAttempt)
        root.put("wrongAttemptsThisRun", snapshot.wrongAttemptsThisRun)
        root.put("elapsedMillis", snapshot.elapsedMillis.coerceAtLeast(0L))
        root.put("savedAtMillis", snapshot.savedAtMillis)

        val slotsArr = JSONArray()
        snapshot.slots.forEach { slot ->
            slotsArr.put(
                JSONObject().apply {
                    put("globalIndex", slot.globalIndex)
                    put("wordIndex", slot.wordIndex)
                    put("indexInWord", slot.indexInWord)
                    put("expectedLetter", slot.expectedLetter)
                    slot.placedTileId?.let { put("placedTileId", it) } ?: put("placedTileId", JSONObject.NULL)
                    slot.placedLetter?.let { put("placedLetter", it) } ?: put("placedLetter", JSONObject.NULL)
                    put("isLockedHint", slot.isLockedHint)
                }
            )
        }
        root.put("slots", slotsArr)

        val tilesArr = JSONArray()
        snapshot.tiles.forEach { tile ->
            tilesArr.put(
                JSONObject().apply {
                    put("id", tile.id)
                    put("letter", tile.letter)
                    put("isExtra", tile.isExtra)
                    put("isRemoved", tile.isRemoved)
                    put("isSelected", tile.isSelected)
                }
            )
        }
        root.put("tiles", tilesArr)
        return root.toString()
    }

    fun decode(raw: String): ClassicSessionSnapshot? = try {
        if (raw.isBlank()) return null
        val root = JSONObject(raw)
        val levelId = root.optInt("levelId", 0)
        if (levelId <= 0) return null
        val slotsArr = root.optJSONArray("slots") ?: return null
        val tilesArr = root.optJSONArray("tiles") ?: return null
        if (slotsArr.length() == 0 || tilesArr.length() == 0) return null

        val slots = mutableListOf<AnswerSlot>()
        for (i in 0 until slotsArr.length()) {
            val obj = slotsArr.optJSONObject(i) ?: continue
            val expected = obj.optString("expectedLetter", "")
            if (expected.isEmpty()) continue
            val placedTileId = if (obj.isNull("placedTileId")) null else obj.optInt("placedTileId", -1).takeIf { it >= 0 }
            val placedLetter = if (obj.isNull("placedLetter")) null else obj.optString("placedLetter", "").ifEmpty { null }
            slots.add(
                AnswerSlot(
                    globalIndex = obj.optInt("globalIndex", i),
                    wordIndex = obj.optInt("wordIndex", 0),
                    indexInWord = obj.optInt("indexInWord", 0),
                    expectedLetter = expected,
                    placedTileId = placedTileId,
                    placedLetter = placedLetter,
                    isLockedHint = obj.optBoolean("isLockedHint", false)
                )
            )
        }
        if (slots.isEmpty()) return null

        val tiles = mutableListOf<LetterTile>()
        for (i in 0 until tilesArr.length()) {
            val obj = tilesArr.optJSONObject(i) ?: continue
            val letter = obj.optString("letter", "")
            if (letter.isEmpty()) continue
            tiles.add(
                LetterTile(
                    id = obj.optInt("id", i),
                    letter = letter,
                    isExtra = obj.optBoolean("isExtra", false),
                    isRemoved = obj.optBoolean("isRemoved", false),
                    isSelected = obj.optBoolean("isSelected", false)
                )
            )
        }
        if (tiles.isEmpty()) return null

        ClassicSessionSnapshot(
            levelId = levelId,
            isDaily = root.optBoolean("isDaily", false),
            dateKey = root.optString("dateKey", ""),
            slots = slots,
            tiles = tiles,
            typedAnswer = root.optString("typedAnswer", ""),
            useKeyboardMode = root.optBoolean("useKeyboardMode", false),
            revealedClueCount = root.optInt("revealedClueCount", 0).coerceAtLeast(0),
            bonusVisualUnlocked = root.optBoolean("bonusVisualUnlocked", false),
            extrasRemoved = root.optBoolean("extrasRemoved", false),
            hintsUsedThisAttempt = root.optInt("hintsUsedThisAttempt", 0).coerceAtLeast(0),
            wrongAttemptsThisRun = root.optInt("wrongAttemptsThisRun", 0).coerceAtLeast(0),
            elapsedMillis = root.optLong("elapsedMillis", 0L).coerceAtLeast(0L),
            savedAtMillis = root.optLong("savedAtMillis", 0L).coerceAtLeast(0L)
        )
    } catch (_: Exception) {
        null
    }
}