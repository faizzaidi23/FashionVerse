package com.example.fashionverse.sellerPart

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.fashionverse.data.Product
import com.example.fashionverse.ui.theme.homeScreenHeader
import java.io.File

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

    // Holds URIs of images picked from camera or gallery (not yet uploaded)
    var selectedImageUris by remember { mutableStateOf<List<Uri>>(emptyList()) }

    // Multi-select state for dialogs
    var showSizesDialog by remember { mutableStateOf(false) }
    var showColorsDialog by remember { mutableStateOf(false) }
    var showCategoriesDialog by remember { mutableStateOf(false) }

    var selectedSizes by remember { mutableStateOf(setOf<String>()) }
    var selectedColors by remember { mutableStateOf(setOf<String>()) }
    var selectedCategories by remember { mutableStateOf(setOf<String>()) }

    // Validation states
    var sizesError by remember { mutableStateOf(false) }
    var colorsError by remember { mutableStateOf(false) }

    // Get context at composable level for use in onClick lambda
    val context = LocalContext.current

    // Predefined options
    val sizeOptions = listOf("XS", "S", "M", "L", "XL", "XXL")
    val colorOptions = listOf(
        "Black", "White", "Gray", "Navy", "Beige", "Khaki", "Cream",
        "Red", "Burgundy", "Maroon", "Coral", "Salmon",
        "Blue", "Navy Blue", "Royal Blue", "Sky Blue", "Turquoise", "Teal",
        "Green", "Olive", "Mint", "Emerald", "Forest Green",
        "Yellow", "Mustard", "Gold", "Orange", "Peach", "Tan",
        "Pink", "Magenta", "Lavender", "Purple", "Violet", "Plum",
        "Brown", "Chocolate", "Bronze", "Copper", "Silver", "Rose Gold"
    )
    val categoryOptions = listOf("Tops", "Bottoms", "Dresses", "Outerwear", "Accessories", "Shoes", "Formal", "Casual")

    // Fetch products when screen loads in EDIT mode
    LaunchedEffect(Unit) {
        if (productId != null && products.isEmpty()) {
            viewModel.fetchProducts()
        }
    }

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
                selectedSizes = existingProduct.sizes.toSet()
                selectedColors = existingProduct.colors.toSet()
                selectedCategories = existingProduct.category.toSet()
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

                // photos, sizes, colors, categories
                item {
                    FormCard(title = "DETAILS") {
                        ProductImagePicker(
                            selectedUris = selectedImageUris,
                            onAddImages = { uris ->
                                selectedImageUris = selectedImageUris + uris
                            },
                            onRemoveImage = { uri ->
                                selectedImageUris = selectedImageUris - uri
                            },
                            enabled = !viewModel.uploadingImages.value
                        )

                        // Keep text input as fallback for extra/manual URLs
                        FormField(
                            label = "Extra Photo URLs (comma separated, optional)",
                            value = photosInput,
                            onValueChange = { photosInput = it },
                            singleLine = false,
                            minLines = 2
                        )
                        MultiSelectField(
                            label = "Sizes *",
                            selectedItems = sizesInput.split(",").map { it.trim() }.toSet(),
                            onClick = {
                                sizesError = false
                                showSizesDialog = true
                            }
                        )
                        if (sizesError) {
                            Text(
                                text = "Please select at least one size",
                                color = Color.Red,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                            )
                        }
                        MultiSelectField(
                            label = "Colors *",
                            selectedItems = colorsInput.split(",").map { it.trim() }.toSet(),
                            onClick = {
                                colorsError = false
                                showColorsDialog = true
                            }
                        )
                        if (colorsError) {
                            Text(
                                text = "Please select at least one color",
                                color = Color.Red,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                            )
                        }
                        MultiSelectField(
                            label = "Categories",
                            selectedItems = categoryInput.split(",").map { it.trim() }.toSet(),
                            onClick = {
                                showCategoriesDialog = true
                            }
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
                                color = Color.Black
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
                            if (viewModel.uploadingImages.value) return@Button

                            if (selectedSizes.isEmpty()) {
                                sizesError = true
                                return@Button
                            }
                            if (selectedColors.isEmpty()) {
                                colorsError = true
                                return@Button
                            }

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

                            val extraUrls = photosInput
                                .split(",")
                                .map { it.trim() }
                                .filter { it.isNotEmpty() }

                            val buildProduct: (List<String>) -> Product = { imageUrls ->
                                Product(
                                    id = productId ?: "",
                                    title = title.trim(),
                                    description = description.trim(),
                                    price = price.trim().toIntOrNull() ?: 0,
                                    photos = imageUrls,
                                    sizes = sizesList,
                                    colors = colorsList,
                                    brand = brand.trim(),
                                    category = categoryList,
                                    inStock = inStock,
                                    dimensions = dimensions.trim().ifEmpty { null },
                                    material = material.trim().ifEmpty { null },
                                    careInstructions = careList.ifEmpty { null }
                                )
                            }

                            if (selectedImageUris.isNotEmpty()) {
                                viewModel.uploadImagesAndGetUrls(
                                    context = context,
                                    uris = selectedImageUris,
                                    onSuccess = { uploadedUrls ->
                                        val allPhotos = uploadedUrls + extraUrls
                                        val product = buildProduct(allPhotos)
                                        if (productId != null) {
                                            viewModel.updateProduct(product)
                                        } else {
                                            viewModel.addProduct(product)
                                        }
                                    },
                                    onError = { }
                                )
                            } else {
                                val product = buildProduct(extraUrls)
                                if (productId != null) {
                                    viewModel.updateProduct(product)
                                } else {
                                    viewModel.addProduct(product)
                                }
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
                        if (viewModel.uploadingImages.value) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = if (productId != null) "UPDATE PRODUCT" else "ADD PRODUCT",
                                fontSize = 14.sp,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }

    // Sizes multi-select dialog
    if (showSizesDialog) {
        // Initialize selectedSizes from current input when dialog opens
        LaunchedEffect(showSizesDialog) {
            selectedSizes = sizesInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        }
        MultiSelectDialog(
            title = "Select Sizes",
            options = sizeOptions,
            selectedItems = selectedSizes,
            onItemSelected = { item, isSelected ->
                if (isSelected) {
                    selectedSizes = selectedSizes + item
                } else {
                    selectedSizes = selectedSizes - item
                }
            },
            onConfirm = {
                sizesInput = selectedSizes.joinToString(", ")
                showSizesDialog = false
            },
            onDismiss = {
                showSizesDialog = false
            }
        )
    }

    // Colors multi-select dialog
    if (showColorsDialog) {
        // Initialize selectedColors from current input when dialog opens
        LaunchedEffect(showColorsDialog) {
            selectedColors = colorsInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        }
        MultiSelectDialog(
            title = "Select Colors",
            options = colorOptions,
            selectedItems = selectedColors,
            onItemSelected = { item, isSelected ->
                if (isSelected) {
                    selectedColors = selectedColors + item
                } else {
                    selectedColors = selectedColors - item
                }
            },
            onConfirm = {
                colorsInput = selectedColors.joinToString(", ")
                showColorsDialog = false
            },
            onDismiss = {
                showColorsDialog = false
            }
        )
    }

    // Categories multi-select dialog
    if (showCategoriesDialog) {
        // Initialize selectedCategories from current input when dialog opens
        LaunchedEffect(showCategoriesDialog) {
            selectedCategories = categoryInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        }
        MultiSelectDialog(
            title = "Select Categories",
            options = categoryOptions,
            selectedItems = selectedCategories,
            onItemSelected = { item, isSelected ->
                if (isSelected) {
                    selectedCategories = selectedCategories + item
                } else {
                    selectedCategories = selectedCategories - item
                }
            },
            onConfirm = {
                categoryInput = selectedCategories.joinToString(", ")
                showCategoriesDialog = false
            },
            onDismiss = {
                showCategoriesDialog = false
            }
        )
    }
}

// reusable card that wraps form fields with a section title
@Composable
fun FormCard(
    title: String,
    content: @Composable () -> Unit
) {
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
            unfocusedLabelColor = Color.Gray,
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black,
            cursorColor=Color.Black,
            errorCursorColor = Color.Black,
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
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.Black
                )
            }
            Text(
                text = if (isEditMode) "Edit Product" else "Add Product",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

// Multi-select dialog for predefined options (Sizes, Colors, Categories)
@Composable
fun MultiSelectDialog(
    title: String,
    options: List<String>,
    selectedItems: Set<String>,
    onItemSelected: (String, Boolean) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp)
                    .padding(8.dp)
            ) {
                items(options) { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = selectedItems.contains(option),
                            onCheckedChange = { isChecked ->
                                onItemSelected(option, isChecked)
                            },
                            colors = CheckboxDefaults.colors(
                                checkedColor = Color.Black,
                                uncheckedColor = Color.Gray
                            )
                        )
                        Text(
                            text = option,
                            modifier = Modifier.padding(start = 12.dp),
                            fontSize = 14.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
            ) {
                Text("Done", color = Color.White)
            }
        },
        dismissButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
            ) {
                Text("Cancel", color = Color.White)
            }
        }
    )
}

