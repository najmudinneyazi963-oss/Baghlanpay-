package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PromoBannerEntity
import com.example.data.TransactionEntity
import com.example.localization.LocalAppStrings
import com.example.model.BannerScreenSlot
import com.example.model.CurrencyCode
import com.example.ui.components.BaghlanLineIcons
import com.example.ui.components.CurrencyChipsRow
import com.example.ui.components.PromotionalBannerCarousel
import com.example.ui.components.TransactionReceiptSheet
import com.example.ui.components.TransactionRowCard
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.LocalBaghlanColors
import com.example.ui.theme.emeraldCardShadow
import com.example.ui.theme.numericPriceStyle
import com.example.viewmodel.BaghlanUiState

@Composable
fun WalletScreen(
    state: BaghlanUiState,
    openConverterInitially: Boolean,
    onConsumeOpenConverter: () -> Unit,
    onDeposit: (CurrencyCode, Double, String) -> Unit,
    onWithdraw: (CurrencyCode, Double, String) -> Unit,
    onConvert: (CurrencyCode, CurrencyCode, Double) -> Unit,
    onOpenDepositSlip: (CurrencyCode, Boolean) -> Unit,
    onPromoBannerClick: (PromoBannerEntity) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val ext = LocalBaghlanColors.current

    var actionSheet by remember { mutableStateOf<WalletSheetAction?>(null) }
    var historyCurrencyFilter by remember { mutableStateOf<CurrencyCode?>(null) }
    var selectedReceiptTx by remember { mutableStateOf<TransactionEntity?>(null) }

    LaunchedEffect(openConverterInitially) {
        if (openConverterInitially) {
            actionSheet = WalletSheetAction.Convert(CurrencyCode.USD, CurrencyCode.AFN)
            onConsumeOpenConverter()
        }
    }

    val filteredHistory = remember(state.transactions, historyCurrencyFilter) {
        if (historyCurrencyFilter == null) state.transactions
        else state.transactions.filter { it.currencyCode == historyCurrencyFilter!!.code }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header + Quick Convert Banner
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.walletTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Button(
                    onClick = { actionSheet = WalletSheetAction.Convert(CurrencyCode.USD, CurrencyCode.AFN) },
                    modifier = Modifier.testTag("wallet_quick_convert_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = BaghlanLineIcons.Exchange,
                        contentDescription = strings.quickConvert,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.quickConvert, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        item {
            PromotionalBannerCarousel(
                banners = state.banners,
                slot = BannerScreenSlot.WALLET,
                onBannerClick = onPromoBannerClick,
                horizontalPadding = PaddingValues(0.dp)
            )
        }

        // Deposit Slip Submission & History Shortcuts
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onOpenDepositSlip(CurrencyCode.IRT, false) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("wallet_submit_slip_btn"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        contentColor = Color.White
                    )
                ) {
                    Icon(BaghlanLineIcons.DepositSlip, contentDescription = "ثبت فیش واریزی", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ثبت فیش واریزی", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { onOpenDepositSlip(CurrencyCode.IRT, true) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("wallet_slip_history_btn"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, EmeraldPrimary),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = EmeraldPrimary
                    )
                ) {
                    Icon(Icons.Default.History, contentDescription = "تاریخچه فیش‌ها", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تاریخچه فیش‌ها (${state.depositSlips.size})", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // Separate card for each of the 5 currencies (IRT, AFN, TRY, USD, USDT)
        items(
            listOf(
                CurrencyCode.AFN,
                CurrencyCode.IRT,
                CurrencyCode.TRY,
                CurrencyCode.USD,
                CurrencyCode.USDT
            )
        ) { currency ->
            val balance = state.wallets[currency] ?: 0.0
            val usdEquivalent = currency.convertTo(balance, CurrencyCode.USD)

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .emeraldCardShadow(elevation = 5.dp, shape = RoundedCornerShape(16.dp))
                    .testTag("wallet_currency_card_${currency.code}"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.8.dp, ext.cardBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(currency.accentColor.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = currency.flagEmoji,
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                            Column {
                                Text(
                                    text = currency.localizedName(state.prefs.language),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = currency.code,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = currency.formatAmount(balance),
                                style = numericPriceStyle(20.sp, FontWeight.Medium),
                                color = if (state.prefs.darkMode) ext.success else EmeraldDark
                            )
                            if (currency != CurrencyCode.USD) {
                                Text(
                                    text = "≈ ${CurrencyCode.USD.formatAmount(usdEquivalent)}",
                                    style = numericPriceStyle(12.sp, FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { actionSheet = WalletSheetAction.Deposit(currency) },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("deposit_btn_${currency.code}"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = strings.deposit,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.deposit, style = MaterialTheme.typography.labelMedium)
                        }

                        OutlinedButton(
                            onClick = { actionSheet = WalletSheetAction.Withdraw(currency) },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("withdraw_btn_${currency.code}"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowUpward,
                                contentDescription = strings.withdraw,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.withdraw, style = MaterialTheme.typography.labelMedium)
                        }

                        Surface(
                            modifier = Modifier
                                .height(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .testTag("convert_btn_${currency.code}"),
                            color = EmeraldPrimary,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    val target = if (currency == CurrencyCode.AFN) CurrencyCode.IRT else CurrencyCode.AFN
                                    actionSheet = WalletSheetAction.Convert(currency, target)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.CompareArrows,
                                    contentDescription = strings.quickConvert,
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        // Balance Change History Section + Filter
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = strings.balanceHistory,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = historyCurrencyFilter == null,
                    onClick = { historyCurrencyFilter = null },
                    label = { Text(strings.allCurrencies) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = Color.White
                    )
                )
                CurrencyCode.entries.forEach { code ->
                    FilterChip(
                        selected = historyCurrencyFilter == code,
                        onClick = { historyCurrencyFilter = code },
                        label = { Text("${code.flagEmoji} ${code.code}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        if (filteredHistory.isEmpty()) {
            item {
                Text(
                    text = strings.emptyTransactions,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }
        } else {
            items(filteredHistory, key = { it.id }) { tx ->
                TransactionRowCard(tx = tx, onClick = { selectedReceiptTx = tx })
            }
        }
    }

    selectedReceiptTx?.let { tx ->
        TransactionReceiptSheet(tx = tx, onDismiss = { selectedReceiptTx = null })
    }

    actionSheet?.let { sheet ->
        WalletActionSheet(
            action = sheet,
            wallets = state.wallets,
            onDismiss = { actionSheet = null },
            onDeposit = { c, amt, note ->
                onDeposit(c, amt, note)
                actionSheet = null
            },
            onWithdraw = { c, amt, dest ->
                onWithdraw(c, amt, dest)
                actionSheet = null
            },
            onConvert = { from, to, amt ->
                onConvert(from, to, amt)
                actionSheet = null
            },
            onOpenDepositSlip = { cur ->
                actionSheet = null
                onOpenDepositSlip(cur, false)
            }
        )
    }
}

private sealed interface WalletSheetAction {
    data class Deposit(val currency: CurrencyCode) : WalletSheetAction
    data class Withdraw(val currency: CurrencyCode) : WalletSheetAction
    data class Convert(val from: CurrencyCode, val to: CurrencyCode) : WalletSheetAction
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WalletActionSheet(
    action: WalletSheetAction,
    wallets: Map<CurrencyCode, Double>,
    onDismiss: () -> Unit,
    onDeposit: (CurrencyCode, Double, String) -> Unit,
    onWithdraw: (CurrencyCode, Double, String) -> Unit,
    onConvert: (CurrencyCode, CurrencyCode, Double) -> Unit,
    onOpenDepositSlip: (CurrencyCode) -> Unit
) {
    val strings = LocalAppStrings.current
    val ext = LocalBaghlanColors.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        when (action) {
            is WalletSheetAction.Deposit -> {
                var selectedCurrency by remember { mutableStateOf(action.currency) }
                var amountText by remember { mutableStateOf("") }
                var noteText by remember { mutableStateOf("") }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = strings.deposit,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    CurrencyChipsRow(selected = selectedCurrency, onSelect = { selectedCurrency = it })
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("${strings.amount} (${selectedCurrency.code})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("deposit_amount_input"),
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("توضیحات / شماره کارت یا صرافی") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )
                    Button(
                        onClick = {
                            onDeposit(selectedCurrency, amountText.toDoubleOrNull() ?: 0.0, noteText)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("confirm_deposit_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(strings.confirm, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onOpenDepositSlip(selectedCurrency) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("sheet_open_deposit_slip_btn"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ارسال فیش بانکی برای ${selectedCurrency.code}")
                    }
                }
            }

            is WalletSheetAction.Withdraw -> {
                var selectedCurrency by remember { mutableStateOf(action.currency) }
                var amountText by remember { mutableStateOf("") }
                var destinationText by remember { mutableStateOf("") }
                val available = wallets[selectedCurrency] ?: 0.0

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = strings.withdraw,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    CurrencyChipsRow(selected = selectedCurrency, onSelect = { selectedCurrency = it })
                    Text(
                        text = "${strings.totalBalance}: ${selectedCurrency.formatAmount(available)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("${strings.amount} (${selectedCurrency.code})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("withdraw_amount_input"),
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = destinationText,
                        onValueChange = { destinationText = it },
                        label = { Text("شماره حساب / شبا / نمایندگی مقصد") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )
                    Button(
                        onClick = {
                            onWithdraw(selectedCurrency, amountText.toDoubleOrNull() ?: 0.0, destinationText)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("confirm_withdraw_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text(strings.confirm, fontWeight = FontWeight.Bold)
                    }
                }
            }

            is WalletSheetAction.Convert -> {
                var fromCurrency by remember { mutableStateOf(action.from) }
                var toCurrency by remember { mutableStateOf(action.to) }
                var amountText by remember { mutableStateOf("100") }
                val amount = amountText.toDoubleOrNull() ?: 0.0
                val received = fromCurrency.convertTo(amount, toCurrency)
                val rate = fromCurrency.exchangeRateTo(toCurrency)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = strings.quickConvert,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(strings.fromCurrency, style = MaterialTheme.typography.labelLarge)
                    CurrencyChipsRow(selected = fromCurrency, onSelect = { fromCurrency = it })

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        FilledTonalButton(
                            onClick = {
                                val oldFrom = fromCurrency
                                fromCurrency = toCurrency
                                toCurrency = oldFrom
                            },
                            shape = CircleShape
                        ) {
                            Icon(
                                imageVector = Icons.Default.SwapVert,
                                contentDescription = strings.quickConvert
                            )
                        }
                    }

                    Text(strings.toCurrency, style = MaterialTheme.typography.labelLarge)
                    CurrencyChipsRow(selected = toCurrency, onSelect = { toCurrency = it })

                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("${strings.amount} (${fromCurrency.code})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("convert_amount_input"),
                        shape = RoundedCornerShape(14.dp)
                    )

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ext.subtleSurface
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(strings.exchangeRateLabel, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = "1 ${fromCurrency.code} = ${toCurrency.formatAmount(rate)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(strings.youReceive, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = toCurrency.formatAmount(received),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { onConvert(fromCurrency, toCurrency, amount) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("confirm_convert_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(strings.convertNow, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
