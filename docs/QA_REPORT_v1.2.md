# گزارش تست و کیفیت نسخهٔ ۱.۲ — «هوش برنده»

تاریخ: ۳۰ دسامبر ۲۰۲۶
شاخه: `arena/3505f531-chi-begam` (بر پایهٔ `main` در `3130b2a6`)

## ۱. محدودیت‌های محیط ساخت

| مورد | وضعیت |
|---|---|
| اجرای Gradle محلی | **ممکن نشد** — در محیط کاری این نشست نه JDK نصب است و نه Android SDK (`java: command not found`، `ANDROID_HOME` خالی). |
| اجرای تست‌ها | از طریق GitHub Actions (`Android CI`) انجام می‌شود؛ خروجی هر اجرا در تب Actions همان کامیت قابل مشاهده است. |
| دسترسی به اینترنت | فقط چند دامنهٔ محدود (GitHub/npm/PyPI) در دسترس بود؛ لذلك لینک‌های مرجع محتوایی که مستقیماً بازدید شده‌اند در بخش ۵ فهرست شده‌اند و بقیه به‌عنوان «مسیر مرجع استاندارد همان ناشر» علامت خورده‌اند. |

## ۲. دامنهٔ بررسی ایستا (پیش از تغییر)

- ۱۹ صفحه/مسیر ناوبری، بیش از ۶۰ متد در `GameViewModel`، اسکیمای ذخیرهٔ ۶، ۱۲۷ سؤال دانستنی و ۲۱۵ مرحلهٔ کلاسیک.
- تست‌های موجود: `HooshBarandehTest` (اتصال حروف، سودوکو، رفت‌وبرگشت ذخیره، تم/فونت)، `UpgradeFeaturesTest` (هزارتوی معماها، گردونه، فروشگاه)، `GameEngineTest`، `ClassicAutosaveTest`.
- ایرادهای محتوایی یافت‌شده: ۳ نشت پاسخ در بانک کلاسیک، ۲ سؤال با پاسخ مبهم/نادرست در بانک فرهنگ (شناسه‌های ۱۰۳ و ۱۱۴).

## ۳. کارهای انجام‌شده و پوشش تست

| حوزه | تغییر | تست |
|---|---|---|
| بانک کلاسیک | بازبینی ۲۱۵ مرحله؛ رفع ۳ نشت پاسخ و ۲ ابهام | `classicLevelBanksAreUniquePersianAndNotLeakingAnswers` |
| بانک دانستنی | ۱۷۲ سؤال؛ افزودن ۴۵ سؤال منبع‌دار با `referenceUrl`/`imageKey` | `triviaBanksUseStrictSchemaWithUniqueIdsAndFourDistinctOptions`, `verifiedTriviaCarriesResolvableReferenceUrls` |
| چالش حافظه | موتور قطعی + ۳ سطح + امتیازدهی | `memorySessionsAreDeterministicSolvableAndScoreFairly`, `memoryMismatchRequiresClearBeforeNextFlip` |
| پیدا کردن تفاوت‌ها | ۱۲ صحنهٔ قطعی، ۴–۶ تفاوت، تپ‌پذیری تضمین‌شده | `differenceStagesAreDeterministicAndEveryDifferenceIsTappable`, `differenceRewardPenalisesWrongTapsAndRewardsSpeed` |
| مسابقهٔ ۶۰ ثانیه | رشته، زمان جایزه، پاداش سکه/تجربه | `blitzRewardsStreaksAndCapsBonusTime`, `blitzTickingAndTerminalRewards` |
| فروشگاه و اقتصاد | بسته‌های محتوایی، آواتار، یکتایی شناسه و قیمت‌ها، خرید تکراری | `shopCatalogHasUniqueIdsAndSanePrices` |
| دستاوردها | ۴ دستاورد تازه + مأموریت ۹ بخشی | `newModeAchievementsAreWiredToArcadeProgress` |
| اعلان روزانه | یادآور واقعی با AlarmManager + بررسی مجوز و تنظیم در گیرنده | `dailyReminderRespectsThePersistedPreference` |
| ذخیره‌سازی | اسکیمای ۷ + مهاجرت + چرخهٔ دوباره | `schemaSevenRoundTripsArcadeAndAvatarProgress`, `legacySaveWithoutArcadeFieldsMigratesSafely`, `arcadeProgressSurvivesSecondSaveCycle` |

