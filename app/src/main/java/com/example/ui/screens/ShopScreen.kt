package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Wallpaper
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
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.BillingState
import com.example.game.CafeBazaarBillingManager
import com.example.game.CoinManager
import com.example.game.ContentPack
import com.example.game.CosmeticCategory
import com.example.game.HintType
import com.example.game.PersianText
import com.example.game.ProductType
import com.example.game.SaveData
import com.example.game.ShopBundle
import com.example.game.ShopCatalog
import com.example.game.ShopCosmeticItem
import com.example.game.StoreProduct
import com.example.game.XpBoostPack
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

private val SHOP_TABS = listOf(
    "سکه‌ها",
    "راهنماها",
    "بسته‌ها و تجربه",
    "پوسته و تم",
    "افکت و پس‌زمینه",
    "خریدهای من",
    "محتوا و نشان‌ها"
)

@Composable
fun ShopScreen(
    saveData: SaveData,
    billingState: BillingState,
    storeProducts: List<StoreProduct>,
    onBuySingleHint: (HintType) -> Unit,
    onBuyBundle: (ShopBundle) -> Unit,
    onBuyCosmeticOrEquip: (ShopCosmeticItem) -> Unit,
    onBuyXpPack: (XpBoostPack) -> Unit,
    onRequestBazaarPurchase: (String) -> Unit,
    onRefreshBilling: () -> Unit,
    onRestorePurchases: () -> Unit,
    onOpenRewards: () -> Unit,
    onBuyContentPack: (ContentPack) -> Unit = {},
    onOpenContentPack: (ContentPack) -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    val frameItems = remember { ShopCatalog.COSMETIC_ITEMS.filter { it.category == CosmeticCategory.FRAME } }
    val themeItems = remember { ShopCatalog.COSMETIC_ITEMS.filter { it.category == CosmeticCategory.THEME } }
    val effectItems = remember { ShopCatalog.COSMETIC_ITEMS.filter { it.category == CosmeticCategory.EFFECT } }
    val backdropItems = remember { ShopCatalog.COSMETIC_ITEMS.filter { it.category == CosmeticCategory.BACKDROP } }
    val avatarItems = remember { ShopCatalog.COSMETIC_ITEMS.filter { it.category == CosmeticCategory.AVATAR } }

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
                            text = "سکه، راهنما، تجربه، پوسته و تم‌های اختصاصی",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                CoinPill(coins = saveData.coins, onClick = {})
            }

            // Frosted 6-Tab selector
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
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 15.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = SHOP_TABS[idx],
                                color = if (active) DeepNavy else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                )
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
                    // Tab 0: Official CafeBazaar Coins + Free Rewards link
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
                                        Brush.linearGradient(
                                            listOf(
                                                PremiumGold.copy(alpha = 0.85f),
                                                Color.White.copy(alpha = 0.3f)
                                            )
                                        ),
                                        RoundedCornerShape(24.dp)
                                    )
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    val shopPreview = if (LocalInspectionMode.current) {
                                        painterResource(id = R.drawable.img_shop_banner_photo_1798436674534)
                                    } else null
                                    AsyncImage(
                                        model = R.drawable.img_shop_banner_photo_1798436674534,
                                        contentDescription = "بنر فروشگاه",
                                        placeholder = shopPreview,
                                        error = shopPreview,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.horizontalGradient(
                                                    listOf(Color(0xDA070C1E), Color(0x604C1D95))
                                                )
                                            )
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
                            val isRecommended = product.sku == CafeBazaarBillingManager.SKU_COINS_1000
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
                                        height = 48.dp,
                                        modifier = Modifier.size(width = 88.dp, height = 52.dp)
                                    )
                                }
                            }
                        }
                        item {
                            GlassCard(
                                borderColor = LuminousTurquoise.copy(alpha = 0.6f),
                                onClick = onOpenRewards,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("shop_free_rewards_link")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    GlassRewardsIcon(iconSize = 36.dp, accent = PremiumGold)
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "سکه و جایزه رایگان",
                                            fontFamily = EstedadFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.5.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "گردونه شانس روزانه، پاداش حضور و مأموریت‌ها کاملاً رایگان هستند.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "مشاهده",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = LuminousTurquoise
                                    )
                                }
                            }
                        }
                    }

                    // Tab 1: Hints
                    1 -> {
                        item {
                            ShopSectionHeader(
                                icon = Icons.Rounded.Lightbulb,
                                title = "راهنمای معما و مراحل",
                                subtitle = "با سکه داخل بازی خریداری و در هر مرحله استفاده کنید",
                                accent = LuminousTurquoise
                            )
                        }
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
                                        height = 48.dp,
                                        modifier = Modifier.size(width = 82.dp, height = 52.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Tab 2: Special Bundles & XP Boost Packs
                    2 -> {
                        item {
                            ShopSectionHeader(
                                icon = Icons.Rounded.Bolt,
                                title = "بسته‌های امتیازی (XP)",
                                subtitle = "جهش سریع‌تر سطح بازیکن با سکه داخل بازی",
                                accent = LuminousTurquoise
                            )
                        }
                        items(ShopCatalog.XP_PACKS, key = { it.id }) { pack ->
                            XpPackCard(
                                pack = pack,
                                coins = saveData.coins,
                                onBuy = { onBuyXpPack(pack) }
                            )
                        }
                        item {
                            Spacer(Modifier.height(4.dp))
                            ShopSectionHeader(
                                icon = Icons.Rounded.AutoAwesome,
                                title = "بسته‌های ترکیبی راهنما",
                                subtitle = "صرفه‌جویی بیشتر برای مراحل سخت و هزارتو",
                                accent = PremiumGold
                            )
                        }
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
                                        height = 48.dp
                                    )
                                }
                            }
                        }
                    }

                    // Tab 3: Skins / Frames & Special Themes
                    3 -> {
                        item {
                            ShopSectionHeader(
                                icon = Icons.Rounded.Style,
                                title = "پوسته‌ها و قاب‌های اختصاصی",
                                subtitle = "حاشیه درخشان کارت‌ها در سراسر بازی",
                                accent = PremiumGold
                            )
                        }
                        items(frameItems, key = { it.id }) { item ->
                            CosmeticShopCard(
                                item = item,
                                isOwned = ShopCatalog.isOwned(saveData, item),
                                isEquipped = ShopCatalog.isEquipped(saveData, item),
                                coins = saveData.coins,
                                onAction = { onBuyCosmeticOrEquip(item) }
                            )
                        }
                        item {
                            Spacer(Modifier.height(4.dp))
                            ShopSectionHeader(
                                icon = Icons.Rounded.Palette,
                                title = "تم‌های ویژه",
                                subtitle = "تغییر رنگ و حال‌وهوای کلی رابط کاربری",
                                accent = RoyalPurple
                            )
                        }
                        items(themeItems, key = { it.id }) { item ->
                            CosmeticShopCard(
                                item = item,
                                isOwned = ShopCatalog.isOwned(saveData, item),
                                isEquipped = ShopCatalog.isEquipped(saveData, item),
                                coins = saveData.coins,
                                onAction = { onBuyCosmeticOrEquip(item) }
                            )
                        }
                    }

                    // Tab 4: Visual Effects & Photo Backdrops
                    4 -> {
                        item {
                            ShopSectionHeader(
                                icon = Icons.Rounded.AutoAwesome,
                                title = "افکت‌های بصری",
                                subtitle = "درخشش پس‌زمینه و جلوه‌های ویژه هنگام بازی",
                                accent = PremiumGold
                            )
                        }
                        items(effectItems, key = { it.id }) { item ->
                            CosmeticShopCard(
                                item = item,
                                isOwned = ShopCatalog.isOwned(saveData, item),
                                isEquipped = ShopCatalog.isEquipped(saveData, item),
                                coins = saveData.coins,
                                onAction = { onBuyCosmeticOrEquip(item) }
                            )
                        }
                        item {
                            Spacer(Modifier.height(4.dp))
                            ShopSectionHeader(
                                icon = Icons.Rounded.Wallpaper,
                                title = "پس‌زمینه‌های اختصاصی",
                                subtitle = "تصاویر واقعی و آفلاین ذخیره‌شده درون بازی",
                                accent = LuminousTurquoise
                            )
                        }
                        items(backdropItems, key = { it.id }) { item ->
                            CosmeticShopCard(
                                item = item,
                                isOwned = ShopCatalog.isOwned(saveData, item),
                                isEquipped = ShopCatalog.isEquipped(saveData, item),
                                coins = saveData.coins,
                                previewDrawableRes = backdropDrawableFor(item.id),
                                onAction = { onBuyCosmeticOrEquip(item) }
                            )
                        }
                    }

                    // Tab 5: My Purchases & Equipped Summary
                    5 -> {
                        item {
                            EquippedSummaryCard(saveData = saveData)
                        }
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
                        item {
                            GlassCard(borderColor = PremiumGold.copy(alpha = 0.45f), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "تاریخچه تراکنش‌های سکه",
                                        fontFamily = EstedadFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.5.sp,
                                        color = PremiumGold
                                    )
                                    if (saveData.coinLedger.isEmpty()) {
                                        Text(
                                            text = "با تکمیل مراحل و استفاده از راهنما، تراکنش‌های سکه اینجا نمایش داده می‌شوند.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        saveData.coinLedger.take(15).forEach { entry ->
                                            val isGain = entry.delta >= 0
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = entry.reasonFa,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Text(
                                                    text = "${if (isGain) "+" else ""}${PersianText.toPersianDigits(entry.delta)} (موجودی: ${PersianText.toPersianDigits(entry.balanceAfter)})",
                                                    style = NumericSemiBoldStyle.copy(fontSize = 11.5.sp),
                                                    color = if (isGain) SuccessGreen else Color(0xFFEF4444)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Tab 6: Verified Content Packs & Avatars
                    6 -> {
                        item {
                            ContentPacksSection(
                                saveData = saveData,
                                onBuyPack = onBuyContentPack,
                                onOpenPack = onOpenContentPack
                            )
                        }
                        item {
                            Spacer(Modifier.height(4.dp))
                            ShopSectionHeader(
                                icon = Icons.Rounded.AutoAwesome,
                                title = "آواتار و نشان‌های پروفایل",
                                subtitle = "نشان اختصاصی برای پروفایل قهرمان هوش برنده",
                                accent = RoyalPurple
                            )
                        }
                        items(avatarItems, key = { it.id }) { item ->
                            CosmeticShopCard(
                                item = item,
                                isOwned = ShopCatalog.isOwned(saveData, item),
                                isEquipped = ShopCatalog.isEquipped(saveData, item),
                                coins = saveData.coins,
                                onAction = { onBuyCosmeticOrEquip(item) }
                            )
                        }
                    }
                    else -> Unit
                }
                item { Spacer(Modifier.height(14.dp)) }
            }
        }
    }
}

