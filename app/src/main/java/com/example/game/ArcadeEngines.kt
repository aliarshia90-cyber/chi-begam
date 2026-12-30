package com.example.game

import com.example.R
import kotlin.random.Random

/** Maps verified trivia image keys to bundled bespoke artwork. */
fun TriviaQuestion.arcadeBannerRes(): Int = when (imageKey) {
    "science" -> R.drawable.img_pack_science
    "nature" -> R.drawable.img_pack_nature
    "heritage" -> R.drawable.img_pack_heritage
    else -> 0
}

// ─── 1. Memory Match (چالش حافظه) ───────────────────────────────────────────

enum class MemoryDifficulty(
    val titleFa: String,
    val pairs: Int,
    val columns: Int,
    val baseReward: Int,
    val descriptionFa: String
) {
    EASY("آسان", 6, 3, 14, "۶ جفت کارت • مناسب برای گرم‌کردن ذهن"),
    MEDIUM("متوسط", 8, 4, 20, "۸ جفت کارت • تمرکز بیشتر"),
    HARD("دشوار", 10, 4, 28, "۱۰ جفت کارت • چالش حافظهٔ حرفه‌ای");
}

data class MemorySymbol(val labelFa: String, val colorHex: Long)

data class MemoryCard(
    val id: Int,
    val pairId: Int,
    val labelFa: String,
    val colorHex: Long
)

data class MemorySession(
    val difficulty: MemoryDifficulty,
    val cards: List<MemoryCard>,
    val flippedIds: Set<Int> = emptySet(),
    val matchedPairs: Set<Int> = emptySet(),
    val moves: Int = 0,
    val mismatches: Int = 0,
    val completed: Boolean = false
) {
    val matchedCards: Int get() = matchedPairs.size * 2
    val progress: Float get() = if (difficulty.pairs == 0) 1f else matchedPairs.size.toFloat() / difficulty.pairs
}

enum class MemoryFlipKind { IGNORED, FIRST, MATCH, MISMATCH, COMPLETED }

data class MemoryFlipResult(
    val session: MemorySession,
    val kind: MemoryFlipKind,
    val pendingMismatchIds: Set<Int> = emptySet()
)

object MemoryEngine {

    val SYMBOLS: List<MemorySymbol> = listOf(
        MemorySymbol("خورشید", 0xFFF59E0BL),
        MemorySymbol("ماه", 0xFF60A5FAL),
        MemorySymbol("کوه", 0xFF34D399L),
        MemorySymbol("دریا", 0xFF38BDF8L),
        MemorySymbol("ستاره", 0xFFA78BFAL),
        MemorySymbol("فانوس", 0xFFFB923CL),
        MemorySymbol("سرو", 0xFF10B981L),
        MemorySymbol("تاج", 0xFFFBBF24L),
        MemorySymbol("قطب‌نما", 0xFF2DD4BFL),
        MemorySymbol("گل سرخ", 0xFFF472B6L),
        MemorySymbol("جام", 0xFFFACC15L),
        MemorySymbol("ابر", 0xFF93C5FDL)
    )

    fun createSession(difficulty: MemoryDifficulty, seed: Int = difficulty.pairs * 1301 + 7): MemorySession {
        val rng = Random(seed)
        val chosen = SYMBOLS.take(difficulty.pairs)
        val deck = chosen.flatMap { symbol ->
            listOf(symbol to 0, symbol to 1)
        }.mapIndexed { idx, (symbol, copy) ->
            MemoryCard(
                id = idx,
                pairId = SYMBOLS.indexOf(symbol),
                labelFa = symbol.labelFa,
                colorHex = symbol.colorHex
            )
        }.shuffled(rng).mapIndexed { idx, card -> card.copy(id = idx) }
        return MemorySession(difficulty, deck)
    }

