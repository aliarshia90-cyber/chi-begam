package com.example.game

data class WordConnectTarget(
    val word: String,
    val meaningFa: String
)

data class WordConnectStage(
    val id: Int,
    val titleFa: String,
    val difficulty: Int, // 1..7
    val wheelLetters: List<String>,
    val targets: List<WordConnectTarget>,
    val bonusWords: List<String> = emptyList(),
    val rewardCoins: Int = 18,
    val rewardXp: Int = 65
) {
    val difficultyTier: DifficultyTier get() = DifficultyTier.fromLevel(difficulty)
}

enum class WordCheckOutcome {
    TARGET_FOUND,
    BONUS_FOUND,
    ALREADY_FOUND,
    INVALID
}

object WordConnectEngine {

    /**
     * Checks whether `word` can be formed strictly from the available multiset of `wheelLetters`,
     * honoring Persian normalization (ي->ی, ك->ک, آ->ا, diacritics & ZWNJ stripped).
     */
    fun canBuildFromWheel(word: String, wheelLetters: List<String>): Boolean {
        val normWord = PersianText.normalizeCompact(word)
        if (normWord.length < 2) return false
        val counts = mutableMapOf<Char, Int>()
        for (raw in wheelLetters) {
            val ch = PersianText.normalizeCompact(raw).firstOrNull() ?: continue
            counts[ch] = (counts[ch] ?: 0) + 1
        }
        for (ch in normWord) {
            val left = counts[ch] ?: 0
            if (left <= 0) return false
            counts[ch] = left - 1
        }
        return true
    }

    fun evaluateWord(
        rawWord: String,
        stage: WordConnectStage,
        foundTargets: Set<String>,
        foundBonus: Set<String>
    ): Pair<WordCheckOutcome, String?> {
        val norm = PersianText.normalizeCompact(rawWord)
        if (norm.length < 2) return WordCheckOutcome.INVALID to null

        val targetMatch = stage.targets.firstOrNull { PersianText.normalizeCompact(it.word) == norm }
        if (targetMatch != null) {
            return if (targetMatch.word in foundTargets) {
                WordCheckOutcome.ALREADY_FOUND to targetMatch.word
            } else {
                WordCheckOutcome.TARGET_FOUND to targetMatch.word
            }
        }

        val bonusMatch = stage.bonusWords.firstOrNull { PersianText.normalizeCompact(it) == norm }
        if (bonusMatch != null) {
            return if (bonusMatch in foundBonus) {
                WordCheckOutcome.ALREADY_FOUND to bonusMatch
            } else {
                WordCheckOutcome.BONUS_FOUND to bonusMatch
            }
        }
        return WordCheckOutcome.INVALID to null
    }

    fun isStageUnlocked(stageId: Int, completedIds: Set<Int>): Boolean {
        if (stageId <= 2) return true
        return (stageId - 1) in completedIds
    }

    fun musicThemeForDifficulty(difficulty: Int): MusicTheme = when {
        difficulty <= 2 -> MusicTheme.WORD_CONNECT_CALM
        difficulty <= 4 -> MusicTheme.WORD_CONNECT_MID
        else -> MusicTheme.WORD_CONNECT_INTENSE
    }

