package com.ticketeasy.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ticketeasy.app.data.repository.AuthRepository
import com.ticketeasy.app.data.repository.MovieRepository
import com.ticketeasy.app.data.repository.FavoritesRepository
import com.ticketeasy.app.data.local.TicketEasyDatabaseHelper
import com.ticketeasy.app.data.remote.OmdbService
import com.ticketeasy.app.data.remote.VolleyOmdbService
import com.ticketeasy.app.navigation.TicketEasyNavHost
import com.ticketeasy.app.ui.theme.TicketEasyTheme
import com.ticketeasy.app.ui.viewmodel.AuthViewModel
import com.ticketeasy.app.ui.viewmodel.MoviesViewModel
import com.ticketeasy.app.ui.viewmodel.FavoritesViewModel
import com.ticketeasy.app.ui.viewmodel.MovieDetailsViewModel
import com.ticketeasy.app.data.repository.ReservationRepository
import com.ticketeasy.app.data.repository.OrdersRepository
import com.ticketeasy.app.data.repository.NotificationsRepository
import com.ticketeasy.app.ui.viewmodel.ReservationViewModel
import com.ticketeasy.app.ui.viewmodel.OrdersViewModel
import com.ticketeasy.app.ui.viewmodel.NotificationsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val dbHelper = TicketEasyDatabaseHelper(applicationContext)
        
        val authRepository = AuthRepository(applicationContext)
        val authFactory = AuthViewModel.Factory(authRepository)
        
        val omdbService: OmdbService = VolleyOmdbService(applicationContext)
        val movieRepository = MovieRepository(omdbService)
        val moviesFactory = MoviesViewModel.Factory(movieRepository, omdbService)
        
        val favoritesRepository = FavoritesRepository(dbHelper, movieRepository)
        val favoritesFactory = FavoritesViewModel.Factory(favoritesRepository)
        
        val movieDetailsFactory = MovieDetailsViewModel.Factory(movieRepository)
        
        val reservationRepository = ReservationRepository(dbHelper, movieRepository)
        val reservationFactory = ReservationViewModel.Factory(reservationRepository)
        
        val ordersRepository = OrdersRepository(dbHelper)
        val ordersFactory = OrdersViewModel.Factory(ordersRepository)
        
        val notificationsRepository = NotificationsRepository(dbHelper)
        val notificationsFactory = NotificationsViewModel.Factory(notificationsRepository)
        
        enableEdgeToEdge()
        setContent {
            val authViewModel: AuthViewModel = viewModel(factory = authFactory)
            val moviesViewModel: MoviesViewModel = viewModel(factory = moviesFactory)
            val favoritesViewModel: FavoritesViewModel = viewModel(factory = favoritesFactory)
            val movieDetailsViewModel: MovieDetailsViewModel = viewModel(factory = movieDetailsFactory)
            val reservationViewModel: ReservationViewModel = viewModel(factory = reservationFactory)
            val ordersViewModel: OrdersViewModel = viewModel(factory = ordersFactory)
            val notificationsViewModel: NotificationsViewModel = viewModel(factory = notificationsFactory)
            
            TicketEasyTheme {
                TicketEasyNavHost(
                    authViewModel = authViewModel,
                    moviesViewModel = moviesViewModel,
                    favoritesViewModel = favoritesViewModel,
                    movieDetailsViewModel = movieDetailsViewModel,
                    reservationViewModel = reservationViewModel,
                    ordersViewModel = ordersViewModel,
                    notificationsViewModel = notificationsViewModel
                )
            }
        }
    }
}
