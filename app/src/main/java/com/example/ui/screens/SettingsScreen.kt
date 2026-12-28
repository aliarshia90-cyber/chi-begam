package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Timer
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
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
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.DeepNavyPurple
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedDark
import com.example.ui.theme.EstedadFontFamily
import com.example.ui.theme.LightCanvas
import com.example.ui.theme.LightCanvasMid
import com.example.ui.theme.LuminousTurquoise
import com.example.ui.theme.MidnightBase
import com.example.ui.theme.MidnightViolet
import com.example.ui.theme.NumericSemiBoldStyle
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SuccessGreen

@Composable
fun SettingsScreen(
    settings: GameSettings,
    coins: Int,
    hasMigrationBackup: Boolean,
    onBack: () -> Unit,
    onShopClick: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onBlurIntensityChange: (Float) -> Unit,
    onAnimationIntensityChange: (Float) -> Unit,
    onMusicToggle: (Boolean) -> Unit,
    onMusicVolumeChange: (Float) -> Unit,
    onSfxToggle: (Boolean) -> Unit,
    onSfxVolumeChange: (Float) -> Unit,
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
    var showResetDialog by remember { mutableStateOf(false) }
    var infoDialogTitle by remember { mutableStateOf<String?>(null) }
    var infoDialogBody by remember { mutableStateOf("") }

    WarmCartoonBackground(accentBlob = RoyalPurple) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                title = "تنظیمات گرافیکی و صوتی",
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
                // Visual Theme & Glassmorphism Controls
                GlassCard(borderColor = PremiumGold.copy(alpha = 0.50f), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                        SectionTitle(Icons.Rounded.Palette, "پوسته‌های شیشه‌ای", PremiumGold)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            ThemeMode.entries.forEach { mode ->
                                val selected = settings.themeMode == mode
                                val previewColors = when (mode) {
                                    ThemeMode.DARK_GLASS -> listOf(DeepNavy, DeepNavyPurple)
                                    ThemeMode.LIGHT_GLASS -> listOf(LightCanvas, LightCanvasMid)
                                    ThemeMode.MIDNIGHT_PURPLE -> listOf(MidnightBase, MidnightViolet)
                                }
                                Surface(
                                    onClick = { onThemeModeChange(mode) },
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.Transparent,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 78.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Brush.verticalGradient(previewColors))
                                        .border(
                                            width = if (selected) 2.2.dp else 1.dp,
                                            color = if (selected) PremiumGold else Color.White.copy(alpha = 0.25f),
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .testTag("theme_card_${mode.name.lowercase()}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(if (selected) PremiumGold else Color.White.copy(alpha = 0.28f))
                                        )
                                        Text(
                                            text = mode.titleFa,
                                            color = if (mode == ThemeMode.LIGHT_GLASS) Color(0xFF0F172A) else Color.White,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        // Blur Intensity Slider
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

                        // Animation Intensity Slider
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

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("اندازه فونت", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                text = "${PersianText.toPersianDigits((settings.fontScale * 100).toInt())}٪",
                                style = NumericSemiBoldStyle.copy(fontSize = 13.sp),
                                color = PremiumGold
                            )
                        }
                        Slider(
                            value = settings.fontScale,
                            onValueChange = onFontScaleChange,
                            valueRange = 0.85f..1.25f,
                            colors = SliderDefaults.colors(thumbColor = PremiumGold, activeTrackColor = PremiumGold)
                        )

                        ToggleRow(Icons.Rounded.Palette, "حالت کاهش افکت‌ها (ویژه گوشی‌های ضعیف)", settings.reduceAnimations, onReduceAnimationsToggle)
                    }
                }

                // Audio & Haptics
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionTitle(Icons.Rounded.MusicNote, "موسیقی چندصدایی و لرزش", LuminousTurquoise)
                        ToggleRow(Icons.Rounded.VolumeUp, "قطع کامل همه صداها", settings.masterMuted, onMasterMuteToggle)
                        ToggleRow(Icons.Rounded.MusicNote, "موسیقی پس‌زمینه ۹ فضایی", settings.musicEnabled && !settings.masterMuted, onMusicToggle)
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
                        ToggleRow(Icons.Rounded.VolumeUp, "افکت‌های صوتی", settings.sfxEnabled, onSfxToggle)
                        if (settings.sfxEnabled) {
                            Text(
                                text = "حجم افکت‌ها: ${PersianText.toPersianDigits((settings.sfxVolume * 100).toInt())}٪",
                                style = NumericSemiBoldStyle.copy(fontSize = 12.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Slider(
                                value = settings.sfxVolume,
                                onValueChange = onSfxVolumeChange,
                                valueRange = 0f..1f,
                                colors = SliderDefaults.colors(thumbColor = RoyalPurple, activeTrackColor = RoyalPurple)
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
                        ToggleRow(Icons.Rounded.Notifications, "اعلان یادآور چالش روزانه", settings.notificationsEnabled, onNotificationsToggle)
                    }
                }

                // Storage & Backup
                GlassCard(borderColor = SuccessGreen.copy(alpha = 0.48f), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        SectionTitle(Icons.Rounded.Save, "ذخیره‌سازی و پشتیبان", SuccessGreen)
                        Text(
                            text = if (hasMigrationBackup)
                                "نسخه پشتیبان خودکار اطلاعات نسخه قبلی (v1) روی دستگاه نگهداری می‌شود و مهاجرت به نسخه ۲ بدون حذف پیشرفت انجام شده است."
                            else
                                "تمام پیشرفت مراحل، سکه‌ها، نشان‌ها و آمار شما به‌صورت آفلاین در قالب فایل نسخه ۲ روی حافظه داخلی ذخیره می‌شود.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Help / Privacy / Support / Version
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        InfoRow(Icons.Rounded.HelpOutline, "راهنمای بازی") {
                            infoDialogTitle = "راهنمای «چی می‌گه؟»"
                            infoDialogBody = "این مجموعه شامل ۹ بازی فکری آفلاین است: حروف پنهان، تصویر گویا، سه سرنخ، معمای ترکیبی، جدول هوش، پازل تصویری، هزار تو، رمزگشا و دانستنی‌های ۲۴ دسته علمی و عمومی."
                        }
                        InfoRow(Icons.Rounded.PrivacyTip, "حریم خصوصی") {
                            infoDialogTitle = "حریم خصوصی"
                            infoDialogBody = "بازی «چی می‌گه؟» کاملاً آفلاین اجرا می‌شود و هیچ اطلاعات شخصی، مخاطبین یا موقعیت مکانی شما را جمع‌آوری یا ارسال نمی‌کند."
                        }
                        InfoRow(Icons.Rounded.Info, "درباره بازی و ارتباط با ما") {
                            onOpenAbout()
                        }
                        InfoRow(Icons.Rounded.SupportAgent, "نسخه برنامه: ${PersianText.toPersianDigits(BuildConfig.VERSION_NAME)} (Glass Edition)") {
                            infoDialogTitle = "درباره نسخه"
                            infoDialogBody = "چی می‌گه؟ نسخه ${BuildConfig.VERSION_NAME} • طراحی Premium Glassmorphism با فونت‌های Estedad Bold و Vazirmatn • موتور صوتی چندصدایی آفلاین."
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
            title = { Text("بازنشانی کامل اطلاعات", fontFamily = EstedadFontFamily, fontWeight = FontWeight.Bold) },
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
            title = { Text(infoDialogTitle.orEmpty(), fontFamily = EstedadFontFamily, fontWeight = FontWeight.Bold) },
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
            fontFamily = EstedadFontFamily,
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
