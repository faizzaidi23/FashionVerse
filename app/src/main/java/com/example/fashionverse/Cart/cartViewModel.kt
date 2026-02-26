package com.example.fashionverse.Cart

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fashionverse.data.Product
import kotlinx.coroutines.launch

class cartViewModel(
    private val repository: cartRepository
):ViewModel(){
    var products by mutableStateOf<List<CartItem>>(emptyList())
        private set

    init{
        fetchProducts()
    }

    private fun addToCart(cartItem: CartItem){
        viewModelScope.launch{

        }
    }

    private fun fetchProducts(){
        viewModelScope.launch {
            products=repository.getProducts()
        }
    }
}