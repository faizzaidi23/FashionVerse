package com.example.fashionverse.data

data class Product(
    val id:String="",
    val title: String="",
    val description: String="",
    val price: Int=0,
    val photos:List<String> = emptyList(),
    val sizes:List<String> = emptyList(),
    val colors:List<String> = emptyList(),
    val brand: String="",
    val category: List<String> = emptyList(),
    val inStock:Boolean=true,
    val dimensions:String?=null,
    val material:String?=null,
    val careInstructions:List<String>?=null
)