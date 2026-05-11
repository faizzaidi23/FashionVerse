package com.example.fashionverse.data

data class Notification(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val message: String = "",
    val orderId: String = "",
    val read: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
