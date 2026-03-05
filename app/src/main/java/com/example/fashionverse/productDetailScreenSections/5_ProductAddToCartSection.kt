package com.example.fashionverse.productDetailScreenSections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fashionverse.data.Product

@Composable
fun ProductAddToCartSection(
    product: Product,
    selectedSize: String,
    selectedColor: String,
    onAddToCart: () -> Unit,
    onAddToWishList: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // Heart button — add to wishlist
        // Surface gives it a white circle background with a border
        Surface(
            shape = CircleShape,
            color = Color.White,
            shadowElevation = 2.dp,
            modifier = Modifier.size(56.dp)
        ) {
            IconButton(onClick = onAddToWishList) {
                Icon(
                    imageVector = Icons.Default.FavoriteBorder,
                    contentDescription = "Add to Wishlist",
                    tint = Color.Black,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        // ADD TO CART button — weight(1f) makes it fill the remaining width
        Button(
            onClick = onAddToCart,
            modifier = Modifier
                .weight(1f)
                .height(56.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                contentColor = Color.White,
                disabledContainerColor = Color.Black.copy(alpha = 0.4f),
                disabledContentColor = Color.White.copy(alpha = 0.4f)
            ),
            enabled = product.inStock && selectedSize.isNotEmpty() && selectedColor.isNotEmpty()
        ) {
            Text(
                text = if (product.inStock) "ADD TO CART" else "OUT OF STOCK",
                fontSize = 14.sp,
                letterSpacing = 1.sp
            )
        }
    }
}
