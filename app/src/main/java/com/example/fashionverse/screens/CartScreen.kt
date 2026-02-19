package com.example.fashionverse.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.fashionverse.Sections.BottomBar
import com.example.fashionverse.Sections.HomeScreenHeaderSection
import com.example.fashionverse.ui.theme.homeScreenHeader

@Composable
fun CartScreen(navController: NavController){
    Scaffold(
        modifier=Modifier.fillMaxSize().padding(top=30.dp),
        containerColor = homeScreenHeader,
        topBar = { HomeScreenHeaderSection() },
        bottomBar = { BottomBar(navController = navController) }
    ){internalpadding->
        LazyColumn(
            modifier=Modifier.fillMaxSize().padding(internalpadding)
        ) {

        }
    }
}