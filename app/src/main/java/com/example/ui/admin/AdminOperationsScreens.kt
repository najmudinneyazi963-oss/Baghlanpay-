package com.example.ui.admin

import android.content.Intent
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.DepositSlipEntity
import com.example.localization.AppLanguage
import com.example.localization.LocalAppStrings
import com.example.model.AdminExchangeRate
import com.example.model.AdminProductRecord
import com.example.model.AdminTransactionRecord
import com.example.model.AdminTxStatus
import com.example.model.AutoOrderStatus
import com.example.model.CurrencyCode
import com.example.model.DepositSlipPurpose
import com.example.model.DepositSlipStatus
import com.example.model.DigitalServiceCategory
import com.example.model.SupplierApiMode
import com.example.ui.components.loadSampledSlipBitmap
import com.example.ui.theme.LocalBaghlanColors
import com.example.viewmodel.AdminUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminTransactionsSection(
    state: AdminUiState,
    onUpdateStatus: (txId: String, status: AdminTxStatus, note: String) -> Unit,
    onBuildCsv: () -> String,
    modifier: Modifier = Modifier
) {
    val ext = LocalBaghlanColors.current
    val context = LocalContext.current
    var statusFilter by remember { mutableStateOf<AdminTxStatus?>(null) }
    var currencyFilter by remember { mutableStateOf<CurrencyCode?>(null) }
    var detailTx by remember { mutableStateOf<AdminTransactionRecord?>(null) }

    val filtered = remember(state.transactions, state.searchQuery, statusFilter, currencyFilter) {
        state.transactions.filter { tx ->
            val q = state.searchQuery.isBlank() ||
                tx.refCode.contains(state.searchQuery, true) ||
                tx.userName.contains(state.searchQuery, true) ||
                tx.typeLabel.contains(state.searchQuery, true)
            val s = statusFilter == null || tx.status == statusFilter
            val c = currencyFilter == null || tx.currency == currencyFilter
            q && s && c
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "تراکنش‌ها و حواله‌ها",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                OutlinedButton(
                    onClick = {
                        val csv = onBuildCsv()
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/csv"
                            putExtra(Intent.EXTRA_SUBJECT, "BaghlanPay_Transactions.csv")
                            putExtra(Intent.EXTRA_TEXT, csv)
                        }
                        context.startActivity(Intent.createChooser(intent, "دانلود / خروجی اکسل (CSV)"))
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Download, contentDescription = "دانلود اکسل", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("دانلود اکسل", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // Advanced Filters (Status & Currency)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                    AdminTxStatus.entries.forEach { st ->
                        FilterChip(
                            selected = statusFilter == st,
                            onClick = { statusFilter = st },
                            label = { Text(st.titleFa) }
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
                        selected = currencyFilter == null,
                        onClick = { currencyFilter = null },
                        label = { Text("همه ارزها") }
                    )
                    CurrencyCode.entries.forEach { code ->
                        FilterChip(
                            selected = currencyFilter == code,
                            onClick = { currencyFilter = code },
                            label = { Text("${code.flagEmoji} ${code.code}") }
                        )
                    }
                }
            }
        }

        items(filtered, key = { it.id }) { tx ->
            Card(
                modifier = Modifier.fillMaxWidth(),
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
                            Text("${tx.refCode} • ${tx.userName}", fontWeight = FontWeight.Bold)
                            Text(
                                text = "${tx.typeLabel} • ${tx.dateLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = tx.currency.formatAmount(tx.amount),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            AdminTxStatusPill(status = tx.status)
                        }
                    }

                    Text(
                        text = tx.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        OutlinedButton(
                            onClick = { detailTx = tx },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.ReceiptLong, contentDescription = "جزئیات و تغییر وضعیت", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("جزئیات و تغییر وضعیت", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }

    detailTx?.let { tx ->
        val latest = state.transactions.firstOrNull { it.id == tx.id } ?: tx
        var selectedStatus by remember { mutableStateOf(latest.status) }
        var noteText by remember { mutableStateOf(latest.note) }

        ModalBottomSheet(onDismissRequest = { detailTx = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("جزئیات تراکنش ${latest.refCode}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("${latest.userName} • ${latest.typeLabel} • ${latest.currency.formatAmount(latest.amount)}")

                Text("تغییر وضعیت دستی:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AdminTxStatus.entries.forEach { st ->
                        FilterChip(
                            selected = selectedStatus == st,
                            onClick = { selectedStatus = st },
                            label = { Text(st.titleFa) }
                        )
                    }
                }

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("ثبت توضیحات ادمین") },
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        onUpdateStatus(latest.id, selectedStatus, noteText)
                        detailTx = null
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("ثبت تغییرات و لاگ") }

                HorizontalDivider(color = ext.cardBorder)
                Text("لاگ کامل تراکنش:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                latest.logs.forEach { log ->
                    Text("• [${log.time}] ${log.actor}: ${log.note}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminWalletsSection(
    state: AdminUiState,
    onAdjustReserve: (CurrencyCode, Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalBaghlanColors.current
    var adjustCurrency by remember { mutableStateOf<CurrencyCode?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "کیف پول و موجودی‌های خزانه",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        items(CurrencyCode.entries) { currency ->
            val reserve = state.platformReserves[currency] ?: 0.0
            val usdEquiv = currency.convertTo(reserve, CurrencyCode.USD)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, ext.cardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${currency.flagEmoji} ${currency.localizedName(AppLanguage.PERSIAN)} (${currency.code})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = currency.formatAmount(reserve),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        if (currency != CurrencyCode.USD) {
                            Text(
                                text = "معادل ${CurrencyCode.USD.formatAmount(usdEquiv)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    OutlinedButton(onClick = { adjustCurrency = currency }) {
                        Text("شارژ / تعدیل")
                    }
                }
            }
        }
    }

    adjustCurrency?.let { cur ->
        var amountStr by remember { mutableStateOf("10000") }
        ModalBottomSheet(onDismissRequest = { adjustCurrency = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("تعدیل خزانه ${cur.localizedName(AppLanguage.PERSIAN)}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("مبلغ (${cur.code})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            onAdjustReserve(cur, amountStr.toDoubleOrNull() ?: 0.0)
                            adjustCurrency = null
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("+ واریز به خزانه") }
                    OutlinedButton(
                        onClick = {
                            onAdjustReserve(cur, -(amountStr.toDoubleOrNull() ?: 0.0))
                            adjustCurrency = null
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("- کسر از خزانه") }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminProductsSection(
    state: AdminUiState,
    onUpsertProduct: (
        id: String?,
        name: String,
        category: DigitalServiceCategory,
        operatorName: String,
        priceUsd: Double,
        stockCount: Int,
        autoStock: Boolean,
        active: Boolean
    ) -> Unit,
    onToggleActive: (String) -> Unit,
    onSetSupplierApiMode: (SupplierApiMode) -> Unit = {},
    onRetryQueuedOrders: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val ext = LocalBaghlanColors.current
    var catFilter by remember { mutableStateOf(DigitalServiceCategory.ALL) }
    var editingProduct by remember { mutableStateOf<AdminProductRecord?>(null) }
    var showCreateSheet by remember { mutableStateOf(false) }

    val filtered = remember(state.products, catFilter, state.searchQuery) {
        state.products.filter { p ->
            val catOk = catFilter == DigitalServiceCategory.ALL || p.category == catFilter
            val qOk = state.searchQuery.isBlank() || p.name.contains(state.searchQuery, true) || p.operatorName.contains(state.searchQuery, true)
            catOk && qOk
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "مدیریت خدمات دیجیتال",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Button(
                    onClick = { showCreateSheet = true },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "افزودن محصول", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("محصول جدید", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // Supplier API Health & Auto-Order Queue Card
        item {
            val activatedCount = state.autoOrders.count { it.status == AutoOrderStatus.ACTIVATED.name }
            val queuedCount = state.queuedAutoOrdersCount
            Card(
                modifier = Modifier.fillMaxWidth(),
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "وضعیت API تأمین‌کنندگان و صف خودکار",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "فعال‌شده: $activatedCount • در صف انتظار: $queuedCount",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (queuedCount > 0) {
                            OutlinedButton(
                                onClick = onRetryQueuedOrders,
                                modifier = Modifier.testTag("admin_retry_queued_orders_btn"),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("پردازش صف", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SupplierApiMode.entries.forEach { mode ->
                            val selected = state.supplierApiMode == mode
                            FilterChip(
                                selected = selected,
                                onClick = { onSetSupplierApiMode(mode) },
                                modifier = Modifier.testTag("admin_supplier_mode_${mode.name}"),
                                label = { Text(mode.titleFa) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = when (mode) {
                                        SupplierApiMode.ONLINE -> ext.success
                                        SupplierApiMode.RETRY_THEN_SUCCESS -> Color(0xFFD97706)
                                        SupplierApiMode.OFFLINE -> ext.errorSoft
                                    },
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DigitalServiceCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = catFilter == cat,
                        onClick = { catFilter = cat },
                        label = { Text(cat.label(strings)) }
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { prod ->
            val afnPrice = CurrencyCode.USD.convertTo(prod.priceUsd, CurrencyCode.AFN)
            val irtPrice = CurrencyCode.USD.convertTo(prod.priceUsd, CurrencyCode.IRT)
            Card(
                modifier = Modifier.fillMaxWidth(),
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
                            Text(prod.name, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${prod.operatorName} • فروش: ${prod.salesCount} عدد",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = prod.active,
                            onCheckedChange = { onToggleActive(prod.id) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${CurrencyCode.USD.formatAmount(prod.priceUsd)} | ${CurrencyCode.AFN.formatAmount(afnPrice)} | ${CurrencyCode.IRT.formatAmount(irtPrice)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "موجودی: ${if (prod.autoStock) "خودکار (API)" else "${prod.stockCount} عدد"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(onClick = { editingProduct = prod }, shape = RoundedCornerShape(10.dp)) {
                            Icon(Icons.Default.Edit, contentDescription = "ویرایش", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("ویرایش", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }

    if (showCreateSheet || editingProduct != null) {
        val base = editingProduct
        var name by remember { mutableStateOf(base?.name ?: "") }
        var op by remember { mutableStateOf(base?.operatorName ?: "روشن (Roshan)") }
        var priceStr by remember { mutableStateOf((base?.priceUsd ?: 5.0).toString()) }
        var stockStr by remember { mutableStateOf((base?.stockCount ?: 100).toString()) }
        var autoStock by remember { mutableStateOf(base?.autoStock ?: true) }
        var category by remember { mutableStateOf(base?.category ?: DigitalServiceCategory.AF_INTERNET) }

        ModalBottomSheet(
            onDismissRequest = {
                showCreateSheet = false
                editingProduct = null
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (base == null) "افزودن محصول جدید" else "ویرایش محصول",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("نام محصول") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = op,
                    onValueChange = { op = it },
                    label = { Text("اپراتور / سرویس") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceStr,
                        onValueChange = { priceStr = it },
                        label = { Text("قیمت پایه (دلار)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = stockStr,
                        onValueChange = { stockStr = it },
                        label = { Text("موجودی") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("تأمین موجودی خودکار (API)")
                    Switch(checked = autoStock, onCheckedChange = { autoStock = it })
                }
                Button(
                    onClick = {
                        onUpsertProduct(
                            base?.id,
                            name,
                            category,
                            op,
                            priceStr.toDoubleOrNull() ?: 5.0,
                            stockStr.toIntOrNull() ?: 50,
                            autoStock,
                            base?.active ?: true
                        )
                        showCreateSheet = false
                        editingProduct = null
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("ذخیره محصول") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminExchangeRatesSection(
    state: AdminUiState,
    onUpdateRate: (CurrencyCode, Double, Double, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalBaghlanColors.current
    var editingRate by remember { mutableStateOf<AdminExchangeRate?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "نرخ ارز و مارجین سود",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        items(state.exchangeRates, key = { it.currency.code }) { rate ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, ext.cardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${rate.currency.flagEmoji} USD / ${rate.currency.code}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "نرخ: ${rate.currency.formatAmount(rate.ratePerUsd)} • مارجین: ${rate.marginPercent}٪",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${if (rate.apiAutoSync) "متصل به API لحظه‌ای" else "تنظیم دستی"} • ${rate.lastUpdated}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { editingRate = rate }) {
                        Icon(Icons.Default.Edit, contentDescription = "تنظیم نرخ")
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Default.History, contentDescription = "تاریخچه نرخ", tint = MaterialTheme.colorScheme.primary)
                Text("تاریخچه تغییرات نرخ", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }

        items(state.rateHistory, key = { it.id }) { hist ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.cardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("${hist.pair}: ${hist.oldRate} ← ${hist.newRate}", fontWeight = FontWeight.SemiBold)
                        Text("${hist.actor} • ${hist.timeLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    editingRate?.let { rate ->
        var rateText by remember { mutableStateOf(rate.ratePerUsd.toString()) }
        var marginText by remember { mutableStateOf(rate.marginPercent.toString()) }
        var autoSync by remember { mutableStateOf(rate.apiAutoSync) }

        ModalBottomSheet(onDismissRequest = { editingRate = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("تنظیم نرخ ${rate.currency.code}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = rateText,
                    onValueChange = { rateText = it },
                    label = { Text("نرخ هر ۱ دلار") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = marginText,
                    onValueChange = { marginText = it },
                    label = { Text("حاشیه سود / مارجین (٪)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Sync, contentDescription = "API", modifier = Modifier.size(18.dp))
                        Text("اتصال خودکار به API نرخ لحظه‌ای")
                    }
                    Switch(checked = autoSync, onCheckedChange = { autoSync = it })
                }
                Button(
                    onClick = {
                        onUpdateRate(
                            rate.currency,
                            rateText.toDoubleOrNull() ?: rate.ratePerUsd,
                            marginText.toDoubleOrNull() ?: rate.marginPercent,
                            autoSync
                        )
                        editingRate = null
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("ذخیره نرخ ارز") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDepositSlipsSection(
    state: AdminUiState,
    onReviewSlip: (slipId: Long, approve: Boolean, adminNote: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalBaghlanColors.current
    var selectedCurrency by remember { mutableStateOf<CurrencyCode>(CurrencyCode.IRT) }
    var showAllCurrencies by remember { mutableStateOf(false) }
    var statusFilter by remember { mutableStateOf<DepositSlipStatus?>(null) }
    var activeSlip by remember { mutableStateOf<DepositSlipEntity?>(null) }
    var fullPhotoPath by remember { mutableStateOf<String?>(null) }
    val dateFmt = remember { SimpleDateFormat("yyyy/MM/dd • HH:mm", Locale.getDefault()) }

    val filtered = remember(state.depositSlips, selectedCurrency, showAllCurrencies, statusFilter, state.searchQuery) {
        state.depositSlips.filter { s ->
            val curOk = showAllCurrencies || s.currencyCode == selectedCurrency.code
            val stOk = statusFilter == null || s.status == statusFilter!!.name
            val qOk = state.searchQuery.isBlank() ||
                s.trackingCode.contains(state.searchQuery, true) ||
                s.submitterName.contains(state.searchQuery, true) ||
                s.orderOrRemittanceCode.contains(state.searchQuery, true)
            curOk && stOk && qOk
        }
    }

    val pendingForSelected = remember(state.depositSlips, selectedCurrency, showAllCurrencies) {
        state.depositSlips.filter {
            it.status == DepositSlipStatus.PENDING.name &&
                (showAllCurrencies || it.currencyCode == selectedCurrency.code)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "فیش‌های واریزی (تفکیک‌شده برای هر ارز)",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "مدیریت و تأیید فیش‌ها به‌صورت جداگانه برای تومان، افغانی، لیر، دلار و تتر",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Separate Currency Tabs with Pending Counts
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CurrencyCode.entries.forEach { cur ->
                        val pendingCount = state.depositSlips.count {
                            it.currencyCode == cur.code && it.status == DepositSlipStatus.PENDING.name
                        }
                        val label = if (pendingCount > 0) "${cur.flagEmoji} ${cur.code} ($pendingCount)" else "${cur.flagEmoji} ${cur.code}"
                        FilterChip(
                            selected = !showAllCurrencies && selectedCurrency == cur,
                            onClick = {
                                showAllCurrencies = false
                                selectedCurrency = cur
                            },
                            label = { Text(label, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("admin_slip_currency_${cur.code}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                    FilterChip(
                        selected = showAllCurrencies,
                        onClick = { showAllCurrencies = true },
                        label = { Text("همه ارزها (${state.depositSlips.size})") }
                    )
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

        // Currency Summary Banner
        item {
            val totalPendingAmount = pendingForSelected.sumOf { it.amount }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (pendingForSelected.isNotEmpty()) ext.warningContainer else ext.successContainer,
                border = BorderStroke(1.dp, ext.cardBorder)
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
                            text = if (showAllCurrencies) "جمع فیش‌های در انتظار بررسی (همه ارزها)" else "صف بررسی ارز ${selectedCurrency.localizedName(AppLanguage.PERSIAN)} (${selectedCurrency.code})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${pendingForSelected.size} فیش در انتظار بررسی",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    if (!showAllCurrencies) {
                        Text(
                            text = selectedCurrency.formatAmount(totalPendingAmount),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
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
                    Text(
                        text = "فیش واریزی برای این ارز/فیلتر وجود ندارد.",
                        modifier = Modifier.padding(24.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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
                        .testTag("admin_slip_card_${slip.trackingCode}"),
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
                                    text = "${slip.trackingCode} • ${slip.submitterName}",
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${pur?.titleFa ?: slip.purpose} • ${dateFmt.format(Date(slip.createdAt))}",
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
                                    fontWeight = FontWeight.Bold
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
                                text = slip.destinationAccountLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (slip.orderOrRemittanceCode.isNotBlank()) {
                            Text(
                                text = "کد سفارش / حواله: ${slip.orderOrRemittanceCode}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (slip.description.isNotBlank()) {
                            Text(
                                text = slip.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${slip.imagePaths.size} عکس فیش",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = { activeSlip = slip },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("admin_review_slip_btn_${slip.trackingCode}")
                            ) {
                                Icon(Icons.Default.Receipt, contentDescription = "بررسی فیش", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (st == DepositSlipStatus.PENDING) "بررسی و تأیید / رد" else "مشاهده جزئیات",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    activeSlip?.let { slip ->
        val cur = CurrencyCode.fromCode(slip.currencyCode)
        val st = DepositSlipStatus.entries.firstOrNull { it.name == slip.status } ?: DepositSlipStatus.PENDING
        val pur = DepositSlipPurpose.entries.firstOrNull { it.name == slip.purpose }
        var adminNote by remember(slip.id) { mutableStateOf(slip.adminNote) }

        ModalBottomSheet(onDismissRequest = { activeSlip = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "بررسی فیش ${slip.trackingCode} (${cur.code})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text("${slip.submitterName} (${slip.submitterPhone})")
                Text("مبلغ: ${cur.flagEmoji} ${cur.formatAmount(slip.amount)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("حساب مقصد: ${slip.destinationAccountLabel}", style = MaterialTheme.typography.bodySmall)
                Text("نوع واریزی: ${pur?.titleFa ?: slip.purpose}", style = MaterialTheme.typography.bodySmall)
                if (slip.orderOrRemittanceCode.isNotBlank()) {
                    Text("کد سفارش / حواله: ${slip.orderOrRemittanceCode}", style = MaterialTheme.typography.bodySmall)
                }

                if (slip.imagePaths.isNotEmpty()) {
                    Text("تصاویر پیوست‌شده:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        slip.imagePaths.forEachIndexed { idx, path ->
                            val bmp = remember(path) { loadSampledSlipBitmap(path, 450) }
                            Box(
                                modifier = Modifier
                                    .size(92.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, ext.cardBorder, RoundedCornerShape(12.dp))
                                    .clickable { fullPhotoPath = path }
                            ) {
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp,
                                        contentDescription = "تصویر فیش ${idx + 1}",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Text("تصویر پیوست ندارد (رکورد نمونه)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                OutlinedTextField(
                    value = adminNote,
                    onValueChange = { adminNote = it },
                    label = { Text("توضیحات / دلیل تأیید یا رد") },
                    enabled = st == DepositSlipStatus.PENDING,
                    modifier = Modifier.fillMaxWidth()
                )

                if (st == DepositSlipStatus.PENDING) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                onReviewSlip(slip.id, true, adminNote)
                                activeSlip = null
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_approve_slip_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = ext.success)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "تأیید", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("تأیید فیش")
                        }
                        OutlinedButton(
                            onClick = {
                                onReviewSlip(slip.id, false, adminNote)
                                activeSlip = null
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_reject_slip_btn")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "رد", tint = ext.errorSoft, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("رد فیش", color = ext.errorSoft)
                        }
                    }
                }
            }
        }
    }

    fullPhotoPath?.let { path ->
        val fullBmp = remember(path) { loadSampledSlipBitmap(path, 1400) }
        Dialog(onDismissRequest = { fullPhotoPath = null }) {
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("تصویر فیش واریزی", fontWeight = FontWeight.Bold)
                        IconButton(onClick = { fullPhotoPath = null }) {
                            Icon(Icons.Default.Close, contentDescription = "بستن")
                        }
                    }
                    if (fullBmp != null) {
                        Image(
                            bitmap = fullBmp,
                            contentDescription = "تصویر فیش",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(380.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
            }
        }
    }
}
