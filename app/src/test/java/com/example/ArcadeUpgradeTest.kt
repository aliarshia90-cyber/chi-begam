package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.game.BlitzEngine
import com.example.game.BlitzSession
import com.example.game.CoinLedgerEntry
import com.example.game.DailyReminderReceiver
import com.example.game.GameSettings
import com.example.game.NotificationsHelper
import com.example.game.DifferenceEngine
import com.example.game.DifferenceKind
import com.example.game.MemoryDifficulty
import com.example.game.MemoryEngine
import com.example.game.MemoryFlipKind
import com.example.game.MemorySession
import com.example.game.PersianText
import com.example.game.PuzzleCategory
import com.example.game.RewardsManager
import com.example.game.SaveData
import com.example.game.SaveManager
import com.example.game.ShopCatalog
import com.example.game.TriviaQuestion
import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.nio.file.Files

/**
 * Phase 4–7 quality gates: content bank integrity, verified-source rules,
 * memory / spot-the-difference / 60-second engines, shop economy and schema-7 saves.
 */
@RunWith(RobolectricTestRunner::class)
class ArcadeUpgradeTest {

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    private fun assetJsonArray(path: String): JSONArray =
        JSONArray(context.assets.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() })

    private fun containsLatin(text: String): Boolean =
        text.any { it in 'a'..'z' || it in 'A'..'Z' }

    /** Trivia legitimately mixes Latin science notation (DNA, SI, km/s) with Persian prose. */
    private fun hasPersian(text: String): Boolean =
        text.any { it in '\u0600'..'\u06FF' }

    // ─── Content bank ───────────────────────────────────────────────────────

    @Test
    fun classicLevelBanksAreUniquePersianAndNotLeakingAnswers() {
        val levels = assetJsonArray("levels.json")
        val extra = assetJsonArray("phrase_levels_extra.json")
        val daily = assetJsonArray("daily_levels.json")

        assertEquals(100, levels.length())
        assertEquals(100, extra.length())
        assertEquals(15, daily.length())

        val allIds = mutableSetOf<Int>()
        val allQuestions = mutableSetOf<String>()
        for (bundle in listOf(levels, extra, daily)) {
            for (i in 0 until bundle.length()) {
                val level = bundle.getJSONObject(i)
                val id = level.getInt("id")
                assertTrue("duplicate level id $id", allIds.add(id))
                val question = level.getString("question").trim()
                val answer = level.getString("answer").trim()
                assertTrue("level $id has blank question", question.isNotEmpty())
                assertTrue("level $id has blank answer", answer.isNotEmpty())
                assertTrue("level $id question must be Persian", !containsLatin(question))
                assertTrue("level $id answer must be Persian", !containsLatin(answer))
                assertTrue("level $id repeats a previous question", allQuestions.add(question))
                assertFalse(
                    "level $id leaks its answer inside the question",
                    question.contains(answer)
                )
                assertTrue("level $id needs an explanation", level.getString("explanation").trim().isNotEmpty())
                assertTrue("level $id needs a source", level.getString("source").trim().isNotEmpty())
                val difficulty = level.getInt("difficulty")
                assertTrue("level $id difficulty out of range", difficulty in 1..10)
                // Alternatives are optional (typing modes ship none), but never null.
                assertNotNull(level.optJSONArray("alternatives"))
            }
        }
    }

    @Test
    fun triviaBanksUseStrictSchemaWithUniqueIdsAndFourDistinctOptions() {
        val files = listOf("trivia_science.json", "trivia_culture.json", "trivia_verified.json")
        val ids = mutableSetOf<Int>()
        val questions = mutableSetOf<String>()
        var total = 0
        val categoryUsage = mutableSetOf<String>()

        for (file in files) {
            val arr = assetJsonArray(file)
            for (i in 0 until arr.length()) {
                val q = arr.getJSONObject(i)
                total++
                val id = q.getInt("id")
                assertTrue("duplicate trivia id $id in $file", ids.add(id))

                val text = q.getString("question").trim()
                assertTrue("$file/$id blank question", text.isNotEmpty())
                assertTrue("$file/$id duplicated question text", questions.add(text))
                assertTrue("$file/$id question must be written in Persian", hasPersian(text))

                val options = q.getJSONArray("options")
                assertEquals("$file/$id must have exactly 4 options", 4, options.length())
                val optionTexts = (0 until options.length()).map { options.getString(it).trim() }
                assertTrue("$file/$id options must be distinct", optionTexts.toSet().size == 4)
                optionTexts.forEach { opt ->
                    assertTrue("$file/$id blank option", opt.isNotEmpty())
                }
                // Latin tokens are legitimate for technical answers (Ag, RAM, Assembly, DNA),
                // so the Persian rule is enforced on the question text only.

                val correct = q.getInt("correctIndex")
                assertTrue("$file/$id correctIndex out of range", correct in optionTexts.indices)
                assertTrue("$file/$id needs difficulty 1..6", q.getInt("difficulty") in 1..6)
                assertTrue("$file/$id needs an explanation", q.getString("explanation").trim().isNotEmpty())
                assertTrue("$file/$id needs a source", q.getString("source").trim().isNotEmpty())

                val category = q.getString("category")
                categoryUsage += category
                assertNotNull(
                    "$file/$id uses unknown category $category",
                    PuzzleCategory.entries.firstOrNull { it.name == category }
                )
            }
        }

        assertEquals("Expected 172 source-backed trivia questions", 172, total)
        assertTrue("Trivia should cover at least 8 categories", categoryUsage.size >= 8)
    }

    @Test
    fun verifiedTriviaCarriesResolvableReferenceUrls() {
        val allowedHosts = setOf(
            "science.nasa.gov",
            "www.britannica.com",
            "whc.unesco.org",
            "www.nobelprize.org"
        )
        val arr = assetJsonArray("trivia_verified.json")
        assertEquals(45, arr.length())

        for (i in 0 until arr.length()) {
            val q = arr.getJSONObject(i)
            val url = q.getString("referenceUrl")
            assertTrue("verified question ${q.getInt("id")} needs an https reference", url.startsWith("https://"))
            val host = url.removePrefix("https://").substringBefore("/")
            assertTrue("unexpected reference host $host", host in allowedHosts)
            assertTrue("reference path missing", url.removePrefix("https://$host").length > 1)
            assertTrue(q.getString("source").isNotBlank())
        }
    }

    // ─── Memory engine ──────────────────────────────────────────────────────

    @Test
    fun memorySessionsAreDeterministicSolvableAndScoreFairly() {
        MemoryDifficulty.entries.forEach { difficulty ->
            val first = MemoryEngine.createSession(difficulty)
            val second = MemoryEngine.createSession(difficulty)
            assertEquals("deck must be deterministic", first.cards.map { it.pairId }, second.cards.map { it.pairId })
            assertEquals(difficulty.pairs * 2, first.cards.size)
            assertEquals(difficulty.pairs, first.cards.map { it.pairId }.toSet().size)
            assertEquals(first.cards.size, first.cards.map { it.id }.toSet().size)

            // Perfect play: flip each pair in order.
            var session = first
            difficulty.pairs.let { pairs ->
                for (pairId in 0 until pairs) {
                    val ids = session.cards.filter { it.pairId == pairId }.map { it.id }
                    val r1 = MemoryEngine.flip(session, ids[0])
                    assertEquals(MemoryFlipKind.FIRST, r1.kind)
                    val r2 = MemoryEngine.flip(r1.session, ids[1])
                    assertTrue(r2.kind == MemoryFlipKind.MATCH || r2.kind == MemoryFlipKind.COMPLETED)
                    session = r2.session
                }
            }
            assertTrue("session must complete", session.completed)
            assertEquals(difficulty.pairs, session.moves)
            assertEquals(0, session.mismatches)
            assertEquals(1f, session.progress, 0.0001f)

            // Perfect, fast play earns the maximum bonus tier.
            val perfect = MemoryEngine.rewardFor(session, elapsedSec = 20)
            val slow = MemoryEngine.rewardFor(session.copy(mismatches = 4), elapsedSec = 200)
            assertTrue("perfect play must out-earn sloppy play", perfect > slow)
            assertTrue(perfect <= difficulty.baseReward + 10 + 8 + 6)

            // Tapping an already matched card is ignored (no double counting).
            val matchedId = session.cards.first().id
            assertEquals(MemoryFlipKind.IGNORED, MemoryEngine.flip(session, matchedId).kind)
            // Unknown card ids are ignored too.
            assertEquals(MemoryFlipKind.IGNORED, MemoryEngine.flip(first, 9999).kind)
        }
    }

    @Test
    fun memoryMismatchRequiresClearBeforeNextFlip() {
        val session = MemoryEngine.createSession(MemoryDifficulty.EASY)
        val a = session.cards[0]
        val b = session.cards.first { it.pairId != a.pairId }
        val first = MemoryEngine.flip(session, a.id)
        val mismatch = MemoryEngine.flip(first.session, b.id)
        assertEquals(MemoryFlipKind.MISMATCH, mismatch.kind)
        assertEquals(1, mismatch.session.mismatches)
        assertEquals(1, mismatch.session.moves)
        assertEquals(2, mismatch.pendingMismatchIds.size)
        val cleared = MemoryEngine.clearMismatch(mismatch.session)
        assertTrue(cleared.flippedIds.isEmpty())
        assertEquals(MemoryFlipKind.FIRST, MemoryEngine.flip(cleared, b.id).kind)
    }

    // ─── Spot the difference engine ─────────────────────────────────────────

    @Test
    fun differenceStagesAreDeterministicAndEveryDifferenceIsTappable() {
        assertEquals(12, DifferenceEngine.stageCount())
        val ids = mutableSetOf<Int>()
        for (stageId in 1..DifferenceEngine.stageCount()) {
            val stage = DifferenceEngine.createStage(stageId)
            assertEquals(stageId, stage.id)
            ids += stage.id
            assertTrue("stage $stageId needs 4..6 differences", stage.differences.size in 4..6)
            assertEquals(stage.differences.size, stage.differences.map { it.id }.toSet().size)
            assertTrue("stage $stageId difficulty 1..6", stage.difficulty in 1..6)
            assertTrue("stage $stageId needs a fair timer", stage.timeLimitSec >= 150)
            assertTrue("stage $stageId objects", stage.objects.size >= 10)

            stage.differences.forEach { diff ->
                assertTrue("stage $stageId diff needs a label", diff.labelFa.isNotBlank())
                when (diff.kind) {
                    DifferenceKind.REMOVE -> {
                        assertNull(diff.modified)
                        assertTrue(
                            "removed object still present in stage $stageId",
                            stage.modifiedObjects.none { it.id == diff.objectId }
                        )
                    }
                    DifferenceKind.COLOR -> {
                        assertNotNull(diff.modified)
                        assertTrue(diff.modified!!.colorHex != diff.original.colorHex)
                    }
                    DifferenceKind.SIZE -> {
                        assertNotNull(diff.modified)
                        assertTrue(diff.modified!!.size != diff.original.size)
                    }
                    DifferenceKind.SHIFT -> {
                        assertNotNull(diff.modified)
                        assertTrue(
                            diff.modified!!.x != diff.original.x || diff.modified!!.y != diff.original.y
                        )
                    }
                }
            }

            // Deterministic generation.
            val again = DifferenceEngine.createStage(stageId)
            assertEquals(stage.objects.map { it.id to it.colorHex }, again.objects.map { it.id to it.colorHex })

            // Every difference can be found by tapping its own coordinates.
            var found = emptySet<Int>()
            stage.differences.forEach { diff ->
                val target = diff.modified ?: diff.original
                val result = DifferenceEngine.tap(stage, found, target.x, target.y)
                assertTrue("stage $stageId diff ${diff.id} untappable", result.isNew)
                assertNotNull(result.foundId)
                assertTrue(result.foundId!! !in found)
                found = found + result.foundId!!
            }
            assertEquals(stage.differences.size, found.size)

            // Once everything is found, further taps are wrong.
            val last = stage.differences.first()
            val extra = DifferenceEngine.tap(stage, found, last.original.x, last.original.y)
            assertTrue(extra.isWrong)
        }
        assertEquals(12, ids.size)

        // Out-of-range ids clamp instead of crashing.
        assertTrue(DifferenceEngine.createStage(0).id in 1..12)
        assertTrue(DifferenceEngine.createStage(99).id in 1..12)
    }

    @Test
    fun differenceRewardPenalisesWrongTapsAndRewardsSpeed() {
        val stage = DifferenceEngine.createStage(12)
        val clean = DifferenceEngine.rewardFor(stage, wrongTaps = 0, elapsedSec = 10)
        val sloppy = DifferenceEngine.rewardFor(stage, wrongTaps = 5, elapsedSec = stage.timeLimitSec)
        assertTrue("clean fast run must beat sloppy slow run", clean > sloppy)
        assertTrue(DifferenceEngine.rewardFor(stage, wrongTaps = 50, elapsedSec = 900) >= 15)
    }

    // ─── 60-second blitz engine ─────────────────────────────────────────────

    private fun sampleQuestions(count: Int): List<TriviaQuestion> = List(count) { i ->
        TriviaQuestion(
            id = 9000 + i,
            category = PuzzleCategory.GENERAL,
            difficulty = (i % 6) + 1,
            question = "سؤال آزمایشی ${PersianText.toPersianDigits(i + 1)}",
            options = listOf("الف", "ب", "ج", "د"),
            correctIndex = i % 4,
            explanation = "توضیح",
            source = "تست"
        )
    }

    @Test
    fun blitzRewardsStreaksAndCapsBonusTime() {
        val session = BlitzEngine.start(sampleQuestions(40))
        assertEquals(30, session.questions.size)
        assertEquals(BlitzEngine.ROUND_DURATION_MILLIS, session.remainingMillis)

        var current: BlitzSession = session
        var expectedScore = 0
        repeat(9) { round ->
            val q = current.current!!
            val streakBefore = current.streak + 1
            val gain = 10 + q.difficulty * 2 + (streakBefore.coerceAtMost(6) - 1) * 3
            expectedScore += gain
            current = BlitzEngine.answer(current, q.correctIndex)
            assertEquals("streak after correct answer", streakBefore, current.streak)
            assertEquals(expectedScore, current.score)
            assertEquals(round + 1, current.correct)
        }
        assertEquals(9, current.maxStreak)
        // Bonus time is capped at the round length.
        assertEquals(BlitzEngine.ROUND_DURATION_MILLIS, current.remainingMillis)

        // A wrong answer resets the streak but keeps the score.
        val beforeWrong = current.score
        val wrongIndex = (current.current!!.correctIndex + 1) % 4
        current = BlitzEngine.answer(current, wrongIndex)
        assertEquals(0, current.streak)
        assertEquals(beforeWrong, current.score)
        assertEquals(1, current.wrong)
        assertEquals(false, current.lastFeedbackCorrect ?: true)

        // Invalid option indexes are ignored entirely.
        val unchanged = BlitzEngine.answer(current, 99)
        assertEquals(current, unchanged)
    }

    @Test
    fun blitzTickingAndTerminalRewards() {
        val session = BlitzEngine.start(sampleQuestions(3))
        val answered = BlitzEngine.answer(session, session.current!!.correctIndex)
        val answered2 = BlitzEngine.answer(answered, answered.current!!.correctIndex)
        val finished = BlitzEngine.answer(answered2, answered2.current!!.correctIndex)
        assertTrue("session finishes after the last question", finished.finished)
        assertEquals(3, finished.correct)
        assertTrue(BlitzEngine.coinReward(finished) in 5..38)
        assertEquals(3 * 6 + 3 * 4, BlitzEngine.xpReward(finished))

        val timeout = BlitzEngine.tick(BlitzEngine.start(sampleQuestions(5)), 60_000)
        assertTrue(timeout.finished)
        assertEquals(0L, timeout.remainingMillis)
        assertTrue(BlitzEngine.tick(timeout, 1_000).remainingMillis == 0L)
        assertEquals("no answer means minimum consolation coins", 3, BlitzEngine.coinReward(timeout))
        assertEquals(0, BlitzEngine.xpReward(timeout))
    }

    // ─── Shop economy ───────────────────────────────────────────────────────

    @Test
    fun shopCatalogHasUniqueIdsAndSanePrices() {
        val ids = ShopCatalog.COSMETIC_ITEMS.map { it.id }
        assertEquals("cosmetic ids must be unique", ids.size, ids.toSet().size)
        assertTrue("catalog should offer a healthy variety", ShopCatalog.COSMETIC_ITEMS.size >= 20)

        ShopCatalog.COSMETIC_ITEMS.forEach { item ->
            assertTrue("item ${item.id} needs a Persian title", !containsLatin(item.titleFa))
            assertTrue("item ${item.id} needs a description", item.descriptionFa.isNotBlank())
            if (item.defaultOwned) {
                assertEquals("default item ${item.id} must be free", 0, item.coinCost)
            } else {
                assertTrue("item ${item.id} price must be positive", item.coinCost > 0)
            }
            assertTrue("item ${item.id} must be affordable through play", item.coinCost <= 400)
        }

        val packIds = ShopCatalog.CONTENT_PACKS.map { it.id }
        assertEquals("pack ids must be unique", packIds.size, packIds.toSet().size)
        assertEquals(3, ShopCatalog.CONTENT_PACKS.size)
        ShopCatalog.CONTENT_PACKS.forEach { pack ->
            assertTrue("pack ${pack.id} too expensive for the coin economy", pack.coinCost in 40..150)
            assertTrue("pack ${pack.id} needs categories", pack.categories.isNotEmpty())
            assertTrue("pack ${pack.id} needs a banner", pack.artworkRes != 0)
            assertNull("unknown pack ids must not resolve", ShopCatalog.getPackById("missing_pack"))
            assertEquals(pack, ShopCatalog.getPackById(pack.id))
        }

        // Pack purchase is idempotent: owning it prevents a duplicate charge.
        val save = SaveData(coins = 500)
        val pack = ShopCatalog.CONTENT_PACKS.first()
        assertFalse(ShopCatalog.isPackOwned(save, pack))
        val owned = save.copy(ownedCosmetics = save.ownedCosmetics + pack.id, coins = save.coins - pack.coinCost)
        assertTrue(ShopCatalog.isPackOwned(owned, pack))
        assertFalse(ShopCatalog.isPackOwned(owned, ShopCatalog.CONTENT_PACKS.last()))
    }

    @Test
    fun newModeAchievementsAreWiredToArcadeProgress() {
        val fresh = RewardsManager.computeAchievements(SaveData(), totalClassicSolved = 0, totalStars = 0)
        val newIds = setOf("ach_memory_3", "ach_difference_4", "ach_blitz_5", "ach_blitz_500")
        assertTrue("new arcade achievements missing", fresh.map { it.id }.containsAll(newIds))

        val progressed = SaveData(
            memoryBestMoves = mapOf(0 to 12, 1 to 18, 2 to 24),
            memoryBestScores = mapOf(0 to 900, 1 to 1200, 2 to 1600),
            differenceCompleted = setOf(1, 2, 3, 4),
            blitzGamesPlayed = 5,
            blitzBestScore = 620
        )
        val achievements = RewardsManager.computeAchievements(progressed, totalClassicSolved = 0, totalStars = 0)
        newIds.forEach { id ->
            val def = achievements.first { it.id == id }
            assertTrue(
                "achievement $id should report progress >= target (was ${def.progress}/${def.target})",
                def.progress >= def.target
            )
        }
        val missions = RewardsManager.computeMissions(progressed, totalClassicSolved = 0)
        assertTrue(missions.isNotEmpty())
        assertTrue(missions.all { it.titleFa.isNotBlank() && it.target > 0 })
    }

    // ─── Schema 7 persistence ───────────────────────────────────────────────

    @Test
    fun schemaSevenRoundTripsArcadeAndAvatarProgress() {
        val dir = Files.createTempDirectory("hoosh_schema7").toFile()
        try {
            val manager = SaveManager(File(dir, "chimeegay_save_v2.json"))
            val original = SaveData(
                coins = 432,
                xp = 1_200,
                equippedAvatarId = "avatar_owl",
                ownedCosmetics = setOf("avatar_owl", "pack_science", "theme_adventure"),
                memoryBestMoves = mapOf(0 to 11, 1 to 17, 2 to 22),
                memoryBestScores = mapOf(0 to 810, 1 to 1150, 2 to 1720),
                differenceCompleted = setOf(1, 2, 5, 9),
                differenceBestScores = mapOf(1 to 42, 2 to 47, 5 to 55, 9 to 61),
                blitzBestScore = 733,
                blitzBestCorrect = 19,
                blitzGamesPlayed = 7,
                dailyBlitzBestScore = 401,
                dailyBlitzDate = "2026-12-30",
                coinLedger = listOf(CoinLedgerEntry(1_700_000_000_000L, 21, "چالش حافظه", 432))
            )
            manager.save(original)

            val loaded = manager.load()
            assertEquals(SaveData.CURRENT_SCHEMA_VERSION, loaded.schemaVersion)
            assertEquals(7, loaded.schemaVersion)
            assertEquals("avatar_owl", loaded.equippedAvatarId)
            assertEquals(original.memoryBestMoves, loaded.memoryBestMoves)
            assertEquals(original.memoryBestScores, loaded.memoryBestScores)
            assertEquals(original.differenceCompleted, loaded.differenceCompleted)
            assertEquals(original.differenceBestScores, loaded.differenceBestScores)
            assertEquals(733, loaded.blitzBestScore)
            assertEquals(19, loaded.blitzBestCorrect)
            assertEquals(7, loaded.blitzGamesPlayed)
            assertEquals(401, loaded.dailyBlitzBestScore)
            assertEquals("2026-12-30", loaded.dailyBlitzDate)
            assertEquals(original.ownedCosmetics, loaded.ownedCosmetics)
            assertEquals(432, loaded.coinLedger.first().balanceAfter)
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun legacySaveWithoutArcadeFieldsMigratesSafely() {
        val dir = Files.createTempDirectory("hoosh_schema_legacy").toFile()
        try {
            val saveFile = File(dir, "chimeegay_save_v2.json")
            // Minimal legacy payload (schema 6) without any phase-4 fields.
            saveFile.writeText(
                """
                {"schemaVersion":6,"coins":120,"xp":300,"streakCount":4,
                 "completedWordConnect":[1,2],"completedSudokus":[]}
                """.trimIndent(),
                Charsets.UTF_8
            )
            val loaded = SaveManager(saveFile).load()
            assertEquals(SaveData.CURRENT_SCHEMA_VERSION, loaded.schemaVersion)
            assertEquals(120, loaded.coins)
            assertEquals(300, loaded.xp)
            assertEquals(setOf(1, 2), loaded.completedWordConnect)
            assertTrue("arcade maps must default to empty", loaded.memoryBestScores.isEmpty())
            assertTrue(loaded.differenceCompleted.isEmpty())
            assertEquals(0, loaded.blitzGamesPlayed)
            assertEquals("avatar_default", loaded.equippedAvatarId)
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun dailyReminderRespectsThePersistedPreference() {
        val manager = SaveManager(context)
        manager.save(SaveData(settings = GameSettings(notificationsEnabled = false)))

        NotificationsHelper.ensureChannel(context)
        NotificationsHelper.cancel(context)
        DailyReminderReceiver().onReceive(context, null)

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        val shadow = org.robolectric.Shadows.shadowOf(notificationManager)
        assertEquals("disabled setting must not post anything", 0, shadow.size())

        manager.save(SaveData(settings = GameSettings(notificationsEnabled = true)))
        // A revoked/absent runtime permission must still be handled gracefully.
        NotificationsHelper.syncWithSettings(context, true)
        NotificationsHelper.syncWithSettings(context, false)
        assertEquals(0, shadow.size())
    }

    @Test
    fun arcadeProgressSurvivesSecondSaveCycle() {
        val dir = Files.createTempDirectory("hoosh_schema_cycle").toFile()
        try {
            val manager = SaveManager(File(dir, "chimeegay_save_v2.json"))
            var save = SaveData(coins = 50)
            save = save.copy(
                coins = 50 + MemoryEngine.rewardFor(
                    MemorySession(
                        difficulty = MemoryDifficulty.EASY,
                        cards = emptyList(),
                        matchedPairs = (0 until 6).toSet(),
                        moves = 7,
                        completed = true
                    ),
                    25
                )
            )
            manager.save(save)
            val reloaded = manager.load()
            manager.save(reloaded.copy(blitzBestScore = 210))
            val finalSave = manager.load()
            assertEquals(210, finalSave.blitzBestScore)
            assertEquals(save.coins, finalSave.coins)
        } finally {
            dir.deleteRecursively()
        }
    }
}
