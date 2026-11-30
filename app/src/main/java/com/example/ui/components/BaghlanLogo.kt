package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeepGradient
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldSecondary
import com.example.ui.theme.InterNumericFontFamily

/**
 * نسخه‌های رسمی لوگوی بغلان پی:
 * 1) HORIZONTAL: لوگوتایپ + آیکون (سبز تیره + طلایی)
 * 2) SQUARE: لوگوی مربعی برای آیکون اپ و نشان پروفایل
 * 3) MONO_WHITE: نسخه تک‌رنگ سفید برای پس‌زمینه‌های تیره
 * 4) MONO_DARK: نسخه تک‌رنگ مشکی/تیره برای اسناد و پس‌زمینه‌های روشن
 * 5) FAVICON: نسخه ساده و فشرده برای نشانک کوچک و فاوآیکون
 */
enum class BaghlanLogoVariant(val titleFa: String) {
    HORIZONTAL("لوگوی اصلی افقی"),
    SQUARE("لوگوی مربعی اپ"),
    MONO_WHITE("نسخه تک‌رنگ سفید"),
    MONO_DARK("نسخه تک‌رنگ مشکی"),
    FAVICON("فاوآیکون ساده")
}

@Composable
fun BaghlanBrandMark(
    variant: BaghlanLogoVariant,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp
) {
    val isMonoWhite = variant == BaghlanLogoVariant.MONO_WHITE
    val isMonoDark = variant == BaghlanLogoVariant.MONO_DARK

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val corner = w * if (variant == BaghlanLogoVariant.FAVICON) 0.28f else 0.24f

        // Background container
        when {
            isMonoWhite -> {
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.14f),
                    topLeft = Offset.Zero,
                    size = Size(w, h),
                    cornerRadius = CornerRadius(corner, corner)
                )
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(w * 0.03f, h * 0.03f),
                    size = Size(w * 0.94f, h * 0.94f),
                    cornerRadius = CornerRadius(corner, corner),
                    style = Stroke(width = w * 0.045f)
                )
            }
            isMonoDark -> {
                drawRoundRect(
                    color = Color(0xFF111827),
                    topLeft = Offset.Zero,
                    size = Size(w, h),
                    cornerRadius = CornerRadius(corner, corner)
                )
            }
            else -> {
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(EmeraldPrimary, EmeraldDeepGradient, EmeraldDark)
                    ),
                    topLeft = Offset.Zero,
                    size = Size(w, h),
                    cornerRadius = CornerRadius(corner, corner)
                )
            }
        }

        val strokeMain = if (isMonoWhite || isMonoDark) Color.White else Color.White
        val accentGold = when {
            isMonoWhite -> Color.White
            isMonoDark -> Color(0xFFE5E7EB)
            else -> GoldSecondary
        }

        // Stylized Persian "ب" + Wallet Bridge Arch
        val bridgePath = Path().apply {
            moveTo(w * 0.27f, h * 0.55f)
            cubicTo(
                w * 0.27f, h * 0.69f,
                w * 0.37f, h * 0.74f,
                w * 0.50f, h * 0.74f
            )
            cubicTo(
                w * 0.63f, h * 0.74f,
                w * 0.73f, h * 0.69f,
                w * 0.73f, h * 0.55f
            )
            lineTo(w * 0.73f, h * 0.47f)
            lineTo(w * 0.27f, h * 0.47f)
        }
        drawPath(
            path = bridgePath,
            color = strokeMain,
            style = Stroke(
                width = w * 0.068f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // Upward Transfer Arrow + Growth Leaf Silhouette
        val arrowPath = Path().apply {
            moveTo(w * 0.35f, h * 0.38f)
            lineTo(w * 0.50f, h * 0.22f)
            lineTo(w * 0.65f, h * 0.38f)
            moveTo(w * 0.50f, h * 0.22f)
            lineTo(w * 0.50f, h * 0.52f)
        }
        drawPath(
            path = arrowPath,
            color = accentGold,
            style = Stroke(
                width = w * 0.068f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // Persian "ب" Diacritic Dot (Gold)
        if (variant != BaghlanLogoVariant.FAVICON) {
            drawCircle(
                color = accentGold,
                radius = w * 0.044f,
                center = Offset(w * 0.50f, h * 0.83f)
            )
        }
    }
}

@Composable
fun BaghlanLogo(
    variant: BaghlanLogoVariant = BaghlanLogoVariant.HORIZONTAL,
    modifier: Modifier = Modifier,
    markSize: Dp = 44.dp,
    darkTextOnLight: Boolean = true,
    showEnglishSubtitle: Boolean = true
) {
    when (variant) {
        BaghlanLogoVariant.SQUARE,
        BaghlanLogoVariant.FAVICON -> {
            BaghlanBrandMark(variant = variant, modifier = modifier, size = markSize)
        }
        BaghlanLogoVariant.MONO_WHITE -> {
            Row(
                modifier = modifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BaghlanBrandMark(variant = BaghlanLogoVariant.MONO_WHITE, size = markSize)
                Column {
                    Text(
                        text = "بغلان پی",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    if (showEnglishSubtitle) {
                        Text(
                            text = "BAGHLAN PAY",
                            fontFamily = InterNumericFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.sp,
                            letterSpacing = 1.4.sp,
                            color = Color.White.copy(alpha = 0.82f)
                        )
                    }
                }
            }
        }
        BaghlanLogoVariant.MONO_DARK -> {
            Row(
                modifier = modifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BaghlanBrandMark(variant = BaghlanLogoVariant.MONO_DARK, size = markSize)
                Column {
                    Text(
                        text = "بغلان پی",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827)
                    )
                    if (showEnglishSubtitle) {
                        Text(
                            text = "BAGHLAN PAY",
                            fontFamily = InterNumericFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.sp,
                            letterSpacing = 1.4.sp,
                            color = Color(0xFF4B5563)
                        )
                    }
                }
            }
        }
        BaghlanLogoVariant.HORIZONTAL -> {
            Row(
                modifier = modifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BaghlanBrandMark(variant = BaghlanLogoVariant.SQUARE, size = markSize)
                Column {
                    Text(
                        text = "بغلان پی",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (darkTextOnLight) EmeraldPrimary else Color.White
                    )
                    if (showEnglishSubtitle) {
                        Text(
                            text = "BAGHLAN PAY",
                            fontFamily = InterNumericFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            letterSpacing = 1.4.sp,
                            color = GoldSecondary
                        )
                    }
                }
            }
        }
    }
}
