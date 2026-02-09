package com.example.fashionverse.authentication

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun AuthNavigation(){

    val navController: NavHostController= rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login"
    ){
        composable("login"){

        }
        composable("register"){

        }
        composable("home"){

        }
    }
}
