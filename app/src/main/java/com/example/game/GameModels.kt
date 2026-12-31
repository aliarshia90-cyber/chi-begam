package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AppFontChoice
import com.example.ui.theme.ModeCluesAmber
import com.example.ui.theme.ModeCluesAmberDark
import com.example.ui.theme.ModeCluesAmberSoft
import com.example.ui.theme.ModeCrosswordRose
import com.example.ui.theme.ModeDecoderEmerald
import com.example.ui.theme.ModeHiddenPurple
import com.example.ui.theme.ModeHiddenPurpleDark
import com.example.ui.theme.ModeHiddenPurpleSoft
import com.example.ui.theme.ModeHybridBlue
import com.example.ui.theme.ModeHybridBlueDark
import com.example.ui.theme.ModeHybridBlueSoft
import com.example.ui.theme.ModeMazeCyan
import com.example.ui.theme.ModePictureTeal
import com.example.ui.theme.ModePictureTealDark
import com.example.ui.theme.ModePictureTealSoft
import com.example.ui.theme.ModePuzzleIndigo
import com.example.ui.theme.ModeTriviaGold

/**
 * 5 genuinely distinct structural & visual themes for Hoosh-e Barandeh (هوش برنده).
 * Each theme changes layout, card geometry, button style, surface depth, and icons — not just colors.
 */
enum class ThemeMode(val titleFa: String, val subtitleFa: String) {
    CLASSIC("کلاسیک شاد", "رنگارنگ، بازی‌محور و پرانرژی"),
    MINIMAL("مینیمال", "خلوت، مرتب و مدرن"),
    GLASS("شیشه‌ای", "شفاف با عمق و نورپردازی"),
    NIGHT("شبانه نورانی", "تاریک با افکت‌های نئونی"),
    ADVENTURE("ماجراجویی", "حس کشف، نقشه و جایزه");

    companion object {
        fun fromLegacy(name: String): ThemeMode = when (name.uppercase()) {
            "CLASSIC" -> CLASSIC
            "MINIMAL", "LIGHT", "LIGHT_GLASS" -> MINIMAL
            "NIGHT", "MIDNIGHT_PURPLE" -> NIGHT
            "ADVENTURE" -> ADVENTURE
            "GLASS", "DARK", "DARK_GLASS" -> GLASS
            else -> CLASSIC
        }
    }
}

enum class GraphicsQuality(val titleFa: String) {
    LOW("کم (بهینه)"),
    MEDIUM("متوسط"),
    HIGH("بالا (درخشان)")
}

enum class DifficultyTier(val level: Int, val titleFa: String, val color: Color) {
    BEGINNER(1, "مبتدی", Color(0xFF22C55E)),
    EASY(2, "آسان", Color(0xFF14B8A6)),
    MEDIUM(3, "متوسط", Color(0xFF3B82F6)),
    HARD(4, "دشوار", Color(0xFF8B5CF6)),
    ADVANCED(5, "پیشرفته", Color(0xFFF59E0B)),
    PRO(6, "حرفه‌ای", Color(0xFFEC4899)),
    ELITE(7, "نخبگان", Color(0xFFEF4444));

    companion object {
        fun fromLevel(level: Int): DifficultyTier =
            entries.firstOrNull { it.level == level.coerceIn(1, 7) } ?: MEDIUM
    }
}

enum class MainTab(val titleFa: String) {
    HOME("خانه"),
    GAMES("بازی‌ها"),
    SHOP("فروشگاه"),
    REWARDS("جوایز"),
    PROFILE("پروفایل")
}

