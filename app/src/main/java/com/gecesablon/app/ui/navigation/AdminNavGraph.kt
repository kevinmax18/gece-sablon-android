package com.gecesablon.app.ui.navigation

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.gecesablon.app.core.di.AppContainer
import com.gecesablon.app.core.util.DataSourceKey
import com.gecesablon.app.ui.account.AccountViewModel
import com.gecesablon.app.ui.components.NotificationPermissionRequester
import com.gecesablon.app.ui.components.RefreshOnResumeEffect
import com.gecesablon.app.ui.admin.AdminAccountScreen
import com.gecesablon.app.ui.admin.AdminDashboardScreen
import com.gecesablon.app.ui.admin.AdminDashboardViewModel
import com.gecesablon.app.ui.admin.stock.AdminStockFormScreen
import com.gecesablon.app.ui.admin.stock.AdminStockFormViewModel
import com.gecesablon.app.ui.admin.stock.AdminStockScreen
import com.gecesablon.app.ui.admin.stock.AdminStockViewModel
import com.gecesablon.app.ui.staff.StaffOrderFilter
import com.gecesablon.app.ui.staff.StaffOrdersScreen
import com.gecesablon.app.ui.staff.StaffOrdersViewModel
import com.gecesablon.app.ui.staff.StaffProcessScreen
import com.gecesablon.app.ui.staff.StaffProcessViewModel

/**
 * NavGraph untuk alur peran Admin Workshop:
 * - Tab Beranda, Pesanan, Proses, Akun
 * - Sub-rute: Stok (Daftar & Form)
 * Pesanan Manual sekarang didaftarkan di level AppNavHost melalui staffOrderRoutes
 * dengan rute bersama Routes.STAFF_MANUAL_ORDER (dapat diakses Admin & Owner).
 */
