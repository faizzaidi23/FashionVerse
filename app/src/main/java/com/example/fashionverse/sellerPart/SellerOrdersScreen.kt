package com.example.fashionverse.sellerPart

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.fashionverse.Order.Order
import com.example.fashionverse.Order.OrderItem
import com.example.fashionverse.Sections.HomeScreenHeaderSection
import com.example.fashionverse.ui.theme.homeScreenHeader
import com.example.fashionverse.ui.theme.productFont
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SellerOrdersScreen(
    navController: NavController,
    viewModel: SellerViewModel = viewModel()
) {
    val orders by viewModel.sellerOrders
    val isLoading by viewModel.isLoading
    val successMessage by viewModel.successMessage
    val errorMessage by viewModel.errorMessage

    val snackbarHostState = remember { SnackbarHostState() }
    var selectedFilter by remember { mutableStateOf("All") }

    LaunchedEffect(Unit) {
        viewModel.fetchSellerOrders()
    }

    LaunchedEffect(successMessage) {
        successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 30.dp),
        containerColor = homeScreenHeader,
        topBar = {
            SellerOrdersHeader(onBackClick = { navController.popBackStack() })
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { internalPadding ->

        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(internalPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color.Black)
                }
            }

            orders.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(internalPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No Orders Yet",
                        fontSize = 16.sp,
                        color = productFont,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            else -> {
                val filteredOrders = if (selectedFilter == "All") orders
                else orders.filter { it.status.lowercase() == selectedFilter.lowercase() }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(internalPadding),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ALL ORDERS",
                                fontSize = 12.sp,
                                letterSpacing = 1.sp,
                                color = Color.Gray,
                                fontWeight = FontWeight.Medium
                            )
                            TextButton(onClick = { viewModel.fetchSellerOrders() }) {
                                Text("Refresh", color = Color.Black, fontSize = 13.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        val filters = listOf("All", "Pending", "Approved", "Shipped", "Delivered", "Cancelled")
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(filters) { filter ->
                                val isSelected = selectedFilter == filter
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (isSelected) Color.Black else Color.White,
                                    shadowElevation = 1.dp,
                                    modifier = Modifier.clickable { selectedFilter = filter }
                                ) {
                                    Text(
                                        text = filter,
                                        fontSize = 12.sp,
                                        color = if (isSelected) Color.White else Color.Black,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    if (filteredOrders.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No $selectedFilter orders",
                                    fontSize = 15.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    } else {
                        items(filteredOrders) { order ->
                            SellerOrderCard(
                                order = order,
                                onStatusChange = { orderId, newStatus ->
                                    viewModel.updateOrderStatus(orderId, newStatus)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SellerOrderCard(
    order: Order,
    onStatusChange: (String, String) -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                StatusBadge(status = order.status)
            }

            Text(
                text = SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault()).format(Date(order.createdAt)),
                fontSize = 11.sp,
                color = Color(0xFF999999)
            )

            Divider(color = Color(0xFFEEEEEE))

            Text(
                text = "BUYER INFO",
                fontSize = 11.sp,
                letterSpacing = 1.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )

            if (order.buyerName.isNotEmpty()) {
                BuyerInfoRow(label = "Name", value = order.buyerName)
            }
            if (order.buyerPhone.isNotEmpty()) {
                BuyerInfoRow(label = "Phone", value = order.buyerPhone)
            }
            if (order.buyerAddress.isNotEmpty()) {
                BuyerInfoRow(label = "Address", value = order.buyerAddress)
            }

            Divider(color = Color(0xFFEEEEEE))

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
                    text = "₹ ${order.totalAmount}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = productFont
                )
            }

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
                Spacer(modifier = Modifier.height(4.dp))

                order.items.forEach { item ->
                    SellerOrderItemRow(item = item)
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            Divider(color = Color(0xFFEEEEEE))

            Text(
                text = "UPDATE STATUS",
                fontSize = 11.sp,
                letterSpacing = 1.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (order.status) {
                    "pending" -> {
                        StatusButton(
                            label = "Approve",
                            color = Color(0xFF22AA22),
                            onClick = { onStatusChange(order.id, "approved") }
                        )
                    }
                    "approved" -> {
                        StatusButton(
                            label = "Mark Shipped",
                            color = Color(0xFF2196F3),
                            onClick = { onStatusChange(order.id, "shipped") }
                        )
                    }
                    "shipped" -> {
                        StatusButton(
                            label = "Mark Delivered",
                            color = Color(0xFF22AA22),
                            onClick = { onStatusChange(order.id, "delivered") }
                        )
                    }
                    "delivered" -> {
                        Text(
                            text = "Order Complete",
                            fontSize = 13.sp,
                            color = Color(0xFF22AA22),
                            fontWeight = FontWeight.Medium
                        )
                    }
                    "cancelled" -> {
                        Text(
                            text = "Order Cancelled",
                            fontSize = 13.sp,
                            color = Color(0xFFDD2222),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SellerOrderItemRow(item: OrderItem) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Card(
            modifier = Modifier.size(60.dp),
            shape = RoundedCornerShape(8.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            AsyncImage(
                model = item.photo,
                contentDescription = item.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.width(13.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(text = item.title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = productFont)
            Text(text = item.brand, fontSize = 12.sp, color = Color.Gray)
            Text(
                text = "Size: ${item.selectedSize}   Color: ${item.selectedColor}",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }

        Text(
            text = "x${item.quantity}",
            fontSize = 13.sp,
            color = productFont,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun BuyerInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = "$label:", fontSize = 13.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
        Text(text = value, fontSize = 13.sp, color = productFont)
    }
}

@Composable
fun StatusBadge(status: String) {
    val color = when (status) {
        "pending"   -> Color(0xFFFFA500)
        "approved"  -> Color(0xFF9C27B0)
        "shipped"   -> Color(0xFF2196F3)
        "delivered" -> Color(0xFF22AA22)
        "cancelled" -> Color(0xFFDD2222)
        else        -> Color.Gray
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = color.copy(alpha = 0.12f)
    ) {
        Text(
            text = status.uppercase(),
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = color,
            letterSpacing = 0.5.sp,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun StatusButton(label: String, color: Color, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = Color.White
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(text = label, fontSize = 13.sp, letterSpacing = 0.5.sp)
    }
}

@Composable
fun SellerOrdersHeader(onBackClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = homeScreenHeader,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.Black
                )
            }
            Text(
                text = "All Orders",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = productFont,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}