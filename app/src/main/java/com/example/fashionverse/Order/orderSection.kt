package com.example.fashionverse.Order

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.fashionverse.ui.theme.productFont
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OrderSection(
    order: Order,
    onCancelOrder: (Order) -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }
    var showCancelDialog by remember { mutableStateOf(false) }

    // confirmation dialog
    if (showCancelDialog) {
        AlertDialog(
            containerColor = Color.White,
            onDismissRequest = { showCancelDialog = false },
            title = {
                Text(
                    text = "Cancel Order",
                    fontWeight = FontWeight.Medium,
                    color = productFont
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to cancel Order #${order.id.take(8)}? This cannot be undone.",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCancelDialog = false
                        onCancelOrder(order)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDD2222),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text("Yes, Cancel")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) {
                    Text("No", color = Color.Black)
                }
            }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Order #${order.id.take(8)}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = productFont
                )
                Text(
                    text = order.status.uppercase(),
                    fontSize = 12.sp,
                    color = when (order.status) {
                        "pending"   -> Color(0xFFFFA500)
                        "approved"  -> Color(0xFF9C27B0)
                        "shipped"   -> Color(0xFF2196F3)
                        "delivered" -> Color(0xFF22AA22)
                        "cancelled" -> Color(0xFFDD2222)
                        else        -> Color.Gray
                    }
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault()).format(Date(order.createdAt)),
                fontSize = 11.sp,
                color = Color(0xFF999999)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${order.items.size} item(s)",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
                Text(
                    text = "$ ${order.totalAmount}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = productFont
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            OrderTimeline(status = order.status)

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                onClick = { isExpanded = !isExpanded },
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    text = if (isExpanded) "Hide Items" else "View Items",
                    fontSize = 13.sp,
                    color = Color.Black
                )
            }

            if (isExpanded) {
                Divider(color = Color(0xFFEEEEEE))
                Spacer(modifier = Modifier.height(8.dp))
                order.items.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = item.photo,
                            contentDescription = item.title,
                            modifier = Modifier.size(60.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = item.title, fontSize = 14.sp, color = productFont)
                            Text(text = item.brand, fontSize = 12.sp, color = Color.Gray)
                            Text(
                                text = "Size: ${item.selectedSize}  Color: ${item.selectedColor}",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                        Text(
                            text = "x${item.quantity}",
                            fontSize = 13.sp,
                            color = productFont
                        )
                    }
                }
            }

            // show cancel button only when status is pending
            if (order.status == "pending") {
                Spacer(modifier = Modifier.height(8.dp))
                Divider(color = Color(0xFFEEEEEE))
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { showCancelDialog = true },
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDD2222),
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "CANCEL ORDER",
                        fontSize = 13.sp,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}

@Composable
fun OrderTimeline(status: String) {
    val steps = listOf("Pending", "Approved", "Shipped", "Delivered")
    val currentStep = when (status) {
        "pending" -> 0
        "approved" -> 1
        "shipped" -> 2
        "delivered" -> 3
        else -> -1 // cancelled
    }

    if (status == "cancelled") return

    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { index, step ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(if (index <= currentStep) Color.Black else Color(0xFFDDDDDD)),
                    contentAlignment = Alignment.Center
                ) {
                    if (index <= currentStep) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = step,
                    fontSize = 9.sp,
                    color = if (index <= currentStep) Color.Black else Color.Gray,
                    fontWeight = if (index == currentStep) FontWeight.Bold else FontWeight.Normal
                )
            }
            if (index < steps.size - 1) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(2.dp)
                        .background(if (index < currentStep) Color.Black else Color(0xFFDDDDDD))
                )
            }
        }
    }
}
