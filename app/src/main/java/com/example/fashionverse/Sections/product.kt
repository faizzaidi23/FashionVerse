package com.example.fashionverse.Sections

data class Product(
    val title: String,
    val description: String,
    val price: Int,
    val photos:List<String>,
    val gender: String
)