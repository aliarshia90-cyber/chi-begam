package com.example.game

import androidx.compose.ui.graphics.Color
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

enum class ThemeMode(val titleFa: String, val subtitleFa: String) {
    DARK_GLASS("Dark Glass", "شیشه سرمه‌ای لوکس"),
    LIGHT_GLASS("Light Glass", "شیشه روشن یخی"),
    MIDNIGHT_PURPLE("Midnight Purple", "بنفش شبانه درخشان");

    companion object {
        fun fromLegacy(name: String): ThemeMode = when (name) {
            "LIGHT", "LIGHT_GLASS" -> LIGHT_GLASS
            "MIDNIGHT_PURPLE" -> MIDNIGHT_PURPLE
            else -> DARK_GLASS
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
    )
}

enum class HubGameId(
    val titleFa: String,
    val subtitleFa: String,
    val accentColor: Color,
    val badgeFa: String
) {
    HIDDEN_LETTERS("حروف پنهان", "چیدن حروف به‌هم‌ریخته", ModeHiddenPurple, "کلاسیک"),
    PICTURE_PHRASE("تصویر گویا", "حدس عبارت از روی نشانه‌ها", ModePictureTeal, "تصویری"),
    THREE_CLUES("سه سرنخ", "سفر به جواب با ۳ راهنما", ModeCluesAmber, "معمایی"),
    HYBRID("معمای ترکیبی", "تصویر + سرنخ + حروف", ModeHybridBlue, "ترکیبی"),
    CROSSWORD("جدول هوش", "جدول واقعی افقی و عمودی", ModeCrosswordRose, "جدید"),
    PICTURE_PUZZLE("پازل تصویری", "اسلایدی، جابه‌جایی و جورچین", ModePuzzleIndigo, "جدید"),
    MAZE("هزارتو و معماها", "اتاق‌های رازآلود و معماهای چندلایه", ModeMazeCyan, "بازسازی"),
    DECODER("رمزگشا", "دنباله‌ها، الگو و رمزها", ModeDecoderEmerald, "جدید"),
    TRIVIA("دانستنی‌ها", "۲۴ دسته علمی، فلسفی و عمومی", ModeTriviaGold, "جدید")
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
    // Alias kept for backwards compatibility with v1 JSON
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
    val themeMode: ThemeMode = ThemeMode.DARK_GLASS,
    val musicVolume: Float = 0.55f,
    val sfxVolume: Float = 0.85f,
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
    val lastPlayedHubGame: String = HubGameId.HIDDEN_LETTERS.name,
    val levelProgress: Map<Int, LevelProgress> = emptyMap(),
    val completedCrosswords: Set<Int> = emptySet(),
    val completedPuzzles: Set<Int> = emptySet(),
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
    val inventory: HintInventory = HintInventory(),
    val settings: GameSettings = GameSettings(),
    val completedDailyDates: Set<String> = emptySet(),
    val completedMysteryChambers: Set<Int> = emptySet(),
    val lastWheelSpinDate: String = "",
    val lastWheelSpinEpochMillis: Long = 0L,
    val wheelSpinCount: Int = 0,
    val ownedCosmetics: Set<String> = emptySet(),
    val equippedFrameId: String = "frame_default",
    val equippedEffectId: String = "fx_default",
    val equippedBackdropId: String = "bg_default",
    val stats: GameStats = GameStats()
) {
    val playerLevel: Int
        get() = (xp / CoinManager.config.xpPerPlayerLevel) + 1

    val xpInCurrentLevel: Int
        get() = xp % CoinManager.config.xpPerPlayerLevel

    companion object {
        const val CURRENT_SCHEMA_VERSION = 4
    }
}

sealed interface AppScreen {
    data class TabHost(val tab: MainTab) : AppScreen
    data class LevelSelect(val mode: GameMode) : AppScreen
    data class Gameplay(val levelId: Int, val isDaily: Boolean = false) : AppScreen
    data object CrosswordHub : AppScreen
    data class CrosswordPlay(val levelId: Int) : AppScreen
    data object PuzzleHub : AppScreen
    data class PuzzlePlay(val levelId: Int) : AppScreen
    data object MazeHub : AppScreen
    data class MazePlay(val levelId: Int) : AppScreen
    data object DecoderHub : AppScreen
    data class DecoderPlay(val levelId: Int) : AppScreen
    data object TriviaHub : AppScreen
    data class TriviaPlay(val category: PuzzleCategory?) : AppScreen
    data object Settings : AppScreen
    data object About : AppScreen
    data object LuckyWheel : AppScreen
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
