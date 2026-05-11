package com.example.fashionverse.Cart

import com.example.fashionverse.data.Product

data class CartItem(
    val id: String = "",
    val productId: String = "",
    val title: String = "",
    val price: Int = 0,
    val photo: String = "",
    val brand: String = "",
    val selectedSize: String = "",
    val selectedColor: String = "",
    val quantity: Int = 1,
    val addedAt: Long = System.currentTimeMillis()
)