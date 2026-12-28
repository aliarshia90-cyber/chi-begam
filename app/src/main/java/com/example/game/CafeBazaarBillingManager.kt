package com.example.game

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.example.BuildConfig

enum class BillingEnvironment(val labelFa: String) {
    TEST("محیط آزمایشی (تست)"),
    RELEASE("انتشار واقعی (کافه‌بازار)")
}

enum class ProductType {
    CONSUMABLE_COINS,
    NON_CONSUMABLE_REMOVE_ADS,
    CONSUMABLE_BUNDLE
}

data class StoreProduct(
    val sku: String,
    val titleFa: String,
    val descriptionFa: String,
    val type: ProductType,
    val coinAmount: Int = 0,
    val badgeFa: String? = null,
    val dynamicPriceText: String? = null // Populated strictly from live Cafe Bazaar SKU details
)

data class BillingTransactionRecord(
    val transactionId: String,
    val sku: String,
    val purchaseToken: String,
    val timestampMillis: Long,
    val coinsGranted: Int,
    val environment: BillingEnvironment,
    val restored: Boolean = false
)

sealed interface BillingState {
    data object Idle : BillingState
    data class Disconnected(val reasonFa: String) : BillingState
    data object Connecting : BillingState
    data class Connected(val environment: BillingEnvironment, val storeVersion: String?) : BillingState
}

sealed interface BillingPurchaseOutcome {
    data class Success(val record: BillingTransactionRecord) : BillingPurchaseOutcome
    data class Cancelled(val messageFa: String = "خرید توسط کاربر لغو شد.") : BillingPurchaseOutcome
    data class Unavailable(val reasonFa: String) : BillingPurchaseOutcome
    data class DuplicateIgnored(val sku: String) : BillingPurchaseOutcome
    data class Error(val messageFa: String) : BillingPurchaseOutcome
}

interface BillingGateway {
    val state: BillingState
    val products: List<StoreProduct>
    fun connect()
    fun launchPurchase(sku: String, existingTokens: Set<String>): BillingPurchaseOutcome
    fun restorePurchases(existingTokens: Set<String>): List<BillingTransactionRecord>
    fun disconnect()
}

/**
 * Cafe Bazaar official IAB architecture bridge.
 *
 * IMPORTANT: No fake or simulated real-money purchases are ever triggered here.
 * To activate live transactions in production:
 * 1. Register SKUs (`coins_100`, `coins_500`, `coins_1200`, `coins_3000`, `remove_ads`) in Cafe Bazaar Developer Panel.
 * 2. Add Cafe Bazaar Poolakey SDK + your RSA Public Key via AI Studio Secrets / BuildConfig.
 * 3. Replace `connect()` and `launchPurchase()` bodies with Poolakey `PaymentConnection`.
 */
