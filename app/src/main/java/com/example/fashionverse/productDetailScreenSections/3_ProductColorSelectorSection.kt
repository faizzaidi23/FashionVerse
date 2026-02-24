package com.example.fashionverse.productDetailScreenSections

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fashionverse.data.Product

@Composable
fun ProductColorSelectorSection(
    product: Product,
    selectedColor: String,
    onColorSelected: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Text("SELECT COLOR", fontSize = 14.sp, color = Color(0xFF666666), letterSpacing = 0.5.sp)

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            product.colors.forEach { color ->
                val colorValue = when (color.uppercase()) {
                    "#9FBF8F" -> Color(0xFF9FBF8F)
                    "#D3C5B8" -> Color(0xFFD3C5B8)
                    "#2C2C2C" -> Color(0xFF2C2C2C)
                    "#FFFFFF" -> Color(0xFFFFFFFF)
                    "#000000" -> Color(0xFF000000)
                    "#FF0000" -> Color(0xFFFF0000)
                    "#0000FF" -> Color(0xFF0000FF)
                    else -> Color.Gray
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(colorValue)
                        .border(
                            width = 2.dp,
                            color = if (selectedColor == color) Color.Black else Color(0xFFCCCCCC),
                            shape = CircleShape
                        )
                        .clickable { onColorSelected(color) }
                ) {
                    if (selectedColor == color) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp)
                                .clip(CircleShape)
                                .border(2.dp, Color.White, CircleShape)
                        )
                    }
                }
            }
        }
    }
}