enum class GameMode(
    val titleFa: String,
    val subtitleFa: String,
    val totalCount: Int,
    val primaryColor: Color,
    val darkColor: Color,
    val softColor: Color
) {
    HIDDEN_LETTERS(
        titleFa = "حروف پنهان",
        subtitleFa = "چیدن حروف به‌هم‌ریخته عبارت",
        totalCount = 55,
        primaryColor = ModeHiddenPurple,
        darkColor = ModeHiddenPurpleDark,
        softColor = ModeHiddenPurpleSoft
    ),
    PICTURE_PHRASE(
        titleFa = "تصویر گویا",
        subtitleFa = "حدس عبارت از روی نشانه‌ها",
        totalCount = 45,
        primaryColor = ModePictureTeal,
        darkColor = ModePictureTealDark,
        softColor = ModePictureTealSoft
    ),
    THREE_CLUES(
        titleFa = "سه سرنخ",
        subtitleFa = "رسیدن به جواب با سه راهنما",
        totalCount = 55,
        primaryColor = ModeCluesAmber,
        darkColor = ModeCluesAmberDark,
        softColor = ModeCluesAmberSoft
    ),
    HYBRID(
        titleFa = "معمای ترکیبی",
        subtitleFa = "ترکیب تصویر، سرنخ و حروف",
        totalCount = 45,
        primaryColor = ModeHybridBlue,
        darkColor = ModeHybridBlueDark,
        softColor = ModeHybridBlueSoft
    ),

    // v7 arcade modes (own hubs/screens rather than the classic letter-wheel engine).
    MEMORY_MATCH(
        titleFa = "چالش حافظه",
        subtitleFa = "جفت‌سازی کارت‌های نمادین در سه سطح سختی",
        totalCount = 3,
        primaryColor = Color(0xFFA855F7),
        darkColor = Color(0xFF7E22CE),
        softColor = Color(0xFFE9D5FF)
    ),
    SPOT_DIFFERENCE(
        titleFa = "پیدا کردن تفاوت‌ها",
        subtitleFa = "یافتن تفاوت‌های پنهان دو تصویر با زمان محدود",
        totalCount = 12,
        primaryColor = Color(0xFF14B8A6),
        darkColor = Color(0xFF0F766E),
        softColor = Color(0xFFCCFBF1)
    ),
    BLITZ(
        titleFa = "مسابقه رکورد ۶۰ ثانیه",
        subtitleFa = "پاسخ سریع به سؤال‌های تأییدشده و شکستن رکورد",
        totalCount = 1,
        primaryColor = Color(0xFFF59E0B),
        darkColor = Color(0xFFB45309),
        softColor = Color(0xFFFDE68A)
    )
}

/**
 * Primary game hub entries for Hoosh-e Barandeh.
 * Word Connect is the new flagship core game; Sudoku 9x9 is added;
 * Maze/Labyrinth has been removed from primary navigation & menus.
 */
enum class HubGameId(
    val titleFa: String,
    val subtitleFa: String,
    val accentColor: Color,
    val badgeFa: String
) {
    WORD_CONNECT("اتصال حروف", "ساخت کلمات روی چرخ دایره‌ای", Color(0xFFF59E0B), "اصلی"),
    SUDOKU("سودوکو ۹×۹", "جداول سخت و چالشی با پاسخ یکتا", Color(0xFF0EA5E9), "جدید"),
    CROSSWORD("جدول کلمات", "جدول واقعی افقی و عمودی", ModeCrosswordRose, "روزنامه‌ای"),
    PICTURE_PUZZLE("پازل تصویری", "اسلایدی، جابه‌جایی و جورچین", ModePuzzleIndigo, "تصویری"),
    TRIVIA("اطلاعات عمومی", "۱۵+ موضوع علمی، تاریخی و فرهنگی", ModeTriviaGold, "مسابقه‌ای"),
    DECODER("رمزگشا", "دنباله‌ها، الگو و رمزها", ModeDecoderEmerald, "هوشی"),
    HIDDEN_LETTERS("حروف پنهان", "چیدن حروف عبارت‌ها", ModeHiddenPurple, "کلاسیک"),
    PICTURE_PHRASE("تصویر گویا", "حدس عبارت از نشانه‌ها", ModePictureTeal, "کلاسیک"),
    THREE_CLUES("سه سرنخ", "رسیدن به جواب با ۳ راهنما", ModeCluesAmber, "کلاسیک"),
    HYBRID("معمای ترکیبی", "تصویر + سرنخ + حروف", ModeHybridBlue, "کلاسیک"),
    MEMORY_MATCH("چالش حافظه", "جفت‌سازی کارت‌های نمادین با ۳ سختی", Color(0xFFA855F7), "جدید"),
    SPOT_DIFFERENCE("پیدا کردن تفاوت‌ها", "یافتن تفاوت‌های دو تصویر در زمان محدود", Color(0xFF14B8A6), "جدید"),
    BLITZ("مسابقه رکورد", "۶۰ ثانیه سؤال سریع و شکستن رکورد شخصی", Color(0xFFF59E0B), "جدید")
}

