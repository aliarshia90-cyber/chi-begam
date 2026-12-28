package com.example.game

data class EconomyConfig(
    val revealLetterCost: Int = 5,
    val removeExtrasCost: Int = 8,
    val showClueCost: Int = 10,
    val skipLevelCost: Int = 20,
    val levelUpCoinBonus: Int = 25,
    val streakBonusEvery: Int = 3,
    val streakBonusCoins: Int = 5,
    val maxStreakBonusCoins: Int = 15,
    val xpPerPlayerLevel: Int = 250
)

data class RewardBreakdown(
    val saveData: SaveData,
    val baseCoinsEarned: Int,
    val streakBonusCoins: Int,
    val levelUpBonusCoins: Int,
    val xpEarned: Int,
    val leveledUp: Boolean,
    val newStreak: Int
) {
    val totalCoinsEarned: Int get() = baseCoinsEarned + streakBonusCoins + levelUpBonusCoins
}

object CoinManager {
    val config: EconomyConfig = EconomyConfig()

    const val INITIAL_COINS = 100
    const val DEFAULT_LEVEL_REWARD = 10
    const val DAILY_LEVEL_REWARD = 20

    val COST_REVEAL_LETTER: Int get() = config.revealLetterCost
    val COST_REMOVE_EXTRAS: Int get() = config.removeExtrasCost
    val COST_SHOW_CLUE: Int get() = config.showClueCost
    val COST_SKIP_LEVEL: Int get() = config.skipLevelCost

    val SHOP_BUNDLES: List<ShopBundle> = listOf(
        ShopBundle(
            id = "bundle_starter",
            titleFa = "بسته حرف کمکی (۳ عدد)",
            subtitleFa = "۳ بار نمایش یک حرف با تخفیف ویژه (۱۲ به جای ۱۵ سکه)",
            coinCost = 12,
            grants = mapOf(HintType.REVEAL_LETTER to 3),
            badgeFa = "۲۰٪ تخفیف"
        ),
        ShopBundle(
            id = "bundle_clean",
            titleFa = "بسته حذف اضافی (۳ عدد)",
            subtitleFa = "۳ بار پاک‌سازی حروف اضافی صفحه‌کلید (۱۹ به جای ۲۴ سکه)",
            coinCost = 19,
            grants = mapOf(HintType.REMOVE_EXTRAS to 3),
            badgeFa = "به‌صرفه"
        ),
        ShopBundle(
            id = "bundle_clue",
            titleFa = "بسته سرنخ کمکی (۲ عدد)",
            subtitleFa = "۲ بار باز کردن سرنخ یا تصویر کمکی (۱۶ به جای ۲۰ سکه)",
            coinCost = 16,
            grants = mapOf(HintType.SHOW_CLUE to 2)
        ),
        ShopBundle(
            id = "bundle_master",
            titleFa = "بسته طلایی معماچی",
            subtitleFa = "شامل ۱ حرف کمکی، ۱ حذف اضافی، ۱ سرنخ و ۱ رد مرحله (۳۴ به جای ۴۳ سکه)",
            coinCost = 34,
            grants = mapOf(
                HintType.REVEAL_LETTER to 1,
                HintType.REMOVE_EXTRAS to 1,
                HintType.SHOW_CLUE to 1,
                HintType.SKIP_LEVEL to 1
            ),
            badgeFa = "پیشنهاد ویژه"
        )
    )

    fun canAfford(currentCoins: Int, cost: Int): Boolean =
        cost >= 0 && currentCoins >= cost

    /**
     * Safely spends coins ensuring balance never becomes negative.
     * Returns updated balance, or null if insufficient funds or invalid amount.
     */
    fun spend(currentCoins: Int, cost: Int): Int? {
        if (cost < 0 || currentCoins < cost) return null
        return (currentCoins - cost).coerceAtLeast(0)
    }

    /**
     * Calculates level score based on actual difficulty, hints used, wrong attempts,
     * and optionally solve time when appropriate.
     */
    fun calculateLevelScore(
        difficulty: Int,
        hintsUsed: Int,
        wrongAttempts: Int,
        elapsedSec: Int = 0,
        useTimeBonus: Boolean = false,
        skipped: Boolean = false
    ): Int {
        if (skipped) return 0
        val diff = difficulty.coerceIn(1, 7)
        val base = 80 + diff * 20
        val hintPenalty = hintsUsed.coerceAtLeast(0) * 15
        val attemptPenalty = wrongAttempts.coerceAtLeast(0) * 8
        val timeBonus = if (useTimeBonus && elapsedSec in 1..120) {
            ((120 - elapsedSec) / 6).coerceIn(0, 20)
        } else 0
        return (base - hintPenalty - attemptPenalty + timeBonus).coerceAtLeast(40)
    }

    /**
     * Calculates XP separate from coins: rewards difficulty, no-hint mastery, and streaks.
     */
    fun calculateLevelXp(
        difficulty: Int,
        stars: Int,
        hintsUsed: Int,
        streak: Int,
        skipped: Boolean = false
    ): Int {
        if (skipped) return 0
        val diff = difficulty.coerceIn(1, 7)
        val base = 25 + diff * 8
        val starBonus = stars.coerceIn(1, 3) * 12
        val noHintBonus = if (hintsUsed == 0) 20 else 0
        val streakBonus = (streak.coerceAtLeast(0) * 3).coerceAtMost(24)
        return base + starBonus + noHintBonus + streakBonus
    }

