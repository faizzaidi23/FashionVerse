package com.example.fashionverse.Order

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class orderViewModel(
    private val repository: orderRepository
) : ViewModel() {

    var orders by mutableStateOf<List<Order>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var successMessage by mutableStateOf<String?>(null)
        private set

    init {
        fetchOrders()
    }

    private fun fetchOrders() {
        viewModelScope.launch {
            isLoading = true
            try {
                orders = repository.getOrders().sortedByDescending { it.createdAt }
            } catch (e: Exception) {
                errorMessage = "Failed to load orders. Try again"
            } finally {
                isLoading = false
            }
        }
    }

    fun placeOrder(order: Order) {
        viewModelScope.launch {
            try {
                repository.placeOrder(order)
                fetchOrders()
                successMessage = "Order Placed Successfully"
            } catch (e: Exception) {
                errorMessage = "Failed to place order. Try again"
            }
        }
    }

    fun cancelOrder(order: Order) {
        viewModelScope.launch {
            try {
                repository.cancelOrder(order)
                // update local list immediately so UI reflects change
                orders = orders.map {
                    if (it.id == order.id) it.copy(status = "cancelled") else it
                }
                successMessage = "Order cancelled successfully"
            } catch (e: Exception) {
                errorMessage = "Failed to cancel order. Try again"
            }
        }
    }

    fun refresh() {
        fetchOrders()
    }

    fun clearMessage() {
        successMessage = null
        errorMessage = null
    }
}