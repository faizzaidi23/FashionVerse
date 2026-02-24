package com.example.fashionverse.productDetailScreenSections

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
    onAddToCart: () -> Unit
) {
    Button(
        onClick = onAddToCart,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 24.dp)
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