    /**
     * Balanced coin reward scaled slightly by difficulty tier to avoid inflation.
     */
    fun balancedLevelCoins(baseReward: Int, difficulty: Int, hintsUsed: Int): Int {
        val diffBonus = (difficulty.coerceIn(1, 7) - 1) * 1
        val noHintBonus = if (hintsUsed == 0) 2 else 0
        return (baseReward.coerceAtLeast(0) + diffBonus + noHintBonus)
    }

    /**
     * Grants reward for completing a regular level exactly once (no duplicate payouts),
     * including streak bonuses and level-up coin reward.
     */
    fun grantLevelReward(
        saveData: SaveData,
        level: LevelData,
        stars: Int,
        score: Int,
        hintsUsed: Int
    ): SaveData = grantLevelRewardDetailed(saveData, level, stars, score, hintsUsed).saveData

    fun grantLevelRewardDetailed(
        saveData: SaveData,
        level: LevelData,
        stars: Int,
        score: Int,
        hintsUsed: Int
    ): RewardBreakdown {
        val existing = saveData.levelProgress[level.id]
        val alreadyClaimed = existing?.rewardClaimed == true
        val prevPlayerLevel = saveData.playerLevel

        val newStreak = if (alreadyClaimed) saveData.stats.currentWinStreak else saveData.stats.currentWinStreak + 1
        val baseCoins = if (alreadyClaimed) 0 else balancedLevelCoins(level.reward, level.difficulty, hintsUsed)
        val streakBonus = if (!alreadyClaimed && config.streakBonusEvery > 0 && newStreak % config.streakBonusEvery == 0) {
            (config.streakBonusCoins * (newStreak / config.streakBonusEvery).coerceAtLeast(1))
                .coerceAtMost(config.maxStreakBonusCoins)
        } else 0

        val xpGain = if (alreadyClaimed) 0 else calculateLevelXp(
            difficulty = level.difficulty,
            stars = stars,
            hintsUsed = hintsUsed,
            streak = newStreak,
            skipped = false
        )
        val newXp = saveData.xp + xpGain
        val newPlayerLevel = (newXp / config.xpPerPlayerLevel) + 1
        val levelsGained = (newPlayerLevel - prevPlayerLevel).coerceAtLeast(0)
        val levelUpBonus = levelsGained * config.levelUpCoinBonus
        val totalCoins = baseCoins + streakBonus + levelUpBonus

        val bestStars = maxOf(existing?.stars ?: 0, stars.coerceIn(1, 3))
        val bestScore = maxOf(existing?.score ?: 0, score.coerceAtLeast(0))
        val updatedProgress = LevelProgress(
            levelId = level.id,
            completed = true,
            rewardClaimed = true,
            stars = bestStars,
            score = bestScore,
            attempts = (existing?.attempts ?: 0) + 1,
            hintsUsed = (existing?.hintsUsed ?: 0) + hintsUsed,
            skipped = false
        )
        val scoreDelta = (bestScore - (existing?.score ?: 0)).coerceAtLeast(0)
        val noHintIncrement = if (!alreadyClaimed && hintsUsed == 0) 1 else 0

        val updatedSave = saveData.copy(
            coins = (saveData.coins + totalCoins).coerceAtLeast(0),
            xp = newXp,
            lastPlayedLevelId = level.id,
            levelProgress = saveData.levelProgress + (level.id to updatedProgress),
            stats = saveData.stats.copy(
                totalCorrect = if (alreadyClaimed) saveData.stats.totalCorrect else saveData.stats.totalCorrect + 1,
                totalNoHintWins = saveData.stats.totalNoHintWins + noHintIncrement,
                totalCoinsEarned = saveData.stats.totalCoinsEarned + totalCoins,
                totalScore = saveData.stats.totalScore + scoreDelta,
                currentWinStreak = newStreak,
                bestWinStreak = maxOf(saveData.stats.bestWinStreak, newStreak)
            )
        )
        return RewardBreakdown(
            saveData = updatedSave,
            baseCoinsEarned = baseCoins,
            streakBonusCoins = streakBonus,
            levelUpBonusCoins = levelUpBonus,
            xpEarned = xpGain,
            leveledUp = levelsGained > 0,
            newStreak = newStreak
        )
    }

    /**
     * Marks a level as completed via skip without awarding completion coins and resets win streak.
     */
    fun markLevelSkipped(saveData: SaveData, level: LevelData): SaveData {
        val existing = saveData.levelProgress[level.id]
        val updatedProgress = LevelProgress(
            levelId = level.id,
            completed = true,
            rewardClaimed = existing?.rewardClaimed ?: false,
            stars = maxOf(existing?.stars ?: 0, 1),
            score = existing?.score ?: 0,
            attempts = (existing?.attempts ?: 0) + 1,
            hintsUsed = (existing?.hintsUsed ?: 0) + 1,
            skipped = existing?.completed != true
        )
        return saveData.copy(
            lastPlayedLevelId = level.id,
            levelProgress = saveData.levelProgress + (level.id to updatedProgress),
            stats = saveData.stats.copy(currentWinStreak = 0)
        )
    }

    /**
     * Grants reward for completing today's daily challenge only once per date key.
     */
    fun grantDailyReward(saveData: SaveData, dateKey: String, reward: Int): SaveData {
        if (saveData.completedDailyDates.contains(dateKey)) return saveData
        val safeReward = reward.coerceAtLeast(0)
        return saveData.copy(
            coins = saveData.coins + safeReward,
            completedDailyDates = saveData.completedDailyDates + dateKey,
            stats = saveData.stats.copy(
                totalCorrect = saveData.stats.totalCorrect + 1,
                totalCoinsEarned = saveData.stats.totalCoinsEarned + safeReward,
                totalScore = saveData.stats.totalScore + 150
            )
        )
    }
}
