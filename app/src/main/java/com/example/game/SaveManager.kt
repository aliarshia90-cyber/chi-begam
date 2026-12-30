package com.example.game

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class SaveManager(
    private val saveFile: File,
    private val legacyV1File: File? = null
) {

    constructor(context: Context) : this(
        saveFile = File(context.filesDir, SAVE_FILE_V2),
        legacyV1File = File(context.filesDir, SAVE_FILE_V1)
    )

    fun hasBackupFile(): Boolean =
        legacyV1File?.let { File(it.parentFile, SAVE_BACKUP_V1).exists() } ?: false

    fun load(): SaveData {
        return try {
            when {
                saveFile.exists() && saveFile.length() > 0L -> {
                    val raw = saveFile.readText(Charsets.UTF_8)
                    val parsed = parseJson(raw)
                    if (parsed.schemaVersion < SaveData.CURRENT_SCHEMA_VERSION) {
                        val backupFile = File(saveFile.parentFile, "chimeegay_save_v${parsed.schemaVersion}.bak.json")
                        if (!backupFile.exists()) {
                            try {
                                backupFile.writeText(raw, Charsets.UTF_8)
                            } catch (_: Exception) {
                            }
                        }
                        val migrated = parsed.copy(schemaVersion = SaveData.CURRENT_SCHEMA_VERSION)
                        save(migrated)
                        migrated
                    } else {
                        parsed
                    }
                }
                legacyV1File != null && legacyV1File.exists() && legacyV1File.length() > 0L -> {
                    // Phase 1: Backup v1 before migrating seamlessly to v2
                    val rawV1 = legacyV1File.readText(Charsets.UTF_8)
                    val backupFile = File(legacyV1File.parentFile, SAVE_BACKUP_V1)
                    if (!backupFile.exists()) {
                        try {
                            backupFile.writeText(rawV1, Charsets.UTF_8)
                        } catch (_: Exception) {
                        }
                    }
                    val migrated = parseJson(rawV1).copy(schemaVersion = SaveData.CURRENT_SCHEMA_VERSION)
                    save(migrated)
                    migrated
                }
                else -> SaveData()
            }
        } catch (_: Exception) {
            SaveData()
        }
    }

    fun save(data: SaveData) {
        try {
            saveFile.parentFile?.mkdirs()
            val tempFile = File(saveFile.parentFile, "${saveFile.name}.tmp")
            val json = toJsonString(data)
            tempFile.writeText(json, Charsets.UTF_8)
            if (saveFile.exists()) saveFile.delete()
            if (!tempFile.renameTo(saveFile)) {
                saveFile.writeText(json, Charsets.UTF_8)
                tempFile.delete()
            }
        } catch (_: Exception) {
        }
    }

    fun reset(): SaveData {
        try {
            if (saveFile.exists()) saveFile.delete()
        } catch (_: Exception) {
        }
        val fresh = SaveData()
        save(fresh)
        return fresh
    }

    companion object {
        private const val SAVE_FILE_V1 = "chimeegay_save_v1.json"
        private const val SAVE_BACKUP_V1 = "chimeegay_save_v1.bak.json"
        private const val SAVE_FILE_V2 = "chimeegay_save_v2.json"

        fun toJsonString(data: SaveData): String {
            val root = JSONObject()
            root.put("schemaVersion", SaveData.CURRENT_SCHEMA_VERSION)
            root.put("coins", data.coins.coerceAtLeast(0))
            root.put("xp", data.xp.coerceAtLeast(0))
            root.put("lastPlayedLevelId", data.lastPlayedLevelId.coerceAtLeast(1))
            root.put("lastPlayedHubGame", data.lastPlayedHubGame)
            root.put("lastDailyRewardDate", data.lastDailyRewardDate)
            root.put("lastChestOpenDate", data.lastChestOpenDate)
            root.put("dailyLoginStreak", data.dailyLoginStreak.coerceAtLeast(0))
            root.put("adsRemoved", data.adsRemoved)

            val progressArr = JSONArray()
            for (p in data.levelProgress.values.sortedBy { it.levelId }) {
                progressArr.put(
                    JSONObject().apply {
                        put("levelId", p.levelId)
                        put("completed", p.completed)
                        put("rewardClaimed", p.rewardClaimed)
                        put("stars", p.stars.coerceIn(0, 3))
                        put("score", p.score.coerceAtLeast(0))
                        put("attempts", p.attempts.coerceAtLeast(0))
                        put("hintsUsed", p.hintsUsed.coerceAtLeast(0))
                        put("skipped", p.skipped)
                    }
                )
            }
            root.put("levelProgress", progressArr)

            root.put("completedWordConnect", JSONArray(data.completedWordConnect.sorted()))
            root.put("completedSudokus", JSONArray(data.completedSudokus.sorted()))
            root.put("savedSudokuJson", data.savedSudokuJson)
            val savedClassicObj = JSONObject()
            data.savedClassicSessions.forEach { (id, payload) ->
                if (payload.isNotBlank()) savedClassicObj.put(id.toString(), payload)
            }
            root.put("savedClassicSessions", savedClassicObj)
            root.put("completedCrosswords", JSONArray(data.completedCrosswords.sorted()))
            val savedCwObj = JSONObject()
            data.savedCrosswords.forEach { (id, payload) ->
                if (payload.isNotBlank()) savedCwObj.put(id.toString(), payload)
            }
            root.put("savedCrosswords", savedCwObj)
            root.put("completedPuzzles", JSONArray(data.completedPuzzles.sorted()))
            root.put("completedMazes", JSONArray(data.completedMazes.sorted()))
            root.put("completedDecoders", JSONArray(data.completedDecoders.sorted()))
            root.put("completedTriviaSets", JSONArray(data.completedTriviaSets.sorted()))
            root.put("claimedAchievements", JSONArray(data.claimedAchievements.sorted()))
            root.put("claimedMissions", JSONArray(data.claimedMissions.sorted()))
            root.put("claimedCategoryRewards", JSONArray(data.claimedCategoryRewards.sorted()))
            root.put("completedDailyDates", JSONArray(data.completedDailyDates.sorted()))
            root.put("completedMysteryChambers", JSONArray(data.completedMysteryChambers.sorted()))
            root.put("lastWheelSpinDate", data.lastWheelSpinDate)
            root.put("lastWheelSpinEpochMillis", data.lastWheelSpinEpochMillis)
            root.put("wheelSpinCount", data.wheelSpinCount.coerceAtLeast(0))
            root.put("ownedCosmetics", JSONArray(data.ownedCosmetics.sorted()))
            root.put("equippedFrameId", data.equippedFrameId)
            root.put("equippedEffectId", data.equippedEffectId)
            root.put("equippedBackdropId", data.equippedBackdropId)
            root.put("equippedAvatarId", data.equippedAvatarId)

            val memoryBestMovesObj = JSONObject()
            data.memoryBestMoves.forEach { (k, v) -> memoryBestMovesObj.put(k.toString(), v) }
            root.put("memoryBestMoves", memoryBestMovesObj)
            val memoryBestScoresObj = JSONObject()
            data.memoryBestScores.forEach { (k, v) -> memoryBestScoresObj.put(k.toString(), v) }
            root.put("memoryBestScores", memoryBestScoresObj)
            root.put("differenceCompleted", JSONArray(data.differenceCompleted.sorted()))
            val differenceBestScoresObj = JSONObject()
            data.differenceBestScores.forEach { (k, v) -> differenceBestScoresObj.put(k.toString(), v) }
            root.put("differenceBestScores", differenceBestScoresObj)
            root.put("blitzBestScore", data.blitzBestScore.coerceAtLeast(0))
            root.put("blitzBestCorrect", data.blitzBestCorrect.coerceAtLeast(0))
            root.put("blitzGamesPlayed", data.blitzGamesPlayed.coerceAtLeast(0))
            root.put("dailyBlitzBestScore", data.dailyBlitzBestScore.coerceAtLeast(0))
            root.put("dailyBlitzDate", data.dailyBlitzDate)

            val txArr = JSONArray()
            data.transactions.forEach { tx ->
                txArr.put(
                    JSONObject().apply {
                        put("transactionId", tx.transactionId)
                        put("sku", tx.sku)
                        put("purchaseToken", tx.purchaseToken)
                        put("timestampMillis", tx.timestampMillis)
                        put("coinsGranted", tx.coinsGranted)
                        put("environment", tx.environment.name)
                        put("restored", tx.restored)
                    }
                )
            }
            root.put("transactions", txArr)

            val ledgerArr = JSONArray()
            data.coinLedger.take(60).forEach { entry ->
                ledgerArr.put(
                    JSONObject().apply {
                        put("timestampMillis", entry.timestampMillis)
                        put("delta", entry.delta)
                        put("reasonFa", entry.reasonFa)
                        put("balanceAfter", entry.balanceAfter)
                    }
                )
            }
            root.put("coinLedger", ledgerArr)

            root.put(
                "inventory",
                JSONObject().apply {
                    put("revealLetter", data.inventory.revealLetter.coerceAtLeast(0))
                    put("removeExtras", data.inventory.removeExtras.coerceAtLeast(0))
                    put("showClue", data.inventory.showClue.coerceAtLeast(0))
                    put("skipLevel", data.inventory.skipLevel.coerceAtLeast(0))
                }
            )

            root.put(
                "settings",
                JSONObject().apply {
                    put("musicEnabled", data.settings.musicEnabled)
                    put("sfxEnabled", data.settings.sfxEnabled)
                    put("masterMuted", data.settings.masterMuted)
                    put("vibrationEnabled", data.settings.vibrationEnabled)
                    put("themeMode", data.settings.themeMode.name)
                    put("fontChoice", data.settings.fontChoice.name)
                    put("musicVolume", data.settings.musicVolume.toDouble())
                    put("sfxVolume", data.settings.sfxVolume.toDouble())
                    put("uiVolume", data.settings.uiVolume.toDouble())
                    put("graphicsQuality", data.settings.graphicsQuality.name)
                    put("reduceAnimations", data.settings.reduceAnimations)
                    put("blurIntensity", data.settings.blurIntensity.toDouble())
                    put("animationIntensity", data.settings.animationIntensity.toDouble())
                    put("fontScale", data.settings.fontScale.toDouble())
                    put("showTimer", data.settings.showTimer)
                    put("notificationsEnabled", data.settings.notificationsEnabled)
                }
            )

            root.put(
                "stats",
                JSONObject().apply {
                    put("totalCorrect", data.stats.totalCorrect.coerceAtLeast(0))
                    put("totalWrongAttempts", data.stats.totalWrongAttempts.coerceAtLeast(0))
                    put("totalHintsUsed", data.stats.totalHintsUsed.coerceAtLeast(0))
                    put("totalNoHintWins", data.stats.totalNoHintWins.coerceAtLeast(0))
                    put("totalCoinsEarned", data.stats.totalCoinsEarned.coerceAtLeast(0))
                    put("totalCoinsSpent", data.stats.totalCoinsSpent.coerceAtLeast(0))
                    put("totalScore", data.stats.totalScore.coerceAtLeast(0))
                    put("triviaAnswered", data.stats.triviaAnswered.coerceAtLeast(0))
                    put("triviaCorrect", data.stats.triviaCorrect.coerceAtLeast(0))
                    put("triviaBestStreak", data.stats.triviaBestStreak.coerceAtLeast(0))
                    put("triviaBestScore", data.stats.triviaBestScore.coerceAtLeast(0))
                    put("currentWinStreak", data.stats.currentWinStreak.coerceAtLeast(0))
                    put("bestWinStreak", data.stats.bestWinStreak.coerceAtLeast(0))
                }
            )
            return root.toString()
        }

        private fun parseIntSet(arr: JSONArray?): Set<Int> {
            if (arr == null) return emptySet()
            return buildSet {
                for (i in 0 until arr.length()) {
                    add(arr.optInt(i))
                }
            }
        }

        private fun parseIntScoreMap(obj: JSONObject?): Map<Int, Int> {
            if (obj == null) return emptyMap()
            val result = mutableMapOf<Int, Int>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val intKey = key.toIntOrNull() ?: continue
                result[intKey] = obj.optInt(key, 0).coerceAtLeast(0)
            }
            return result
        }

        private fun parseStringSet(arr: JSONArray?): Set<String> {
            if (arr == null) return emptySet()
            return buildSet {
                for (i in 0 until arr.length()) {
                    val s = arr.optString(i, "")
                    if (s.isNotBlank()) add(s)
                }
            }
        }

        fun parseJson(raw: String): SaveData {
            val root = JSONObject(raw)
            val progressMap = mutableMapOf<Int, LevelProgress>()
            val progressArr = root.optJSONArray("levelProgress")
            if (progressArr != null) {
                for (i in 0 until progressArr.length()) {
                    val pObj = progressArr.optJSONObject(i) ?: continue
                    val id = pObj.optInt("levelId", -1)
                    if (id <= 0) continue
                    progressMap[id] = LevelProgress(
                        levelId = id,
                        completed = pObj.optBoolean("completed", false),
                        rewardClaimed = pObj.optBoolean("rewardClaimed", false),
                        stars = pObj.optInt("stars", 0).coerceIn(0, 3),
                        score = pObj.optInt("score", 0).coerceAtLeast(0),
                        attempts = pObj.optInt("attempts", 0).coerceAtLeast(0),
                        hintsUsed = pObj.optInt("hintsUsed", 0).coerceAtLeast(0),
                        skipped = pObj.optBoolean("skipped", false)
                    )
                }
            }

            val txList = mutableListOf<BillingTransactionRecord>()
            val txArr = root.optJSONArray("transactions")
            if (txArr != null) {
                for (i in 0 until txArr.length()) {
                    val t = txArr.optJSONObject(i) ?: continue
                    val envName = t.optString("environment", BillingEnvironment.TEST.name)
                    val env = BillingEnvironment.entries.firstOrNull { it.name == envName } ?: BillingEnvironment.TEST
                    txList.add(
                        BillingTransactionRecord(
                            transactionId = t.optString("transactionId", ""),
                            sku = t.optString("sku", ""),
                            purchaseToken = t.optString("purchaseToken", ""),
                            timestampMillis = t.optLong("timestampMillis", 0L),
                            coinsGranted = t.optInt("coinsGranted", 0),
                            environment = env,
                            restored = t.optBoolean("restored", false)
                        )
                    )
                }
            }

            val invObj = root.optJSONObject("inventory")
            val inventory = HintInventory(
                revealLetter = invObj?.optInt("revealLetter", 2)?.coerceAtLeast(0) ?: 2,
                removeExtras = invObj?.optInt("removeExtras", 1)?.coerceAtLeast(0) ?: 1,
                showClue = invObj?.optInt("showClue", 2)?.coerceAtLeast(0) ?: 2,
                skipLevel = invObj?.optInt("skipLevel", 0)?.coerceAtLeast(0) ?: 0
            )

            val setObj = root.optJSONObject("settings")
            val themeName = setObj?.optString("themeMode", ThemeMode.CLASSIC.name) ?: ThemeMode.CLASSIC.name
            val fontName = setObj?.optString("fontChoice", com.example.ui.theme.AppFontChoice.VAZIRMATN.name)
                ?: com.example.ui.theme.AppFontChoice.VAZIRMATN.name
            val gfxName = setObj?.optString("graphicsQuality", GraphicsQuality.HIGH.name) ?: GraphicsQuality.HIGH.name
            val settings = GameSettings(
                musicEnabled = setObj?.optBoolean("musicEnabled", true) ?: true,
                sfxEnabled = setObj?.optBoolean("sfxEnabled", true) ?: true,
                masterMuted = setObj?.optBoolean("masterMuted", false) ?: false,
                vibrationEnabled = setObj?.optBoolean("vibrationEnabled", true) ?: true,
                themeMode = ThemeMode.fromLegacy(themeName),
                fontChoice = com.example.ui.theme.AppFontChoice.fromKey(fontName),
                musicVolume = (setObj?.optDouble("musicVolume", 0.55) ?: 0.55).toFloat().coerceIn(0f, 1f),
                sfxVolume = (setObj?.optDouble("sfxVolume", 0.85) ?: 0.85).toFloat().coerceIn(0f, 1f),
                uiVolume = (setObj?.optDouble("uiVolume", 0.70) ?: 0.70).toFloat().coerceIn(0f, 1f),
                graphicsQuality = GraphicsQuality.entries.firstOrNull { it.name == gfxName } ?: GraphicsQuality.HIGH,
                reduceAnimations = setObj?.optBoolean("reduceAnimations", false) ?: false,
                blurIntensity = (setObj?.optDouble("blurIntensity", 0.70) ?: 0.70).toFloat().coerceIn(0f, 1f),
                animationIntensity = (setObj?.optDouble("animationIntensity", 0.85) ?: 0.85).toFloat().coerceIn(0f, 1f),
                fontScale = (setObj?.optDouble("fontScale", 1.0) ?: 1.0).toFloat().coerceIn(0.85f, 1.25f),
                showTimer = setObj?.optBoolean("showTimer", true) ?: true,
                notificationsEnabled = setObj?.optBoolean("notificationsEnabled", true) ?: true
            )

            val statsObj = root.optJSONObject("stats")
            val stats = GameStats(
                totalCorrect = statsObj?.optInt("totalCorrect", 0)?.coerceAtLeast(0) ?: 0,
                totalWrongAttempts = statsObj?.optInt("totalWrongAttempts", 0)?.coerceAtLeast(0) ?: 0,
                totalHintsUsed = statsObj?.optInt("totalHintsUsed", 0)?.coerceAtLeast(0) ?: 0,
                totalNoHintWins = statsObj?.optInt("totalNoHintWins", 0)?.coerceAtLeast(0) ?: 0,
                totalCoinsEarned = statsObj?.optInt("totalCoinsEarned", 0)?.coerceAtLeast(0) ?: 0,
                totalCoinsSpent = statsObj?.optInt("totalCoinsSpent", 0)?.coerceAtLeast(0) ?: 0,
                totalScore = statsObj?.optInt("totalScore", 0)?.coerceAtLeast(0) ?: 0,
                triviaAnswered = statsObj?.optInt("triviaAnswered", 0)?.coerceAtLeast(0) ?: 0,
                triviaCorrect = statsObj?.optInt("triviaCorrect", 0)?.coerceAtLeast(0) ?: 0,
                triviaBestStreak = statsObj?.optInt("triviaBestStreak", 0)?.coerceAtLeast(0) ?: 0,
                triviaBestScore = statsObj?.optInt("triviaBestScore", 0)?.coerceAtLeast(0) ?: 0,
                currentWinStreak = statsObj?.optInt("currentWinStreak", 0)?.coerceAtLeast(0) ?: 0,
                bestWinStreak = statsObj?.optInt("bestWinStreak", 0)?.coerceAtLeast(0) ?: 0
            )

            val savedCwMap = mutableMapOf<Int, String>()
            val savedCwObj = root.optJSONObject("savedCrosswords")
            if (savedCwObj != null) {
                val keys = savedCwObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val id = k.toIntOrNull() ?: continue
                    val value = savedCwObj.optString(k, "")
                    if (value.isNotBlank()) savedCwMap[id] = value
                }
            }

            val savedClassicMap = mutableMapOf<Int, String>()
            val savedClassicObj = root.optJSONObject("savedClassicSessions")
            if (savedClassicObj != null) {
                val keys = savedClassicObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val id = k.toIntOrNull() ?: continue
                    val value = savedClassicObj.optString(k, "")
                    if (value.isNotBlank()) savedClassicMap[id] = value
                }
            }

            val ledgerList = mutableListOf<CoinLedgerEntry>()
            val ledgerArr = root.optJSONArray("coinLedger")
            if (ledgerArr != null) {
                for (i in 0 until ledgerArr.length()) {
                    val obj = ledgerArr.optJSONObject(i) ?: continue
                    ledgerList.add(
                        CoinLedgerEntry(
                            timestampMillis = obj.optLong("timestampMillis", 0L),
                            delta = obj.optInt("delta", 0),
                            reasonFa = obj.optString("reasonFa", ""),
                            balanceAfter = obj.optInt("balanceAfter", 0).coerceAtLeast(0)
                        )
                    )
                }
            }

            val rawLastHub = root.optString("lastPlayedHubGame", HubGameId.WORD_CONNECT.name)
            val safeLastHub = if (rawLastHub == "MAZE") HubGameId.WORD_CONNECT.name else rawLastHub

            return SaveData(
                schemaVersion = root.optInt("schemaVersion", SaveData.CURRENT_SCHEMA_VERSION).coerceAtLeast(1),
                coins = root.optInt("coins", CoinManager.INITIAL_COINS).coerceAtLeast(0),
                xp = root.optInt("xp", 0).coerceAtLeast(0),
                lastPlayedLevelId = root.optInt("lastPlayedLevelId", 1).coerceAtLeast(1),
                lastPlayedHubGame = safeLastHub,
                levelProgress = progressMap,
                completedWordConnect = parseIntSet(root.optJSONArray("completedWordConnect")),
                completedSudokus = parseIntSet(root.optJSONArray("completedSudokus")),
                savedSudokuJson = root.optString("savedSudokuJson", ""),
                savedClassicSessions = savedClassicMap,
                completedCrosswords = parseIntSet(root.optJSONArray("completedCrosswords")),
                savedCrosswords = savedCwMap,
                completedPuzzles = parseIntSet(root.optJSONArray("completedPuzzles")),
                completedMazes = parseIntSet(root.optJSONArray("completedMazes")),
                completedDecoders = parseIntSet(root.optJSONArray("completedDecoders")),
                completedTriviaSets = parseStringSet(root.optJSONArray("completedTriviaSets")),
                claimedAchievements = parseStringSet(root.optJSONArray("claimedAchievements")),
                claimedMissions = parseStringSet(root.optJSONArray("claimedMissions")),
                claimedCategoryRewards = parseStringSet(root.optJSONArray("claimedCategoryRewards")),
                lastDailyRewardDate = root.optString("lastDailyRewardDate", ""),
                lastChestOpenDate = root.optString("lastChestOpenDate", ""),
                dailyLoginStreak = root.optInt("dailyLoginStreak", 0).coerceAtLeast(0),
                adsRemoved = root.optBoolean("adsRemoved", false),
                transactions = txList,
                coinLedger = ledgerList.take(60),
                inventory = inventory,
                settings = settings,
                completedDailyDates = parseStringSet(root.optJSONArray("completedDailyDates")).filter { it.matches(Regex("\\d{4}-\\d{2}-\\d{2}")) }.toSet(),
                completedMysteryChambers = parseIntSet(root.optJSONArray("completedMysteryChambers")),
                lastWheelSpinDate = root.optString("lastWheelSpinDate", ""),
                lastWheelSpinEpochMillis = root.optLong("lastWheelSpinEpochMillis", 0L).coerceAtLeast(0L),
                wheelSpinCount = root.optInt("wheelSpinCount", 0).coerceAtLeast(0),
                ownedCosmetics = parseStringSet(root.optJSONArray("ownedCosmetics")),
                equippedFrameId = root.optString("equippedFrameId", "frame_default").ifBlank { "frame_default" },
                equippedEffectId = root.optString("equippedEffectId", "fx_default").ifBlank { "fx_default" },
                equippedBackdropId = root.optString("equippedBackdropId", "bg_default").ifBlank { "bg_default" },
                equippedAvatarId = root.optString("equippedAvatarId", "avatar_default").ifBlank { "avatar_default" },
                memoryBestMoves = parseIntScoreMap(root.optJSONObject("memoryBestMoves")),
                memoryBestScores = parseIntScoreMap(root.optJSONObject("memoryBestScores")),
                differenceCompleted = parseIntSet(root.optJSONArray("differenceCompleted")),
                differenceBestScores = parseIntScoreMap(root.optJSONObject("differenceBestScores")),
                blitzBestScore = root.optInt("blitzBestScore", 0).coerceAtLeast(0),
                blitzBestCorrect = root.optInt("blitzBestCorrect", 0).coerceAtLeast(0),
                blitzGamesPlayed = root.optInt("blitzGamesPlayed", 0).coerceAtLeast(0),
                dailyBlitzBestScore = root.optInt("dailyBlitzBestScore", 0).coerceAtLeast(0),
                dailyBlitzDate = root.optString("dailyBlitzDate", ""),
                stats = stats
            )
        }
    }
}
