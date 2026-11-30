package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.PromoBannerEntity
import com.example.localization.LocalAppStrings
import com.example.localization.stringsFor
import com.example.model.BannerActionType
import com.example.model.BannerInternalDestination
import com.example.model.BannerPolicy
import com.example.model.CurrencyCode
import com.example.model.DepositSlipPurpose
import com.example.model.DigitalServiceCategory
import com.example.ui.admin.AdminPanelRoot
import com.example.ui.components.BaghlanLineIcons
import com.example.ui.components.LiveOrderNotificationBanner
import com.example.ui.components.PinLockOverlay
import com.example.ui.screens.AgentScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.AutoOrderResultScreen
import com.example.ui.screens.BaghlanSplashScreen
import com.example.ui.screens.BrandKitScreen
import com.example.ui.screens.DepositSlipScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ServicesScreen
import com.example.ui.screens.TransferScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.BaghlanPayTheme
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldPrimary
import com.example.viewmodel.AdminViewModel
import com.example.viewmodel.BaghlanViewModel

object Routes {
    const val HOME = "home"
    const val WALLET = "wallet"
    const val SERVICES = "services"
    const val AGENTS = "agents"
    const val PROFILE = "profile"
    const val TRANSFER = "transfer"
    const val BRAND_KIT = "brand_kit"
    const val DEPOSIT_SLIP_PATTERN = "deposit_slip?currency={currency}&purpose={purpose}&orderCode={orderCode}&amount={amount}&history={history}"
    const val AUTO_ORDER_RESULT_PATTERN = "auto_order_result/{orderId}"

    fun autoOrderResult(orderId: Long): String = "auto_order_result/$orderId"

    fun depositSlip(
        currency: CurrencyCode = CurrencyCode.IRT,
        purpose: DepositSlipPurpose = DepositSlipPurpose.WALLET_TOPUP,
        orderCode: String = "",
        amount: String = "",
        showHistory: Boolean = false
    ): String = "deposit_slip?currency=${currency.code}&purpose=${purpose.name}&orderCode=$orderCode&amount=$amount&history=$showHistory"
}

