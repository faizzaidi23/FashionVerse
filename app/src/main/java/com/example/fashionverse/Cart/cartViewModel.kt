package com.example.fashionverse.Cart

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fashionverse.Navigation.BottomNavItem
import com.example.fashionverse.data.Product
import kotlinx.coroutines.launch

class cartViewModel(
    private val repository: cartRepository
):ViewModel(){
    var cartItems by mutableStateOf<List<CartItem>>(emptyList())
        private set

    var isLoading by mutableStateOf<Boolean>(false)

    var errorMessage by mutableStateOf<String?>(null)

    init{
        fetchProducts()
    }

     fun addToCart(cartItem: CartItem){
        viewModelScope.launch{
            try{
                repository.addToCart(cartItem)
                fetchProducts()
            }catch(e: Exception){
                errorMessage="Item not added.Try again"
            }
        }
    }

    fun removeFromCart(cartItem: CartItem){
        viewModelScope.launch{
            try{
                repository.removeFromCart(cartItem = cartItem)
                fetchProducts()
            }catch(e: Exception){
                errorMessage="Could not remove the item. Try again"
            }
        }
    }

    private fun fetchProducts(){
        viewModelScope.launch {
            isLoading=true
            try{
                cartItems=repository.getProducts()
            }catch(e: Exception){
                errorMessage="Failed to load cart.Please try again"
            }finally {
                isLoading=false
            }
        }
    }
}