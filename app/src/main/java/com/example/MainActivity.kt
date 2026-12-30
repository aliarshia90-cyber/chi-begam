package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.AppScreen
import com.example.game.GameViewModel
import com.example.game.GraphicsQuality
import com.example.game.MainTab
import com.example.game.NotificationsHelper
import com.example.ui.components.FloatingToast
import com.example.ui.components.GlassGamesHubIcon
import com.example.ui.components.GlassHomeIcon
import com.example.ui.components.GlassProfileIcon
import com.example.ui.components.GlassRewardsIcon
import com.example.ui.components.GlassShopIcon
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.BlitzPlayScreen
import com.example.ui.screens.DifferenceHubScreen
import com.example.ui.screens.DifferencePlayScreen
import com.example.ui.screens.MemoryHubScreen
import com.example.ui.screens.MemoryPlayScreen
import com.example.ui.screens.CrosswordHubScreen
import com.example.ui.screens.CrosswordPlayScreen
import com.example.ui.screens.DecoderHubScreen
import com.example.ui.screens.DecoderPlayScreen
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.GamesHubScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LevelSelectScreen
import com.example.ui.screens.LuckyWheelScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.PuzzleHubScreen
import com.example.ui.screens.PuzzlePlayScreen
import com.example.ui.screens.RewardsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.SudokuHubScreen
import com.example.ui.screens.SudokuPlayScreen
import com.example.ui.screens.TriviaHubScreen
import com.example.ui.screens.TriviaPlayScreen
import com.example.ui.screens.WordConnectHubScreen
import com.example.ui.screens.WordConnectPlayScreen
import com.example.game.ShopCatalog
import com.example.game.ThemeMode
import com.example.game.WordConnectEngine
import com.example.game.SudokuEngine
import com.example.ui.theme.HooshBarandehTheme
import com.example.ui.theme.LocalAppFontFamily
import com.example.ui.theme.LocalVisualConfig
import com.example.ui.theme.LuminousTurquoise
import com.example.ui.theme.LuminousTurquoiseBright
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.RoyalPurpleLight

class MainActivity : ComponentActivity() {

    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val settings = uiState.saveData.settings
            val appContext = LocalContext.current

            // Keep the real daily reminder in sync with the persisted preference.
            LaunchedEffect(settings.notificationsEnabled) {
                NotificationsHelper.syncWithSettings(appContext, settings.notificationsEnabled)
            }

