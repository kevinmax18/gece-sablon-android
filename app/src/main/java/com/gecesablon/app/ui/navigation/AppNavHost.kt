package com.gecesablon.app.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.gecesablon.app.core.di.AppContainer
import com.gecesablon.app.core.util.DataSourceKey
import com.gecesablon.app.core.util.PushNavigationDestination
import com.gecesablon.app.core.util.PushNotificationPayloadParser
import com.gecesablon.app.core.util.PushTapData
import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.model.Role
import com.gecesablon.app.data.model.Session
import com.gecesablon.app.ui.about.AboutScreen
import com.gecesablon.app.ui.account.AccountViewModel
import com.gecesablon.app.ui.auth.AuthFlowHolder
import com.gecesablon.app.ui.auth.ChangePasswordScreen
import com.gecesablon.app.ui.auth.ChangePasswordViewModel
import com.gecesablon.app.ui.auth.ForgotPasswordScreen
import com.gecesablon.app.ui.auth.ForgotPasswordViewModel
import com.gecesablon.app.ui.auth.LoginScreen
import com.gecesablon.app.ui.auth.LoginViewModel
import com.gecesablon.app.ui.auth.RegisterScreen
import com.gecesablon.app.ui.auth.RegisterViewModel
import com.gecesablon.app.ui.auth.ResetPasswordScreen
import com.gecesablon.app.ui.auth.ResetPasswordViewModel
import com.gecesablon.app.ui.auth.VerifyEmailScreen
import com.gecesablon.app.ui.auth.VerifyEmailViewModel
import com.gecesablon.app.ui.components.AppBottomBar
import com.gecesablon.app.ui.components.RefreshOnResumeEffect
import com.gecesablon.app.ui.customer.color.AllColorsScreen
import com.gecesablon.app.ui.customer.color.AllColorsViewModel
import com.gecesablon.app.ui.notification.NotificationScreen
import com.gecesablon.app.ui.notification.NotificationViewModel
import com.gecesablon.app.ui.onboarding.OnboardingScreen
import com.gecesablon.app.ui.owner.product.OwnerProductFormScreen
import com.gecesablon.app.ui.owner.product.OwnerProductFormViewModel
import com.gecesablon.app.ui.owner.product.OwnerProductsScreen
import com.gecesablon.app.ui.owner.product.OwnerProductsViewModel
import com.gecesablon.app.ui.settings.ActiveSessionsScreen
import com.gecesablon.app.ui.settings.ActiveSessionsViewModel
import com.gecesablon.app.ui.settings.EditProfileScreen
import com.gecesablon.app.ui.settings.EditProfileViewModel
import com.gecesablon.app.ui.settings.SettingsScreen
import com.gecesablon.app.ui.settings.SettingsViewModel
import com.gecesablon.app.ui.splash.SplashScreen
import com.gecesablon.app.ui.staff.WelcomeSlidesManageScreen
import com.gecesablon.app.ui.staff.WelcomeSlidesManageViewModel
import com.gecesablon.app.ui.staff.WorkshopContactEditScreen
import com.gecesablon.app.ui.staff.WorkshopContactEditViewModel
import com.gecesablon.app.ui.welcome.WelcomeScreen
import kotlinx.coroutines.launch

/**
 * Host navigasi utama aplikasi yang mengatur navigasi berbasis autentikasi,
 * layar awal, dan NavGraph tiap peran (Pelanggan, Admin, Owner).
 */
