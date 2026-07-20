package com.ticketeasy.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ticketeasy.app.data.repository.AuthRepository
import com.ticketeasy.app.navigation.TicketEasyNavHost
import com.ticketeasy.app.ui.theme.TicketEasyTheme
import com.ticketeasy.app.ui.viewmodel.AuthViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val repository = AuthRepository(applicationContext)
        val factory = AuthViewModel.Factory(repository)
        
        enableEdgeToEdge()
        setContent {
            val authViewModel: AuthViewModel = viewModel(factory = factory)
            TicketEasyTheme {
                TicketEasyNavHost(authViewModel = authViewModel)
            }
        }
    }
}
