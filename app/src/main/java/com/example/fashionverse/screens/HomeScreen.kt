package com.example.fashionverse.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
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
import androidx.navigation.NavController
import com.example.fashionverse.Sections.BottomBar
import com.example.fashionverse.Sections.HomeScreenHeaderSection
import com.example.fashionverse.Sections.ProductSection
import com.example.fashionverse.R
import com.example.fashionverse.ui.theme.homeScreenHeader

@Composable
fun HomeScreen(navController: NavController){
    Scaffold(
        modifier=Modifier
            .fillMaxSize()
            .padding(top=30.dp),
        topBar = { HomeScreenHeaderSection() },
        bottomBar = { BottomBar(navController = navController) }
    ){
        internalPadding->
        //        Column(
//            modifier=Modifier.fillMaxSize().padding(internalPadding),
//            horizontalAlignment =Alignment.CenterHorizontally,
//            verticalArrangement = Arrangement.Center
//        ){
//          Text("Welcome to the home screen")
//        }

        LazyVerticalGrid(
            modifier=Modifier.fillMaxSize().padding(internalPadding).background(color = homeScreenHeader),
            columns=GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
            state = rememberLazyGridState()
        ){
            item{
                ProductSection(
                title = "21WN reversible angora cardigan",
                description = "Comfortable  child  wear brand",
                price=120,
                photos = listOf(R.drawable.prod1)
            )
            }

            item{
                ProductSection(
                    title = "21WN reversible angora cardigan",
                    description = "Comfortable  child  wear brand",
                    price=150,
                    photos = listOf(R.drawable.prod2)
                )
            }
            item{
                ProductSection(
                    title = "21WN reversible angora cardigan",
                    description = "Comfortable  child  wear brand",
                    price=150,
                    photos = listOf(R.drawable.prod3)
                )
            }
            item{
                ProductSection(
                    title = "21WN reversible angora cardigan",
                    description = "Comfortable  child  wear brand",
                    price=150,
                    photos = listOf(R.drawable.prod4)
                )
            }
            item{
                ProductSection(
                    title = "21WN reversible angora cardigan",
                    description = "Comfortable  child  wear brand",
                    price=150,
                    photos = listOf(R.drawable.prod1)
                )
            }
            item{
                ProductSection(
                    title = "21WN reversible angora cardigan",
                    description = "Comfortable  child  wear brand",
                    price=150,
                    photos = listOf(R.drawable.prod2)
                )
            }
            item{
                ProductSection(
                    title = "21WN reversible angora cardigan",
                    description = "Comfortable  child  wear brand",
                    price=150,
                    photos = listOf(R.drawable.prod3)
                )
            }
            item{
                ProductSection(
                    title = "21WN reversible angora cardigan",
                    description = "Comfortable  child  wear brand",
                    price=150,
                    photos = listOf(R.drawable.prod4)
                )
            }
            item{
                ProductSection(
                    title = "21WN reversible angora cardigan",
                    description = "Comfortable  child  wear brand",
                    price=150,
                    photos = listOf(R.drawable.prod1)
                )
            }
            item{
                ProductSection(
                    title = "21WN reversible angora cardigan",
                    description = "Comfortable  child  wear brand",
                    price=150,
                    photos = listOf(R.drawable.prod2)
                )
            }
            item{
                ProductSection(
                    title = "21WN reversible angora cardigan",
                    description = "Comfortable  child  wear brand",
                    price=150,
                    photos = listOf(R.drawable.prod3)
                )
            }
            item{
                ProductSection(
                    title = "21WN reversible angora cardigan",
                    description = "Comfortable  child  wear brand",
                    price=150,
                    photos = listOf(R.drawable.prod4)
                )
            }
            item{
                ProductSection(
                    title = "21WN reversible angora cardigan",
                    description = "Comfortable  child  wear brand",
                    price=150,
                    photos = listOf(R.drawable.prod2)
                )
            }
            item{
                ProductSection(
                    title = "21WN reversible angora cardigan",
                    description = "Comfortable  child  wear brand",
                    price=150,
                    photos = listOf(R.drawable.prod2)
                )
            }

        }

    }
}