enum class PuzzleCategory(val titleFa: String) {
    PHYSICS("فیزیک"),
    CHEMISTRY("شیمی"),
    BIOLOGY("زیست‌شناسی"),
    ASTRONOMY("نجوم و فضا"),
    MATH("ریاضیات"),
    GEOMETRY("هندسه"),
    PHILOSOPHY("فلسفه"),
    LOGIC("منطق و استدلال"),
    PSYCHOLOGY("روان‌شناسی عمومی"),
    IRAN_HISTORY("تاریخ ایران"),
    WORLD_HISTORY("تاریخ جهان"),
    GEOGRAPHY("جغرافیا"),
    PERSIAN_LIT("ادبیات فارسی"),
    POETRY("شعر و شاعران"),
    PROVERB("ضرب‌المثل‌ها"),
    CULTURE_ART("فرهنگ و هنر"),
    CINEMA_MUSIC("سینما و موسیقی"),
    TECH_AI("فناوری و هوش مصنوعی"),
    INVENTIONS("اختراعات و دانشمندان"),
    GENERAL("اطلاعات عمومی"),
    VISUAL_RIDDLE("معماهای تصویری"),
    MATH_RIDDLE("معماهای ریاضی"),
    IQ("سؤالات هوش"),
    HUMOR("معماهای طنز"),
    IDIOM("اصطلاحات رایج");

    companion object {
        val ALL_24: List<PuzzleCategory> = listOf(
            PHYSICS, CHEMISTRY, BIOLOGY, ASTRONOMY, MATH, GEOMETRY,
            PHILOSOPHY, LOGIC, PSYCHOLOGY, IRAN_HISTORY, WORLD_HISTORY, GEOGRAPHY,
            PERSIAN_LIT, POETRY, PROVERB, CULTURE_ART, CINEMA_MUSIC, TECH_AI,
            INVENTIONS, GENERAL, VISUAL_RIDDLE, MATH_RIDDLE, IQ, HUMOR
        )
    }
}

data class VisualPanelData(
    val icon: String,
    val label: String,
    val colorHex: String,
    val connector: String = ""
)

data class LevelData(
    val id: Int,
    val mode: GameMode,
    val category: PuzzleCategory,
    val difficulty: Int,
    val question: String,
    val answer: String,
    val alternatives: List<String>,
    val clues: List<String>,
    val explanation: String = "",
    val source: String = "",
    val visuals: List<VisualPanelData> = emptyList(),
    val bonusVisual: VisualPanelData? = null,
    val reward: Int = CoinManager.DEFAULT_LEVEL_REWARD,
    val isDaily: Boolean = false
)

enum class HintType(
    val titleFa: String,
    val shortTitleFa: String,
    val descriptionFa: String
) {
    REVEAL_LETTER(
        titleFa = "نمایش یک حرف",
        shortTitleFa = "حرف کمکی",
        descriptionFa = "یکی از خانه‌های خالی پاسخ را به صورت خودکار پر می‌کند."
    ),
    REMOVE_EXTRAS(
        titleFa = "حذف حروف اضافی",
        shortTitleFa = "حذف اضافی",
        descriptionFa = "حروف اشتباه و اضافی صفحه‌کلید را کنار می‌زند."
    ),
    SHOW_CLUE(
        titleFa = "نمایش سرنخ / تصویر",
        shortTitleFa = "سرنخ کمکی",
        descriptionFa = "یک سرنخ یا تصویر کمکی جدید باز می‌کند."
    ),
    SKIP_LEVEL(
        titleFa = "رد کردن مرحله",
        shortTitleFa = "رد مرحله",
        descriptionFa = "پاسخ درست را نشان می‌دهد و مرحله را تکمیل می‌کند."
    );

    val coinCost: Int
        get() = when (this) {
            REVEAL_LETTER -> CoinManager.COST_REVEAL_LETTER
            REMOVE_EXTRAS -> CoinManager.COST_REMOVE_EXTRAS
            SHOW_CLUE -> CoinManager.COST_SHOW_CLUE
            SKIP_LEVEL -> CoinManager.COST_SKIP_LEVEL
        }
}