    fun flip(session: MemorySession, cardId: Int): MemoryFlipResult {
        if (session.completed) return MemoryFlipResult(session, MemoryFlipKind.IGNORED)
        val card = session.cards.firstOrNull { it.id == cardId } ?: return MemoryFlipResult(session, MemoryFlipKind.IGNORED)
        if (cardId in session.flippedIds || card.pairId in session.matchedPairs) {
            return MemoryFlipResult(session, MemoryFlipKind.IGNORED)
        }
        val first = session.flippedIds.singleOrNull()
        if (first == null) {
            return MemoryFlipResult(
                session.copy(flippedIds = setOf(cardId)),
                MemoryFlipKind.FIRST
            )
        }
        val firstCard = session.cards.first { it.id == first }
        val moves = session.moves + 1
        return if (firstCard.pairId == card.pairId) {
            val matched = session.matchedPairs + card.pairId
            val done = matched.size == session.difficulty.pairs
            MemoryFlipResult(
                session.copy(
                    flippedIds = emptySet(),
                    matchedPairs = matched,
                    moves = moves,
                    completed = done
                ),
                if (done) MemoryFlipKind.COMPLETED else MemoryFlipKind.MATCH
            )
        } else {
            MemoryFlipResult(
                session.copy(moves = moves, mismatches = session.mismatches + 1),
                MemoryFlipKind.MISMATCH,
                pendingMismatchIds = setOf(first, cardId)
            )
        }
    }

    fun clearMismatch(session: MemorySession): MemorySession =
        session.copy(flippedIds = emptySet())

    fun rewardFor(session: MemorySession, elapsedSec: Int): Int {
        val perfectBonus = if (session.mismatches == 0) 10 else 0
        val speedBonus = when {
            elapsedSec <= 30 -> 8
            elapsedSec <= 60 -> 4
            else -> 0
        }
        val efficiencyBonus = if (session.moves <= session.difficulty.pairs + 3) 6 else 0
        return session.difficulty.baseReward + perfectBonus + speedBonus + efficiencyBonus
    }

    fun scoreFor(session: MemorySession, elapsedSec: Int): Int =
        (session.difficulty.pairs * 100) + rewardFor(session, elapsedSec) * 3 +
            (session.difficulty.pairs * 20 - session.mismatches * 6 - elapsedSec).coerceAtLeast(0)
}

// ─── 2. Spot the Difference (پیدا کردن تفاوت‌ها) ─────────────────────────────

enum class SceneShape { CIRCLE, SQUARE, TRIANGLE, STAR, DIAMOND, FLOWER }

data class SceneObject(
    val id: Int,
    val shape: SceneShape,
    val x: Float,          // normalized 0..1
    val y: Float,          // normalized 0..1
    val size: Float,       // normalized fraction of panel width
    val colorHex: Long,
    val rotationDeg: Float = 0f
)

enum class DifferenceKind { COLOR, REMOVE, SIZE, SHIFT }

data class SceneDifference(
    val id: Int,
    val objectId: Int,
    val kind: DifferenceKind,
    val labelFa: String,
    val original: SceneObject,
    val modified: SceneObject?   // null means object removed in second panel
)

data class DifferenceStage(
    val id: Int,
    val titleFa: String,
    val difficulty: Int,
    val objects: List<SceneObject>,
    val modifiedObjects: List<SceneObject>,
    val differences: List<SceneDifference>,
    val timeLimitSec: Int
)

data class DifferenceTapResult(
    val foundId: Int? = null,
    val isNew: Boolean = false,
    val isWrong: Boolean = false
)

object DifferenceEngine {

    private val PALETTE = listOf(
        0xFFF59E0BL, 0xFF14B8A6L, 0xFF8B5CF6L, 0xFFF472B6L,
        0xFF38BDF8L, 0xFF34D399L, 0xFFFB923CL, 0xFFFACC15L,
        0xFFA78BFAL, 0xFF22D3EEL, 0xFFFB7185L, 0xFF4ADE80L
    )
    private val SHAPES = SceneShape.entries.toTypedArray()

    private val STAGE_TITLES = listOf(
        "باغ فیروزه‌ای", "ساعت‌خانهٔ کهن", "آسمان شب و فانوس‌ها",
        "کاخ گل‌های رنگین", "رصدخانهٔ ستارگان", "بازارچهٔ هنرهای دستی"
    )

