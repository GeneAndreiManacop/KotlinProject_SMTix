package com.ticketeasy.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ticketeasy.app.data.model.TicketReservation
import com.ticketeasy.app.data.repository.OrdersRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Manages confirmed ticket orders history. */
class OrdersViewModel(private val repository: OrdersRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(OrdersUiState())
    val uiState: StateFlow<OrdersUiState> = _uiState.asStateFlow()

    fun loadOrders(userId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val orders = repository.getOrders(userId) // Loads orders for active user.
                _uiState.update { it.copy(isLoading = false, orders = orders) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = "Failed to load orders: ${e.message}") }
            }
        }
    }

    fun clearState() {
        _uiState.value = OrdersUiState()
    }

    class Factory(private val repository: OrdersRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(OrdersViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return OrdersViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

data class OrdersUiState(
    val isLoading: Boolean = false,
    val orders: List<TicketReservation> = emptyList(),
    val error: String? = null
)
