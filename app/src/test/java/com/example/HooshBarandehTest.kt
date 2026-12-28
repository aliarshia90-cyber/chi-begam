package com.example

import com.example.game.CoinLedgerEntry
import com.example.game.GameSettings
import com.example.game.HubGameId
import com.example.game.MusicTheme
import com.example.game.SaveData
import com.example.game.SaveManager
import com.example.game.SudokuDifficulty
import com.example.game.SudokuEngine
import com.example.game.SudokuSavedSession
import com.example.game.ThemeMode
import com.example.game.WordCheckOutcome
import com.example.game.WordConnectEngine
import com.example.ui.theme.AppFontChoice
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.nio.file.Files

@RunWith(RobolectricTestRunner::class)
class HooshBarandehTest {

    @Test
    fun wordConnectAll24StagesAreValidBuildableAndNonDuplicate() {
        assertEquals("Expected 24 progressive Word Connect stages", 24, WordConnectEngine.STAGES.size)
        val ids = WordConnectEngine.STAGES.map { it.id }.toSet()
        assertEquals("Stage IDs must be unique", WordConnectEngine.STAGES.size, ids.size)

        WordConnectEngine.STAGES.forEach { stage ->
            assertTrue("Stage ${stage.id} must have >= 4 wheel letters", stage.wheelLetters.size >= 4)
            assertTrue("Stage ${stage.id} must have >= 3 target words", stage.targets.size >= 3)

            val seenWords = mutableSetOf<String>()
            stage.targets.forEach { t ->
                assertTrue(
                    "Stage ${stage.id} target '${t.word}' cannot be built from wheel ${stage.wheelLetters}",
                    WordConnectEngine.canBuildFromWheel(t.word, stage.wheelLetters)
                )
                assertTrue("Stage ${stage.id} target '${t.word}' must have a clue", t.meaningFa.isNotBlank())
                assertTrue("Stage ${stage.id} duplicate target '${t.word}'", seenWords.add(t.word))
            }

            stage.bonusWords.forEach { b ->
                assertTrue(
                    "Stage ${stage.id} bonus '$b' cannot be built from wheel ${stage.wheelLetters}",
                    WordConnectEngine.canBuildFromWheel(b, stage.wheelLetters)
                )
                assertFalse("Stage ${stage.id} bonus '$b' overlaps with target word", stage.targets.any { it.word == b })
            }
        }
    }

    @Test
    fun wordConnectNormalizationAndEvaluationWorkCorrectly() {
        val stage = WordConnectEngine.STAGES.first()
        val firstWord = stage.targets.first().word
        val (evalTarget, matched) = WordConnectEngine.evaluateWord(firstWord, stage, emptySet(), emptySet())
        assertEquals(WordCheckOutcome.TARGET_FOUND, evalTarget)
        assertEquals(firstWord, matched)

        val (evalDup, _) = WordConnectEngine.evaluateWord(firstWord, stage, setOf(firstWord), emptySet())
        assertEquals(WordCheckOutcome.ALREADY_FOUND, evalDup)

        val (evalInvalid, _) = WordConnectEngine.evaluateWord("ژپچگ", stage, emptySet(), emptySet())
        assertEquals(WordCheckOutcome.INVALID, evalInvalid)

        assertEquals(MusicTheme.WORD_CONNECT_CALM, WordConnectEngine.musicThemeForDifficulty(1))
        assertEquals(MusicTheme.WORD_CONNECT_MID, WordConnectEngine.musicThemeForDifficulty(3))
        assertEquals(MusicTheme.WORD_CONNECT_INTENSE, WordConnectEngine.musicThemeForDifficulty(6))
    }

    @Test
    fun sudokuAll12PuzzlesHaveExactlyOneUniqueSolutionAndValidComplexity() {
        assertEquals("Expected 12 curated Sudoku puzzles", 12, SudokuEngine.PUZZLES.size)
        val ids = SudokuEngine.PUZZLES.map { it.id }.toSet()
        assertEquals("Sudoku puzzle IDs must be unique", SudokuEngine.PUZZLES.size, ids.size)

        SudokuEngine.PUZZLES.forEach { puzzle ->
            assertEquals("Given length for #${puzzle.id}", 81, puzzle.given.size)
            assertEquals("Solution length for #${puzzle.id}", 81, puzzle.solution.size)

            val givenBoard = puzzle.given.toIntArray()
            val solBoard = puzzle.solution.toIntArray()

            // Every given matches the solution
            for (i in 0 until 81) {
                if (givenBoard[i] != 0) {
                    assertEquals("Given mismatch at cell $i in #${puzzle.id}", givenBoard[i], solBoard[i])
                }
            }

            // Solution obeys all Sudoku rules (rows, cols, 3x3 boxes)
            assertTrue("Solution invalid for #${puzzle.id}", SudokuEngine.isSolvedBoard(solBoard))

            // EXACT unique solution proof via MRV backtracking
            val solutions = SudokuEngine.countSolutions(givenBoard, limit = 2)
            assertEquals("Sudoku #${puzzle.id} (${puzzle.titleFa}) MUST have exactly 1 unique solution", 1, solutions)

            // Verify non-trivial human-logic complexity score
            assertTrue("Complexity score must be positive for #${puzzle.id}", puzzle.logicComplexityScore > 0)
        }

        // Priority on Hard / Very Hard / Challenging puzzles
        assertTrue(SudokuEngine.PUZZLES.any { it.difficulty == SudokuDifficulty.CHALLENGING })
        assertTrue(SudokuEngine.PUZZLES.any { it.difficulty == SudokuDifficulty.VERY_HARD })
        assertTrue(SudokuEngine.PUZZLES.any { it.difficulty == SudokuDifficulty.HARD })
    }