fun NavGraphBuilder.adminNavGraph(
    appContainer: AppContainer,
    navController: NavHostController,
    accountViewModel: AccountViewModel,
    onNavigateTab: (String) -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onLogout: () -> Unit
) {
    navigation(startDestination = Routes.ADMIN_HOME, route = Routes.ADMIN_ROOT) {
        composable(Routes.ADMIN_HOME) {
            val unreadCount by appContainer.notificationRepository.unreadCount.collectAsState()
            LaunchedEffect(Unit) {
                appContainer.notificationRepository.refreshUnreadCount()
            }
            val dashboardViewModel: AdminDashboardViewModel = viewModel(
                factory = AdminDashboardViewModel.factory(
                    orderRepository = appContainer.orderRepository,
                    stockRepository = appContainer.stockRepository,
                    sessionStore = appContainer.sessionStore
                )
            )
            RefreshOnResumeEffect(
                refreshManager = appContainer.dataRefreshManager,
                DataSourceKey.ORDERS,
                DataSourceKey.STOCK,
                onRefresh = { dashboardViewModel.loadDashboardData(isRefresh = true) }
            )
            AdminDashboardScreen(
                viewModel = dashboardViewModel,
                onNavigateToCreateManualOrder = {
                    // Pindah ke rute Staff Bersama (Tahap 6A)
                    navController.navigate(Routes.STAFF_MANUAL_ORDER)
                },
                onNavigateToOrders = { filter ->
                    onNavigateTab(Routes.adminOrdersRoute(filter))
                },
                onNavigateToStock = { lowStock ->
                    navController.navigate(Routes.adminStockRoute(lowStock))
                },
                onNavigateToOrderDetail = { orderId ->
                    navController.navigate(Routes.staffOrderDetailRoute(orderId))
                },
                onNavigateToAccount = {
                    onNavigateTab(Routes.ADMIN_ACCOUNT)
                },
                onNavigateToProducts = {
                    navController.navigate(Routes.STAFF_PRODUCTS)
                },
                onNavigateToWelcomeSlides = {
                    navController.navigate(Routes.STAFF_WELCOME_SLIDES)
                },
                onNavigateToWorkshopContact = {
                    navController.navigate(Routes.STAFF_WORKSHOP_CONTACT)
                },
                notificationUnreadCount = unreadCount,
                onNotificationClick = {
                    navController.navigate(Routes.NOTIFICATIONS)
                }
            )
            NotificationPermissionRequester(
                sessionStore = appContainer.sessionStore,
                enabled = true
            )
        }
        composable(
            route = Routes.ADMIN_ORDERS_WITH_FILTER,
            arguments = listOf(
                navArgument("filter") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val unreadCount by appContainer.notificationRepository.unreadCount.collectAsState()
            val filterArg = backStackEntry.arguments?.getString("filter")
            val targetFilter = StaffOrderFilter.entries.firstOrNull { it.name == filterArg } ?: StaffOrderFilter.SEMUA
            val ordersViewModel: StaffOrdersViewModel = viewModel(
                factory = StaffOrdersViewModel.factory(
                    orderRepository = appContainer.orderRepository,
                    sessionStore = appContainer.sessionStore
                )
            )
            LaunchedEffect(targetFilter) {
                ordersViewModel.onFilterSelected(targetFilter)
            }
            RefreshOnResumeEffect(
                refreshManager = appContainer.dataRefreshManager,
                DataSourceKey.ORDERS,
                onRefresh = { ordersViewModel.loadOrders(isRefresh = true) }
            )
            StaffOrdersScreen(
                viewModel = ordersViewModel,
                onNavigateToDetail = { orderId ->
                    navController.navigate(Routes.staffOrderDetailRoute(orderId))
                },
                onNavigateToAccount = {
                    onNavigateTab(Routes.ADMIN_ACCOUNT)
                },
                notificationUnreadCount = unreadCount,
                onNotificationClick = {
                    navController.navigate(Routes.NOTIFICATIONS)
                }
            )
        }
        composable(Routes.ADMIN_PROCESS) {
            val unreadCount by appContainer.notificationRepository.unreadCount.collectAsState()
            val processViewModel: StaffProcessViewModel = viewModel(
                factory = StaffProcessViewModel.factory(
                    orderRepository = appContainer.orderRepository,
                    sessionStore = appContainer.sessionStore
                )
            )
            RefreshOnResumeEffect(
                refreshManager = appContainer.dataRefreshManager,
                DataSourceKey.ORDERS,
                onRefresh = { processViewModel.loadProcessOrders(isRefresh = true) }
            )
            StaffProcessScreen(
                viewModel = processViewModel,
                onNavigateToDetail = { orderId ->
                    navController.navigate(Routes.staffOrderDetailRoute(orderId))
                },
                onNavigateToAccount = {
                    onNavigateTab(Routes.ADMIN_ACCOUNT)
                },
                notificationUnreadCount = unreadCount,
                onNotificationClick = {
                    navController.navigate(Routes.NOTIFICATIONS)
                }
            )
        }
        composable(Routes.ADMIN_ACCOUNT) {
            AdminAccountScreen(
                viewModel = accountViewModel,
                onNavigateToChangePassword = {
                    navController.navigate(Routes.CHANGE_PASSWORD)
                },
                onNavigateToSettings = onNavigateToSettings,
                onNavigateToAbout = onNavigateToAbout,
                onLogout = onLogout,
                onNavigateToEditProfile = {
                    navController.navigate(Routes.EDIT_PROFILE)
                },
                onNavigateToActiveSessions = {
                    navController.navigate(Routes.ACTIVE_SESSIONS)
                },
                onNavigateToManageProducts = {
                    navController.navigate(Routes.STAFF_PRODUCTS)
                },
                onNavigateToWorkshopContact = {
                    navController.navigate(Routes.STAFF_WORKSHOP_CONTACT)
                },
                onNavigateToWelcomeSlides = {
                    navController.navigate(Routes.STAFF_WELCOME_SLIDES)
                }
            )
        }

        // Sub-rute: Kelola Stok (Daftar)
        composable(
            route = Routes.ADMIN_STOCK_WITH_FILTER,
            arguments = listOf(
                navArgument("lowStock") {
                    type = NavType.BoolType
                    defaultValue = false
                }
            )
        ) { backStackEntry ->
            val lowStock = backStackEntry.arguments?.getBoolean("lowStock") ?: false
            val stockViewModel: AdminStockViewModel = viewModel(
                factory = AdminStockViewModel.factory(
                    stockRepository = appContainer.stockRepository,
                    sessionStore = appContainer.sessionStore
                )
            )
            LaunchedEffect(lowStock) {
                stockViewModel.onLowStockFilterChanged(lowStock)
            }
            RefreshOnResumeEffect(
                refreshManager = appContainer.dataRefreshManager,
                DataSourceKey.STOCK,
                onRefresh = { stockViewModel.loadStock(isRefresh = true) }
            )
            AdminStockScreen(
                viewModel = stockViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAdd = { navController.navigate(Routes.adminStockFormRoute()) },
                onNavigateToEdit = { stockId -> navController.navigate(Routes.adminStockFormRoute(stockId)) }
            )
        }

        // Sub-rute: Form Tambah / Ubah Stok
        composable(
            route = Routes.ADMIN_STOCK_FORM,
            arguments = listOf(
                navArgument("stockId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val stockId = backStackEntry.arguments?.getString("stockId")
            val formViewModel: AdminStockFormViewModel = viewModel(
                factory = AdminStockFormViewModel.factory(
                    stockId = stockId,
                    stockRepository = appContainer.stockRepository,
                    sessionStore = appContainer.sessionStore
                )
            )
            AdminStockFormScreen(
                viewModel = formViewModel,
                onNavigateBack = { navController.popBackStack() },
                onSuccess = { navController.popBackStack() }
            )
        }
    }
}
