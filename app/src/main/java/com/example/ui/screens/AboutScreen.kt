package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.game.PersianText
import com.example.ui.components.GameTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.WarmCartoonBackground
import com.example.ui.theme.LocalAppFontFamily
import com.example.ui.theme.LuminousTurquoise
import com.example.ui.theme.NumericSemiBoldStyle
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.RoyalPurpleLight

/**
 * Configurable developer identity & contact channels.
 * Fill these fields before releasing to Cafe Bazaar.
 * Any empty string is cleanly displayed as "قابل تنظیم" with no fake link.
 */
object DeveloperInfo {
    const val GAME_NAME_FA = "هوش برنده"
    const val GAME_NAME_EN = "Hoosh-e Barandeh"
    const val CREATOR_NAME_FA = ""      // e.g. "تیم نرم‌افزاری ..."
    const val TELEGRAM_URL = ""         // e.g. "https://t.me/your_channel"
    const val INSTAGRAM_URL = ""        // e.g. "https://instagram.com/your_page"
    const val SUPPORT_EMAIL = ""        // e.g. "support@example.com"
    const val WEBSITE_URL = ""          // e.g. "https://example.com"
}

@Composable
fun AboutScreen(
    coins: Int,
    onBack: () -> Unit,
    onShopClick: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    fun openExternal(uriString: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uriString))
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    fun openEmail(address: String) {
        try {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$address"))
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    WarmCartoonBackground(accentBlob = LuminousTurquoise) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                title = "درباره بازی و ارتباط با ما",
                coins = coins,
                onBack = onBack,
                onCoinClick = onShopClick
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Glass Card
                GlassCard(
                    borderColor = PremiumGold.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(66.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(PremiumGold.copy(alpha = 0.3f), LuminousTurquoise.copy(alpha = 0.28f))
                                    )
                                )
                                .border(1.5.dp, PremiumGold, RoundedCornerShape(20.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = DeveloperInfo.GAME_NAME_FA,
                                tint = PremiumGold,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Text(
                            text = DeveloperInfo.GAME_NAME_FA,
                            fontFamily = LocalAppFontFamily.current,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp,
                            color = PremiumGold
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = LuminousTurquoise.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = "${DeveloperInfo.GAME_NAME_EN} • نسخه ${PersianText.toPersianDigits(BuildConfig.VERSION_NAME)}",
                                style = NumericSemiBoldStyle.copy(fontSize = 12.5.sp),
                                color = LuminousTurquoise,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                        Text(
                            text = "بازی فکری، معمایی و دانش عمومی فارسی کاملاً آفلاین با اتصال حروف (Word Connect)، سودوکو ۹×۹ با پاسخ یکتا، جدول کلمات روزنامه‌ای، پازل تصویری، اطلاعات عمومی علمی و فرهنگی، رمزگشا و معماهای کلاسیک.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Creator Info
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(RoyalPurpleLight.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = RoyalPurpleLight)
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "سازنده بازی",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = DeveloperInfo.CREATOR_NAME_FA.ifBlank { "هنوز تنظیم نشده (قابل ثبت توسط توسعه‌دهنده)" },
                                fontFamily = LocalAppFontFamily.current,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Contact channels
                GlassCard(
                    borderColor = LuminousTurquoise.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "راه‌های ارتباطی",
                            fontFamily = LocalAppFontFamily.current,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        ContactRow(
                            icon = Icons.Rounded.Send,
                            accent = Color(0xFF38BDF8),
                            title = "کانال تلگرام",
                            value = DeveloperInfo.TELEGRAM_URL,
                            testTag = "contact_telegram",
                            onClick = { openExternal(DeveloperInfo.TELEGRAM_URL) }
                        )
                        ContactRow(
                            icon = Icons.Rounded.CameraAlt,
                            accent = Color(0xFFEC4899),
                            title = "اینستاگرام",
                            value = DeveloperInfo.INSTAGRAM_URL,
                            testTag = "contact_instagram",
                            onClick = { openExternal(DeveloperInfo.INSTAGRAM_URL) }
                        )
                        ContactRow(
                            icon = Icons.Rounded.Email,
                            accent = PremiumGold,
                            title = "ایمیل پشتیبانی",
                            value = DeveloperInfo.SUPPORT_EMAIL,
                            testTag = "contact_email",
                            onClick = { openEmail(DeveloperInfo.SUPPORT_EMAIL) }
                        )
                        ContactRow(
                            icon = Icons.Rounded.Language,
                            accent = LuminousTurquoise,
                            title = "وب‌سایت رسمی",
                            value = DeveloperInfo.WEBSITE_URL,
                            testTag = "contact_website",
                            onClick = { openExternal(DeveloperInfo.WEBSITE_URL) }
                        )
                    }
                }

                // Honest technical note
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.AlternateEmail, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(20.dp))
                        Text(
                            text = "راه‌های ارتباطی هنوز تکمیل نشده را می‌توانید پیش از انتشار در کلاس DeveloperInfo وارد کنید؛ هیچ لینک یا ایمیل جعلی در برنامه قرار داده نشده است.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun ContactRow(
    icon: ImageVector,
    accent: Color,
    title: String,
    value: String,
    testTag: String,
    onClick: () -> Unit
) {
    val configured = value.isNotBlank()
    Surface(
        onClick = onClick,
        enabled = configured,
        shape = RoundedCornerShape(14.dp),
        color = if (configured) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .border(
                1.dp,
                if (configured) accent.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                RoundedCornerShape(14.dp)
            )
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = if (configured) 0.24f else 0.10f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = if (configured) accent else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (configured) value else "در حال تکمیل (قابل تنظیم)",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (configured) accent else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (configured) {
                Icon(Icons.Rounded.OpenInNew, contentDescription = "باز کردن", tint = accent, modifier = Modifier.size(18.dp))
            }
        }
    }
}
