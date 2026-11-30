package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PromoBannerEntity
import com.example.localization.LocalAppStrings
import com.example.model.AutoOrderStatus
import com.example.model.AutoPaymentMethod
import com.example.model.BannerScreenSlot
import com.example.model.CurrencyCode
import com.example.model.DigitalProduct
import com.example.model.DigitalServiceCategory
import com.example.model.RecipientValidationResult
import com.example.model.RecipientValidator
import com.example.model.RegistrationValidator
import com.example.model.SampleCatalog
import com.example.model.supplierChannelFor
import com.example.ui.components.BaghlanLineIcons
import com.example.ui.components.CurrencyChipsRow
import com.example.ui.components.PromotionalBannerCarousel
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.LocalBaghlanColors
import com.example.ui.theme.emeraldCardShadow
import com.example.ui.theme.numericPriceStyle
import com.example.viewmodel.BaghlanUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServicesScreen(
    state: BaghlanUiState,
    rebuyProductId: String? = null,
    rebuyRecipient: String? = null,
    onConsumeRebuy: () -> Unit = {},
    onSelectCategory: (DigitalServiceCategory) -> Unit,
    onSelectOperator: (String?) -> Unit,
    onPurchaseAutoProduct: (
        product: DigitalProduct,
        targetId: String,
        paymentMethod: AutoPaymentMethod,
        payCurrency: CurrencyCode,
        onQueued: (orderId: Long) -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    onOpenOrderResult: (orderId: Long) -> Unit = {},
    onPromoBannerClick: (PromoBannerEntity) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val ext = LocalBaghlanColors.current
    var checkoutProduct by remember { mutableStateOf<DigitalProduct?>(null) }
    var prefillRecipient by remember { mutableStateOf("") }
    var showOrdersHistorySheet by remember { mutableStateOf(false) }

    LaunchedEffect(rebuyProductId, rebuyRecipient) {
        if (rebuyProductId != null) {
            val found = SampleCatalog.digitalProducts.firstOrNull { it.id == rebuyProductId }
            if (found != null) {
                prefillRecipient = rebuyRecipient.orEmpty()
                checkoutProduct = found
            }
            onConsumeRebuy()
        }
    }

    val dbProductMap = remember(state.products) {
        state.products.associateBy { it.id }
    }

    val categoryFiltered = remember(state.selectedServiceCategory) {
        if (state.selectedServiceCategory == DigitalServiceCategory.ALL) {
            SampleCatalog.digitalProducts
        } else {
            SampleCatalog.digitalProducts.filter { it.category == state.selectedServiceCategory }
        }
    }

    val availableOperators = remember(categoryFiltered) {
        categoryFiltered.map { it.operatorName }.distinct()
    }

    val displayedProducts = remember(categoryFiltered, state.selectedOperatorFilter) {
        if (state.selectedOperatorFilter == null) categoryFiltered
        else categoryFiltered.filter { it.operatorName == state.selectedOperatorFilter }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.servicesTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "فعالسازی کاملاً خودکار پس از پرداخت",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = { showOrdersHistorySheet = true },
                        modifier = Modifier.testTag("services_order_history_btn")
                    ) {
                        BadgedBox(
                            badge = {
                                if (state.autoOrders.isNotEmpty()) {
                                    Badge(containerColor = MaterialTheme.colorScheme.primary) {
                                        Text("${state.autoOrders.size}", color = Color.White)
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = "تاریخچه سفارشات خودکار"
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ext.successContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = strings.instantActivationBadge,
                                tint = ext.success,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = strings.instantActivationBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.onSuccessContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        item {
            PromotionalBannerCarousel(
                banners = state.banners,
                slot = BannerScreenSlot.SERVICES,
                onBannerClick = onPromoBannerClick,
                horizontalPadding = PaddingValues(0.dp)
            )
        }

        // Category Chips with Icons
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DigitalServiceCategory.entries.forEach { category ->
                    val selected = state.selectedServiceCategory == category
                    val icon = when (category) {
                        DigitalServiceCategory.ALL -> BaghlanLineIcons.Services
                        DigitalServiceCategory.AF_INTERNET -> BaghlanLineIcons.Internet
                        DigitalServiceCategory.SIM_TOPUP -> BaghlanLineIcons.TopUp
                        DigitalServiceCategory.DIAMONDS -> BaghlanLineIcons.Gaming
                        DigitalServiceCategory.PUBG_UC -> BaghlanLineIcons.Gaming
                        DigitalServiceCategory.TURKEY_CREDIT -> BaghlanLineIcons.Wallet
                    }
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectCategory(category) },
                        modifier = Modifier.testTag("service_cat_${category.name}"),
                        leadingIcon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = category.label(strings),
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        label = { Text(category.label(strings)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = Color.White
                        )
                    )
                }
            }
        }

        // Operator / Service Filter Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.selectedOperatorFilter == null,
                    onClick = { onSelectOperator(null) },
                    label = { Text(strings.operatorFilterAll) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ext.goldContainer,
                        selectedLabelColor = ext.onGoldContainer
                    )
                )
                availableOperators.forEach { op ->
                    FilterChip(
                        selected = state.selectedOperatorFilter == op,
                        onClick = { onSelectOperator(op) },
                        label = { Text(op) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ext.goldContainer,
                            selectedLabelColor = ext.onGoldContainer
                        )
                    )
                }
            }
        }

        // Product Cards with Stock, Auto-ETA & Multi-Currency Pricing
        items(displayedProducts, key = { it.id }) { product ->
            val dbProd = dbProductMap[product.id]
            val priceUsd = dbProd?.priceUsd?.toDouble() ?: product.priceUsd
            val availableStock = dbProd?.availableStock ?: 100
            val isAvailable = (dbProd?.isActive ?: true) && availableStock > 0
            val channel = supplierChannelFor(product)

            val afnPrice = CurrencyCode.USD.convertTo(priceUsd, CurrencyCode.AFN)
            val irtPrice = CurrencyCode.USD.convertTo(priceUsd, CurrencyCode.IRT)
            val tryPrice = CurrencyCode.USD.convertTo(priceUsd, CurrencyCode.TRY)

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .emeraldCardShadow(elevation = 5.dp, shape = RoundedCornerShape(16.dp))
                    .testTag("product_card_${product.id}"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.8.dp, ext.cardBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_product_default),
                                contentDescription = product.operatorName,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(product.badgeColor.copy(alpha = 0.24f)),
                                contentAlignment = Alignment.Center
                            ) {
                                val icon = when (product.category) {
                                    DigitalServiceCategory.AF_INTERNET -> BaghlanLineIcons.Internet
                                    DigitalServiceCategory.SIM_TOPUP -> BaghlanLineIcons.TopUp
                                    DigitalServiceCategory.DIAMONDS -> BaghlanLineIcons.Gaming
                                    DigitalServiceCategory.PUBG_UC -> BaghlanLineIcons.Gaming
                                    DigitalServiceCategory.TURKEY_CREDIT -> BaghlanLineIcons.Wallet
                                    DigitalServiceCategory.ALL -> BaghlanLineIcons.Services
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = product.operatorName,
                                        tint = EmeraldPrimary,
                                        modifier = Modifier
                                            .padding(5.dp)
                                            .size(20.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = product.localizedTitle(state.prefs.language),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${product.operatorName} • ${product.localizedSubtitle(state.prefs.language)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = ext.subtleSurface
                                ) {
                                    Text(
                                        text = "تحویل: ${channel.estimatedEtaFa}",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (state.prefs.darkMode) ext.success else EmeraldPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isAvailable) ext.successContainer else ext.errorContainerSoft
                                ) {
                                    Text(
                                        text = if (isAvailable) {
                                            "موجودی: ${RegistrationValidator.toPersianDigits(availableStock.toString())}"
                                        } else {
                                            "ناموجود"
                                        },
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isAvailable) ext.onSuccessContainer else ext.errorSoft,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Multi-currency pricing strip + Instant Buy Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = CurrencyCode.AFN.formatAmount(afnPrice),
                                style = numericPriceStyle(17.sp, FontWeight.SemiBold),
                                color = if (state.prefs.darkMode) ext.success else EmeraldPrimary
                            )
                            Text(
                                text = "${CurrencyCode.IRT.formatAmount(irtPrice)} • ${CurrencyCode.TRY.formatAmount(tryPrice)} • ${CurrencyCode.USD.formatAmount(priceUsd)}",
                                style = numericPriceStyle(11.sp, FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Button(
                            onClick = {
                                prefillRecipient = ""
                                checkoutProduct = product
                            },
                            enabled = isAvailable,
                            modifier = Modifier
                                .height(46.dp)
                                .testTag("buy_product_${product.id}"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(if (isAvailable) strings.buyNow else "ناموجود", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Checkout Bottom Sheet (Recipient Validation + Wallet/Gateway + Auto Queue)
    checkoutProduct?.let { product ->
        val dbProd = dbProductMap[product.id]
        val effectiveUsd = dbProd?.priceUsd?.toDouble() ?: product.priceUsd
        val availableStock = dbProd?.availableStock ?: 100

        var targetId by remember(product.id, prefillRecipient) { mutableStateOf(prefillRecipient) }
        var targetTouched by remember(product.id) { mutableStateOf(false) }
        var paymentMethod by remember(product.id) { mutableStateOf(AutoPaymentMethod.WALLET) }
        var payCurrency by remember(product.id) { mutableStateOf(state.prefs.displayCurrency) }
        var submitError by remember(product.id) { mutableStateOf<String?>(null) }

        val priceInPayCurrency = CurrencyCode.USD.convertTo(effectiveUsd, payCurrency)
        val walletBalance = state.wallets[payCurrency] ?: 0.0
        val insufficientWallet = paymentMethod == AutoPaymentMethod.WALLET && walletBalance < priceInPayCurrency
        val recipientValidation = remember(product, targetId) {
            RecipientValidator.validate(product, targetId)
        }
        val recipientError = if (targetTouched && recipientValidation is RecipientValidationResult.Invalid) {
            recipientValidation.errorFa
        } else null
        val channel = supplierChannelFor(product)

        ModalBottomSheet(
            onDismissRequest = { checkoutProduct = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = product.localizedTitle(state.prefs.language),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ext.successContainer
                ) {
                    Text(
                        text = "${channel.titleFa} • تحویل ${channel.estimatedEtaFa}",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.onSuccessContainer,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedTextField(
                    value = targetId,
                    onValueChange = {
                        targetId = it
                        targetTouched = true
                        submitError = null
                    },
                    label = { Text(strings.targetAccountOrPhone) },
                    placeholder = { Text(RecipientValidator.hintFor(product)) },
                    isError = recipientError != null,
                    supportingText = recipientError?.let { err -> { Text(err) } },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("service_target_input"),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = ext.cardBorder
                    )
                )

                Text(
                    text = "روش پرداخت",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AutoPaymentMethod.entries.forEach { method ->
                        val selected = paymentMethod == method
                        val icon = if (method == AutoPaymentMethod.WALLET) {
                            Icons.Default.AccountBalanceWallet
                        } else {
                            Icons.Default.AccountBalance
                        }
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .testTag("auto_pay_method_${method.name}")
                                .clickable {
                                    paymentMethod = method
                                    submitError = null
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.2.dp,
                                if (selected) MaterialTheme.colorScheme.primary else ext.cardBorder
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = method.titleFa,
                                    tint = if (selected) Color.White else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = method.titleFa,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Text(
                    text = strings.payWithCurrency,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                CurrencyChipsRow(
                    selected = payCurrency,
                    onSelect = {
                        payCurrency = it
                        submitError = null
                    }
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ext.subtleSurface
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = strings.finalAmountLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = payCurrency.formatAmount(priceInPayCurrency),
                                style = numericPriceStyle(20.sp, FontWeight.SemiBold),
                                color = if (state.prefs.darkMode) ext.success else EmeraldPrimary
                            )
                        }
                        if (paymentMethod == AutoPaymentMethod.WALLET) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "موجودی کیف پول:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = payCurrency.formatAmount(walletBalance),
                                    style = numericPriceStyle(13.sp, FontWeight.Medium),
                                    color = if (insufficientWallet) ext.errorSoft else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        } else {
                            Text(
                                text = "پرداخت مستقیم با درگاه بانکی",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (state.prefs.darkMode) ext.success else EmeraldPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                if (insufficientWallet) {
                    Text(
                        text = "موجودی کیف پول ${payCurrency.code} کافی نیست؛ کیف پول را شارژ کنید یا درگاه بانکی را انتخاب کنید.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.errorSoft
                    )
                }

                if (submitError != null) {
                    Text(
                        text = submitError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.errorSoft
                    )
                }

                Button(
                    onClick = {
                        targetTouched = true
                        if (recipientValidation is RecipientValidationResult.Invalid) {
                            submitError = recipientValidation.errorFa
                            return@Button
                        }
                        if (availableStock <= 0) {
                            submitError = "موجودی محصول به پایان رسیده است"
                            return@Button
                        }
                        if (insufficientWallet) {
                            submitError = "موجودی کیف پول کافی نیست"
                            return@Button
                        }
                        onPurchaseAutoProduct(
                            product,
                            targetId,
                            paymentMethod,
                            payCurrency,
                            { orderId ->
                                checkoutProduct = null
                                onOpenOrderResult(orderId)
                            },
                            { err -> submitError = err }
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("confirm_service_purchase_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = strings.completePurchase
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "پرداخت و فعال‌سازی خودکار",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    // Order Queue & History Sheet
    if (showOrdersHistorySheet) {
        ModalBottomSheet(
            onDismissRequest = { showOrdersHistorySheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "صف و تاریخچه سفارشات خودکار",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                if (state.autoOrders.isEmpty()) {
                    Text(
                        text = "هنوز سفارش خودکاری ثبت نشده است.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 20.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.autoOrders, key = { it.id }) { order ->
                            val st = AutoOrderStatus.entries.firstOrNull { it.name == order.status }
                                ?: AutoOrderStatus.QUEUED
                            val payCur = CurrencyCode.fromCode(order.payCurrencyCode)
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        showOrdersHistorySheet = false
                                        onOpenOrderResult(order.id)
                                    },
                                shape = RoundedCornerShape(14.dp),
                                color = ext.subtleSurface,
                                border = BorderStroke(1.dp, ext.cardBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(order.productTitle, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "${order.trackingCode} • ${order.targetRecipient}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = payCur.formatAmount(order.paidAmount),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (st == AutoOrderStatus.ACTIVATED) {
                                                ext.successContainer
                                            } else {
                                                ext.warningContainer
                                            }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (st == AutoOrderStatus.ACTIVATED) {
                                                        Icons.Default.Bolt
                                                    } else {
                                                        Icons.Default.Schedule
                                                    },
                                                    contentDescription = null,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Text(
                                                    text = st.titleFa,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