@Composable
fun AppNavHost(
    appContainer: AppContainer,
    pendingPushTap: PushTapData? = null,
    onPushTapConsumed: () -> Unit = {},
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Pantau sesi saat ini untuk menentukan apakah pengguna dalam mode tamu
    val currentSession by appContainer.sessionStore.session.collectAsState(initial = null)
    val isGuest = currentSession == null
    val coroutineScope = rememberCoroutineScope()
    val authFlowHolder = remember { AuthFlowHolder() }

    LaunchedEffect(appContainer) {
        appContainer.sessionExpiredEvents.collect {
            appContainer.pushTokenManager.unregisterCurrentToken(bestEffortRemote = false)
            appContainer.authRepository.clearProfile()
            appContainer.notificationRepository.clear()
            navController.navigate(Routes.loginRoute()) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    LaunchedEffect(currentSession?.userId) {
        if (currentSession == null) {
            appContainer.authRepository.clearProfile()
            appContainer.notificationRepository.clear()
        } else {
            appContainer.authRepository.getProfile()
            appContainer.pushTokenManager.registerCurrentTokenIfAllowed()
        }
    }

    LaunchedEffect(pendingPushTap, currentRoute, currentSession?.role) {
        val tap = pendingPushTap ?: return@LaunchedEffect
        if (currentRoute == null || currentRoute == Routes.SPLASH) return@LaunchedEffect
        val destination = PushNotificationPayloadParser.resolveDestination(
            role = currentSession?.role,
            tap = tap
        )
        when (destination) {
            PushNavigationDestination.Login -> {
                navController.navigate(Routes.loginRoute()) {
                    launchSingleTop = true
                }
            }
            PushNavigationDestination.Notifications -> {
                navController.navigate(Routes.NOTIFICATIONS) {
                    launchSingleTop = true
                }
            }
            is PushNavigationDestination.CustomerOrderDetail -> {
                navController.navigate(Routes.orderDetailRoute(destination.orderId)) {
                    launchSingleTop = true
                }
            }
            is PushNavigationDestination.StaffOrderDetail -> {
                navController.navigate(Routes.staffOrderDetailRoute(destination.orderId)) {
                    launchSingleTop = true
                }
            }
            PushNavigationDestination.StaffStock -> {
                navController.navigate(Routes.ADMIN_STOCK) {
                    launchSingleTop = true
                }
            }
        }
        onPushTapConsumed()
    }

    // ViewModel bersama untuk pengelolaan profil/akun dan logout
    val accountViewModel: AccountViewModel = viewModel(
        factory = AccountViewModel.factory(
            authRepository = appContainer.authRepository,
            sessionStore = appContainer.sessionStore,
            pushTokenManager = appContainer.pushTokenManager
        )
    )

    val isCustomerTab = BottomNavItems.customerItems.any {
        currentRoute == it.route || currentRoute?.startsWith("${it.route}?") == true
    }
    val isAdminTab = BottomNavItems.adminItems.any {
        currentRoute == it.route || currentRoute?.startsWith("${it.route}?") == true
    }
    val isOwnerTab = BottomNavItems.ownerItems.any {
        currentRoute == it.route || currentRoute?.startsWith("${it.route}?") == true
    }

    fun navigateTab(targetRoute: String, startDestination: String) {
        val baseCurrent = currentRoute?.substringBefore('?')
        val baseTarget = targetRoute.substringBefore('?')
        if (baseCurrent == baseTarget && !targetRoute.contains('?')) return
        navController.navigate(targetRoute) {
            popUpTo(startDestination) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = !targetRoute.contains('?')
        }
    }

    /**
     * Menangani navigasi setelah login atau register berhasil:
     * - Role CUSTOMER:
     *   - jika redirect "product" dan productId valid di repository -> kembali ke Detail Produk.
     *   - jika ada redirect "order", kembali ke tab Pesan di CustomerNavGraph.
     *   - jika tidak, masuk CustomerNavGraph dari awal (bersihkan Welcome).
     * - Role ADMIN / OWNER: abaikan redirect dan bersihkan seluruh back stack.
     */
    fun handleAuthSuccess(session: Session, redirect: String?, productId: String?) {
        val safeRedirect = if (redirect != null && redirect in Routes.VALID_REDIRECTS) redirect else null
        when (session.role) {
            Role.CUSTOMER -> {
                if (safeRedirect == "product" && !productId.isNullOrBlank()) {
                    coroutineScope.launch {
                        val productResult = appContainer.productRepository.getProductById(productId)
                        if (productResult is Resource.Success) {
                            val hasProductDetail = runCatching {
                                navController.getBackStackEntry(Routes.CUSTOMER_PRODUCT_DETAIL)
                            }.isSuccess
                            navController.navigate(Routes.productDetailRoute(productId)) {
                                if (hasProductDetail) {
                                    popUpTo(Routes.CUSTOMER_PRODUCT_DETAIL) { inclusive = true }
                                } else {
                                    popUpTo(0) { inclusive = true }
                                }
                                launchSingleTop = true
                            }
                        } else {
                            navController.navigate(Routes.CUSTOMER_ROOT) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    }
                } else if (safeRedirect == "order") {
                    navController.navigate(Routes.CUSTOMER_ORDER) {
                        popUpTo(Routes.CUSTOMER_HOME) {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                } else {
                    navController.navigate(Routes.CUSTOMER_ROOT) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
            Role.ADMIN -> {
                navController.navigate(Routes.ADMIN_ROOT) {
                    popUpTo(0) { inclusive = true }
                }
            }
            Role.OWNER -> {
                navController.navigate(Routes.OWNER_ROOT) {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }

    val handleLogout: () -> Unit = {
        navController.navigate(Routes.WELCOME) {
            popUpTo(0) { inclusive = true }
        }
    }

    val handleNavigateToAbout: () -> Unit = {
        navController.navigate(Routes.ABOUT)
    }

    val handleNavigateToSettings: () -> Unit = {
        navController.navigate(Routes.SETTINGS)
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            when {
                isCustomerTab -> {
                    AppBottomBar(
                        items = BottomNavItems.customerItems,
                        currentRoute = currentRoute,
                        onItemSelected = { item ->
                            if (item.route == Routes.CUSTOMER_ORDER && isGuest) {
                                // Tamu klik tab Pesan -> Buka Login, tab tidak berpindah
                                navController.navigate(Routes.loginRoute("order"))
                            } else {
                                navigateTab(item.route, Routes.CUSTOMER_HOME)
                            }
                        }
                    )
                }
                isAdminTab -> {
                    AppBottomBar(
                        items = BottomNavItems.adminItems,
                        currentRoute = currentRoute,
                        onItemSelected = { item ->
                            navigateTab(item.route, Routes.ADMIN_HOME)
                        }
                    )
                }
                isOwnerTab -> {
                    AppBottomBar(
                        items = BottomNavItems.ownerItems,
                        currentRoute = currentRoute,
                        onItemSelected = { item ->
                            navigateTab(item.route, Routes.OWNER_HOME)
                        }
                    )
                }
                else -> {
                    // AppBottomBar tidak ditampilkan di Splash, Onboarding, Welcome, Login, Register, Profile, dan About
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            // 1. Splash Screen
            composable(Routes.SPLASH) {
                SplashScreen(
                    sessionStore = appContainer.sessionStore,
                    onNavigateToCustomer = {
                        navController.navigate(Routes.CUSTOMER_ROOT) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    },
                    onNavigateToAdmin = {
                        navController.navigate(Routes.ADMIN_ROOT) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    },
                    onNavigateToOwner = {
                        navController.navigate(Routes.OWNER_ROOT) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    },
                    onNavigateToOnboarding = {
                        navController.navigate(Routes.ONBOARDING) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    },
                    onNavigateToWelcome = {
                        navController.navigate(Routes.WELCOME) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    }
                )
            }

            // 2. Onboarding Screen
            composable(Routes.ONBOARDING) {
                OnboardingScreen(
                    sessionStore = appContainer.sessionStore,
                    onFinishOnboarding = {
                        navController.navigate(Routes.WELCOME) {
                            popUpTo(Routes.ONBOARDING) { inclusive = true }
                        }
                    },
                    onNavigateToLogin = {
                        navController.navigate(Routes.WELCOME) {
                            popUpTo(Routes.ONBOARDING) { inclusive = true }
                        }
                        navController.navigate(Routes.loginRoute())
                    }
                )
            }

            // 3. Welcome Screen
            composable(Routes.WELCOME) {
                WelcomeScreen(
                    onNavigateToLogin = {
                        navController.navigate(Routes.loginRoute())
                    },
                    onNavigateToRegister = {
                        navController.navigate(Routes.registerRoute())
                    },
                    onExploreAsGuest = {
                        navController.navigate(Routes.CUSTOMER_ROOT) {
                            popUpTo(Routes.WELCOME) { inclusive = true }
                        }
                    },
                    onNavigateToAbout = handleNavigateToAbout,
                    welcomeSlideRepository = appContainer.welcomeSlideRepository
                )
            }

            // 4. Layar Login & Register
            composable(
                route = Routes.LOGIN_WITH_REDIRECT,
                arguments = listOf(
                    navArgument("redirect") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    },
                    navArgument("productId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) {
                val loginViewModel: LoginViewModel = viewModel(
                    factory = LoginViewModel.factory(
                        authRepository = appContainer.authRepository,
                        sessionStore = appContainer.sessionStore,
                        authFlowHolder = authFlowHolder
                    )
                )
                LoginScreen(
                    viewModel = loginViewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onNavigateToRegister = { redirect, productId ->
                        navController.navigate(Routes.registerRoute(redirect, productId)) {
                            popUpTo(Routes.LOGIN_WITH_REDIRECT) { inclusive = true }
                        }
                    },
                    onNavigateToForgotPassword = {
                        navController.navigate(Routes.FORGOT_PASSWORD)
                    },
                    onNavigateToVerifyEmail = {
                        navController.navigate(Routes.VERIFY_EMAIL)
                    },
                    onExploreAsGuest = {
                        navController.navigate(Routes.CUSTOMER_ROOT) {
                            popUpTo(Routes.WELCOME) { inclusive = true }
                        }
                    },
                    onLoginSuccess = { session, redirect, productId ->
                        handleAuthSuccess(session, redirect, productId)
                    }
                )
            }

            composable(
                route = Routes.REGISTER_WITH_REDIRECT,
                arguments = listOf(
                    navArgument("redirect") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    },
                    navArgument("productId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) {
                val registerViewModel: RegisterViewModel = viewModel(
                    factory = RegisterViewModel.factory(
                        authRepository = appContainer.authRepository,
                        authFlowHolder = authFlowHolder
                    )
                )
                RegisterScreen(
                    viewModel = registerViewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onNavigateToLogin = { redirect, productId ->
                        navController.navigate(Routes.loginRoute(redirect, productId)) {
                            popUpTo(Routes.REGISTER_WITH_REDIRECT) { inclusive = true }
                        }
                    },
                    onNavigateToVerifyEmail = {
                        navController.navigate(Routes.VERIFY_EMAIL)
                    }
                )
            }

            composable(Routes.VERIFY_EMAIL) {
                val verifyViewModel: VerifyEmailViewModel = viewModel(
                    factory = VerifyEmailViewModel.factory(
                        authRepository = appContainer.authRepository,
                        authFlowHolder = authFlowHolder
                    )
                )
                VerifyEmailScreen(
                    viewModel = verifyViewModel,
                    onNavigateBack = {
                        authFlowHolder.clearSensitiveData()
                        navController.popBackStack()
                    },
                    onVerifiedSuccess = {
                        navController.navigate(Routes.loginRoute()) {
                            popUpTo(Routes.LOGIN_WITH_REDIRECT) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Routes.FORGOT_PASSWORD) {
                val forgotViewModel: ForgotPasswordViewModel = viewModel(
                    factory = ForgotPasswordViewModel.factory(
                        authRepository = appContainer.authRepository,
                        authFlowHolder = authFlowHolder
                    )
                )
                ForgotPasswordScreen(
                    viewModel = forgotViewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onNavigateToResetPassword = {
                        navController.navigate(Routes.RESET_PASSWORD)
                    }
                )
            }

            composable(Routes.RESET_PASSWORD) {
                val resetViewModel: ResetPasswordViewModel = viewModel(
                    factory = ResetPasswordViewModel.factory(
                        authRepository = appContainer.authRepository,
                        authFlowHolder = authFlowHolder
                    )
                )
                ResetPasswordScreen(
                    viewModel = resetViewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onResetSuccess = {
                        navController.navigate(Routes.loginRoute()) {
                            popUpTo(Routes.LOGIN_WITH_REDIRECT) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            // 5. Layar Tentang Aplikasi
            composable(Routes.ABOUT) {
                AboutScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            // Layar Edit Profil (Semua peran dengan sesi login valid)
            composable(Routes.EDIT_PROFILE) {
                if (currentSession != null) {
                    val editProfileViewModel: EditProfileViewModel = viewModel(
                        factory = EditProfileViewModel.factory(
                            authRepository = appContainer.authRepository,
                            sessionStore = appContainer.sessionStore
                        )
                    )
                    EditProfileScreen(
                        viewModel = editProfileViewModel,
                        onNavigateBack = { navController.popBackStack() },
                        onProfileUpdated = { accountViewModel.loadProfile(isRefresh = true) }
                    )
                }
            }

            // Layar Ubah Kata Sandi (Semua peran dengan sesi login valid)
            composable(Routes.CHANGE_PASSWORD) {
                val changePasswordViewModel: ChangePasswordViewModel = viewModel(
                    factory = ChangePasswordViewModel.factory(
                        authRepository = appContainer.authRepository,
                        sessionStore = appContainer.sessionStore
                    )
                )
                ChangePasswordScreen(
                    viewModel = changePasswordViewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            // Layar Perangkat Masuk (Semua peran dengan sesi login valid)
            composable(Routes.ACTIVE_SESSIONS) {
                if (currentSession != null) {
                    val sessionsViewModel: ActiveSessionsViewModel = viewModel(
                        factory = ActiveSessionsViewModel.factory(
                            authRepository = appContainer.authRepository
                        )
                    )
                    ActiveSessionsScreen(
                        viewModel = sessionsViewModel,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
            }

            // Layar Notifikasi Dalam Aplikasi (Semua peran yang login)
            composable(Routes.NOTIFICATIONS) {
                val session = currentSession
                if (session != null) {
                    val vm: NotificationViewModel = viewModel(
                        factory = NotificationViewModel.factory(
                            notificationRepository = appContainer.notificationRepository
                        )
                    )
                    NotificationScreen(
                        viewModel = vm,
                        onNavigateBack = { navController.popBackStack() },
                        onNavigateToOrder = { orderId ->
                            val targetRoute = if (session.role == Role.CUSTOMER) {
                                Routes.orderDetailRoute(orderId)
                            } else {
                                Routes.staffOrderDetailRoute(orderId)
                            }
                            navController.navigate(targetRoute)
                        },
                        onNavigateToStock = {
                            if (session.role == Role.ADMIN || session.role == Role.OWNER) {
                                navController.navigate(Routes.ADMIN_STOCK)
                            }
                        }
                    )
                }
            }

            // Layar Ubah Info Kontak Workshop (Admin & Owner)
            composable(Routes.STAFF_WORKSHOP_CONTACT) {
                val session = currentSession
                if (session != null && (session.role == Role.ADMIN || session.role == Role.OWNER)) {
                    val vm: WorkshopContactEditViewModel = viewModel(
                        factory = WorkshopContactEditViewModel.factory(
                            repository = appContainer.workshopContactRepository,
                            sessionStore = appContainer.sessionStore
                        )
                    )
                    WorkshopContactEditScreen(
                        viewModel = vm,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
            }

            // Layar Kelola Slide Welcome (Admin & Owner)
            composable(Routes.STAFF_WELCOME_SLIDES) {
                val session = currentSession
                if (session != null && (session.role == Role.ADMIN || session.role == Role.OWNER)) {
                    val vm: WelcomeSlidesManageViewModel = viewModel(
                        factory = WelcomeSlidesManageViewModel.factory(
                            repository = appContainer.welcomeSlideRepository,
                            sessionStore = appContainer.sessionStore
                        )
                    )
                    RefreshOnResumeEffect(
                        refreshManager = appContainer.dataRefreshManager,
                        DataSourceKey.WELCOME_SLIDES,
                        onRefresh = { vm.observeSlides(isRefresh = true) }
                    )
                    WelcomeSlidesManageScreen(
                        viewModel = vm,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
            }

            // Layar Kelola Produk (Admin & Owner - Tahap 13A)
            composable(Routes.STAFF_PRODUCTS) {
                val session = currentSession
                if (session != null && (session.role == Role.ADMIN || session.role == Role.OWNER)) {
                    val productsViewModel: OwnerProductsViewModel = viewModel(
                        factory = OwnerProductsViewModel.factory(
                            productRepository = appContainer.productRepository,
                            categoryRepository = appContainer.categoryRepository,
                            sessionStore = appContainer.sessionStore
                        )
                    )
                    RefreshOnResumeEffect(
                        refreshManager = appContainer.dataRefreshManager,
                        DataSourceKey.PRODUCTS,
                        DataSourceKey.CATEGORIES,
                        onRefresh = { productsViewModel.refresh() }
                    )
                    OwnerProductsScreen(
                        viewModel = productsViewModel,
                        onNavigateBack = { navController.popBackStack() },
                        onNavigateToAdd = { navController.navigate(Routes.staffProductFormRoute()) },
                        onNavigateToEdit = { id -> navController.navigate(Routes.staffProductFormRoute(id)) },
                        onNavigateToAccount = {
                            val accountRoute = if (session.role == Role.OWNER) Routes.OWNER_ACCOUNT else Routes.ADMIN_ACCOUNT
                            val homeRoute = if (session.role == Role.OWNER) Routes.OWNER_HOME else Routes.ADMIN_HOME
                            navigateTab(accountRoute, homeRoute)
                        }
                    )
                }
            }

            // Layar Form Tambah/Ubah Produk (Admin & Owner - Tahap 13A)
            composable(
                route = Routes.STAFF_PRODUCT_FORM,
                arguments = listOf(
                    navArgument("productId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val session = currentSession
                if (session != null && (session.role == Role.ADMIN || session.role == Role.OWNER)) {
                    val prodId = backStackEntry.arguments?.getString("productId")
                    val formViewModel: OwnerProductFormViewModel = viewModel(
                        factory = OwnerProductFormViewModel.factory(
                            productRepository = appContainer.productRepository,
                            categoryRepository = appContainer.categoryRepository,
                            sessionStore = appContainer.sessionStore,
                            productId = prodId
                        )
                    )
                    RefreshOnResumeEffect(
                        refreshManager = appContainer.dataRefreshManager,
                        DataSourceKey.CATEGORIES,
                        onRefresh = { formViewModel.reloadCurrentCategoryVariants() }
                    )
                    OwnerProductFormScreen(
                        viewModel = formViewModel,
                        onNavigateBack = { navController.popBackStack() },
                        onNavigateToCategoryVariants = { catId ->
                            if (session.role == Role.OWNER) {
                                navController.navigate(Routes.ownerCategoryVariantsRoute(catId))
                            }
                        }
                    )
                }
            }

            // Layar Pengaturan (Semua peran)
            composable(Routes.SETTINGS) {
                val settingsViewModel: SettingsViewModel = viewModel(
                    factory = SettingsViewModel.factory(
                        sessionStore = appContainer.sessionStore,
                        pushTokenManager = appContainer.pushTokenManager
                    )
                )
                SettingsScreen(
                    viewModel = settingsViewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            // 6. NavGraph masing-masing peran
            val currentUserId = currentSession?.userId ?: ""
            customerNavGraph(
                appContainer = appContainer,
                navController = navController,
                isGuest = isGuest,
                currentUserId = currentUserId,
                accountViewModel = accountViewModel,
                onNavigateTab = { route -> navigateTab(route, Routes.CUSTOMER_HOME) },
                onNavigateToLogin = { redirect, productId ->
                    navController.navigate(Routes.loginRoute(redirect, productId))
                },
                onNavigateToSettings = handleNavigateToSettings,
                onNavigateToAbout = handleNavigateToAbout,
                onLogout = handleLogout
            )

            adminNavGraph(
                appContainer = appContainer,
                navController = navController,
                accountViewModel = accountViewModel,
                onNavigateTab = { route -> navigateTab(route, Routes.ADMIN_HOME) },
                onNavigateToSettings = handleNavigateToSettings,
                onNavigateToAbout = handleNavigateToAbout,
                onLogout = handleLogout
            )

            ownerNavGraph(
                navController = navController,
                appContainer = appContainer,
                accountViewModel = accountViewModel,
                currentSession = currentSession,
                onNavigateTab = { route -> navigateTab(route, Routes.OWNER_HOME) },
                onNavigateToSettings = handleNavigateToSettings,
                onNavigateToAbout = handleNavigateToAbout,
                onLogout = handleLogout
            )

            // 7. Rute Detail Pesanan Staf (didaftarkan sekali di level AppNavHost)
            staffOrderRoutes(
                appContainer = appContainer,
                navController = navController,
                currentSession = currentSession
            )

            // 8. Layar Semua Warna Bersama (Detail Produk, Form Pesanan, Pesanan Manual Staf)
            composable(
                route = Routes.ALL_COLORS,
                arguments = listOf(
                    navArgument("productId") {
                        type = NavType.StringType
                    },
                    navArgument("selectedColorId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val prodId = backStackEntry.arguments?.getString("productId") ?: ""
                val initialSelectedId = backStackEntry.arguments?.getString("selectedColorId")
                val allColorsViewModel: AllColorsViewModel = viewModel(
                    factory = AllColorsViewModel.factory(
                        productId = prodId,
                        initialSelectedColorId = initialSelectedId,
                        productRepository = appContainer.productRepository
                    )
                )
                AllColorsScreen(
                    viewModel = allColorsViewModel,
                    onColorPicked = { picked ->
                        navController.previousBackStackEntry?.savedStateHandle?.let { handle ->
                            handle[Routes.RESULT_SELECTED_COLOR_ID] = picked.id
                            handle[Routes.RESULT_SELECTED_COLOR_NAME] = picked.nama
                        }
                        navController.popBackStack()
                    },
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
