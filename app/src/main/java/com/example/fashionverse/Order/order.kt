package com.example.fashionverse.Order

data class Order(
    val id:String="",
    val userId: String="",
    //below 3 fields were added for the seller part so the seller can know who is the buyer
    val buyerName:String="",//1
    val buyerPhone:String="",//2
    val buyerAddress:String="",//3
    val items:List<OrderItem> = emptyList(),
    val totalAmount:Int=0,
    val status: String="pending",
    val createdAt: Long=System.currentTimeMillis()
)