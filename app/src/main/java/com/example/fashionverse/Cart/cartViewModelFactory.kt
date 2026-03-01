package com.example.fashionverse.Cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class cartViewModelFactory: ViewModelProvider.Factory{
    override fun <T: ViewModel>create(modelClass: Class<T>):T{
        return cartViewModel(cartRepository()) as T
    }
}