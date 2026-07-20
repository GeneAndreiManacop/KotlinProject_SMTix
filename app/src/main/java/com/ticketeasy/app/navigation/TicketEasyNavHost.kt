package com.ticketeasy.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ticketeasy.app.ui.components.AuthenticatedShell
import com.ticketeasy.app.ui.screens.FavoriteMoviesScreen
import com.ticketeasy.app.ui.screens.HomeScreen
import com.ticketeasy.app.ui.screens.LoginScreen
import com.ticketeasy.app.ui.screens.MovieDetailsScreen
import com.ticketeasy.app.ui.screens.MoviesScreen
import com.ticketeasy.app.ui.screens.NotificationsScreen
import com.ticketeasy.app.ui.screens.OrdersScreen
import com.ticketeasy.app.ui.screens.PaymentScreen
import com.ticketeasy.app.ui.screens.PaymentSuccessScreen
import com.ticketeasy.app.ui.screens.ProfileScreen
import com.ticketeasy.app.ui.screens.ReservationScreen
import com.ticketeasy.app.ui.screens.ReservationSummaryScreen
import com.ticketeasy.app.ui.screens.SignUpScreen
import com.ticketeasy.app.ui.screens.TicketDetailsScreen
import com.ticketeasy.app.ui.viewmodel.AuthViewModel
import com.ticketeasy.app.ui.viewmodel.FavoritesViewModel
import com.ticketeasy.app.ui.viewmodel.MovieDetailsViewModel
import com.ticketeasy.app.ui.viewmodel.MoviesViewModel
import com.ticketeasy.app.ui.viewmodel.NotificationsViewModel
import com.ticketeasy.app.ui.viewmodel.OrdersViewModel
import com.ticketeasy.app.ui.viewmodel.ReservationViewModel