جمع تست‌های تازه: **۱۵ تست** در `app/src/test/java/com/example/ArcadeUpgradeTest.kt` (به‌همراه ۲۹ تست از قبل موجود؛ مجموع ۴۴ تست در پروژه).

## ۴. بازبینی دستی کد و ریسک‌های رفع‌شده

1. **`when`های exhaustive**: `GameMode.iconVector`، `GlassModeIcon` و `HubGameId.iconVector` برای سه حالت تازه کامل شدند (پیش از این کامپایل با خطای exhaustive شکست می‌خورد).
2. **ناوبری**: پنج مسیر `MemoryHub`/`MemoryPlay`/`DifferenceHub`/`DifferencePlay`/`BlitzPlay` در `MainActivity` سیم‌کشی شدند و همهٔ دکمه‌های خانه/هاب به آن‌ها وصل است.
3. **دفتر سکه**: تمام روش‌های پاداش جدید از `save.copy(coins = ...).appendLedger(...)` استفاده می‌کنند تا `balanceAfter` در دفتر با موجودی نهایی هم‌خوان باشد.
4. **پاداش «بدون خطا»**: `recordMemoryCompleted` اکنون تعداد خطاهای واقعی را دریافت می‌کند (پیش‌تر همیشه صفر بود و پاداش کامل می‌داد).
5. **بازخورد گزینه‌ها در مسابقه**: با تغییر سؤال، هایلایت گزینهٔ قبلی پاک می‌شود (`LaunchedEffect(session.index)`).
6. **خرید تکراری**: `buyContentPack` پیش از کسر سکه مالکیت را بررسی می‌کند و پیام مناسب می‌دهد.
7. **دکمهٔ بازگشت**: همهٔ صفحه‌های تازه `BackHandler` دارند.
8. **حجم APK**: `res/drawable` از ≈۴MB به ≈۱٫۵MB رسید (بهینه‌سازی JPG/PNG و حذف تصویر بدون استفاده).

## ۵. وضعیت منابع محتوایی

- مستقیماً بازدید و استفاده شد: `science.nasa.gov` (مشتری/مریخ/وویجر)، `britannica.com` (نهنگ آبی، هشت‌پا، یوزپلنگ، دیوار بزرگ مرجانی، DNA، جدول تناوبی، ماشو پیچو، مونالیزا، نقاشی)، `whc.unesco.org` (تخت جمشید، میدان نقش جهان، باغ ایرانی، یزد، قنات)، `nobelprize.org` (زنان برندهٔ نوبل).
- مسیرهایی که به‌عنوان «مسیر مرجع استاندارد همان ناشر» ثبت شده‌اند ولی در این نشست مستقیماً باز نشدند: صفحات موضوعی Britannica برای دیوار بزرگ چین، رودهای جهان و فرانسیس کریک. سؤال‌های متکی به آن‌ها از دانش پایه و غیرقابل‌خلاف انتخاب شده‌اند و در صورت نیاز به بازبینی انسانی، فقط فیلد `referenceUrl` باید به‌روزرسانی شود.
- هیچ متن دارای حق نشر عیناً کپی نشده است؛ پرسش، گزینه‌ها و توضیح‌ها با نگارش مستقل فارسی نوشته شده‌اند.

## ۶. چک‌لیست دستی برای بازبینی روی دستگاه

این موارد در محیط بدون شبیه‌ساز قابل اجرای خودکار نبودند و برای تأیید نهایی پیشنهاد می‌شوند:

- [ ] چرخش صفحه در هر پنج صفحهٔ تازه (حالت‌ها با `remember` بازنشانی می‌شوند، نه کرش).
- [ ] اندازه‌های صفحهٔ کوچک (۳۲۰dp) و بزرگ (۴۱۱dp+) و نبود بریدگی متن.
- [ ] پخش هم‌زمان موسیقی صفحهٔ خانه و صفحهٔ بازی (تک‌موتوره بودن `AudioManager`).
- [ ] بازگشت اندروید در میانهٔ بازی حافظه/تفاوت‌ها و ادامهٔ درست بعد از ورود مجدد.
- [ ] خرید بستهٔ محتوایی با سکهٔ کافی/ناکافی و باقی‌ماندن مالکیت پس از بستن اپ.
- [ ] ارتقای نسخهٔ ۱.۱ → ۱.۲ روی دستگاه با ذخیرهٔ قبلی (مهاجرت اسکیمای ۶ به ۷).
