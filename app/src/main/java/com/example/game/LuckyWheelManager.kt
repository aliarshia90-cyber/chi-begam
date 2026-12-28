package com.example.game

import androidx.compose.ui.graphics.Color
import java.util.Calendar
import java.util.Locale
import kotlin.random.Random

enum class WheelRewardType {
    COINS,
    HINT_REVEAL,
    HINT_REMOVE,
    HINT_CLUE,
    XP_BOOST,
    COSMETIC_ITEM,
    SPECIAL_PACK
}

data class WheelSegment(
    val id: String,
    val labelFa: String,
    val shortLabelFa: String,
    val descriptionFa: String,
    val type: WheelRewardType,
    val amount: Int,
    val weight: Int,
    val color: Color,
    val cosmeticId: String? = null
)

data class WheelSpinResult(
    val segmentIndex: Int,
    val segment: WheelSegment,
    val grantedCosmeticAlreadyOwned: Boolean,
    val fallbackCoinsGranted: Int,
    val updatedSave: SaveData
)

object LuckyWheelManager {

    const val FALLBACK_COSMETIC_COINS = 45

    val SEGMENTS: List<WheelSegment> = listOf(
        WheelSegment(
            id = "w_coins_25",
            labelFa = "۲۵ سکه",
            shortLabelFa = "۲۵ سکه",
            descriptionFa = "۲۵ سکه طلایی به موجودی شما افزوده شد.",
            type = WheelRewardType.COINS,
            amount = 25,
            weight = 22,
            color = Color(0xFF1E3A5F)
        ),
        WheelSegment(
            id = "w_hint_reveal",
            labelFa = "راهنمای حرف",
            shortLabelFa = "حرف رایگان",
            descriptionFa = "۱ عدد راهنمای نمایش حرف رایگان دریافت کردید.",
            type = WheelRewardType.HINT_REVEAL,
            amount = 1,
            weight = 16,
            color = Color(0xFF0F766E)
        ),
        WheelSegment(
            id = "w_xp_80",
            labelFa = "۸۰ تجربه",
            shortLabelFa = "۸۰ XP",
            descriptionFa = "۸۰ امتیاز تجربه برای بالا بردن سطح بازیکن گرفتید.",
            type = WheelRewardType.XP_BOOST,
            amount = 80,
            weight = 18,
            color = Color(0xFF4C1D95)
        ),
        WheelSegment(
            id = "w_coins_50",
            labelFa = "۵۰ سکه",
            shortLabelFa = "۵۰ سکه",
            descriptionFa = "۵۰ سکه ارزشمند جایزه گرفتید!",
            type = WheelRewardType.COINS,
            amount = 50,
            weight = 14,
            color = Color(0xFFB45309)
        ),
        WheelSegment(
            id = "w_hint_remove",
            labelFa = "حذف اضافی",
            shortLabelFa = "حذف اضافی",
            descriptionFa = "۱ عدد راهنمای حذف حروف اضافی دریافت کردید.",
            type = WheelRewardType.HINT_REMOVE,
            amount = 1,
            weight = 12,
            color = Color(0xFF155E75)
        ),
        WheelSegment(
            id = "w_cosmetic_gold",
            labelFa = "قاب طلایی",
            shortLabelFa = "آیتم ویژه",
            descriptionFa = "قاب تزئینی «طلایی سلطنتی» (یا ۴۵ سکه در صورت داشتن).",
            type = WheelRewardType.COSMETIC_ITEM,
            amount = 1,
            weight = 6,
            color = Color(0xFF78350F),
            cosmeticId = "frame_royal_gold"
        ),
        WheelSegment(
            id = "w_coins_100",
            labelFa = "۱۰۰ سکه!",
            shortLabelFa = "۱۰۰ سکه",
            descriptionFa = "برد عالی! ۱۰۰ سکه طلایی به حساب شما واریز شد.",
            type = WheelRewardType.COINS,
            amount = 100,
            weight = 6,
            color = Color(0xFF065F46)
        ),
        WheelSegment(
            id = "w_special_pack",
            labelFa = "جایزه ویژه",
            shortLabelFa = "جایزه ویژه",
            descriptionFa = "۷۵ سکه + ۱ راهنمای سرنخ رایگان دریافت کردید!",
            type = WheelRewardType.SPECIAL_PACK,
            amount = 75,
            weight = 6,
            color = Color(0xFF831843)
        )
    )

