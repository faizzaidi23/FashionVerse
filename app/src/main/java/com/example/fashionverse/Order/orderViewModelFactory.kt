package com.example.fashionverse.Order

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class orderViewModelFactory: ViewModelProvider.Factory{
    override fun <T: ViewModel>create(modelClass:Class<T>):T{
        return orderViewModel(orderRepository()) as T
    }
}