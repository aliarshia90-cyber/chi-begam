package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.game.AnswerChecker
import com.example.game.BillingPurchaseOutcome
import com.example.game.CafeBazaarBillingManager
import com.example.game.CoinManager
import com.example.game.GameMode
import com.example.game.HintManager
import com.example.game.HintType
import com.example.game.LevelManager
import com.example.game.PersianText
import com.example.game.ProContentRepository
import com.example.game.PuzzleCategory
import com.example.game.SaveData
import com.example.game.SaveManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
class GameEngineTest {

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun verify200PhraseLevelsDistributionAndIntegrity() {
        val manager = LevelManager(context)
        val levels = manager.allLevels

        assertEquals("Expected 200 phrase levels (100 classic + 100 pro)", 200, levels.size)
        assertEquals(55, levels.count { it.mode == GameMode.HIDDEN_LETTERS })
        assertEquals(45, levels.count { it.mode == GameMode.PICTURE_PHRASE })
        assertEquals(55, levels.count { it.mode == GameMode.THREE_CLUES })
        assertEquals(45, levels.count { it.mode == GameMode.HYBRID })

        assertEquals(200, levels.map { it.id }.toSet().size)
        assertEquals(
            "Duplicate normalized answers found",
            200,
            levels.map { PersianText.normalizeForMatch(it.answer) }.toSet().size
        )

        for (lvl in levels) {
            assertTrue("Level ${lvl.id} question blank", lvl.question.isNotBlank())
            assertTrue("Level ${lvl.id} answer blank", lvl.answer.isNotBlank())
            assertEquals("Level ${lvl.id} must have 3 clues", 3, lvl.clues.size)
            assertTrue("Level ${lvl.id} difficulty out of 1..7", lvl.difficulty in 1..7)
            if (lvl.id <= 100 && (lvl.mode == GameMode.PICTURE_PHRASE || lvl.mode == GameMode.HYBRID)) {
                assertTrue("Level ${lvl.id} must have visuals", lvl.visuals.isNotEmpty())
                assertNotNull("Level ${lvl.id} must have bonusVisual", lvl.bonusVisual)
            }

            // Every level's tile board MUST contain enough letters to solve itself
            val (slots, tiles) = manager.buildTileBoard(lvl)
            val available = tiles.toMutableList()
            val solvedSlots = slots.map { slot ->
                val expected = PersianText.normalizeForMatch(slot.expectedLetter)
                val matchIdx = available.indexOfFirst { PersianText.normalizeForMatch(it.letter) == expected }
                assertTrue("Level ${lvl.id} missing tile for '${slot.expectedLetter}'", matchIdx >= 0)
                val tile = available.removeAt(matchIdx)
                slot.copy(placedTileId = tile.id, placedLetter = tile.letter)
            }
            assertTrue(
                "Level ${lvl.id} failed slot check for '${lvl.answer}'",
                AnswerChecker.checkFromSlots(solvedSlots, lvl).isCorrect
            )
        }
    }

    @Test
    fun verifyDailyLevelsAreIndependentAndValid() {
        val manager = LevelManager(context)
        val daily = manager.dailyLevels
        assertTrue("Should have independent daily puzzles", daily.size >= 10)
        val mainIds = manager.allLevels.map { it.id }.toSet()
        for (d in daily) {
            assertFalse("Daily ID ${d.id} overlaps main levels", d.id in mainIds)
            assertTrue(d.isDaily)
            assertEquals(3, d.clues.size)
            val (slots, tiles) = manager.buildTileBoard(d)
            assertTrue(slots.isNotEmpty())
            assertTrue(tiles.size >= slots.size)
        }

        val cal1 = Calendar.getInstance().apply { set(2026, 0, 15) }
        val cal2 = Calendar.getInstance().apply { set(2026, 0, 15) }
        assertEquals(manager.getDailyLevel(cal1).id, manager.getDailyLevel(cal2).id)
    }

    @Test
    fun verifyAll24CrosswordsHaveValidIntersections() {
        val repo = ProContentRepository(context)
        assertEquals(24, repo.crosswordLevels.size)

        for (cw in repo.crosswordLevels) {
            assertTrue("Crossword ${cw.id} should have >= 2 words", cw.words.size >= 2)
            val grid = mutableMapOf<Pair<Int, Int>, Char>()
            for (w in cw.words) {
                w.answer.forEachIndexed { idx, ch ->
                    val r = if (w.direction == "ACROSS") w.row else w.row + idx
                    val c = if (w.direction == "ACROSS") w.col + idx else w.col
                    assertTrue("Crossword ${cw.id} row out of bounds: $r", r in 0 until cw.rows)
                    assertTrue("Crossword ${cw.id} col out of bounds: $c", c in 0 until cw.cols)
                    val prev = grid[r to c]
                    if (prev != null) {
                        assertEquals("Crossword ${cw.id} invalid intersection at ($r,$c)", prev, ch)
                    }
                    grid[r to c] = ch
                }
            }
        }
    }

