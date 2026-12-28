package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.BillingState
import com.example.game.CoinManager
import com.example.game.HintType
import com.example.game.PersianText
import com.example.game.ProductType
import com.example.game.SaveData
import com.example.game.ShopBundle
import com.example.game.StoreProduct
import com.example.ui.components.ChunkyButton
import com.example.ui.components.CoinPill
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassChestIcon
import com.example.ui.components.GlassCoinIcon
import com.example.ui.components.GlassRewardsIcon
import com.example.ui.components.GlassShopIcon
import com.example.ui.components.WarmCartoonBackground
import com.example.ui.theme.CoinGoldDark
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EstedadFontFamily
import com.example.ui.theme.LuminousTurquoise
import com.example.ui.theme.NumericSemiBoldStyle
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SuccessGreen

private val SHOP_TABS = listOf("سکه‌ها", "بسته‌های ویژه", "راهنماها", "جایزه‌ها", "خریدهای من")

@Composable
fun ShopScreen(
    saveData: SaveData,
    billingState: BillingState,
    storeProducts: List<StoreProduct>,
    onBuySingleHint: (HintType) -> Unit,
    onBuyBundle: (ShopBundle) -> Unit,
    onRequestBazaarPurchase: (String) -> Unit,
    onRefreshBilling: () -> Unit,
    onRestorePurchases: () -> Unit,
    onOpenRewards: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    WarmCartoonBackground(accentBlob = PremiumGold) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Luxury Boutique Top Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassShopIcon(iconSize = 32.dp, tintAccent = PremiumGold)
                    Column {
                        Text(
                            text = "فروشگاه لوکس",
                            fontFamily = EstedadFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 23.sp,
                            color = PremiumGold
                        )
                        Text(
                            text = "درگاه رسمی کافه‌بازار • قیمت زنده",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                CoinPill(coins = saveData.coins, onClick = {})
            }

            // Frosted 5-Tab selector
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(SHOP_TABS.indices.toList()) { idx ->
                    val active = selectedTab == idx
                    GlassCard(
                        cornerRadius = 15.dp,
                        borderColor = if (active) PremiumGold else null,
                        backgroundColor = if (active) PremiumGold.copy(alpha = 0.90f) else null,
                        onClick = { selectedTab = idx },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("shop_tab_$idx")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 15.dp, vertical = 10.dp)) {
                            Text(
                                text = SHOP_TABS[idx],
                                color = if (active) DeepNavy else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
                            )
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        item {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = DeepNavy,
                                shadowElevation = 10.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(118.dp)
                                    .border(
                                        1.4.dp,
                                        Brush.linearGradient(listOf(PremiumGold.copy(alpha = 0.85f), Color.White.copy(alpha = 0.3f))),
                                        RoundedCornerShape(24.dp)
                                    )
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_shop_banner_1798406921391),
                                        contentDescription = "بنر فروشگاه",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Brush.horizontalGradient(listOf(Color(0xE8070C1E), Color(0x704C1D95))))
                                    )
                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.CenterStart)
                                            .padding(18.dp),
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Text(
                                            text = "بسته‌های رسمی کافه‌بازار",
                                            fontFamily = EstedadFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "قیمت‌ها بدون عدد ساختگی، مستقیم از کافه‌بازار دریافت می‌شوند.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFFE2E8F0)
                                        )
                                    }
                                }
                            }
                        }
                        item {
                            BillingStatusBanner(billingState = billingState, onRefresh = onRefreshBilling)
                        }
                        itemsIndexed(storeProducts, key = { _, p -> p.sku }) { index, product ->
                            val isRemoveAds = product.type == ProductType.NON_CONSUMABLE_REMOVE_ADS
                            val owned = isRemoveAds && saveData.adsRemoved
                            val isRecommended = product.sku == com.example.game.CafeBazaarBillingManager.SKU_COINS_1000
                            val coinBadgeSize = if (isRecommended) 42.dp else (32 + (index.coerceAtMost(2) * 5)).dp
                            GlassCard(
                                borderColor = when {
                                    owned -> SuccessGreen
                                    isRecommended -> PremiumGold
                                    product.badgeFa != null -> LuminousTurquoise.copy(alpha = 0.72f)
                                    else -> null
                                },
                                backgroundColor = if (isRecommended) PremiumGold.copy(alpha = 0.14f) else null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("bazaar_sku_${product.sku}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(
                                                Brush.radialGradient(
                                                    if (isRemoveAds) listOf(RoyalPurple.copy(alpha = 0.42f), Color.Transparent)
                                                    else listOf(PremiumGold.copy(alpha = 0.36f), Color.Transparent)
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isRemoveAds) {
                                            Icon(
                                                imageVector = Icons.Rounded.Block,
                                                contentDescription = null,
                                                tint = RoyalPurple,
                                                modifier = Modifier.size(30.dp)
                                            )
                                        } else {
                                            GlassCoinIcon(iconSize = coinBadgeSize)
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                text = product.titleFa,
                                                fontFamily = EstedadFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            if (product.badgeFa != null) {
                                                Surface(shape = RoundedCornerShape(8.dp), color = PremiumGold.copy(alpha = 0.24f)) {
                                                    Text(
                                                        text = product.badgeFa,
                                                        color = PremiumGold,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = product.descriptionFa,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = product.dynamicPriceText ?: "قیمت زنده پس از اتصال به کافه‌بازار",
                                            style = NumericSemiBoldStyle.copy(fontSize = 12.sp),
                                            color = if (isRecommended) PremiumGold else LuminousTurquoise
                                        )
                                    }
                                    ChunkyButton(
                                        text = if (owned) "فعال" else "خرید",
                                        enabled = !owned,
                                        onClick = { onRequestBazaarPurchase(product.sku) },
                                        containerColor = if (billingState is BillingState.Connected) PremiumGold else MaterialTheme.colorScheme.surfaceVariant,
                                        ledgeColor = if (billingState is BillingState.Connected) CoinGoldDark else MaterialTheme.colorScheme.outline,
                                        contentColor = if (billingState is BillingState.Connected) DeepNavy else MaterialTheme.colorScheme.onSurface,
                                        height = 44.dp,
                                        modifier = Modifier.size(width = 88.dp, height = 49.dp)
                                    )
                                }
                            }
                        }
                    }

                    1 -> {
                        // Coin-purchasable Special Offer Bundles
                        items(CoinManager.SHOP_BUNDLES, key = { it.id }) { bundle ->
                            GlassCard(
                                borderColor = if (bundle.badgeFa != null) PremiumGold.copy(alpha = 0.72f) else RoyalPurple.copy(alpha = 0.50f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("shop_bundle_${bundle.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            GlassChestIcon(iconSize = 40.dp)
                                            Text(
                                                text = bundle.titleFa,
                                                fontFamily = EstedadFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 16.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        if (bundle.badgeFa != null) {
                                            Surface(shape = RoundedCornerShape(8.dp), color = RoyalPurple.copy(alpha = 0.28f)) {
                                                Text(
                                                    text = bundle.badgeFa,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = bundle.subtitleFa,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    ChunkyButton(
                                        text = "خرید با ${PersianText.toPersianDigits(bundle.coinCost)} سکه",
                                        onClick = { onBuyBundle(bundle) },
                                        containerColor = PremiumGold,
                                        ledgeColor = CoinGoldDark,
                                        contentColor = DeepNavy,
                                        modifier = Modifier.fillMaxWidth(),
                                        height = 46.dp
                                    )
                                }
                            }
                        }
                    }

                    2 -> {
                        items(HintType.entries) { type ->
                            val ownedCount = saveData.inventory.countOf(type)
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(LuminousTurquoise.copy(alpha = 0.20f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = LuminousTurquoise)
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(
                                            text = type.titleFa,
                                            fontFamily = EstedadFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${type.descriptionFa} • موجودی: ${PersianText.toPersianDigits(ownedCount)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    ChunkyButton(
                                        text = PersianText.toPersianDigits(type.coinCost),
                                        onClick = { onBuySingleHint(type) },
                                        containerColor = LuminousTurquoise,
                                        ledgeColor = Color(0xFF0F766E),
                                        contentColor = DeepNavy,
                                        height = 44.dp,
                                        modifier = Modifier.size(width = 80.dp, height = 49.dp)
                                    )
                                }
                            }
                        }
                    }

                    3 -> {
                        item {
                            GlassCard(borderColor = PremiumGold.copy(alpha = 0.65f), modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    GlassRewardsIcon(iconSize = 54.dp, accent = PremiumGold)
                                    Text(
                                        text = "کسب سکه رایگان از طریق بازی",
                                        fontFamily = EstedadFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "در نسخه آفلاین هیچ تبلیغی نمایش داده نمی‌شود. سکه‌های رایگان را از پاداش حضور روزانه، صندوقچه اسرارآمیز، مأموریت‌ها و نشان‌های پیشرفت دریافت کنید.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    ChunkyButton(
                                        text = "رفتن به بخش جوایز",
                                        onClick = onOpenRewards,
                                        containerColor = PremiumGold,
                                        ledgeColor = CoinGoldDark,
                                        contentColor = DeepNavy,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = LuminousTurquoise)
                                        Text(
                                            text = "تاریخچه و بازیابی خریدها",
                                            fontFamily = EstedadFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Text(
                                        text = if (saveData.adsRemoved) "وضعیت تبلیغات: خرید دائمی حذف تبلیغات فعال است."
                                        else "وضعیت: در این نسخه تبلیغات فعال نیست.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    ChunkyButton(
                                        text = "بازیابی خریدهای قبلی",
                                        icon = Icons.Rounded.CloudSync,
                                        onClick = onRestorePurchases,
                                        containerColor = RoyalPurple,
                                        ledgeColor = Color(0xFF4C1D95),
                                        contentColor = Color.White,
                                        modifier = Modifier.fillMaxWidth(),
                                        testTag = "restore_purchases_button"
                                    )
                                }
                            }
                        }
                        if (saveData.transactions.isEmpty()) {
                            item {
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        GlassShopIcon(iconSize = 40.dp, tintAccent = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            text = "هنوز هیچ تراکنش پرداخت واقعی ثبت نشده است.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        } else {
                            items(saveData.transactions, key = { it.transactionId }) { rec ->
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "شناسه محصول: ${rec.sku}",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "سکه: ${PersianText.toPersianDigits(rec.coinsGranted)} • محیط: ${rec.environment.labelFa}",
                                            style = NumericSemiBoldStyle.copy(fontSize = 12.5.sp),
                                            color = LuminousTurquoise
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(14.dp)) }
            }
        }
    }
}

@Composable
private fun BillingStatusBanner(billingState: BillingState, onRefresh: () -> Unit) {
    val (tint, message) = when (billingState) {
        is BillingState.Connected -> SuccessGreen to "متصل به درگاه رسمی کافه‌بازار (${billingState.environment.labelFa})"
        is BillingState.Disconnected -> PremiumGold to billingState.reasonFa
        BillingState.Connecting -> LuminousTurquoise to "در حال بررسی اتصال به کافه‌بازار..."
        BillingState.Idle -> MaterialTheme.colorScheme.onSurfaceVariant to "اتصال درگاه پرداخت هنوز آغاز نشده است."
    }
    GlassCard(borderColor = tint.copy(alpha = 0.60f), modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.Info, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Surface(
                onClick = onRefresh,
                shape = RoundedCornerShape(12.dp),
                color = tint.copy(alpha = 0.2f),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "تازه‌سازی اتصال", tint = tint)
                }
            }
        }
    }
}
