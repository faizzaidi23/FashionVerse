package com.example.fashionverse.WishList

data class WishListItem(
    val id:String="",
    val productId:String="",
    val title:String="",
    val price:Int=0,
    val photo:String="",
    val brand: String=""
)