    @Test
    fun verifyAll36MazesAreBfsSolvable() {
        val repo = ProContentRepository(context)
        assertEquals(36, repo.mazeLevels.size)
        for (maze in repo.mazeLevels) {
            assertTrue(
                "Maze ${maze.id} is NOT solvable!",
                ProContentRepository.isMazeSolvable(maze)
            )
        }
    }

    @Test
    fun verifyPicturePuzzlesDecodersAndTriviaBanks() {
        val repo = ProContentRepository(context)

        assertEquals(36, repo.puzzleLevels.size)
        for (p in repo.puzzleLevels) {
            assertTrue("Puzzle ${p.id} gridSize invalid", p.gridSize in 3..5)
            assertTrue("Puzzle ${p.id} title blank", p.titleFa.isNotBlank())
        }

        assertEquals(72, repo.decoderLevels.size)
        for (d in repo.decoderLevels) {
            assertEquals("Decoder ${d.id} must have 4 options", 4, d.options.size)
            assertTrue("Decoder ${d.id} correctOptionIndex invalid", d.correctOptionIndex in 0..3)
            assertTrue("Decoder ${d.id} prompt blank", d.prompt.isNotBlank())
            assertTrue("Decoder ${d.id} explanation blank", d.explanation.isNotBlank())
        }

        assertEquals("127 legacy + 45 source-backed questions", 172, repo.triviaQuestions.size)
        val coveredCats = repo.triviaQuestions.map { it.category }.toSet()
        assertEquals("All 24 trivia categories must be populated", 24, PuzzleCategory.ALL_24.count { it in coveredCats })
        for (q in repo.triviaQuestions) {
            assertEquals("Trivia ${q.id} must have 4 options", 4, q.options.size)
            assertTrue("Trivia ${q.id} correctIndex invalid", q.correctIndex in 0..3)
            assertTrue("Trivia ${q.id} question blank", q.question.isNotBlank())
            assertTrue("Trivia ${q.id} explanation blank", q.explanation.isNotBlank())
        }
    }

    @Test
    fun verifyPersianAnswerCheckerStrictness() {
        val manager = LevelManager(context)
        val level2 = manager.getLevelById(2)!! // دل نازک, alt: دلنازک

        assertTrue(AnswerChecker.check("دل‌نازك!", level2).isCorrect)
        assertTrue(AnswerChecker.check("  دل   نازک  ", level2).isCorrect)
        assertTrue(AnswerChecker.check("دلنازک", level2).isCorrect)

        assertFalse(AnswerChecker.check("دل سنگ", level2).isCorrect)
        assertFalse(AnswerChecker.check("دل نا", level2).isCorrect)
        assertFalse(AnswerChecker.check("دل نازک تر", level2).isCorrect)
        assertFalse(AnswerChecker.check("", level2).isCorrect)

        val level5 = manager.getLevelById(5)!! // شب یلدا, alt: شب چله
        assertTrue(AnswerChecker.check("شب يـلدا؟", level5).isCorrect)
        assertTrue(AnswerChecker.check("شب چله", level5).isCorrect)
        assertFalse(AnswerChecker.check("شب یلدایی", level5).isCorrect)
    }

    @Test
    fun verifyCoinEconomyNoNegativeAndNoDuplicateReward() {
        val manager = LevelManager(context)
        val level1 = manager.getLevelById(1)!!

        var save = SaveData()
        assertEquals(100, save.coins)

        save = CoinManager.grantLevelReward(save, level1, stars = 3, score = 175, hintsUsed = 0)
        val expectedReward = CoinManager.balancedLevelCoins(level1.reward, level1.difficulty, 0)
        val expectedXp = CoinManager.calculateLevelXp(level1.difficulty, 3, 0, 1, false)
        assertEquals(100 + expectedReward, save.coins)
        assertEquals(expectedXp, save.xp)
        assertEquals(1, save.stats.totalNoHintWins)
        assertEquals(1, save.stats.currentWinStreak)

        // Replaying same level must NOT grant duplicate coins or XP
        save = CoinManager.grantLevelReward(save, level1, stars = 3, score = 175, hintsUsed = 0)
        assertEquals(100 + expectedReward, save.coins)
        assertEquals(expectedXp, save.xp)

        val afterDaily = CoinManager.grantDailyReward(save, "2026-12-27", 20)
        assertEquals(save.coins + 20, afterDaily.coins)
        val afterDailyAgain = CoinManager.grantDailyReward(afterDaily, "2026-12-27", 20)
        assertEquals(afterDaily.coins, afterDailyAgain.coins)

        assertNull(CoinManager.spend(afterDailyAgain.coins, 500))

        // Reduced hint costs check
        assertEquals(5, HintType.REVEAL_LETTER.coinCost)
        assertEquals(8, HintType.REMOVE_EXTRAS.coinCost)
        assertEquals(10, HintType.SHOW_CLUE.coinCost)
        assertEquals(20, HintType.SKIP_LEVEL.coinCost)

        // Default inventory grants 2 free revealLetter hints
        val useReveal = HintManager.acquireHint(afterDailyAgain, HintType.REVEAL_LETTER)
        val okReveal = useReveal as HintManager.PurchaseResult.Success
        assertTrue(okReveal.usedInventory)
        assertEquals(afterDailyAgain.coins, okReveal.updatedSave.coins)

        val useReveal2 = HintManager.acquireHint(okReveal.updatedSave, HintType.REVEAL_LETTER)
        val okReveal2 = useReveal2 as HintManager.PurchaseResult.Success
        assertTrue(okReveal2.usedInventory)
        assertEquals(afterDailyAgain.coins, okReveal2.updatedSave.coins)

        val useReveal3 = HintManager.acquireHint(okReveal2.updatedSave, HintType.REVEAL_LETTER)
        val okReveal3 = useReveal3 as HintManager.PurchaseResult.Success
        assertFalse(okReveal3.usedInventory)
        assertEquals(afterDailyAgain.coins - 5, okReveal3.updatedSave.coins)
    }

