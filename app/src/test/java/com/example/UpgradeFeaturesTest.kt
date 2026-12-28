package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.game.CosmeticCategory
import com.example.game.LuckyWheelManager
import com.example.game.MysteryDifficulty
import com.example.game.MysteryLabyrinthRepository
import com.example.game.MysteryType
import com.example.game.SaveData
import com.example.game.SaveManager
import com.example.game.ShopCatalog
import com.example.game.ThemeMode
import com.example.game.WheelRewardType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.nio.file.Files

@RunWith(RobolectricTestRunner::class)
class UpgradeFeaturesTest {

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun mysteryLabyrinthHas20ChambersCoveringAllTypesAndDifficulties() {
        val chambers = MysteryLabyrinthRepository.loadChambers(context)
        assertEquals("Expected 20 handcrafted mystery chambers", 20, chambers.size)
        assertEquals(20, chambers.map { it.id }.toSet().size)

        val typesPresent = chambers.map { it.type }.toSet()
        assertEquals(
            "All 10 mystery types should be represented",
            MysteryType.entries.toSet(),
            typesPresent
        )

        val difficultiesPresent = chambers.map { it.difficulty }.toSet()
        assertEquals(
            "All 5 difficulty tiers should be represented",
            MysteryDifficulty.entries.toSet(),
            difficultiesPresent
        )

        assertTrue("Expected at least 3 multi-layer chambers", chambers.count { it.isMultiLayer } >= 3)

        for (c in chambers) {
            assertTrue("Chamber ${c.id} title blank", c.titleFa.isNotBlank())
            assertTrue("Chamber ${c.id} story blank", c.storyFa.isNotBlank())
            assertTrue("Chamber ${c.id} must have >= 3 inspectables", c.inspectables.size >= 3)
            assertTrue("Chamber ${c.id} must have >= 1 step", c.steps.isNotEmpty())
            assertTrue("Chamber ${c.id} rewardCoins > 0", c.rewardCoins > 0)
            assertTrue("Chamber ${c.id} rewardXp > 0", c.rewardXp > 0)
            for (s in c.steps) {
                assertTrue("Chamber ${c.id} step ${s.stepIndex} prompt blank", s.promptFa.isNotBlank())
                assertTrue("Chamber ${c.id} step ${s.stepIndex} correctAnswer blank", s.correctAnswer.isNotBlank())
                assertTrue(
                    "Chamber ${c.id} step ${s.stepIndex} should accept its own correctAnswer",
                    MysteryLabyrinthRepository.checkStepAnswer(s.correctAnswer, s)
                )
            }
        }
    }

    @Test
    fun mysteryUnlockScoringAndPersianNormalizationWork() {
        val chambers = MysteryLabyrinthRepository.loadChambers(context)
        assertTrue(MysteryLabyrinthRepository.isChamberUnlocked(chambers[0], chambers, emptySet()))
        assertTrue(MysteryLabyrinthRepository.isChamberUnlocked(chambers[1], chambers, emptySet()))
        assertFalse(MysteryLabyrinthRepository.isChamberUnlocked(chambers[2], chambers, emptySet()))
        assertTrue(
            MysteryLabyrinthRepository.isChamberUnlocked(chambers[2], chambers, setOf(chambers[1].id))
        )

        val sampleStep = chambers.first().steps.first()
        val arabicVariant = sampleStep.correctAnswer
            .replace('ی', 'ي')
            .replace('ک', 'ك')
        assertTrue(MysteryLabyrinthRepository.checkStepAnswer(arabicVariant, sampleStep))

        val (starsClean, scoreClean, coinsClean) = MysteryLabyrinthRepository.calculateChamberPerformance(
            chamber = chambers.first(),
            hintsUsed = 0,
            wrongAttempts = 0,
            cluesDiscovered = 3
        )
        assertEquals(3, starsClean)
        assertTrue(coinsClean >= chambers.first().rewardCoins)
        assertTrue(scoreClean > 140)

        val (starsRough, scoreRough, _) = MysteryLabyrinthRepository.calculateChamberPerformance(
            chamber = chambers.first(),
            hintsUsed = 4,
            wrongAttempts = 5,
            cluesDiscovered = 0
        )
        assertEquals(1, starsRough)
        assertTrue(scoreRough >= 60)
    }

