package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.components.BaghlanBrandMark
import com.example.ui.components.BaghlanLineIcons
import com.example.ui.components.BaghlanLogo
import com.example.ui.components.BaghlanLogoVariant
import com.example.ui.components.BrandAssetExporter
import com.example.ui.theme.BaghlanGradients
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldSecondary
import com.example.ui.theme.LocalBaghlanColors
import com.example.ui.theme.emeraldCardShadow
import com.example.ui.theme.numericPriceStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrandKitScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val ext = LocalBaghlanColors.current
    var showSplashPreview by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "هویت بصری و کیت گرافیکی بغلان پی",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("brand_kit_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "بازگشت"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Logo Variants + SVG/PNG Export
            item {
                SectionHeaderCard(
                    title = "۱. نسخه‌های رسمی لوگو (SVG / PNG)",
                    subtitle = "ترکیب نماد «ب» + پل انتقال پول + پیکان رو به بالا (سبز زمردی و طلایی)"
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        BaghlanLogoVariant.entries.forEach { variant ->
                            val darkShowcase = variant == BaghlanLogoVariant.MONO_WHITE
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (darkShowcase) EmeraldPrimary else ext.subtleSurface,
                                border = BorderStroke(1.dp, ext.cardBorder)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        BaghlanLogo(
                                            variant = variant,
                                            markSize = if (variant == BaghlanLogoVariant.FAVICON) 36.dp else 44.dp
                                        )
                                        Text(
                                            text = variant.titleFa,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (darkShowcase) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = {
                                                BrandAssetExporter.shareLogoSvg(context, variant)
                                                    .onFailure {
                                                        Toast.makeText(context, "خطا در خروجی SVG", Toast.LENGTH_SHORT).show()
                                                    }
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(
                                                1.dp,
                                                if (darkShowcase) Color.White.copy(alpha = 0.7f) else EmeraldPrimary
                                            ),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                containerColor = if (darkShowcase) Color.Transparent else MaterialTheme.colorScheme.surface,
                                                contentColor = if (darkShowcase) Color.White else EmeraldPrimary
                                            )
                                        ) {
                                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("خروجی SVG", style = MaterialTheme.typography.labelMedium)
                                        }
                                        Button(
                                            onClick = {
                                                BrandAssetExporter.shareLogoPng(context, variant)
                                                    .onFailure {
                                                        Toast.makeText(context, "خطا در خروجی PNG", Toast.LENGTH_SHORT).show()
                                                    }
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (darkShowcase) GoldSecondary else EmeraldPrimary,
                                                contentColor = if (darkShowcase) Color(0xFF1F1600) else Color.White
                                            )
                                        ) {
                                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("خروجی PNG", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Uniform Line Icons Grid
            item {
                var activeHighlight by remember { mutableStateOf(false) }
                SectionHeaderCard(
                    title = "۲. مجموعه آیکون‌های خطی (Line Icons)",
                    subtitle = "ضخامت خط یکسان، گوشه‌های گرد، پیش‌فرض سبز #0B6E4F و فعال سبز روشن/طلایی"
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { activeHighlight = !activeHighlight },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.2.dp, EmeraldPrimary),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = EmeraldPrimary
                                )
                            ) {
                                Text(
                                    text = if (activeHighlight) "نمایش رنگ فعال (#10B981 / طلایی)" else "نمایش رنگ پیش‌فرض (#0B6E4F)",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                        val rows = BaghlanLineIcons.allSpecs.chunked(3)
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEachIndexed { idx, (label, icon) ->
                                    val iconTint = when {
                                        label == "موفقیت" -> EmeraldBright
                                        label == "خطا" -> ext.errorSoft
                                        label == "در انتظار" -> ext.warning
                                        activeHighlight && idx % 2 == 0 -> EmeraldBright
                                        activeHighlight -> GoldSecondary
                                        else -> EmeraldPrimary
                                    }
                                    Surface(
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(14.dp),
                                        color = ext.subtleSurface,
                                        border = BorderStroke(0.8.dp, ext.cardBorder)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = label,
                                                tint = iconTint,
                                                modifier = Modifier.size(24.dp)
                                            )
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                                repeat(3 - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // 3. Cards, Buttons & Gradients Showcase
            item {
                SectionHeaderCard(
                    title = "۳. کارت‌ها، دکمه‌ها و گرادیان‌های رسمی",
                    subtitle = "گوشه گرد ۱۴ پیکسل، سایه نرم سبزرنگ و سه نوع دکمه استاندارد"
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {},
                                modifier = Modifier.weight(1f).height(46.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldPrimary,
                                    contentColor = Color.White
                                )
                            ) {
                                Text("دکمه اصلی", style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(
                                onClick = {},
                                modifier = Modifier.weight(1f).height(46.dp),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.2.dp, EmeraldPrimary),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = EmeraldPrimary
                                )
                            ) {
                                Text("ثانویه", style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(
                                onClick = {},
                                modifier = Modifier.weight(1f).height(46.dp),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, ext.errorSoft.copy(alpha = 0.45f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = ext.errorContainerSoft.copy(alpha = 0.45f),
                                    contentColor = ext.errorSoft
                                )
                            ) {
                                Text("خطر", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        // Primary Gradient + Luxury Emerald-Gold Gradient previews
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(74.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(BaghlanGradients.PrimaryEmerald)
                                    .padding(12.dp),
                                contentAlignment = Alignment.BottomStart
                            ) {
                                Text(
                                    text = "گرادیان اصلی\n#0B6E4F ← #047857",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(74.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(BaghlanGradients.LuxuryEmeraldGold)
                                    .padding(12.dp),
                                contentAlignment = Alignment.BottomStart
                            ) {
                                Text(
                                    text = "گرادیان لوکس\nسبز تیره ← طلایی",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // 4. Promo Banner Templates (16:9 and 2.4:1)
            item {
                SectionHeaderCard(
                    title = "۴. قالب بنر تبلیغاتی (نسبت ۱۶:۹ و ۲.۴:۱)",
                    subtitle = "گوشه گرد با گرادیان سبز به طلایی و متن درشت و خوانا"
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // 2.4:1 Compact Promo Template
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(2.4f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(BaghlanGradients.LuxuryEmeraldGold)
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color.White.copy(alpha = 0.20f)
                                    ) {
                                        Text(
                                            text = "قالب ۲.۴:۱ • پیشنهاد ویژه",
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White
                                        )
                                    }
                                    Text(
                                        text = "انتقال فوری بدون کارمزد اضافه",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                BaghlanBrandMark(
                                    variant = BaghlanLogoVariant.MONO_WHITE,
                                    size = 44.dp
                                )
                            }
                        }

                        // 16:9 Rich Banner Template
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(RoundedCornerShape(16.dp))
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_banner_remittance_promo),
                                contentDescription = "قالب بنر ۱۶:۹",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                EmeraldDark.copy(alpha = 0.90f),
                                                EmeraldPrimary.copy(alpha = 0.72f),
                                                GoldSecondary.copy(alpha = 0.35f)
                                            )
                                        )
                                    )
                                    .padding(18.dp)
                            ) {
                                Column(
                                    modifier = Modifier.align(Alignment.BottomStart),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = GoldSecondary
                                    ) {
                                        Text(
                                            text = "قالب ۱۶:۹ بغلان پی",
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1F1600)
                                        )
                                    }
                                    Text(
                                        text = "شارژ آنی، بسته‌های اینترنت و الماس بازی",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Default Product Artwork
            item {
                SectionHeaderCard(
                    title = "۵. تصویر پیش‌فرض محصولات دیجیتال",
                    subtitle = "استفاده‌شده در کارت محصولات شارژ، اینترنت، گیم و خدمات دیجیتال"
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_product_default),
                            contentDescription = "تصویر پیش‌فرض محصول بغلان پی",
                            modifier = Modifier
                                .size(width = 132.dp, height = 98.dp)
                                .clip(RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "سبک مینیمال سه‌بعدی سبز و طلایی",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "نسبت ۴:۳ هماهنگ با کارت‌های سفید و پس‌زمینه #F8FAFC",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "150 AFN",
                                style = numericPriceStyle(15.sp, FontWeight.Medium),
                                color = EmeraldPrimary
                            )
                        }
                    }
                }
            }

            // 6. Splash Screen Preview
            item {
                SectionHeaderCard(
                    title = "۶. صفحه اسپلش (Splash Screen)",
                    subtitle = "نمایش در شروع برنامه با گرادیان سبز تیره و لوگوی شیشه‌ای طلایی"
                ) {
                    Button(
                        onClick = { showSplashPreview = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("preview_splash_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("پیش‌نمایش تمام‌صفحه اسپلش", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // 7. Google Play & Cafe Bazaar Store Feature Graphic
            item {
                SectionHeaderCard(
                    title = "۷. بنر فروشگاه‌های Google Play و کافه‌بازار",
                    subtitle = "گرافیک رسمی ۱۰۲۴×۵۰۰ با هویت سبز و طلایی بغلان پی"
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1024f / 500f)
                                .clip(RoundedCornerShape(16.dp))
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_store_feature),
                                contentDescription = "تصویر فروشگاه Google Play و کافه‌بازار",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.22f))
                                    .padding(18.dp)
                            ) {
                                Row(
                                    modifier = Modifier.align(Alignment.CenterStart),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    BaghlanBrandMark(
                                        variant = BaghlanLogoVariant.SQUARE,
                                        size = 56.dp
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "بغلان پی • Baghlan Pay",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "حواله سریع، کیف پول چندارزی و خدمات دیجیتال",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.90f)
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                BrandAssetExporter.shareStoreFeaturePng(context)
                                    .onFailure {
                                        Toast.makeText(context, "خطا در خروجی بنر فروشگاه", Toast.LENGTH_SHORT).show()
                                    }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldPrimary,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("دریافت فایل PNG فروشگاه (۱۰۲۴×۵۰۰)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showSplashPreview) {
        Dialog(
            onDismissRequest = { showSplashPreview = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            BaghlanSplashScreen(
                onFinished = { showSplashPreview = false },
                isPreviewMode = true
            )
        }
    }
}

@Composable
private fun SectionHeaderCard(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    val ext = LocalBaghlanColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .emeraldCardShadow(elevation = 6.dp, shape = RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.8.dp, ext.cardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            content()
        }
    }
}
