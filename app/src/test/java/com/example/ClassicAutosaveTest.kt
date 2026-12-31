package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.game.ClassicSessionCodec
import com.example.game.ClassicSessionSnapshot
import com.example.game.GameMode
import com.example.game.LevelManager
import com.example.game.PersianText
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

/**
 * Regression suite for the classic-phrase autosave feature (v1.1) and the
 * clue-content integrity rules it relies on.
 */
@RunWith(RobolectricTestRunner::class)
class ClassicAutosaveTest {

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun noPhraseLevelClueLeaksItsOwnAnswer() {
        val manager = LevelManager(context)
        val levels = manager.allLevels + manager.dailyLevels
        assertEquals("Classic + daily phrase levels must be loaded", 215, levels.size)
        for (level in levels) {
            val normalizedAnswer = PersianText.normalizeForMatch(level.answer)
            assertTrue("Level ${level.id} has an empty answer", normalizedAnswer.isNotEmpty())
            for ((idx, clue) in level.clues.withIndex()) {
                val normalizedClue = PersianText.normalizeForMatch(clue)
                val leaks = normalizedAnswer.length >= 2 && normalizedClue.contains(normalizedAnswer)
                assertFalse(
                    "Level ${level.id} clue ${idx + 1} leaks the answer «${level.answer}»: $clue",
                    leaks
                )
            }
        }
    }

    @Test
    fun classicSessionRoundTripsThroughCodec() {
        val manager = LevelManager(context)
        val level = manager.allLevels.first { it.id == 3 }
        val (slots, tiles) = manager.buildTileBoard(level)

        val updatedSlots = slots.mapIndexed { index, slot ->
            when (index) {
                0 -> slot.copy(placedTileId = tiles[0].id, placedLetter = tiles[0].letter)
                1 -> slot.copy(placedTileId = tiles[1].id, placedLetter = tiles[1].letter, isLockedHint = true)
                else -> slot
            }
        }
        val updatedTiles = tiles.mapIndexed { index, tile ->
            when (index) {
                0 -> tile.copy(isSelected = true)
                1 -> tile.copy(isSelected = true)
                2 -> tile.copy(isRemoved = true)
                else -> tile
            }
        }

        val snapshot = ClassicSessionSnapshot(
            levelId = level.id,
            isDaily = false,
            dateKey = "2026-12-30",
            slots = updatedSlots,
            tiles = updatedTiles,
            typedAnswer = "دل نازک",
            useKeyboardMode = true,
            revealedClueCount = 2,
            bonusVisualUnlocked = true,
            extrasRemoved = true,
            hintsUsedThisAttempt = 3,
            wrongAttemptsThisRun = 2,
            elapsedMillis = 65_000L,
            savedAtMillis = 1_798_400_000_000L
        )

        val decoded = ClassicSessionCodec.decode(ClassicSessionCodec.encode(snapshot))
        assertNotNull(decoded)
        decoded!!
        assertEquals(snapshot.levelId, decoded.levelId)
        assertFalse(decoded.isDaily)
        assertEquals(snapshot.dateKey, decoded.dateKey)
        assertEquals(snapshot.typedAnswer, decoded.typedAnswer)
        assertEquals(snapshot.useKeyboardMode, decoded.useKeyboardMode)
        assertEquals(snapshot.revealedClueCount, decoded.revealedClueCount)
        assertEquals(snapshot.bonusVisualUnlocked, decoded.bonusVisualUnlocked)
        assertEquals(snapshot.extrasRemoved, decoded.extrasRemoved)
        assertEquals(snapshot.hintsUsedThisAttempt, decoded.hintsUsedThisAttempt)
        assertEquals(snapshot.wrongAttemptsThisRun, decoded.wrongAttemptsThisRun)
        assertEquals(snapshot.elapsedMillis, decoded.elapsedMillis)
        assertEquals(snapshot.savedAtMillis, decoded.savedAtMillis)
        assertEquals(snapshot.slots, decoded.slots)
        assertEquals(snapshot.tiles, decoded.tiles)
        assertTrue("Restored session must still count as progress", decoded.hasProgress)
    }

