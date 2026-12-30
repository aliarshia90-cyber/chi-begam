package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.game.GameSettings
import com.example.game.GraphicsQuality
import com.example.game.PersianText
import com.example.game.ThemeMode
import com.example.ui.components.ChunkyButton
import com.example.ui.components.GameTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.WarmCartoonBackground
import com.example.ui.theme.AppFontChoice
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.DeepNavyPurple
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedDark
import com.example.ui.theme.LocalAppFontFamily
import com.example.ui.theme.LuminousTurquoise
import com.example.ui.theme.MidnightBase
import com.example.ui.theme.MidnightViolet
import com.example.ui.theme.NumericSemiBoldStyle
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.resolveFontFamily

@Composable
fun SettingsScreen(
    settings: GameSettings,
    coins: Int,
    hasMigrationBackup: Boolean,
    onBack: () -> Unit,
    onShopClick: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onFontChoiceChange: (AppFontChoice) -> Unit,
    onBlurIntensityChange: (Float) -> Unit,
    onAnimationIntensityChange: (Float) -> Unit,
    onMusicToggle: (Boolean) -> Unit,
    onMusicVolumeChange: (Float) -> Unit,
    onSfxToggle: (Boolean) -> Unit,
    onSfxVolumeChange: (Float) -> Unit,
    onUiVolumeChange: (Float) -> Unit,
    onMasterMuteToggle: (Boolean) -> Unit = {},
    onVibrationToggle: (Boolean) -> Unit,
    onGraphicsChange: (GraphicsQuality) -> Unit,
    onReduceAnimationsToggle: (Boolean) -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onShowTimerToggle: (Boolean) -> Unit,
    onNotificationsToggle: (Boolean) -> Unit,
    onOpenAbout: () -> Unit = {},
    onResetData: () -> Unit
) {
    BackHandler(onBack = onBack)
    val fontFamily = LocalAppFontFamily.current
    var showResetDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val notificationPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { granted -> onNotificationsToggle(granted) }
    var infoDialogTitle by remember { mutableStateOf<String?>(null) }
    var infoDialogBody by remember { mutableStateOf("") }

    WarmCartoonBackground(accentBlob = RoyalPurple) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                title = "تنظیمات هوش برنده",
                coins = coins,
                onBack = onBack,
                onCoinClick = onShopClick
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 5 Structural Themes Picker
                GlassCard(borderColor = PremiumGold.copy(alpha = 0.50f), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                        SectionTitle(Icons.Rounded.Palette, "۵ تم ساختاری و ظاهری", PremiumGold)
                        Text(
                            text = "هر تم علاوه بر رنگ، چیدمان کارت‌ها، دکمه‌ها و نوار پایین را نیز تغییر می‌دهد.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(9.dp),
                            contentPadding = PaddingValues(vertical = 2.dp)
                        ) {
                            items(ThemeMode.entries) { mode ->
                                val selected = settings.themeMode == mode
                                val previewColors = when (mode) {
                                    ThemeMode.CLASSIC -> listOf(Color(0xFFFFF7ED), Color(0xFFFDE68A))
                                    ThemeMode.MINIMAL -> listOf(Color(0xFFFFFFFF), Color(0xFFE2E8F0))
                                    ThemeMode.GLASS -> listOf(DeepNavy, DeepNavyPurple)
                                    ThemeMode.NIGHT -> listOf(MidnightBase, MidnightViolet)
                                    ThemeMode.ADVENTURE -> listOf(Color(0xFF064E3B), Color(0xFF0D9488))
                                }
                                val isLightCard = mode == ThemeMode.CLASSIC || mode == ThemeMode.MINIMAL
                                val dotColor = when (mode) {
                                    ThemeMode.CLASSIC -> Color(0xFFD97706)
                                    ThemeMode.MINIMAL -> Color(0xFF0F172A)
                                    ThemeMode.GLASS -> PremiumGold
                                    ThemeMode.NIGHT -> Color(0xFF22D3EE)
                                    ThemeMode.ADVENTURE -> Color(0xFFFBBF24)
                                }
                                Surface(
                                    onClick = { onThemeModeChange(mode) },
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.Transparent,
                                    modifier = Modifier
                                        .width(114.dp)
                                        .heightIn(min = 94.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Brush.verticalGradient(previewColors))
                                        .border(
                                            width = if (selected) 2.5.dp else 1.dp,
                                            color = if (selected) PremiumGold else Color.White.copy(alpha = 0.25f),
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .testTag("theme_card_${mode.name.lowercase()}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(if (selected) PremiumGold else dotColor.copy(alpha = 0.72f))
                                        )
                                        Text(
                                            text = mode.titleFa,
                                            color = if (isLightCard) Color(0xFF0F172A) else Color.White,
                                            fontFamily = fontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = mode.subtitleFa,
                                            color = if (isLightCard) Color(0xFF475569) else Color(0xFFCBD5E1),
                                            fontSize = 9.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Real Switchable Persian Fonts + Text Scale
                GlassCard(borderColor = LuminousTurquoise.copy(alpha = 0.55f), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionTitle(Icons.Rounded.FontDownload, "فونت فارسی و اندازه متن", LuminousTurquoise)
                        Text(
                            text = "۴ فونت آفلاین درون برنامه قرار دارد و روی تمام متن‌ها، دکمه‌ها و منوها اعمال می‌شود.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        AppFontChoice.entries.chunked(2).forEach { pair ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                pair.forEach { choice ->
                                    val selected = settings.fontChoice == choice
                                    val previewFamily = resolveFontFamily(choice)
                                    Surface(
                                        onClick = { onFontChoiceChange(choice) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) LuminousTurquoise.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 74.dp)
                                            .border(
                                                if (selected) 2.dp else 1.dp,
                                                if (selected) LuminousTurquoise else MaterialTheme.colorScheme.outline.copy(alpha = 0.38f),
                                                RoundedCornerShape(14.dp)
                                            )
                                            .testTag("font_card_${choice.name.lowercase()}")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Text(
                                                text = choice.titleFa,
                                                fontFamily = previewFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                color = if (selected) LuminousTurquoise else MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "هوش برنده ۱۲۳",
                                                fontFamily = previewFamily,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("اندازه متن", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                text = "${PersianText.toPersianDigits((settings.fontScale * 100).toInt())}٪",
                                style = NumericSemiBoldStyle.copy(fontSize = 13.sp),
                                color = PremiumGold
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("کوچک" to 0.90f, "عادی" to 1.0f, "بزرگ" to 1.15f).forEach { (label, preset) ->
                                val active = kotlin.math.abs(settings.fontScale - preset) < 0.04f
                                Surface(
                                    onClick = { onFontScaleChange(preset) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) PremiumGold else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = label,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = if (active) DeepNavy else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                        Slider(
                            value = settings.fontScale,
                            onValueChange = onFontScaleChange,
                            valueRange = 0.85f..1.25f,
                            colors = SliderDefaults.colors(thumbColor = PremiumGold, activeTrackColor = PremiumGold)
                        )
                    }
                }

                // Graphics & Animations
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionTitle(Icons.Rounded.BlurOn, "گرافیک و انیمیشن", RoyalPurple)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.BlurOn, contentDescription = null, tint = LuminousTurquoise, modifier = Modifier.size(19.dp))
                                Text("شدت تاری شیشه (Blur)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                            }
                            Text(
                                text = "${PersianText.toPersianDigits((settings.blurIntensity * 100).toInt())}٪",
                                style = NumericSemiBoldStyle.copy(fontSize = 13.sp),
                                color = LuminousTurquoise
                            )
                        }
                        Slider(
                            value = settings.blurIntensity,
                            onValueChange = onBlurIntensityChange,
                            valueRange = 0f..1f,
                            colors = SliderDefaults.colors(thumbColor = LuminousTurquoise, activeTrackColor = LuminousTurquoise),
                            modifier = Modifier.testTag("blur_intensity_slider")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = RoyalPurple, modifier = Modifier.size(19.dp))
                                Text("شدت انیمیشن‌ها", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                            }
                            Text(
                                text = "${PersianText.toPersianDigits((settings.animationIntensity * 100).toInt())}٪",
                                style = NumericSemiBoldStyle.copy(fontSize = 13.sp),
                                color = RoyalPurple
                            )
                        }
                        Slider(
                            value = settings.animationIntensity,
                            onValueChange = onAnimationIntensityChange,
                            valueRange = 0f..1f,
                            enabled = !settings.reduceAnimations,
                            colors = SliderDefaults.colors(thumbColor = RoyalPurple, activeTrackColor = RoyalPurple),
                            modifier = Modifier.testTag("animation_intensity_slider")
                        )

                        Text("کیفیت گرافیک", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GraphicsQuality.entries.forEach { q ->
                                val selected = settings.graphicsQuality == q
                                Surface(
                                    onClick = { onGraphicsChange(q) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) LuminousTurquoise else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .border(1.dp, if (selected) Color.White.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                        Text(
                                            text = q.titleFa.substringBefore(" "),
                                            color = if (selected) DeepNavy else MaterialTheme.colorScheme.onSurface,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }
                            }
                        }
                        ToggleRow(Icons.Rounded.Palette, "حالت کاهش افکت‌ها (ویژه گوشی‌های ضعیف)", settings.reduceAnimations, onReduceAnimationsToggle)
                    }
                }

                // Independent Audio & Haptics Mixer
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionTitle(Icons.Rounded.MusicNote, "موسیقی پویا و صدای بازی", LuminousTurquoise)
                        ToggleRow(Icons.Rounded.VolumeUp, "قطع کامل همه صداها", settings.masterMuted, onMasterMuteToggle)
                        ToggleRow(Icons.Rounded.MusicNote, "موسیقی اختصاصی هر بخش (پویا)", settings.musicEnabled && !settings.masterMuted, onMusicToggle)
                        if (settings.musicEnabled && !settings.masterMuted) {
                            Text(
                                text = "حجم موسیقی: ${PersianText.toPersianDigits((settings.musicVolume * 100).toInt())}٪",
                                style = NumericSemiBoldStyle.copy(fontSize = 12.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Slider(
                                value = settings.musicVolume,
                                onValueChange = onMusicVolumeChange,
                                valueRange = 0f..1f,
                                colors = SliderDefaults.colors(thumbColor = LuminousTurquoise, activeTrackColor = LuminousTurquoise)
                            )
                        }
                        ToggleRow(Icons.Rounded.VolumeUp, "افکت‌های صوتی بازی", settings.sfxEnabled && !settings.masterMuted, onSfxToggle)
                        if (settings.sfxEnabled && !settings.masterMuted) {
                            Text(
                                text = "حجم افکت‌های بازی: ${PersianText.toPersianDigits((settings.sfxVolume * 100).toInt())}٪",
                                style = NumericSemiBoldStyle.copy(fontSize = 12.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Slider(
                                value = settings.sfxVolume,
                                onValueChange = onSfxVolumeChange,
                                valueRange = 0f..1f,
                                colors = SliderDefaults.colors(thumbColor = RoyalPurple, activeTrackColor = RoyalPurple)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.TouchApp, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "حجم صدای دکمه‌ها (UI): ${PersianText.toPersianDigits((settings.uiVolume * 100).toInt())}٪",
                                        style = NumericSemiBoldStyle.copy(fontSize = 12.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Slider(
                                value = settings.uiVolume,
                                onValueChange = onUiVolumeChange,
                                valueRange = 0f..1f,
                                colors = SliderDefaults.colors(thumbColor = PremiumGold, activeTrackColor = PremiumGold),
                                modifier = Modifier.testTag("ui_volume_slider")
                            )
                        }
                        ToggleRow(Icons.Rounded.Vibration, "لرزش لمسی", settings.vibrationEnabled, onVibrationToggle)
                    }
                }

                // Gameplay Preferences
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionTitle(Icons.Rounded.Timer, "تنظیمات گیم‌پلی", RoyalPurple)
                        ToggleRow(Icons.Rounded.Timer, "نمایش تایمر در بازی‌ها", settings.showTimer, onShowTimerToggle)
                        ToggleRow(
                            icon = Icons.Rounded.Notifications,
                            label = "اعلان یادآور چالش روزانه",
                            checked = settings.notificationsEnabled,
                            onCheckedChange = { enabled ->
                                if (!enabled) {
                                    onNotificationsToggle(false)
                                } else if (
                                    android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU &&
                                    androidx.core.content.ContextCompat.checkSelfPermission(
                                        context,
                                        android.Manifest.permission.POST_NOTIFICATIONS
                                    ) != android.content.pm.PackageManager.PERMISSION_GRANTED
                                ) {
                                    notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onNotificationsToggle(true)
                                }
                            }
                        )
                        Text(
                            text = "یادآور روزانه ساعت ۱۹:۳۰ روی همین دستگاه نمایش داده می‌شود و به اینترنت نیاز ندارد.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Storage & Backup
                GlassCard(borderColor = SuccessGreen.copy(alpha = 0.48f), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        SectionTitle(Icons.Rounded.Save, "ذخیره‌سازی و پشتیبان", SuccessGreen)
                        Text(
                            text = if (hasMigrationBackup)
                                "نسخه پشتیبان خودکار اطلاعات قبلی روی دستگاه نگهداری می‌شود و ارتقا بدون حذف پیشرفت انجام شده است."
                            else
                                "تمام پیشرفت مراحل، سودوکوهای نیمه‌کاره، جداول، سکه‌ها، فونت و تم شما به‌صورت آفلاین روی حافظه داخلی ذخیره می‌شود.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Help / Privacy / About / Version
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        InfoRow(Icons.Rounded.HelpOutline, "راهنمای بازی") {
                            infoDialogTitle = "راهنمای «هوش برنده»"
                            infoDialogBody = "هوش برنده شامل اتصال حروف (بازی اصلی با چرخ دایره‌ای)، سودوکو ۹×۹ با پاسخ یکتا، جدول کلمات روزنامه‌ای، پازل تصویری، اطلاعات عمومی منبع‌دار، رمزگشا، چالش حافظه، پیدا کردن تفاوت‌ها، مسابقه رکورد ۶۰ ثانیه، چالش روزانه و معماهای کلاسیک است. تمام محتوا بدون نیاز به اینترنت اجرا می‌شود."
                        }
                        InfoRow(Icons.Rounded.PrivacyTip, "حریم خصوصی") {
                            infoDialogTitle = "حریم خصوصی"
                            infoDialogBody = "بازی «هوش برنده» کاملاً آفلاین اجرا می‌شود و هیچ اطلاعات شخصی، مخاطبین یا موقعیت مکانی شما را جمع‌آوری یا ارسال نمی‌کند."
                        }
                        InfoRow(Icons.Rounded.Info, "درباره بازی و ارتباط با ما") {
                            onOpenAbout()
                        }
                        InfoRow(Icons.Rounded.SupportAgent, "نسخه برنامه: ${PersianText.toPersianDigits(BuildConfig.VERSION_NAME)} (هوش برنده)") {
                            infoDialogTitle = "درباره نسخه"
                            infoDialogBody = "هوش برنده (Hoosh-e Barandeh) نسخه ${BuildConfig.VERSION_NAME} • ۵ تم ساختاری، ۴ فونت فارسی آفلاین (وزیرمتن، استعداد، لاله‌زار، نوتو)، موتور صوتی چندصدایی، ۳ حالت بازی جدید و بانک سؤالات تأییدشده با لینک مرجع."
                        }
                    }
                }

                ChunkyButton(
                    text = "بازنشانی کامل اطلاعات بازی",
                    icon = Icons.Rounded.DeleteForever,
                    onClick = { showResetDialog = true },
                    containerColor = ErrorRed,
                    ledgeColor = ErrorRedDark,
                    contentColor = Color.White,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "reset_data_button"
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("بازنشانی کامل اطلاعات", fontFamily = fontFamily, fontWeight = FontWeight.Bold) },
            text = { Text("آیا مطمئن هستید؟ تمامی مراحل تکمیل‌شده، سکه‌ها، نشان‌ها و آمار شما پاک خواهد شد.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetData()
                    }
                ) {
                    Text("بله، پاک کن", color = ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("انصراف") }
            }
        )
    }

    if (infoDialogTitle != null) {
        AlertDialog(
            onDismissRequest = { infoDialogTitle = null },
            title = { Text(infoDialogTitle.orEmpty(), fontFamily = fontFamily, fontWeight = FontWeight.Bold) },
            text = { Text(infoDialogBody) },
            confirmButton = {
                TextButton(onClick = { infoDialogTitle = null }) { Text("متوجه شدم") }
            }
        )
    }
}

@Composable
private fun SectionTitle(icon: ImageVector, text: String, tint: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Text(
            text = text,
            fontFamily = LocalAppFontFamily.current,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ToggleRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
            Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun InfoRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = null, tint = LuminousTurquoise, modifier = Modifier.size(20.dp))
            Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
