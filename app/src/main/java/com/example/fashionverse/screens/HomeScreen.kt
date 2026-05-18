package com.example.fashionverse.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.fashionverse.Sections.BottomBar
import com.example.fashionverse.Sections.HomeScreenHeaderSection
import com.example.fashionverse.Sections.ProductSection
import com.example.fashionverse.ViewModels.HomeViewModel
import com.example.fashionverse.WishList.WishListItem
import com.example.fashionverse.WishList.WishListViewModel
import com.example.fashionverse.ui.theme.homeScreenHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = viewModel(),
    wishListViewModel: WishListViewModel,
    onProductClick: (String) -> Unit
) {
    val products by viewModel.products
    val isLoading by viewModel.isLoading
    val errorMessage by viewModel.errorMessage
    val wishListItems by wishListViewModel.wishListItems.collectAsState()
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Tops", "Bottoms", "Dresses", "Outerwear", "Accessories", "Shoes", "Formal", "Casual")
    val filteredProducts = if (selectedCategory == "All") products else products.filter { it.category.contains(selectedCategory) }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 30.dp),
        topBar = { HomeScreenHeaderSection() },
        bottomBar = { BottomBar(navController = navController, cartCount = 0) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {navController.navigate("styleAssistant")},
                containerColor=Color.Black,
                contentColor = Color.White,
                shape=RoundedCornerShape(16.dp)
            ) {
                Text("✨", fontSize = 20.sp)
            }
        }
    ) { internalPadding ->

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(internalPadding).background(color = homeScreenHeader),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color.Black)
            }
        } else if (errorMessage != null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(internalPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "Error: $errorMessage")
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { viewModel.retry() }) {
                        Text("Retry")
                    }
                }
            }
        } else if (products.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(internalPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("No Products Available")
            }
        } else {
            val pullToRefreshState = rememberPullToRefreshState()
            PullToRefreshBox(
                isRefreshing = isLoading,
                onRefresh = { viewModel.refresh() },
                state = pullToRefreshState,
                modifier = Modifier.fillMaxSize().padding(internalPadding)
            ) {
                LazyVerticalGrid(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(color = homeScreenHeader),
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    state = rememberLazyGridState()
                ) {
                    item(span = { GridItemSpan(2) }) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(categories) { category ->
                                val isSelected = selectedCategory == category
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (isSelected) Color.Black else Color.White,
                                    shadowElevation = 1.dp,
                                    modifier = Modifier.clickable { selectedCategory = category }
                                ) {
                                    Text(
                                        text = category,
                                        fontSize = 12.sp,
                                        color = if (isSelected) Color.White else Color.Black,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                    items(filteredProducts.size) { index ->
                        val product = filteredProducts[index]
                        val wishListItem = wishListItems.find { it.productId == product.id }
                        ProductSection(
                            title = product.title,
                            price = product.price,
                            photos = product.photos,
                            productId = product.id,
                            isInWishlist = wishListItem != null,
                            onProductClick = { onProductClick(product.id) },
                            onAddToWishList = {
                                if (wishListItem != null) {
                                    wishListViewModel.removeFromWishList(wishListItem)
                                } else {
                                    wishListViewModel.addToWishList(
                                        WishListItem(
                                            productId = product.id,
                                            title = product.title,
                                            price = product.price,
                                            photo = product.photos.firstOrNull() ?: "",
                                            brand = product.brand
                                        )
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}