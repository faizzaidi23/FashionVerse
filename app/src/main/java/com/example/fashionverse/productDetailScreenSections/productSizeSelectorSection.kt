package com.example.fashionverse.productDetailScreenSections

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fashionverse.data.Product

@Composable
fun ProductSizeSelectorSection(
    product: Product,
    selectedSize: String,
    onSizeSelected: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("SELECT SIZE", fontSize = 14.sp, color = Color(0xFF666666), letterSpacing = 0.5.sp, fontWeight = FontWeight.SemiBold)
            Text("Size Guide", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Medium, textDecoration = TextDecoration.Underline)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            product.sizes.forEach { size ->
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(if (selectedSize == size) Color.Black else Color.White)
                        .border(
                            width = 1.dp,
                            color = if (selectedSize == size) Color.Black else Color(0xFFCCCCCC),
                            shape = CircleShape
                        )
                        .clickable { onSizeSelected(size) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = size,
                        color = if (selectedSize == size) Color.White else Color.Black,
                        fontSize = 14.sp
                    )
                }
            }
        }

    }
}