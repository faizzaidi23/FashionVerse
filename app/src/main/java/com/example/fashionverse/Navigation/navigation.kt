package com.example.fashionverse.Navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.fashionverse.Order.OrderScreen
import com.example.fashionverse.authentication.AuthState
import com.example.fashionverse.authentication.AuthViewModel
import com.example.fashionverse.authentication.AuthViewModelFactory
import com.example.fashionverse.authentication.LoginScreen
import com.example.fashionverse.authentication.RegisterScreen
import com.example.fashionverse.screens.CartScreen
import com.example.fashionverse.screens.HomeScreen
import com.example.fashionverse.screens.OnboardingScreen
import com.example.fashionverse.screens.ProductDetailScreen
import com.example.fashionverse.screens.ProfileScreen
import com.example.fashionverse.screens.SearchScreen

@Composable
fun AuthNavigation(){

    val navController: NavHostController= rememberNavController()

    val viewModel: AuthViewModel =viewModel(factory = AuthViewModelFactory())

    //observing authentication state to handle the navigation
    val authState by viewModel.authState.collectAsState()

    //navigating to home when authenticated
    LaunchedEffect(authState){
        when(authState){
            is AuthState.Authenticated->{
                //navigating to home and clearing the back stack so user can not go back to the login page
                navController.navigate("onboarding"){
                    popUpTo("login"){inclusive=true}
                    launchSingleTop=true
                }
            }
            is AuthState.Unauthenticated -> {
                // Making sure we are on the login screen when unauthenticated
                if(navController.currentDestination?.route == "home"){  // FIXED: Added ? before .route
                    navController.navigate("login"){
                        popUpTo(0){ inclusive = true }
                    }
                }
            }
            else -> { }

        }
    }

    NavHost(
        navController = navController,
        startDestination = "login"
    ){
        composable("login"){
            LoginScreen(
                viewModel = viewModel,
                onRegisterClick = { navController.navigate("register") })
        }
        composable("register"){
            RegisterScreen(
                viewModel = viewModel,
                onLoginClick = { navController.navigate("login") })
        }
        composable("onboarding"){
            OnboardingScreen(viewModel=viewModel, onBannerClick = {navController.navigate("home")})
        }
        composable(BottomNavItem.Home.route){
            HomeScreen(
                navController = navController,
                onProductClick = {productId->navController.navigate("productDetail/$productId")}
            )
        }
        composable(BottomNavItem.Search.route){
            SearchScreen(navController = navController)
        }
        composable(BottomNavItem.Cart.route){
            CartScreen(
                navController = navController
            )
        }
        composable(BottomNavItem.Profile.route){
            ProfileScreen(navController = navController)
        }
        composable(
            route="productDetail/{productId}",
            arguments = listOf(navArgument("productId"){type=NavType.StringType})
        ) { backStackEntry->
            val productId=backStackEntry.arguments?.getString("productId")?:""
            ProductDetailScreen(navController = navController,productId=productId)
        }

        composable(
            route="orderScreen"
        ) {
            OrderScreen(navController = navController)
        }
    }
}
