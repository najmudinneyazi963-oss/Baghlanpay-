package com.example.ui.admin

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.localization.AppLanguage
import com.example.model.AdminRole
import com.example.model.AdminSystemSettings
import com.example.model.AdminTicket
import com.example.model.Country
import com.example.model.CurrencyCode
import com.example.model.TicketStatus
import com.example.ui.theme.LocalBaghlanColors
import com.example.viewmodel.AdminUiState

@Composable
fun AdminReportsSection(
    state: AdminUiState,
    onBuildCsv: () -> String,
    modifier: Modifier = Modifier
) {
    val ext = LocalBaghlanColors.current
    val context = LocalContext.current
    var period by remember { mutableStateOf("ماهانه") }
    var selectedCountry by remember { mutableStateOf<Country?>(null) }
    var selectedCurrency by remember { mutableStateOf<CurrencyCode?>(null) }

    val topProducts = remember(state.products) {
        state.products.sortedByDescending { it.salesCount }.take(4)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "گزارش‌ها و آمار مالی",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        // Period, Country, Currency Filters
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("روزانه", "هفتگی", "ماهانه").forEach { p ->
                        FilterChip(selected = period == p, onClick = { period = p }, label = { Text(p) })
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCountry == null,
                        onClick = { selectedCountry = null },
                        label = { Text("همه کشورها") }
                    )
                    Country.entries.forEach { c ->
                        FilterChip(
                            selected = selectedCountry == c,
                            onClick = { selectedCountry = c },
                            label = { Text("${c.flag} ${c.shortName(AppLanguage.PERSIAN)}") }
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
                        selected = selectedCurrency == null,
                        onClick = { selectedCurrency = null },
                        label = { Text("همه ارزها") }
                    )
                    CurrencyCode.entries.forEach { cur ->
                        FilterChip(
                            selected = selectedCurrency == cur,
                            onClick = { selectedCurrency = cur },
                            label = { Text("${cur.flagEmoji} ${cur.code}") }
                        )
                    }
                }
            }
        }

        // Export Buttons (Excel CSV & PDF Summary)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        val csv = onBuildCsv()
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/csv"
                            putExtra(Intent.EXTRA_TEXT, csv)
                        }
                        context.startActivity(Intent.createChooser(intent, "خروجی اکسل"))
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Download, contentDescription = "خروجی اکسل", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("خروجی اکسل")
                }
                OutlinedButton(
                    onClick = {
                        val summary = "گزارش مالی $period بغلان پی\nتعداد نمایندگان: ${state.agents.size}\nتراکنش‌ها: ${state.transactions.size}"
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, summary)
                        }
                        context.startActivity(Intent.createChooser(intent, "خروجی PDF"))
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = "خروجی PDF", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("خروجی PDF")
                }
            }
        }

        // Financial Summary
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, ext.cardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("خلاصه مالی ($period)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    val mult = when (period) {
                        "روزانه" -> 1
                        "هفتگی" -> 7
                        else -> 30
                    }
                    ReportLine("حجم کل پردازش‌شده", "${14200 * mult} $")
                    ReportLine("درآمد خالص کارمزد و مارجین", "${410 * mult} $")
                    ReportLine("کمیسیون پرداختی به نمایندگان", "${165 * mult} $")
                }
            }
        }

        // Agent Commission Report
        item {
            Text("گزارش کمیسیون نمایندگان", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        items(state.agents, key = { "rep_ag_${it.id}" }) { ag ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, ext.cardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(ag.name, fontWeight = FontWeight.Bold)
                        Text("${ag.city} • نرخ کمیسیون ${ag.commissionPercent}٪", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        text = CurrencyCode.AFN.formatAmount(ag.earnedCommissionAfn),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Best Selling Digital Services
        item {
            Text("پرفروش‌ترین خدمات دیجیتال", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        items(topProducts, key = { "top_${it.id}" }) { prod ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.cardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(prod.name, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Text("${prod.salesCount} فروش", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ReportLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun AdminSettingsSection(
    state: AdminUiState,
    onSaveSettings: (AdminSystemSettings) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalBaghlanColors.current
    var draft by remember(state.settings) { mutableStateOf(state.settings) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("تنظیمات سیستم", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, ext.cardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("تنظیمات عمومی", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = draft.appName,
                        onValueChange = { draft = draft.copy(appName = it) },
                        label = { Text("نام اپلیکیشن") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = draft.supportPhone,
                        onValueChange = { draft = draft.copy(supportPhone = it) },
                        label = { Text("شماره پشتیبانی") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, ext.cardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("تنظیمات درگاه‌های پرداخت (ایران / افغانستان / ترکیه)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = draft.iranGatewayKey,
                        onValueChange = { draft = draft.copy(iranGatewayKey = it) },
                        label = { Text("شناسه درگاه ایران") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = draft.afghanistanGatewayKey,
                        onValueChange = { draft = draft.copy(afghanistanGatewayKey = it) },
                        label = { Text("شناسه درگاه افغانستان") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = draft.turkeyGatewayKey,
                        onValueChange = { draft = draft.copy(turkeyGatewayKey = it) },
                        label = { Text("شناسه درگاه ترکیه") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, ext.cardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("کارمزد، امنیت و اعلان‌ها", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = draft.defaultTransferFeePercent.toString(),
                            onValueChange = {
                                draft = draft.copy(defaultTransferFeePercent = it.toDoubleOrNull() ?: draft.defaultTransferFeePercent)
                            },
                            label = { Text("کارمزد پیش‌فرض (٪)") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = draft.defaultAgentCommissionPercent.toString(),
                            onValueChange = {
                                draft = draft.copy(defaultAgentCommissionPercent = it.toDoubleOrNull() ?: draft.defaultAgentCommissionPercent)
                            },
                            label = { Text("کمیسیون نماینده (٪)") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = draft.ipWhitelist,
                        onValueChange = { draft = draft.copy(ipWhitelist = it) },
                        label = { Text("محدودیت IP مجاز ادمین‌ها") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("الزام احراز هویت دو مرحلهای (۲FA) ادمین‌ها")
                        Switch(checked = draft.enforceAdmin2FA, onCheckedChange = { draft = draft.copy(enforceAdmin2FA = it) })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("اعلان‌ها و پیامک خودکار وضعیت")
                        Switch(checked = draft.smsAlertsEnabled, onCheckedChange = { draft = draft.copy(smsAlertsEnabled = it) })
                    }
                }
            }
        }

        item {
            Button(
                onClick = { onSaveSettings(draft) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) { Text("ذخیره تنظیمات سیستم", fontWeight = FontWeight.Bold) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminSupportSection(
    state: AdminUiState,
    onReplyTicket: (ticketId: String, text: String, resolve: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalBaghlanColors.current
    var activeTicket by remember { mutableStateOf<AdminTicket?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("پشتیبانی و تیکت‌ها", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }

        items(state.tickets, key = { it.id }) { ticket ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, ext.cardBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ticket.subject, fontWeight = FontWeight.Bold)
                            Text("${ticket.userName} • ${ticket.userPhone}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = when (ticket.status) {
                                TicketStatus.OPEN -> ext.warningContainer
                                TicketStatus.IN_PROGRESS -> ext.infoContainer
                                TicketStatus.RESOLVED -> ext.successContainer
                            }
                        ) {
                            Text(
                                text = ticket.status.titleFa,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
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
                        Text("آخرین پیام: ${ticket.updatedAt}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Button(onClick = { activeTicket = ticket }, shape = RoundedCornerShape(10.dp)) {
                            Icon(Icons.Default.SupportAgent, contentDescription = "چت", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("مشاهده و پاسخ", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }

    activeTicket?.let { tk ->
        val latest = state.tickets.firstOrNull { it.id == tk.id } ?: tk
        var replyDraft by remember { mutableStateOf("") }

        ModalBottomSheet(onDismissRequest = { activeTicket = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(440.dp)
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(latest.subject, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    OutlinedButton(
                        onClick = {
                            onReplyTicket(latest.id, replyDraft, true)
                            activeTicket = null
                        }
                    ) { Text("بستن تیکت") }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(latest.messages, key = { it.id }) { m ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (m.isAdmin) Arrangement.End else Arrangement.Start
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (m.isAdmin) MaterialTheme.colorScheme.primary else ext.subtleSurface
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "${m.sender} (${m.timeLabel})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (m.isAdmin) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = m.text,
                                        color = if (m.isAdmin) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = replyDraft,
                        onValueChange = { replyDraft = it },
                        placeholder = { Text("پاسخ پشتیبان...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            if (replyDraft.isNotBlank()) {
                                onReplyTicket(latest.id, replyDraft, false)
                                replyDraft = ""
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "ارسال", tint = Color.White)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminRolesAndAuditSection(
    state: AdminUiState,
    onSwitchRole: (AdminRole) -> Unit,
    onAddStaff: (String, String, AdminRole, Boolean) -> Unit,
    onToggleStaff2FA: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalBaghlanColors.current
    val context = LocalContext.current
    var showAddStaffSheet by remember { mutableStateOf(false) }
    var showSchemaSheet by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("مدیران، نقش‌ها و لاگ امنیت", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showSchemaSheet = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_db_schema_btn")
                    ) {
                        Icon(Icons.Default.Storage, contentDescription = "ساختار دیتابیس", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ساختار دیتابیس (SQL / Room)", style = MaterialTheme.typography.labelSmall)
                    }
                    Button(
                        onClick = { showAddStaffSheet = true },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "افزودن مدیر", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("مدیر جدید", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // Roles & Permissions Switcher
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, ext.cardBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("نقش‌های کاربری (تست سطح دسترسی):", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AdminRole.entries.forEach { role ->
                            FilterChip(
                                selected = state.activeRole == role,
                                onClick = { onSwitchRole(role) },
                                label = { Text(role.titleFa) }
                            )
                        }
                    }
                    Text(
                        text = state.activeRole.permissionsSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Staff List
        item {
            Text("لیست مدیران سیستم", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        items(state.staff, key = { it.id }) { member ->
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
                        Text("${member.name} (${member.role.titleFa})", fontWeight = FontWeight.Bold)
                        Text(member.emailOrPhone, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("۲FA", style = MaterialTheme.typography.labelSmall)
                        Switch(checked = member.twoFactorEnabled, onCheckedChange = { onToggleStaff2FA(member.id) })
                    }
                }
            }
        }

        // Full Audit Log
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.Security, contentDescription = "لاگ کامل", tint = MaterialTheme.colorScheme.primary)
                Text("لاگ کامل اقدامات ادمین‌ها", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
        items(state.auditLogs, key = { it.id }) { log ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.cardBorder)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${log.actionTitle} • ${log.actorName}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Text(log.timeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("${log.role.titleFa}: ${log.detail}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }

    if (showAddStaffSheet) {
        var name by remember { mutableStateOf("") }
        var contact by remember { mutableStateOf("") }
        var role by remember { mutableStateOf(AdminRole.SUPPORT) }
        var twoFa by remember { mutableStateOf(true) }

        ModalBottomSheet(onDismissRequest = { showAddStaffSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("افزودن مدیر جدید", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("نام کامل") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = contact, onValueChange = { contact = it }, label = { Text("ایمیل یا موبایل") }, modifier = Modifier.fillMaxWidth())
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdminRole.entries.forEach { r ->
                        FilterChip(selected = role == r, onClick = { role = r }, label = { Text(r.titleFa) })
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("فعال‌سازی احراز هویت دو مرحلهای (۲FA)")
                    Switch(checked = twoFa, onCheckedChange = { twoFa = it })
                }
                Button(
                    onClick = {
                        onAddStaff(name, contact, role, twoFa)
                        showAddStaffSheet = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("ثبت مدیر") }
            }
        }
    }

    if (showSchemaSheet) {
        val sqlText = remember {
            runCatching {
                context.assets.open("baghlan_pay_postgres_schema.sql").bufferedReader().use { it.readText() }
            }.getOrDefault("-- SQL schema asset not found")
        }
        val schemaTables = remember {
            listOf(
                "users & user_profiles" to "کلید یکتا روی phone، حذف نرم (deleted_at) و ایندکس status",
                "agents" to "سلسله‌مراتب نمایندگان (parent_agent_id) و درصد کمیسیون NUMERIC(5,2)",
                "wallets & wallet_transactions" to "دفتر کل Append-Only بدون ویرایش/حذف با دقت NUMERIC(18,4) و BigDecimal",
                "transactions (Partitioned)" to "پارتیشن ماهانه PARTITION BY RANGE (created_at) + ایندکس tracking_code",
                "products & product_orders" to "کاتالوگ دیجیتال با Soft Delete و کد فعال‌سازی سفارش",
                "exchange_rates" to "نرخ لحظه‌ای ارز با دقت NUMERIC(18,6) و مارجین سود",
                "admins, roles & admin_logs" to "دسترسی RBAC چندسطحی و لاگ ممیزی دائمی Room",
                "tickets & ticket_messages" to "سیستم تیکتینگ و پشتیبانی آنلاین"
            )
        }
        ModalBottomSheet(onDismissRequest = { showSchemaSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(540.dp)
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "معماری دیتابیس رابطه‌ای (PostgreSQL + Room)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "baghlan_pay_postgres_schema.sql")
                                putExtra(Intent.EXTRA_TEXT, sqlText)
                            }
                            context.startActivity(Intent.createChooser(intent, "ارسال فایل SQL"))
                        },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = "خروجی SQL", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("خروجی SQL", style = MaterialTheme.typography.labelSmall)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ext.successContainer
                ) {
                    Text(
                        text = "دفتر کل Room فعال است • رکوردهای Append-Only ثبت‌شده: ${state.walletLedgerCount} • لاگ‌ها: ${state.auditLogs.size}",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    schemaTables.forEach { (table, desc) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.cardBorder)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(table, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    Text("پیش‌نمایش اسکریپت PostgreSQL DDL:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ext.subtleSurface
                    ) {
                        Text(
                            text = sqlText,
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}