            HooshBarandehTheme(
                themeMode = settings.themeMode,
                fontChoice = settings.fontChoice,
                fontScale = settings.fontScale,
                reduceAnimations = settings.reduceAnimations,
                highGraphics = settings.graphicsQuality != GraphicsQuality.LOW,
                blurIntensity = settings.blurIntensity,
                animationIntensity = settings.animationIntensity,
                equippedFrameId = uiState.saveData.equippedFrameId,
                equippedEffectId = uiState.saveData.equippedEffectId,
                equippedBackdropId = uiState.saveData.equippedBackdropId
            ) {
                val activeTab = (uiState.currentScreen as? AppScreen.TabHost)?.tab
                val totalClassicCompleted = viewModel.levelManager.allLevels.count {
                    uiState.saveData.levelProgress[it.id]?.completed == true
                }
                val totalClassicCount = viewModel.levelManager.allLevels.size
                val totalStars = viewModel.levelManager.allLevels.sumOf {
                    uiState.saveData.levelProgress[it.id]?.stars ?: 0
                }
                val animDuration = if (settings.reduceAnimations || settings.animationIntensity <= 0.05f) {
                    0
                } else {
                    (240f * settings.animationIntensity.coerceIn(0.3f, 1f)).toInt()
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    Scaffold(
                        containerColor = MaterialTheme.colorScheme.background,
                        bottomBar = {
                            if (activeTab != null) {
                                FloatingGlassBottomNavBar(
                                    selectedTab = activeTab,
                                    onSelectTab = viewModel::selectTab
                                )
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            Crossfade(
                                targetState = uiState.currentScreen,
                                animationSpec = tween(animDuration),
                                label = "screen_transition"
                            ) { screen ->
                                when (screen) {
                                    is AppScreen.TabHost -> when (screen.tab) {
                                        MainTab.HOME -> HomeScreen(
                                            saveData = uiState.saveData,
                                            totalClassicCompleted = totalClassicCompleted,
                                            totalClassicCount = totalClassicCount,
                                            dailyDateKey = uiState.dailyDateKey,
                                            dailyCompletedToday = uiState.dailyCompletedToday,
                                            onContinueClick = viewModel::continueLastLevel,
                                            onOpenGame = viewModel::openHubGame,
                                            onOpenAllGames = { viewModel.selectTab(MainTab.GAMES) },
                                            onOpenDaily = viewModel::openDailyChallenge,
                                            onOpenLuckyWheel = { viewModel.navigateTo(AppScreen.LuckyWheel) },
                                            onOpenShop = { viewModel.selectTab(MainTab.SHOP) },
                                            onOpenRewards = { viewModel.selectTab(MainTab.REWARDS) },
                                            onOpenSettings = { viewModel.navigateTo(AppScreen.Settings) },
                                            onOpenBlitz = { viewModel.navigateTo(AppScreen.BlitzPlay) }
                                        )

                                        MainTab.GAMES -> GamesHubScreen(
                                            levelManager = viewModel.levelManager,
                                            proRepo = viewModel.proRepo,
                                            saveData = uiState.saveData,
                                            onOpenGame = viewModel::openHubGame,
                                            onOpenShop = { viewModel.selectTab(MainTab.SHOP) }
                                        )

                                        MainTab.SHOP -> ShopScreen(
                                            saveData = uiState.saveData,
                                            billingState = uiState.billingState,
                                            storeProducts = uiState.storeProducts,
                                            onBuySingleHint = viewModel::buySingleHint,
                                            onBuyBundle = viewModel::buyBundle,
                                            onBuyCosmeticOrEquip = viewModel::buyOrEquipCosmetic,
                                            onBuyXpPack = viewModel::buyXpBoostPack,
                                            onRequestBazaarPurchase = viewModel::requestBazaarPurchase,
                                            onRefreshBilling = viewModel::refreshBillingConnection,
                                            onRestorePurchases = viewModel::restoreBazaarPurchases,
                                            onOpenRewards = { viewModel.selectTab(MainTab.REWARDS) },
                                            onBuyContentPack = viewModel::buyContentPack,
                                            onOpenContentPack = { pack -> viewModel.navigateTo(AppScreen.TriviaPlay(null, pack.id)) }
                                        )

                                        MainTab.REWARDS -> RewardsScreen(
                                            saveData = uiState.saveData,
                                            todayDateKey = uiState.dailyDateKey,
                                            totalClassicCompleted = totalClassicCompleted,
                                            totalStars = totalStars,
                                            onClaimDailyLogin = viewModel::claimDailyLoginReward,
                                            onOpenChest = viewModel::openMysteryChest,
                                            onClaimMission = viewModel::claimMission,
                                            onClaimAchievement = viewModel::claimAchievement,
                                            onOpenLuckyWheel = { viewModel.navigateTo(AppScreen.LuckyWheel) },
                                            onOpenShop = { viewModel.selectTab(MainTab.SHOP) }
                                        )

                                        MainTab.PROFILE -> ProfileScreen(
                                            saveData = uiState.saveData,
                                            totalClassicCompleted = totalClassicCompleted,
                                            totalClassicCount = totalClassicCount,
                                            totalStars = totalStars,
                                            onOpenSettings = { viewModel.navigateTo(AppScreen.Settings) }
                                        )
                                    }

                                    is AppScreen.LevelSelect -> LevelSelectScreen(
                                        mode = screen.mode,
                                        uiState = uiState,
                                        levelManager = viewModel.levelManager,
                                        onLevelClick = viewModel::startLevel,
                                        onBack = viewModel::navigateBack,
                                        onShopClick = { viewModel.selectTab(MainTab.SHOP) }
                                    )

                                    is AppScreen.Gameplay -> {
                                        val gp = uiState.gameplay
                                        if (gp != null) {
                                            GameplayScreen(
                                                uiState = uiState,
                                                gameplay = gp,
                                                levelManager = viewModel.levelManager,
                                                onBack = viewModel::navigateBack,
                                                onShopClick = { viewModel.selectTab(MainTab.SHOP) },
                                                onTileClick = viewModel::onTileClicked,
                                                onSlotClick = viewModel::onSlotClicked,
                                                onEraseLast = viewModel::onEraseLastLetter,
                                                onClearAll = viewModel::onClearAllLetters,
                                                onToggleKeyboard = viewModel::toggleInputMode,
                                                onTypedAnswerChange = viewModel::onTypedAnswerChanged,
                                                onSubmitAnswer = viewModel::submitAnswer,
                                                onUseHint = viewModel::useHint,
                                                onNextLevel = viewModel::startNextLevel,
                                                onStarRevealed = viewModel.audioManager::playStarEarned
                                            )
                                        } else {
                                            viewModel.selectTab(MainTab.HOME)
                                        }
                                    }

                                    AppScreen.CrosswordHub -> CrosswordHubScreen(
                                        levels = viewModel.proRepo.crosswordLevels,
                                        saveData = uiState.saveData,
                                        onBack = viewModel::navigateBack,
                                        onShopClick = { viewModel.selectTab(MainTab.SHOP) },
                                        onOpenLevel = { id -> viewModel.navigateTo(AppScreen.CrosswordPlay(id)) }
                                    )

                                    is AppScreen.CrosswordPlay -> {
                                        val level = viewModel.proRepo.getCrosswordById(screen.levelId)
                                            ?: viewModel.proRepo.crosswordLevels.first()
                                        val nextId = viewModel.proRepo.crosswordLevels
                                            .indexOfFirst { it.id == level.id }
                                            .takeIf { it >= 0 && it < viewModel.proRepo.crosswordLevels.lastIndex }
                                            ?.let { viewModel.proRepo.crosswordLevels[it + 1].id }
                                        CrosswordPlayScreen(
                                            level = level,
                                            saveData = uiState.saveData,
                                            viewModel = viewModel,
                                            onBack = viewModel::navigateBack,
                                            onShopClick = { viewModel.selectTab(MainTab.SHOP) },
                                            onNextLevel = nextId?.let { nid ->
                                                { viewModel.navigateBack(); viewModel.navigateTo(AppScreen.CrosswordPlay(nid)) }
                                            }
                                        )
                                    }

                                    AppScreen.PuzzleHub -> PuzzleHubScreen(
                                        levels = viewModel.proRepo.puzzleLevels,
                                        saveData = uiState.saveData,
                                        onBack = viewModel::navigateBack,
                                        onShopClick = { viewModel.selectTab(MainTab.SHOP) },
                                        onOpenLevel = { id -> viewModel.navigateTo(AppScreen.PuzzlePlay(id)) }
                                    )

                                    is AppScreen.PuzzlePlay -> {
                                        val level = viewModel.proRepo.getPuzzleById(screen.levelId)
                                            ?: viewModel.proRepo.puzzleLevels.first()
                                        val nextId = viewModel.proRepo.puzzleLevels
                                            .indexOfFirst { it.id == level.id }
                                            .takeIf { it >= 0 && it < viewModel.proRepo.puzzleLevels.lastIndex }
                                            ?.let { viewModel.proRepo.puzzleLevels[it + 1].id }
                                        PuzzlePlayScreen(
                                            level = level,
                                            saveData = uiState.saveData,
                                            viewModel = viewModel,
                                            onBack = viewModel::navigateBack,
                                            onShopClick = { viewModel.selectTab(MainTab.SHOP) },
                                            onNextLevel = nextId?.let { nid ->
                                                { viewModel.navigateBack(); viewModel.navigateTo(AppScreen.PuzzlePlay(nid)) }
                                            }
                                        )
                                    }

                                    AppScreen.WordConnectHub -> WordConnectHubScreen(
                                        saveData = uiState.saveData,
                                        onBack = viewModel::navigateBack,
                                        onShopClick = { viewModel.selectTab(MainTab.SHOP) },
                                        onOpenStage = { id -> viewModel.navigateTo(AppScreen.WordConnectPlay(id)) }
                                    )

                                    is AppScreen.WordConnectPlay -> {
                                        val stage = WordConnectEngine.STAGES.firstOrNull { it.id == screen.stageId }
                                            ?: WordConnectEngine.STAGES.first()
                                        val nextId = WordConnectEngine.STAGES
                                            .indexOfFirst { it.id == stage.id }
                                            .takeIf { it >= 0 && it < WordConnectEngine.STAGES.lastIndex }
                                            ?.let { WordConnectEngine.STAGES[it + 1].id }
                                        WordConnectPlayScreen(
                                            stage = stage,
                                            saveData = uiState.saveData,
                                            viewModel = viewModel,
                                            onBack = viewModel::navigateBack,
                                            onShopClick = { viewModel.selectTab(MainTab.SHOP) },
                                            onNextStage = nextId?.let { nid ->
                                                { viewModel.navigateBack(); viewModel.navigateTo(AppScreen.WordConnectPlay(nid)) }
                                            }
                                        )
                                    }

                                    AppScreen.SudokuHub -> SudokuHubScreen(
                                        saveData = uiState.saveData,
                                        onBack = viewModel::navigateBack,
                                        onShopClick = { viewModel.selectTab(MainTab.SHOP) },
                                        onOpenPuzzle = { id, resume -> viewModel.navigateTo(AppScreen.SudokuPlay(id, resumeSaved = resume)) }
                                    )

                                    is AppScreen.SudokuPlay -> {
                                        val puzzle = SudokuEngine.getPuzzleById(screen.puzzleId)
                                            ?: SudokuEngine.PUZZLES.first()
                                        val nextId = SudokuEngine.PUZZLES
                                            .indexOfFirst { it.id == puzzle.id }
                                            .takeIf { it >= 0 && it < SudokuEngine.PUZZLES.lastIndex }
                                            ?.let { SudokuEngine.PUZZLES[it + 1].id }
                                        SudokuPlayScreen(
                                            puzzle = puzzle,
                                            resumeSaved = screen.resumeSaved,
                                            saveData = uiState.saveData,
                                            viewModel = viewModel,
                                            onBack = viewModel::navigateBack,
                                            onShopClick = { viewModel.selectTab(MainTab.SHOP) },
                                            onNextPuzzle = nextId?.let { nid ->
                                                { viewModel.navigateBack(); viewModel.navigateTo(AppScreen.SudokuPlay(nid, resumeSaved = false)) }
                                            }
                                        )
                                    }

                                    AppScreen.DecoderHub -> DecoderHubScreen(
                                        levels = viewModel.proRepo.decoderLevels,
                                        saveData = uiState.saveData,
                                        onBack = viewModel::navigateBack,
                                        onShopClick = { viewModel.selectTab(MainTab.SHOP) },
                                        onOpenLevel = { id -> viewModel.navigateTo(AppScreen.DecoderPlay(id)) }
                                    )

                                    is AppScreen.DecoderPlay -> {
                                        val level = viewModel.proRepo.getDecoderById(screen.levelId)
                                            ?: viewModel.proRepo.decoderLevels.first()
                                        val nextId = viewModel.proRepo.decoderLevels
                                            .indexOfFirst { it.id == level.id }
                                            .takeIf { it >= 0 && it < viewModel.proRepo.decoderLevels.lastIndex }
                                            ?.let { viewModel.proRepo.decoderLevels[it + 1].id }
                                        DecoderPlayScreen(
                                            level = level,
                                            saveData = uiState.saveData,
                                            viewModel = viewModel,
                                            onBack = viewModel::navigateBack,
                                            onShopClick = { viewModel.selectTab(MainTab.SHOP) },
                                            onNextLevel = nextId?.let { nid ->
                                                { viewModel.navigateBack(); viewModel.navigateTo(AppScreen.DecoderPlay(nid)) }
                                            }
                                        )
                                    }

                                    AppScreen.TriviaHub -> TriviaHubScreen(
                                        allQuestions = viewModel.proRepo.triviaQuestions,
                                        saveData = uiState.saveData,
                                        onBack = viewModel::navigateBack,
                                        onShopClick = { viewModel.selectTab(MainTab.SHOP) },
                                        onStartCategory = { cat -> viewModel.navigateTo(AppScreen.TriviaPlay(cat)) },
                                        onBuyPack = viewModel::buyContentPack,
                                        onOpenPack = { pack -> viewModel.navigateTo(AppScreen.TriviaPlay(null, pack.id)) }
                                    )

                                    is AppScreen.TriviaPlay -> TriviaPlayScreen(
                                        category = screen.category,
                                        questions = if (screen.packId != null) {
                                            viewModel.proRepo.triviaForPack(screen.packId)
                                        } else {
                                            viewModel.proRepo.triviaForCategory(screen.category)
                                        },
                                        titleOverride = ShopCatalog.getPackById(screen.packId.orEmpty())?.titleFa,
                                        saveData = uiState.saveData,
                                        viewModel = viewModel,
                                        onBack = viewModel::navigateBack,
                                        onShopClick = { viewModel.selectTab(MainTab.SHOP) }
                                    )

                                    AppScreen.Settings -> SettingsScreen(
                                        settings = settings,
                                        coins = uiState.saveData.coins,
                                        hasMigrationBackup = viewModel.hasMigrationBackup(),
                                        onBack = viewModel::navigateBack,
                                        onShopClick = { viewModel.selectTab(MainTab.SHOP) },
                                        onThemeModeChange = viewModel::setThemeMode,
                                        onFontChoiceChange = viewModel::setFontChoice,
                                        onBlurIntensityChange = viewModel::setBlurIntensity,
                                        onAnimationIntensityChange = viewModel::setAnimationIntensity,
                                        onMusicToggle = viewModel::toggleMusic,
                                        onMusicVolumeChange = viewModel::setMusicVolume,
                                        onSfxToggle = viewModel::toggleSfx,
                                        onSfxVolumeChange = viewModel::setSfxVolume,
                                        onUiVolumeChange = viewModel::setUiVolume,
                                        onMasterMuteToggle = viewModel::toggleMasterMute,
                                        onVibrationToggle = viewModel::toggleVibration,
                                        onGraphicsChange = viewModel::setGraphicsQuality,
                                        onReduceAnimationsToggle = viewModel::toggleReduceAnimations,
                                        onFontScaleChange = viewModel::setFontScale,
                                        onShowTimerToggle = viewModel::toggleShowTimer,
                                        onNotificationsToggle = viewModel::toggleNotifications,
                                        onOpenAbout = { viewModel.navigateTo(AppScreen.About) },
                                        onResetData = viewModel::resetAllGameData
                                    )

                                    AppScreen.About -> AboutScreen(
                                        coins = uiState.saveData.coins,
                                        onBack = viewModel::navigateBack,
                                        onShopClick = { viewModel.selectTab(MainTab.SHOP) }
                                    )

                                    AppScreen.LuckyWheel -> LuckyWheelScreen(
                                        saveData = uiState.saveData,
                                        todayDateKey = uiState.dailyDateKey,
                                        onSpinRequest = viewModel::spinDailyLuckyWheel,
                                        onTickSound = viewModel.audioManager::playWheelTick,
                                        onWinSound = viewModel.audioManager::playWheelWin,
                                        onBack = viewModel::navigateBack,
                                        onShopClick = { viewModel.selectTab(MainTab.SHOP) }
                                    )

                                    AppScreen.MemoryHub -> MemoryHubScreen(
                                        saveData = uiState.saveData,
                                        onBack = viewModel::navigateBack,
                                        onShopClick = { viewModel.selectTab(MainTab.SHOP) },
                                        onStart = { idx -> viewModel.navigateTo(AppScreen.MemoryPlay(idx)) },
                                        audio = viewModel.audioManager
                                    )

                                    is AppScreen.MemoryPlay -> MemoryPlayScreen(
                                        difficultyIndex = screen.difficultyIndex,
                                        saveData = uiState.saveData,
                                        onBack = viewModel::navigateBack,
                                        onShopClick = { viewModel.selectTab(MainTab.SHOP) },
                                        onComplete = { diff, moves, mismatches, elapsed, score ->
                                            viewModel.recordMemoryCompleted(diff, moves, mismatches, elapsed, score)
                                        },
                                        audio = viewModel.audioManager
                                    )

                                    AppScreen.DifferenceHub -> DifferenceHubScreen(
                                        saveData = uiState.saveData,
                                        onBack = viewModel::navigateBack,
                                        onShopClick = { viewModel.selectTab(MainTab.SHOP) },
                                        onStart = { id -> viewModel.navigateTo(AppScreen.DifferencePlay(id)) },
                                        audio = viewModel.audioManager
                                    )

                                    is AppScreen.DifferencePlay -> DifferencePlayScreen(
                                        stageId = screen.stageId,
                                        saveData = uiState.saveData,
                                        onBack = viewModel::navigateBack,
                                        onShopClick = { viewModel.selectTab(MainTab.SHOP) },
                                        onComplete = { stage, wrong, elapsed, score ->
                                            viewModel.recordDifferenceCompleted(stage, wrong, elapsed, score)
                                        },
                                        audio = viewModel.audioManager
                                    )

                                    AppScreen.BlitzPlay -> BlitzPlayScreen(
                                        questions = viewModel.proRepo.dailyVerifiedQuiz(uiState.dailyDateKey, 30),
                                        saveData = uiState.saveData,
                                        todayDateKey = uiState.dailyDateKey,
                                        onBack = viewModel::navigateBack,
                                        onShopClick = { viewModel.selectTab(MainTab.SHOP) },
                                        onComplete = viewModel::recordBlitzCompleted,
                                        audio = viewModel.audioManager
                                    )
                                }
                            }
                        }
                    }

                    FloatingToast(
                        message = uiState.toastMessage,
                        isError = uiState.toastIsError,
                        onDismiss = viewModel::dismissToast,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .safeDrawingPadding()
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onAppResumed()
    }

    override fun onPause() {
        super.onPause()
        viewModel.onAppPaused()
    }
}

/**
 * Floating translucent frosted Glass Bottom Navigation Bar with custom 3D icons,
 * luminous active glow pill, and smooth spring lift.
 */
@Composable
private fun FloatingGlassBottomNavBar(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    val visual = LocalVisualConfig.current
    val navCorner = when (visual.themeMode) {
        ThemeMode.MINIMAL -> 0.dp
        ThemeMode.ADVENTURE -> 32.dp
        ThemeMode.NIGHT -> 20.dp
        else -> 28.dp
    }
    val navShape = RoundedCornerShape(navCorner)
    val navOuterPad = if (visual.themeMode == ThemeMode.MINIMAL) 0.dp else 12.dp
    val navVertPad = if (visual.themeMode == ThemeMode.MINIMAL) 0.dp else 8.dp
    val navAccent = when (visual.themeMode) {
        ThemeMode.NIGHT -> Color(0xFF22D3EE)
        ThemeMode.ADVENTURE -> Color(0xFF10B981)
        ThemeMode.MINIMAL -> MaterialTheme.colorScheme.primary
        else -> PremiumGold
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = navOuterPad, vertical = navVertPad)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (visual.themeMode == ThemeMode.MINIMAL) 0.dp else if (visual.isDark) 18.dp else 10.dp,
                    shape = navShape,
                    ambientColor = Color.Black.copy(alpha = 0.4f),
                    spotColor = Color.Black.copy(alpha = 0.4f)
                )
                .clip(navShape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            visual.glassTopTint.copy(alpha = if (visual.isDark) 0.34f else 0.96f),
                            visual.glassBottomTint.copy(alpha = if (visual.isDark) 0.92f else 0.94f)
                        )
                    )
                )
                .border(
                    visual.cardBorderWidthDp,
                    Brush.linearGradient(listOf(visual.glassRimLight, visual.glassRimDark)),
                    navShape
                )
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainTab.entries.forEach { tab ->
                val selected = selectedTab == tab
                val liftDp by animateDpAsState(
                    targetValue = if (selected && visual.animationIntensity > 0.05f) (-2).dp else 0.dp,
                    animationSpec = spring(stiffness = 550f),
                    label = "nav_lift"
                )
                val pillColor = if (selected) {
                    navAccent.copy(alpha = if (visual.isDark) 0.22f else 0.16f)
                } else Color.Transparent
                val interactionSource = remember { MutableInteractionSource() }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .offset(y = liftDp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(pillColor)
                        .let {
                            if (selected) it.border(1.dp, navAccent.copy(alpha = 0.55f), RoundedCornerShape(20.dp)) else it
                        }
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = { onSelectTab(tab) }
                        )
                        .padding(vertical = 6.dp)
                        .testTag("nav_tab_${tab.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        when (tab) {
                            MainTab.HOME -> GlassHomeIcon(iconSize = 23.dp, accent = if (selected) navAccent else LuminousTurquoiseBright)
                            MainTab.GAMES -> GlassGamesHubIcon(iconSize = 22.dp, accent = if (selected) navAccent else RoyalPurpleLight)
                            MainTab.SHOP -> GlassShopIcon(iconSize = 22.dp, tintAccent = if (selected) navAccent else LuminousTurquoise)
                            MainTab.REWARDS -> GlassRewardsIcon(iconSize = 22.dp, accent = if (selected) navAccent else Color(0xFFFDE047))
                            MainTab.PROFILE -> GlassProfileIcon(iconSize = 23.dp, accent = if (selected) navAccent else Color(0xFF8B5CF6))
                        }
                        Text(
                            text = tab.titleFa,
                            fontFamily = LocalAppFontFamily.current,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 10.5.sp,
                            color = if (selected) navAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
