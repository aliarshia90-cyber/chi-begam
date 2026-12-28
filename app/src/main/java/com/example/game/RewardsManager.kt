package com.example.game

object RewardsManager {

    const val DAILY_LOGIN_REWARD = 15
    const val CHEST_BASE_COINS = 25
    const val CHEST_BONUS_XP = 60

    fun computeAchievements(save: SaveData, totalClassicSolved: Int, totalStars: Int): List<AchievementDef> = listOf(
        AchievementDef(
            id = "ach_first_win",
            titleFa = "شروع درخشان",
            descriptionFa = "نخستین معمای خود را با موفقیت حل کنید.",
            coinReward = 20,
            xpReward = 80,
            progress = (totalClassicSolved + save.completedCrosswords.size + save.completedPuzzles.size + save.completedMazes.size + save.completedDecoders.size).coerceAtMost(1),
            target = 1
        ),
        AchievementDef(
            id = "ach_classic_10",
            titleFa = "کاشف عبارت‌ها",
            descriptionFa = "۱۰ مرحله از حالت‌های کلاسیک را تکمیل کنید.",
            coinReward = 40,
            xpReward = 150,
            progress = totalClassicSolved,
            target = 10
        ),
        AchievementDef(
            id = "ach_classic_50",
            titleFa = "استاد معمای فارسی",
            descriptionFa = "۵۰ مرحله از حالت‌های کلاسیک را فتح کنید.",
            coinReward = 100,
            xpReward = 300,
            progress = totalClassicSolved,
            target = 50
        ),
        AchievementDef(
            id = "ach_no_hint_10",
            titleFa = "ذهن مستقل",
            descriptionFa = "۱۰ مرحله را بدون هیچ راهنمایی حل کنید.",
            coinReward = 50,
            xpReward = 180,
            progress = save.stats.totalNoHintWins,
            target = 10
        ),
        AchievementDef(
            id = "ach_stars_50",
            titleFa = "شکارچی ستاره",
            descriptionFa = "مجموعاً ۵۰ ستاره طلایی کسب کنید.",
            coinReward = 60,
            xpReward = 200,
            progress = totalStars,
            target = 50
        ),
        AchievementDef(
            id = "ach_crossword_5",
            titleFa = "جدول‌باز حرفه‌ای",
            descriptionFa = "۵ جدول هوش را کامل کنید.",
            coinReward = 45,
            xpReward = 160,
            progress = save.completedCrosswords.size,
            target = 5
        ),
        AchievementDef(
            id = "ach_puzzle_5",
            titleFa = "استاد پازل",
            descriptionFa = "۵ پازل تصویری را بچینید.",
            coinReward = 45,
            xpReward = 160,
            progress = save.completedPuzzles.size,
            target = 5
        ),
        AchievementDef(
            id = "ach_maze_5",
            titleFa = "راه‌یاب هزارتو",
            descriptionFa = "از ۵ هزارتو با موفقیت خارج شوید.",
            coinReward = 45,
            xpReward = 160,
            progress = save.completedMazes.size,
            target = 5
        ),
        AchievementDef(
            id = "ach_decoder_10",
            titleFa = "رمزگشای تیزهوش",
            descriptionFa = "۱۰ معمای رمزگشا را حل کنید.",
            coinReward = 55,
            xpReward = 180,
            progress = save.completedDecoders.size,
            target = 10
        ),
        AchievementDef(
            id = "ach_trivia_25",
            titleFa = "دانشنامه زنده",
            descriptionFa = "به ۲۵ سؤال دانستنی پاسخ درست بدهید.",
            coinReward = 65,
            xpReward = 220,
            progress = save.stats.triviaCorrect,
            target = 25
        ),
        AchievementDef(
            id = "ach_daily_7",
            titleFa = "وفادار هفتگی",
            descriptionFa = "۷ چالش روزانه آفلاین را تکمیل کنید.",
            coinReward = 80,
            xpReward = 260,
            progress = save.completedDailyDates.size,
            target = 7
        )
    )

    fun computeMissions(save: SaveData, totalClassicSolved: Int): List<MissionDef> = listOf(
        MissionDef(
            id = "mis_all_rounder",
            titleFa = "ماجراجوی ۹ بازی",
            descriptionFa = "در حداقل ۳ بازی جدید (جدول، پازل، هزارتو، رمزگشا یا دانستنی) امتیاز بگیرید.",
            coinReward = 50,
            xpReward = 150,
            progress = listOf(
                save.completedCrosswords.isNotEmpty(),
                save.completedPuzzles.isNotEmpty(),
                save.completedMazes.isNotEmpty(),
                save.completedDecoders.isNotEmpty(),
                save.stats.triviaCorrect > 0
            ).count { it },
            target = 3
        ),
        MissionDef(
            id = "mis_streak_5",
            titleFa = "رگبار دانستنی",
            descriptionFa = "به ۵ سؤال پشت سر هم در دانستنی‌ها درست جواب دهید.",
            coinReward = 35,
            xpReward = 120,
            progress = save.stats.triviaBestStreak,
            target = 5
        ),
        MissionDef(
            id = "mis_classic_3",
            titleFa = "گرم‌کردن ذهن",
            descriptionFa = "۳ مرحله کلاسیک را حل کنید.",
            coinReward = 25,
            xpReward = 90,
            progress = totalClassicSolved,
            target = 3
        ),
        MissionDef(
            id = "mis_shop_explorer",
            titleFa = "آماده برای چالش",
            descriptionFa = "یک بسته یا راهنما از فروشگاه با سکه بخرید.",
            coinReward = 20,
            xpReward = 70,
            progress = if (save.stats.totalCoinsSpent > 0) 1 else 0,
            target = 1
        )
    )
}
