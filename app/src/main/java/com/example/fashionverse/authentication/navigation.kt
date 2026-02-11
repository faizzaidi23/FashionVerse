package com.example.fashionverse.authentication

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.fashionverse.screens.HomeScreen

@Composable
fun AuthNavigation(){

    val navController: NavHostController= rememberNavController()

    val viewModel: AuthViewModel=viewModel(factory = AuthViewModelFactory())

    NavHost(
        navController = navController,
        startDestination = "login"
    ){
        composable("login"){
            LoginScreen(viewModel = viewModel, onRegisterClick = {navController.navigate("register")})
        }
        composable("register"){
            RegisterScreen(viewModel=viewModel, onLoginClick = {navController.navigate("login")})
        }
        composable("home"){
            HomeScreen()
        }
    }
}