    @Test
    fun luckyWheelDailyLimitRollbackGuardAndRewardsWork() {
        val baseSave = SaveData(coins = 100, xp = 50)
        val day1Millis = 1_760_000_000_000L
        assertTrue(LuckyWheelManager.canSpinToday(baseSave, "2026-10-10", day1Millis))

        // Spin on a coin segment
        val coinIdx = LuckyWheelManager.SEGMENTS.indexOfFirst { it.type == WheelRewardType.COINS }
        val coinResult = LuckyWheelManager.applySpinResult(baseSave, coinIdx, "2026-10-10", day1Millis)
        assertEquals(baseSave.coins + LuckyWheelManager.SEGMENTS[coinIdx].amount, coinResult.updatedSave.coins)
        assertEquals(1, coinResult.updatedSave.wheelSpinCount)

        // Same day blocked
        assertFalse(LuckyWheelManager.canSpinToday(coinResult.updatedSave, "2026-10-10", day1Millis + 60_000L))
        // Clock rollback (earlier epoch) blocked
        assertFalse(LuckyWheelManager.canSpinToday(coinResult.updatedSave, "2026-10-11", day1Millis - 7_200_000L))
        assertTrue(LuckyWheelManager.isClockRollbackDetected(coinResult.updatedSave, "2026-10-11", day1Millis - 7_200_000L))
        // Lexicographically earlier date blocked
        assertFalse(LuckyWheelManager.canSpinToday(coinResult.updatedSave, "2026-10-09", day1Millis + 86_400_000L))
        // Next legitimate day allowed
        assertTrue(LuckyWheelManager.canSpinToday(coinResult.updatedSave, "2026-10-11", day1Millis + 86_400_000L))

        // Cosmetic item grants item first time, then 45 fallback coins if already owned
        val cosmeticIdx = LuckyWheelManager.SEGMENTS.indexOfFirst { it.type == WheelRewardType.COSMETIC_ITEM }
        val firstWin = LuckyWheelManager.applySpinResult(baseSave, cosmeticIdx, "2026-10-10", day1Millis)
        assertFalse(firstWin.grantedCosmeticAlreadyOwned)
        assertTrue("frame_royal_gold" in firstWin.updatedSave.ownedCosmetics)

        val secondWin = LuckyWheelManager.applySpinResult(firstWin.updatedSave, cosmeticIdx, "2026-10-11", day1Millis + 86_400_000L)
        assertTrue(secondWin.grantedCosmeticAlreadyOwned)
        assertEquals(LuckyWheelManager.FALLBACK_COSMETIC_COINS, secondWin.fallbackCoinsGranted)
        assertEquals(baseSave.coins + LuckyWheelManager.FALLBACK_COSMETIC_COINS, secondWin.updatedSave.coins)

        // Special pack grants coins + clue hint
        val packIdx = LuckyWheelManager.SEGMENTS.indexOfFirst { it.type == WheelRewardType.SPECIAL_PACK }
        val packWin = LuckyWheelManager.applySpinResult(baseSave, packIdx, "2026-10-10", day1Millis)
        assertEquals(baseSave.coins + LuckyWheelManager.SEGMENTS[packIdx].amount, packWin.updatedSave.coins)
        assertEquals(baseSave.inventory.showClue + 1, packWin.updatedSave.inventory.showClue)
    }

    @Test
    fun shopCatalogCoversAllCategoriesAndTracksOwnership() {
        val categories = ShopCatalog.COSMETIC_ITEMS.map { it.category }.toSet()
        assertEquals(CosmeticCategory.entries.toSet(), categories)
        assertTrue(ShopCatalog.XP_PACKS.size >= 2)

        val fresh = SaveData()
        val goldFrame = ShopCatalog.getItemById("frame_royal_gold")!!
        val defaultFrame = ShopCatalog.getItemById("frame_default")!!
        assertTrue(ShopCatalog.isOwned(fresh, defaultFrame))
        assertTrue(ShopCatalog.isEquipped(fresh, defaultFrame))
        assertFalse(ShopCatalog.isOwned(fresh, goldFrame))

        val equipped = fresh.copy(
            ownedCosmetics = setOf("frame_royal_gold"),
            equippedFrameId = "frame_royal_gold",
            settings = fresh.settings.copy(themeMode = ThemeMode.MIDNIGHT_PURPLE)
        )
        assertTrue(ShopCatalog.isOwned(equipped, goldFrame))
        assertTrue(ShopCatalog.isEquipped(equipped, goldFrame))
        assertTrue(ShopCatalog.isEquipped(equipped, ShopCatalog.getItemById("theme_midnight_purple")!!))
    }

    @Test
    fun saveManagerRoundTripsV4AndMigratesV3Safely() {
        val dir = Files.createTempDirectory("chimeegay_v4_test").toFile()
        try {
            val saveFile = File(dir, "chimeegay_save_v2.json")
            val manager = SaveManager(saveFile)

            val original = SaveData(
                coins = 420,
                xp = 380,
                completedMysteryChambers = setOf(1, 2, 7),
                lastWheelSpinDate = "2026-12-27",
                lastWheelSpinEpochMillis = 1_798_300_000_000L,
                wheelSpinCount = 5,
                ownedCosmetics = setOf("frame_royal_gold", "bg_isfahan_mosaic"),
                equippedFrameId = "frame_royal_gold",
                equippedEffectId = "fx_gold_sparks",
                equippedBackdropId = "bg_isfahan_mosaic"
            )
            manager.save(original)
            val loaded = manager.load()
            assertEquals(SaveData.CURRENT_SCHEMA_VERSION, loaded.schemaVersion)
            assertEquals(420, loaded.coins)
            assertEquals(setOf(1, 2, 7), loaded.completedMysteryChambers)
            assertEquals("2026-12-27", loaded.lastWheelSpinDate)
            assertEquals(1_798_300_000_000L, loaded.lastWheelSpinEpochMillis)
            assertEquals(5, loaded.wheelSpinCount)
            assertEquals(setOf("frame_royal_gold", "bg_isfahan_mosaic"), loaded.ownedCosmetics)
            assertEquals("frame_royal_gold", loaded.equippedFrameId)
            assertEquals("fx_gold_sparks", loaded.equippedEffectId)
            assertEquals("bg_isfahan_mosaic", loaded.equippedBackdropId)

            // Simulate legacy v3 file migration
            val v3File = File(dir, "legacy_v3.json")
            v3File.writeText(
                """{"schemaVersion":3,"coins":777,"xp":250,"completedMazes":[1,2,3]}""",
                Charsets.UTF_8
            )
            val v3Manager = SaveManager(v3File)
            val migrated = v3Manager.load()
            assertEquals(SaveData.CURRENT_SCHEMA_VERSION, migrated.schemaVersion)
            assertEquals(777, migrated.coins)
            assertEquals(250, migrated.xp)
            assertEquals(setOf(1, 2, 3), migrated.completedMazes)
            assertTrue(File(dir, "chimeegay_save_v3.bak.json").exists())
        } finally {
            dir.deleteRecursively()
        }
    }
}
