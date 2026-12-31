package com.example.game

// ─── 1. Crossword (جدول هوش) ─────────────────────────────────────────────────

data class CrosswordWord(
    val number: Int,
    val direction: String, // "ACROSS" or "DOWN"
    val row: Int,
    val col: Int,
    val answer: String,
    val clue: String
)

data class CrosswordLevel(
    val id: Int,
    val titleFa: String,
    val category: PuzzleCategory,
    val difficulty: Int,
    val rows: Int,
    val cols: Int,
    val words: List<CrosswordWord>,
    val reward: Int = 20
)

// ─── 2. Picture Puzzle (پازل تصویری) ─────────────────────────────────────────

enum class PicturePuzzleMode(val titleFa: String) {
    SLIDE("پازل اسلایدی"),
    SWAP("جابه‌جایی قطعات"),
    MISSING_PIECE("قطعه گمشده")
}

data class PicturePuzzleLevel(
    val id: Int,
    val titleFa: String,
    val themeKey: String,
    val mode: PicturePuzzleMode,
    val gridSize: Int, // 3, 4, or 5
    val difficulty: Int,
    val reward: Int = 18
)

// ─── 3. Maze (هزار تو) ───────────────────────────────────────────────────────

data class MazePos(val row: Int, val col: Int)

data class MazeLevel(
    val id: Int,
    val titleFa: String,
    val difficulty: Int,
    val rows: Int,
    val cols: Int,
    val grid: List<String>, // '#' wall, '.' path, 'S' start, 'E' exit, 'K' key, 'D' door
    val timeLimitSec: Int = 0, // 0 = untimed
    val reward: Int = 18
)

// ─── 4. Decoder (رمزگشا) ─────────────────────────────────────────────────────

enum class DecoderKind(val titleFa: String) {
    SEQUENCE("دنباله عددی"),
    MISSING_NUMBER("عدد گمشده"),
    CIPHER("رمز حروفی"),
    PATTERN("الگوی اشکال"),
    DEDUCTION("معمای استنتاجی"),
    GEOMETRY("الگوی هندسی")
}

data class DecoderLevel(
    val id: Int,
    val kind: DecoderKind,
    val difficulty: Int,
    val prompt: String,
    val tokens: List<String>, // Displayed sequence / code tokens
    val options: List<String>,
    val correctOptionIndex: Int,
    val explanation: String,
    val hint: String,
    val reward: Int = 15,
    val source: String = ""
)

// ─── 5. Trivia (دانستنی‌ها) ──────────────────────────────────────────────────

data class TriviaQuestion(
    val id: Int,
    val category: PuzzleCategory,
    val difficulty: Int,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val source: String = "",
    val referenceUrl: String = "",
    val imageKey: String = ""
)

// ─── Progression: Achievements & Missions ───────────────────────────────────

data class AchievementDef(
    val id: String,
    val titleFa: String,
    val descriptionFa: String,
    val coinReward: Int,
    val xpReward: Int,
    val progress: Int,
    val target: Int
) {
    val isUnlocked: Boolean get() = progress >= target
}

data class MissionDef(
    val id: String,
    val titleFa: String,
    val descriptionFa: String,
    val coinReward: Int,
    val xpReward: Int,
    val progress: Int,
    val target: Int
) {
    val isCompleted: Boolean get() = progress >= target
}
