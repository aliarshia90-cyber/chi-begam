package com.example.game

object HintManager {

    sealed interface PurchaseResult {
        data class Success(val updatedSave: SaveData, val usedInventory: Boolean, val coinsSpent: Int) : PurchaseResult
        data class InsufficientCoins(val required: Int, val current: Int) : PurchaseResult
    }

    /**
     * Consumes one hint from inventory first (free), otherwise spends coins.
     * Ensures balance never becomes negative.
     */
    fun acquireHint(saveData: SaveData, hintType: HintType): PurchaseResult {
        val afterInventory = saveData.inventory.consume(hintType)
        if (afterInventory != null) {
            return PurchaseResult.Success(
                updatedSave = saveData.copy(
                    inventory = afterInventory,
                    stats = saveData.stats.copy(totalHintsUsed = saveData.stats.totalHintsUsed + 1)
                ),
                usedInventory = true,
                coinsSpent = 0
            )
        }
        val cost = hintType.coinCost
        val newBalance = CoinManager.spend(saveData.coins, cost)
            ?: return PurchaseResult.InsufficientCoins(required = cost, current = saveData.coins)
        return PurchaseResult.Success(
            updatedSave = saveData.copy(
                coins = newBalance,
                stats = saveData.stats.copy(
                    totalHintsUsed = saveData.stats.totalHintsUsed + 1,
                    totalCoinsSpent = saveData.stats.totalCoinsSpent + cost
                )
            ),
            usedInventory = false,
            coinsSpent = cost
        )
    }

    fun buySingleHintItem(saveData: SaveData, hintType: HintType): PurchaseResult {
        val cost = hintType.coinCost
        val newBalance = CoinManager.spend(saveData.coins, cost)
            ?: return PurchaseResult.InsufficientCoins(required = cost, current = saveData.coins)
        return PurchaseResult.Success(
            updatedSave = saveData.copy(
                coins = newBalance,
                inventory = saveData.inventory.add(hintType, 1),
                stats = saveData.stats.copy(
                    totalCoinsSpent = saveData.stats.totalCoinsSpent + cost
                )
            ),
            usedInventory = false,
            coinsSpent = cost
        )
    }

    fun buyBundle(saveData: SaveData, bundle: ShopBundle): PurchaseResult {
        val newBalance = CoinManager.spend(saveData.coins, bundle.coinCost)
            ?: return PurchaseResult.InsufficientCoins(required = bundle.coinCost, current = saveData.coins)
        var newInventory = saveData.inventory
        for ((type, count) in bundle.grants) {
            newInventory = newInventory.add(type, count)
        }
        return PurchaseResult.Success(
            updatedSave = saveData.copy(
                coins = newBalance,
                inventory = newInventory,
                stats = saveData.stats.copy(
                    totalCoinsSpent = saveData.stats.totalCoinsSpent + bundle.coinCost
                )
            ),
            usedInventory = false,
            coinsSpent = bundle.coinCost
        )
    }
}