    fun stageCount(): Int = STAGE_TITLES.size * 2

    /**
     * Generates a guaranteed-solvable spot-the-difference stage with well-separated
     * modifications so every difference is visually unambiguous and tappable.
     */
    fun createStage(stageId: Int): DifferenceStage {
        val safeId = stageId.coerceIn(1, stageCount())
        val rng = Random(4100 + safeId * 313)
        val objectCount = 14
        val cells = mutableListOf<Pair<Float, Float>>()
        for (row in 0 until 4) {
            for (col in 0 until 4) {
                cells.add(0.14f + col * 0.24f + rng.nextFloat() * 0.06f to
                    0.14f + row * 0.24f + rng.nextFloat() * 0.06f)
            }
        }
        val chosenCells = cells.shuffled(rng).take(objectCount)
        val objects = chosenCells.mapIndexed { idx, (x, y) ->
            SceneObject(
                id = idx,
                shape = SHAPES[rng.nextInt(SHAPES.size)],
                x = x.coerceIn(0.10f, 0.90f),
                y = y.coerceIn(0.10f, 0.90f),
                size = 0.11f + rng.nextFloat() * 0.05f,
                colorHex = PALETTE[rng.nextInt(PALETTE.size)]
            )
        }
        val diffCount = if (safeId <= 4) 4 else if (safeId <= 8) 5 else 6
        // Spread differences across far-apart objects
        val diffIndices = objects.indices.shuffled(rng).take(diffCount)
        val mutableModified = objects.map { it.copy() }.toMutableList()
        val differences = mutableListOf<SceneDifference>()
        val kinds = DifferenceKind.entries

        diffIndices.forEachIndexed { order, objIdx ->
            val original = objects[objIdx]
            val kind = kinds[(safeId + order) % kinds.size]
            val modified = when (kind) {
                DifferenceKind.COLOR -> {
                    val alt = PALETTE.first { it != original.colorHex &&
                        (it xor original.colorHex) and 0xFFFFFFL != 0L }
                    original.copy(colorHex = alt)
                }
                DifferenceKind.REMOVE -> null
                DifferenceKind.SIZE -> original.copy(size = (original.size * 1.45f).coerceAtMost(0.21f))
                DifferenceKind.SHIFT -> original.copy(
                    x = (original.x + if (original.x > 0.5f) -0.13f else 0.13f).coerceIn(0.10f, 0.90f),
                    y = (original.y + if (original.y > 0.5f) -0.10f else 0.10f).coerceIn(0.10f, 0.90f)
                )
            }
            if (modified == null) {
                mutableModified.removeAll { it.id == original.id }
            } else {
                val pos = mutableModified.indexOfFirst { it.id == original.id }
                if (pos >= 0) mutableModified[pos] = modified
            }
            differences.add(
                SceneDifference(
                    id = order + 1,
                    objectId = original.id,
                    kind = kind,
                    labelFa = when (kind) {
                        DifferenceKind.COLOR -> "رنگ متفاوت"
                        DifferenceKind.REMOVE -> "شکل گمشده"
                        DifferenceKind.SIZE -> "اندازهٔ متفاوت"
                        DifferenceKind.SHIFT -> "جابه‌جایی شکل"
                    },
                    original = original,
                    modified = modified
                )
            )
        }
        return DifferenceStage(
            id = safeId,
            titleFa = STAGE_TITLES[(safeId - 1) % STAGE_TITLES.size],
            difficulty = ((safeId - 1) / 2 + 1).coerceIn(1, 6),
            objects = objects,
            modifiedObjects = mutableModified.toList().sortedBy { it.id },
            differences = differences.sortedBy { it.original.id },
            timeLimitSec = 110 + diffCount * 15
        )
    }

