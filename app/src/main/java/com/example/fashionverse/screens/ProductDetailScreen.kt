package com.example.fashionverse.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.fashionverse.Sections.BottomBar
import com.example.fashionverse.Sections.HomeScreenHeaderSection
import com.example.fashionverse.ViewModels.ProductDetailViewModel
import com.example.fashionverse.ui.theme.homeScreenHeader

@Composable
fun ProductDetailScreen(
    navController: NavController,
    productId: String,
    viewModel: ProductDetailViewModel = viewModel()
) {
    LaunchedEffect(productId) {
        viewModel.loadProduct(productId = productId)
    }

    val product by viewModel.product
    val isLoading by viewModel.isLoading
    val errorMessage by viewModel.errorMessage

    Scaffold(
        modifier = Modifier.fillMaxSize().padding(top = 30.dp),
        containerColor = homeScreenHeader,
        topBar = { HomeScreenHeaderSection() },
        bottomBar = { BottomBar(navController = navController) }
    ) { internalPadding ->

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(internalPadding).background(color = homeScreenHeader),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color.Black)
            }
        } else if (errorMessage != null) {
            Column(
                modifier = Modifier.fillMaxSize().padding(internalPadding).background(color = homeScreenHeader),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("Error: $errorMessage")
            }
        } else {
            val currentProduct = product
            if (currentProduct == null) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(internalPadding).background(color = homeScreenHeader),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Product not found")
                }
            } else {
                val pagerState = rememberPagerState(pageCount = { currentProduct.photos.size })
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(internalPadding)
                ) {
                    item { Text("welcome to the product detail screen") }
                }
            }
        }
    }
}