package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TransferReceiptResult
import com.example.localization.LocalAppStrings
import com.example.model.ContactOrAgent
import com.example.model.Country
import com.example.model.CurrencyCode
import com.example.model.PaymentMethod
import com.example.model.SampleCatalog
import com.example.model.TransactionType
import com.example.model.normalizeNumericInput
import com.example.ui.components.TransactionRowCard
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.LocalBaghlanColors
import com.example.ui.theme.numericPriceStyle
import com.example.viewmodel.BaghlanUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class PickerMode { CONTACTS, AGENTS }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferScreen(
    state: BaghlanUiState,
    onBack: () -> Unit,
    onConfirmTransfer: (
        senderName: String,
        senderPhone: String,
        receiverName: String,
        receiverPhone: String,
        origin: Country,
        destination: Country,
        destinationCity: String,
        deliveryAgent: String,
        sendCurrency: CurrencyCode,
        receiveCurrency: CurrencyCode,
        amount: Double,
        paymentMethod: PaymentMethod,
        saveContact: Boolean,
        onComplete: (TransferReceiptResult?) -> Unit
    ) -> Unit,
    onOpenDepositSlip: (currency: CurrencyCode, amountRaw: String, orderCode: String) -> Unit = { _, _, _ -> }
) {
    val strings = LocalAppStrings.current
    val ext = LocalBaghlanColors.current

    var receiptResult by remember { mutableStateOf<TransferReceiptResult?>(null) }
    var showHistorySheet by remember { mutableStateOf(false) }

    BackHandler {
        if (receiptResult != null) {
            receiptResult = null
        } else {
            onBack()
        }
    }

    var originCountry by remember { mutableStateOf(Country.IRAN) }
    var destinationCountry by remember { mutableStateOf(Country.AFGHANISTAN) }
    var destinationCity by remember { mutableStateOf(Country.AFGHANISTAN.cities.first()) }
    var deliveryAgent by remember { mutableStateOf("نمایندگی مرکزی پلخمری (بغلان)") }

    var senderName by remember(state.prefs.userName) { mutableStateOf(state.prefs.userName) }
    var senderPhone by remember(state.prefs.userPhone) { mutableStateOf(state.prefs.userPhone) }

    var receiverName by remember { mutableStateOf("") }
    var receiverPhone by remember { mutableStateOf("") }
    var saveFrequentContact by remember { mutableStateOf(false) }

    var sendCurrency by remember { mutableStateOf(CurrencyCode.IRT) }
    var receiveCurrency by remember { mutableStateOf(Country.AFGHANISTAN.defaultCurrency) }
    var amountInput by remember { mutableStateOf("5000000") }
    var paymentMethod by remember { mutableStateOf(PaymentMethod.WALLET) }
    var slipReference by remember { mutableStateOf("") }
    var isProcessing by remember { mutableStateOf(false) }

    var pickerMode by remember { mutableStateOf<PickerMode?>(null) }

    val normalizedAmount = remember(amountInput) { normalizeNumericInput(amountInput) }
    val amount = normalizedAmount.toDoubleOrNull() ?: 0.0

    // Corridor + tier dynamic fee calculation
    val corridorAdjustment = remember(originCountry, destinationCountry) {
        if (originCountry == destinationCountry) 0.0 else 0.005
    }
    val effectiveFeeRate = state.prefs.accountTier.feeRate + corridorAdjustment
    val feeAmount = amount * effectiveFeeRate
    val totalPayable = amount + feeAmount
    val netReceivable = sendCurrency.convertTo(amount, receiveCurrency)
    val availableBalance = state.wallets[sendCurrency] ?: 0.0
    val isWalletInsufficient = paymentMethod == PaymentMethod.WALLET && totalPayable > availableBalance

    val estimatedTimeText = remember(originCountry, destinationCountry, paymentMethod) {
        if (paymentMethod == PaymentMethod.WALLET && destinationCountry == Country.AFGHANISTAN) {
            strings.arrivalTimeValue
        } else {
            when (state.prefs.language) {
                com.example.localization.AppLanguage.ENGLISH -> "30 mins to 2 hours"
                com.example.localization.AppLanguage.TURKISH -> "30 dakika - 2 saat"
                com.example.localization.AppLanguage.PASHTO -> "۳۰ دقیقې تر ۲ ساعتونو"
                else -> "۳۰ دقیقه تا ۲ ساعت"
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = strings.transferHeaderShort,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (receiptResult != null) receiptResult = null else onBack()
                        },
                        modifier = Modifier.testTag("transfer_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.back
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showHistorySheet = true },
                        modifier = Modifier.testTag("transfer_history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = strings.transferHistoryTitle
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        val activeReceipt = receiptResult
        if (activeReceipt != null) {
            TransferSuccessReceiptView(
                receipt = activeReceipt,
                onNewTransfer = {
                    receiptResult = null
                    receiverName = ""
                    receiverPhone = ""
                    slipReference = ""
                },
                onBackToHome = onBack,
                onOpenDepositSlip = {
                    onOpenDepositSlip(
                        activeReceipt.sendCurrency,
                        activeReceipt.sendAmount.toBigDecimal().stripTrailingZeros().toPlainString(),
                        activeReceipt.referenceCode
                    )
                },
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Live Exchange Rate Strip
                val unitRate = sendCurrency.exchangeRateTo(receiveCurrency)
                val usdToIrt = CurrencyCode.USD.convertTo(1.0, CurrencyCode.IRT)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CurrencyExchange,
                            contentDescription = strings.liveRatesTitle,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${strings.liveRatesTitle}: 1 USD = ${CurrencyCode.IRT.formatAmount(usdToIrt)} | 1 ${sendCurrency.code} = ${receiveCurrency.formatAmount(unitRate)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Origin & Destination Dropdowns
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CountryDropdownField(
                            label = "${strings.originShort} *",
                            selected = originCountry,
                            language = state.prefs.language,
                            tag = "origin_country_dropdown",
                            onSelect = { chosen ->
                                originCountry = chosen
                                sendCurrency = chosen.defaultCurrency
                            }
                        )

                        CountryDropdownField(
                            label = "${strings.destinationShort} *",
                            selected = destinationCountry,
                            language = state.prefs.language,
                            tag = "destination_country_dropdown",
                            onSelect = { chosen ->
                                destinationCountry = chosen
                                receiveCurrency = chosen.defaultCurrency
                                destinationCity = chosen.cities.first()
                                deliveryAgent = SampleCatalog.contactsAndAgents
                                    .firstOrNull { it.isAgent && it.country == chosen }
                                    ?.name ?: "نمایندگی مرکزی بغلان پی"
                            }
                        )

                        // Conditional City & Agent fields for Afghanistan or Turkey
                        AnimatedVisibility(
                            visible = destinationCountry == Country.AFGHANISTAN || destinationCountry == Country.TURKEY
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                HorizontalDivider(color = ext.cardBorder)
                                StringDropdownField(
                                    label = "${strings.destinationCityLabel} *",
                                    selected = destinationCity,
                                    options = destinationCountry.cities,
                                    tag = "destination_city_dropdown",
                                    onSelect = { destinationCity = it }
                                )

                                val countryAgents = remember(destinationCountry) {
                                    SampleCatalog.contactsAndAgents
                                        .filter { it.isAgent && it.country == destinationCountry }
                                        .map { it.name }
                                        .ifEmpty { listOf("نمایندگی مرکزی بغلان پی") }
                                }
                                StringDropdownField(
                                    label = strings.deliveryAgentLabel,
                                    selected = deliveryAgent,
                                    options = countryAgents,
                                    tag = "delivery_agent_dropdown",
                                    onSelect = { deliveryAgent = it }
                                )
                            }
                        }
                    }
                }

                // Sender Card
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = strings.senderInfo,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = senderName,
                            onValueChange = { senderName = it },
                            label = { Text("${strings.fullNameHint} *") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("transfer_sender_input"),
                            shape = RoundedCornerShape(14.dp)
                        )
                        OutlinedTextField(
                            value = senderPhone,
                            onValueChange = { senderPhone = it },
                            label = { Text("${strings.senderPhoneLabel} *") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("transfer_sender_phone_input"),
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                }

                // Receiver Card
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = strings.receiverInfo,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )

                        OutlinedTextField(
                            value = receiverName,
                            onValueChange = { receiverName = it },
                            label = { Text("${strings.receiverName} *") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("transfer_receiver_name_input"),
                            shape = RoundedCornerShape(14.dp)
                        )

                        OutlinedTextField(
                            value = receiverPhone,
                            onValueChange = { receiverPhone = it },
                            label = { Text("${strings.receiverPhone} *") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("transfer_receiver_phone_input"),
                            shape = RoundedCornerShape(14.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { pickerMode = PickerMode.CONTACTS },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .testTag("pick_contacts_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Contacts,
                                    contentDescription = strings.pickFromContacts,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.pickFromContacts, style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(
                                onClick = { pickerMode = PickerMode.AGENTS },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .testTag("pick_agents_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Storefront,
                                    contentDescription = strings.pickFromAgents,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.pickFromAgents, style = MaterialTheme.typography.labelSmall)
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { saveFrequentContact = !saveFrequentContact }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = saveFrequentContact,
                                onCheckedChange = { saveFrequentContact = it },
                                modifier = Modifier.testTag("save_frequent_contact_checkbox")
                            )
                            Text(
                                text = strings.saveFrequentContact,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                // Amount Section + Live Calculation
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${strings.sendAmountLabel} *",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            CurrencyDropdownButton(
                                selected = sendCurrency,
                                language = state.prefs.language,
                                tag = "send_currency_dropdown",
                                onSelect = { sendCurrency = it }
                            )
                        }

                        OutlinedTextField(
                            value = amountInput,
                            onValueChange = { amountInput = it },
                            textStyle = numericPriceStyle(24.sp, FontWeight.Medium).copy(
                                color = if (state.prefs.darkMode) ext.success else EmeraldPrimary
                            ),
                            placeholder = { Text("5,000,000") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                focusedBorderColor = EmeraldPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("transfer_amount_input"),
                            shape = RoundedCornerShape(16.dp),
                            suffix = {
                                Text(
                                    text = sendCurrency.localizedName(state.prefs.language),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        )

                        // Live Fee & Net Receivable Box (Gold fee + Bright Emerald final amount)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = ext.subtleSurface
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${strings.feeLabel} (${String.format(Locale.US, "%.1f", effectiveFeeRate * 100)}%)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = sendCurrency.formatAmount(feeAmount),
                                        style = numericPriceStyle(14.sp, FontWeight.Medium),
                                        color = ext.goldText
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = strings.receivableAmountLabel,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = receiveCurrency.formatAmount(netReceivable),
                                            style = numericPriceStyle(17.sp, FontWeight.SemiBold),
                                            color = ext.success
                                        )
                                        CurrencyDropdownButton(
                                            selected = receiveCurrency,
                                            language = state.prefs.language,
                                            tag = "receive_currency_dropdown",
                                            onSelect = { receiveCurrency = it }
                                        )
                                    }
                                }

                                HorizontalDivider(color = ext.cardBorder)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Schedule,
                                            contentDescription = strings.estimatedArrival,
                                            tint = ext.success,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = strings.estimatedArrival,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = estimatedTimeText,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = ext.success
                                    )
                                }
                            }
                        }
                    }
                }

                // Payment Methods (3 Radio Options)
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = strings.paymentMethodTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )

                        PaymentMethodRadioRow(
                            selected = paymentMethod == PaymentMethod.WALLET,
                            title = strings.payFromWallet,
                            subtitle = "${strings.totalBalance}: ${sendCurrency.formatAmount(availableBalance)}",
                            tag = "payment_wallet_radio",
                            onClick = { paymentMethod = PaymentMethod.WALLET }
                        )
                        PaymentMethodRadioRow(
                            selected = paymentMethod == PaymentMethod.BANK_GATEWAY,
                            title = strings.payWithGateway,
                            subtitle = null,
                            tag = "payment_gateway_radio",
                            onClick = { paymentMethod = PaymentMethod.BANK_GATEWAY }
                        )
                        PaymentMethodRadioRow(
                            selected = paymentMethod == PaymentMethod.DEPOSIT_SLIP,
                            title = strings.payWithSlip,
                            subtitle = null,
                            tag = "payment_slip_radio",
                            onClick = { paymentMethod = PaymentMethod.DEPOSIT_SLIP }
                        )

                        AnimatedVisibility(visible = paymentMethod == PaymentMethod.DEPOSIT_SLIP) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = slipReference,
                                    onValueChange = { slipReference = it },
                                    label = { Text(strings.slipNumberHint) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("deposit_slip_input"),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                OutlinedButton(
                                    onClick = {
                                        onOpenDepositSlip(
                                            sendCurrency,
                                            normalizedAmount,
                                            slipReference
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("transfer_open_deposit_slip_btn"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("آپلود و ثبت تصویر فیش واریزی برای مدیر")
                                }
                            }
                        }
                    }
                }

                // Insufficient Balance Banner
                AnimatedVisibility(visible = isWalletInsufficient) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ext.errorContainerSoft,
                        border = BorderStroke(1.dp, ext.errorSoft.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = strings.insufficientBalanceShort,
                                tint = ext.errorSoft
                            )
                            Text(
                                text = strings.insufficientBalanceShort,
                                style = MaterialTheme.typography.labelLarge,
                                color = ext.errorSoft,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Main Confirm Button
                Button(
                    onClick = {
                        if (!isProcessing && !isWalletInsufficient) {
                            isProcessing = true
                            onConfirmTransfer(
                                senderName,
                                senderPhone,
                                receiverName,
                                receiverPhone,
                                originCountry,
                                destinationCountry,
                                destinationCity,
                                deliveryAgent,
                                sendCurrency,
                                receiveCurrency,
                                amount,
                                paymentMethod,
                                saveFrequentContact
                            ) { result ->
                                isProcessing = false
                                if (result != null) {
                                    receiptResult = result
                                }
                            }
                        }
                    },
                    enabled = !isWalletInsufficient && !isProcessing,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("confirm_transfer_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    if (isProcessing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.5.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = strings.processingLabel,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = strings.confirmTransfer
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = strings.confirmTransfer,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Contacts / Agents Picker Sheet
    val activePicker = pickerMode
    if (activePicker != null) {
        ModalBottomSheet(
            onDismissRequest = { pickerMode = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            val savedAsContacts = state.savedContacts.map {
                ContactOrAgent(
                    id = "saved_${it.id}",
                    name = it.name,
                    phone = it.phone,
                    city = it.city,
                    country = runCatching { Country.valueOf(it.countryName) }.getOrDefault(Country.AFGHANISTAN),
                    isAgent = false
                )
            }
            val listItems = when (activePicker) {
                PickerMode.CONTACTS -> savedAsContacts + SampleCatalog.contactsAndAgents.filter { !it.isAgent }
                PickerMode.AGENTS -> SampleCatalog.contactsAndAgents.filter { it.isAgent }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = if (activePicker == PickerMode.CONTACTS) strings.pickFromContacts else strings.pickFromAgents,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(listItems, key = { it.id }) { entry ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .testTag("picker_item_${entry.id}")
                                .clickable {
                                    receiverName = entry.name
                                    receiverPhone = entry.phone
                                    destinationCountry = entry.country
                                    receiveCurrency = entry.country.defaultCurrency
                                    destinationCity = entry.city
                                    if (entry.isAgent) deliveryAgent = entry.name
                                    pickerMode = null
                                },
                            shape = RoundedCornerShape(16.dp),
                            color = ext.subtleSurface
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (entry.isAgent) ext.goldContainer else MaterialTheme.colorScheme.primaryContainer
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (entry.isAgent) Icons.Default.Storefront else Icons.Default.Contacts,
                                        contentDescription = entry.name,
                                        tint = if (entry.isAgent) ext.onGoldContainer else MaterialTheme.colorScheme.primary
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${entry.country.flag} ${entry.city} • ${entry.phone}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Transfer History Sheet (accessible via Header Icon)
    if (showHistorySheet) {
        val transferTxs = remember(state.transactions) {
            state.transactions.filter { it.type == TransactionType.TRANSFER.name }
        }
        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = strings.transferHistoryTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                if (transferTxs.isEmpty()) {
                    Text(
                        text = strings.emptyTransactions,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(transferTxs, key = { it.id }) { tx ->
                            TransactionRowCard(tx = tx, onClick = { showHistorySheet = false })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CountryDropdownField(
    label: String,
    selected: Country,
    language: com.example.localization.AppLanguage,
    tag: String,
    onSelect: (Country) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val ext = LocalBaghlanColors.current

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
        Box {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .testTag(tag)
                    .clickable { expanded = true },
                shape = RoundedCornerShape(14.dp),
                color = ext.subtleSurface,
                border = BorderStroke(1.dp, ext.cardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${selected.flag} ${selected.shortName(language)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = label
                    )
                }
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                Country.entries.forEach { country ->
                    DropdownMenuItem(
                        text = { Text("${country.flag} ${country.label(language)}") },
                        onClick = {
                            onSelect(country)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun StringDropdownField(
    label: String,
    selected: String,
    options: List<String>,
    tag: String,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val ext = LocalBaghlanColors.current

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold
        )
        Box {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .testTag(tag)
                    .clickable { expanded = true },
                shape = RoundedCornerShape(12.dp),
                color = ext.subtleSurface,
                border = BorderStroke(1.dp, ext.cardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = selected, style = MaterialTheme.typography.bodyMedium)
                    Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = label)
                }
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { item ->
                    DropdownMenuItem(
                        text = { Text(item) },
                        onClick = {
                            onSelect(item)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CurrencyDropdownButton(
    selected: CurrencyCode,
    language: com.example.localization.AppLanguage,
    tag: String,
    onSelect: (CurrencyCode) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val ext = LocalBaghlanColors.current

    Box {
        Surface(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .testTag(tag)
                .clickable { expanded = true },
            shape = RoundedCornerShape(12.dp),
            color = ext.goldContainer
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "${selected.flagEmoji} ${selected.localizedName(language)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = ext.onGoldContainer,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = selected.code,
                    tint = ext.onGoldContainer,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            CurrencyCode.entries.forEach { code ->
                DropdownMenuItem(
                    text = { Text("${code.flagEmoji} ${code.localizedName(language)} (${code.code})") },
                    onClick = {
                        onSelect(code)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun PaymentMethodRadioRow(
    selected: Boolean,
    title: String,
    subtitle: String?,
    tag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .testTag(tag)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Spacer(modifier = Modifier.width(6.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun TransferSuccessReceiptView(
    receipt: TransferReceiptResult,
    onNewTransfer: () -> Unit,
    onBackToHome: () -> Unit,
    onOpenDepositSlip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val ext = LocalBaghlanColors.current
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val dateFormatted = remember(receipt.timestampMillis) {
        SimpleDateFormat("yyyy/MM/dd • HH:mm", Locale.getDefault()).format(Date(receipt.timestampMillis))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(ext.successContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = strings.receiptTitle,
                tint = ext.success,
                modifier = Modifier.size(40.dp)
            )
        }

        Text(
            text = strings.transferSuccessNotice,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = ext.goldContainer
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${strings.refCodeLabel}: ${receipt.referenceCode}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = ext.onGoldContainer
                )
                IconButton(
                    onClick = { clipboard.setText(AnnotatedString(receipt.referenceCode)) },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = strings.copyLink,
                        tint = ext.onGoldContainer,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, ext.cardBorder)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryLine(strings.originShort, "${receipt.origin.flag} ${receipt.origin.shortName(com.example.localization.AppLanguage.PERSIAN)}")
                SummaryLine(strings.destinationShort, "${receipt.destination.flag} ${receipt.destinationCity}")
                SummaryLine(strings.senderInfo, "${receipt.senderName} (${receipt.senderPhone})")
                SummaryLine(strings.receiverInfo, "${receipt.receiverName} (${receipt.receiverPhone})")
                if (receipt.deliveryAgent.isNotBlank()) {
                    SummaryLine(strings.deliveryAgentLabel, receipt.deliveryAgent)
                }
                HorizontalDivider(color = ext.cardBorder)
                SummaryLine(strings.sendAmountLabel, receipt.sendCurrency.formatAmount(receipt.sendAmount))
                SummaryLine(strings.feeLabel, receipt.sendCurrency.formatAmount(receipt.feeAmount))
                SummaryLine(strings.receivableAmountLabel, receipt.receiveCurrency.formatAmount(receipt.netReceivableAmount))
                SummaryLine("تاریخ", dateFormatted)
            }
        }

        if (receipt.paymentMethod == PaymentMethod.DEPOSIT_SLIP) {
            Button(
                onClick = onOpenDepositSlip,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("receipt_submit_slip_btn"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("ثبت و ارسال عکس فیش واریزی برای این حواله", fontWeight = FontWeight.Bold)
            }
        }

        OutlinedButton(
            onClick = {
                val shareText = "${strings.receiptTitle}\n${strings.refCodeLabel}: ${receipt.referenceCode}\n${receipt.receiverName}: ${receipt.receiveCurrency.formatAmount(receipt.netReceivableAmount)}"
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                context.startActivity(Intent.createChooser(intent, strings.shareLink))
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(imageVector = Icons.Default.Share, contentDescription = strings.shareLink)
            Spacer(modifier = Modifier.width(8.dp))
            Text(strings.shareLink)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onNewTransfer,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("receipt_new_transfer_btn"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(strings.newTransfer, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onBackToHome,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("receipt_back_home_btn"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(strings.backToHome, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SummaryLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.42f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(0.58f)
        )
    }
}
