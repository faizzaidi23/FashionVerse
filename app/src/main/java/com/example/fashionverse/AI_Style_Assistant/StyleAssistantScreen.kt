package com.example.fashionverse.styleAssistant

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.fashionverse.ui.theme.homeScreenHeader
import com.example.fashionverse.ui.theme.productFont

@Composable
fun StyleAssistantScreen(
    navController: NavController,
    viewModel: StyleAssistantViewModel = viewModel()
) {
    var userInput by remember { mutableStateOf("") }

    Scaffold(
        modifier = Modifier.fillMaxSize().padding(top = 30.dp),
        containerColor = homeScreenHeader,
        topBar = {
            Surface(modifier = Modifier.fillMaxWidth(), color = homeScreenHeader) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black)
                    }
                    Text("AI Style Assistant", fontSize = 18.sp, fontWeight = FontWeight.Medium, color = Color.Black)
                }
            }
        }
    ) { internalPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(internalPadding).padding(16.dp)
        ) {
            // input row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = userInput,
                    onValueChange = { userInput = it },
                    placeholder = { Text("Ask what you want...") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = {
                        if (userInput.isNotBlank()) viewModel.getRecommendations(userInput)
                    }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Black,
                        unfocusedBorderColor = Color(0xFFCCCCCC),
                        cursorColor = Color.Black,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedPlaceholderColor = Color.Black,
                        unfocusedPlaceholderColor = Color.Black
                    )
                )
                IconButton(
                    onClick = {
                        if (userInput.isNotBlank()) viewModel.getRecommendations(userInput)
                    },
                    modifier = Modifier
                        .size(52.dp)
                        .then(Modifier.padding(0.dp))
                ) {
                    Surface(shape = RoundedCornerShape(12.dp), color = Color.Black) {
                        Box(modifier = Modifier.size(52.dp), contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            when {
                viewModel.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            CircularProgressIndicator(color = Color.Black)
                            Text("Finding best matches...", fontSize = 14.sp, color = Color.Gray)
                        }
                    }
                }
                viewModel.errorMessage != null -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(viewModel.errorMessage ?: "", color = Color.Gray)
                    }
                }
                viewModel.hasSearched && viewModel.recommendations.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("No matching products found", fontSize = 16.sp, color = productFont)
                            Text("Try a different style or budget", fontSize = 13.sp, color = Color.Gray)
                        }
                    }
                }
                viewModel.recommendations.isNotEmpty() -> {
                    Text(
                        text = "RECOMMENDED FOR YOU",
                        fontSize = 11.sp,
                        letterSpacing = 1.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(viewModel.recommendations) { rec ->
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable {
                                    navController.navigate("productDetail/${rec.product.id}")
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Row(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                                    AsyncImage(
                                        model = rec.product.photos.firstOrNull(),
                                        contentDescription = rec.product.title,
                                        modifier = Modifier.size(90.dp).then(
                                            Modifier.padding(0.dp)
                                        ),
                                        contentScale = ContentScale.Crop
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(rec.product.title, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = productFont)
                                        Text(rec.product.brand, fontSize = 13.sp, color = Color.Gray)
                                        Text("₹ ${rec.product.price}", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = productFont)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFF5F5F5)) {
                                            Text(
                                                text = rec.reason,
                                                fontSize = 12.sp,
                                                color = Color(0xFF555555),
                                                modifier = Modifier.padding(8.dp),
                                                lineHeight = 18.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("✨", fontSize = 40.sp)
                            Text("Describe what you're looking for", fontSize = 15.sp, color = productFont)
                            Text("occasion, budget, color, style...", fontSize = 13.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}