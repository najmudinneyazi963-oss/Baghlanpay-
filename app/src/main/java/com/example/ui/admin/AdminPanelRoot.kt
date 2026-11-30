package com.example.ui.admin

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.AdminSection
import com.example.ui.theme.GoldSecondary
import com.example.ui.theme.LocalBaghlanColors
import com.example.viewmodel.AdminViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelRoot(
    adminViewModel: AdminViewModel,
    darkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    onExitAdmin: () -> Unit
) {
    BackHandler(onBack = onExitAdmin)

    val state by adminViewModel.uiState.collectAsStateWithLifecycle()
    val ext = LocalBaghlanColors.current
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showSearchBar by remember { mutableStateOf(false) }
    var showAlertsSheet by remember { mutableStateOf(false) }

    LaunchedEffect(state.toastMessage) {
        val msg = state.toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            adminViewModel.clearToast()
        }
    }

    val drawerContent: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 12.dp)
        ) {
            // Sidebar Brand Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_baghlan_logo),
                    contentDescription = "بغلان پی",
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Column {
                    Text(
                        text = "مدیریت بغلان پی",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(shape = RoundedCornerShape(8.dp), color = ext.goldContainer) {
                        Text(
                            text = state.activeRole.titleFa,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.onGoldContainer,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = ext.cardBorder)

            AdminSection.entries.forEach { section ->
                val selected = state.currentSection == section
                val icon = when (section) {
                    AdminSection.DASHBOARD -> Icons.Default.Dashboard
                    AdminSection.USERS -> Icons.Default.Group
                    AdminSection.AGENTS -> Icons.Default.Storefront
                    AdminSection.TRANSACTIONS -> Icons.Default.ReceiptLong
                    AdminSection.DEPOSIT_SLIPS -> Icons.Default.Receipt
                    AdminSection.WALLETS -> Icons.Default.AccountBalanceWallet
                    AdminSection.PRODUCTS -> Icons.Default.Apps
                    AdminSection.BANNERS -> Icons.Default.Campaign
                    AdminSection.EXCHANGE_RATES -> Icons.Default.CurrencyExchange
                    AdminSection.REPORTS -> Icons.Default.Assessment
                    AdminSection.SETTINGS -> Icons.Default.Settings
                    AdminSection.SUPPORT -> Icons.Default.SupportAgent
                    AdminSection.ADMINS_ROLES -> Icons.Default.AdminPanelSettings
                }
                NavigationDrawerItem(
                    label = { Text(section.titleFa, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    selected = selected,
                    onClick = {
                        adminViewModel.selectSection(section)
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(icon, contentDescription = section.titleFa) },
                    badge = {
                        if (section == AdminSection.DEPOSIT_SLIPS && state.pendingSlipsCount > 0) {
                            Badge(containerColor = ext.errorSoft) {
                                Text("${state.pendingSlipsCount}", color = Color.White)
                            }
                        }
                    },
                    modifier = Modifier
                        .padding(horizontal = 10.dp, vertical = 2.dp)
                        .testTag("admin_nav_${section.name}"),
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary
                    )
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = ext.cardBorder)

            NavigationDrawerItem(
                label = { Text("خروج از پنل مدیریت", color = ext.errorSoft, fontWeight = FontWeight.Bold) },
                selected = false,
                onClick = onExitAdmin,
                icon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = "خروج از پنل مدیریت",
                        tint = ext.errorSoft
                    )
                },
                modifier = Modifier
                    .padding(horizontal = 10.dp)
                    .testTag("admin_exit_drawer_btn")
            )
        }
    }

    val mainBody: @Composable (showMenuButton: Boolean) -> Unit = { showMenuButton ->
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                Column {
                    TopAppBar(
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = state.currentSection.titleFa,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        },
                        navigationIcon = {
                            if (showMenuButton) {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("admin_menu_button")
                                ) {
                                    Icon(Icons.Default.Menu, contentDescription = "منوی مدیریت")
                                }
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { showSearchBar = !showSearchBar },
                                modifier = Modifier.testTag("admin_search_toggle")
                            ) {
                                Icon(Icons.Default.Search, contentDescription = "جستجوی سریع")
                            }
                            IconButton(
                                onClick = {
                                    showAlertsSheet = true
                                    adminViewModel.markAllAlertsRead()
                                },
                                modifier = Modifier.testTag("admin_alerts_button")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (state.unreadAlertCount > 0) {
                                            Badge(containerColor = ext.errorSoft) {
                                                Text("${state.unreadAlertCount}", color = Color.White)
                                            }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.Notifications, contentDescription = "اعلان‌های لحظه‌ای")
                                }
                            }
                            IconButton(onClick = { onToggleDarkMode(!darkMode) }) {
                                Icon(
                                    imageVector = if (darkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    contentDescription = "تغییر تم"
                                )
                            }
                            IconButton(
                                onClick = onExitAdmin,
                                modifier = Modifier.testTag("admin_exit_top_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                    contentDescription = "خروج",
                                    tint = ext.errorSoft
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    )

                    AnimatedVisibility(visible = showSearchBar) {
                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = adminViewModel::updateSearchQuery,
                            placeholder = { Text("جستجوی سریع کاربر، نماینده، کد پیگیری یا محصول...") },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .testTag("admin_search_input"),
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(innerPadding)
            ) {
                when (state.currentSection) {
                    AdminSection.DASHBOARD -> AdminDashboardSection(
                        state = state,
                        onOpenTransactions = { adminViewModel.selectSection(AdminSection.TRANSACTIONS) },
                        onOpenAgents = { adminViewModel.selectSection(AdminSection.AGENTS) }
                    )
                    AdminSection.USERS -> AdminUsersSection(
                        state = state,
                        onToggleBlock = adminViewModel::toggleUserBlock,
                        onAdjustBalance = adminViewModel::adjustUserBalance,
                        onSendMessage = adminViewModel::sendUserDirectMessage
                    )
                    AdminSection.AGENTS -> AdminAgentsSection(
                        state = state,
                        onUpdateCommission = adminViewModel::updateAgentCommission,
                        onSetApproval = adminViewModel::setAgentApproval
                    )
                    AdminSection.TRANSACTIONS -> AdminTransactionsSection(
                        state = state,
                        onUpdateStatus = adminViewModel::updateTransactionStatus,
                        onBuildCsv = adminViewModel::buildTransactionsCsv
                    )
                    AdminSection.DEPOSIT_SLIPS -> AdminDepositSlipsSection(
                        state = state,
                        onReviewSlip = adminViewModel::reviewDepositSlip
                    )
                    AdminSection.WALLETS -> AdminWalletsSection(
                        state = state,
                        onAdjustReserve = adminViewModel::adjustPlatformReserve
                    )
                    AdminSection.PRODUCTS -> AdminProductsSection(
                        state = state,
                        onUpsertProduct = adminViewModel::upsertProduct,
                        onToggleActive = adminViewModel::toggleProductActive,
                        onSetSupplierApiMode = adminViewModel::setSupplierApiMode,
                        onRetryQueuedOrders = adminViewModel::retryAllQueuedOrders
                    )
                    AdminSection.BANNERS -> AdminBannersSection(
                        state = state,
                        onUpsertBanner = adminViewModel::upsertBanner,
                        onToggleBannerActive = adminViewModel::toggleBannerActive,
                        onMoveBannerOrder = adminViewModel::moveBannerOrder,
                        onDeleteBanner = adminViewModel::deleteBanner
                    )
                    AdminSection.EXCHANGE_RATES -> AdminExchangeRatesSection(
                        state = state,
                        onUpdateRate = adminViewModel::updateExchangeRate
                    )
                    AdminSection.REPORTS -> AdminReportsSection(
                        state = state,
                        onBuildCsv = adminViewModel::buildTransactionsCsv
                    )
                    AdminSection.SETTINGS -> AdminSettingsSection(
                        state = state,
                        onSaveSettings = adminViewModel::saveSystemSettings
                    )
                    AdminSection.SUPPORT -> AdminSupportSection(
                        state = state,
                        onReplyTicket = adminViewModel::replyTicket
                    )
                    AdminSection.ADMINS_ROLES -> AdminRolesAndAuditSection(
                        state = state,
                        onSwitchRole = adminViewModel::switchRole,
                        onAddStaff = adminViewModel::addStaffMember,
                        onToggleStaff2FA = adminViewModel::toggleStaff2FA
                    )
                }
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideTablet = maxWidth >= 840.dp
        if (isWideTablet) {
            PermanentNavigationDrawer(
                drawerContent = {
                    PermanentDrawerSheet(
                        modifier = Modifier.width(260.dp),
                        drawerContainerColor = MaterialTheme.colorScheme.surface
                    ) {
                        drawerContent()
                    }
                }
            ) {
                mainBody(false)
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        modifier = Modifier.width(276.dp),
                        drawerContainerColor = MaterialTheme.colorScheme.surface
                    ) {
                        drawerContent()
                    }
                }
            ) {
                mainBody(true)
            }
        }
    }

    if (showAlertsSheet) {
        ModalBottomSheet(onDismissRequest = { showAlertsSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("اعلان‌های لحظه‌ای مدیریت", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                state.alerts.forEach { alert ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (alert.severityHigh) ext.errorContainerSoft else ext.warningContainer,
                        border = BorderStroke(1.dp, GoldSecondary.copy(alpha = 0.25f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(alert.title, fontWeight = FontWeight.Bold)
                                Text(alert.timeLabel, style = MaterialTheme.typography.labelSmall)
                            }
                            Text(alert.description, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
