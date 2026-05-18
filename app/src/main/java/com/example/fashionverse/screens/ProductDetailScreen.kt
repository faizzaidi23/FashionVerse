package com.example.fashionverse.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.fashionverse.Cart.CartItem
import com.example.fashionverse.Cart.cartViewModel
import com.example.fashionverse.Cart.cartViewModelFactory
import com.example.fashionverse.WishList.WishListItem
import com.example.fashionverse.WishList.WishListViewModel
import com.example.fashionverse.Sections.BottomBar
import com.example.fashionverse.ViewModels.ProductDetailViewModel
import com.example.fashionverse.productDetailScreenSections.ProductAddToCartSection
import com.example.fashionverse.productDetailScreenSections.ProductColorSelectorSection
import com.example.fashionverse.productDetailScreenSections.ProductDescriptionAccordionSection
import com.example.fashionverse.productDetailScreenSections.ProductImageCarouselSection
import com.example.fashionverse.productDetailScreenSections.ProductInfoSection
import com.example.fashionverse.productDetailScreenSections.ProductSizeSelectorSection
import com.example.fashionverse.sellerPart.SellerViewModel
import com.example.fashionverse.ui.theme.homeScreenHeader
import com.example.fashionverse.ui.theme.productFont

@Composable
fun ProductDetailScreen(
    navController: NavController,
    productId: String,
    viewModel: ProductDetailViewModel = viewModel(),
    cartViewModel: cartViewModel = viewModel(factory = cartViewModelFactory()),
    wishListViewModel: WishListViewModel,
    sellerViewModel: SellerViewModel = viewModel()
) {
    LaunchedEffect(productId) {
        viewModel.loadProduct(productId = productId)
    }

    val product by viewModel.product
    val isLoading by viewModel.isLoading
    val errorMessage by viewModel.errorMessage
    val relatedProducts by viewModel.relatedProducts
    val isSeller by sellerViewModel.isSeller
    val wishListItems by wishListViewModel.wishListItems.collectAsState()

    // collect wishlist messages into Compose state
    val wishListSuccess by wishListViewModel.successMessage.collectAsState()
    val wishListError by wishListViewModel.errorMessage.collectAsState()

    var selectedSize by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf("") }

    val snackbarHostState = remember { SnackbarHostState() }

    // Check if current user is a seller when screen opens
    LaunchedEffect(Unit) {
        sellerViewModel.checkIfSeller()
    }

    /*
    since showSnackbar expects string to be  put inside it we cannot pass String? that's why we are using let here

    */

    LaunchedEffect(cartViewModel.successMessage){
        cartViewModel.successMessage?.let{

            /*
            This block will run only if the successMessage is NOT null
            it = the actual non null string value
            */

            // showSnackbar is a suspend function so this is safe inside LaunchedEffect
            snackbarHostState.showSnackbar(it)
            cartViewModel.clearMessage()
        }
    }

    LaunchedEffect(cartViewModel.errorMessage){
        cartViewModel.errorMessage?.let{
            snackbarHostState.showSnackbar(it)
            cartViewModel.clearMessage()
        }
    }

    // wishlist snackbar messages — collect StateFlow values and react to them
    LaunchedEffect(wishListSuccess) {
        wishListSuccess?.let {
            snackbarHostState.showSnackbar(it)
            wishListViewModel.clearMessage()
        }
    }

    LaunchedEffect(wishListError) {
        wishListError?.let {
            snackbarHostState.showSnackbar(it)
            wishListViewModel.clearMessage()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 30.dp),
        containerColor = homeScreenHeader,
        topBar = { ProductDetailHeader(onBackClick = { navController.popBackStack() }) },
        bottomBar = { BottomBar(navController = navController, cartCount = 0) },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { internalPadding ->

        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(internalPadding)
                        .background(homeScreenHeader),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color.Black)
                }
            }

            errorMessage != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(internalPadding)
                        .background(homeScreenHeader),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Error: $errorMessage")
                }
            }

            product == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(internalPadding)
                        .background(homeScreenHeader),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Product not found")
                }
            }

            else -> {
                val currentProduct = product!!
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(internalPadding)
                        .padding(bottom = 16.dp)
                ) {
                    item {
                        ProductImageCarouselSection(photos = currentProduct.photos)
                    }

                    item {
                        ProductInfoSection(product = currentProduct)
                    }
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        ProductSizeSelectorSection(
                            product = currentProduct,
                            selectedSize = selectedSize,
                            onSizeSelected = { selectedSize = it }
                        )
                    }

                    // 4. Color Selector
                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                        ProductColorSelectorSection(
                            product = currentProduct,
                            selectedColor = selectedColor,
                            onColorSelected = { selectedColor = it }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                        ProductDescriptionAccordionSection(product = currentProduct)
                    }

                    item {
                        if (relatedProducts.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "YOU MAY ALSO LIKE",
                                fontSize = 12.sp,
                                letterSpacing = 1.sp,
                                color = Color.Gray,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(relatedProducts) { product ->
                                    Card(
                                        modifier = Modifier
                                            .width(140.dp)
                                            .clickable { navController.navigate("productDetail/${product.id}") },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                    ) {
                                        Column {
                                            AsyncImage(
                                                model = product.photos.firstOrNull(),
                                                contentDescription = product.title,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(140.dp),
                                                contentScale = ContentScale.Crop
                                            )
                                            Column(modifier = Modifier.padding(8.dp)) {
                                                Text(
                                                    text = product.title,
                                                    fontSize = 12.sp,
                                                    color = productFont,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "₹ ${product.price}",
                                                    fontSize = 13.sp,
                                                    color = productFont,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        ProductAddToCartSection(
                            product = currentProduct,
                            selectedSize = selectedSize,
                            selectedColor = selectedColor,
                            isSeller = isSeller,
                            isInWishlist = wishListItems.any { it.productId == currentProduct.id },
                            onAddToCart = {
                                cartViewModel.addToCart(
                                    CartItem(
                                        productId=currentProduct.id,
                                        title=currentProduct.title,
                                        price=currentProduct.price,
                                        photo=currentProduct.photos.firstOrNull()?:"",
                                        brand = currentProduct.brand,
                                        selectedSize=selectedSize,
                                        selectedColor = selectedColor,
                                        quantity = 1,
                                        addedAt = System.currentTimeMillis()
                                    )
                                )
                            },
                            onAddToWishList = {
                                val wishListItem = wishListItems.find {
                                    it.productId == currentProduct.id
                                }
                                if (wishListItem != null) {
                                    wishListViewModel.removeFromWishList(wishListItem)
                                } else {
                                    wishListViewModel.addToWishList(
                                        WishListItem(
                                            productId = currentProduct.id,
                                            title = currentProduct.title,
                                            price = currentProduct.price,
                                            photo = currentProduct.photos.firstOrNull() ?: "",
                                            brand = currentProduct.brand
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

@Composable
private fun ProductDetailHeader(onBackClick: () -> Unit) {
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
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.Black
                )
            }
        }
    }
}
