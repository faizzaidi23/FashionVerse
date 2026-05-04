package com.example.fashionverse.WishList

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class WishListViewModel(
    private val repository: WishListRepository = WishListRepository()
) : ViewModel() {

    var wishListItems by mutableStateOf<List<WishListItem>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var successMessage by mutableStateOf<String?>(null)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        fetchWishListItems()
    }

    fun fetchWishListItems() {
        viewModelScope.launch {
            try {
                isLoading = true
                errorMessage = null
                wishListItems = repository.getWishListItems()
            } catch (e: Exception) {
                errorMessage = e.message ?: "Failed to load wishlist"
            } finally {
                isLoading = false
            }
        }
    }

    fun addToWishList(item: WishListItem) {
        wishListItems=wishListItems+item
        viewModelScope.launch {
            try {
                repository.addToWishList(item)
                fetchWishListItems()
                successMessage = "Added to Wishlist"
            } catch (e: Exception) {
                errorMessage = e.message ?: "Failed to add to wishlist"
            }
        }
    }

    fun removeFromWishList(item: WishListItem) {
        val oldList=wishListItems
        wishListItems=wishListItems.filter{it.productId!=item.productId}
        viewModelScope.launch {
            try {
                repository.removeFromWishList(item)
                successMessage = "Removed from Wishlist"
            } catch (e: Exception) {
                wishListItems=oldList
                errorMessage = e.message ?: "Failed to remove from wishlist"
            }
        }
    }

    fun clearMessage() {
        successMessage = null
        errorMessage = null
    }
}
