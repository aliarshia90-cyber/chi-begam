package com.example.game

import android.content.Context
import androidx.compose.ui.graphics.Color
import org.json.JSONArray
import org.json.JSONObject

enum class MysteryType(val titleFa: String, val accent: Color) {
    VISUAL("تصویری", Color(0xFF2DD4BF)),
    LOGIC("منطقی", Color(0xFF60A5FA)),
    CIPHER("رمزگشایی", Color(0xFF34D399)),
    COMBINED("ترکیبی", Color(0xFFA78BFA)),
    STORY("داستانی", Color(0xFFFBBF24)),
    DEDUCTION("استنتاجی", Color(0xFFF472B6)),
    MEMORY("حافظه و تمرکز", Color(0xFF38BDF8)),
    ENVIRONMENTAL("محیطی", Color(0xFFFB923C)),
    MATH_PATTERN("ریاضی و الگو", Color(0xFF4ADE80)),
    MULTI_LAYER("چندلایه", Color(0xFFF59E0B));

    companion object {
        fun fromKey(key: String): MysteryType =
            entries.firstOrNull { it.name == key } ?: LOGIC
    }
}

enum class MysteryDifficulty(val level: Int, val titleFa: String, val color: Color) {
    EASY(1, "آسان", Color(0xFF22C55E)),
    MEDIUM(2, "متوسط", Color(0xFF3B82F6)),
    HARD(3, "سخت", Color(0xFFA855F7)),
    VERY_HARD(4, "بسیار سخت", Color(0xFFF97316)),
    GENIUS(5, "نابغه", Color(0xFFEF4444));

    companion object {
        fun fromLevel(level: Int): MysteryDifficulty =
            entries.firstOrNull { it.level == level.coerceIn(1, 5) } ?: MEDIUM
    }
}

data class InspectableClue(
    val id: String,
    val labelFa: String,
    val iconKey: String,
    val discoveryTextFa: String
)

data class MysteryStep(
    val stepIndex: Int,
    val promptFa: String,
    val options: List<String> = emptyList(),
    val correctAnswer: String,
    val acceptedAlternatives: List<String> = emptyList(),
    val hintFa: String,
    val unlockMessageFa: String = "",
    val memoryPreviewFa: String = "",
    val memoryDurationSec: Int = 0
) {
    val isMultipleChoice: Boolean get() = options.size >= 2
}

data class MysteryChamber(
    val id: Int,
    val titleFa: String,
    val subtitleFa: String,
    val type: MysteryType,
    val difficulty: MysteryDifficulty,
    val backdropKey: String,
    val storyFa: String,
    val inspectables: List<InspectableClue>,
    val steps: List<MysteryStep>,
    val finalExplanationFa: String,
    val rewardCoins: Int,
    val rewardXp: Int,
    val photoCreditFa: String = "",
    val suggestedExternalFile: String = ""
) {
    val isMultiLayer: Boolean get() = steps.size > 1
}

object MysteryLabyrinthRepository {

    fun loadChambers(context: Context): List<MysteryChamber> = try {
        val raw = context.assets.open("mystery_labyrinth.json")
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
        parseJson(raw)
    } catch (_: Exception) {
        emptyList()
    }

