package com.example.fashionverse.screens

import android.R.attr.left
import android.R.attr.top
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.fashionverse.Sections.HomeScreenHeaderSection
import com.example.fashionverse.Sections.ProductSection
import com.example.fashionverse.ui.theme.homeScreenHeader

@Composable
fun HomeScreen(){
    Scaffold(
        modifier=Modifier
            .fillMaxSize()

            .padding(top=30.dp),
        topBar = { HomeScreenHeaderSection() },
        bottomBar = {}
    ){
        internalPadding->
        LazyVerticalGrid(
            modifier=Modifier.fillMaxSize().padding(internalPadding).background(color = homeScreenHeader),
            columns=GridCells.Fixed(2),
            state = rememberLazyGridState()
        ){
            // Sample products - replace with your actual data
            items(10) { index ->
                ProductSection(
                    title = "Product ${index + 1}",
                    description = "This is a description for product ${index + 1}",
                    price = (999 + index * 100),
                    photos = listOf("https://via.placeholder.com/300") // Replace with actual URLs
                )
            }
        }

    }
}