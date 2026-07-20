package com.ticketeasy.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ticketeasy.app.data.repository.AuthRepository
import com.ticketeasy.app.data.repository.MovieRepository
import com.ticketeasy.app.data.remote.OmdbService
import com.ticketeasy.app.data.remote.VolleyOmdbService
import com.ticketeasy.app.navigation.TicketEasyNavHost
import com.ticketeasy.app.ui.theme.TicketEasyTheme
import com.ticketeasy.app.ui.viewmodel.AuthViewModel
import com.ticketeasy.app.ui.viewmodel.MoviesViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val authRepository = AuthRepository(applicationContext)
        val authFactory = AuthViewModel.Factory(authRepository)
        
        val omdbService: OmdbService = VolleyOmdbService(applicationContext)
        val movieRepository = MovieRepository(omdbService)
        val moviesFactory = MoviesViewModel.Factory(movieRepository, omdbService)
        
        enableEdgeToEdge()
        setContent {
            val authViewModel: AuthViewModel = viewModel(factory = authFactory)
            val moviesViewModel: MoviesViewModel = viewModel(factory = moviesFactory)
            
            TicketEasyTheme {
                TicketEasyNavHost(
                    authViewModel = authViewModel,
                    moviesViewModel = moviesViewModel
                )
            }
        }
    }
}
