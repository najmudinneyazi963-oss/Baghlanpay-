package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PromoBannerEntity
import com.example.data.TransactionEntity
import com.example.localization.LocalAppStrings
import com.example.model.BannerScreenSlot
import com.example.model.CurrencyCode
import com.example.model.DigitalServiceCategory
import com.example.model.SampleCatalog
import com.example.ui.components.BaghlanBrandMark
import com.example.ui.components.BaghlanLineIcons
import com.example.ui.components.BaghlanLogoVariant
import com.example.ui.components.LiveRateTickerBar
import com.example.ui.components.PromotionalBannerCarousel
import com.example.ui.components.TransactionReceiptSheet
import com.example.ui.components.TransactionRowCard
import com.example.ui.theme.BaghlanGradients
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldSecondary
import com.example.ui.theme.LocalBaghlanColors
import com.example.ui.theme.emeraldCardShadow
import com.example.ui.theme.numericPriceStyle
import com.example.viewmodel.BaghlanUiState

@Composable
fun HomeScreen(
    state: BaghlanUiState,
    onSelectDisplayCurrency: (CurrencyCode) -> Unit,
    onToggleHideBalances: () -> Unit,
    onNavigateTransfer: () -> Unit,
    onNavigateWallet: (openConverter: Boolean) -> Unit,
    onNavigateServices: (DigitalServiceCategory) -> Unit,
    onPromoBannerClick: (PromoBannerEntity) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val ext = LocalBaghlanColors.current
    var selectedReceiptTx by remember { mutableStateOf<TransactionEntity?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BaghlanBrandMark(
                        variant = BaghlanLogoVariant.SQUARE,
                        size = 44.dp
                    )
                    Column {
                        Text(
                            text = "${strings.welcomeGreeting}، ${state.prefs.userName}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = ext.goldContainer
                        ) {
                            Text(
                                text = state.prefs.accountTier.label(strings),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.onGoldContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                IconButton(
                    onClick = { onNavigateWallet(false) },
                    modifier = Modifier.testTag("home_notifications_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsNone,
                        contentDescription = strings.notificationsSetting,
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        // Live Exchange Rate Ticker Bar
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.liveRatesTitle,
                    modifier = Modifier.padding(horizontal = 16.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
                LiveRateTickerBar(items = SampleCatalog.tickerItems)
            }
        }

        // Hero Total Balance Card (White card with soft shadow + dark emerald text) + 5 Main Currencies
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .emeraldCardShadow(elevation = 8.dp, shape = RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(0.8.dp, ext.cardBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(GoldSecondary)
                                )
                                Text(
                                    text = strings.totalBalance,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            IconButton(
                                onClick = onToggleHideBalances,
                                modifier = Modifier.testTag("toggle_balance_visibility")
                            ) {
                                Icon(
                                    imageVector = if (state.prefs.hideBalances) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = strings.totalBalance,
                                    tint = EmeraldPrimary
                                )
                            }
                        }

                        val displayCurrency = state.prefs.displayCurrency
                        val total = state.totalBalanceIn(displayCurrency)
                        val balanceTextColor = if (state.prefs.darkMode) ext.success else EmeraldDark
                        Text(
                            text = if (state.prefs.hideBalances) "•••••••" else displayCurrency.formatAmount(total),
                            style = numericPriceStyle(30.sp, FontWeight.SemiBold),
                            color = balanceTextColor
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Switch display currency pills inside hero card
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CurrencyCode.entries.forEach { code ->
                                val selected = code == displayCurrency
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .testTag("hero_currency_${code.code}")
                                        .clickable { onSelectDisplayCurrency(code) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) EmeraldPrimary else ext.subtleSurface
                                ) {
                                    Text(
                                        text = code.code,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // 5 Main Currencies horizontal mini cards
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(CurrencyCode.entries) { currency ->
                        val balance = state.wallets[currency] ?: 0.0
                        Card(
                            modifier = Modifier
                                .width(142.dp)
                                .emeraldCardShadow(elevation = 4.dp, shape = RoundedCornerShape(14.dp))
                                .testTag("mini_wallet_${currency.code}")
                                .clickable { onNavigateWallet(false) },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.8.dp, ext.cardBorder),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(currency.flagEmoji)
                                    Text(
                                        text = currency.localizedName(state.prefs.language),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = if (state.prefs.hideBalances) "••••" else currency.formatAmount(balance),
                                    style = numericPriceStyle(14.5.sp, FontWeight.Medium),
                                    color = if (state.prefs.darkMode) ext.success else EmeraldDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Promotional Banners & Video Carousel (directly under balance & currencies)
        item {
            PromotionalBannerCarousel(
                banners = state.banners,
                slot = BannerScreenSlot.HOME,
                onBannerClick = onPromoBannerClick
            )
        }

        // Quick Actions (4 large colorful buttons)
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = strings.quickActions,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = strings.actionTransfer,
                        icon = BaghlanLineIcons.Transfer,
                        containerColor = EmeraldPrimary,
                        contentColor = Color.White,
                        tag = "quick_action_transfer",
                        onClick = onNavigateTransfer,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        title = strings.actionTopupInternet,
                        icon = BaghlanLineIcons.TopUp,
                        containerColor = EmeraldPrimary,
                        contentColor = Color.White,
                        tag = "quick_action_topup",
                        onClick = { onNavigateServices(DigitalServiceCategory.AF_INTERNET) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = strings.actionDigitalServices,
                        icon = BaghlanLineIcons.Gaming,
                        containerColor = EmeraldPrimary,
                        contentColor = Color.White,
                        tag = "quick_action_digital",
                        onClick = { onNavigateServices(DigitalServiceCategory.DIAMONDS) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        title = strings.actionConvert,
                        icon = BaghlanLineIcons.Exchange,
                        containerColor = EmeraldPrimary,
                        contentColor = Color.White,
                        tag = "quick_action_convert",
                        onClick = { onNavigateWallet(true) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Recent Transactions Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.recentTransactions,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = { onNavigateWallet(false) }) {
                    Text(strings.seeAll)
                }
            }
        }

        // Recent Transactions List
        items(state.transactions.take(6), key = { it.id }) { tx ->
            TransactionRowCard(
                tx = tx,
                onClick = { selectedReceiptTx = tx },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }

    selectedReceiptTx?.let { tx ->
        TransactionReceiptSheet(tx = tx, onDismiss = { selectedReceiptTx = null })
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(82.dp)
            .clip(RoundedCornerShape(18.dp))
            .testTag(tag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = containerColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = GoldSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Start
            )
        }
    }
}