// Display selected items as comma-separated text
@Composable
fun MultiSelectField(
    label: String,
    selectedItems: Set<String>,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onClick() }
    ) {
        OutlinedTextField(
            value = selectedItems.joinToString(", "),
            onValueChange = {},
            label = { Text(label) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            readOnly = true,
            enabled = false,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Black,
                unfocusedBorderColor = Color(0xFFCCCCCC),
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color.Gray,
                disabledTextColor = Color.Black,
                disabledBorderColor = Color(0xFFCCCCCC),
                disabledLabelColor = Color.Gray
            ),
            trailingIcon = {
                Text("▼", fontSize = 12.sp, color = Color.Gray)
            }
        )
    }
}

@Composable
fun ProductImagePicker(
    selectedUris: List<Uri>,
    onAddImages: (List<Uri>) -> Unit,
    onRemoveImage: (Uri) -> Unit,
    enabled: Boolean = true
) {
    val context = LocalContext.current
    var showPickerDialog by remember { mutableStateOf(false) }

    // Gallery launcher (allows multiple images)
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri>? ->
        uris?.let { onAddImages(it) }
    }

    // Camera launcher
    var cameraUri by remember { mutableStateOf<Uri?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            cameraUri?.let { onAddImages(listOf(it)) }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "PRODUCT IMAGES",
            fontSize = 11.sp,
            letterSpacing = 1.sp,
            color = Color.Gray,
            fontWeight = FontWeight.Medium
        )

        // Horizontal preview of selected images
        if (selectedUris.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(selectedUris) { uri ->
                    Box {
                        Card(
                            modifier = Modifier.size(80.dp),
                            shape = RoundedCornerShape(8.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Image(
                                painter = rememberAsyncImagePainter(uri),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        // Remove button
                        Surface(
                            modifier = Modifier
                                .size(20.dp)
                                .align(Alignment.TopEnd),
                            shape = RoundedCornerShape(10.dp),
                            color = Color.Black.copy(alpha = 0.7f)
                        ) {
                            IconButton(
                                onClick = { onRemoveImage(uri) },
                                modifier = Modifier.size(20.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Remove",
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Add images button
        Button(
            onClick = { showPickerDialog = true },
            enabled = enabled,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                contentColor = Color.White
            )
        ) {
            Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (selectedUris.isEmpty()) "Add Photos" else "Add More Photos (${selectedUris.size})",
                fontSize = 13.sp
            )
        }
    }

    // Picker dialog: Camera or Gallery
    if (showPickerDialog) {
        AlertDialog(
            onDismissRequest = { showPickerDialog = false },
            title = { Text("Add Product Image") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            showPickerDialog = false
                            val file = File(context.cacheDir, "camera_${System.currentTimeMillis()}.jpg")
                            val uri = FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.provider",
                                file
                            )
                            cameraUri = uri
                            cameraLauncher.launch(uri)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
                    ) {
                        Text("Take Photo", color = Color.White)
                    }
                    Button(
                        onClick = {
                            showPickerDialog = false
                            galleryLauncher.launch("image/*")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF444444))
                    ) {
                        Text("Choose from Gallery", color = Color.White)
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showPickerDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