    fun parseJson(raw: String): List<MysteryChamber> {
        val array = JSONArray(raw)
        val result = mutableListOf<MysteryChamber>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val inspArr = obj.optJSONArray("inspectables") ?: JSONArray()
            val inspectables = List(inspArr.length()) { idx ->
                val item = inspArr.getJSONObject(idx)
                InspectableClue(
                    id = item.getString("id"),
                    labelFa = item.getString("labelFa"),
                    iconKey = item.optString("iconKey", "SEARCH"),
                    discoveryTextFa = item.getString("discoveryTextFa")
                )
            }

            val stepArr = obj.optJSONArray("steps") ?: JSONArray()
            val steps = List(stepArr.length()) { idx ->
                val s = stepArr.getJSONObject(idx)
                val opts = s.optJSONArray("options")?.let { a ->
                    List(a.length()) { j -> a.getString(j) }
                } ?: emptyList()
                val alts = s.optJSONArray("acceptedAlternatives")?.let { a ->
                    List(a.length()) { j -> a.getString(j) }
                } ?: emptyList()
                MysteryStep(
                    stepIndex = idx + 1,
                    promptFa = s.getString("promptFa"),
                    options = opts,
                    correctAnswer = s.getString("correctAnswer"),
                    acceptedAlternatives = alts,
                    hintFa = s.optString("hintFa", ""),
                    unlockMessageFa = s.optString("unlockMessageFa", ""),
                    memoryPreviewFa = s.optString("memoryPreviewFa", ""),
                    memoryDurationSec = s.optInt("memoryDurationSec", 0)
                )
            }

            result.add(
                MysteryChamber(
                    id = obj.getInt("id"),
                    titleFa = obj.getString("titleFa"),
                    subtitleFa = obj.optString("subtitleFa", ""),
                    type = MysteryType.fromKey(obj.optString("type", "LOGIC")),
                    difficulty = MysteryDifficulty.fromLevel(obj.optInt("difficulty", 1)),
                    backdropKey = obj.optString("backdropKey", "HOME_HERO"),
                    storyFa = obj.getString("storyFa"),
                    inspectables = inspectables,
                    steps = steps,
                    finalExplanationFa = obj.optString("finalExplanationFa", ""),
                    rewardCoins = obj.optInt("rewardCoins", 25),
                    rewardXp = obj.optInt("rewardXp", 90),
                    photoCreditFa = obj.optString("photoCreditFa", ""),
                    suggestedExternalFile = obj.optString("suggestedExternalFile", "")
                )
            )
        }
        return result.sortedWith(compareBy({ it.difficulty.level }, { it.id }))
    }

    fun isChamberUnlocked(chamber: MysteryChamber, allChambers: List<MysteryChamber>, completedIds: Set<Int>): Boolean {
        val idx = allChambers.indexOfFirst { it.id == chamber.id }
        if (idx <= 0) return true
        // Always keep first 2 chambers open so players can sample different types right away
        if (idx == 1) return true
        val prev = allChambers[idx - 1]
        return prev.id in completedIds
    }

    fun checkStepAnswer(input: String, step: MysteryStep): Boolean {
        val normalizedInput = PersianText.normalizeForMatch(input)
        if (normalizedInput.isEmpty()) return false
        val validSet = (listOf(step.correctAnswer) + step.acceptedAlternatives)
            .map { PersianText.normalizeForMatch(it) }
            .filter { it.isNotEmpty() }
            .toSet()
        return normalizedInput in validSet
    }

    fun calculateChamberPerformance(
        chamber: MysteryChamber,
        hintsUsed: Int,
        wrongAttempts: Int,
        cluesDiscovered: Int
    ): Triple<Int, Int, Int> { // stars, score, coinsEarned
        val stars = when {
            hintsUsed == 0 && wrongAttempts == 0 -> 3
            hintsUsed <= 1 && wrongAttempts <= 2 -> 2
            else -> 1
        }
        val baseScore = 140 + (chamber.difficulty.level * 55) + (if (chamber.isMultiLayer) 60 else 0)
        val discoveryBonus = cluesDiscovered * 15
        val penalty = hintsUsed * 25 + wrongAttempts * 15
        val score = (baseScore + discoveryBonus - penalty).coerceAtLeast(60)
        val bonusMultiplier = if (stars == 3) 1.25f else 1.0f
        val coins = (chamber.rewardCoins * bonusMultiplier).toInt()
        return Triple(stars, score, coins)
    }

    fun isSafeHintCostAffordable(coins: Int, cost: Int): Boolean = coins >= cost

    fun parseJsonSafe(raw: String): JSONObject? = try {
        JSONObject(raw)
    } catch (_: Exception) {
        null
    }
}
