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
import com.example.fashionverse.WishList.WishListViewModel
import com.example.fashionverse.WishList.WishListViewModelFactory
import com.example.fashionverse.authentication.AuthState
import com.example.fashionverse.authentication.AuthViewModel
import com.example.fashionverse.authentication.AuthViewModelFactory
import com.example.fashionverse.authentication.LoginScreen
import com.example.fashionverse.authentication.RegisterScreen
import com.example.fashionverse.screens.CartScreen
import com.example.fashionverse.screens.FirstScreen
import com.example.fashionverse.screens.HomeScreen
import com.example.fashionverse.screens.OnboardingScreen
import com.example.fashionverse.screens.ProductDetailScreen
import com.example.fashionverse.screens.ProfileScreen
import com.example.fashionverse.screens.NotificationsScreen
import com.example.fashionverse.screens.SearchScreen
import com.example.fashionverse.screens.WishListScreen
import com.example.fashionverse.sellerPart.AddEditProductScreen
import com.example.fashionverse.sellerPart.SellerDashboardScreen
import com.example.fashionverse.sellerPart.SellerOrdersScreen
import com.example.fashionverse.styleAssistant.StyleAssistantScreen

@Composable
fun AuthNavigation(){

    val navController: NavHostController= rememberNavController()

    val viewModel: AuthViewModel =viewModel(factory = AuthViewModelFactory())
    val wishListViewModel: WishListViewModel = viewModel(factory = WishListViewModelFactory())

    //observing authentication state to handle the navigation
    val authState by viewModel.authState.collectAsState()

    //navigating to home when authenticated
    LaunchedEffect(authState){
        when(authState){
            is AuthState.Loading -> {
                // Stay on loading screen, do nothing
            }
            is AuthState.Authenticated -> {
                navController.navigate("onboarding") {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
            is AuthState.Unauthenticated -> {
                navController.navigate("login"){
                    popUpTo("loading"){inclusive=true}
                    launchSingleTop=true
                }
            }
            is AuthState.Error -> {
                navController.navigate("login"){
                    popUpTo("loading"){inclusive=true}
                    launchSingleTop=true
                }
            }
        }
    }

    val startDestination = when (authState) {
        is AuthState.Authenticated -> "onboarding"
        is AuthState.Unauthenticated -> "login"
        is AuthState.Error -> "login"
        is AuthState.Loading -> "loading"
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ){
        composable("login"){
            LoginScreen(
                viewModel = viewModel,
                onRegisterClick = { navController.navigate("register") })
        }
        composable("loading"){
            FirstScreen()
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
                wishListViewModel = wishListViewModel,
                onProductClick = {productId->navController.navigate("productDetail/$productId")}
            )
        }
        composable(BottomNavItem.Search.route){
            SearchScreen(
                navController = navController,
                wishListViewModel = wishListViewModel
            )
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
            ProductDetailScreen(
                navController = navController,
                productId = productId,
                wishListViewModel = wishListViewModel
            )
        }

        composable(
            route="orderScreen"
        ) {
            OrderScreen(navController = navController)
        }
        composable("wishList") {
            WishListScreen(
                navController = navController,
                viewModel = wishListViewModel
            )
        }

        // notifications — shows order status updates for buyer
        composable("notifications") {
            NotificationsScreen(navController = navController)
        }

        // seller dashboard — shows all products with edit/delete
        composable("sellerDashboard") {
            SellerDashboardScreen(navController = navController)
        }

        // seller orders — shows all orders from all buyers
        composable("sellerOrders") {
            SellerOrdersScreen(navController = navController)
        }

        // add new product — no productId passed
        composable("addEditProduct") {
            AddEditProductScreen(
                navController = navController,
                productId = null
            )
        }

        // edit existing product — productId is passed
        composable(
            route = "addEditProduct/{productId}",
            arguments = listOf(navArgument("productId") { type = NavType.StringType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId")
            AddEditProductScreen(
                navController = navController,
                productId = productId
            )
        }

        composable("styleAssistant"){
            StyleAssistantScreen(navController = navController)
        }
    }
}
