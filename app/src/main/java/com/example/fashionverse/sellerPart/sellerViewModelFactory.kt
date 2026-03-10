package com.example.fashionverse.sellerPart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class SellerViewModelFactory(
    private val repository: SellerRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        // check if the requested ViewModel is SellerViewModel
        if (modelClass.isAssignableFrom(SellerViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SellerViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
