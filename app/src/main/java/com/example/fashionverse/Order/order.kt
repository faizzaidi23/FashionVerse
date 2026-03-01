package com.example.fashionverse.Order

data class Order(
    val id:String="",
    val userId: String="",
    val items:List<OrderItem> = emptyList(),
    val totalAmount:Int=0,
    val status: String="pending",
    val createdAt: Long=System.currentTimeMillis()
)