data class ShopBundle(
    val id: String,
    val titleFa: String,
    val subtitleFa: String,
    val coinCost: Int,
    val grants: Map<HintType, Int>,
    val badgeFa: String? = null
)

data class CoinLedgerEntry(
    val timestampMillis: Long,
    val delta: Int,
    val reasonFa: String,
    val balanceAfter: Int
)

data class LevelProgress(
    val levelId: Int,
    val completed: Boolean = false,
    val rewardClaimed: Boolean = false,
    val stars: Int = 0,
    val score: Int = 0,
    val attempts: Int = 0,
    val hintsUsed: Int = 0,
    val skipped: Boolean = false
)

data class HintInventory(
    val revealLetter: Int = 2,
    val removeExtras: Int = 1,
    val showClue: Int = 2,
    val skipLevel: Int = 0
) {
    fun countOf(type: HintType): Int = when (type) {
        HintType.REVEAL_LETTER -> revealLetter
        HintType.REMOVE_EXTRAS -> removeExtras
        HintType.SHOW_CLUE -> showClue
        HintType.SKIP_LEVEL -> skipLevel
    }

    fun add(type: HintType, amount: Int = 1): HintInventory = when (type) {
        HintType.REVEAL_LETTER -> copy(revealLetter = (revealLetter + amount).coerceAtLeast(0))
        HintType.REMOVE_EXTRAS -> copy(removeExtras = (removeExtras + amount).coerceAtLeast(0))
        HintType.SHOW_CLUE -> copy(showClue = (showClue + amount).coerceAtLeast(0))
        HintType.SKIP_LEVEL -> copy(skipLevel = (skipLevel + amount).coerceAtLeast(0))
    }

    fun consume(type: HintType): HintInventory? =
        if (countOf(type) > 0) add(type, -1) else null
}

data class GameSettings(
    val musicEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val masterMuted: Boolean = false,
    val vibrationEnabled: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.CLASSIC,
    val fontChoice: AppFontChoice = AppFontChoice.VAZIRMATN,
    val musicVolume: Float = 0.55f,
    val sfxVolume: Float = 0.85f,
    val uiVolume: Float = 0.70f,
    val graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
    val reduceAnimations: Boolean = false,
    val blurIntensity: Float = 0.70f,
    val animationIntensity: Float = 0.85f,
    val fontScale: Float = 1.0f,
    val showTimer: Boolean = true,
    val notificationsEnabled: Boolean = true
)

data class GameStats(
    val totalCorrect: Int = 0,
    val totalWrongAttempts: Int = 0,
    val totalHintsUsed: Int = 0,
    val totalNoHintWins: Int = 0,
    val totalCoinsEarned: Int = 0,
    val totalCoinsSpent: Int = 0,
    val totalScore: Int = 0,
    val triviaAnswered: Int = 0,
    val triviaCorrect: Int = 0,
    val triviaBestStreak: Int = 0,
    val triviaBestScore: Int = 0,
    val currentWinStreak: Int = 0,
    val bestWinStreak: Int = 0
)