    @Test
    fun verifySaveManagerV1ToV2BackupAndMigration() {
        val tempDir = File(context.cacheDir, "save_mig_test_${System.nanoTime()}").apply { mkdirs() }
        try {
            val v1File = File(tempDir, "chimeegay_save_v1.json")
            val v2File = File(tempDir, "chimeegay_save_v2.json")
            v1File.writeText(
                """{"coins":325,"lastPlayedLevelId":14,"completedDailyDates":["2026-12-20"]}""",
                Charsets.UTF_8
            )

            val manager = SaveManager(saveFile = v2File, legacyV1File = v1File)
            val migrated = manager.load()
            assertEquals(SaveData.CURRENT_SCHEMA_VERSION, migrated.schemaVersion)
            assertEquals(325, migrated.coins)
            assertEquals(14, migrated.lastPlayedLevelId)
            assertEquals(setOf("2026-12-20"), migrated.completedDailyDates)
            assertTrue("Backup file must be created before v2 write", manager.hasBackupFile())
            assertTrue("Migrated v2 file must exist", v2File.exists())

            // Corrupt recovery
            v2File.writeText("{broken json!!", Charsets.UTF_8)
            val recovered = manager.load()
            assertEquals(CoinManager.INITIAL_COINS, recovered.coins)
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun verifyBillingManagerNeverFakesPurchases() {
        val billing = CafeBazaarBillingManager(context)
        assertEquals(3, billing.products.size)
        assertEquals(listOf(500, 1000, 2000), billing.products.map { it.coinAmount })
        billing.connect()
        val outcome = billing.launchPurchase(CafeBazaarBillingManager.SKU_COINS_1000, emptySet())
        assertTrue(
            "Disconnected billing MUST return Unavailable, never fake Success!",
            outcome is BillingPurchaseOutcome.Unavailable
        )
        assertTrue(billing.restorePurchases(emptySet()).isEmpty())
    }

    @Test
    fun verifyGlassThemeAndSlidersPersistence() {
        assertEquals(com.example.game.ThemeMode.GLASS, com.example.game.ThemeMode.fromLegacy("DARK"))
        assertEquals(com.example.game.ThemeMode.MINIMAL, com.example.game.ThemeMode.fromLegacy("LIGHT"))
        assertEquals(com.example.game.ThemeMode.CLASSIC, com.example.game.ThemeMode.fromLegacy("AUTO"))
        assertEquals(com.example.game.ThemeMode.NIGHT, com.example.game.ThemeMode.fromLegacy("MIDNIGHT_PURPLE"))

        val tempDir = File(context.cacheDir, "glass_settings_test_${System.nanoTime()}").apply { mkdirs() }
        try {
            val v2File = File(tempDir, "chimeegay_save_v2.json")
            val manager = SaveManager(saveFile = v2File, legacyV1File = File(tempDir, "none.json"))
            val updated = SaveData(
                settings = com.example.game.GameSettings(
                    themeMode = com.example.game.ThemeMode.NIGHT,
                    blurIntensity = 0.42f,
                    animationIntensity = 0.65f
                )
            )
            manager.save(updated)
            val loaded = manager.load()
            assertEquals(com.example.game.ThemeMode.NIGHT, loaded.settings.themeMode)
            assertEquals(0.42f, loaded.settings.blurIntensity, 0.001f)
            assertEquals(0.65f, loaded.settings.animationIntensity, 0.001f)
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
