package com.example.ui.components

import android.media.MediaPlayer
import android.net.Uri
import android.widget.FrameLayout
import android.widget.VideoView
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.PromoBannerEntity
import com.example.model.BannerPolicy
import com.example.model.BannerPresetDrawable
import com.example.model.BannerScreenSlot
import com.example.model.BannerStyleMode
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

@Composable
fun PromotionalBannerCarousel(
    banners: List<PromoBannerEntity>,
    slot: BannerScreenSlot,
    onBannerClick: (PromoBannerEntity) -> Unit,
    modifier: Modifier = Modifier,
    horizontalPadding: PaddingValues = PaddingValues(horizontal = 16.dp)
) {
    val activeSlides = remember(banners, slot) {
        BannerPolicy.filterActiveForSlot(banners, slot)
    }
    if (activeSlides.isEmpty()) return

    val pagerState = rememberPagerState(pageCount = { activeSlides.size })
    val scope = rememberCoroutineScope()
    var activeVideoUnmuted by remember { mutableStateOf(false) }

    LaunchedEffect(activeSlides.size, pagerState.currentPage, pagerState.isScrollInProgress, activeVideoUnmuted) {
        if (activeSlides.size > 1 && !pagerState.isScrollInProgress && !activeVideoUnmuted) {
            delay(BannerPolicy.AUTO_SLIDE_INTERVAL_MS)
            val nextPage = (pagerState.currentPage + 1) % activeSlides.size
            pagerState.animateScrollToPage(nextPage)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("promo_banner_carousel"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        HorizontalPager(
            state = pagerState,
            contentPadding = horizontalPadding,
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val banner = activeSlides[page]
            val isCurrentPage = pagerState.currentPage == page
            PromoBannerSlideCard(
                banner = banner,
                isCurrentPage = isCurrentPage,
                onClick = { onBannerClick(banner) },
                onUnmutedChanged = { unmuted ->
                    if (isCurrentPage) {
                        activeVideoUnmuted = unmuted
                    }
                }
            )
        }

        if (activeSlides.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("promo_banner_indicators"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                activeSlides.forEachIndexed { index, _ ->
                    val isSelected = pagerState.currentPage == index
                    val width by animateDpAsState(
                        targetValue = if (isSelected) 22.dp else 8.dp,
                        label = "indicator_width"
                    )
                    val color by animateColorAsState(
                        targetValue = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f)
                        },
                        label = "indicator_color"
                    )
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .height(8.dp)
                            .width(width)
                            .clip(CircleShape)
                            .background(color)
                            .clickable {
                                scope.launch { pagerState.animateScrollToPage(index) }
                            }
                    )
                }
            }
        }
    }
}

