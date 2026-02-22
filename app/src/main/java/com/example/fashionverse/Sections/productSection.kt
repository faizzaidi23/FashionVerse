package com.example.fashionverse.Sections

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.fashionverse.ui.theme.homeScreenHeader
import com.example.fashionverse.ui.theme.productFont

@Composable
fun ProductSection(
    title: String,
    description: String,
    price: Int,
    photos: List<String>,
    onProductClick:()-> Unit
){
    Card(
        modifier = Modifier.aspectRatio(0.5f), // Lower value = taller card
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors= CardDefaults.cardColors(containerColor = homeScreenHeader),
        onClick = onProductClick
    ){
        Column(
            modifier=Modifier.fillMaxSize()
        ){
            AsyncImage(
                modifier=Modifier.fillMaxWidth().weight(1f),
                model=photos.firstOrNull(),
                contentDescription = null,
                contentScale = ContentScale.Crop
            )
            Spacer(modifier=Modifier.height(3.dp))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ){
                Text(
                    text=title,
                    fontSize=18.sp,
                    color= productFont
                )
                Spacer(modifier=Modifier.height(2.dp))
                Text(
                    text="$ ${price}",
                    fontSize=24.sp,
                    color=productFont
                )
            }
        }
    }
}