    @Test
    fun sudokuSessionRoundTripsCleanly() {
        val puzzle = SudokuEngine.PUZZLES.first()
        val board = puzzle.given.toIntArray()
        val notes = Array(81) { setOf<Int>() }
        notes[0] = setOf(2, 5, 9)
        val encoded = SudokuEngine.encodeSession(
            SudokuSavedSession(
                puzzleId = puzzle.id,
                board = board,
                notes = notes,
                elapsedSec = 142,
                hintsUsed = 0,
                mistakes = 1
            )
        )
        val decoded = SudokuEngine.decodeSession(encoded)
        assertNotNull(decoded)
        assertEquals(puzzle.id, decoded!!.puzzleId)
        assertEquals(142, decoded.elapsedSec)
        assertEquals(1, decoded.mistakes)
        assertEquals(setOf(2, 5, 9), decoded.notes[0])
    }

    @Test
    fun mazeRemovedFromHubGamesAndWordConnectAndSudokuFeatured() {
        val hubNames = HubGameId.entries.map { it.name }
        assertTrue("WORD_CONNECT must be present", "WORD_CONNECT" in hubNames)
        assertTrue("SUDOKU must be present", "SUDOKU" in hubNames)
        assertFalse("MAZE must NOT be in primary HubGameId menu", "MAZE" in hubNames)
        assertEquals(HubGameId.WORD_CONNECT, HubGameId.entries.first())
        assertEquals(HubGameId.SUDOKU, HubGameId.entries[1])
    }

    @Test
    fun fiveThemesFourFontsAndSaveV5RoundTripAndLegacyMigration() {
        assertEquals(5, ThemeMode.entries.size)
        assertEquals(4, AppFontChoice.entries.size)
        assertEquals(ThemeMode.CLASSIC, ThemeMode.fromLegacy("CLASSIC"))
        assertEquals(ThemeMode.MINIMAL, ThemeMode.fromLegacy("LIGHT_GLASS"))
        assertEquals(ThemeMode.GLASS, ThemeMode.fromLegacy("DARK_GLASS"))
        assertEquals(ThemeMode.NIGHT, ThemeMode.fromLegacy("MIDNIGHT_PURPLE"))
        assertEquals(ThemeMode.ADVENTURE, ThemeMode.fromLegacy("ADVENTURE"))

        val dir = Files.createTempDirectory("hoosh_v5_test").toFile()
        try {
            val saveFile = File(dir, "chimeegay_save_v2.json")
            val manager = SaveManager(saveFile)

            val original = SaveData(
                coins = 500,
                completedWordConnect = setOf(1, 2, 3),
                completedSudokus = setOf(1),
                savedSudokuJson = "{\"puzzleId\":2,\"elapsedSec\":77}",
                savedCrosswords = mapOf(1 to "0,0:س;0,1:ل"),
                completedMazes = setOf(4, 5), // legacy preserved silently
                coinLedger = listOf(CoinLedgerEntry(123456L, 25, "اتصال حروف", 500)),
                settings = GameSettings(
                    themeMode = ThemeMode.ADVENTURE,
                    fontChoice = AppFontChoice.LALEZAR,
                    uiVolume = 0.45f
                )
            )
            manager.save(original)
            val loaded = manager.load()
            assertEquals(SaveData.CURRENT_SCHEMA_VERSION, loaded.schemaVersion)
            assertEquals(setOf(1, 2, 3), loaded.completedWordConnect)
            assertEquals(setOf(1), loaded.completedSudokus)
            assertEquals("{\"puzzleId\":2,\"elapsedSec\":77}", loaded.savedSudokuJson)
            assertEquals("0,0:س;0,1:ل", loaded.savedCrosswords[1])
            assertEquals(setOf(4, 5), loaded.completedMazes)
            assertEquals(1, loaded.coinLedger.size)
            assertEquals(ThemeMode.ADVENTURE, loaded.settings.themeMode)
            assertEquals(AppFontChoice.LALEZAR, loaded.settings.fontChoice)
            assertEquals(0.45f, loaded.settings.uiVolume, 0.001f)

            // Legacy v3 migration with old MAZE lastPlayedHubGame & LIGHT_GLASS theme
            val legacyJson = """
                {
                  "schemaVersion": 3,
                  "coins": 333,
                  "lastPlayedHubGame": "MAZE",
                  "completedMazes": [1, 2],
                  "settings": { "themeMode": "LIGHT_GLASS" }
                }
            """.trimIndent()
            saveFile.writeText(legacyJson, Charsets.UTF_8)
            val migrated = manager.load()
            assertEquals(SaveData.CURRENT_SCHEMA_VERSION, migrated.schemaVersion)
            assertEquals(333, migrated.coins)
            assertEquals(setOf(1, 2), migrated.completedMazes)
            assertEquals(HubGameId.WORD_CONNECT.name, migrated.lastPlayedHubGame)
            assertNotEquals("MAZE", migrated.lastPlayedHubGame)
            assertEquals(ThemeMode.MINIMAL, migrated.settings.themeMode)
            assertTrue(File(dir, "chimeegay_save_v3.bak.json").exists())
        } finally {
            dir.deleteRecursively()
        }
    }
}
