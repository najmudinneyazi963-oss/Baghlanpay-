package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.AutoOrderEntity
import com.example.model.AutoOrderStatus
import com.example.model.AutoPaymentMethod
import com.example.model.CurrencyCode
import com.example.model.RegistrationValidator
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldSecondary
import com.example.ui.theme.LocalBaghlanColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoOrderResultScreen(
    order: AutoOrderEntity?,
    onBack: () -> Unit,
    onRetryOrder: (Long) -> Unit,
    onBuyAgain: (productId: String, recipient: String) -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalBaghlanColors.current
    var showTechnicalDetails by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "نتیجه خرید خودکار",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("auto_result_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "بازگشت"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            if (order == null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("در حال آماده‌سازی اطلاعات سفارش...")
                }
            } else {
                val status = AutoOrderStatus.entries.firstOrNull { it.name == order.status }
                    ?: AutoOrderStatus.QUEUED
                val payCurrency = CurrencyCode.fromCode(order.payCurrencyCode)
                val payMethod = AutoPaymentMethod.entries.firstOrNull { it.name == order.paymentMethod }
                    ?: AutoPaymentMethod.WALLET
                val timeFmt = remember { SimpleDateFormat("HH:mm:ss", Locale.US) }
                val activationTimeText = order.activatedAt?.let {
                    RegistrationValidator.toPersianDigits(timeFmt.format(Date(it)))
                } ?: "در حال پردازش..."

                Column(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Status Hero Card
                    when (status) {
                        AutoOrderStatus.ACTIVATED -> {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Brush.linearGradient(listOf(EmeraldDark, EmeraldPrimary)))
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(68.dp)
                                            .clip(CircleShape)
                                            .background(GoldSecondary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "خرید موفق",
                                            tint = Color(0xFF1F1600),
                                            modifier = Modifier.size(38.dp)
                                        )
                                    }
                                    Text(
                                        text = "✓ خرید موفق",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.testTag("auto_result_success_title")
                                    )
                                    Text(
                                        text = "سفارش شما به صورت خودکار فعال شد",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = Color.White.copy(alpha = 0.9f),
                                        textAlign = TextAlign.Center
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.White.copy(alpha = 0.16f)
                                    ) {
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                            Text(
                                                text = order.trackingCode,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = GoldSecondary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        AutoOrderStatus.QUEUED_RETRY, AutoOrderStatus.FAILED -> {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = ext.warningContainer),
                                border = BorderStroke(1.2.dp, GoldSecondary)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(22.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Schedule,
                                        contentDescription = "در حال پیگیری",
                                        tint = Color(0xFFB45309),
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Text(
                                        text = "در حال پیگیری • در صف انتظار",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF78350F),
                                        modifier = Modifier.testTag("auto_result_queued_title")
                                    )
                                    Text(
                                        text = order.statusMessage,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF78350F),
                                        textAlign = TextAlign.Center
                                    )
                                    Button(
                                        onClick = { onRetryOrder(order.id) },
                                        modifier = Modifier.testTag("auto_result_retry_btn"),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB45309))
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("تلاش مجدد فوری", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        else -> {
                            // Live Processing Pipeline Card
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(44.dp),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "در حال فعال‌سازی خودکار...",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = order.statusMessage,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        PipelineStepRow("۱. تأیید پرداخت (${payMethod.titleFa})", done = true, active = false)
                                        PipelineStepRow("۲. رزرو هوشمند موجودی", done = true, active = false)
                                        PipelineStepRow(
                                            "۳. اتصال به API تأمین‌کننده (تلاش ${RegistrationValidator.toPersianDigits(order.attemptCount.coerceAtLeast(1).toString())}/${RegistrationValidator.toPersianDigits(order.maxAttempts.toString())})",
                                            done = false,
                                            active = status == AutoOrderStatus.CONNECTING_API || status == AutoOrderStatus.RETRYING
                                        )
                                        PipelineStepRow("۴. فعال‌سازی و ثبت نتیجه", done = false, active = false)
                                    }
                                }
                            }
                        }
                    }

                    // Wireframe Order Summary Card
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
                            SummaryLine("کد پیگیری", order.trackingCode, forceLtrValue = true, highlight = true)
                            HorizontalDivider(color = ext.cardBorder)
                            SummaryLine("محصول", order.productTitle)
                            SummaryLine("گیرنده", order.targetRecipient, forceLtrValue = true)
                            SummaryLine(
                                "وضعیت",
                                status.titleFa,
                                valueColor = when (status) {
                                    AutoOrderStatus.ACTIVATED -> ext.success
                                    AutoOrderStatus.QUEUED_RETRY, AutoOrderStatus.FAILED -> Color(0xFFD97706)
                                    else -> MaterialTheme.colorScheme.primary
                                }
                            )
                            SummaryLine("زمان فعالسازی", activationTimeText)
                            SummaryLine("مبلغ پرداختی", payCurrency.formatAmount(order.paidAmount))
                        }
                    }

                    // Notifications Banner (User + Agent Commission)
                    if (status == AutoOrderStatus.ACTIVATED) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = ext.successContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = null,
                                    tint = ext.success
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "اعلان داخل اپ و پیامک تأیید به گیرنده ارسال شد",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ext.onSuccessContainer
                                    )
                                    if (order.agentCommissionAfn > 0.0) {
                                        Text(
                                            text = "کمیسیون ۳٪ نمایندگی (+${CurrencyCode.AFN.formatAmount(order.agentCommissionAfn)}) به کیف پول واریز شد",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.onSuccessContainer
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Expandable Technical Details ("مشاهده جزئیات سفارش")
                    OutlinedButton(
                        onClick = { showTechnicalDetails = !showTechnicalDetails },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("auto_result_details_btn"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(
                            imageVector = if (showTechnicalDetails) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("مشاهده جزئیات سفارش", fontWeight = FontWeight.Bold)
                    }

                    AnimatedVisibility(visible = showTechnicalDetails) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = ext.subtleSurface),
                            border = BorderStroke(1.dp, ext.cardBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SummaryLine("کانال API تأمین‌کننده", order.supplierChannel)
                                SummaryLine("اپراتور / تأمین‌کننده", order.operatorName)
                                SummaryLine("روش پرداخت", payMethod.titleFa)
                                SummaryLine(
                                    "تعداد تلاش API",
                                    "${RegistrationValidator.toPersianDigits(order.attemptCount.toString())} از ${RegistrationValidator.toPersianDigits(order.maxAttempts.toString())}"
                                )
                                SummaryLine(
                                    "کسر هوشمند موجودی",
                                    if (order.stockDeducted) "کسر شده پس از فعال‌سازی ✓" else "رزرو موقت / در انتظار"
                                )
                                if (order.supplierRefCode.isNotBlank()) {
                                    SummaryLine("کد مرجع تأمین‌کننده", order.supplierRefCode, forceLtrValue = true)
                                }
                                SummaryLine("توضیح سیستم", order.statusMessage)
                            }
                        }
                    }

                    // Re-order Button ("خرید مجدد")
                    Button(
                        onClick = { onBuyAgain(order.productId, order.targetRecipient) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("auto_result_buy_again_btn"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Default.Replay, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("خرید مجدد", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun PipelineStepRow(label: String, done: Boolean, active: Boolean) {
    val ext = LocalBaghlanColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        when {
            done -> Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = ext.success,
                modifier = Modifier.size(18.dp)
            )
            active -> Icon(
                imageVector = Icons.Default.Bolt,
                contentDescription = null,
                tint = GoldSecondary,
                modifier = Modifier.size(18.dp)
            )
            else -> Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(ext.cardBorder)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (active || done) FontWeight.SemiBold else FontWeight.Normal,
            color = if (done || active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SummaryLine(
    label: String,
    value: String,
    forceLtrValue: Boolean = false,
    highlight: Boolean = false,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (forceLtrValue) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (highlight) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (highlight) MaterialTheme.colorScheme.primary else valueColor
                )
            }
        } else {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (highlight) FontWeight.Bold else FontWeight.SemiBold,
                color = if (highlight) MaterialTheme.colorScheme.primary else valueColor,
                textAlign = TextAlign.End,
                modifier = Modifier.padding(start = 12.dp)
            )
        }
    }
}