    /**
     * 24 carefully verified Persian Word Connect stages progressing smoothly
     * from 4-letter wheels (easy) up to 7-letter wheels (genius).
     * Every single target and bonus word is verified against its wheel multiset in unit tests.
     */
    val STAGES: List<WordConnectStage> = listOf(
        WordConnectStage(
            id = 1, titleFa = "نسیم صبح", difficulty = 1,
            wheelLetters = listOf("س", "ر", "ا", "ب"),
            targets = listOf(
                WordConnectTarget("سر", "آغاز، بالا"),
                WordConnectTarget("بار", "محموله، میوه"),
                WordConnectTarget("سراب", "تصویر فریبنده در کویر")
            ),
            bonusWords = listOf("رس", "ار", "بر", "اب"),
            rewardCoins = 14, rewardXp = 50
        ),
        WordConnectStage(
            id = 2, titleFa = "آب و نان", difficulty = 1,
            wheelLetters = listOf("ب", "ا", "ن", "و"),
            targets = listOf(
                WordConnectTarget("با", "همراه"),
                WordConnectTarget("بان", "نگهبان"),
                WordConnectTarget("بانو", "خانم، زن محترم")
            ),
            bonusWords = listOf("نو", "وان", "ناب"),
            rewardCoins = 14, rewardXp = 50
        ),
        WordConnectStage(
            id = 3, titleFa = "نور و روز", difficulty = 1,
            wheelLetters = listOf("ر", "و", "ز", "ن"),
            targets = listOf(
                WordConnectTarget("روز", "ضد شب"),
                WordConnectTarget("نور", "روشنایی"),
                WordConnectTarget("وزن", "سنگینی")
            ),
            bonusWords = listOf("زر", "زور", "ون"),
            rewardCoins = 15, rewardXp = 55
        ),
        WordConnectStage(
            id = 4, titleFa = "درخت سبز", difficulty = 2,
            wheelLetters = listOf("ب", "ا", "غ", "ر"),
            targets = listOf(
                WordConnectTarget("باغ", "محل درختان و گل"),
                WordConnectTarget("غار", "حفره طبیعی در کوه"),
                WordConnectTarget("بار", "محموله")
            ),
            bonusWords = listOf("ابر", "بر", "راغ"),
            rewardCoins = 16, rewardXp = 60
        ),
        WordConnectStage(
            id = 5, titleFa = "آوای شعر", difficulty = 2,
            wheelLetters = listOf("ش", "ع", "ر", "ا"),
            targets = listOf(
                WordConnectTarget("شعر", "سخن موزون"),
                WordConnectTarget("عار", "ننگ"),
                WordConnectTarget("شاعر", "سراینده شعر")
            ),
            bonusWords = listOf("رش", "شر"),
            rewardCoins = 16, rewardXp = 60
        ),
        WordConnectStage(
            id = 6, titleFa = "دشت بهار", difficulty = 2,
            wheelLetters = listOf("ب", "ه", "ا", "ر", "ن"),
            targets = listOf(
                WordConnectTarget("بهار", "فصل شکوفه‌ها"),
                WordConnectTarget("بره", "بچه گوسفند"),
                WordConnectTarget("نهر", "جوی آب روان"),
                WordConnectTarget("بهنر", "دارای هنر")
            ),
            bonusWords = listOf("ره", "ابر", "بر", "هنر", "ران"),
            rewardCoins = 18, rewardXp = 65
        ),
        WordConnectStage(
            id = 7, titleFa = "کتابخانه", difficulty = 2,
            wheelLetters = listOf("ک", "ت", "ا", "ب", "ر"),
            targets = listOf(
                WordConnectTarget("کتاب", "یار دانا و مهربان"),
                WordConnectTarget("تاک", "درخت انگور"),
                WordConnectTarget("رکاب", "جای پای سوارکار"),
                WordConnectTarget("کار", "شغل و فعالیت")
            ),
            bonusWords = listOf("تاب", "ترک", "تار", "برک", "کبر"),
            rewardCoins = 18, rewardXp = 70
        ),
        WordConnectStage(
            id = 8, titleFa = "ساحل دریا", difficulty = 3,
            wheelLetters = listOf("د", "ر", "ی", "ا", "ب"),
            targets = listOf(
                WordConnectTarget("دریا", "پهنه آب شور"),
                WordConnectTarget("باد", "جریان هوا"),
                WordConnectTarget("بیدار", "ضد خواب"),
                WordConnectTarget("دیار", "سرزمین و شهر")
            ),
            bonusWords = listOf("یار", "در", "راد", "دیر", "ابر"),
            rewardCoins = 20, rewardXp = 75
        ),
        WordConnectStage(
            id = 9, titleFa = "شهر آفتاب", difficulty = 3,
            wheelLetters = listOf("ش", "ی", "ر", "ا", "ز"),
            targets = listOf(
                WordConnectTarget("شیراز", "شهر شعر و حافظ"),
                WordConnectTarget("شیر", "سلطان جنگل"),
                WordConnectTarget("راز", "سخن پنهان"),
                WordConnectTarget("زیر", "پایین")
            ),
            bonusWords = listOf("رازی", "ریز", "آری", "زار", "رای"),
            rewardCoins = 20, rewardXp = 75
        ),
        WordConnectStage(
            id = 10, titleFa = "شب مهتابی", difficulty = 3,
            wheelLetters = listOf("م", "ا", "ه", "ت", "ب"),
            targets = listOf(
                WordConnectTarget("ماه", "قمر زمین"),
                WordConnectTarget("مهتاب", "نور ماه در شب"),
                WordConnectTarget("تاب", "نور، طاقت"),
                WordConnectTarget("بام", "پشت بام خانه")
            ),
            bonusWords = listOf("بها", "همت", "مات", "اب"),
            rewardCoins = 22, rewardXp = 80
        ),
        WordConnectStage(
            id = 11, titleFa = "گنجینه ادب", difficulty = 3,
            wheelLetters = listOf("ق", "ل", "م", "س", "ر"),
            targets = listOf(
                WordConnectTarget("قلم", "ابزار نوشتن"),
                WordConnectTarget("سرم", "مایع درمانی"),
                WordConnectTarget("رسم", "آیین و سنت"),
                WordConnectTarget("ملس", "مزه ترش و شیرین")
            ),
            bonusWords = listOf("مس", "لمس", "سر", "قسم"),
            rewardCoins = 22, rewardXp = 85
        ),
        WordConnectStage(
            id = 12, titleFa = "نغمه ساز", difficulty = 4,
            wheelLetters = listOf("س", "ن", "ت", "و", "ر"),
            targets = listOf(
                WordConnectTarget("سنتور", "ساز زهی ایرانی"),
                WordConnectTarget("نور", "روشنایی"),
                WordConnectTarget("تور", "دام صیادی"),
                WordConnectTarget("ستون", "پایه بنا"),
                WordConnectTarget("تونس", "کشوری در شمال آفریقا")
            ),
            bonusWords = listOf("سر", "سوت", "نسر", "ور"),
            rewardCoins = 24, rewardXp = 90
        ),
        WordConnectStage(
            id = 13, titleFa = "سفر کویر", difficulty = 4,
            wheelLetters = listOf("ب", "ا", "ر", "ا", "ن"),
            targets = listOf(
                WordConnectTarget("باران", "قطره‌های ابر"),
                WordConnectTarget("انار", "میوه سرخ پاییزی"),
                WordConnectTarget("بان", "پسوند نگهبانی"),
                WordConnectTarget("ناب", "خالص و اصیل")
            ),
            bonusWords = listOf("ابر", "بار", "ران", "نار"),
            rewardCoins = 24, rewardXp = 90
        ),
        WordConnectStage(
            id = 14, titleFa = "راز آسمان", difficulty = 4,
            wheelLetters = listOf("س", "ت", "ا", "ر", "ه"),
            targets = listOf(
                WordConnectTarget("ستاره", "جرم نورانی شب"),
                WordConnectTarget("تار", "ساز ایرانی، تاریک"),
                WordConnectTarget("رست", "رشد کرد"),
                WordConnectTarget("هراس", "ترس و بیم")
            ),
            bonusWords = listOf("سر", "ساره", "ترس", "راه", "است"),
            rewardCoins = 25, rewardXp = 95
        ),
        WordConnectStage(
            id = 15, titleFa = "پرتوی امید", difficulty = 4,
            wheelLetters = listOf("پ", "ر", "ت", "و", "ن"),
            targets = listOf(
                WordConnectTarget("پرتو", "اشعه و شعاع نور"),
                WordConnectTarget("تور", "دام"),
                WordConnectTarget("نور", "فروغ"),
                WordConnectTarget("پتو", "پوشش گرم خواب")
            ),
            bonusWords = listOf("پر", "توپ", "نو", "تن"),
            rewardCoins = 25, rewardXp = 95
        ),
        WordConnectStage(
            id = 16, titleFa = "میدان دانش", difficulty = 5,
            wheelLetters = listOf("د", "ا", "ن", "ش", "و", "ر"),
            targets = listOf(
                WordConnectTarget("دانشور", "دانا و فرهیخته"),
                WordConnectTarget("دانش", "علم و آگاهی"),
                WordConnectTarget("دوران", "عصر و زمانه"),
                WordConnectTarget("روان", "جاری، روح"),
                WordConnectTarget("شاد", "خوشحال")
            ),
            bonusWords = listOf("نور", "دار", "ران", "شور", "روش"),
            rewardCoins = 28, rewardXp = 110
        ),
        WordConnectStage(
            id = 17, titleFa = "کلید فردا", difficulty = 5,
            wheelLetters = listOf("ف", "ر", "ه", "ن", "گ", "ا"),
            targets = listOf(
                WordConnectTarget("فرهنگ", "ادب، تمدن و دانش"),
                WordConnectTarget("آهنگ", "ملودی و نوا"),
                WordConnectTarget("نهر", "جوی آب"),
                WordConnectTarget("گران", "باارزش، پربها"),
                WordConnectTarget("رنگ", "فام و طیف بصری")
            ),
            bonusWords = listOf("فر", "نفر", "هنر", "گناه"),
            rewardCoins = 28, rewardXp = 110
        ),
        WordConnectStage(
            id = 18, titleFa = "بام جهان", difficulty = 5,
            wheelLetters = listOf("د", "م", "ا", "و", "ن", "د"),
            targets = listOf(
                WordConnectTarget("دماوند", "بلندترین قله ایران"),
                WordConnectTarget("دام", "تله، چهارپا"),
                WordConnectTarget("نود", "عدد پیش از نود و یک"),
                WordConnectTarget("ماند", "باقی ماند")
            ),
            bonusWords = listOf("مد", "دوم", "نام", "وام", "داد"),
            rewardCoins = 30, rewardXp = 115
        ),
        WordConnectStage(
            id = 19, titleFa = "گلستان سخن", difficulty = 5,
            wheelLetters = listOf("گ", "ل", "س", "ت", "ا", "ن"),
            targets = listOf(
                WordConnectTarget("گلستان", "اثر جاویدان سعدی"),
                WordConnectTarget("سالن", "تالار بزرگ"),
                WordConnectTarget("سنگ", "ماده سخت زمین"),
                WordConnectTarget("گل", "شکوفه خوشبو"),
                WordConnectTarget("لنگ", "لنگه، ناقص")
            ),
            bonusWords = listOf("سال", "سنت", "تنگ", "نسل", "لگن"),
            rewardCoins = 30, rewardXp = 120
        ),
        WordConnectStage(
            id = 20, titleFa = "سرزمین نور", difficulty = 6,
            wheelLetters = listOf("خ", "و", "ر", "ش", "ی", "د"),
            targets = listOf(
                WordConnectTarget("خورشید", "ستاره منظومه شمسی"),
                WordConnectTarget("شیر", "درنده بیشه"),
                WordConnectTarget("دور", "ضد نزدیک"),
                WordConnectTarget("روش", "شیوه و طریقه"),
                WordConnectTarget("شور", "هیجان، پرنمک")
            ),
            bonusWords = listOf("در", "خور", "دیو", "رود", "شید"),
            rewardCoins = 32, rewardXp = 130
        ),
        WordConnectStage(
            id = 21, titleFa = "قصر خیال", difficulty = 6,
            wheelLetters = listOf("م", "و", "س", "ی", "ق", "ی"),
            targets = listOf(
                WordConnectTarget("موسیقی", "هنر نغمه و صدا"),
                WordConnectTarget("قوم", "طایفه و قبیله"),
                WordConnectTarget("وسیم", "خوش‌چهره"),
                WordConnectTarget("میس", "هم‌وزن، مس")
            ),
            bonusWords = listOf("سم", "سوم", "سیو"),
            rewardCoins = 32, rewardXp = 130
        ),
        WordConnectStage(
            id = 22, titleFa = "چشمه‌سار خرد", difficulty = 6,
            wheelLetters = listOf("ا", "ن", "د", "ی", "ش", "ه"),
            targets = listOf(
                WordConnectTarget("اندیشه", "فکر و تعقل"),
                WordConnectTarget("شاهد", "گواه و بیننده"),
                WordConnectTarget("دانه", "بذر گیاه"),
                WordConnectTarget("شانه", "دوش، ابزار آراستن مو"),
                WordConnectTarget("شادی", "خوشی و سرور")
            ),
            bonusWords = listOf("شاه", "شاد", "نشا", "شید", "دانش"),
            rewardCoins = 34, rewardXp = 140
        ),
        WordConnectStage(
            id = 23, titleFa = "جاده ابریشم", difficulty = 7,
            wheelLetters = listOf("ا", "ب", "ر", "ی", "ش", "م", "ن"),
            targets = listOf(
                WordConnectTarget("ابریشم", "الیاف لطیف کرم پیله"),
                WordConnectTarget("بارش", "نزول باران یا برف"),
                WordConnectTarget("بینش", "بصیرت و آگاهی"),
                WordConnectTarget("ایمن", "امن و بی‌خطر"),
                WordConnectTarget("شمار", "تعداد و حساب")
            ),
            bonusWords = listOf("ابر", "بار", "نیش", "شیر", "نرم", "بیمار"),
            rewardCoins = 38, rewardXp = 155
        ),
        WordConnectStage(
            id = 24, titleFa = "تاج پیروزی", difficulty = 7,
            wheelLetters = listOf("پ", "ی", "ر", "و", "ز", "ی", "ن"),
            targets = listOf(
                WordConnectTarget("پیروزی", "موفقیت و فتح"),
                WordConnectTarget("پیروز", "برنده و موفق"),
                WordConnectTarget("پیر", "کهنسال و دانا"),
                WordConnectTarget("روز", "روشنایی آفتاب"),
                WordConnectTarget("زیر", "پایین")
            ),
            bonusWords = listOf("پر", "زور", "پوز", "نور", "روی", "یوز", "نیرو"),
            rewardCoins = 42, rewardXp = 175
        )
    )

    fun getStageById(id: Int): WordConnectStage? = STAGES.firstOrNull { it.id == id }
}