data class SaveData(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val coins: Int = CoinManager.INITIAL_COINS,
    val xp: Int = 0,
    val lastPlayedLevelId: Int = 1,
    val lastPlayedHubGame: String = HubGameId.WORD_CONNECT.name,
    val levelProgress: Map<Int, LevelProgress> = emptyMap(),
    val completedWordConnect: Set<Int> = emptySet(),
    val completedSudokus: Set<Int> = emptySet(),
    val savedSudokuJson: String = "",
    // Per-level autosave for the 4 classic phrase modes (levelId -> ClassicSessionCodec JSON)
    val savedClassicSessions: Map<Int, String> = emptyMap(),
    val completedCrosswords: Set<Int> = emptySet(),
    val savedCrosswords: Map<Int, String> = emptyMap(),
    val completedPuzzles: Set<Int> = emptySet(),
    // Preserved silently for backward compatibility with v1-v4 saves (no data loss)
    val completedMazes: Set<Int> = emptySet(),
    val completedDecoders: Set<Int> = emptySet(),
    val completedTriviaSets: Set<String> = emptySet(),
    val claimedAchievements: Set<String> = emptySet(),
    val claimedMissions: Set<String> = emptySet(),
    val claimedCategoryRewards: Set<String> = emptySet(),
    val lastDailyRewardDate: String = "",
    val lastChestOpenDate: String = "",
    val dailyLoginStreak: Int = 0,
    val adsRemoved: Boolean = false,
    val transactions: List<BillingTransactionRecord> = emptyList(),
    val coinLedger: List<CoinLedgerEntry> = emptyList(),
    val inventory: HintInventory = HintInventory(),
    val settings: GameSettings = GameSettings(),
    val completedDailyDates: Set<String> = emptySet(),
    // Legacy preserved field (not shown in primary menu)
    val completedMysteryChambers: Set<Int> = emptySet(),
    val lastWheelSpinDate: String = "",
    val lastWheelSpinEpochMillis: Long = 0L,
    val wheelSpinCount: Int = 0,
    val ownedCosmetics: Set<String> = emptySet(),
    val equippedFrameId: String = "frame_default",
    val equippedEffectId: String = "fx_default",
    val equippedBackdropId: String = "bg_default",
    val equippedAvatarId: String = "avatar_default",
    // v7: new arcade modes progress & personal bests
    val memoryBestMoves: Map<Int, Int> = emptyMap(),
    val memoryBestScores: Map<Int, Int> = emptyMap(),
    val differenceCompleted: Set<Int> = emptySet(),
    val differenceBestScores: Map<Int, Int> = emptyMap(),
    val blitzBestScore: Int = 0,
    val blitzBestCorrect: Int = 0,
    val blitzGamesPlayed: Int = 0,
    val dailyBlitzBestScore: Int = 0,
    val dailyBlitzDate: String = "",
    val stats: GameStats = GameStats()
) {
    val playerLevel: Int
        get() = (xp / CoinManager.config.xpPerPlayerLevel) + 1

    val xpInCurrentLevel: Int
        get() = xp % CoinManager.config.xpPerPlayerLevel

    fun appendLedger(delta: Int, reasonFa: String, nowMillis: Long = System.currentTimeMillis()): List<CoinLedgerEntry> {
        if (delta == 0) return coinLedger
        val entry = CoinLedgerEntry(
            timestampMillis = nowMillis,
            delta = delta,
            reasonFa = reasonFa,
            balanceAfter = coins
        )
        return (listOf(entry) + coinLedger).take(60)
    }

    companion object {
        const val CURRENT_SCHEMA_VERSION = 7
    }
}

sealed interface AppScreen {
    data class TabHost(val tab: MainTab) : AppScreen
    data class LevelSelect(val mode: GameMode) : AppScreen
    data class Gameplay(val levelId: Int, val isDaily: Boolean = false) : AppScreen
    data object WordConnectHub : AppScreen
    data class WordConnectPlay(val stageId: Int) : AppScreen
    data object SudokuHub : AppScreen
    data class SudokuPlay(val puzzleId: Int, val resumeSaved: Boolean = false) : AppScreen
    data object CrosswordHub : AppScreen
    data class CrosswordPlay(val levelId: Int) : AppScreen
    data object PuzzleHub : AppScreen
    data class PuzzlePlay(val levelId: Int) : AppScreen
    data object DecoderHub : AppScreen
    data class DecoderPlay(val levelId: Int) : AppScreen
    data object TriviaHub : AppScreen
    data class TriviaPlay(val category: PuzzleCategory?, val packId: String? = null) : AppScreen
    data object Settings : AppScreen
    data object About : AppScreen
    data object LuckyWheel : AppScreen
    data object MemoryHub : AppScreen
    data class MemoryPlay(val difficultyIndex: Int) : AppScreen
    data object DifferenceHub : AppScreen
    data class DifferencePlay(val stageId: Int) : AppScreen
    data object BlitzPlay : AppScreen
}

data class LetterTile(
    val id: Int,
    val letter: String,
    val isExtra: Boolean,
    val isRemoved: Boolean = false,
    val isSelected: Boolean = false
)

data class AnswerSlot(
    val globalIndex: Int,
    val wordIndex: Int,
    val indexInWord: Int,
    val expectedLetter: String,
    val placedTileId: Int? = null,
    val placedLetter: String? = null,
    val isLockedHint: Boolean = false
)