@Composable
fun TicketEasyNavHost(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel,
    moviesViewModel: MoviesViewModel,
    favoritesViewModel: FavoritesViewModel,
    movieDetailsViewModel: MovieDetailsViewModel,
    reservationViewModel: ReservationViewModel,
    ordersViewModel: OrdersViewModel,
    notificationsViewModel: NotificationsViewModel
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val sessionState by authViewModel.sessionState.collectAsStateWithLifecycle()
    val profileState by authViewModel.profileState.collectAsStateWithLifecycle()
    val notificationsState by notificationsViewModel.uiState.collectAsStateWithLifecycle()
    
    val userId = profileState.user?.id ?: -1L

    LaunchedEffect(userId) {
        if (userId != -1L) {
            notificationsViewModel.loadNotifications(userId)
        }
    }

    val reservationState by reservationViewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(reservationState.confirmedTicketId) {
        if (reservationState.confirmedTicketId != null && userId != -1L) {
            notificationsViewModel.loadNotifications(userId)
        }
    }

    if (sessionState.isChecking) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        NavHost(
            navController = navController,
            startDestination = if (sessionState.isLoggedIn) Screen.Home.route else Screen.Login.route
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    viewModel = authViewModel,
                    onLoginSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onSignUpClick = { 
                        authViewModel.resetSignUpState()
                        navController.navigate(Screen.SignUp.route) 
                    }
                )
            }
            composable(Screen.SignUp.route) {
                SignUpScreen(
                    viewModel = authViewModel,
                    onSignUpSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onLoginClick = { 
                        authViewModel.resetLoginState()
                        navController.popBackStack() 
                    }
                )
            }
            composable(Screen.Home.route) {
                AuthenticatedShell(
                    title = "TicketEasy",
                    currentRoute = currentRoute,
                    unreadCount = notificationsState.unreadCount,
                    onNotificationsClick = { navController.navigate(Screen.Notifications.route) },
                    onNavigate = { route -> navigateTopLevel(navController, route) }
                ) { paddingValues ->
                    HomeScreen(
                        paddingValues = paddingValues,
                        authViewModel = authViewModel,
                        moviesViewModel = moviesViewModel,
                        favoritesViewModel = favoritesViewModel,
                        onViewMoreMovies = { status ->
                            moviesViewModel.clearFilters()
                            status?.let { moviesViewModel.toggleStatusFilter(it) }
                            navController.navigate(Screen.Movies.route)
                        },
                        onMovieClick = { movieKey ->
                            navController.navigate(Screen.MovieDetails.createRoute(movieKey))
                        }
                    )
                }
            }
            composable(Screen.Movies.route) {
                AuthenticatedShell(
                    title = "Movies",
                    currentRoute = currentRoute,
                    unreadCount = notificationsState.unreadCount,
                    onNotificationsClick = { navController.navigate(Screen.Notifications.route) },
                    onNavigate = { route -> navigateTopLevel(navController, route) }
                ) { paddingValues ->
                    MoviesScreen(
                        paddingValues = paddingValues,
                        moviesViewModel = moviesViewModel,
                        favoritesViewModel = favoritesViewModel,
                        authViewModel = authViewModel,
                        onMovieClick = { movieKey ->
                            navController.navigate(Screen.MovieDetails.createRoute(movieKey))
                        }
                    )
                }
            }
            composable(Screen.Orders.route) {
                AuthenticatedShell(
                    title = "My Orders",
                    currentRoute = currentRoute,
                    unreadCount = notificationsState.unreadCount,
                    onNotificationsClick = { navController.navigate(Screen.Notifications.route) },
                    onNavigate = { route -> navigateTopLevel(navController, route) }
                ) { paddingValues ->
                    OrdersScreen(
                        paddingValues = paddingValues,
                        onBrowseMovies = { navController.navigate(Screen.Movies.route) },
                        onOrderClick = { ticketId ->
                            navController.navigate(Screen.TicketDetails.createRoute(ticketId))
                        },
                        ordersViewModel = ordersViewModel,
                        authViewModel = authViewModel
                    )
                }
            }
            composable(Screen.Profile.route) {
                AuthenticatedShell(
                    title = "Profile",
                    currentRoute = currentRoute,
                    unreadCount = notificationsState.unreadCount,
                    onNotificationsClick = { navController.navigate(Screen.Notifications.route) },
                    onNavigate = { route -> navigateTopLevel(navController, route) }
                ) { paddingValues ->
                    ProfileScreen(
                        paddingValues = paddingValues,
                        viewModel = authViewModel,
                        onLogout = {
                            authViewModel.logout()
                            favoritesViewModel.clearState()
                            ordersViewModel.clearState()
                            notificationsViewModel.clearState()
                            navController.navigate(Screen.Login.route) {
                                popUpTo(navController.graph.id) { inclusive = true }
                            }
                        },
                        onNavigateToFavorites = { navController.navigate(Screen.Favorites.route) }
                    )
                }
            }
            composable(Screen.Notifications.route) {
                NotificationsScreen(
                    onBack = { navController.popBackStack() },
                    onTicketClick = { ticketId ->
                        navController.navigate(Screen.TicketDetails.createRoute(ticketId))
                    },
                    notificationsViewModel = notificationsViewModel,
                    authViewModel = authViewModel
                )
            }
            composable(Screen.Favorites.route) {
                FavoriteMoviesScreen(
                    onBack = { navController.popBackStack() },
                    onBrowseMovies = {
                        navController.navigate(Screen.Movies.route) {
                            popUpTo(Screen.Home.route)
                        }
                    },
                    onMovieClick = { movieKey ->
                        navController.navigate(Screen.MovieDetails.createRoute(movieKey))
                    },
                    favoritesViewModel = favoritesViewModel,
                    authViewModel = authViewModel
                )
            }
            composable(
                route = Screen.MovieDetails.route,
                arguments = listOf(navArgument("movieKey") { type = NavType.StringType })
            ) { backStackEntry ->
                val movieKey = backStackEntry.arguments?.getString("movieKey") ?: ""
                val userId = profileState.user?.id ?: -1L

                MovieDetailsScreen(
                    movieKey = movieKey,
                    onBack = { navController.popBackStack() },
                    onContinue = { key, showtimeId ->
                        navController.navigate(Screen.Reservation.createRoute(key, showtimeId))
                    },
                    viewModel = movieDetailsViewModel,
                    favoritesViewModel = favoritesViewModel,
                    userId = userId
                )
            }
            composable(
                route = Screen.Reservation.route,
                arguments = listOf(
                    navArgument("movieKey") { type = NavType.StringType },
                    navArgument("showtimeId") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val movieKey = backStackEntry.arguments?.getString("movieKey") ?: ""
                val showtimeId = backStackEntry.arguments?.getString("showtimeId") ?: ""
                val userId = profileState.user?.id ?: -1L

                ReservationScreen(
                    movieKey = movieKey,
                    showtimeId = showtimeId,
                    userId = userId,
                    onBack = { navController.popBackStack() },
                    onContinue = {
                        navController.navigate(Screen.ReservationSummary.route)
                    },
                    viewModel = reservationViewModel
                )
            }
            composable(Screen.ReservationSummary.route) {
                val userId = profileState.user?.id ?: -1L
                ReservationSummaryScreen(
                    userId = userId,
                    onBack = { navController.popBackStack() },
                    onCheckout = {
                        navController.navigate(Screen.Payment.route)
                    },
                    viewModel = reservationViewModel
                )
            }
            composable(Screen.Payment.route) {
                PaymentScreen(
                    onBack = { navController.popBackStack() },
                    onPaymentSuccess = { ticketId ->
                        navController.navigate(Screen.PaymentSuccess.createRoute(ticketId)) {
                            popUpTo(Screen.Reservation.route) { inclusive = true }
                        }
                    },
                    viewModel = reservationViewModel
                )
            }
            composable(
                route = Screen.PaymentSuccess.route,
                arguments = listOf(navArgument("ticketId") { type = NavType.StringType })
            ) { backStackEntry ->
                val ticketId = backStackEntry.arguments?.getString("ticketId") ?: ""
                PaymentSuccessScreen(
                    ticketId = ticketId,
                    onViewTicket = { id ->
                        navController.navigate(Screen.TicketDetails.createRoute(id)) {
                            popUpTo(Screen.PaymentSuccess.route) { inclusive = true }
                        }
                    },
                    onGoToOrders = {
                        navController.navigate(Screen.Orders.route) {
                            popUpTo(Screen.Home.route)
                        }
                    }
                )
            }
            composable(
                route = Screen.TicketDetails.route,
                arguments = listOf(navArgument("ticketId") { type = NavType.StringType })
            ) { backStackEntry ->
                val ticketId = backStackEntry.arguments?.getString("ticketId") ?: ""
                TicketDetailsScreen(
                    ticketId = ticketId,
                    onBack = { 
                        reservationViewModel.clearDraft()
                        navController.popBackStack() 
                    },
                    viewModel = reservationViewModel
                )
            }
        }
    }
    
    // Check if user is logged out externally or session is cleared
    LaunchedEffect(sessionState.isLoggedIn) {
        if (!sessionState.isLoggedIn && !sessionState.isChecking && 
            currentRoute != Screen.Login.route && currentRoute != Screen.SignUp.route) {
            favoritesViewModel.clearState()
            navController.navigate(Screen.Login.route) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }
}

private fun navigateTopLevel(navController: NavHostController, route: String) {
    if (route != navController.currentDestination?.route) {
        navController.navigate(route) {
            popUpTo(Screen.Home.route) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }
}
