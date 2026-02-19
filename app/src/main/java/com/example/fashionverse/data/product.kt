package com.example.fashionverse.data

data class Product(
    val id:String="",
    val title: String="",
    val description: String="",
    val price: Int=0,
    val photos:List<String> = emptyList()
    //val gender: String
)