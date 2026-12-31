package com.example.game

object RewardsManager {

    const val DAILY_LOGIN_REWARD = 15
    const val CHEST_BASE_COINS = 25
    const val CHEST_BONUS_XP = 60

    fun computeAchievements(save: SaveData, totalClassicSolved: Int, totalStars: Int): List<AchievementDef> {
        val totalAll = totalClassicSolved +
            save.completedWordConnect.size +
            save.completedSudokus.size +
            save.completedCrosswords.size +
            save.completedPuzzles.size +
            save.completedDecoders.size
        return listOf(
            AchievementDef(
                id = "ach_first_win",
                titleFa = "شروع درخشان",
                descriptionFa = "نخستین معما یا مرحله خود را با موفقیت حل کنید.",
                coinReward = 20,
                xpReward = 80,
                progress = totalAll.coerceAtMost(1),
                target = 1
            ),
            AchievementDef(
                id = "ach_wc_5",
                titleFa = "کلمه‌ساز چیره‌دست",
                descriptionFa = "۵ مرحله از بازی اصلی اتصال حروف را کامل کنید.",
                coinReward = 45,
                xpReward = 150,
                progress = save.completedWordConnect.size,
                target = 5
            ),
            AchievementDef(
                id = "ach_wc_15",
                titleFa = "استاد اتصال حروف",
                descriptionFa = "۱۵ مرحله از بازی اتصال حروف را فتح کنید.",
                coinReward = 90,
                xpReward = 280,
                progress = save.completedWordConnect.size,
                target = 15
            ),
            AchievementDef(
                id = "ach_sudoku_3",
                titleFa = "معمار اعداد",
                descriptionFa = "۳ جدول سودوکو ۹×۹ را با موفقیت حل کنید.",
                coinReward = 65,
                xpReward = 220,
                progress = save.completedSudokus.size,
                target = 3
            ),
            AchievementDef(
                id = "ach_crossword_5",
                titleFa = "جدول‌باز حرفه‌ای",
                descriptionFa = "۵ جدول کلمات متقاطع را کامل کنید.",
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
                descriptionFa = "به ۲۵ سؤال اطلاعات عمومی پاسخ درست بدهید.",
                coinReward = 65,
                xpReward = 220,
                progress = save.stats.triviaCorrect,
                target = 25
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
                id = "ach_daily_7",
                titleFa = "وفادار هفتگی",
                descriptionFa = "۷ چالش روزانه آفلاین را تکمیل کنید.",
                coinReward = 80,
                xpReward = 260,
                progress = save.completedDailyDates.size,
                target = 7
            ),
            AchievementDef(
                id = "ach_memory_3",
                titleFa = "حافظهٔ فولادی",
                descriptionFa = "هر سه سطح چالش حافظه (آسان، متوسط، سخت) را کامل کنید.",
                coinReward = 60,
                xpReward = 210,
                progress = save.memoryBestMoves.size,
                target = 3
            ),
            AchievementDef(
                id = "ach_difference_4",
                titleFa = "چشم تیزبین",
                descriptionFa = "۴ صحنهٔ پیدا کردن تفاوت‌ها را کامل کنید.",
                coinReward = 65,
                xpReward = 220,
                progress = save.differenceCompleted.size,
                target = 4
            ),
            AchievementDef(
                id = "ach_blitz_5",
                titleFa = "برق‌آسا",
                descriptionFa = "۵ بار در مسابقهٔ رکورد ۶۰ ثانیه شرکت کنید.",
                coinReward = 55,
                xpReward = 200,
                progress = save.blitzGamesPlayed,
                target = 5
            ),
            AchievementDef(
                id = "ach_blitz_500",
                titleFa = "ذهن درخشان",
                descriptionFa = "در یک مسابقهٔ ۶۰ ثانیه‌ای به ۵۰۰ امتیاز برسید.",
                coinReward = 90,
                xpReward = 300,
                progress = save.blitzBestScore,
                target = 500
            )
        )
    }

    fun computeMissions(save: SaveData, totalClassicSolved: Int): List<MissionDef> = listOf(
        MissionDef(
            id = "mis_wc_daily",
            titleFa = "مأموریت روزانه: چرخ حروف",
            descriptionFa = "حداقل ۲ مرحله از اتصال حروف را کامل کنید.",
            coinReward = 30,
            xpReward = 100,
            progress = save.completedWordConnect.size,
            target = 2
        ),
        MissionDef(
            id = "mis_all_rounder",
            titleFa = "ماجراجوی چندبعدی",
            descriptionFa = "در حداقل ۴ بخش مختلف (اتصال حروف، سودوکو، جدول، پازل، رمزگشا، دانستنی، حافظه، تفاوت‌ها یا رکورد ۶۰ ثانیه) امتیاز بگیرید.",
            coinReward = 55,
            xpReward = 170,
            progress = listOf(
                save.completedWordConnect.isNotEmpty(),
                save.completedSudokus.isNotEmpty(),
                save.completedCrosswords.isNotEmpty(),
                save.completedPuzzles.isNotEmpty(),
                save.completedDecoders.isNotEmpty(),
                save.stats.triviaCorrect > 0,
                save.memoryBestMoves.isNotEmpty(),
                save.differenceCompleted.isNotEmpty(),
                save.blitzGamesPlayed > 0
            ).count { it },
            target = 4
        ),
        MissionDef(
            id = "mis_streak_5",
            titleFa = "رگبار اطلاعات عمومی",
            descriptionFa = "به ۵ سؤال پشت سر هم در دانستنی‌ها درست جواب دهید.",
            coinReward = 35,
            xpReward = 120,
            progress = save.stats.triviaBestStreak,
            target = 5
        ),
        MissionDef(
            id = "mis_weekly_sudoku",
            titleFa = "مأموریت هفتگی: سودوکو",
            descriptionFa = "۲ جدول سودوکو ۹×۹ را بدون رها کردن به پایان برسانید.",
            coinReward = 70,
            xpReward = 210,
            progress = save.completedSudokus.size,
            target = 2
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
            descriptionFa = "یک راهنما یا آیتم از فروشگاه با سکه تهیه کنید.",
            coinReward = 20,
            xpReward = 70,
            progress = if (save.stats.totalCoinsSpent > 0) 1 else 0,
            target = 1
        )
    )
}