    fun dateKey(calendar: Calendar = Calendar.getInstance()): String =
        String.format(
            Locale.US,
            "%04d-%02d-%02d",
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.DAY_OF_MONTH)
        )

    /**
     * Checks offline daily availability while guarding against simple device clock rollbacks:
     * 1. Date string must differ from last spin date.
     * 2. Current clock epoch cannot be more than 1 hour earlier than the last spin timestamp
     *    (prevents repeatedly winding the phone date backward to farm spins).
     */
    fun canSpinToday(
        save: SaveData,
        todayKey: String = dateKey(),
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        if (save.lastWheelSpinDate == todayKey) return false
        if (save.lastWheelSpinEpochMillis > 0L) {
            val oneHourMs = 3_600_000L
            if (nowMillis + oneHourMs < save.lastWheelSpinEpochMillis) {
                return false
            }
            // Also block lexicographically earlier dates when clock is rolled back
            if (save.lastWheelSpinDate.matches(Regex("\\d{4}-\\d{2}-\\d{2}")) &&
                todayKey < save.lastWheelSpinDate
            ) {
                return false
            }
        }
        return true
    }

    fun isClockRollbackDetected(
        save: SaveData,
        todayKey: String = dateKey(),
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        if (save.lastWheelSpinDate == todayKey) return false
        val oneHourMs = 3_600_000L
        if (save.lastWheelSpinEpochMillis > 0L && nowMillis + oneHourMs < save.lastWheelSpinEpochMillis) return true
        if (save.lastWheelSpinDate.matches(Regex("\\d{4}-\\d{2}-\\d{2}")) && todayKey < save.lastWheelSpinDate) return true
        return false
    }

    fun pickWeightedSegmentIndex(random: Random = Random.Default): Int {
        val total = SEGMENTS.sumOf { it.weight }
        var roll = random.nextInt(total)
        SEGMENTS.forEachIndexed { idx, seg ->
            roll -= seg.weight
            if (roll < 0) return idx
        }
        return 0
    }

    fun applySpinResult(
        save: SaveData,
        segmentIndex: Int,
        todayKey: String = dateKey(),
        nowMillis: Long = System.currentTimeMillis()
    ): WheelSpinResult {
        val safeIdx = segmentIndex.coerceIn(0, SEGMENTS.lastIndex)
        val seg = SEGMENTS[safeIdx]
        var next = save.copy(
            lastWheelSpinDate = todayKey,
            lastWheelSpinEpochMillis = nowMillis.coerceAtLeast(save.lastWheelSpinEpochMillis),
            wheelSpinCount = save.wheelSpinCount + 1
        )
        var alreadyOwned = false
        var fallbackCoins = 0

        when (seg.type) {
            WheelRewardType.COINS -> {
                next = next.copy(
                    coins = next.coins + seg.amount,
                    stats = next.stats.copy(totalCoinsEarned = next.stats.totalCoinsEarned + seg.amount)
                )
            }
            WheelRewardType.HINT_REVEAL -> {
                next = next.copy(inventory = next.inventory.add(HintType.REVEAL_LETTER, seg.amount))
            }
            WheelRewardType.HINT_REMOVE -> {
                next = next.copy(inventory = next.inventory.add(HintType.REMOVE_EXTRAS, seg.amount))
            }
            WheelRewardType.HINT_CLUE -> {
                next = next.copy(inventory = next.inventory.add(HintType.SHOW_CLUE, seg.amount))
            }
            WheelRewardType.XP_BOOST -> {
                next = next.copy(xp = next.xp + seg.amount)
            }
            WheelRewardType.COSMETIC_ITEM -> {
                val cid = seg.cosmeticId
                if (cid != null && cid !in next.ownedCosmetics) {
                    next = next.copy(ownedCosmetics = next.ownedCosmetics + cid)
                } else {
                    alreadyOwned = true
                    fallbackCoins = FALLBACK_COSMETIC_COINS
                    next = next.copy(
                        coins = next.coins + fallbackCoins,
                        stats = next.stats.copy(totalCoinsEarned = next.stats.totalCoinsEarned + fallbackCoins)
                    )
                }
            }
            WheelRewardType.SPECIAL_PACK -> {
                next = next.copy(
                    coins = next.coins + seg.amount,
                    inventory = next.inventory.add(HintType.SHOW_CLUE, 1),
                    stats = next.stats.copy(totalCoinsEarned = next.stats.totalCoinsEarned + seg.amount)
                )
            }
        }

        return WheelSpinResult(
            segmentIndex = safeIdx,
            segment = seg,
            grantedCosmeticAlreadyOwned = alreadyOwned,
            fallbackCoinsGranted = fallbackCoins,
            updatedSave = next
        )
    }
}
