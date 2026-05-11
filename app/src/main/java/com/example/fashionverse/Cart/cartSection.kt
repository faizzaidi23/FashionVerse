package com.example.fashionverse.Cart

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import coil.compose.AsyncImage
import com.example.fashionverse.ui.theme.productFont

@Composable
fun CartSection(
    cartItem: CartItem,
    onRemove: (CartItem) -> Unit,
    onIncrease: (CartItem) -> Unit,
    onDecrease: (CartItem) -> Unit,
    onCardClick:(String)-> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable{onCardClick(cartItem.productId)},
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Product Image
            AsyncImage(
                model = cartItem.photo,
                contentDescription = cartItem.title,
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Product Details
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    // Title and Brand
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = cartItem.title,
                            fontSize = 16.sp,
                            color = productFont,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = cartItem.brand,
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                    }

                    // Delete Icon
                    IconButton(
                        onClick = { onRemove(cartItem) },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Remove",
                            tint = Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Size and Color
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Size: ${cartItem.selectedSize}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = "Color: ${cartItem.selectedColor}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Added: ${SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(Date(cartItem.addedAt))}",
                    fontSize = 11.sp,
                    color = Color(0xFF999999)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Price and Quantity Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$ ${cartItem.price * cartItem.quantity}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = productFont
                    )

                    // Quantity Controls
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Decrease Button
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF5F5F5))
                                .border(1.dp, Color(0xFFCCCCCC), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            TextButton(
                                onClick = {
                                    if (cartItem.quantity > 1) onDecrease(cartItem)
                                },
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(
                                    text = "−",
                                    fontSize = 16.sp,
                                    color = if (cartItem.quantity > 1) Color.Black else Color.Gray
                                )
                            }
                        }

                        Text(
                            text = "${cartItem.quantity}",
                            fontSize = 16.sp,
                            color = productFont
                        )

                        // Increase Button
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color.Black),
                            contentAlignment = Alignment.Center
                        ) {
                            TextButton(
                                onClick = { onIncrease(cartItem) },
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(
                                    text = "+",
                                    fontSize = 16.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}