    @Test
    fun codecRejectsGarbageAndUntouchedBoards() {
        assertNull(ClassicSessionCodec.decode(""))
        assertNull(ClassicSessionCodec.decode("   "))
        assertNull(ClassicSessionCodec.decode("{broken json"))
        assertNull(ClassicSessionCodec.decode("{\"levelId\":0}"))
        assertNull(ClassicSessionCodec.decode("{\"levelId\":5,\"slots\":[],\"tiles\":[]}"))

        val manager = LevelManager(context)
        val level = manager.allLevels.first { it.id == 1 }
        val (slots, tiles) = manager.buildTileBoard(level)
        val untouched = ClassicSessionSnapshot(
            levelId = level.id,
            isDaily = false,
            dateKey = "2026-12-30",
            slots = slots,
            tiles = tiles
        )
        val decoded = ClassicSessionCodec.decode(ClassicSessionCodec.encode(untouched))
        assertNotNull(decoded)
        assertFalse("An untouched board should never be restored", decoded!!.hasProgress)
    }

    @Test
    fun dailySessionOnlyValidOnItsOwnDay() {
        val manager = LevelManager(context)
        val daily = manager.dailyLevels.first()
        val (slots, tiles) = manager.buildTileBoard(daily)
        val session = ClassicSessionSnapshot(
            levelId = daily.id,
            isDaily = true,
            dateKey = "2020-01-01",
            slots = slots,
            tiles = tiles,
            revealedClueCount = 1
        )
        assertTrue(session.hasProgress)
        assertFalse("Stale daily session must be rejected", session.isValidFor("2026-12-30"))
        assertTrue(session.copy(dateKey = "2026-12-30").isValidFor("2026-12-30"))
        assertFalse("Blank date key must be rejected", session.copy(dateKey = "").isValidFor("2026-12-30"))

        val cal = Calendar.getInstance().apply { set(2026, 0, 15) }
        assertEquals("2026-01-15", manager.todayDateKey(cal))
    }

    @Test
    fun saveManagerRoundTripsClassicSessionsAndMigratesOldSaves() {
        val dir = File(context.cacheDir, "classic_autosave_${System.nanoTime()}").apply { mkdirs() }
        try {
            val saveFile = File(dir, "chimeegay_save_v2.json")
            val manager = SaveManager(saveFile, legacyV1File = null)
            val original = SaveData(
                coins = 250,
                savedClassicSessions = mapOf(
                    7 to "{\"levelId\":7,\"elapsedMillis\":1234}",
                    12 to "{\"levelId\":12}"
                )
            )
            manager.save(original)
            val loaded = manager.load()
            assertEquals(SaveData.CURRENT_SCHEMA_VERSION, loaded.schemaVersion)
            assertEquals(
                mapOf(7 to "{\"levelId\":7,\"elapsedMillis\":1234}", 12 to "{\"levelId\":12}"),
                loaded.savedClassicSessions
            )

            // Older saves (schema 5 and below) must still load with an empty autosave map.
            val legacyFile = File(dir, "legacy_v5.json")
            legacyFile.writeText("{\"schemaVersion\":5,\"coins\":321}", Charsets.UTF_8)
            val migrated = SaveManager(legacyFile, legacyV1File = null).load()
            assertEquals(SaveData.CURRENT_SCHEMA_VERSION, migrated.schemaVersion)
            assertEquals(321, migrated.coins)
            assertTrue(migrated.savedClassicSessions.isEmpty())
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun nextLevelStaysInsideItsOwnMode() {
        val manager = LevelManager(context)
        // MEMORY_MATCH / SPOT_DIFFERENCE / BLITZ are standalone arcade hubs in v1.2 and do not
        // use the classic letter-wheel level bank, so only the four wheel modes are checked here.
        val arcadeOnlyModes = setOf(GameMode.MEMORY_MATCH, GameMode.SPOT_DIFFERENCE, GameMode.BLITZ)
        val wheelModes = GameMode.entries.filter { it !in arcadeOnlyModes }
        assertEquals(4, wheelModes.size)
        arcadeOnlyModes.forEach { mode ->
            assertTrue(
                "Arcade mode $mode must not expose classic levels",
                manager.levelsForMode(mode).isEmpty()
            )
        }
        for (mode in wheelModes) {
            val levels = manager.levelsForMode(mode)
            assertTrue("Mode $mode has no levels", levels.isNotEmpty())
            for ((idx, level) in levels.withIndex()) {
                val next = manager.getNextLevel(level)
                if (idx == levels.lastIndex) {
                    assertNull("Last level of $mode must not jump to another mode", next)
                } else {
                    assertNotNull(next)
                    assertEquals("Next level must stay in $mode", level.mode, next!!.mode)
                }
            }
        }
        val daily = manager.dailyLevels.first()
        assertNull("Daily challenge has no next level", manager.getNextLevel(daily))
    }
}