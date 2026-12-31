package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.R

enum class CosmeticCategory(val titleFa: String) {
    FRAME("پوسته و قاب"),
    THEME("تم ویژه"),
    EFFECT("افکت بصری"),
    BACKDROP("پس‌زمینه اختصاصی"),
    AVATAR("آواتار و نشان")
}

data class ContentPack(
    val id: String,
    val titleFa: String,
    val descriptionFa: String,
    val coinCost: Int,
    val categories: Set<PuzzleCategory>,
    val artworkRes: Int,
    val accent: Color,
    val badgeFa: String? = null
)

data class ShopCosmeticItem(
    val id: String,
    val titleFa: String,
    val descriptionFa: String,
    val category: CosmeticCategory,
    val coinCost: Int,
    val accent: Color,
    val badgeFa: String? = null,
    val targetThemeMode: ThemeMode? = null,
    val defaultOwned: Boolean = false
)

data class XpBoostPack(
    val id: String,
    val titleFa: String,
    val descriptionFa: String,
    val coinCost: Int,
    val xpGrant: Int,
    val badgeFa: String? = null
)

object ShopCatalog {

    val COSMETIC_ITEMS: List<ShopCosmeticItem> = listOf(
        // Frames / Skins
        ShopCosmeticItem(
            id = "frame_default",
            titleFa = "قاب کلاسیک شیشه‌ای",
            descriptionFa = "قاب پیش‌فرض شفاف و هماهنگ با تمام تم‌ها.",
            category = CosmeticCategory.FRAME,
            coinCost = 0,
            accent = Color(0xFF94A3B8),
            defaultOwned = true
        ),
        ShopCosmeticItem(
            id = "frame_royal_gold",
            titleFa = "قاب طلایی سلطنتی",
            descriptionFa = "حاشیه طلایی لوکس برای کارت‌های پروفایل و صفحه خانه.",
            category = CosmeticCategory.FRAME,
            coinCost = 90,
            accent = Color(0xFFF59E0B),
            badgeFa = "محبوب"
        ),
        ShopCosmeticItem(
            id = "frame_turquoise_glow",
            titleFa = "قاب فیروزه‌ای کهکشانی",
            descriptionFa = "درخشش ملایم فیروزه‌ای الهام‌گرفته از معماری ایرانی.",
            category = CosmeticCategory.FRAME,
            coinCost = 110,
            accent = Color(0xFF2DD4BF)
        ),
        ShopCosmeticItem(
            id = "frame_ruby_velvet",
            titleFa = "قاب یاقوتی شب",
            descriptionFa = "رنگ گرم زرشکی-طلایی برای ظاهر خاص و متفاوت.",
            category = CosmeticCategory.FRAME,
            coinCost = 130,
            accent = Color(0xFFF43F5E),
            badgeFa = "ویژه"
        ),

        // Themes
        ShopCosmeticItem(
            id = "theme_classic_default",
            titleFa = "تم کلاسیک شاد",
            descriptionFa = "چیدمان رنگارنگ و بازی‌محور پیش‌فرض هوش برنده.",
            category = CosmeticCategory.THEME,
            coinCost = 0,
            accent = Color(0xFF4F46E5),
            targetThemeMode = ThemeMode.CLASSIC,
            defaultOwned = true
        ),
        ShopCosmeticItem(
            id = "theme_dark_glass",
            titleFa = "تم شیشه‌ای سرمه‌ای",
            descriptionFa = "کارت‌های شفاف با عمق بصری و نورپردازی طلایی.",
            category = CosmeticCategory.THEME,
            coinCost = 0,
            accent = Color(0xFF38BDF8),
            targetThemeMode = ThemeMode.GLASS,
            defaultOwned = true
        ),
        ShopCosmeticItem(
            id = "theme_light_glass",
            titleFa = "تم مینیمال مدرن",
            descriptionFa = "فضای خلوت، ساده و سریع برای تمرکز بالا.",
            category = CosmeticCategory.THEME,
            coinCost = 60,
            accent = Color(0xFF0EA5E9),
            targetThemeMode = ThemeMode.MINIMAL
        ),
        ShopCosmeticItem(
            id = "theme_midnight_purple",
            titleFa = "تم شبانه نورانی",
            descriptionFa = "طراحی تیره و نئونی با جلوه‌های سیان و بنفش.",
            category = CosmeticCategory.THEME,
            coinCost = 75,
            accent = Color(0xFFA855F7),
            targetThemeMode = ThemeMode.NIGHT,
            badgeFa = "جدید"
        ),
        ShopCosmeticItem(
            id = "theme_adventure_quest",
            titleFa = "تم ماجراجویی",
            descriptionFa = "حال‌وهوای گرم کاوش، نقشه مراحل و جوایز طلایی.",
            category = CosmeticCategory.THEME,
            coinCost = 85,
            accent = Color(0xFF0F766E),
            targetThemeMode = ThemeMode.ADVENTURE,
            badgeFa = "محبوب"
        ),

        // Visual Effects
        ShopCosmeticItem(
            id = "fx_default",
            titleFa = "نورپردازی استاندارد",
            descriptionFa = "ذرات آرام و متعادل با مصرف باتری بهینه.",
            category = CosmeticCategory.EFFECT,
            coinCost = 0,
            accent = Color(0xFF94A3B8),
            defaultOwned = true
        ),
        ShopCosmeticItem(
            id = "fx_gold_sparks",
            titleFa = "باران ذرات طلایی",
            descriptionFa = "جلوه درخشان طلایی هنگام حل معماها و گردونه.",
            category = CosmeticCategory.EFFECT,
            coinCost = 100,
            accent = Color(0xFFFBBF24),
            badgeFa = "پرفروش"
        ),
        ShopCosmeticItem(
            id = "fx_teal_aurora",
            titleFa = "هاله فیروزه‌ای",
            descriptionFa = "درخشش آرام فیروزه‌ای روی پیروزی‌ها و کشف سرنخ.",
            category = CosmeticCategory.EFFECT,
            coinCost = 120,
            accent = Color(0xFF14B8A6)
        ),

        // Backdrops (using our genuine bundled offline photos!)
        ShopCosmeticItem(
            id = "bg_default",
            titleFa = "گرادیان شبانه پایه",
            descriptionFa = "پس‌زمینه صاف و سبک با مصرف حافظه حداقل.",
            category = CosmeticCategory.BACKDROP,
            coinCost = 0,
            accent = Color(0xFF64748B),
            defaultOwned = true
        ),
        ShopCosmeticItem(
            id = "bg_compass_photo",
            titleFa = "قطب‌نمای رازآلود",
            descriptionFa = "پس‌زمینه تاریک واقعی قطب‌نما، منشور و سکه طلا.",
            category = CosmeticCategory.BACKDROP,
            coinCost = 120,
            accent = Color(0xFFF59E0B),
            badgeFa = "عکس واقعی"
        ),
        ShopCosmeticItem(
            id = "bg_isfahan_mosaic",
            titleFa = "کاشی‌کاری اصیل اصفهان",
            descriptionFa = "طرح واقعی و لطیف کاشی‌های فیروزه‌ای-لاجوردی پشت کارت‌ها.",
            category = CosmeticCategory.BACKDROP,
            coinCost = 140,
            accent = Color(0xFF0D9488),
            badgeFa = "عکس واقعی"
        ),
        ShopCosmeticItem(
            id = "bg_journal_twilight",
            titleFa = "دفتر کهن و ساعت شنی",
            descriptionFa = "فضای آرام و معمایی گرگ‌ومیش برای عاشقان رمزگشایی.",
            category = CosmeticCategory.BACKDROP,
            coinCost = 120,
            accent = Color(0xFF8B5CF6),
            badgeFa = "عکس واقعی"
        ),

        // Avatars & Profile Badges
        ShopCosmeticItem(
            id = "avatar_default",
            titleFa = "نشان اندیشمند",
            descriptionFa = "نشان پیش‌فرض پروفایل هوش برنده.",
            category = CosmeticCategory.AVATAR,
            coinCost = 0,
            accent = Color(0xFF94A3B8),
            defaultOwned = true
        ),
        ShopCosmeticItem(
            id = "avatar_star",
            titleFa = "نشان ستارهٔ دانش",
            descriptionFa = "نشان طلایی برای علاقه‌مندان به دانش و کشف.",
            category = CosmeticCategory.AVATAR,
            coinCost = 55,
            accent = Color(0xFFF59E0B),
            badgeFa = "ویژه"
        ),
        ShopCosmeticItem(
            id = "avatar_owl",
            titleFa = "نشان بوم تیزهوش",
            descriptionFa = "نماد بیداری، تمرکز و تفکر ژرف.",
            category = CosmeticCategory.AVATAR,
            coinCost = 65,
            accent = Color(0xFF14B8A6)
        ),
        ShopCosmeticItem(
            id = "avatar_crown",
            titleFa = "نشان تاج برنده",
            descriptionFa = "نشان افتخار برای قهرمانان مسابقهٔ رکورد.",
            category = CosmeticCategory.AVATAR,
            coinCost = 90,
            accent = Color(0xFF8B5CF6),
            badgeFa = "پرفروش"
        )
    )