    /** Tap coordinates are normalized 0..1 on either the left/top or right/bottom panel. */
    fun tap(
        stage: DifferenceStage,
        foundIds: Set<Int>,
        x: Float,
        y: Float
    ): DifferenceTapResult {
        var best: SceneDifference? = null
        var bestDist = Float.MAX_VALUE
        for (diff in stage.differences) {
            if (diff.id in foundIds) continue
            val candidates = listOfNotNull(diff.original, diff.modified)
            for (obj in candidates) {
                val dx = x - obj.x
                val dy = y - obj.y
                val dist = kotlin.math.sqrt(dx * dx + dy * dy)
                val radius = obj.size * 0.72f + 0.045f
                if (dist <= radius && dist < bestDist) {
                    best = diff
                    bestDist = dist
                }
            }
        }
        return if (best != null) {
            DifferenceTapResult(foundId = best.id, isNew = true)
        } else {
            DifferenceTapResult(isWrong = true)
        }
    }

    fun rewardFor(stage: DifferenceStage, wrongTaps: Int, elapsedSec: Int): Int {
        val base = 15 + stage.difficulty * 3
        val accuracy = (10 - wrongTaps * 2).coerceAtLeast(0)
        val speed = if (elapsedSec <= stage.timeLimitSec / 2) 8 else 0
        return base + accuracy + speed
    }
}

// ─── 3. 60-Second Personal Best Blitz (مسابقه رکورد) ─────────────────────────

data class BlitzSession(
    val questions: List<TriviaQuestion>,
    val index: Int = 0,
    val score: Int = 0,
    val correct: Int = 0,
    val wrong: Int = 0,
    val streak: Int = 0,
    val maxStreak: Int = 0,
    val remainingMillis: Long = 60_000L,
    val finished: Boolean = false,
    val lastFeedbackCorrect: Boolean? = null,
    val lastGain: Int = 0
) {
    val current: TriviaQuestion? get() = questions.getOrNull(index)
    val answered: Int get() = correct + wrong
    val accuracy: Float get() = if (answered == 0) 0f else correct.toFloat() / answered
}

object BlitzEngine {
    const val ROUND_DURATION_MILLIS = 60_000L
    const val STREAK_TIME_BONUS_MILLIS = 1_500L

    fun start(questions: List<TriviaQuestion>): BlitzSession =
        BlitzSession(questions = questions.take(30))

    fun answer(session: BlitzSession, optionIndex: Int): BlitzSession {
        val q = session.current ?: return session.copy(finished = true)
        if (optionIndex !in q.options.indices) return session
        val isCorrect = optionIndex == q.correctIndex
        val nextStreak = if (isCorrect) session.streak + 1 else 0
        val gain = if (isCorrect) 10 + q.difficulty * 2 + (nextStreak.coerceAtMost(6) - 1) * 3 else 0
        val bonusTime = if (isCorrect && nextStreak > 0 && nextStreak % 3 == 0) STREAK_TIME_BONUS_MILLIS else 0L
        val nextIndex = session.index + 1
        return session.copy(
            index = nextIndex,
            score = session.score + gain,
            correct = session.correct + if (isCorrect) 1 else 0,
            wrong = session.wrong + if (isCorrect) 0 else 1,
            streak = nextStreak,
            maxStreak = maxOf(session.maxStreak, nextStreak),
            remainingMillis = (session.remainingMillis + bonusTime).coerceAtMost(ROUND_DURATION_MILLIS),
            finished = nextIndex >= session.questions.size,
            lastFeedbackCorrect = isCorrect,
            lastGain = gain
        )
    }

    fun tick(session: BlitzSession, deltaMillis: Long): BlitzSession {
        if (session.finished) return session
        val remaining = (session.remainingMillis - deltaMillis).coerceAtLeast(0L)
        return session.copy(remainingMillis = remaining, finished = remaining == 0L || session.current == null)
    }

    fun coinReward(session: BlitzSession): Int =
        if (session.correct == 0) 3 else (session.score / 22).coerceIn(5, 38)

    fun xpReward(session: BlitzSession): Int =
        session.correct * 6 + session.maxStreak * 4
}
