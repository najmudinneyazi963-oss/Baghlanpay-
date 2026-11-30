package com.example.ui.admin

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
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import com.example.localization.AppLanguage
import com.example.model.AdminAgentRecord
import com.example.model.AdminSeedData
import com.example.model.AdminTxStatus
import com.example.model.AdminUserRecord
import com.example.model.AgentApprovalStatus
import com.example.model.AgentLevel
import com.example.model.Country
import com.example.model.CurrencyCode
import com.example.model.UserAccountStatus
import com.example.ui.components.CurrencyChipsRow
import com.example.ui.theme.LocalBaghlanColors
import com.example.viewmodel.AdminUiState

@Composable
fun AdminDashboardSection(
    state: AdminUiState,
    onOpenTransactions: () -> Unit,
    onOpenAgents: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalBaghlanColors.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "نمای کلی سیستم",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        // Top KPI Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AdminStatCard(
                        title = "کاربران فعال امروز",
                        value = "${state.activeUsersTodayCount}",
                        subtitle = "+۱۲٪",
                        icon = Icons.Default.Group,
                        tint = MaterialTheme.colorScheme.primary,
                        tintBg = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    AdminStatCard(
                        title = "درآمد امروز / ماه",
                        value = "1,420 $ / 38K $",
                        subtitle = "+۸.۴٪",
                        icon = Icons.Default.AttachMoney,
                        tint = ext.gold,
                        tintBg = ext.goldContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AdminStatCard(
                        title = "حواله‌های در انتظار",
                        value = "${state.pendingTransfersCount}",
                        subtitle = "نیاز به بررسی",
                        icon = Icons.Default.HourglassTop,
                        tint = ext.warning,
                        tintBg = ext.warningContainer,
                        modifier = Modifier.weight(1f)
                    )
                    AdminStatCard(
                        title = "نمایندگان فعال",
                        value = "${state.activeAgentsCount}",
                        subtitle = "شبکه فعال",
                        icon = Icons.Default.Storefront,
                        tint = ext.info,
                        tintBg = ext.infoContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Total Volume Across 4 Main Currencies
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, ext.cardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = "حجم کل تراکنش‌ها",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "حجم کل تراکنش‌ها",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(
                            CurrencyCode.AFN to "10,790,000 ؋",
                            CurrencyCode.IRT to "9.9B تومان",
                            CurrencyCode.TRY to "5,340,000 ₺",
                            CurrencyCode.USD to "155,300 $"
                        ).forEach { (currency, volText) ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ext.subtleSurface
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "${currency.flagEmoji} ${currency.localizedName(AppLanguage.PERSIAN)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = volText,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 7-Day Line Chart + Currency Share Donut Chart
        item { SevenDayVolumeLineChart(points = AdminSeedData.weeklyVolume) }
        item { CurrencyShareDonutChart(slices = AdminSeedData.currencyShares) }

        // Important Alerts
        item {
            Text(
                text = "هشدارهای مهم سیستم",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        items(state.alerts, key = { it.id }) { alert ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (alert.severityHigh) ext.errorContainerSoft else ext.warningContainer,
                border = BorderStroke(
                    1.dp,
                    if (alert.severityHigh) ext.errorSoft.copy(alpha = 0.35f) else ext.warning.copy(alpha = 0.35f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.WarningAmber,
                        contentDescription = alert.title,
                        tint = if (alert.severityHigh) ext.errorSoft else ext.warning
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = alert.title,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = alert.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = alert.timeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Latest Transactions Table Summary
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "آخرین تراکنش‌ها",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onOpenTransactions) { Text("مدیریت همه") }
            }
        }
        items(state.transactions.take(3), key = { "dash_${it.id}" }) { tx ->
            Card(
                shape = RoundedCornerShape(16.dp),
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
                            text = "${tx.refCode} • ${tx.userName}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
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
            }
        }

        // Latest Registrations
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "آخرین ثبت‌نام‌ها",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onOpenAgents) { Text("نمایندگان") }
            }
        }
        items(state.users.take(3), key = { "reg_${it.id}" }) { user ->
            Card(
                shape = RoundedCornerShape(16.dp),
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
                    Column {
                        Text(
                            text = "${user.country.flag} ${user.name}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${user.phone} • ${user.registeredDate}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    UserStatusBadge(status = user.status)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUsersSection(
    state: AdminUiState,
    onToggleBlock: (String) -> Unit,
    onAdjustBalance: (String, CurrencyCode, Double) -> Unit,
    onSendMessage: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalBaghlanColors.current
    var countryFilter by remember { mutableStateOf<Country?>(null) }
    var statusFilter by remember { mutableStateOf<UserAccountStatus?>(null) }
    var detailUser by remember { mutableStateOf<AdminUserRecord?>(null) }
    var adjustUser by remember { mutableStateOf<AdminUserRecord?>(null) }
    var messageUser by remember { mutableStateOf<AdminUserRecord?>(null) }

    val filteredUsers = remember(state.users, state.searchQuery, countryFilter, statusFilter) {
        state.users.filter { u ->
            val matchesQuery = state.searchQuery.isBlank() ||
                u.name.contains(state.searchQuery, ignoreCase = true) ||
                u.phone.contains(state.searchQuery, ignoreCase = true)
            val matchesCountry = countryFilter == null || u.country == countryFilter
            val matchesStatus = statusFilter == null || u.status == statusFilter
            matchesQuery && matchesCountry && matchesStatus
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "مدیریت کاربران (${filteredUsers.size})",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        // Country & Status Filters
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = countryFilter == null,
                        onClick = { countryFilter = null },
                        label = { Text("همه کشورها") }
                    )
                    Country.entries.forEach { country ->
                        FilterChip(
                            selected = countryFilter == country,
                            onClick = { countryFilter = country },
                            label = { Text("${country.flag} ${country.shortName(AppLanguage.PERSIAN)}") }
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
                    UserAccountStatus.entries.forEach { st ->
                        FilterChip(
                            selected = statusFilter == st,
                            onClick = { statusFilter = st },
                            label = { Text(st.titleFa) }
                        )
                    }
                }
            }
        }

        items(filteredUsers, key = { it.id }) { user ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_user_card_${user.id}"),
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
                                text = "${user.country.flag} ${user.name}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${user.phone} • عضویت: ${user.registeredDate}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        UserStatusBadge(status = user.status)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "موجودی کل: ${CurrencyCode.USD.formatAmount(user.totalUsd)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "تعداد تراکنش: ${user.txCount}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { detailUser = user },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = "جزئیات", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("جزئیات", style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(
                            onClick = { adjustUser = user },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.AccountBalanceWallet, contentDescription = "تعدیل موجودی", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تعدیل موجودی", style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(
                            onClick = { messageUser = user },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Message, contentDescription = "پیام", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("ارسال پیام", style = MaterialTheme.typography.labelSmall)
                        }
                        Button(
                            onClick = { onToggleBlock(user.id) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (user.status == UserAccountStatus.BLOCKED) ext.success else ext.errorSoft
                            )
                        ) {
                            Icon(Icons.Default.Block, contentDescription = "مسدود", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (user.status == UserAccountStatus.BLOCKED) "رفع مسدودی" else "مسدود کردن",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }
    }

    // User Details Sheet (Info + Multi-currency Wallets + Recent Txs)
    detailUser?.let { selected ->
        val latest = state.users.firstOrNull { it.id == selected.id } ?: selected
        val userTxs = state.transactions.filter { it.userName == latest.name }
        ModalBottomSheet(onDismissRequest = { detailUser = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "${latest.country.flag} ${latest.name}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text("${latest.phone} • عضویت: ${latest.registeredDate}")
                HorizontalDivider(color = ext.cardBorder)
                Text("کیف پول‌های چندارزی", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                CurrencyCode.entries.forEach { code ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${code.flagEmoji} ${code.localizedName(AppLanguage.PERSIAN)}")
                        Text(
                            text = code.formatAmount(latest.wallets[code] ?: 0.0),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                HorizontalDivider(color = ext.cardBorder)
                Text("تراکنش‌های اخیر کاربر (${userTxs.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                if (userTxs.isEmpty()) {
                    Text("تراکنشی ثبت نشده است", style = MaterialTheme.typography.bodySmall)
                } else {
                    userTxs.forEach { tx ->
                        Text(
                            text = "• ${tx.refCode} | ${tx.typeLabel} | ${tx.currency.formatAmount(tx.amount)} (${tx.status.titleFa})",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }

    // Manual Balance Adjustment Sheet
    adjustUser?.let { user ->
        var currency by remember { mutableStateOf(CurrencyCode.AFN) }
        var amountStr by remember { mutableStateOf("1000") }
        ModalBottomSheet(onDismissRequest = { adjustUser = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("تعدیل دستی موجودی: ${user.name}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                CurrencyChipsRow(selected = currency, onSelect = { currency = it })
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("مقدار (${currency.code})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            onAdjustBalance(user.id, currency, amountStr.toDoubleOrNull() ?: 0.0)
                            adjustUser = null
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = ext.success)
                    ) { Text("+ افزایش موجودی") }

                    Button(
                        onClick = {
                            onAdjustBalance(user.id, currency, -(amountStr.toDoubleOrNull() ?: 0.0))
                            adjustUser = null
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = ext.errorSoft)
                    ) { Text("- کاهش موجودی") }
                }
            }
        }
    }

    // Direct Message Sheet
    messageUser?.let { user ->
        var msg by remember { mutableStateOf("") }
        ModalBottomSheet(onDismissRequest = { messageUser = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("ارسال پیام به ${user.name}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = msg,
                    onValueChange = { msg = it },
                    label = { Text("متن پیام ادمین") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        onSendMessage(user.id, msg)
                        messageUser = null
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("ارسال پیام") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminAgentsSection(
    state: AdminUiState,
    onUpdateCommission: (String, Double) -> Unit,
    onSetApproval: (String, AgentApprovalStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalBaghlanColors.current
    var commissionAgent by remember { mutableStateOf<AdminAgentRecord?>(null) }
    var treeAgent by remember { mutableStateOf<AdminAgentRecord?>(null) }

    val filteredAgents = remember(state.agents, state.searchQuery) {
        if (state.searchQuery.isBlank()) state.agents
        else state.agents.filter {
            it.name.contains(state.searchQuery, ignoreCase = true) ||
                it.city.contains(state.searchQuery, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "مدیریت نمایندگان (${filteredAgents.size})",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        items(filteredAgents, key = { it.id }) { agent ->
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
                                text = agent.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${agent.city} • ${agent.phone}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = when (agent.level) {
                                AgentLevel.VIP -> ext.purpleContainer
                                AgentLevel.GOLD -> ext.goldContainer
                                AgentLevel.STANDARD -> ext.subtleSurface
                            }
                        ) {
                            Text(
                                text = agent.level.titleFa,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "کمیسیون: ${agent.commissionPercent}٪ (${CurrencyCode.AFN.formatAmount(agent.earnedCommissionAfn)})",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "حجم فروش: ${CurrencyCode.USD.formatAmount(agent.salesVolumeUsd)}",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "زیرمجموعه: ${agent.subAgents.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = when (agent.approvalStatus) {
                                AgentApprovalStatus.APPROVED -> ext.successContainer
                                AgentApprovalStatus.PENDING -> ext.warningContainer
                                AgentApprovalStatus.REJECTED -> ext.errorContainerSoft
                            }
                        ) {
                            Text(
                                text = agent.approvalStatus.titleFa,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { commissionAgent = agent },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "تغییر کمیسیون", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تغییر کمیسیون", style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(
                            onClick = { treeAgent = agent },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.AccountTree, contentDescription = "درخت زیرمجموعه", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("درخت زیرمجموعه", style = MaterialTheme.typography.labelSmall)
                        }
                        if (agent.approvalStatus == AgentApprovalStatus.PENDING) {
                            Button(
                                onClick = { onSetApproval(agent.id, AgentApprovalStatus.APPROVED) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ext.success)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "تأیید", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("تأیید", style = MaterialTheme.typography.labelSmall)
                            }
                            Button(
                                onClick = { onSetApproval(agent.id, AgentApprovalStatus.REJECTED) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ext.errorSoft)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "رد", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("رد", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }

    // Commission Percent Slider Sheet
    commissionAgent?.let { agent ->
        var sliderValue by remember { mutableFloatStateOf(agent.commissionPercent.toFloat()) }
        ModalBottomSheet(onDismissRequest = { commissionAgent = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("تغییر درصد کمیسیون: ${agent.name}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = "${String.format(java.util.Locale.US, "%.1f", sliderValue)}٪",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Slider(
                    value = sliderValue,
                    onValueChange = { sliderValue = it },
                    valueRange = 1.0f..6.0f,
                    steps = 9
                )
                Button(
                    onClick = {
                        val rounded = (sliderValue * 10).toInt() / 10.0
                        onUpdateCommission(agent.id, rounded)
                        commissionAgent = null
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("ذخیره درصد کمیسیون") }
            }
        }
    }

    // Sub-Agent Tree Sheet
    treeAgent?.let { agent ->
        ModalBottomSheet(onDismissRequest = { treeAgent = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("درخت زیرمجموعه‌های ${agent.name}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                if (agent.subAgents.isEmpty()) {
                    Text("هنوز زیرمجموعه‌ای ثبت نشده است.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    agent.subAgents.forEach { sub ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ext.subtleSurface
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("└─ ${sub.name}", fontWeight = FontWeight.Bold)
                                    Text(sub.city, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    text = CurrencyCode.USD.formatAmount(sub.volumeUsd),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UserStatusBadge(status: UserAccountStatus) {
    val ext = LocalBaghlanColors.current
    val (bg, fg) = when (status) {
        UserAccountStatus.ACTIVE -> ext.successContainer to ext.success
        UserAccountStatus.PENDING -> ext.warningContainer to ext.warning
        UserAccountStatus.BLOCKED -> ext.errorContainerSoft to ext.errorSoft
    }
    Surface(shape = RoundedCornerShape(8.dp), color = bg) {
        Text(
            text = status.titleFa,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun AdminTxStatusPill(status: AdminTxStatus) {
    val ext = LocalBaghlanColors.current
    val (bg, fg) = when (status) {
        AdminTxStatus.SUCCESS -> ext.successContainer to ext.success
        AdminTxStatus.PENDING, AdminTxStatus.UNDER_REVIEW -> ext.warningContainer to ext.warning
        AdminTxStatus.FAILED, AdminTxStatus.CANCELLED -> ext.errorContainerSoft to ext.errorSoft
    }
    Surface(shape = RoundedCornerShape(8.dp), color = bg) {
        Text(
            text = status.titleFa,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold
        )
    }
}
