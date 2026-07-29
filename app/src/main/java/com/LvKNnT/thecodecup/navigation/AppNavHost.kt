package com.LvKNnT.thecodecup.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.LvKNnT.thecodecup.ui.components.CodeCupBottomBar
import com.LvKNnT.thecodecup.ui.screens.CartScreen
import com.LvKNnT.thecodecup.ui.screens.CongratulationScreen
import com.LvKNnT.thecodecup.ui.screens.DetailsScreen
import com.LvKNnT.thecodecup.ui.screens.HomeScreen
import com.LvKNnT.thecodecup.ui.screens.LoyaltyDetailScreen
import com.LvKNnT.thecodecup.ui.screens.MyOrdersScreen
import com.LvKNnT.thecodecup.ui.screens.OnboardingScreen
import com.LvKNnT.thecodecup.ui.screens.OrderDetailScreen
import com.LvKNnT.thecodecup.ui.screens.OrderSuccessScreen
import com.LvKNnT.thecodecup.ui.screens.ProfileScreen
import com.LvKNnT.thecodecup.ui.screens.RedeemScreen
import com.LvKNnT.thecodecup.ui.screens.RewardsScreen
import com.LvKNnT.thecodecup.ui.screens.SplashScreen
import com.LvKNnT.thecodecup.viewmodel.AppViewModel
import kotlinx.coroutines.launch

private val bottomBarRoutes = setOf(Routes.HOME, Routes.REWARDS, Routes.MY_ORDERS)
private const val TRANSITION_MS = 260

