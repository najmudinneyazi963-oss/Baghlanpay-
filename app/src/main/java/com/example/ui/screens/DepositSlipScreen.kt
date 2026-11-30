package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.data.DepositSlipEntity
import com.example.localization.AppLanguage
import com.example.model.CompanyBankAccount
import com.example.model.CurrencyCode
import com.example.model.DepositSlipPurpose
import com.example.model.DepositSlipStatus
import com.example.model.SampleCatalog
import com.example.model.normalizeNumericInput
import com.example.ui.components.CurrencyChipsRow
import com.example.ui.components.SlipImageImportResult
import com.example.ui.components.createCameraSlipTempFile
import com.example.ui.components.formatFileSizeLabel
import com.example.ui.components.importSlipImageFromUri
import com.example.ui.components.loadSampledSlipBitmap
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.LocalBaghlanColors
import com.example.viewmodel.BaghlanUiState
import java.io.File
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class AttachedSlipPhoto(
    val localPath: String,
    val sizeBytes: Long
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DepositSlipScreen(
    state: BaghlanUiState,
    initialCurrency: CurrencyCode,
    initialPurpose: DepositSlipPurpose,
    initialOrderCode: String,
    initialAmountRaw: String,
    startInHistory: Boolean,
    onBack: () -> Unit,
    onSubmitSlip: (
        currency: CurrencyCode,
        destinationAccount: CompanyBankAccount,
        amountDecimal: BigDecimal,
        purpose: DepositSlipPurpose,
        orderOrRemittanceCode: String,
        imagePaths: List<String>,
        description: String,
        onSubmitted: (DepositSlipEntity) -> Unit
    ) -> Unit
) {
    BackHandler(onBack = onBack)

    val ext = LocalBaghlanColors.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var showHistoryTab by remember(startInHistory) { mutableStateOf(startInHistory) }
    var submittedSlip by remember { mutableStateOf<DepositSlipEntity?>(null) }

    // Form state
    var selectedCurrency by remember(initialCurrency) { mutableStateOf(initialCurrency) }
    val activeAccounts = remember(selectedCurrency) {
        SampleCatalog.accountsForCurrency(selectedCurrency)
    }
    var selectedAccount by remember(selectedCurrency) {
        mutableStateOf(activeAccounts.firstOrNull())
    }
    var accountMenuExpanded by remember { mutableStateOf(false) }

    var rawAmount by remember(initialAmountRaw) {
        mutableStateOf(normalizeNumericInput(initialAmountRaw))
    }
    var purpose by remember(initialPurpose) { mutableStateOf(initialPurpose) }
    var orderCode by remember(initialOrderCode) { mutableStateOf(initialOrderCode) }
    var description by remember { mutableStateOf("") }
    val attachedPhotos = remember { mutableStateListOf<AttachedSlipPhoto>() }
    var validationError by remember { mutableStateOf<String?>(null) }
    var previewPhotoPath by remember { mutableStateOf<String?>(null) }
    var copiedFeedback by remember { mutableStateOf(false) }

    LaunchedEffect(selectedCurrency) {
        val list = SampleCatalog.accountsForCurrency(selectedCurrency)
        if (selectedAccount == null || selectedAccount?.currency != selectedCurrency) {
            selectedAccount = list.firstOrNull()
        }
    }

    // Camera capture helper state
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    fun handleImportedUri(uri: Uri) {
        if (attachedPhotos.size >= 3) {
            validationError = "حداکثر ۳ عکس قابل پیوست است"
            return
        }
        when (val res = importSlipImageFromUri(context, uri)) {
            is SlipImageImportResult.Success -> {
                attachedPhotos.add(AttachedSlipPhoto(res.localPath, res.sizeBytes))
                validationError = null
            }
            is SlipImageImportResult.Error -> {
                validationError = res.messageFa
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 3)
    ) { uris ->
        uris.forEach { uri ->
            if (attachedPhotos.size < 3) {
                handleImportedUri(uri)
            }
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val file = pendingCameraFile
        val uri = pendingCameraUri
        if (success && uri != null) {
            handleImportedUri(uri)
        } else {
            file?.delete()
        }
        pendingCameraFile = null
        pendingCameraUri = null
    }

    fun launchCameraCapture() {
        if (attachedPhotos.size >= 3) {
            validationError = "حداکثر ۳ عکس قابل پیوست است"
            return
        }
        val tempFile = createCameraSlipTempFile(context)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            tempFile
        )
        pendingCameraFile = tempFile
        pendingCameraUri = uri
        takePictureLauncher.launch(uri)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCameraCapture()
        } else {
            validationError = "برای عکس گرفتن از فیش، دسترسی دوربین لازم است"
        }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = if (showHistoryTab) "تاریخچه فیش‌های واریزی" else "ثبت فیش واریزی",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("deposit_slip_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "بازگشت"
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                submittedSlip = null
                                showHistoryTab = !showHistoryTab
                            },
                            modifier = Modifier.testTag("deposit_slip_toggle_history_btn")
                        ) {
                            Icon(
                                imageVector = if (showHistoryTab) Icons.Default.ReceiptLong else Icons.Default.History,
                                contentDescription = "تاریخچه فیش‌ها"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )

                TabRow(
                    selectedTabIndex = if (showHistoryTab) 1 else 0,
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Tab(
                        selected = !showHistoryTab,
                        onClick = { showHistoryTab = false },
                        text = { Text("ثبت فیش جدید", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("tab_submit_slip")
                    )
                    Tab(
                        selected = showHistoryTab,
                        onClick = {
                            submittedSlip = null
                            showHistoryTab = true
                        },
                        text = { Text("تاریخچه فیش‌ها (${state.depositSlips.size})", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("tab_slip_history")
                    )
                }
            }
        }
    ) { innerPadding ->
        if (showHistoryTab) {
            DepositSlipHistoryView(
                slips = state.depositSlips,
                onPreviewPhoto = { previewPhotoPath = it },
                onStartNewSlip = { showHistoryTab = false },
                modifier = Modifier.padding(innerPadding)
            )
        } else if (submittedSlip != null) {
            DepositSlipSuccessView(
                slip = submittedSlip!!,
                onViewHistory = {
                    submittedSlip = null
                    showHistoryTab = true
                },
                onSubmitAnother = {
                    submittedSlip = null
                    rawAmount = ""
                    orderCode = ""
                    description = ""
                    attachedPhotos.clear()
                    validationError = null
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
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Separate Currency Selector ("برای هر ارز جدا باشه")
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "ارز واریزی (حساب و بررسی جداگانه برای هر ارز)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        CurrencyChipsRow(
                            selected = selectedCurrency,
                            onSelect = { selectedCurrency = it }
                        )
                    }
                }

                // Destination Account Dropdown (Company active accounts per currency)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "حساب مقصد (${selectedCurrency.localizedName(AppLanguage.PERSIAN)})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .testTag("destination_account_dropdown")
                                    .clickable { accountMenuExpanded = true },
                                shape = RoundedCornerShape(14.dp),
                                color = ext.subtleSurface,
                                border = BorderStroke(1.dp, ext.cardBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AccountBalance,
                                            contentDescription = "حساب مقصد",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = selectedAccount?.dropdownLabel ?: "انتخاب حساب مقصد",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = "باز کردن لیست حساب‌ها"
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = accountMenuExpanded,
                                onDismissRequest = { accountMenuExpanded = false }
                            ) {
                                activeAccounts.forEach { acc ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(acc.dropdownLabel, fontWeight = FontWeight.Bold)
                                                Text(
                                                    text = acc.holderName,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        },
                                        onClick = {
                                            selectedAccount = acc
                                            accountMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        selectedAccount?.let { acc ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "به نام: ${acc.holderName}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = acc.fullAccountOrIban,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(acc.fullAccountOrIban))
                                            copiedFeedback = true
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "کپی شماره حساب",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                        if (copiedFeedback) {
                            Text(
                                text = "شماره حساب / شبا کپی شد",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.success
                            )
                        }
                        Text(
                            text = "لیست حساب‌های فعال شرکت برای ارز ${selectedCurrency.code}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Deposit Amount with Thousand Separators
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val currencyName = selectedCurrency.localizedName(AppLanguage.PERSIAN)
                        Text(
                            text = "مبلغ واریزی ($currencyName)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = rawAmount,
                            onValueChange = { input ->
                                val normalized = normalizeNumericInput(input)
                                val dotCount = normalized.count { it == '.' }
                                if (dotCount <= 1) {
                                    rawAmount = normalized
                                    validationError = null
                                }
                            },
                            placeholder = { Text("۵٬۰۰۰٬۰۰۰") },
                            suffix = { Text(selectedCurrency.symbol, fontWeight = FontWeight.Bold) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            visualTransformation = ThousandSeparatorVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("slip_amount_input"),
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                }

                // Deposit Purpose (4 radio options) + conditional order/remittance code
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "نوع واریزی",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        DepositSlipPurpose.entries.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .testTag("slip_purpose_${item.name}")
                                    .clickable { purpose = item }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = purpose == item,
                                    onClick = { purpose = item }
                                )
                                Text(
                                    text = item.titleFa,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (purpose == item) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }

                        AnimatedVisibility(visible = purpose.supportsOrderCode || orderCode.isNotBlank()) {
                            OutlinedTextField(
                                value = orderCode,
                                onValueChange = { orderCode = it },
                                label = { Text("کد سفارش / کد حواله (در صورت ارتباط با سفارش)") },
                                placeholder = { Text("مثال: TRF-849201") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp)
                                    .testTag("slip_order_code_input"),
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
                    }
                }

                // Photo Upload Card (1..3 photos, JPG/PNG, max 5 MB) + Preview
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "عکس فیش واریزی",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${attachedPhotos.size} از ۳ عکس",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Upload Drop Zone
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(ext.subtleSurface)
                                .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "+ افزودن عکس فیش",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "حداقل ۱ و حداکثر ۳ عکس • فرمت JPG/PNG • حداکثر ۵ مگابایت",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        enabled = attachedPhotos.size < 3,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("slip_pick_gallery_btn"),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PhotoLibrary,
                                            contentDescription = "گالری",
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("گالری", style = MaterialTheme.typography.labelMedium)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val granted = ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.CAMERA
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (granted) {
                                                launchCameraCapture()
                                            } else {
                                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                            }
                                        },
                                        enabled = attachedPhotos.size < 3,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("slip_take_camera_btn"),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AddAPhoto,
                                            contentDescription = "دوربین",
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("دوربین", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }

                        // Pre-submit Photo Previews
                        if (attachedPhotos.isNotEmpty()) {
                            Text(
                                text = "پیش‌نمایش تصاویر پیوست‌شده (برای بزرگنمایی لمس کنید):",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                attachedPhotos.forEachIndexed { idx, item ->
                                    val bitmap = remember(item.localPath) {
                                        loadSampledSlipBitmap(item.localPath, 400)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(96.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .border(1.dp, ext.cardBorder, RoundedCornerShape(14.dp))
                                            .clickable { previewPhotoPath = item.localPath }
                                    ) {
                                        if (bitmap != null) {
                                            Image(
                                                bitmap = bitmap,
                                                contentDescription = "پیش‌نمایش فیش ${idx + 1}",
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        }
                                        Surface(
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(4.dp),
                                            shape = RoundedCornerShape(6.dp),
                                            color = Color.Black.copy(alpha = 0.65f)
                                        ) {
                                            Text(
                                                text = formatFileSizeLabel(item.sizeBytes),
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White
                                            )
                                        }
                                        IconButton(
                                            onClick = { attachedPhotos.removeAt(idx) },
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(4.dp)
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(Color.Black.copy(alpha = 0.65f))
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "حذف عکس",
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Optional Description
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "توضیحات (اختیاری)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            placeholder = { Text("مثال: واریز بابت حواله کد پیگیری ۱۲۳۴۵۶") },
                            minLines = 3,
                            maxLines = 5,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("slip_description_input"),
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                }

                // Validation Error Banner
                AnimatedVisibility(visible = validationError != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ext.errorContainerSoft,
                        border = BorderStroke(1.dp, ext.errorSoft.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = ext.errorSoft)
                            Text(
                                text = validationError.orEmpty(),
                                style = MaterialTheme.typography.labelLarge,
                                color = ext.errorSoft,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Submit Button
                Button(
                    onClick = {
                        val acc = selectedAccount
                        val amt = rawAmount.toBigDecimalOrNull()
                        when {
                            acc == null -> validationError = "لطفاً حساب مقصد را انتخاب کنید"
                            amt == null || amt <= BigDecimal.ZERO -> validationError = "لطفاً مبلغ معتبر وارد کنید"
                            attachedPhotos.isEmpty() -> validationError = "حداقل ۱ عکس از فیش واریزی الزامی است"
                            else -> {
                                validationError = null
                                onSubmitSlip(
                                    selectedCurrency,
                                    acc,
                                    amt,
                                    purpose,
                                    orderCode,
                                    attachedPhotos.map { it.localPath },
                                    description
                                ) { created ->
                                    submittedSlip = created
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("submit_deposit_slip_btn"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text(
                        text = "ثبت فیش و ارسال",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Full-screen photo preview dialog
    previewPhotoPath?.let { path ->
        val fullBitmap = remember(path) { loadSampledSlipBitmap(path, 1400) }
        Dialog(onDismissRequest = { previewPhotoPath = null }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("پیش‌نمایش تصویر فیش", fontWeight = FontWeight.Bold)
                        IconButton(onClick = { previewPhotoPath = null }) {
                            Icon(Icons.Default.Close, contentDescription = "بستن")
                        }
                    }
                    if (fullBitmap != null) {
                        Image(
                            bitmap = fullBitmap,
                            contentDescription = "تصویر فیش واریزی",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(380.dp)
                                .clip(RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        Text("امکان نمایش تصویر وجود ندارد", modifier = Modifier.padding(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun DepositSlipSuccessView(
    slip: DepositSlipEntity,
    onViewHistory: () -> Unit,
    onSubmitAnother: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalBaghlanColors.current
    val clipboard = LocalClipboardManager.current
    val currency = CurrencyCode.fromCode(slip.currencyCode)
    val purposeEnum = DepositSlipPurpose.entries.firstOrNull { it.name == slip.purpose }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(CircleShape)
                .background(ext.successContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "ثبت موفق",
                tint = ext.success,
                modifier = Modifier.size(44.dp)
            )
        }

        Text(
            text = "فیش واریزی با موفقیت ثبت شد",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "فیش شما به پنل مدیر ارسال شد و هم‌اکنون در وضعیت «در انتظار بررسی» قرار دارد.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = ext.goldContainer
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "کد پیگیری فیش: ${slip.trackingCode}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = ext.onGoldContainer
                )
                IconButton(
                    onClick = { clipboard.setText(AnnotatedString(slip.trackingCode)) },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "کپی کد پیگیری",
                        tint = ext.onGoldContainer,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, ext.cardBorder)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SlipSummaryRow("وضعیت فعلی", DepositSlipStatus.PENDING.titleFa)
                SlipSummaryRow("ارز واریزی", "${currency.flagEmoji} ${currency.localizedName(AppLanguage.PERSIAN)}")
                SlipSummaryRow("مبلغ", currency.formatAmount(slip.amount))
                SlipSummaryRow("حساب مقصد", slip.destinationAccountLabel)
                SlipSummaryRow("نوع واریزی", purposeEnum?.titleFa ?: slip.purpose)
                if (slip.orderOrRemittanceCode.isNotBlank()) {
                    SlipSummaryRow("کد سفارش / حواله", slip.orderOrRemittanceCode)
                }
                SlipSummaryRow("تعداد تصاویر پیوست", "${slip.imagePaths.size} عکس")
            }
        }

        Button(
            onClick = onViewHistory,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("مشاهده تاریخچه فیش‌ها", fontWeight = FontWeight.Bold)
        }

        OutlinedButton(
            onClick = onSubmitAnother,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("ثبت فیش جدید")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DepositSlipHistoryView(
    slips: List<DepositSlipEntity>,
    onPreviewPhoto: (String) -> Unit,
    onStartNewSlip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalBaghlanColors.current
    var currencyFilter by remember { mutableStateOf<CurrencyCode?>(null) }
    var statusFilter by remember { mutableStateOf<DepositSlipStatus?>(null) }
    var detailSlip by remember { mutableStateOf<DepositSlipEntity?>(null) }
    val dateFmt = remember { SimpleDateFormat("yyyy/MM/dd • HH:mm", Locale.getDefault()) }

    val filtered = remember(slips, currencyFilter, statusFilter) {
        slips.filter { s ->
            val cOk = currencyFilter == null || s.currencyCode == currencyFilter!!.code
            val stOk = statusFilter == null || s.status == statusFilter!!.name
            cOk && stOk
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = currencyFilter == null,
                        onClick = { currencyFilter = null },
                        label = { Text("همه ارزها") }
                    )
                    CurrencyCode.entries.forEach { cur ->
                        FilterChip(
                            selected = currencyFilter == cur,
                            onClick = { currencyFilter = cur },
                            label = { Text("${cur.flagEmoji} ${cur.code}") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = statusFilter == null,
                        onClick = { statusFilter = null },
                        label = { Text("همه وضعیت‌ها") }
                    )
                    DepositSlipStatus.entries.forEach { st ->
                        FilterChip(
                            selected = statusFilter == st,
                            onClick = { statusFilter = st },
                            label = { Text(st.titleFa) }
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("فیش واریزی با این فیلتر ثبت نشده است", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Button(onClick = onStartNewSlip) {
                            Text("ثبت فیش جدید")
                        }
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { slip ->
                val cur = CurrencyCode.fromCode(slip.currencyCode)
                val st = DepositSlipStatus.entries.firstOrNull { it.name == slip.status } ?: DepositSlipStatus.PENDING
                val pur = DepositSlipPurpose.entries.firstOrNull { it.name == slip.purpose }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { detailSlip = slip },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${slip.trackingCode} • ${pur?.titleFa ?: slip.purpose}",
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${slip.destinationAccountLabel} • ${dateFmt.format(Date(slip.createdAt))}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = when (st) {
                                    DepositSlipStatus.PENDING -> ext.warningContainer
                                    DepositSlipStatus.APPROVED -> ext.successContainer
                                    DepositSlipStatus.REJECTED -> ext.errorContainerSoft
                                }
                            ) {
                                Text(
                                    text = st.titleFa,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = when (st) {
                                        DepositSlipStatus.PENDING -> MaterialTheme.colorScheme.onSurface
                                        DepositSlipStatus.APPROVED -> ext.success
                                        DepositSlipStatus.REJECTED -> ext.errorSoft
                                    }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${cur.flagEmoji} ${cur.formatAmount(slip.amount)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${slip.imagePaths.size} عکس پیوست",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (slip.adminNote.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ext.subtleSurface
                            ) {
                                Text(
                                    text = "پاسخ مدیر: ${slip.adminNote}",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    detailSlip?.let { slip ->
        val cur = CurrencyCode.fromCode(slip.currencyCode)
        val st = DepositSlipStatus.entries.firstOrNull { it.name == slip.status } ?: DepositSlipStatus.PENDING
        ModalBottomSheet(onDismissRequest = { detailSlip = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("جزئیات فیش ${slip.trackingCode}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                SlipSummaryRow("وضعیت", st.titleFa)
                SlipSummaryRow("مبلغ", "${cur.flagEmoji} ${cur.formatAmount(slip.amount)}")
                SlipSummaryRow("حساب مقصد", slip.destinationAccountLabel)
                if (slip.orderOrRemittanceCode.isNotBlank()) {
                    SlipSummaryRow("کد سفارش / حواله", slip.orderOrRemittanceCode)
                }
                if (slip.description.isNotBlank()) {
                    SlipSummaryRow("توضیحات", slip.description)
                }
                if (slip.adminNote.isNotBlank()) {
                    SlipSummaryRow("پاسخ مدیر", slip.adminNote)
                }
                if (slip.imagePaths.isNotEmpty()) {
                    HorizontalDivider(color = ext.cardBorder)
                    Text("تصاویر پیوست‌شده:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        slip.imagePaths.forEachIndexed { idx, path ->
                            val bmp = remember(path) { loadSampledSlipBitmap(path, 400) }
                            Box(
                                modifier = Modifier
                                    .size(84.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, ext.cardBorder, RoundedCornerShape(12.dp))
                                    .clickable { onPreviewPhoto(path) }
                            ) {
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp,
                                        contentDescription = "عکس فیش ${idx + 1}",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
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

@Composable
private fun SlipSummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

/**
 * Formats integer portion with grouping commas (e.g. 5000000 -> 5,000,000)
 * while maintaining accurate cursor offset mapping.
 */
class ThousandSeparatorVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        if (raw.isEmpty()) return TransformedText(text, OffsetMapping.Identity)

        val dotIndex = raw.indexOf('.')
        val intPart = if (dotIndex >= 0) raw.substring(0, dotIndex) else raw
        val fracPart = if (dotIndex >= 0) raw.substring(dotIndex) else ""

        if (intPart.isEmpty()) return TransformedText(text, OffsetMapping.Identity)

        val sb = StringBuilder()
        val origToTrans = IntArray(raw.length + 1)
        val transToOrig = mutableListOf<Int>()

        var countFromEnd = intPart.length
        for (i in intPart.indices) {
            origToTrans[i] = sb.length
            sb.append(intPart[i])
            transToOrig.add(i)
            countFromEnd--
            if (countFromEnd > 0 && countFromEnd % 3 == 0) {
                sb.append(',')
                transToOrig.add(i + 1)
            }
        }
        for (i in intPart.length until raw.length) {
            origToTrans[i] = sb.length
            sb.append(raw[i])
            transToOrig.add(i)
        }
        origToTrans[raw.length] = sb.length
        transToOrig.add(raw.length)

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                return origToTrans[offset.coerceIn(0, raw.length)]
            }

            override fun transformedToOriginal(offset: Int): Int {
                val safe = offset.coerceIn(0, transToOrig.lastIndex)
                return transToOrig[safe]
            }
        }
        return TransformedText(AnnotatedString(sb.toString()), offsetMapping)
    }
}