class CafeBazaarBillingManager(
    private val context: Context,
    private val environment: BillingEnvironment = if (BuildConfig.DEBUG) BillingEnvironment.TEST else BillingEnvironment.RELEASE
) : BillingGateway {

    companion object {
        const val BAZAAR_PACKAGE_NAME = "com.farsitel.bazaar"
        const val BAZAAR_BILLING_ACTION = "ir.cafebazaar.pardakht.InAppBillingService.BIND"

        const val SKU_COINS_100 = "chimeegay_coins_100"
        const val SKU_COINS_500 = "chimeegay_coins_500"
        const val SKU_COINS_1200 = "chimeegay_coins_1200"
        const val SKU_COINS_3000 = "chimeegay_coins_3000"
        const val SKU_REMOVE_ADS = "chimeegay_remove_ads"

        val DEFAULT_CATALOG: List<StoreProduct> = listOf(
            StoreProduct(
                sku = SKU_COINS_100,
                titleFa = "بسته ۱۰۰ سکه",
                descriptionFa = "مناسب برای شروع سریع و استفاده از راهنماها",
                type = ProductType.CONSUMABLE_COINS,
                coinAmount = 100
            ),
            StoreProduct(
                sku = SKU_COINS_500,
                titleFa = "بسته ۵۰۰ سکه",
                descriptionFa = "انتخاب محبوب بازیکنان حرفه‌ای معماها",
                type = ProductType.CONSUMABLE_COINS,
                coinAmount = 500,
                badgeFa = "محبوب"
            ),
            StoreProduct(
                sku = SKU_COINS_1200,
                titleFa = "بسته ۱۲۰۰ سکه",
                descriptionFa = "مناسب برای باز کردن راهنماهای جدول، پازل و رمزگشا",
                type = ProductType.CONSUMABLE_COINS,
                coinAmount = 1200,
                badgeFa = "به‌صرفه"
            ),
            StoreProduct(
                sku = SKU_COINS_3000,
                titleFa = "صندوقچه ۳۰۰۰ سکه",
                descriptionFa = "بزرگ‌ترین بسته سکه برای فتح تمام ۹ بازی",
                type = ProductType.CONSUMABLE_COINS,
                coinAmount = 3000,
                badgeFa = "طلایی"
            ),
            StoreProduct(
                sku = SKU_REMOVE_ADS,
                titleFa = "حذف همیشگی تبلیغات",
                descriptionFa = "یک‌بار خرید دائمی • بازی بدون وقفه و کاملاً پاک (در نسخه متصل به تبلیغات فعال می‌شود)",
                type = ProductType.NON_CONSUMABLE_REMOVE_ADS,
                coinAmount = 0,
                badgeFa = "دائمی"
            )
        )
    }

    override var state: BillingState = BillingState.Idle
        private set

    override var products: List<StoreProduct> = DEFAULT_CATALOG
        private set

    private fun isBazaarInstalled(): Boolean = try {
        context.packageManager.getPackageInfo(BAZAAR_PACKAGE_NAME, 0)
        true
    } catch (_: PackageManager.NameNotFoundException) {
        false
    } catch (_: Exception) {
        false
    }

    private fun isBillingServiceResolvable(): Boolean = try {
        val intent = Intent(BAZAAR_BILLING_ACTION).apply { setPackage(BAZAAR_PACKAGE_NAME) }
        val matches = context.packageManager.queryIntentServices(intent, 0)
        matches.isNotEmpty()
    } catch (_: Exception) {
        false
    }

    override fun connect() {
        state = BillingState.Connecting
        if (!isBazaarInstalled()) {
            state = BillingState.Disconnected(
                "اپلیکیشن کافه‌بازار روی این دستگاه نصب نیست. پرداخت واقعی فقط در دستگاه دارای کافه‌بازار و کلید RSA فعال می‌شود."
            )
            return
        }
        if (!isBillingServiceResolvable()) {
            state = BillingState.Disconnected(
                "سرویس پرداخت درون‌برنامه‌ای کافه‌بازار در دسترس نیست. لطفاً کافه‌بازار را به‌روزرسانی کنید."
            )
            return
        }
        // Poolakey SDK + RSA public key are intentionally not mocked in this environment.
        state = BillingState.Disconnected(
            "معماری پرداخت آماده است (${environment.labelFa}). برای تراکنش واقعی، کلید عمومی RSA و اتصال نهایی Poolakey را در پروژه انتشار اضافه کنید."
        )
    }

    override fun launchPurchase(sku: String, existingTokens: Set<String>): BillingPurchaseOutcome {
        val product = products.firstOrNull { it.sku == sku }
            ?: return BillingPurchaseOutcome.Error("محصول انتخاب‌شده در کاتالوگ تعریف نشده است.")

        if (state !is BillingState.Connected) {
            return BillingPurchaseOutcome.Unavailable(
                "پرداخت واقعی برای «${product.titleFa}» در حال حاضر به درگاه رسمی کافه‌بازار متصل نیست. هیچ مبلغی کسر و هیچ سکه جعلی اضافه نشد."
            )
        }
        // Real Poolakey launch flow attaches here once signed APK + RSA key are provisioned.
        return BillingPurchaseOutcome.Unavailable(
            "اتصال نهایی Poolakey نیازمند کلید RSA انتشار کافه‌بازار است."
        )
    }

    override fun restorePurchases(existingTokens: Set<String>): List<BillingTransactionRecord> {
        // Real Poolakey `getPurchasedProducts` executes here once connected.
        return emptyList()
    }

    override fun disconnect() {
        state = BillingState.Idle
    }
}
