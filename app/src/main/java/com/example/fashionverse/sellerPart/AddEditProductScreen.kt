package com.example.fashionverse.sellerPart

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.fashionverse.data.Product
import com.example.fashionverse.ui.theme.homeScreenHeader
import com.example.fashionverse.ui.theme.productFont

/*
This screen serves two purposes:
1. ADD mode  → productId is null  → empty form → calls viewModel.addProduct()
2. EDIT mode → productId is not null → form pre-filled with existing product data → calls viewModel.updateProduct()
*/

@Composable
fun AddEditProductScreen(
    navController: NavController,
    productId: String?,                          // null means ADD mode, non-null means EDIT mode
    viewModel: SellerViewModel = viewModel()
) {
    val products by viewModel.products
    val isLoading by viewModel.isLoading
    val successMessage by viewModel.successMessage
    val errorMessage by viewModel.errorMessage

    val snackbarHostState = remember { SnackbarHostState() }

    // local state for each form field
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }
    var material by remember { mutableStateOf("") }
    var dimensions by remember { mutableStateOf("") }
    var inStock by remember { mutableStateOf(true) }

    // comma-separated inputs that will be split into List<String>
    // example: "S,M,L,XL"  →  listOf("S","M","L","XL")
    var photosInput by remember { mutableStateOf("") }
    var sizesInput by remember { mutableStateOf("") }
    var colorsInput by remember { mutableStateOf("") }
    var categoryInput by remember { mutableStateOf("") }
    var careInput by remember { mutableStateOf("") }

    // if we are in EDIT mode, find the product and pre-fill the form fields
    LaunchedEffect(productId, products) {
        if (productId != null) {
            val existingProduct = products.find { it.id == productId }
            if (existingProduct != null) {
                title = existingProduct.title
                description = existingProduct.description
                price = existingProduct.price.toString()
                brand = existingProduct.brand
                material = existingProduct.material ?: ""
                dimensions = existingProduct.dimensions ?: ""
                inStock = existingProduct.inStock
                photosInput = existingProduct.photos.joinToString(",")
                sizesInput = existingProduct.sizes.joinToString(",")
                colorsInput = existingProduct.colors.joinToString(",")
                categoryInput = existingProduct.category.joinToString(",")
                careInput = existingProduct.careInstructions?.joinToString(",") ?: ""
            }
        }
    }

    // show snackbar on success and navigate back
    LaunchedEffect(successMessage) {
        successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
            navController.popBackStack()  // go back to seller dashboard after save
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
            AddEditHeader(
                isEditMode = productId != null,
                onBackClick = { navController.popBackStack() }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { internalPadding ->

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(internalPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color.Black)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(internalPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                item {
                    Text(
                        text = if (productId != null) "EDIT PRODUCT" else "ADD NEW PRODUCT",
                        fontSize = 12.sp,
                        letterSpacing = 1.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }

                // basic info card
                item {
                    FormCard(title = "BASIC INFO") {
                        FormField(
                            label = "Title",
                            value = title,
                            onValueChange = { title = it }
                        )
                        FormField(
                            label = "Brand",
                            value = brand,
                            onValueChange = { brand = it }
                        )
                        FormField(
                            label = "Price",
                            value = price,
                            onValueChange = { price = it },
                            keyboardType = KeyboardType.Number
                        )
                        FormField(
                            label = "Description",
                            value = description,
                            onValueChange = { description = it },
                            singleLine = false,
                            minLines = 3
                        )
                    }
                }

                // photos, sizes, colors, categories — comma separated
                item {
                    FormCard(title = "DETAILS") {
                        FormField(
                            label = "Photo URLs (comma separated)",
                            value = photosInput,
                            onValueChange = { photosInput = it },
                            singleLine = false,
                            minLines = 2
                        )
                        FormField(
                            label = "Sizes (comma separated, e.g. S,M,L,XL)",
                            value = sizesInput,
                            onValueChange = { sizesInput = it }
                        )
                        FormField(
                            label = "Colors (comma separated, e.g. #FFFFFF,#000000)",
                            value = colorsInput,
                            onValueChange = { colorsInput = it }
                        )
                        FormField(
                            label = "Categories (comma separated)",
                            value = categoryInput,
                            onValueChange = { categoryInput = it }
                        )
                    }
                }

                // optional fields card
                item {
                    FormCard(title = "OPTIONAL INFO") {
                        FormField(
                            label = "Material",
                            value = material,
                            onValueChange = { material = it }
                        )
                        FormField(
                            label = "Dimensions",
                            value = dimensions,
                            onValueChange = { dimensions = it }
                        )
                        FormField(
                            label = "Care Instructions (comma separated)",
                            value = careInput,
                            onValueChange = { careInput = it },
                            singleLine = false,
                            minLines = 2
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // in stock toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "In Stock",
                                fontSize = 14.sp,
                                color = productFont
                            )
                            Switch(
                                checked = inStock,
                                onCheckedChange = { inStock = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = Color.Black,
                                    uncheckedThumbColor = Color.White,
                                    uncheckedTrackColor = Color.Gray
                                )
                            )
                        }
                    }
                }

                // save button
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            // convert comma-separated strings back to lists, trim spaces
                            val photosList = photosInput
                                .split(",")
                                .map { it.trim() }
                                .filter { it.isNotEmpty() }

                            val sizesList = sizesInput
                                .split(",")
                                .map { it.trim() }
                                .filter { it.isNotEmpty() }

                            val colorsList = colorsInput
                                .split(",")
                                .map { it.trim() }
                                .filter { it.isNotEmpty() }

                            val categoryList = categoryInput
                                .split(",")
                                .map { it.trim() }
                                .filter { it.isNotEmpty() }

                            val careList = careInput
                                .split(",")
                                .map { it.trim() }
                                .filter { it.isNotEmpty() }

                            val product = Product(
                                id = productId ?: "",         // empty string for new product (Firestore will generate id)
                                title = title.trim(),
                                description = description.trim(),
                                price = price.trim().toIntOrNull() ?: 0,
                                photos = photosList,
                                sizes = sizesList,
                                colors = colorsList,
                                brand = brand.trim(),
                                category = categoryList,
                                inStock = inStock,
                                dimensions = dimensions.trim().ifEmpty { null },
                                material = material.trim().ifEmpty { null },
                                careInstructions = careList.ifEmpty { null }
                            )

                            if (productId != null) {
                                // EDIT mode — update existing document
                                viewModel.updateProduct(product)
                            } else {
                                // ADD mode — create new document
                                viewModel.addProduct(product)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Black,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = if (productId != null) "UPDATE PRODUCT" else "ADD PRODUCT",
                            fontSize = 14.sp,
                            letterSpacing = 1.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

// reusable card that wraps form fields with a section title
@Composable
fun FormCard(
    title: String,
    content: @Composable () -> Unit
) {
    androidx.compose.material3.Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = Color.White),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                fontSize = 11.sp,
                letterSpacing = 1.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
            content()
        }
    }
}

// reusable single text field
@Composable
fun FormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color.Black,
            unfocusedBorderColor = Color(0xFFCCCCCC),
            focusedLabelColor = Color.Black,
            unfocusedLabelColor = Color.Gray
        )
    )
}

// top bar for this screen
@Composable
fun AddEditHeader(
    isEditMode: Boolean,
    onBackClick: () -> Unit
) {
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
                text = if (isEditMode) "Edit Product" else "Add Product",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = productFont,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

