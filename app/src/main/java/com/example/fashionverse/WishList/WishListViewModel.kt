package com.example.fashionverse.WishList

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WishListViewModel(
    private val repository: WishListRepository = WishListRepository()
) : ViewModel() {

    private val _wishListItems = MutableStateFlow<List<WishListItem>>(emptyList())
    val wishListItems: StateFlow<List<WishListItem>> = _wishListItems.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        fetchWishListItems()
    }

    fun fetchWishListItems() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _errorMessage.value = null
                _wishListItems.value = repository.getWishListItems()
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Failed to load wishlist"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addToWishList(item: WishListItem) {
        if (_wishListItems.value.any { it.productId == item.productId }) return

        _wishListItems.value = _wishListItems.value + item

        viewModelScope.launch {
            try {
                repository.addToWishList(item)
                _successMessage.value = "Added to Wishlist"
            } catch (e: Exception) {
                _wishListItems.value = _wishListItems.value.filter { it.productId != item.productId }
                _errorMessage.value = e.message ?: "Failed to add to wishlist"
            }
        }
    }

    fun removeFromWishList(item: WishListItem) {
        val oldList = _wishListItems.value

        _wishListItems.value = _wishListItems.value.filter { it.productId != item.productId }

        viewModelScope.launch {
            try {
                repository.removeFromWishList(item)
                _successMessage.value = "Removed from Wishlist"
            } catch (e: Exception) {
                _wishListItems.value = oldList
                _errorMessage.value = e.message ?: "Failed to remove from wishlist"
            }
        }
    }

    fun clearMessage() {
        _successMessage.value = null
        _errorMessage.value = null
    }
}
