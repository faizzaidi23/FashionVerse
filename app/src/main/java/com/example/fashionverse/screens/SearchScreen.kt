package com.example.fashionverse.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.fashionverse.Sections.BottomBar
import com.example.fashionverse.Sections.HomeScreenHeaderSection
import com.example.fashionverse.Sections.ProductSection
import com.example.fashionverse.WishList.WishListItem
import com.example.fashionverse.WishList.WishListViewModel
import com.example.fashionverse.search.SearchViewModel
import com.example.fashionverse.ui.theme.homeScreenHeader
import com.example.fashionverse.ui.theme.productFont

@Composable
fun SearchScreen(
    navController: NavController,
    viewModel: SearchViewModel = viewModel(),
    wishListViewModel: WishListViewModel
) {
    val searchQuery by viewModel.searchQuery
    val filteredProducts by viewModel.filteredProducts
    val isLoading by viewModel.isLoading
    val errorMessage by viewModel.errorMessage
    val wishListItems by wishListViewModel.wishListItems.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize().padding(top = 30.dp),
        containerColor = homeScreenHeader,
        topBar = { HomeScreenHeaderSection() },
        bottomBar = { BottomBar(navController = navController, cartCount = 0) }
    ) { internalPadding ->

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(internalPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = productFont)
            }
        } else if (errorMessage != null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(internalPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = errorMessage ?: "Something went wrong",
                    color = productFont
                )
            }
        } else {
            LazyVerticalGrid(
                modifier = Modifier.fillMaxSize().padding(internalPadding),
                columns = GridCells.Fixed(2),
                state = rememberLazyGridState(),
                verticalArrangement = Arrangement.spacedBy(5.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                contentPadding = PaddingValues(8.dp)
            ) {
                item(span = { GridItemSpan(2) }) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { newText -> viewModel.onSearchQueryChange(newText) },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        placeholder = {
                            Text(
                                text = "Search by name or brand..",
                                color = productFont.copy(alpha = 0.5f)
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = productFont
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Black,
                            unfocusedBorderColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedTextColor = Color.Black,
                            cursorColor = Color.Black
                        ),
                        singleLine = true
                    )
                }

                if (filteredProducts.isEmpty()) {
                    item(span = { GridItemSpan(2) }) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "No products found", color = productFont)
                        }
                    }
                }

                items(filteredProducts, key = { it.id }) { product ->
                    val isInWishlist = wishListItems.any { it.productId == product.id }

                    ProductSection(
                        title = product.title,
                        price = product.price,
                        photos = product.photos,
                        productId = product.id,
                        isInWishlist = isInWishlist,
                        onProductClick = {
                            navController.navigate("productDetail/${product.id}")
                        },
                        onAddToWishList = {
                            if (isInWishlist) {
                                val item = wishListItems.find { it.productId == product.id }
                                item?.let { wishListViewModel.removeFromWishList(it) }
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