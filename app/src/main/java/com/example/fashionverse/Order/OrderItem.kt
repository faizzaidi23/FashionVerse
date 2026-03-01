package com.example.fashionverse.Order

data class OrderItem(
    val productId:String="",
    val title:String="",
    val price:Int=0,
    val photo: String="",
    val brand:String="",
    val selectedSize:String="",
    val selectedColor: String="",
    val quantity:Int=1
)