private fun backdropDrawableFor(id: String): Int? = when (id) {
    "bg_compass_photo" -> R.drawable.img_home_hero_photo_1798436673461
    "bg_isfahan_mosaic" -> R.drawable.img_puzzle_persian_mosaic_1798436675355
    "bg_journal_twilight" -> R.drawable.img_daily_banner_photo_1798436674231
    else -> null
}

@Composable
private fun ShopSectionHeader(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    accent: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(accent.copy(alpha = 0.20f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        }
        Column {
            Text(
                text = title,
                fontFamily = EstedadFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun XpPackCard(
    pack: XpBoostPack,
    coins: Int,
    onBuy: () -> Unit
) {
    val canAfford = coins >= pack.coinCost
    GlassCard(
        borderColor = if (pack.badgeFa != null) LuminousTurquoise.copy(alpha = 0.78f) else LuminousTurquoise.copy(alpha = 0.42f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("shop_xp_${pack.id}")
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
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.radialGradient(
                            listOf(LuminousTurquoise.copy(alpha = 0.36f), Color.Transparent)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Bolt, contentDescription = null, tint = LuminousTurquoise, modifier = Modifier.size(30.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = pack.titleFa,
                        fontFamily = EstedadFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (pack.badgeFa != null) {
                        Surface(shape = RoundedCornerShape(8.dp), color = LuminousTurquoise.copy(alpha = 0.22f)) {
                            Text(
                                text = pack.badgeFa,
                                color = LuminousTurquoise,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = pack.descriptionFa,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            ChunkyButton(
                text = "${PersianText.toPersianDigits(pack.coinCost)} سکه",
                enabled = canAfford,
                onClick = onBuy,
                containerColor = LuminousTurquoise,
                ledgeColor = Color(0xFF0F766E),
                contentColor = DeepNavy,
                height = 48.dp,
                modifier = Modifier.size(width = 96.dp, height = 52.dp)
            )
        }
    }
}

@Composable
private fun CosmeticShopCard(
    item: ShopCosmeticItem,
    isOwned: Boolean,
    isEquipped: Boolean,
    coins: Int,
    previewDrawableRes: Int? = null,
    onAction: () -> Unit
) {
    val canAfford = isOwned || coins >= item.coinCost
    val btnText = when {
        isEquipped -> "فعال"
        isOwned -> "فعال‌سازی"
        else -> "${PersianText.toPersianDigits(item.coinCost)} سکه"
    }
    val borderTint = when {
        isEquipped -> SuccessGreen
        isOwned -> item.accent.copy(alpha = 0.7f)
        item.badgeFa != null -> item.accent.copy(alpha = 0.55f)
        else -> null
    }
    GlassCard(
        borderColor = borderTint,
        backgroundColor = if (isEquipped) SuccessGreen.copy(alpha = 0.08f) else null,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("shop_cosmetic_${item.id}")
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
                    .clip(RoundedCornerShape(15.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(item.accent.copy(alpha = 0.55f), DeepNavy.copy(alpha = 0.78f))
                        )
                    )
                    .border(1.5.dp, item.accent.copy(alpha = 0.85f), RoundedCornerShape(15.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (previewDrawableRes != null) {
                    val inspectionPainter = if (LocalInspectionMode.current) painterResource(previewDrawableRes) else null
                    AsyncImage(
                        model = previewDrawableRes,
                        contentDescription = item.titleFa,
                        placeholder = inspectionPainter,
                        error = inspectionPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    val icon = when (item.category) {
                        CosmeticCategory.FRAME -> Icons.Rounded.Style
                        CosmeticCategory.THEME -> Icons.Rounded.Palette
                        CosmeticCategory.EFFECT -> Icons.Rounded.AutoAwesome
                        CosmeticCategory.BACKDROP -> Icons.Rounded.Wallpaper
                        CosmeticCategory.AVATAR -> Icons.Rounded.Person
                    }
                    Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = item.titleFa,
                        fontFamily = EstedadFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (isEquipped) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = "فعال",
                            tint = SuccessGreen,
                            modifier = Modifier.size(16.dp)
                        )
                    } else if (item.badgeFa != null) {
                        Surface(shape = RoundedCornerShape(7.dp), color = item.accent.copy(alpha = 0.22f)) {
                            Text(
                                text = item.badgeFa,
                                color = item.accent,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = item.descriptionFa,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            ChunkyButton(
                text = btnText,
                enabled = !isEquipped && canAfford,
                onClick = onAction,
                containerColor = when {
                    isEquipped -> SuccessGreen.copy(alpha = 0.35f)
                    isOwned -> LuminousTurquoise
                    else -> PremiumGold
                },
                ledgeColor = when {
                    isEquipped -> SuccessGreen.copy(alpha = 0.25f)
                    isOwned -> Color(0xFF0F766E)
                    else -> CoinGoldDark
                },
                contentColor = if (isEquipped) MaterialTheme.colorScheme.onSurface else DeepNavy,
                height = 48.dp,
                modifier = Modifier.size(width = 96.dp, height = 52.dp)
            )
        }
    }
}

@Composable
private fun EquippedSummaryCard(saveData: SaveData) {
    val activeFrame = ShopCatalog.getItemById(saveData.equippedFrameId)?.titleFa ?: "قاب کلاسیک شیشه‌ای"
    val activeEffect = ShopCatalog.getItemById(saveData.equippedEffectId)?.titleFa ?: "نورپردازی استاندارد"
    val activeBackdrop = ShopCatalog.getItemById(saveData.equippedBackdropId)?.titleFa ?: "گرادیان شبانه پایه"
    val activeTheme = saveData.settings.themeMode.titleFa
    val ownedCount = saveData.ownedCosmetics.size + 4

    GlassCard(borderColor = PremiumGold.copy(alpha = 0.55f), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ظاهر فعال و دارایی‌های شما",
                    fontFamily = EstedadFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                    color = PremiumGold
                )
                Surface(shape = RoundedCornerShape(8.dp), color = PremiumGold.copy(alpha = 0.18f)) {
                    Text(
                        text = "${PersianText.toPersianDigits(ownedCount)} آیتم",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = PremiumGold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text("قاب فعال: $activeFrame", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
            Text("تم فعال: $activeTheme", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
            Text("افکت فعال: $activeEffect", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
            Text("پس‌زمینه فعال: $activeBackdrop", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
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
