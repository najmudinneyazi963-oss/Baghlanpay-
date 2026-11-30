package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Brand Core Colors (Baghlan Pay Palette)
val EmeraldPrimary = Color(0xFF0B6E4F)      // سبز اصلی: دکمه‌های اصلی، هدر، آیکون‌های فعال
val EmeraldDeepGradient = Color(0xFF047857) // انتهای گرادیان اصلی (#0B6E4F به #047857)
val EmeraldDark = Color(0xFF064E38)
val EmeraldBright = Color(0xFF10B981)       // سبز روشن: موفقیت، وضعیت فعال
val EmeraldLight = EmeraldBright
val EmeraldContainerLight = Color(0xFFD1FAE5)
val EmeraldContainerDark = Color(0xFF064E3B)

val GoldSecondary = Color(0xFFC9A227)       // طلایی: تأکید، لوگو، بنرهای ویژه
val GoldDeep = Color(0xFF9A7812)            // طلایی تیره برای خوانایی بالا روی پس‌زمینه سفید
val GoldLight = Color(0xFFF3D97E)
val GoldContainerLight = Color(0xFFFEF7DC)
val GoldContainerDark = Color(0xFF3A2F0D)

// Surfaces & Neutrals (Light Mode)
val LightBackground = Color(0xFFF8FAFC)     // پس‌زمینه صفحه
val LightSurface = Color(0xFFFFFFFF)        // کارت‌ها
val LightSurfaceVariant = Color(0xFFF1F5F9)
val LightOutline = Color(0xFFE2E8F0)        // حاشیه ملایم / خطوط جداکننده
val LightTextPrimary = Color(0xFF1E293B)    // متن اصلی
val LightTextSecondary = Color(0xFF64748B)  // متن ثانویه

// Surfaces & Neutrals (Dark Mode)
val DarkBackground = Color(0xFF0F172A)      // پس‌زمینه حالت تاریک
val DarkSurface = Color(0xFF1E293B)         // کارت‌ها در حالت تاریک
val DarkSurfaceVariant = Color(0xFF283548)
val DarkOutline = Color(0xFF334155)
val DarkTextPrimary = Color(0xFFF8FAFC)     // متن سفید در حالت تاریک
val DarkTextSecondary = Color(0xFF94A3B8)   // متن خاکستری روشن در حالت تاریک

// Semantic Status Colors
val SuccessGreen = EmeraldBright            // #10B981
val SuccessGreenLight = Color(0xFFD1FAE5)
val SuccessGreenDark = Color(0xFF065F46)

val SoftRed = Color(0xFFDC2626)             // قرمز خطا
val SoftRedLight = Color(0xFFFEE2E2)
val SoftRedDark = Color(0xFF7F1D1D)

val AmberWarning = Color(0xFFF59E0B)        // نارنجی انتظار
val AmberWarningLight = Color(0xFFFEF3C7)
val AmberWarningDark = Color(0xFF78350F)

val InfoBlue = Color(0xFF0284C7)
val InfoBlueLight = Color(0xFFE0F2FE)
val InfoBlueDark = Color(0xFF0C4A6E)

val PurpleAccent = Color(0xFF7C3AED)
val PurpleAccentLight = Color(0xFFEDE9FE)
val PurpleAccentDark = Color(0xFF4C1D95)

@Immutable
data class BaghlanExtendedColors(
    val gold: Color = GoldSecondary,
    val goldText: Color = GoldDeep,
    val goldContainer: Color = GoldContainerLight,
    val onGoldContainer: Color = Color(0xFF4A3804),
    val success: Color = SuccessGreen,
    val successContainer: Color = SuccessGreenLight,
    val onSuccessContainer: Color = Color(0xFF065F46),
    val errorSoft: Color = SoftRed,
    val errorContainerSoft: Color = SoftRedLight,
    val warning: Color = AmberWarning,
    val warningContainer: Color = AmberWarningLight,
    val info: Color = InfoBlue,
    val infoContainer: Color = InfoBlueLight,
    val purple: Color = PurpleAccent,
    val purpleContainer: Color = PurpleAccentLight,
    val cardBorder: Color = LightOutline,
    val subtleSurface: Color = LightSurfaceVariant
)

val LocalBaghlanColors = staticCompositionLocalOf { BaghlanExtendedColors() }
