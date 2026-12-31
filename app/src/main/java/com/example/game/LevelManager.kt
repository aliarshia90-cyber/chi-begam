package com.example.game

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale
import kotlin.random.Random

class LevelManager private constructor(
    val allLevels: List<LevelData>,
    val dailyLevels: List<LevelData>
) {

    constructor(context: Context) : this(
        allLevels = loadAllMainLevels(context),
        dailyLevels = loadLevelsFromAsset(context, "daily_levels.json", isDaily = true)
    )

    fun levelsForMode(mode: GameMode): List<LevelData> =
        allLevels.filter { it.mode == mode }.sortedWith(compareBy({ it.difficulty }, { it.id }))

    fun getLevelById(levelId: Int): LevelData? =
        allLevels.firstOrNull { it.id == levelId }
            ?: dailyLevels.firstOrNull { it.id == levelId }

    fun getNextLevel(current: LevelData): LevelData? {
        if (current.isDaily) return null
        val modeLevels = levelsForMode(current.mode)
        val idx = modeLevels.indexOfFirst { it.id == current.id }
        // "Next level" always stays inside the same mode; never jump across modes.
        return if (idx >= 0 && idx + 1 < modeLevels.size) modeLevels[idx + 1] else null
    }

    /**
     * Mode progression: First level of every mode is always unlocked.
     * Any subsequent level unlocks once the previous level in that mode is completed.
     */
    fun isLevelUnlocked(level: LevelData, progressMap: Map<Int, LevelProgress>): Boolean {
        if (level.isDaily) return true
        val modeLevels = levelsForMode(level.mode)
        val idx = modeLevels.indexOfFirst { it.id == level.id }
        if (idx <= 0) return true
        val prevLevel = modeLevels[idx - 1]
        return progressMap[prevLevel.id]?.completed == true
    }

    fun completedCountForMode(mode: GameMode, progressMap: Map<Int, LevelProgress>): Int =
        levelsForMode(mode).count { progressMap[it.id]?.completed == true }

    fun totalCompleted(progressMap: Map<Int, LevelProgress>): Int =
        allLevels.count { progressMap[it.id]?.completed == true }

    fun totalStars(progressMap: Map<Int, LevelProgress>): Int =
        allLevels.sumOf { progressMap[it.id]?.stars ?: 0 }

    fun todayDateKey(calendar: Calendar = Calendar.getInstance()): String {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
    }

    fun getDailyLevel(calendar: Calendar = Calendar.getInstance()): LevelData {
        require(dailyLevels.isNotEmpty()) { "daily_levels.json is empty" }
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        val year = calendar.get(Calendar.YEAR)
        val index = (year * 37 + dayOfYear).mod(dailyLevels.size)
        return dailyLevels[index]
    }

    fun buildTileBoard(level: LevelData): Pair<List<AnswerSlot>, List<LetterTile>> {
        val words = PersianText.splitWordsForBoard(level.answer)
        val slots = mutableListOf<AnswerSlot>()
        val answerLetters = mutableListOf<String>()
        var globalIndex = 0
        words.forEachIndexed { wIdx, letters ->
            letters.forEachIndexed { lIdx, letter ->
                slots.add(
                    AnswerSlot(
                        globalIndex = globalIndex++,
                        wordIndex = wIdx,
                        indexInWord = lIdx,
                        expectedLetter = letter
                    )
                )
                answerLetters.add(letter)
            }
        }

        val rng = Random(level.id * 9973 + answerLetters.size * 31)
        val extraCount = when (level.mode) {
            GameMode.HIDDEN_LETTERS -> if (answerLetters.size <= 6) 4 else 5
            GameMode.PICTURE_PHRASE -> if (answerLetters.size <= 6) 5 else 4
            GameMode.THREE_CLUES -> if (answerLetters.size <= 5) 5 else 4
            GameMode.HYBRID -> 4
            // Arcade modes never build a letter wheel; this keeps the `when` exhaustive.
            GameMode.MEMORY_MATCH, GameMode.SPOT_DIFFERENCE, GameMode.BLITZ -> 4
        }

        val normalizedUsed = answerLetters.map { PersianText.normalizeForMatch(it) }.toSet()
        val candidatePool = PersianText.PERSIAN_ALPHABET
            .filter { PersianText.normalizeForMatch(it) !in normalizedUsed }
            .ifEmpty { PersianText.PERSIAN_ALPHABET }

        val extras = mutableListOf<String>()
        repeat(extraCount) {
            extras.add(candidatePool[rng.nextInt(candidatePool.size)])
        }

        val rawTiles = buildList {
            answerLetters.forEach { add(it to false) }
            extras.forEach { add(it to true) }
        }.shuffled(rng)

        val tiles = rawTiles.mapIndexed { idx, (letter, isExtra) ->
            LetterTile(
                id = idx,
                letter = letter,
                isExtra = isExtra
            )
        }
        return slots to tiles
    }

    companion object {
        fun fromLists(levels: List<LevelData>, dailyLevels: List<LevelData>): LevelManager =
            LevelManager(allLevels = levels, dailyLevels = dailyLevels)

        private fun loadAllMainLevels(context: Context): List<LevelData> {
            val base = loadLevelsFromAsset(context, "levels.json", isDaily = false)
            val extra = try {
                loadLevelsFromAsset(context, "phrase_levels_extra.json", isDaily = false)
            } catch (_: Exception) {
                emptyList()
            }
            return (base + extra).distinctBy { it.id }
        }

        fun parseLevelsJson(jsonString: String, isDaily: Boolean): List<LevelData> {
            val array = JSONArray(jsonString)
            val result = mutableListOf<LevelData>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val mode = GameMode.valueOf(obj.getString("mode"))
                val catStr = obj.getString("category")
                val category = PuzzleCategory.entries.firstOrNull { it.name == catStr } ?: PuzzleCategory.GENERAL
                val altArray = obj.optJSONArray("alternatives") ?: JSONArray()
                val alternatives = List(altArray.length()) { idx -> altArray.getString(idx) }
                val clueArray = obj.optJSONArray("clues") ?: JSONArray()
                val clues = List(clueArray.length()) { idx -> clueArray.getString(idx) }

                val visualsArray = obj.optJSONArray("visuals") ?: JSONArray()
                val visuals = List(visualsArray.length()) { idx ->
                    val vObj = visualsArray.getJSONObject(idx)
                    VisualPanelData(
                        icon = vObj.getString("icon"),
                        label = vObj.optString("label", ""),
                        colorHex = vObj.optString("color", "#14B8A6"),
                        connector = vObj.optString("connector", "")
                    )
                }

                val bonusObj: JSONObject? = obj.optJSONObject("bonusVisual")
                val bonusVisual = bonusObj?.let {
                    VisualPanelData(
                        icon = it.getString("icon"),
                        label = it.optString("label", ""),
                        colorHex = it.optString("color", "#F59E0B"),
                        connector = ""
                    )
                }

                result.add(
                    LevelData(
                        id = obj.getInt("id"),
                        mode = mode,
                        category = category,
                        difficulty = obj.optInt("difficulty", 1).coerceIn(1, 7),
                        question = obj.getString("question"),
                        answer = obj.getString("answer"),
                        alternatives = alternatives,
                        clues = clues,
                        explanation = obj.optString("explanation", ""),
                        source = obj.optString("source", ""),
                        visuals = visuals,
                        bonusVisual = bonusVisual,
                        reward = obj.optInt("reward", if (isDaily) CoinManager.DAILY_LEVEL_REWARD else CoinManager.DEFAULT_LEVEL_REWARD),
                        isDaily = isDaily
                    )
                )
            }
            return result
        }

        private fun loadLevelsFromAsset(context: Context, fileName: String, isDaily: Boolean): List<LevelData> {
            return context.assets.open(fileName).bufferedReader(Charsets.UTF_8).use { reader ->
                parseLevelsJson(reader.readText(), isDaily)
            }
        }
    }
}
