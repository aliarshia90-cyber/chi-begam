package com.example.game

object CoinManager {
    const val INITIAL_COINS = 100
    const val DEFAULT_LEVEL_REWARD = 10
    const val DAILY_LEVEL_REWARD = 20

    const val COST_REVEAL_LETTER = 15
    const val COST_REMOVE_EXTRAS = 20
    const val COST_SHOW_CLUE = 25
    const val COST_SKIP_LEVEL = 40

    val SHOP_BUNDLES: List<ShopBundle> = listOf(
        ShopBundle(
            id = "bundle_starter",
            titleFa = "بسته حرف کمکی (۳ عدد)",
            subtitleFa = "۳ بار نمایش یک حرف با تخفیف ویژه",
            coinCost = 35,
            grants = mapOf(HintType.REVEAL_LETTER to 3),
            badgeFa = "به‌صرفه"
        ),
        ShopBundle(
            id = "bundle_clean",
            titleFa = "بسته حذف اضافی (۳ عدد)",
            subtitleFa = "۳ بار پاک‌سازی حروف اضافی صفحه‌کلید",
            coinCost = 50,
            grants = mapOf(HintType.REMOVE_EXTRAS to 3)
        ),
        ShopBundle(
            id = "bundle_clue",
            titleFa = "بسته سرنخ کمکی (۲ عدد)",
            subtitleFa = "۲ بار باز کردن سرنخ یا تصویر کمکی",
            coinCost = 40,
            grants = mapOf(HintType.SHOW_CLUE to 2)
        ),
        ShopBundle(
            id = "bundle_master",
            titleFa = "بسته طلایی معماچی",
            subtitleFa = "شامل ۱ حرف کمکی، ۱ حذف اضافی، ۱ سرنخ و ۱ رد مرحله",
            coinCost = 85,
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
     * Grants reward for completing a regular level exactly once.
     */
    fun grantLevelReward(saveData: SaveData, level: LevelData, stars: Int, score: Int, hintsUsed: Int): SaveData {
        val existing = saveData.levelProgress[level.id]
        val alreadyClaimed = existing?.rewardClaimed == true
        val rewardToAdd = if (alreadyClaimed) 0 else level.reward.coerceAtLeast(0)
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
        val xpGain = if (alreadyClaimed) 0 else (35 + stars * 15)
        val noHintIncrement = if (!alreadyClaimed && hintsUsed == 0) 1 else 0
        return saveData.copy(
            coins = saveData.coins + rewardToAdd,
            xp = saveData.xp + xpGain,
            lastPlayedLevelId = level.id,
            levelProgress = saveData.levelProgress + (level.id to updatedProgress),
            stats = saveData.stats.copy(
                totalCorrect = if (alreadyClaimed) saveData.stats.totalCorrect else saveData.stats.totalCorrect + 1,
                totalNoHintWins = saveData.stats.totalNoHintWins + noHintIncrement,
                totalCoinsEarned = saveData.stats.totalCoinsEarned + rewardToAdd,
                totalScore = saveData.stats.totalScore + scoreDelta
            )
        )
    }

    /**
     * Marks a level as completed via skip without awarding completion coins.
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
            levelProgress = saveData.levelProgress + (level.id to updatedProgress)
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
