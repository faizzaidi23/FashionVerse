package com.example.fashionverse.productDetailScreenSections

import android.graphics.Color as AndroidColor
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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
        Text("SELECT COLOR", fontSize = 14.sp, color = Color(0xFF666666), letterSpacing = 0.5.sp, fontWeight = FontWeight.SemiBold)

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            product.colors.forEach { color ->
                val colorValue = try {
                    Color(AndroidColor.parseColor(color))
                } catch (e: Exception) {
                    Color.Gray
                }
                val isWhite = color.uppercase() == "#FFFFFF" || color.uppercase() == "#FFF" || color.uppercase() == "WHITE"

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(colorValue)
                            .border(
                                width = if (selectedColor == color) 2.dp else if (isWhite) 1.dp else 1.dp,
                                color = if (selectedColor == color) Color.Black else if (isWhite) Color(0xFFCCCCCC) else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { onColorSelected(color) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (selectedColor == color) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = if (isWhite || colorValue == Color.Black) Color.Black else Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = getColorName(color),
                        fontSize = 11.sp,
                        color = Color(0xFF666666),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

private fun getColorName(hexColor: String): String {
    return when (hexColor.uppercase()) {
        "#FFFFFF" -> "White"
        "#000000" -> "Black"
        "#FF0000" -> "Red"
        "#0000FF" -> "Blue"
        "#008000" -> "Green"
        "#FFFF00" -> "Yellow"
        "#800080" -> "Purple"
        "#FFA500" -> "Orange"
        "#A52A2A" -> "Brown"
        "#808080" -> "Gray"
        "#9FBF8F" -> "Light Green"
        "#D3C5B8" -> "Beige"
        "#2C2C2C" -> "Dark Gray"
        "#FFF" -> "White"
        "#000" -> "Black"
        else -> hexColor
    }
}

