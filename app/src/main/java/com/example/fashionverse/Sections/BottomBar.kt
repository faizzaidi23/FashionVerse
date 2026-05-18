package com.example.fashionverse.Sections

import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.fashionverse.Navigation.BottomNavItem
import com.example.fashionverse.ui.theme.homeScreenHeader

@Composable
fun BottomBar(navController: NavController, cartCount: Int = 0){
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
                icon = {
                    if (item == BottomNavItem.Cart && cartCount > 0) {
                        BadgedBox(badge = {
                            Badge(containerColor = Color.Black) {
                                Text(
                                    text = cartCount.toString(),
                                    color = Color.White,
                                    fontSize = 10.sp
                                )
                            }
                        }) {
                            Icon(item.icon, contentDescription = item.title)
                        }
                    } else {
                        Icon(item.icon, contentDescription = item.title)
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.Black,
                    unselectedIconColor = Color.Black,
                    indicatorColor = Color.Black
                )

            )
        }
    }
}