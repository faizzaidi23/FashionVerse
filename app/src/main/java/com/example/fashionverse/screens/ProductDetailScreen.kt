package com.example.fashionverse.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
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
        } else{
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
                    item {
                        Box(modifier=Modifier.fillMaxWidth().height(400.dp)){
                            HorizontalPager(
                                state=pagerState,
                                modifier=Modifier.fillMaxSize()
                            ){
                                page->
                                AsyncImage(
                                    model=currentProduct.photos[page],
                                    contentDescription = null,
                                    modifier=Modifier.fillMaxSize(),
                                    contentScale=ContentScale.Fit
                                )
                            }
                            //Dots indicator-->visible only when there is more than one  image
                            if(currentProduct.photos.size>1){
                                Row(
                                    modifier=Modifier.align(Alignment.BottomCenter)
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ){
                                  repeat(currentProduct.photos.size){
                                      index->
                                      Box(modifier=Modifier.size(if(pagerState.currentPage==index)10.dp else 7.dp)
                                          .clip(CircleShape)
                                          .background(
                                              if(pagerState.currentPage==index)Color.White
                                              else Color.White.copy(alpha=0.5f)
                                          )
                                      )

                                  }
                                }
                            }
                        }
                    }
                    //Now the title part
                    item{
                        Text(product?.title ?: "No title Visible",fontSize=24.sp)
                    }

                }
            }
        }
    }
}