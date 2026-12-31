package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class VictoryInfo(
    val level: LevelData,
    val rewardEarned: Int,
    val stars: Int,
    val score: Int,
    val xpEarned: Int = 0,
    val streakBonusCoins: Int = 0,
    val levelUpBonusCoins: Int = 0,
    val leveledUp: Boolean = false,
    val wasAlreadyClaimed: Boolean,
    val wasSkipped: Boolean,
    val hasNextLevel: Boolean
)

data class GameplayState(
    val level: LevelData,
    val slots: List<AnswerSlot>,
    val tiles: List<LetterTile>,
    val typedAnswer: String = "",
    val useKeyboardMode: Boolean = false,
    val revealedClueCount: Int = 0,
    val bonusVisualUnlocked: Boolean = false,
    val extrasRemoved: Boolean = false,
    val wrongShakeTrigger: Int = 0,
    val wrongMessage: String? = null,
    val infoBanner: String? = null,
    val hintsUsedThisAttempt: Int = 0,
    val wrongAttemptsThisRun: Int = 0,
    val startedAtMillis: Long = System.currentTimeMillis(),
    val victory: VictoryInfo? = null
)

data class GameUiState(
    val currentScreen: AppScreen = AppScreen.TabHost(MainTab.HOME),
    val backStack: List<AppScreen> = emptyList(),
    val saveData: SaveData = SaveData(),
    val dailyDateKey: String = "",
    val dailyLevel: LevelData? = null,
    val dailyCompletedToday: Boolean = false,
    val billingState: BillingState = BillingState.Idle,
    val storeProducts: List<StoreProduct> = CafeBazaarBillingManager.DEFAULT_CATALOG,
    val gameplay: GameplayState? = null,
    val toastMessage: String? = null,
    val toastIsError: Boolean = false
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    val levelManager = LevelManager(application)
    val proRepo = ProContentRepository(application)
    private val saveManager = SaveManager(application)
    val audioManager = AudioManager(application)
    private val billingManager: BillingGateway = CafeBazaarBillingManager(application)
    private var classicPersistJob: Job? = null

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    init {
        val todayKey = levelManager.todayDateKey()
        val rawLoaded = saveManager.load()
        val loaded = pruneClassicSessions(rawLoaded, todayKey)
        if (loaded !== rawLoaded) saveManager.save(loaded)
        audioManager.applySettings(loaded.settings)
        audioManager.setTheme(MusicTheme.HOME)
        if (loaded.settings.musicEnabled) {
            audioManager.startBackgroundMusic()
        }
        billingManager.connect()
        val daily = levelManager.getDailyLevel()
        _uiState.value = GameUiState(
            currentScreen = AppScreen.TabHost(MainTab.HOME),
            saveData = loaded,
            dailyDateKey = todayKey,
            dailyLevel = daily,
            dailyCompletedToday = loaded.completedDailyDates.contains(todayKey),
            billingState = billingManager.state,
            storeProducts = billingManager.products
        )
    }

    fun hasMigrationBackup(): Boolean = saveManager.hasBackupFile()

    // ─── Classic phrase modes: autosave & resume ──────────────────────────────

    private fun elapsedOf(gp: GameplayState): Long =
        (System.currentTimeMillis() - gp.startedAtMillis).coerceAtLeast(0L)

    /**
     * Persists the current classic board (slots, tiles, clues, typed answer, timer)
     * so the player can leave mid-level and resume exactly where they stopped.
     */
    private fun persistClassicSession(gp: GameplayState, debounceMillis: Long = 0L) {
        if (gp.victory != null) return
        val snapshot = ClassicSessionSnapshot(
            levelId = gp.level.id,
            isDaily = gp.level.isDaily,
            dateKey = levelManager.todayDateKey(),
            slots = gp.slots,
            tiles = gp.tiles,
            typedAnswer = gp.typedAnswer,
            useKeyboardMode = gp.useKeyboardMode,
            revealedClueCount = gp.revealedClueCount,
            bonusVisualUnlocked = gp.bonusVisualUnlocked,
            extrasRemoved = gp.extrasRemoved,
            hintsUsedThisAttempt = gp.hintsUsedThisAttempt,
            wrongAttemptsThisRun = gp.wrongAttemptsThisRun,
            elapsedMillis = elapsedOf(gp),
            savedAtMillis = System.currentTimeMillis()
        )
        val json = ClassicSessionCodec.encode(snapshot)
        val write: () -> Unit = {
            val current = _uiState.value.saveData
            if (current.savedClassicSessions[gp.level.id] != json) {
                val updated = current.copy(
                    savedClassicSessions = current.savedClassicSessions + (gp.level.id to json)
                )
                saveManager.save(updated)
                _uiState.update { it.copy(saveData = updated) }
            }
        }
        if (debounceMillis > 0L) {
            classicPersistJob?.cancel()
            classicPersistJob = viewModelScope.launch {
                delay(debounceMillis)
                write()
            }
        } else {
            classicPersistJob?.cancel()
            classicPersistJob = null
            write()
        }
    }

    private fun clearClassicSession(levelId: Int, saveData: SaveData): SaveData {
        if (saveData.savedClassicSessions.isEmpty()) return saveData
        val next = saveData.savedClassicSessions - levelId
        return if (next.size == saveData.savedClassicSessions.size) saveData else saveData.copy(savedClassicSessions = next)
    }

    /** Drops stale / corrupt / already-completed classic sessions once at startup. */
    private fun pruneClassicSessions(save: SaveData, todayKey: String): SaveData {
        if (save.savedClassicSessions.isEmpty()) return save
        val cleaned = save.savedClassicSessions.filterValues { raw ->
            val session = ClassicSessionCodec.decode(raw) ?: return@filterValues false
            if (!session.hasProgress) return@filterValues false
            if (!session.isValidFor(todayKey)) return@filterValues false
            val level = levelManager.getLevelById(session.levelId) ?: return@filterValues false
            if (level.isDaily != session.isDaily) return@filterValues false
            if (!level.isDaily && save.levelProgress[level.id]?.completed == true) return@filterValues false
            true
        }
        return if (cleaned == save.savedClassicSessions) save else save.copy(savedClassicSessions = cleaned)
    }

    /** Returns the saved session only when it is still safe to restore for this level. */
    private fun pendingClassicSession(level: LevelData): ClassicSessionSnapshot? {
        val raw = _uiState.value.saveData.savedClassicSessions[level.id] ?: return null
        val session = ClassicSessionCodec.decode(raw) ?: return null
        if (session.levelId != level.id || !session.hasProgress) return null
        if (session.isDaily != level.isDaily) return null
        if (!session.isValidFor(levelManager.todayDateKey())) return null

        val (freshSlots, freshTiles) = levelManager.buildTileBoard(level)
        if (freshSlots.size != session.slots.size || freshTiles.size != session.tiles.size) return null
        if (freshSlots.indices.any { i ->
                PersianText.normalizeForMatch(freshSlots[i].expectedLetter) !=
                    PersianText.normalizeForMatch(session.slots[i].expectedLetter)
            }) return null
        val freshLetters = freshTiles.map { PersianText.normalizeForMatch(it.letter) }.sorted()
        val savedLetters = session.tiles.map { PersianText.normalizeForMatch(it.letter) }.sorted()
        if (freshLetters != savedLetters) return null
        val tileIds = session.tiles.map { it.id }.toSet()
        if (session.slots.any { it.placedTileId != null && it.placedTileId !in tileIds }) return null
        return session
    }

    /** Builds the gameplay state for a level, restoring an autosaved session when available. */
    private fun gameplayForLevel(level: LevelData): Pair<GameplayState, Boolean> {
        val session = pendingClassicSession(level)
        if (session != null) {
            val startedAt = System.currentTimeMillis() - session.elapsedMillis
            val restored = GameplayState(
                level = level,
                slots = session.slots,
                tiles = session.tiles,
                typedAnswer = session.typedAnswer,
                useKeyboardMode = session.useKeyboardMode,
                revealedClueCount = session.revealedClueCount,
                bonusVisualUnlocked = session.bonusVisualUnlocked,
                extrasRemoved = session.extrasRemoved,
                hintsUsedThisAttempt = session.hintsUsedThisAttempt,
                wrongAttemptsThisRun = session.wrongAttemptsThisRun,
                startedAtMillis = startedAt
            )
            return restored to true
        }
        val (slots, tiles) = levelManager.buildTileBoard(level)
        val initialClues = when (level.mode) {
            GameMode.THREE_CLUES, GameMode.HYBRID -> 1
            else -> 0
        }
        return GameplayState(
            level = level,
            slots = slots,
            tiles = tiles,
            revealedClueCount = initialClues
        ) to false
    }

    fun onAppResumed() {
        val settings = _uiState.value.saveData.settings
        if (settings.musicEnabled && settings.musicVolume > 0.01f) {
            audioManager.startBackgroundMusic()
        }
        refreshDailyState()
    }

    fun onAppPaused() {
        _uiState.value.gameplay?.let { gp ->
            if (gp.victory == null) persistClassicSession(gp)
        }
        audioManager.stopBackgroundMusic()
    }

    override fun onCleared() {
        billingManager.disconnect()
        audioManager.release()
        super.onCleared()
    }

    private fun refreshDailyState() {
        val todayKey = levelManager.todayDateKey()
        val daily = levelManager.getDailyLevel()
        _uiState.update { state ->
            state.copy(
                dailyDateKey = todayKey,
                dailyLevel = daily,
                dailyCompletedToday = state.saveData.completedDailyDates.contains(todayKey)
            )
        }
    }

    private fun updateMusicForScreen(screen: AppScreen) {
        val theme = when (screen) {
            is AppScreen.TabHost -> when (screen.tab) {
                MainTab.SHOP -> MusicTheme.SHOP
                else -> MusicTheme.HOME
            }
            AppScreen.WordConnectHub -> MusicTheme.WORD_CONNECT_CALM
            is AppScreen.WordConnectPlay -> {
                val stage = WordConnectEngine.STAGES.firstOrNull { it.id == screen.stageId }
                WordConnectEngine.musicThemeForDifficulty(stage?.difficulty ?: 1)
            }
            AppScreen.SudokuHub, is AppScreen.SudokuPlay -> MusicTheme.SUDOKU
            is AppScreen.Gameplay, is AppScreen.LevelSelect -> MusicTheme.CLASSIC_GAME
            AppScreen.CrosswordHub, is AppScreen.CrosswordPlay -> MusicTheme.CROSSWORD
            AppScreen.PuzzleHub, is AppScreen.PuzzlePlay -> MusicTheme.PUZZLE
            AppScreen.DecoderHub, is AppScreen.DecoderPlay -> MusicTheme.DECODER
            AppScreen.TriviaHub, is AppScreen.TriviaPlay -> MusicTheme.TRIVIA
            AppScreen.Settings, AppScreen.About -> MusicTheme.HOME
            AppScreen.LuckyWheel -> MusicTheme.LUCKY_WHEEL
            AppScreen.MemoryHub, is AppScreen.MemoryPlay -> MusicTheme.PUZZLE
            AppScreen.DifferenceHub, is AppScreen.DifferencePlay -> MusicTheme.DECODER
            AppScreen.BlitzPlay -> MusicTheme.TRIVIA
        }
        audioManager.setTheme(theme)
    }

    fun selectTab(tab: MainTab) {
        audioManager.playButtonClick()
        val screen = AppScreen.TabHost(tab)
        updateMusicForScreen(screen)
        _uiState.update {
            it.copy(currentScreen = screen, backStack = emptyList(), gameplay = null)
        }
    }

    fun navigateTo(screen: AppScreen) {
        audioManager.playButtonClick()
        updateMusicForScreen(screen)
        _uiState.update { state ->
            state.copy(
                backStack = state.backStack + state.currentScreen,
                currentScreen = screen
            )
        }
    }

    fun navigateBack() {
        val active = _uiState.value.gameplay
        if (active != null && active.victory == null && _uiState.value.currentScreen is AppScreen.Gameplay) {
            persistClassicSession(active)
        }
        audioManager.playButtonClick()
        _uiState.update { state ->
            val previous = if (state.backStack.isEmpty()) AppScreen.TabHost(MainTab.HOME) else state.backStack.last()
            updateMusicForScreen(previous)
            state.copy(
                currentScreen = previous,
                backStack = if (state.backStack.isEmpty()) emptyList() else state.backStack.dropLast(1),
                gameplay = if (previous !is AppScreen.Gameplay) null else state.gameplay
            )
        }
    }

    fun goHome() {
        selectTab(MainTab.HOME)
    }

    fun openHubGame(gameId: HubGameId) {
        val updated = _uiState.value.saveData.copy(lastPlayedHubGame = gameId.name)
        saveManager.save(updated)
        _uiState.update { it.copy(saveData = updated) }

        when (gameId) {
            HubGameId.WORD_CONNECT -> navigateTo(AppScreen.WordConnectHub)
            HubGameId.SUDOKU -> navigateTo(AppScreen.SudokuHub)
            HubGameId.CROSSWORD -> navigateTo(AppScreen.CrosswordHub)
            HubGameId.PICTURE_PUZZLE -> navigateTo(AppScreen.PuzzleHub)
            HubGameId.TRIVIA -> navigateTo(AppScreen.TriviaHub)
            HubGameId.DECODER -> navigateTo(AppScreen.DecoderHub)
            HubGameId.HIDDEN_LETTERS -> navigateTo(AppScreen.LevelSelect(GameMode.HIDDEN_LETTERS))
            HubGameId.PICTURE_PHRASE -> navigateTo(AppScreen.LevelSelect(GameMode.PICTURE_PHRASE))
            HubGameId.THREE_CLUES -> navigateTo(AppScreen.LevelSelect(GameMode.THREE_CLUES))
            HubGameId.HYBRID -> navigateTo(AppScreen.LevelSelect(GameMode.HYBRID))
            HubGameId.MEMORY_MATCH -> navigateTo(AppScreen.MemoryHub)
            HubGameId.SPOT_DIFFERENCE -> navigateTo(AppScreen.DifferenceHub)
            HubGameId.BLITZ -> navigateTo(AppScreen.BlitzPlay)
        }
    }

    fun continueLastLevel() {
        val save = _uiState.value.saveData
        val todayKey = levelManager.todayDateKey()
        // Prefer the most recent in-progress classic level so a half-solved board is never lost.
        val resumeCandidates = save.savedClassicSessions.values
            .mapNotNull { ClassicSessionCodec.decode(it) }
            .filter { it.hasProgress && it.isValidFor(todayKey) }
            .sortedByDescending { it.savedAtMillis }
        for (session in resumeCandidates) {
            val level = levelManager.getLevelById(session.levelId) ?: continue
            if (level.isDaily) {
                if (session.dateKey != todayKey) continue
            } else {
                if (save.levelProgress[level.id]?.completed == true) continue
                if (!levelManager.isLevelUnlocked(level, save.levelProgress)) continue
            }
            if (pendingClassicSession(level) != null) {
                startLevel(level)
                return
            }
        }
        val candidate = levelManager.allLevels.firstOrNull {
            save.levelProgress[it.id]?.completed != true &&
                levelManager.isLevelUnlocked(it, save.levelProgress)
        } ?: levelManager.getLevelById(save.lastPlayedLevelId)
            ?: levelManager.allLevels.first()
        startLevel(candidate)
    }

    fun openDailyChallenge() {
        refreshDailyState()
        val daily = _uiState.value.dailyLevel ?: return
        startLevel(daily)
    }

    // ─── Classic 4 Modes Gameplay ────────────────────────────────────────────

    fun startLevel(level: LevelData) {
        if (!level.isDaily && !levelManager.isLevelUnlocked(level, _uiState.value.saveData.levelProgress)) {
            audioManager.playWrong()
            showToast("برای باز شدن این مرحله، ابتدا مرحله قبل را کامل کنید.", isError = true)
            return
        }
        audioManager.playLevelUnlock()
        audioManager.setTheme(MusicTheme.CLASSIC_GAME)
        classicPersistJob?.cancel()
        classicPersistJob = null
        val (gp, resumed) = gameplayForLevel(level)
        _uiState.update { state ->
            val updatedSave = if (!level.isDaily) {
                val base = state.saveData.copy(
                    lastPlayedLevelId = level.id,
                    lastPlayedHubGame = level.mode.name
                )
                (if (resumed) base else clearClassicSession(level.id, base)).also(saveManager::save)
            } else {
                (if (resumed) state.saveData else clearClassicSession(level.id, state.saveData)).also(saveManager::save)
            }
            state.copy(
                saveData = updatedSave,
                backStack = state.backStack + state.currentScreen,
                currentScreen = AppScreen.Gameplay(level.id, level.isDaily),
                gameplay = gp
            )
        }
        if (resumed) showToast("ادامه بازی از جایی که رها کردید!", isError = false)
    }

    fun startNextLevel() {
        val current = _uiState.value.gameplay?.level ?: return
        if (current.isDaily) {
            goHome()
            return
        }
        val next = levelManager.getNextLevel(current)
        if (next != null) {
            audioManager.playLevelUnlock()
            audioManager.setTheme(MusicTheme.CLASSIC_GAME)
            classicPersistJob?.cancel()
            classicPersistJob = null
            val (gp, resumed) = gameplayForLevel(next)
            _uiState.update { state ->
                val base = state.saveData.copy(lastPlayedLevelId = next.id)
                val updatedSave = (if (resumed) base else clearClassicSession(next.id, base)).also(saveManager::save)
                state.copy(
                    saveData = updatedSave,
                    currentScreen = AppScreen.Gameplay(next.id, false),
                    gameplay = gp
                )
            }
            if (resumed) showToast("ادامه بازی از جایی که رها کردید!", isError = false)
        } else {
            goHome()
        }
    }

    fun onTileClicked(tileId: Int) {
        val gp = _uiState.value.gameplay ?: return
        if (gp.victory != null) return
        val tile = gp.tiles.firstOrNull { it.id == tileId } ?: return
        if (tile.isRemoved || tile.isSelected) return
        val emptySlotIndex = gp.slots.indexOfFirst { it.placedLetter == null && !it.isLockedHint }
        if (emptySlotIndex == -1) return

        audioManager.playLetterTap()
        val newSlots = gp.slots.toMutableList()
        newSlots[emptySlotIndex] = newSlots[emptySlotIndex].copy(placedTileId = tile.id, placedLetter = tile.letter)
        val newTiles = gp.tiles.map { if (it.id == tileId) it.copy(isSelected = true) else it }
        val nextGp = gp.copy(slots = newSlots, tiles = newTiles, wrongMessage = null, infoBanner = null)
        _uiState.update { it.copy(gameplay = nextGp) }
        persistClassicSession(nextGp)
    }

    fun onSlotClicked(globalIndex: Int) {
        val gp = _uiState.value.gameplay ?: return
        if (gp.victory != null) return
        val slot = gp.slots.firstOrNull { it.globalIndex == globalIndex } ?: return
        if (slot.isLockedHint || slot.placedLetter == null) return

        audioManager.playLetterErase()
        val tileId = slot.placedTileId
        val newSlots = gp.slots.map {
            if (it.globalIndex == globalIndex) it.copy(placedTileId = null, placedLetter = null) else it
        }
        val newTiles = gp.tiles.map { if (it.id == tileId) it.copy(isSelected = false) else it }
        val nextGp = gp.copy(slots = newSlots, tiles = newTiles, wrongMessage = null)
        _uiState.update { it.copy(gameplay = nextGp) }
        persistClassicSession(nextGp)
    }

    fun onEraseLastLetter() {
        val gp = _uiState.value.gameplay ?: return
        if (gp.victory != null) return
        if (gp.useKeyboardMode) {
            if (gp.typedAnswer.isNotEmpty()) {
                audioManager.playLetterErase()
                val nextGp = gp.copy(typedAnswer = gp.typedAnswer.dropLast(1), wrongMessage = null)
                _uiState.update { it.copy(gameplay = nextGp) }
                persistClassicSession(nextGp)
            }
            return
        }
        val lastFilled = gp.slots.lastOrNull { it.placedLetter != null && !it.isLockedHint } ?: return
        onSlotClicked(lastFilled.globalIndex)
    }

    fun onClearAllLetters() {
        val gp = _uiState.value.gameplay ?: return
        if (gp.victory != null) return
        audioManager.playLetterErase()
        if (gp.useKeyboardMode) {
            val nextGp = gp.copy(typedAnswer = "", wrongMessage = null)
            _uiState.update { it.copy(gameplay = nextGp) }
            persistClassicSession(nextGp)
            return
        }
        val releasedIds = gp.slots.filter { !it.isLockedHint && it.placedTileId != null }.mapNotNull { it.placedTileId }.toSet()
        val newSlots = gp.slots.map { if (!it.isLockedHint) it.copy(placedTileId = null, placedLetter = null) else it }
        val newTiles = gp.tiles.map { if (it.id in releasedIds) it.copy(isSelected = false) else it }
        val nextGp = gp.copy(slots = newSlots, tiles = newTiles, wrongMessage = null)
        _uiState.update { it.copy(gameplay = nextGp) }
        persistClassicSession(nextGp)
    }

    fun toggleInputMode() {
        val gp = _uiState.value.gameplay ?: return
        if (gp.victory != null) return
        audioManager.playButtonClick()
        val nextGp = gp.copy(useKeyboardMode = !gp.useKeyboardMode, wrongMessage = null)
        _uiState.update { it.copy(gameplay = nextGp) }
        persistClassicSession(nextGp)
    }

    fun onTypedAnswerChanged(value: String) {
        val gp = _uiState.value.gameplay ?: return
        if (gp.victory != null) return
        val nextGp = gp.copy(typedAnswer = value, wrongMessage = null)
        _uiState.update { it.copy(gameplay = nextGp) }
        persistClassicSession(nextGp, debounceMillis = 600L)
    }

    fun submitAnswer() {
        val state = _uiState.value
        val gp = state.gameplay ?: return
        if (gp.victory != null) return

        val checkResult = if (gp.useKeyboardMode) {
            if (gp.typedAnswer.isBlank()) {
                _uiState.update { it.copy(gameplay = gp.copy(wrongMessage = "ابتدا پاسخ خود را بنویسید!")) }
                audioManager.playWrong()
                return
            }
            AnswerChecker.check(gp.typedAnswer, gp.level)
        } else {
            if (gp.slots.any { it.placedLetter.isNullOrEmpty() }) {
                _uiState.update {
                    it.copy(gameplay = gp.copy(wrongMessage = "لطفاً همه جایگاه‌های پاسخ را پر کنید.", wrongShakeTrigger = gp.wrongShakeTrigger + 1))
                }
                audioManager.playWrong()
                return
            }
            AnswerChecker.checkFromSlots(gp.slots, gp.level)
        }

        if (checkResult.isCorrect) {
            handleCorrectAnswer(gp, skipped = false)
        } else {
            audioManager.playWrong()
            val updatedSave = state.saveData.copy(
                stats = state.saveData.stats.copy(totalWrongAttempts = state.saveData.stats.totalWrongAttempts + 1)
            )
            val nextGp = gp.copy(
                wrongAttemptsThisRun = gp.wrongAttemptsThisRun + 1,
                wrongShakeTrigger = gp.wrongShakeTrigger + 1,
                wrongMessage = "دوباره امتحان کن! نزدیک شدی..."
            )
            _uiState.update {
                it.copy(
                    saveData = updatedSave,
                    gameplay = nextGp
                )
            }
            saveManager.save(updatedSave)
            persistClassicSession(nextGp)
        }
    }

    private fun handleCorrectAnswer(gp: GameplayState, skipped: Boolean) {
        val state = _uiState.value
        val prevLevel = state.saveData.playerLevel
        val level = gp.level
        val stars = when {
            skipped -> 1
            gp.hintsUsedThisAttempt == 0 && gp.wrongAttemptsThisRun == 0 -> 3
            gp.hintsUsedThisAttempt <= 1 && gp.wrongAttemptsThisRun <= 2 -> 2
            else -> 1
        }
        val elapsedSec = ((System.currentTimeMillis() - gp.startedAtMillis) / 1000L).toInt().coerceAtLeast(0)
        val useTimeBonus = !skipped && state.saveData.settings.showTimer
        val score = CoinManager.calculateLevelScore(
            difficulty = level.difficulty,
            hintsUsed = gp.hintsUsedThisAttempt,
            wrongAttempts = gp.wrongAttemptsThisRun,
            elapsedSec = elapsedSec,
            useTimeBonus = useTimeBonus,
            skipped = skipped
        )

        val wasAlreadyClaimed: Boolean
        val rewardEarned: Int
        val xpEarned: Int
        val streakBonus: Int
        val levelUpBonus: Int
        val leveledUp: Boolean
        val updatedSave: SaveData

        if (level.isDaily) {
            val todayKey = levelManager.todayDateKey()
            wasAlreadyClaimed = state.saveData.completedDailyDates.contains(todayKey)
            val baseDaily = if (skipped || wasAlreadyClaimed) 0 else level.reward
            xpEarned = if (skipped || wasAlreadyClaimed) 0 else CoinManager.calculateLevelXp(level.difficulty, stars, gp.hintsUsedThisAttempt, state.saveData.stats.currentWinStreak, false)
            val tempSave = if (skipped) state.saveData else CoinManager.grantDailyReward(state.saveData, todayKey, level.reward).let {
                it.copy(xp = it.xp + xpEarned)
            }
            val gainedLevels = (tempSave.playerLevel - prevLevel).coerceAtLeast(0)
            leveledUp = gainedLevels > 0
            levelUpBonus = gainedLevels * CoinManager.config.levelUpCoinBonus
            streakBonus = 0
            rewardEarned = baseDaily + levelUpBonus
            updatedSave = if (levelUpBonus > 0) tempSave.copy(
                coins = tempSave.coins + levelUpBonus,
                stats = tempSave.stats.copy(totalCoinsEarned = tempSave.stats.totalCoinsEarned + levelUpBonus)
            ) else tempSave
        } else {
            wasAlreadyClaimed = state.saveData.levelProgress[level.id]?.rewardClaimed == true
            if (skipped) {
                updatedSave = CoinManager.markLevelSkipped(state.saveData, level)
                rewardEarned = 0
                xpEarned = 0
                streakBonus = 0
                levelUpBonus = 0
                leveledUp = false
            } else {
                val breakdown = CoinManager.grantLevelRewardDetailed(state.saveData, level, stars, score, gp.hintsUsedThisAttempt)
                updatedSave = breakdown.saveData
                rewardEarned = breakdown.totalCoinsEarned
                xpEarned = breakdown.xpEarned
                streakBonus = breakdown.streakBonusCoins
                levelUpBonus = breakdown.levelUpBonusCoins
                leveledUp = breakdown.leveledUp
            }
        }

        classicPersistJob?.cancel()
        classicPersistJob = null
        val finalSave = clearClassicSession(level.id, updatedSave)
        saveManager.save(finalSave)
        audioManager.setTheme(MusicTheme.VICTORY)
        audioManager.playCorrect()
        if (leveledUp) {
            viewModelScope.launch {
                delay(380L)
                audioManager.playLevelUp()
                showToast("تبریک! به سطح ${PersianText.toPersianDigits(finalSave.playerLevel)} رسیدید (+${PersianText.toPersianDigits(levelUpBonus)} سکه)!", isError = false)
            }
        } else if (rewardEarned > 0) {
            viewModelScope.launch {
                delay(320L)
                audioManager.playCoin()
            }
        }

        val todayKey = levelManager.todayDateKey()
        val hasNext = !level.isDaily && levelManager.getNextLevel(level) != null
        _uiState.update {
            it.copy(
                saveData = finalSave,
                dailyCompletedToday = finalSave.completedDailyDates.contains(todayKey),
                gameplay = gp.copy(
                    wrongMessage = null,
                    victory = VictoryInfo(
                        level = level,
                        rewardEarned = rewardEarned,
                        stars = stars,
                        score = score,
                        xpEarned = xpEarned,
                        streakBonusCoins = streakBonus,
                        levelUpBonusCoins = levelUpBonus,
                        leveledUp = leveledUp,
                        wasAlreadyClaimed = wasAlreadyClaimed,
                        wasSkipped = skipped,
                        hasNextLevel = hasNext
                    )
                )
            )
        }
    }

    fun useHint(hintType: HintType) {
        val state = _uiState.value
        val gp = state.gameplay ?: return
        if (gp.victory != null) return

        when (hintType) {
            HintType.REVEAL_LETTER -> {
                if (gp.slots.none { !it.isLockedHint && (it.placedLetter == null || PersianText.normalizeForMatch(it.placedLetter) != PersianText.normalizeForMatch(it.expectedLetter)) }) {
                    showToast("همه حروف درست چیده شده‌اند!", isError = false)
                    return
                }
            }
            HintType.REMOVE_EXTRAS -> {
                if (gp.extrasRemoved || gp.tiles.none { it.isExtra && !it.isRemoved }) {
                    showToast("حرف اضافه‌ای برای حذف باقی نمانده است.", isError = false)
                    return
                }
            }
            HintType.SHOW_CLUE -> {
                val hasMoreClues = gp.revealedClueCount < gp.level.clues.size
                val hasLockedBonusVisual = gp.level.bonusVisual != null && !gp.bonusVisualUnlocked
                if (!hasMoreClues && !hasLockedBonusVisual) {
                    showToast("تمام سرنخ‌ها و تصویرهای کمکی باز شده‌اند.", isError = false)
                    return
                }
            }
            HintType.SKIP_LEVEL -> Unit
        }

        val purchase = HintManager.acquireHint(state.saveData, hintType)
        when (purchase) {
            is HintManager.PurchaseResult.InsufficientCoins -> {
                audioManager.playWrong()
                showToast("سکه کافی نیست! نیاز به ${PersianText.toPersianDigits(purchase.required)} سکه دارید.", isError = true)
            }
            is HintManager.PurchaseResult.Success -> {
                val updatedSave = purchase.updatedSave
                saveManager.save(updatedSave)
                audioManager.playHintUsed()
                val msgPrefix = if (purchase.usedInventory) "از موجودی راهنما استفاده شد!" else "${PersianText.toPersianDigits(purchase.coinsSpent)} سکه مصرف شد."
                when (hintType) {
                    HintType.REVEAL_LETTER -> applyRevealLetter(gp, updatedSave, msgPrefix)
                    HintType.REMOVE_EXTRAS -> applyRemoveExtras(gp, updatedSave, msgPrefix)
                    HintType.SHOW_CLUE -> applyShowClue(gp, updatedSave, msgPrefix)
                    HintType.SKIP_LEVEL -> {
                        _uiState.update { it.copy(saveData = updatedSave) }
                        handleCorrectAnswer(gp.copy(hintsUsedThisAttempt = gp.hintsUsedThisAttempt + 1), skipped = true)
                    }
                }
            }
        }
    }

    private fun applyRevealLetter(gp: GameplayState, updatedSave: SaveData, msg: String) {
        val targetSlot = gp.slots.firstOrNull { !it.isLockedHint && it.placedLetter == null }
            ?: gp.slots.firstOrNull {
                !it.isLockedHint && PersianText.normalizeForMatch(it.placedLetter.orEmpty()) != PersianText.normalizeForMatch(it.expectedLetter)
            } ?: return

        val mutableSlots = gp.slots.toMutableList()
        val mutableTiles = gp.tiles.toMutableList()
        val previousTileId = targetSlot.placedTileId
        if (previousTileId != null) {
            val prevIdx = mutableTiles.indexOfFirst { it.id == previousTileId }
            if (prevIdx >= 0) mutableTiles[prevIdx] = mutableTiles[prevIdx].copy(isSelected = false)
        }
        val expectedNorm = PersianText.normalizeForMatch(targetSlot.expectedLetter)
        var matchingTileIdx = mutableTiles.indexOfFirst {
            !it.isRemoved && !it.isSelected && PersianText.normalizeForMatch(it.letter) == expectedNorm
        }
        if (matchingTileIdx == -1) {
            val donorSlotIdx = mutableSlots.indexOfFirst {
                it.globalIndex != targetSlot.globalIndex && !it.isLockedHint &&
                    PersianText.normalizeForMatch(it.placedLetter.orEmpty()) == expectedNorm
            }
            if (donorSlotIdx >= 0) {
                val donorTileId = mutableSlots[donorSlotIdx].placedTileId
                mutableSlots[donorSlotIdx] = mutableSlots[donorSlotIdx].copy(placedTileId = null, placedLetter = null)
                matchingTileIdx = mutableTiles.indexOfFirst { it.id == donorTileId }
            }
        }
        val slotIdx = mutableSlots.indexOfFirst { it.globalIndex == targetSlot.globalIndex }
        val chosenTileId = if (matchingTileIdx >= 0) {
            mutableTiles[matchingTileIdx] = mutableTiles[matchingTileIdx].copy(isSelected = true)
            mutableTiles[matchingTileIdx].id
        } else null
        mutableSlots[slotIdx] = targetSlot.copy(placedTileId = chosenTileId, placedLetter = targetSlot.expectedLetter, isLockedHint = true)

        val nextGp = gp.copy(
            slots = mutableSlots,
            tiles = mutableTiles,
            useKeyboardMode = false,
            hintsUsedThisAttempt = gp.hintsUsedThisAttempt + 1,
            infoBanner = "یک حرف درست نمایان شد • $msg"
        )
        _uiState.update { it.copy(saveData = updatedSave, gameplay = nextGp) }
        persistClassicSession(nextGp)
    }

    private fun applyRemoveExtras(gp: GameplayState, updatedSave: SaveData, msg: String) {
        val extraTileIds = gp.tiles.filter { it.isExtra && !it.isRemoved }.map { it.id }.toSet()
        val newSlots = gp.slots.map {
            if (it.placedTileId in extraTileIds && !it.isLockedHint) it.copy(placedTileId = null, placedLetter = null) else it
        }
        val newTiles = gp.tiles.map { if (it.id in extraTileIds) it.copy(isRemoved = true, isSelected = false) else it }
        val nextGp = gp.copy(
            slots = newSlots,
            tiles = newTiles,
            extrasRemoved = true,
            hintsUsedThisAttempt = gp.hintsUsedThisAttempt + 1,
            infoBanner = "حروف اضافی حذف شدند • $msg"
        )
        _uiState.update { it.copy(saveData = updatedSave, gameplay = nextGp) }
        persistClassicSession(nextGp)
    }

    private fun applyShowClue(gp: GameplayState, updatedSave: SaveData, msg: String) {
        val unlockBonusVisualFirst = gp.level.bonusVisual != null && !gp.bonusVisualUnlocked
        val newClueCount = if (!unlockBonusVisualFirst) (gp.revealedClueCount + 1).coerceAtMost(gp.level.clues.size) else gp.revealedClueCount
        val bonusUnlocked = gp.bonusVisualUnlocked || unlockBonusVisualFirst
        val infoText = if (unlockBonusVisualFirst) "تصویر کمکی باز شد! • $msg" else "سرنخ شماره ${PersianText.toPersianDigits(newClueCount)} باز شد! • $msg"
        val nextGp = gp.copy(
            revealedClueCount = newClueCount,
            bonusVisualUnlocked = bonusUnlocked,
            hintsUsedThisAttempt = gp.hintsUsedThisAttempt + 1,
            infoBanner = infoText
        )
        _uiState.update { it.copy(saveData = updatedSave, gameplay = nextGp) }
        persistClassicSession(nextGp)
    }

    // ─── Word Connect & Sudoku 9x9 Core Game Actions ─────────────────────────

    fun recordWordConnectCompleted(stage: WordConnectStage, bonusFound: Int, hintsUsed: Int) {
        val state = _uiState.value
        val already = stage.id in state.saveData.completedWordConnect
        val bonusExtra = if (already) 0 else bonusFound * 2
        val coinGain = if (already) 0 else (stage.rewardCoins + bonusExtra)
        val xpGain = if (already) 0 else (stage.rewardXp + bonusFound * 5)
        val prevLevel = state.saveData.playerLevel
        val baseCoins = state.saveData.coins + coinGain
        val temp = state.saveData.copy(
            coins = baseCoins,
            xp = state.saveData.xp + xpGain,
            completedWordConnect = state.saveData.completedWordConnect + stage.id,
            stats = state.saveData.stats.copy(
                totalCorrect = state.saveData.stats.totalCorrect + if (already) 0 else 1,
                totalCoinsEarned = state.saveData.stats.totalCoinsEarned + coinGain,
                totalScore = state.saveData.stats.totalScore + if (already) 0 else (120 + stage.difficulty * 35),
                totalNoHintWins = state.saveData.stats.totalNoHintWins + if (!already && hintsUsed == 0) 1 else 0,
                currentWinStreak = state.saveData.stats.currentWinStreak + if (already) 0 else 1,
                bestWinStreak = maxOf(state.saveData.stats.bestWinStreak, state.saveData.stats.currentWinStreak + if (already) 0 else 1)
            )
        )
        val updated = if (coinGain > 0) {
            temp.copy(coinLedger = temp.appendLedger(coinGain, "اتصال حروف: ${stage.titleFa}"))
        } else temp
        persistWithLevelUpCheck(updated, prevLevel, coinGain, "مرحله «${stage.titleFa}» تکمیل شد!")
    }

    fun grantWordConnectBonusCoin(amount: Int, reasonFa: String) {
        if (amount <= 0) return
        val save = _uiState.value.saveData
        val next = save.copy(
            coins = save.coins + amount,
            xp = save.xp + 8,
            stats = save.stats.copy(totalCoinsEarned = save.stats.totalCoinsEarned + amount)
        )
        val withLedger = next.copy(coinLedger = next.appendLedger(amount, reasonFa))
        saveManager.save(withLedger)
        _uiState.update { it.copy(saveData = withLedger) }
    }

    fun spendWordConnectHint(): Boolean {
        val cost = CoinManager.COST_REVEAL_LETTER
        val save = _uiState.value.saveData
        val res = HintManager.acquireHint(save, HintType.REVEAL_LETTER)
        return when (res) {
            is HintManager.PurchaseResult.Success -> {
                val delta = res.updatedSave.coins - save.coins
                val finalSave = if (delta < 0) {
                    res.updatedSave.copy(coinLedger = res.updatedSave.appendLedger(delta, "راهنما در اتصال حروف"))
                } else res.updatedSave
                saveManager.save(finalSave)
                audioManager.playHintUsed()
                _uiState.update { it.copy(saveData = finalSave) }
                true
            }
            is HintManager.PurchaseResult.InsufficientCoins -> {
                audioManager.playWrong()
                showToast("سکه کافی نیست! نیاز به ${PersianText.toPersianDigits(cost)} سکه دارید.", isError = true)
                false
            }
        }
    }

    fun saveSudokuSession(encodedJson: String) {
        val current = _uiState.value.saveData
        if (current.savedSudokuJson == encodedJson) return
        val updated = current.copy(savedSudokuJson = encodedJson)
        saveManager.save(updated)
        _uiState.update { it.copy(saveData = updated) }
    }

    fun recordSudokuCompleted(puzzle: SudokuPuzzle, hintsUsed: Int, mistakes: Int, elapsedSec: Int) {
        val state = _uiState.value
        val already = puzzle.id in state.saveData.completedSudokus
        val coinGain = if (already) 0 else puzzle.rewardCoins
        val xpGain = if (already) 0 else puzzle.rewardXp
        val prevLevel = state.saveData.playerLevel
        val speedBonus = (600 - elapsedSec).coerceAtLeast(0) / 6
        val scoreGain = if (already) 0 else (260 + puzzle.difficulty.minScore + speedBonus - mistakes * 15).coerceAtLeast(100)
        val temp = state.saveData.copy(
            coins = state.saveData.coins + coinGain,
            xp = state.saveData.xp + xpGain,
            completedSudokus = state.saveData.completedSudokus + puzzle.id,
            savedSudokuJson = "",
            stats = state.saveData.stats.copy(
                totalCorrect = state.saveData.stats.totalCorrect + if (already) 0 else 1,
                totalCoinsEarned = state.saveData.stats.totalCoinsEarned + coinGain,
                totalScore = state.saveData.stats.totalScore + scoreGain,
                totalNoHintWins = state.saveData.stats.totalNoHintWins + if (!already && hintsUsed == 0) 1 else 0
            )
        )
        val updated = if (coinGain > 0) {
            temp.copy(coinLedger = temp.appendLedger(coinGain, "سودوکو: ${puzzle.titleFa}"))
        } else temp
        persistWithLevelUpCheck(updated, prevLevel, coinGain, "سودوکو «${puzzle.titleFa}» حل شد!")
    }

    fun spendSudokuHint(): Boolean {
        val cost = CoinManager.COST_REVEAL_LETTER
        val save = _uiState.value.saveData
        val res = HintManager.acquireHint(save, HintType.REVEAL_LETTER)
        return when (res) {
            is HintManager.PurchaseResult.Success -> {
                val delta = res.updatedSave.coins - save.coins
                val finalSave = if (delta < 0) {
                    res.updatedSave.copy(coinLedger = res.updatedSave.appendLedger(delta, "راهنما در سودوکو"))
                } else res.updatedSave
                saveManager.save(finalSave)
                audioManager.playHintUsed()
                _uiState.update { it.copy(saveData = finalSave) }
                true
            }
            is HintManager.PurchaseResult.InsufficientCoins -> {
                audioManager.playWrong()
                showToast("سکه کافی نیست! نیاز به ${PersianText.toPersianDigits(cost)} سکه دارید.", isError = true)
                false
            }
        }
    }

    fun saveCrosswordSession(levelId: Int, serializedEntries: String) {
        val current = _uiState.value.saveData
        val updatedMap = if (serializedEntries.isBlank()) {
            current.savedCrosswords - levelId
        } else {
            current.savedCrosswords + (levelId to serializedEntries)
        }
        val updated = current.copy(savedCrosswords = updatedMap)
        saveManager.save(updated)
        _uiState.update { it.copy(saveData = updated) }
    }

    // ─── Classic & Hub Games Completion & Reward Recording ─────────────────

    fun recordCrosswordCompleted(level: CrosswordLevel, hintsUsed: Int) {
        val state = _uiState.value
        val already = level.id in state.saveData.completedCrosswords
        val coinGain = if (already) 0 else level.reward
        val xpGain = if (already) 0 else 75
        val prevLevel = state.saveData.playerLevel
        val temp = state.saveData.copy(
            coins = state.saveData.coins + coinGain,
            xp = state.saveData.xp + xpGain,
            completedCrosswords = state.saveData.completedCrosswords + level.id,
            savedCrosswords = state.saveData.savedCrosswords - level.id,
            stats = state.saveData.stats.copy(
                totalCoinsEarned = state.saveData.stats.totalCoinsEarned + coinGain,
                totalScore = state.saveData.stats.totalScore + if (already) 0 else 160,
                totalNoHintWins = state.saveData.stats.totalNoHintWins + if (!already && hintsUsed == 0) 1 else 0
            )
        )
        val updated = if (coinGain > 0) {
            temp.copy(coinLedger = temp.appendLedger(coinGain, "جدول: ${level.titleFa}"))
        } else temp
        persistWithLevelUpCheck(updated, prevLevel, coinGain, "جدول کامل شد!")
    }

    fun recordPuzzleCompleted(level: PicturePuzzleLevel, moves: Int) {
        val state = _uiState.value
        val already = level.id in state.saveData.completedPuzzles
        val coinGain = if (already) 0 else level.reward
        val xpGain = if (already) 0 else 70
        val prevLevel = state.saveData.playerLevel
        val updated = state.saveData.copy(
            coins = state.saveData.coins + coinGain,
            xp = state.saveData.xp + xpGain,
            completedPuzzles = state.saveData.completedPuzzles + level.id,
            stats = state.saveData.stats.copy(
                totalCoinsEarned = state.saveData.stats.totalCoinsEarned + coinGain,
                totalScore = state.saveData.stats.totalScore + if (already) 0 else (200 - moves).coerceAtLeast(80)
            )
        )
        persistWithLevelUpCheck(updated, prevLevel, coinGain, "پازل با موفقیت تکمیل شد!")
    }

    fun recordMazeCompleted(level: MazeLevel) {
        val state = _uiState.value
        val already = level.id in state.saveData.completedMazes
        val coinGain = if (already) 0 else level.reward
        val xpGain = if (already) 0 else 70
        val prevLevel = state.saveData.playerLevel
        val updated = state.saveData.copy(
            coins = state.saveData.coins + coinGain,
            xp = state.saveData.xp + xpGain,
            completedMazes = state.saveData.completedMazes + level.id,
            stats = state.saveData.stats.copy(
                totalCoinsEarned = state.saveData.stats.totalCoinsEarned + coinGain,
                totalScore = state.saveData.stats.totalScore + if (already) 0 else 150
            )
        )
        persistWithLevelUpCheck(updated, prevLevel, coinGain, "راه خروج از هزارتو پیدا شد!")
    }

    fun recordMysteryChamberCompleted(
        chamber: MysteryChamber,
        stars: Int,
        score: Int,
        coinsEarned: Int
    ) {
        val state = _uiState.value
        val already = chamber.id in state.saveData.completedMysteryChambers
        val coinGain = if (already) 0 else coinsEarned
        val xpGain = if (already) 0 else chamber.rewardXp
        val prevLevel = state.saveData.playerLevel
        val updated = state.saveData.copy(
            coins = state.saveData.coins + coinGain,
            xp = state.saveData.xp + xpGain,
            completedMysteryChambers = state.saveData.completedMysteryChambers + chamber.id,
            completedMazes = state.saveData.completedMazes + chamber.id, // keeps legacy progress badges synced
            stats = state.saveData.stats.copy(
                totalCoinsEarned = state.saveData.stats.totalCoinsEarned + coinGain,
                totalScore = state.saveData.stats.totalScore + if (already) 0 else score,
                totalCorrect = state.saveData.stats.totalCorrect + if (already) 0 else 1,
                totalNoHintWins = state.saveData.stats.totalNoHintWins + if (!already && stars == 3) 1 else 0
            )
        )
        persistWithLevelUpCheck(updated, prevLevel, coinGain, "اتاق «${chamber.titleFa}» فتح شد!")
    }

    fun spendMysteryHint(cost: Int = CoinManager.COST_SHOW_CLUE): Boolean {
        val state = _uiState.value
        val remaining = CoinManager.spend(state.saveData.coins, cost)
        if (remaining == null) {
            audioManager.playWrong()
            showToast("سکه کافی نیست! نیاز به ${PersianText.toPersianDigits(cost)} سکه دارید.", isError = true)
            return false
        }
        val updated = state.saveData.copy(
            coins = remaining,
            stats = state.saveData.stats.copy(
                totalCoinsSpent = state.saveData.stats.totalCoinsSpent + cost,
                totalHintsUsed = state.saveData.stats.totalHintsUsed + 1
            )
        )
        saveManager.save(updated)
        audioManager.playHintUsed()
        _uiState.update { it.copy(saveData = updated) }
        return true
    }

    fun canSpinDailyWheel(): Boolean =
        LuckyWheelManager.canSpinToday(_uiState.value.saveData, levelManager.todayDateKey())

    fun spinDailyLuckyWheel(): WheelSpinResult? {
        val save = _uiState.value.saveData
        val today = levelManager.todayDateKey()
        if (!LuckyWheelManager.canSpinToday(save, today)) {
            audioManager.playWrong()
            val msg = if (LuckyWheelManager.isClockRollbackDetected(save, today)) {
                "تاریخ دستگاه نسبت به آخرین چرخش عقب‌تر است!"
            } else {
                "گردونه شانس امروز قبلاً چرخانده شده است."
            }
            showToast(msg, isError = true)
            return null
        }
        val prevLevel = save.playerLevel
        val idx = LuckyWheelManager.pickWeightedSegmentIndex()
        val result = LuckyWheelManager.applySpinResult(save, idx, today)
        saveManager.save(result.updatedSave)
        _uiState.update { it.copy(saveData = result.updatedSave) }
        if (result.updatedSave.playerLevel > prevLevel) {
            audioManager.playLevelUp()
        }
        return result
    }

    fun buyOrEquipCosmetic(item: ShopCosmeticItem) {
        val save = _uiState.value.saveData
        val owned = ShopCatalog.isOwned(save, item)
        if (owned) {
            val updated = when (item.category) {
                CosmeticCategory.FRAME -> save.copy(equippedFrameId = item.id)
                CosmeticCategory.EFFECT -> save.copy(equippedEffectId = item.id)
                CosmeticCategory.BACKDROP -> save.copy(equippedBackdropId = item.id)
                CosmeticCategory.THEME -> save.copy(
                    settings = save.settings.copy(themeMode = item.targetThemeMode ?: save.settings.themeMode)
                )
                CosmeticCategory.AVATAR -> save.copy(equippedAvatarId = item.id)
            }
            saveManager.save(updated)
            audioManager.playButtonClick()
            _uiState.update { it.copy(saveData = updated) }
            showToast("«${item.titleFa}» فعال شد!", isError = false)
            return
        }
        val remaining = CoinManager.spend(save.coins, item.coinCost)
        if (remaining == null) {
            audioManager.playWrong()
            showToast("سکه کافی نیست! نیاز به ${PersianText.toPersianDigits(item.coinCost)} سکه دارید.", isError = true)
            return
        }
        val withOwned = save.copy(
            coins = remaining,
            ownedCosmetics = save.ownedCosmetics + item.id,
            stats = save.stats.copy(totalCoinsSpent = save.stats.totalCoinsSpent + item.coinCost)
        )
        val equipped = when (item.category) {
            CosmeticCategory.FRAME -> withOwned.copy(equippedFrameId = item.id)
            CosmeticCategory.EFFECT -> withOwned.copy(equippedEffectId = item.id)
            CosmeticCategory.BACKDROP -> withOwned.copy(equippedBackdropId = item.id)
            CosmeticCategory.THEME -> withOwned.copy(
                settings = withOwned.settings.copy(themeMode = item.targetThemeMode ?: withOwned.settings.themeMode)
            )
            CosmeticCategory.AVATAR -> withOwned.copy(equippedAvatarId = item.id)
        }
        saveManager.save(equipped)
        audioManager.playPurchaseSuccess()
        _uiState.update { it.copy(saveData = equipped) }
        showToast("«${item.titleFa}» خریداری و فعال شد!", isError = false)
    }

    fun buyXpBoostPack(pack: XpBoostPack) {
        val save = _uiState.value.saveData
        val remaining = CoinManager.spend(save.coins, pack.coinCost)
        if (remaining == null) {
            audioManager.playWrong()
            showToast("سکه کافی نیست! نیاز به ${PersianText.toPersianDigits(pack.coinCost)} سکه دارید.", isError = true)
            return
        }
        val prevLevel = save.playerLevel
        val updated = save.copy(
            coins = remaining,
            xp = save.xp + pack.xpGrant,
            stats = save.stats.copy(totalCoinsSpent = save.stats.totalCoinsSpent + pack.coinCost)
        )
        val finalSave = if (updated.playerLevel > prevLevel) {
            val bonus = (updated.playerLevel - prevLevel) * CoinManager.config.levelUpCoinBonus
            updated.copy(
                coins = updated.coins + bonus,
                stats = updated.stats.copy(totalCoinsEarned = updated.stats.totalCoinsEarned + bonus)
            )
        } else updated
        saveManager.save(finalSave)
        audioManager.playPurchaseSuccess()
        if (finalSave.playerLevel > prevLevel) audioManager.playLevelUp()
        _uiState.update { it.copy(saveData = finalSave) }
        showToast("+${PersianText.toPersianDigits(pack.xpGrant)} امتیاز تجربه اضافه شد!", isError = false)
    }

    fun recordDecoderCompleted(level: DecoderLevel) {
        val state = _uiState.value
        val already = level.id in state.saveData.completedDecoders
        val coinGain = if (already) 0 else level.reward
        val xpGain = if (already) 0 else 65
        val prevLevel = state.saveData.playerLevel
        val updated = state.saveData.copy(
            coins = state.saveData.coins + coinGain,
            xp = state.saveData.xp + xpGain,
            completedDecoders = state.saveData.completedDecoders + level.id,
            stats = state.saveData.stats.copy(
                totalCoinsEarned = state.saveData.stats.totalCoinsEarned + coinGain,
                totalScore = state.saveData.stats.totalScore + if (already) 0 else 130
            )
        )
        persistWithLevelUpCheck(updated, prevLevel, coinGain, "رمز با موفقیت کشف شد!")
    }

    fun recordTriviaAnswer(correct: Boolean, currentStreak: Int, sessionScore: Int) {
        val state = _uiState.value
        val coinGain = if (correct) 4 else 0
        val xpGain = if (correct) 18 else 0
        val updated = state.saveData.copy(
            coins = state.saveData.coins + coinGain,
            xp = state.saveData.xp + xpGain,
            stats = state.saveData.stats.copy(
                triviaAnswered = state.saveData.stats.triviaAnswered + 1,
                triviaCorrect = state.saveData.stats.triviaCorrect + if (correct) 1 else 0,
                triviaBestStreak = maxOf(state.saveData.stats.triviaBestStreak, currentStreak),
                triviaBestScore = maxOf(state.saveData.stats.triviaBestScore, sessionScore),
                totalCoinsEarned = state.saveData.stats.totalCoinsEarned + coinGain,
                totalScore = state.saveData.stats.totalScore + if (correct) 25 else 0
            )
        )
        saveManager.save(updated)
        _uiState.update { it.copy(saveData = updated) }
        if (correct) audioManager.playCorrect() else audioManager.playWrong()
    }

    fun spendCrosswordHint(): Boolean {
        val res = HintManager.acquireHint(_uiState.value.saveData, HintType.REVEAL_LETTER)
        return when (res) {
            is HintManager.PurchaseResult.Success -> {
                saveManager.save(res.updatedSave)
                audioManager.playHintUsed()
                _uiState.update { it.copy(saveData = res.updatedSave) }
                true
            }
            is HintManager.PurchaseResult.InsufficientCoins -> {
                audioManager.playWrong()
                showToast("سکه کافی نیست! نیاز به ${PersianText.toPersianDigits(res.required)} سکه دارید.", isError = true)
                false
            }
        }
    }

    private fun persistWithLevelUpCheck(updated: SaveData, prevLevel: Int, coinGain: Int, msg: String) {
        val finalSave = if (updated.playerLevel > prevLevel) {
            val bonus = (updated.playerLevel - prevLevel) * CoinManager.config.levelUpCoinBonus
            updated.copy(
                coins = updated.coins + bonus,
                stats = updated.stats.copy(totalCoinsEarned = updated.stats.totalCoinsEarned + bonus)
            )
        } else updated
        saveManager.save(finalSave)
        _uiState.update { it.copy(saveData = finalSave) }
        audioManager.playPuzzleComplete()
        if (finalSave.playerLevel > prevLevel) {
            audioManager.playLevelUp()
            showToast("$msg • ارتقا به سطح ${PersianText.toPersianDigits(finalSave.playerLevel)}!", isError = false)
        } else if (coinGain > 0) {
            audioManager.playCoin()
            showToast("$msg (+${PersianText.toPersianDigits(coinGain)} سکه)", isError = false)
        } else {
            showToast(msg, isError = false)
        }
    }

    // ─── Rewards, Chest, Achievements & Missions ─────────────────────────────

    fun claimDailyLoginReward() {
        val today = levelManager.todayDateKey()
        val save = _uiState.value.saveData
        if (save.lastDailyRewardDate == today) {
            showToast("پاداش روزانه امروز قبلاً دریافت شده است.", isError = false)
            return
        }
        val prevLevel = save.playerLevel
        val temp = save.copy(
            coins = save.coins + RewardsManager.DAILY_LOGIN_REWARD,
            xp = save.xp + 40,
            lastDailyRewardDate = today,
            dailyLoginStreak = save.dailyLoginStreak + 1,
            stats = save.stats.copy(totalCoinsEarned = save.stats.totalCoinsEarned + RewardsManager.DAILY_LOGIN_REWARD)
        )
        val updated = temp.copy(coinLedger = temp.appendLedger(RewardsManager.DAILY_LOGIN_REWARD, "پاداش حضور روزانه"))
        saveManager.save(updated)
        _uiState.update { it.copy(saveData = updated) }
        audioManager.playCoin()
        if (updated.playerLevel > prevLevel) audioManager.playLevelUp()
        showToast("+${PersianText.toPersianDigits(RewardsManager.DAILY_LOGIN_REWARD)} سکه پاداش حضور روزانه دریافت شد!", isError = false)
    }

    fun openMysteryChest() {
        val today = levelManager.todayDateKey()
        val save = _uiState.value.saveData
        if (save.lastChestOpenDate == today) {
            showToast("صندوق جایزه امروز قبلاً باز شده است!", isError = false)
            return
        }
        val prevLevel = save.playerLevel
        val bonusHint = if (save.dailyLoginStreak % 2 == 0) HintType.REVEAL_LETTER else HintType.SHOW_CLUE
        val temp = save.copy(
            coins = save.coins + RewardsManager.CHEST_BASE_COINS,
            xp = save.xp + RewardsManager.CHEST_BONUS_XP,
            inventory = save.inventory.add(bonusHint, 1),
            lastChestOpenDate = today,
            stats = save.stats.copy(totalCoinsEarned = save.stats.totalCoinsEarned + RewardsManager.CHEST_BASE_COINS)
        )
        val updated = temp.copy(coinLedger = temp.appendLedger(RewardsManager.CHEST_BASE_COINS, "صندوق جایزه روزانه"))
        saveManager.save(updated)
        _uiState.update { it.copy(saveData = updated) }
        audioManager.playChestOpen()
        if (updated.playerLevel > prevLevel) audioManager.playLevelUp()
        showToast("صندوق باز شد! +${PersianText.toPersianDigits(RewardsManager.CHEST_BASE_COINS)} سکه و ۱ ${bonusHint.shortTitleFa}", isError = false)
    }

    fun claimAchievement(ach: AchievementDef) {
        val save = _uiState.value.saveData
        if (!ach.isUnlocked || ach.id in save.claimedAchievements) return
        val prevLevel = save.playerLevel
        val temp = save.copy(
            coins = save.coins + ach.coinReward,
            xp = save.xp + ach.xpReward,
            claimedAchievements = save.claimedAchievements + ach.id,
            stats = save.stats.copy(totalCoinsEarned = save.stats.totalCoinsEarned + ach.coinReward)
        )
        val updated = temp.copy(coinLedger = temp.appendLedger(ach.coinReward, "نشان: ${ach.titleFa}"))
        saveManager.save(updated)
        _uiState.update { it.copy(saveData = updated) }
        audioManager.playAchievementUnlocked()
        if (updated.playerLevel > prevLevel) audioManager.playLevelUp()
        showToast("نشان «${ach.titleFa}» دریافت شد! +${PersianText.toPersianDigits(ach.coinReward)} سکه", isError = false)
    }

    fun claimMission(mission: MissionDef) {
        val save = _uiState.value.saveData
        if (!mission.isCompleted || mission.id in save.claimedMissions) return
        val prevLevel = save.playerLevel
        val temp = save.copy(
            coins = save.coins + mission.coinReward,
            xp = save.xp + mission.xpReward,
            claimedMissions = save.claimedMissions + mission.id,
            stats = save.stats.copy(totalCoinsEarned = save.stats.totalCoinsEarned + mission.coinReward)
        )
        val updated = temp.copy(coinLedger = temp.appendLedger(mission.coinReward, "مأموریت: ${mission.titleFa}"))
        saveManager.save(updated)
        _uiState.update { it.copy(saveData = updated) }
        audioManager.playCoin()
        if (updated.playerLevel > prevLevel) audioManager.playLevelUp()
        showToast("جایزه مأموریت «${mission.titleFa}» دریافت شد!", isError = false)
    }

    // ─── Shop & Honest Cafe Bazaar Billing ───────────────────────────────────

    fun buySingleHint(hintType: HintType) {
        val result = HintManager.buySingleHintItem(_uiState.value.saveData, hintType)
        handleShopResult(result, "${hintType.titleFa} به موجودی اضافه شد!")
    }

    fun buyBundle(bundle: ShopBundle) {
        val result = HintManager.buyBundle(_uiState.value.saveData, bundle)
        handleShopResult(result, "«${bundle.titleFa}» خریداری شد!")
    }

    fun requestBazaarPurchase(sku: String) {
        val existingTokens = _uiState.value.saveData.transactions.map { it.purchaseToken }.toSet()
        when (val outcome = billingManager.launchPurchase(sku, existingTokens)) {
            is BillingPurchaseOutcome.Success -> {
                val rec = outcome.record
                if (existingTokens.contains(rec.purchaseToken)) return
                val updated = _uiState.value.saveData.copy(
                    coins = _uiState.value.saveData.coins + rec.coinsGranted,
                    adsRemoved = _uiState.value.saveData.adsRemoved || rec.sku == CafeBazaarBillingManager.SKU_REMOVE_ADS,
                    transactions = _uiState.value.saveData.transactions + rec
                )
                saveManager.save(updated)
                audioManager.playCoin()
                _uiState.update { it.copy(saveData = updated) }
                showToast("خرید با موفقیت ثبت شد.", isError = false)
            }
            is BillingPurchaseOutcome.Cancelled -> showToast(outcome.messageFa, isError = false)
            is BillingPurchaseOutcome.Unavailable -> {
                audioManager.playWrong()
                showToast(outcome.reasonFa, isError = true)
            }
            is BillingPurchaseOutcome.DuplicateIgnored -> showToast("این تراکنش قبلاً اعمال شده است.", isError = false)
            is BillingPurchaseOutcome.Error -> {
                audioManager.playWrong()
                showToast(outcome.messageFa, isError = true)
            }
        }
    }

    fun refreshBillingConnection() {
        billingManager.connect()
        _uiState.update { it.copy(billingState = billingManager.state, storeProducts = billingManager.products) }
        showToast("وضعیت اتصال به درگاه کافه‌بازار به‌روزرسانی شد.", isError = false)
    }

    fun restoreBazaarPurchases() {
        val existingTokens = _uiState.value.saveData.transactions.map { it.purchaseToken }.toSet()
        val restored = billingManager.restorePurchases(existingTokens)
        if (restored.isEmpty()) {
            showToast("تراکنش قابل بازیابی در این دستگاه یافت نشد.", isError = false)
            return
        }
        var updated = _uiState.value.saveData
        restored.forEach { rec ->
            if (updated.transactions.none { it.purchaseToken == rec.purchaseToken }) {
                updated = updated.copy(
                    coins = updated.coins + rec.coinsGranted,
                    adsRemoved = updated.adsRemoved || rec.sku == CafeBazaarBillingManager.SKU_REMOVE_ADS,
                    transactions = updated.transactions + rec
                )
            }
        }
        saveManager.save(updated)
        _uiState.update { it.copy(saveData = updated) }
        showToast("بازیابی خریدها انجام شد.", isError = false)
    }

    private fun handleShopResult(result: HintManager.PurchaseResult, successMsg: String) {
        when (result) {
            is HintManager.PurchaseResult.InsufficientCoins -> {
                audioManager.playWrong()
                showToast("سکه کافی نیست! نیاز به ${PersianText.toPersianDigits(result.required)} سکه دارید.", isError = true)
            }
            is HintManager.PurchaseResult.Success -> {
                saveManager.save(result.updatedSave)
                audioManager.playPurchaseSuccess()
                _uiState.update { it.copy(saveData = result.updatedSave) }
                showToast(successMsg, isError = false)
            }
        }
    }

    // ─── Advanced Settings ───────────────────────────────────────────────────

    fun toggleMusic(enabled: Boolean) { updateSettings { it.copy(musicEnabled = enabled) }; if (enabled) audioManager.playButtonClick() }
    fun toggleSfx(enabled: Boolean) { updateSettings { it.copy(sfxEnabled = enabled) }; if (enabled) audioManager.playButtonClick() }
    fun toggleMasterMute(muted: Boolean) { updateSettings { it.copy(masterMuted = muted) }; if (!muted) audioManager.playButtonClick() }
    fun toggleVibration(enabled: Boolean) { updateSettings { it.copy(vibrationEnabled = enabled) }; audioManager.playButtonClick() }
    fun setMusicVolume(volume: Float) = updateSettings { it.copy(musicVolume = volume.coerceIn(0f, 1f)) }
    fun setSfxVolume(volume: Float) = updateSettings { it.copy(sfxVolume = volume.coerceIn(0f, 1f)) }
    fun setUiVolume(volume: Float) = updateSettings { it.copy(uiVolume = volume.coerceIn(0f, 1f)) }
    fun setThemeMode(mode: ThemeMode) { updateSettings { it.copy(themeMode = mode) }; audioManager.playButtonClick() }
    fun setFontChoice(font: com.example.ui.theme.AppFontChoice) { updateSettings { it.copy(fontChoice = font) }; audioManager.playButtonClick() }
    fun setGraphicsQuality(quality: GraphicsQuality) { updateSettings { it.copy(graphicsQuality = quality) }; audioManager.playButtonClick() }
    fun toggleReduceAnimations(enabled: Boolean) = updateSettings { it.copy(reduceAnimations = enabled) }
    fun setBlurIntensity(intensity: Float) = updateSettings { it.copy(blurIntensity = intensity.coerceIn(0f, 1f)) }
    fun setAnimationIntensity(intensity: Float) = updateSettings { it.copy(animationIntensity = intensity.coerceIn(0f, 1f)) }
    fun setFontScale(scale: Float) = updateSettings { it.copy(fontScale = scale.coerceIn(0.85f, 1.25f)) }
    fun toggleShowTimer(enabled: Boolean) = updateSettings { it.copy(showTimer = enabled) }
    fun toggleNotifications(enabled: Boolean) {
        updateSettings { it.copy(notificationsEnabled = enabled) }
        NotificationsHelper.syncWithSettings(getApplication<Application>(), enabled)
        if (enabled && !NotificationsHelper.canPost(getApplication<Application>())) {
            showToast(
                "برای دریافت یادآور روزانه، اجازهٔ اعلان را در تنظیمات اندروید فعال کنید.",
                isError = true
            )
        }
    }

    private fun updateSettings(transform: (GameSettings) -> GameSettings) {
        _uiState.update { state ->
            val updatedSettings = transform(state.saveData.settings)
            val updatedSave = state.saveData.copy(settings = updatedSettings)
            saveManager.save(updatedSave)
            audioManager.applySettings(updatedSettings)
            state.copy(saveData = updatedSave)
        }
    }

    fun resetAllGameData() {
        val fresh = saveManager.reset()
        audioManager.applySettings(fresh.settings)
        audioManager.setTheme(MusicTheme.HOME)
        if (fresh.settings.musicEnabled) audioManager.startBackgroundMusic()
        val todayKey = levelManager.todayDateKey()
        _uiState.update {
            it.copy(
                saveData = fresh,
                dailyCompletedToday = false,
                dailyDateKey = todayKey,
                gameplay = null,
                currentScreen = AppScreen.TabHost(MainTab.HOME),
                backStack = emptyList()
            )
        }
        showToast("تمامی اطلاعات بازی با موفقیت بازنشانی شد.", isError = false)
    }

    // ─── New Arcade Modes: Memory, Spot the Difference & 60s Blitz ───────────

    fun recordMemoryCompleted(
        difficulty: MemoryDifficulty,
        moves: Int,
        mismatches: Int,
        elapsedSec: Int,
        score: Int
    ) {
        val save = _uiState.value.saveData
        val prevLevel = save.playerLevel
        // Rebuild a completed session so reward bonuses (perfect/speed/efficiency) match real play.
        val finishedSession = MemorySession(
            difficulty = difficulty,
            cards = emptyList(),
            matchedPairs = (0 until difficulty.pairs).toSet(),
            moves = moves,
            mismatches = mismatches,
            completed = true
        )
        val reward = MemoryEngine.rewardFor(finishedSession, elapsedSec)
        val key = difficulty.ordinal
        val updated = save.copy(
            coins = save.coins + reward,
            xp = save.xp + reward * 2,
            memoryBestMoves = save.memoryBestMoves +
                (key to (save.memoryBestMoves[key]?.let { minOf(it, moves) } ?: moves)),
            memoryBestScores = save.memoryBestScores + (key to maxOf(save.memoryBestScores[key] ?: 0, score)),
            stats = save.stats.copy(
                totalCorrect = save.stats.totalCorrect + 1,
                totalCoinsEarned = save.stats.totalCoinsEarned + reward,
                totalScore = save.stats.totalScore + score
            ),
            coinLedger = save.copy(coins = save.coins + reward).appendLedger(reward, "چالش حافظه")
        )
        persistWithLevelUpCheck(updated, prevLevel, reward, "حافظه تکمیل شد!")
    }

    fun recordDifferenceCompleted(stage: DifferenceStage, wrongTaps: Int, elapsedSec: Int, score: Int) {
        val save = _uiState.value.saveData
        val prevLevel = save.playerLevel
        val reward = DifferenceEngine.rewardFor(stage, wrongTaps, elapsedSec)
        val updated = save.copy(
            coins = save.coins + reward,
            xp = save.xp + reward * 2,
            differenceCompleted = save.differenceCompleted + stage.id,
            differenceBestScores = save.differenceBestScores +
                (stage.id to maxOf(save.differenceBestScores[stage.id] ?: 0, score)),
            stats = save.stats.copy(
                totalCorrect = save.stats.totalCorrect + 1,
                totalCoinsEarned = save.stats.totalCoinsEarned + reward,
                totalScore = save.stats.totalScore + score
            ),
            coinLedger = save.copy(coins = save.coins + reward).appendLedger(reward, "پیدا کردن تفاوت‌ها")
        )
        persistWithLevelUpCheck(updated, prevLevel, reward, "همهٔ تفاوت‌ها پیدا شدند!")
    }

    fun recordBlitzCompleted(session: BlitzSession, isDaily: Boolean) {
        val save = _uiState.value.saveData
        val prevLevel = save.playerLevel
        val reward = BlitzEngine.coinReward(session)
        val xp = BlitzEngine.xpReward(session)
        val today = levelManager.todayDateKey()
        val updated = save.copy(
            coins = save.coins + reward,
            xp = save.xp + xp,
            blitzBestScore = maxOf(save.blitzBestScore, session.score),
            blitzBestCorrect = maxOf(save.blitzBestCorrect, session.correct),
            blitzGamesPlayed = save.blitzGamesPlayed + 1,
            dailyBlitzBestScore = if (isDaily && save.dailyBlitzDate == today) {
                maxOf(save.dailyBlitzBestScore, session.score)
            } else if (isDaily) session.score else save.dailyBlitzBestScore,
            dailyBlitzDate = if (isDaily) today else save.dailyBlitzDate,
            stats = save.stats.copy(
                totalCorrect = save.stats.totalCorrect + session.correct,
                totalWrongAttempts = save.stats.totalWrongAttempts + session.wrong,
                triviaAnswered = save.stats.triviaAnswered + session.answered,
                triviaCorrect = save.stats.triviaCorrect + session.correct,
                triviaBestStreak = maxOf(save.stats.triviaBestStreak, session.maxStreak),
                triviaBestScore = maxOf(save.stats.triviaBestScore, session.score),
                totalCoinsEarned = save.stats.totalCoinsEarned + reward,
                totalScore = save.stats.totalScore + session.score
            ),
            coinLedger = save.copy(coins = save.coins + reward).appendLedger(reward, "مسابقه رکورد")
        )
        persistWithLevelUpCheck(updated, prevLevel, reward, "مسابقه رکورد پایان یافت!")
    }

    fun buyContentPack(pack: ContentPack) {
        val save = _uiState.value.saveData
        if (ShopCatalog.isPackOwned(save, pack)) {
            audioManager.playButtonClick()
            showToast("«${pack.titleFa}» از قبل خریداری شده است.", isError = false)
            return
        }
        val remaining = CoinManager.spend(save.coins, pack.coinCost)
        if (remaining == null) {
            audioManager.playWrong()
            showToast("سکه کافی نیست! نیاز به ${PersianText.toPersianDigits(pack.coinCost)} سکه دارید.", isError = true)
            return
        }
        val updated = save.copy(
            coins = remaining,
            ownedCosmetics = save.ownedCosmetics + pack.id,
            stats = save.stats.copy(totalCoinsSpent = save.stats.totalCoinsSpent + pack.coinCost),
            coinLedger = save.copy(coins = remaining).appendLedger(-pack.coinCost, "بسته موضوعی ${pack.titleFa}")
        )
        saveManager.save(updated)
        audioManager.playPurchaseSuccess()
        _uiState.update { it.copy(saveData = updated) }
        showToast("«${pack.titleFa}» باز شد و برای همیشه در اختیار شماست!", isError = false)
    }

    fun dismissToast() = _uiState.update { it.copy(toastMessage = null) }

    private fun showToast(message: String, isError: Boolean) {
        _uiState.update { it.copy(toastMessage = message, toastIsError = isError) }
        viewModelScope.launch {
            delay(2800L)
            _uiState.update { state ->
                if (state.toastMessage == message) state.copy(toastMessage = null) else state
            }
        }
    }
}
