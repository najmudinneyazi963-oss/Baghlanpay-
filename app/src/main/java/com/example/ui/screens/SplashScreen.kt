package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.BaghlanBrandMark
import com.example.ui.components.BaghlanLineIcons
import com.example.ui.components.BaghlanLogoVariant
import com.example.ui.theme.BaghlanGradients
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeepGradient
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldSecondary
import com.example.ui.theme.InterNumericFontFamily
import kotlinx.coroutines.delay

@Composable
fun BaghlanSplashScreen(
    onFinished: (() -> Unit)? = null,
    isPreviewMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val logoScale = remember { Animatable(if (isPreviewMode) 1f else 0.78f) }
    val contentAlpha = remember { Animatable(if (isPreviewMode) 1f else 0f) }

    LaunchedEffect(isPreviewMode) {
        if (!isPreviewMode && onFinished != null) {
            contentAlpha.animateTo(1f, animationSpec = tween(durationMillis = 360))
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            delay(750)
            onFinished()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(EmeraldDark, EmeraldPrimary, EmeraldDeepGradient)
                )
            )
            .then(
                if (onFinished != null) {
                    Modifier.clickable { onFinished() }
                } else {
                    Modifier
                }
            )
            .testTag("baghlan_splash_screen")
    ) {
        // Soft gold & emerald ambient architectural halos (minimal, clean)
        Box(
            modifier = Modifier
                .size(260.dp)
                .align(Alignment.TopEnd)
                .offset(x = 80.dp, y = (-60).dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(GoldSecondary.copy(alpha = 0.22f), Color.Transparent)
                    )
                )
        )
        Box(
            modifier = Modifier
                .size(220.dp)
                .align(Alignment.BottomStart)
                .offset(x = (-70).dp, y = 70.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.12f), Color.Transparent)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 32.dp, vertical = 28.dp)
                .alpha(contentAlpha.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Subtle Glassmorphism Security Pill
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, GoldSecondary.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = BaghlanLineIcons.Success,
                        contentDescription = null,
                        tint = GoldSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "فین‌تک امن و چندارزی",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                }
            }

            // Center Brand Emblem + Logotype
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Surface(
                    modifier = Modifier.scale(logoScale.value),
                    shape = RoundedCornerShape(28.dp),
                    color = Color.White.copy(alpha = 0.12f),
                    border = BorderStroke(1.5.dp, GoldSecondary.copy(alpha = 0.6f))
                ) {
                    Box(
                        modifier = Modifier
                            .background(BaghlanGradients.GlassOverlay)
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        BaghlanBrandMark(
                            variant = BaghlanLogoVariant.SQUARE,
                            size = 86.dp
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "بغلان پی",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "BAGHLAN PAY",
                        fontFamily = InterNumericFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        letterSpacing = 2.8.sp,
                        color = GoldSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "انتقال سریع، مطمئن و بدون مرز پول و خدمات دیجیتال",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.86f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Footer trust caption
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "AFN • IRT • TRY • USD • USDT",
                    fontFamily = InterNumericFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    letterSpacing = 1.2.sp,
                    color = Color.White.copy(alpha = 0.72f)
                )
            }
        }
    }
}
