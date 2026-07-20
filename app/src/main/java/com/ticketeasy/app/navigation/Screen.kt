package com.ticketeasy.app.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object SignUp : Screen("signup")
    object Home : Screen("home")
    object Movies : Screen("movies")
    object Orders : Screen("orders")
    object Profile : Screen("profile")
    object Notifications : Screen("notifications")
    object Favorites : Screen("favorites")
    object MovieDetails : Screen("movie/{movieKey}") {
        fun createRoute(movieKey: String) = "movie/$movieKey"
    }
    object Reservation : Screen("reservation/{movieKey}/{showtimeId}") {
        fun createRoute(movieKey: String, showtimeId: String) = "reservation/$movieKey/$showtimeId"
    }
    object ReservationSummary : Screen("reservationSummary")
    object Payment : Screen("payment")
    object PaymentSuccess : Screen("paymentSuccess/{ticketId}") {
        fun createRoute(ticketId: String) = "paymentSuccess/$ticketId"
    }
    object TicketDetails : Screen("ticket/{ticketId}") {
        fun createRoute(ticketId: String) = "ticket/$ticketId"
    }
}