private data class BottomTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun BaghlanPayApp(
    viewModel: BaghlanViewModel,
    adminViewModel: AdminViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = remember(state.prefs.language) { stringsFor(state.prefs.language) }
    val layoutDirection = state.prefs.language.layoutDirection
    var isAdminMode by remember { mutableStateOf(false) }
    var showSplash by remember { mutableStateOf(true) }

    CompositionLocalProvider(
        LocalAppStrings provides strings,
        LocalLayoutDirection provides layoutDirection
    ) {
        BaghlanPayTheme(darkTheme = state.prefs.darkMode) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (isAdminMode) {
                    AdminPanelRoot(
                        adminViewModel = adminViewModel,
                        darkMode = state.prefs.darkMode,
                        onToggleDarkMode = viewModel::setDarkMode,
                        onExitAdmin = { isAdminMode = false }
                    )
                } else if (!state.prefs.isLoggedIn) {
                    AuthScreen(
                        currentLanguage = state.prefs.language,
                        existingUsernames = state.registeredUsernames,
                        onSelectLanguage = viewModel::setLanguage,
                        onAuthSuccess = viewModel::login,
                        onRegisterSuccess = viewModel::register,
                        onOpenAdmin = { isAdminMode = true }
                    )
                } else if (state.prefs.pinEnabled && !state.isPinUnlocked) {
                    PinLockOverlay(onVerifyPin = viewModel::unlockPin)
                } else {
                    MainSignedInShell(
                        viewModel = viewModel,
                        onOpenAdmin = { isAdminMode = true }
                    )
                }

                LiveOrderNotificationBanner(
                    banner = state.liveBanner,
                    onDismiss = viewModel::dismissBanner,
                    modifier = Modifier.align(Alignment.TopCenter)
                )

                AnimatedVisibility(
                    visible = showSplash,
                    exit = fadeOut()
                ) {
                    BaghlanSplashScreen(
                        onFinished = { showSplash = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun MainSignedInShell(
    viewModel: BaghlanViewModel,
    onOpenAdmin: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    var openConverterOnWallet by remember { mutableStateOf(false) }
    var rebuyProductId by remember { mutableStateOf<String?>(null) }
    var rebuyRecipient by remember { mutableStateOf<String?>(null) }

    val tabs = remember(strings) {
        listOf(
            BottomTab(Routes.HOME, strings.navHome, BaghlanLineIcons.Home, BaghlanLineIcons.Home),
            BottomTab(Routes.WALLET, strings.navWallet, BaghlanLineIcons.Wallet, BaghlanLineIcons.Wallet),
            BottomTab(Routes.SERVICES, strings.navServices, BaghlanLineIcons.Services, BaghlanLineIcons.Services),
            BottomTab(Routes.AGENTS, strings.navAgents, BaghlanLineIcons.Agents, BaghlanLineIcons.Agents),
            BottomTab(Routes.PROFILE, strings.navProfile, BaghlanLineIcons.Profile, BaghlanLineIcons.Profile)
        )
    }

    val isFullScreenSubRoute = currentDestination?.route == Routes.TRANSFER ||
        currentDestination?.route == Routes.BRAND_KIT ||
        currentDestination?.route?.startsWith("deposit_slip") == true ||
        currentDestination?.route?.startsWith("auto_order_result") == true

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun handlePromoBannerClick(banner: PromoBannerEntity) {
        viewModel.recordBannerClick(banner.id)
        when (BannerPolicy.parseActionType(banner.actionType)) {
            BannerActionType.PRODUCT -> {
                rebuyProductId = banner.actionTarget
                rebuyRecipient = ""
                viewModel.selectServiceCategory(DigitalServiceCategory.ALL)
                navigateTab(Routes.SERVICES)
            }
            BannerActionType.INTERNAL_SCREEN -> {
                when (banner.actionTarget) {
                    BannerInternalDestination.TRANSFER.code -> navController.navigate(Routes.TRANSFER)
                    BannerInternalDestination.SERVICES_INTERNET.code -> {
                        viewModel.selectServiceCategory(DigitalServiceCategory.AF_INTERNET)
                        navigateTab(Routes.SERVICES)
                    }
                    BannerInternalDestination.SERVICES_GAMING.code -> {
                        viewModel.selectServiceCategory(DigitalServiceCategory.PUBG_UC)
                        navigateTab(Routes.SERVICES)
                    }
                    BannerInternalDestination.WALLET_CONVERT.code -> {
                        openConverterOnWallet = true
                        navigateTab(Routes.WALLET)
                    }
                    BannerInternalDestination.DEPOSIT_SLIP.code -> navController.navigate(Routes.depositSlip())
                    BannerInternalDestination.AGENTS.code -> navigateTab(Routes.AGENTS)
                    else -> navigateTab(Routes.SERVICES)
                }
            }
            BannerActionType.EXTERNAL_URL -> {
                val url = banner.actionTarget.trim()
                if (url.startsWith("http://") || url.startsWith("https://")) {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    }
                }
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail && !isFullScreenSubRoute) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        tabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTab(tab.route) },
                                modifier = Modifier.testTag("nav_${tab.route}"),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = if (state.prefs.darkMode) EmeraldBright else EmeraldPrimary,
                                    selectedTextColor = if (state.prefs.darkMode) EmeraldBright else EmeraldPrimary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && !isFullScreenSubRoute) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        tabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTab(tab.route) },
                                modifier = Modifier.testTag("rail_${tab.route}"),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)
                    ) {
                        composable(Routes.HOME) {
                            HomeScreen(
                                state = state,
                                onSelectDisplayCurrency = viewModel::setDisplayCurrency,
                                onToggleHideBalances = viewModel::toggleHideBalances,
                                onNavigateTransfer = { navController.navigate(Routes.TRANSFER) },
                                onNavigateWallet = { openConverter ->
                                    openConverterOnWallet = openConverter
                                    navigateTab(Routes.WALLET)
                                },
                                onNavigateServices = { category ->
                                    viewModel.selectServiceCategory(category)
                                    navigateTab(Routes.SERVICES)
                                },
                                onPromoBannerClick = ::handlePromoBannerClick
                            )
                        }

                        composable(Routes.WALLET) {
                            WalletScreen(
                                state = state,
                                openConverterInitially = openConverterOnWallet,
                                onConsumeOpenConverter = { openConverterOnWallet = false },
                                onDeposit = viewModel::deposit,
                                onWithdraw = viewModel::withdraw,
                                onConvert = viewModel::convertCurrency,
                                onOpenDepositSlip = { cur, showHistory ->
                                    navController.navigate(
                                        Routes.depositSlip(
                                            currency = cur,
                                            purpose = DepositSlipPurpose.WALLET_TOPUP,
                                            showHistory = showHistory
                                        )
                                    )
                                },
                                onPromoBannerClick = ::handlePromoBannerClick
                            )
                        }

                        composable(Routes.SERVICES) {
                            ServicesScreen(
                                state = state,
                                rebuyProductId = rebuyProductId,
                                rebuyRecipient = rebuyRecipient,
                                onConsumeRebuy = {
                                    rebuyProductId = null
                                    rebuyRecipient = null
                                },
                                onSelectCategory = { viewModel.selectServiceCategory(it) },
                                onSelectOperator = viewModel::selectOperatorFilter,
                                onPurchaseAutoProduct = viewModel::purchaseAutoProduct,
                                onOpenOrderResult = { orderId ->
                                    navController.navigate(Routes.autoOrderResult(orderId))
                                },
                                onPromoBannerClick = ::handlePromoBannerClick
                            )
                        }

                        composable(Routes.AGENTS) {
                            AgentScreen(
                                state = state,
                                onNewCustomerOrder = { navController.navigate(Routes.TRANSFER) },
                                onAddSubAgent = viewModel::addSubAgent,
                                onPromoBannerClick = ::handlePromoBannerClick
                            )
                        }

                        composable(Routes.PROFILE) {
                            ProfileScreen(
                                state = state,
                                onSelectTier = viewModel::setAccountTier,
                                onSelectLanguage = viewModel::setLanguage,
                                onToggleDarkMode = viewModel::setDarkMode,
                                onToggleNotifications = viewModel::setNotificationsEnabled,
                                onToggleFingerprint = viewModel::setBiometricEnabled,
                                onTogglePin = viewModel::setPinEnabled,
                                onSendSupportMessage = viewModel::sendSupportMessage,
                                onOpenBrandKit = { navController.navigate(Routes.BRAND_KIT) },
                                onOpenAdmin = onOpenAdmin,
                                onLogout = viewModel::logout
                            )
                        }

                        composable(Routes.BRAND_KIT) {
                            BrandKitScreen(onBack = { navController.popBackStack() })
                        }

                        composable(Routes.TRANSFER) {
                            TransferScreen(
                                state = state,
                                onBack = { navController.popBackStack() },
                                onConfirmTransfer = viewModel::sendTransfer,
                                onOpenDepositSlip = { cur, amt, ref ->
                                    navController.navigate(
                                        Routes.depositSlip(
                                            currency = cur,
                                            purpose = DepositSlipPurpose.REMITTANCE_PAYMENT,
                                            orderCode = ref,
                                            amount = amt
                                        )
                                    )
                                }
                            )
                        }

                        composable(
                            route = Routes.DEPOSIT_SLIP_PATTERN,
                            arguments = listOf(
                                navArgument("currency") { type = NavType.StringType; defaultValue = CurrencyCode.IRT.code },
                                navArgument("purpose") { type = NavType.StringType; defaultValue = DepositSlipPurpose.WALLET_TOPUP.name },
                                navArgument("orderCode") { type = NavType.StringType; defaultValue = "" },
                                navArgument("amount") { type = NavType.StringType; defaultValue = "" },
                                navArgument("history") { type = NavType.BoolType; defaultValue = false }
                            )
                        ) { entry ->
                            val curCode = entry.arguments?.getString("currency") ?: CurrencyCode.IRT.code
                            val purposeName = entry.arguments?.getString("purpose") ?: DepositSlipPurpose.WALLET_TOPUP.name
                            val orderCode = entry.arguments?.getString("orderCode") ?: ""
                            val amount = entry.arguments?.getString("amount") ?: ""
                            val showHistory = entry.arguments?.getBoolean("history") ?: false

                            DepositSlipScreen(
                                state = state,
                                initialCurrency = CurrencyCode.fromCode(curCode),
                                initialPurpose = DepositSlipPurpose.entries.firstOrNull { it.name == purposeName }
                                    ?: DepositSlipPurpose.WALLET_TOPUP,
                                initialOrderCode = orderCode,
                                initialAmountRaw = amount,
                                startInHistory = showHistory,
                                onBack = { navController.popBackStack() },
                                onSubmitSlip = viewModel::submitDepositSlip
                            )
                        }

                        composable(
                            route = Routes.AUTO_ORDER_RESULT_PATTERN,
                            arguments = listOf(navArgument("orderId") { type = NavType.LongType })
                        ) { entry ->
                            val orderId = entry.arguments?.getLong("orderId") ?: -1L
                            val order = state.autoOrders.firstOrNull { it.id == orderId }
                            AutoOrderResultScreen(
                                order = order,
                                onBack = { navController.popBackStack() },
                                onRetryOrder = viewModel::retryAutoOrder,
                                onBuyAgain = { prodId, recipient ->
                                    rebuyProductId = prodId
                                    rebuyRecipient = recipient
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