    val CONTENT_PACKS: List<ContentPack> = listOf(
        ContentPack(
            id = "pack_science",
            titleFa = "بستهٔ علم و فضا",
            descriptionFa = "سؤالات تأییدشده دربارهٔ نجوم، زیست‌شناسی، فیزیک و فناوری با منبع معتبر.",
            coinCost = 70,
            categories = setOf(
                PuzzleCategory.ASTRONOMY, PuzzleCategory.BIOLOGY, PuzzleCategory.PHYSICS,
                PuzzleCategory.CHEMISTRY, PuzzleCategory.TECH_AI, PuzzleCategory.INVENTIONS
            ),
            artworkRes = R.drawable.img_pack_science,
            accent = Color(0xFF38BDF8),
            badgeFa = "منبع‌دار"
        ),
        ContentPack(
            id = "pack_nature",
            titleFa = "بستهٔ طبیعت و جهان",
            descriptionFa = "جانوران، اقیانوس‌ها، رودها و جغرافیای طبیعی با ارجاع به منابع مرجع.",
            coinCost = 70,
            categories = setOf(PuzzleCategory.BIOLOGY, PuzzleCategory.GEOGRAPHY, PuzzleCategory.GENERAL),
            artworkRes = R.drawable.img_pack_nature,
            accent = Color(0xFF34D399),
            badgeFa = "منبع‌دار"
        ),
        ContentPack(
            id = "pack_heritage",
            titleFa = "بستهٔ میراث و فرهنگ",
            descriptionFa = "تاریخ ایران، باغ و قنات، شاهنامه، هنر و تمدن‌های جهان.",
            coinCost = 80,
            categories = setOf(
                PuzzleCategory.IRAN_HISTORY, PuzzleCategory.WORLD_HISTORY,
                PuzzleCategory.PERSIAN_LIT, PuzzleCategory.POETRY,
                PuzzleCategory.CULTURE_ART, PuzzleCategory.CINEMA_MUSIC
            ),
            artworkRes = R.drawable.img_pack_heritage,
            accent = Color(0xFFF59E0B),
            badgeFa = "ویژه ایران"
        )
    )

