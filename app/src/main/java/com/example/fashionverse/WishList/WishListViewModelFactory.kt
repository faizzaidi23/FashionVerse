package com.example.fashionverse.WishList

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class WishListViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WishListViewModel::class.java)) {
            return WishListViewModel(repository = WishListRepository()) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

