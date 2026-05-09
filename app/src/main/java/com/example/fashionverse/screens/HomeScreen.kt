package com.example.fashionverse.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.fashionverse.Sections.BottomBar
import com.example.fashionverse.Sections.HomeScreenHeaderSection
import com.example.fashionverse.Sections.ProductSection
import com.example.fashionverse.ViewModels.HomeViewModel
import com.example.fashionverse.WishList.WishListItem
import com.example.fashionverse.WishList.WishListViewModel
import com.example.fashionverse.WishList.WishListViewModelFactory
import com.example.fashionverse.ui.theme.homeScreenHeader
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.ui.graphics.Color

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

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 30.dp),
        topBar = { HomeScreenHeaderSection() },
        bottomBar = { BottomBar(navController = navController) }
    ) { internalPadding ->
        //        Column(
//            modifier=Modifier.fillMaxSize().padding(internalPadding),
//            horizontalAlignment =Alignment.CenterHorizontally,
//            verticalArrangement = Arrangement.Center
//        ){
//          Text("Welcome to the home screen")
//        }

//        LazyVerticalGrid(
//            modifier=Modifier.fillMaxSize().padding(internalPadding).background(color = homeScreenHeader),
//            columns=GridCells.Fixed(2),
//            horizontalArrangement = Arrangement.spacedBy(5.dp),
//            verticalArrangement = Arrangement.spacedBy(5.dp),
//            state = rememberLazyGridState()
//        ){
//            item{
//                ProductSection(
//                title = "21WN reversible angora cardigan",
//                description = "Comfortable  child  wear brand",
//                price=120,
//                photos = listOf(R.drawable.prod1)
//            )
//            }
//
//            item{
//                ProductSection(
//                    title = "21WN reversible angora cardigan",
//                    description = "Comfortable  child  wear brand",
//                    price=150,
//                    photos = listOf(R.drawable.prod2)
//                )
//            }
//            item{
//                ProductSection(
//                    title = "21WN reversible angora cardigan",
//                    description = "Comfortable  child  wear brand",
//                    price=150,
//                    photos = listOf(R.drawable.prod3)
//                )
//            }
//            item{
//                ProductSection(
//                    title = "21WN reversible angora cardigan",
//                    description = "Comfortable  child  wear brand",
//                    price=150,
//                    photos = listOf(R.drawable.prod4)
//                )
//            }
//            item{
//                ProductSection(
//                    title = "21WN reversible angora cardigan",
//                    description = "Comfortable  child  wear brand",
//                    price=150,
//                    photos = listOf(R.drawable.prod1)
//                )
//            }
//            item{
//                ProductSection(
//                    title = "21WN reversible angora cardigan",
//                    description = "Comfortable  child  wear brand",
//                    price=150,
//                    photos = listOf(R.drawable.prod2)
//                )
//            }
//            item{
//                ProductSection(
//                    title = "21WN reversible angora cardigan",
//                    description = "Comfortable  child  wear brand",
//                    price=150,
//                    photos = listOf(R.drawable.prod3)
//                )
//            }
//            item{
//                ProductSection(
//                    title = "21WN reversible angora cardigan",
//                    description = "Comfortable  child  wear brand",
//                    price=150,
//                    photos = listOf(R.drawable.prod4)
//                )
//            }
//            item{
//                ProductSection(
//                    title = "21WN reversible angora cardigan",
//                    description = "Comfortable  child  wear brand",
//                    price=150,
//                    photos = listOf(R.drawable.prod1)
//                )
//            }
//            item{
//                ProductSection(
//                    title = "21WN reversible angora cardigan",
//                    description = "Comfortable  child  wear brand",
//                    price=150,
//                    photos = listOf(R.drawable.prod2)
//                )
//            }
//            item{
//                ProductSection(
//                    title = "21WN reversible angora cardigan",
//                    description = "Comfortable  child  wear brand",
//                    price=150,
//                    photos = listOf(R.drawable.prod3)
//                )
//            }
//            item{
//                ProductSection(
//                    title = "21WN reversible angora cardigan",
//                    description = "Comfortable  child  wear brand",
//                    price=150,
//                    photos = listOf(R.drawable.prod4)
//                )
//            }
//            item{
//                ProductSection(
//                    title = "21WN reversible angora cardigan",
//                    description = "Comfortable  child  wear brand",
//                    price=150,
//                    photos = listOf(R.drawable.prod2)
//                )
//            }
//            item{
//                ProductSection(
//                    title = "21WN reversible angora cardigan",
//                    description = "Comfortable  child  wear brand",
//                    price=150,
//                    photos = listOf(R.drawable.prod2)
//                )
//            }
//
//        }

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
                    contentPadding=PaddingValues(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    state = rememberLazyGridState()
                ) {
                    items(products.size) { index ->
                        val product = products[index]

                        val wishListItem = wishListItems.find {
                            it.productId == product.id
                        }
                        ProductSection(
                            title = product.title,
                            price = product.price,
                            photos = product.photos,
                            productId = product.id,
                            isInWishlist = wishListItem!=null,
                            onProductClick = { onProductClick(product.id) },
                            onAddToWishList = {
                                if(wishListItem!=null){
                                    wishListViewModel.removeFromWishList(wishListItem)
                                }else{
                                    wishListViewModel.addToWishList(
                                        WishListItem(
                                            productId=product.id,
                                            title=product.title,
                                            price=product.price,
                                            photo=product.photos.firstOrNull()?:"",
                                            brand=product.brand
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