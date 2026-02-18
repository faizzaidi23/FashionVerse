package com.example.fashionverse.Sections

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.fashionverse.Navigation.BottomNavItem
import com.example.fashionverse.ui.theme.homeScreenHeader

@Composable
fun BottomBar(navController: NavController){
    val items=listOf(
        BottomNavItem.Home,
        BottomNavItem.Search,
        BottomNavItem.Cart,
        BottomNavItem.Profile
    )

    NavigationBar(containerColor = homeScreenHeader) {
        items.forEach{
            item->
            NavigationBarItem(
                selected=false,
                onClick = {
                    navController.navigate(item.route){
                        popUpTo("home")
                        launchSingleTop=true
                    }
                },
                icon = {Icon(item.icon, contentDescription = item.title,tint=Color.White)},
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.Black,
                    unselectedIconColor = Color.Black,
                    indicatorColor = Color.Black
                )

            )
        }
    }
}