package com.ticketeasy.app.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector

enum class PaymentMethod(val label: String, val icon: ImageVector) {
    GCASH("GCash", Icons.Default.ShoppingCart),
    MAYA("Maya", Icons.Default.Call),
    CARD("Debit or Credit Card", Icons.Default.AccountBox)
}
