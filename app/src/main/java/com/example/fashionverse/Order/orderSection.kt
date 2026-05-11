package com.example.fashionverse.Order

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.fashionverse.ui.theme.productFont


@Composable
fun OrderSection(order: Order){
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier=Modifier.fillMaxWidth(),
        shape= RoundedCornerShape(12.dp),
        colors= CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ){
        Column(
            modifier=Modifier.fillMaxWidth().padding(16.dp)
        ){
            Row(
                modifier=Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ){
              Text(
                  text="Order #${order.id.take(8)}",
                  fontSize=14.sp,
                  fontWeight = FontWeight.Medium,
                  color= productFont
              )
                Text(
                    text = order.status.uppercase(),
                    fontSize = 12.sp,
                    color = when (order.status) {
                        "pending" -> Color(0xFFFFA500)
                        "approved" -> Color(0xFF9C27B0)
                        "shipped" -> Color(0xFF2196F3)
                        "delivered" -> Color(0xFF22AA22)
                        else -> Color.Gray
                    }
                )
            }

            Spacer(modifier=Modifier.height(4.dp))

            Text(
                text = SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault()).format(Date(order.createdAt)),
                fontSize = 11.sp,
                color = Color(0xFF999999)
            )

            Spacer(modifier=Modifier.height(8.dp))

            Row(
                modifier=Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ){
                Text(
                    text="${order.items.size} item(s)",
                    fontSize=13.sp,
                    color=Color.Gray
                )
                Text(
                    text="$ ${order.totalAmount}",
                    fontSize=15.sp,
                    fontWeight=FontWeight.Medium,
                    color=productFont
                )
            }

            Spacer(modifier=Modifier.height(8.dp))

            TextButton(
                onClick={isExpanded=!isExpanded},
                contentPadding= PaddingValues(0.dp)
            ){
                Text(
                    text=if(isExpanded) "Hide Items" else "View Items",
                    fontSize=13.sp,
                    color=Color.Black
                )
            }

            if(isExpanded){
                Divider(color=Color(0xFFEEEEEE))
                Spacer(modifier=Modifier.height(8.dp))
                order.items.forEach{item->
                    Row(
                        modifier=Modifier.fillMaxWidth().padding(vertical=6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ){
                        AsyncImage(
                            model=item.photo,
                            contentDescription=item.title,
                            modifier=Modifier.size(60.dp)
                        )
                        Spacer(modifier=Modifier.width(12.dp))
                        Column(modifier=Modifier.weight(1f)){
                            Text(text=item.title, fontSize=14.sp, color=productFont)
                            Text(text=item.brand, fontSize=12.sp, color=Color.Gray)
                            Text(
                                text="Size: ${item.selectedSize}  Color: ${item.selectedColor}",
                                fontSize=12.sp,
                                color=Color.Gray
                            )
                        }
                        Text(
                            text="x${item.quantity}",
                            fontSize=13.sp,
                            color=productFont
                        )
                    }
                }
            }
        }
    }
}