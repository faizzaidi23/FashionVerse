package com.example.fashionverse.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.fashionverse.Cart.CartSection
import com.example.fashionverse.Cart.cartViewModel
import com.example.fashionverse.Cart.cartViewModelFactory
import com.example.fashionverse.Order.Order
import com.example.fashionverse.Order.OrderItem
import com.example.fashionverse.Order.orderViewModel
import com.example.fashionverse.Order.orderViewModelFactory
import com.example.fashionverse.Sections.BottomBar
import com.example.fashionverse.Sections.HomeScreenHeaderSection
import com.example.fashionverse.profile.ProfileViewModel
import com.example.fashionverse.sellerPart.SellerViewModel
import com.example.fashionverse.ui.theme.homeScreenHeader
import com.example.fashionverse.ui.theme.productFont
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

@Composable
fun CartScreen(
    navController: NavController,
    viewModel: cartViewModel = viewModel(factory = cartViewModelFactory()),
    orderViewModel: orderViewModel = viewModel(factory = orderViewModelFactory()),
    sellerViewModel: SellerViewModel = viewModel(),
    profileViewModel: ProfileViewModel = viewModel()
){
    val isSeller = sellerViewModel.isSeller.value
    val isSellerLoading = sellerViewModel.isLoading.value

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        sellerViewModel.checkIfSeller()
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
        if (userId.isNotEmpty()) {
            profileViewModel.loadProfile(userId)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().padding(top = 30.dp),
        containerColor = homeScreenHeader,
        topBar = { HomeScreenHeaderSection() },
        bottomBar = { BottomBar(navController = navController, cartCount = viewModel.totalQuantity) },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { internalpadding ->

        when {
            viewModel.isLoading || isSellerLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(internalpadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color.Black)
                }
            }
            isSeller -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(internalpadding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "You are a Seller",
                            fontSize = 18.sp,
                            color = productFont,
                            letterSpacing = 0.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Cart is not available for sellers",
                            fontSize = 16.sp,
                            color = Color.Gray,
                            letterSpacing = 0.3.sp
                        )
                        Button(
                            onClick = { navController.popBackStack() },
                            shape = RoundedCornerShape(28.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Black,
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                "Go Back",
                                fontSize = 14.sp,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }
            }

            viewModel.cartItems.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(internalpadding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Your Cart is Empty",
                            fontSize = 18.sp,
                            color = productFont,
                            letterSpacing = 0.5.sp
                        )
                        Button(
                            onClick = { navController.popBackStack() },
                            shape = RoundedCornerShape(28.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Black,
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                "Continue Shopping",
                                fontSize = 14.sp,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }
            }

            else -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(internalpadding)
                ) {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(viewModel.cartItems) { cartItem ->
                            CartSection(
                                cartItem = cartItem,
                                onRemove = { viewModel.removeFromCart(it) },
                                onIncrease = { viewModel.updateQuantity(it, it.quantity + 1) },
                                onDecrease = {
                                    if (it.quantity > 1) {
                                        viewModel.updateQuantity(it, it.quantity - 1)
                                    }
                                },
                                onCardClick = { productId ->
                                    navController.navigate("productDetail/$productId")
                                }
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color.White,
                        shadowElevation = 8.dp
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Total Items", fontSize = 14.sp, color = Color.Gray)
                                Text(text = "${viewModel.totalQuantity}", fontSize = 14.sp, color = productFont)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Total Price", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = productFont)
                                Text(text = "₹ ${viewModel.totalPrice}", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = productFont)
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Button(
                                onClick = {
                                    val profile = profileViewModel.userProfile
                                    if (profile.name.isBlank() || profile.phone.isBlank() || profile.address.isBlank()) {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Please complete your profile (name, phone, address) before ordering")
                                        }
                                    } else {
                                        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
                                        val order = Order(
                                            userId = userId,
                                            items = viewModel.cartItems.map { cartItem ->
                                                OrderItem(
                                                    productId = cartItem.productId,
                                                    title = cartItem.title,
                                                    price = cartItem.price,
                                                    photo = cartItem.photo,
                                                    brand = cartItem.brand,
                                                    selectedSize = cartItem.selectedSize,
                                                    selectedColor = cartItem.selectedColor,
                                                    quantity = cartItem.quantity
                                                )
                                            },
                                            totalAmount = viewModel.totalPrice,
                                            status = "pending",
                                            createdAt = System.currentTimeMillis()
                                        )
                                        orderViewModel.placeOrder(order)
                                        viewModel.cartItems.forEach{viewModel.removeFromCart(it) }
                                        navController.navigate("orderScreen")
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(28.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.Black,
                                    contentColor = Color.White
                                )
                            ) {
                                Text(text = "Proceed to checkout", fontSize = 14.sp, letterSpacing = 1.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}