    val XP_PACKS: List<XpBoostPack> = listOf(
        XpBoostPack(
            id = "xp_pack_small",
            titleFa = "بسته تجربه آغازین",
            descriptionFa = "+۱۲۰ امتیاز تجربه فوری برای جهش سریع‌تر سطح بازیکن.",
            coinCost = 35,
            xpGrant = 120
        ),
        XpBoostPack(
            id = "xp_pack_pro",
            titleFa = "بسته تجربه حرفه‌ای",
            descriptionFa = "+۳۰۰ امتیاز تجربه (بیش از یک سطح کامل!).",
            coinCost = 75,
            xpGrant = 300,
            badgeFa = "ارزش عالی"
        )
    )

    fun isOwned(save: SaveData, item: ShopCosmeticItem): Boolean =
        item.defaultOwned || item.id in save.ownedCosmetics

    fun isEquipped(save: SaveData, item: ShopCosmeticItem): Boolean = when (item.category) {
        CosmeticCategory.FRAME -> save.equippedFrameId == item.id
        CosmeticCategory.EFFECT -> save.equippedEffectId == item.id
        CosmeticCategory.BACKDROP -> save.equippedBackdropId == item.id
        CosmeticCategory.THEME -> item.targetThemeMode != null && save.settings.themeMode == item.targetThemeMode
        CosmeticCategory.AVATAR -> save.equippedAvatarId == item.id
    }

    fun getItemById(id: String): ShopCosmeticItem? =
        COSMETIC_ITEMS.firstOrNull { it.id == id }

    fun isPackOwned(save: SaveData, pack: ContentPack): Boolean = pack.id in save.ownedCosmetics

    fun getPackById(id: String): ContentPack? = CONTENT_PACKS.firstOrNull { it.id == id }
}