@Composable
fun AppNavHost(viewModel: AppViewModel) {
    val isReady by viewModel.isReady.collectAsState()
    val preferences by viewModel.preferences.collectAsState()

    // While DataStore loads, show the branded splash with no login yet.
    if (!isReady) {
        SplashScreen()
        return
    }

    // Once loaded, the splash doubles as a phone-number login gate until the user signs in.
    if (!preferences.isLoggedIn) {
        SplashScreen(showLogin = true, onLogin = { viewModel.login(it) })
        return
    }

    val navController: NavHostController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val showMessage: (String) -> Unit = { message ->
        scope.launch { snackbarHostState.showSnackbar(message) }
    }

    fun navigateToTab(route: String) {
        // Read the route directly from the NavController at call time rather than relying on the
        // `currentRoute` value captured in this closure — that value comes from
        // currentBackStackEntryAsState() and, empirically, was going stale after a couple of tab
        // switches, causing this guard to wrongly early-return and silently swallow taps.
        val liveRoute = navController.currentDestination?.route
        if (route == liveRoute) return
        if (route == Routes.HOME) {
            // popBackStack(Routes.HOME, inclusive = false) proved unreliable in testing — it
            // sometimes silently no-ops instead of surfacing the existing Home entry. Popping
            // Home itself (inclusive = true) and pushing a fresh instance sidesteps whatever
            // state that stale entry was stuck in, at the cost of Home losing its scroll/UI
            // state on tab switch.
            navController.navigate(route) {
                popUpTo(Routes.HOME) { inclusive = true }
                launchSingleTop = true
            }
        } else {
            navController.navigate(route) {
                popUpTo(Routes.HOME)
                launchSingleTop = true
            }
        }
    }

    // Cart and Details render their own bottom action bar inside their own Scaffold, which the
    // outer Scaffold below doesn't know about — pad the snackbar above it so they don't overlap.
    val screensWithOwnBottomBar = setOf(Routes.CART, Routes.DETAILS)
    val layoutDirection = LocalLayoutDirection.current

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                snackbarHostState,
                modifier = Modifier.padding(bottom = if (currentRoute in screensWithOwnBottomBar) 88.dp else 0.dp)
            )
        },
        bottomBar = {
            if (currentRoute in bottomBarRoutes) {
                CodeCupBottomBar(currentRoute = currentRoute, onNavigate = ::navigateToTab)
            }
        }
    ) { innerPadding ->
        // Consume the status-bar TOP inset exactly once, here at the boundary. Every screen that
        // owns a TopAppBar re-applies the top inset itself; passing it down again produced a tall
        // blank band above each title. Home/Onboarding (no top bar) add statusBarsPadding instead.
        NavHost(
            navController = navController,
            startDestination = if (preferences.hasCompletedOnboarding) Routes.HOME else Routes.ONBOARDING,
            modifier = Modifier.padding(
                start = innerPadding.calculateStartPadding(layoutDirection),
                end = innerPadding.calculateEndPadding(layoutDirection),
                top = 0.dp,
                bottom = innerPadding.calculateBottomPadding()
            ),
            enterTransition = { slideInHorizontally(tween(TRANSITION_MS)) { it / 4 } + fadeIn(tween(TRANSITION_MS)) },
            exitTransition = { fadeOut(tween(TRANSITION_MS)) },
            popEnterTransition = { fadeIn(tween(TRANSITION_MS)) },
            popExitTransition = { slideOutHorizontally(tween(TRANSITION_MS)) { it / 4 } + fadeOut(tween(TRANSITION_MS)) }
        ) {
            composable(Routes.ONBOARDING) {
                OnboardingScreen(
                    onFinished = {
                        viewModel.completeOnboarding()
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.ONBOARDING) { inclusive = true }
                        }
                    }
                )
            }
            composable(Routes.HOME) {
                HomeScreen(
                    viewModel = viewModel,
                    onCoffeeClick = { coffeeId -> navController.navigate(Routes.details(coffeeId)) },
                    onCartClick = { navController.navigate(Routes.CART) },
                    onProfileClick = { navController.navigate(Routes.PROFILE) }
                )
            }
            composable(
                Routes.DETAILS,
                arguments = listOf(
                    navArgument("coffeeId") { type = NavType.StringType },
                    navArgument("redeem") { type = NavType.BoolType; defaultValue = false },
                    navArgument("points") { type = NavType.BoolType; defaultValue = false }
                )
            ) { entry ->
                val coffeeId = entry.arguments?.getString("coffeeId") ?: return@composable
                val redeem = entry.arguments?.getBoolean("redeem") ?: false
                val points = entry.arguments?.getBoolean("points") ?: false
                DetailsScreen(
                    coffeeId = coffeeId,
                    redeem = redeem,
                    pointsRedeem = points,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onAddedToCart = {
                        showMessage(if (redeem) "Free coffee added to your cart!" else "Added to cart")
                        navController.navigate(Routes.CART) {
                            popUpTo(Routes.HOME)
                        }
                    },
                    onRedeemedPoints = { id ->
                        navController.navigate(Routes.redeemSuccess(id)) {
                            popUpTo(Routes.REWARDS)
                        }
                    }
                )
            }
            composable(Routes.CART) {
                CartScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onMessage = showMessage,
                    onCheckout = {
                        navController.navigate(Routes.ORDER_SUCCESS) {
                            popUpTo(Routes.HOME)
                        }
                    }
                )
            }
            composable(Routes.ORDER_SUCCESS) {
                OrderSuccessScreen(
                    onTrackOrder = {
                        navController.navigate(Routes.MY_ORDERS) {
                            popUpTo(Routes.HOME)
                        }
                    }
                )
            }
            composable(Routes.MY_ORDERS) {
                MyOrdersScreen(
                    viewModel = viewModel,
                    onMessage = showMessage,
                    onOrderClick = { orderId -> navController.navigate(Routes.orderDetail(orderId)) }
                )
            }
            composable(Routes.ORDER_DETAIL) { entry ->
                val orderId = entry.arguments?.getString("orderId") ?: return@composable
                OrderDetailScreen(
                    orderId = orderId,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onReordered = {
                        showMessage("Added to cart")
                        navController.navigate(Routes.CART) { popUpTo(Routes.HOME) }
                    }
                )
            }
            composable(Routes.REWARDS) {
                RewardsScreen(
                    viewModel = viewModel,
                    onRedeemClick = { navController.navigate(Routes.REDEEM) },
                    onLoyaltyClick = { navController.navigate(Routes.LOYALTY) },
                    onMessage = showMessage
                )
            }
            composable(Routes.LOYALTY) {
                LoyaltyDetailScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onCustomize = { coffeeId ->
                        navController.navigate(Routes.details(coffeeId, redeem = true))
                    }
                )
            }
            composable(Routes.REDEEM) {
                RedeemScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onCustomize = { coffeeId ->
                        navController.navigate(Routes.details(coffeeId, points = true))
                    }
                )
            }
            composable(Routes.REDEEM_SUCCESS) { entry ->
                val coffeeId = entry.arguments?.getString("coffeeId") ?: return@composable
                CongratulationScreen(
                    coffeeId = coffeeId,
                    onDone = {
                        navController.popBackStack(Routes.REWARDS, inclusive = false)
                    }
                )
            }
            composable(Routes.PROFILE) {
                ProfileScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onMessage = showMessage
                )
            }
        }
    }
}
