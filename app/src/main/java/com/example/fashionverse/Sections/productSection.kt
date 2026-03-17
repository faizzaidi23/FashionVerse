package com.example.fashionverse.Sections

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.fashionverse.ui.theme.homeScreenHeader
import com.example.fashionverse.ui.theme.productFont

@Composable
fun ProductSection(
    title: String,
    price: Int,
    photos: List<String>,
    productId: String,
    isInWishlist: Boolean = false,
    onProductClick: () -> Unit,
    onAddToWishList: () -> Unit
) {
    val isWishlisted = remember { mutableStateOf(isInWishlist) }

    Card(
        modifier = Modifier.aspectRatio(0.5f),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = homeScreenHeader),
        onClick = onProductClick
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {

            // Box so we can overlay the heart button on top of the image
            Box(modifier = Modifier.fillMaxWidth().weight(1f)) {

                AsyncImage(
                    modifier = Modifier.fillMaxSize(),
                    model = photos.firstOrNull(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop
                )

                // Heart button — top right corner of the image
                Surface(
                    shape = androidx.compose.foundation.shape.CircleShape,
                    color = Color.White.copy(alpha = 0.86f),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(36.dp)
                ) {
                    IconButton(onClick = {
                        isWishlisted.value = !isWishlisted.value
                        onAddToWishList()
                    }) {
                        Icon(
                            imageVector = if (isWishlisted.value) Icons.Filled.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Add to Wishlist",
                            tint = if (isWishlisted.value) Color.Red else Color.Black,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(3.dp))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    color = productFont
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$ ${price}",
                    fontSize = 24.sp,
                    color = productFont
                )
            }
        }
    }
}