@Composable
private fun PromoBannerSlideCard(
    banner: PromoBannerEntity,
    isCurrentPage: Boolean,
    onClick: () -> Unit,
    onUnmutedChanged: (Boolean) -> Unit
) {
    val styleMode = BannerPolicy.parseStyleMode(banner.styleMode)
    val preset = BannerPresetDrawable.fromKey(banner.presetDrawableKey)
    var isMuted by remember(banner.id) { mutableStateOf(true) }

    LaunchedEffect(isCurrentPage) {
        if (!isCurrentPage && !isMuted) {
            isMuted = true
            onUnmutedChanged(false)
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(198.dp)
            .testTag("promo_banner_card_${banner.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, GoldSecondary.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // 1. Background Media Layer (Uploaded Video / Motion Video Preview / Uploaded Image / Preset Drawable)
            when (styleMode) {
                BannerStyleMode.VIDEO -> {
                    BannerVideoBackground(
                        localMediaPath = banner.localMediaPath,
                        fallbackDrawableRes = preset.drawableRes,
                        durationSec = banner.videoDurationSec.coerceIn(10, 20),
                        isCurrentPage = isCurrentPage,
                        isMuted = isMuted,
                        modifier = Modifier.matchParentSize()
                    )
                }
                BannerStyleMode.SIMPLE_IMAGE,
                BannerStyleMode.HYBRID_CTA -> {
                    BannerImageBackground(
                        localMediaPath = banner.localMediaPath,
                        fallbackDrawableRes = preset.drawableRes,
                        contentDescription = banner.title,
                        modifier = Modifier.matchParentSize()
                    )
                }
            }

            // 2. Emerald-to-Gold gradient scrim for cohesive luxury contrast
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                GoldSecondary.copy(alpha = 0.28f),
                                EmeraldPrimary.copy(alpha = 0.68f),
                                EmeraldDark.copy(alpha = 0.88f)
                            )
                        )
                    )
            )

            // 3. Foreground Content Layer per Style Mode
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Row: Badge + Video Mute Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (banner.badgeText.isNotBlank() || styleMode == BannerStyleMode.VIDEO) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (styleMode == BannerStyleMode.VIDEO) {
                                Color.Black.copy(alpha = 0.48f)
                            } else {
                                GoldSecondary
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (styleMode == BannerStyleMode.VIDEO) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        tint = GoldSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = banner.badgeText.ifBlank { "ویدیو ${banner.videoDurationSec} ثانیه" },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (styleMode == BannerStyleMode.VIDEO) Color.White else Color(0xFF1F1600),
                                    maxLines = 1
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    if (styleMode == BannerStyleMode.VIDEO) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.52f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
                        ) {
                            IconButton(
                                onClick = {
                                    val nextMuted = !isMuted
                                    isMuted = nextMuted
                                    onUnmutedChanged(!nextMuted)
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("promo_video_mute_${banner.id}")
                            ) {
                                Icon(
                                    imageVector = if (isMuted) {
                                        Icons.AutoMirrored.Filled.VolumeOff
                                    } else {
                                        Icons.AutoMirrored.Filled.VolumeUp
                                    },
                                    contentDescription = if (isMuted) "فعال‌سازی صدا" else "بی‌صدا کردن ویدیو",
                                    tint = if (isMuted) Color.White else GoldSecondary
                                )
                            }
                        }
                    }
                }

                // Bottom Row: Title + Subtitle + Optional Hybrid CTA / Video Audio Status
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = banner.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (banner.subtitle.isNotBlank()) {
                            Text(
                                text = banner.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (styleMode == BannerStyleMode.VIDEO) {
                            Text(
                                text = if (isMuted) "پخش خودکار بدون صدا • برای صدا کلیک کنید" else "پخش با صدا فعال است",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldSecondary,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }

                    if (styleMode == BannerStyleMode.HYBRID_CTA ||
                        (styleMode == BannerStyleMode.VIDEO && banner.ctaLabel.isNotBlank())
                    ) {
                        Button(
                            onClick = onClick,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldSecondary,
                                contentColor = Color(0xFF1F1600)
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("promo_banner_cta_${banner.id}")
                        ) {
                            Text(
                                text = banner.ctaLabel.ifBlank { "مشاهده" },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BannerImageBackground(
    localMediaPath: String,
    fallbackDrawableRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val customBitmap = remember(localMediaPath) {
        if (localMediaPath.isNotBlank()) loadSampledSlipBitmap(localMediaPath, maxDimensionPx = 1280) else null
    }
    if (customBitmap != null) {
        Image(
            bitmap = customBitmap,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    } else {
        Image(
            painter = painterResource(id = fallbackDrawableRes),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
private fun BannerVideoBackground(
    localMediaPath: String,
    fallbackDrawableRes: Int,
    durationSec: Int,
    isCurrentPage: Boolean,
    isMuted: Boolean,
    modifier: Modifier = Modifier
) {
    val hasPlayableMedia = remember(localMediaPath) {
        when {
            localMediaPath.startsWith("http://") ||
                localMediaPath.startsWith("https://") ||
                localMediaPath.startsWith("content://") ||
                localMediaPath.startsWith("android.resource://") -> true
            localMediaPath.isNotBlank() -> File(localMediaPath).exists()
            else -> false
        }
    }

    if (hasPlayableMedia) {
        var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
        var videoReady by remember { mutableStateOf(false) }

        LaunchedEffect(isMuted, mediaPlayer) {
            runCatching {
                val vol = if (isMuted) 0f else 1f
                mediaPlayer?.setVolume(vol, vol)
            }
        }

        Box(modifier = modifier) {
            if (!videoReady) {
                Image(
                    painter = painterResource(id = fallbackDrawableRes),
                    contentDescription = null,
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop
                )
            }

            var viewRef by remember { mutableStateOf<VideoView?>(null) }
            LaunchedEffect(isCurrentPage, viewRef) {
                runCatching {
                    if (isCurrentPage) viewRef?.start() else viewRef?.pause()
                }
            }
            DisposableEffect(Unit) {
                onDispose {
                    runCatching {
                        viewRef?.stopPlayback()
                        mediaPlayer = null
                    }
                }
            }

            AndroidView(
                factory = { ctx ->
                    FrameLayout(ctx).apply {
                        val videoView = VideoView(ctx).apply {
                            val uri = if (localMediaPath.startsWith("/")) {
                                Uri.fromFile(File(localMediaPath))
                            } else {
                                Uri.parse(localMediaPath)
                            }
                            setVideoURI(uri)
                            setOnPreparedListener { mp ->
                                mediaPlayer = mp
                                mp.isLooping = true
                                val vol = if (isMuted) 0f else 1f
                                mp.setVolume(vol, vol)
                                videoReady = true
                                if (isCurrentPage) start()
                            }
                            setOnErrorListener { _, _, _ ->
                                videoReady = false
                                true
                            }
                        }
                        viewRef = videoView
                        addView(
                            videoView,
                            FrameLayout.LayoutParams(
                                FrameLayout.LayoutParams.MATCH_PARENT,
                                FrameLayout.LayoutParams.MATCH_PARENT
                            )
                        )
                    }
                },
                modifier = Modifier.matchParentSize()
            )
        }
    } else {
        // Animated motion-promo preview for pre-seeded short promo video banner
        val transition = rememberInfiniteTransition(label = "video_motion")
        val sweep by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "motion_sweep"
        )
        var elapsedSec by remember(durationSec) { mutableIntStateOf(0) }
        LaunchedEffect(isCurrentPage, durationSec) {
            while (true) {
                delay(1000L)
                if (isCurrentPage) {
                    elapsedSec = (elapsedSec + 1) % (durationSec + 1)
                }
            }
        }

        Box(modifier = modifier) {
            Image(
                painter = painterResource(id = fallbackDrawableRes),
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop
            )
            Canvas(modifier = Modifier.matchParentSize()) {
                val x = size.width * sweep
                drawCircle(
                    color = GoldSecondary.copy(alpha = 0.22f),
                    radius = size.height * 0.65f,
                    center = Offset(x, size.height * 0.25f)
                )
            }
            // Subtle bottom progress bar + timer chip
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Black.copy(alpha = 0.45f)
                    ) {
                        Text(
                            text = String.format(Locale.US, "00:%02d / 00:%02d", elapsedSec, durationSec),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(Color.White.copy(alpha = 0.2f))
                ) {
                    val progress = (elapsedSec.toFloat() / durationSec.coerceAtLeast(1)).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(3.dp)
                            .background(GoldSecondary)
                    )
                }
            }
        }
    }
}
