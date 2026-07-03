package com.example.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.auth.LoginScreen
import com.example.ui.screens.home.HomeDashboardScreen
import com.example.ui.screens.invoices.InvoiceScreen
import com.example.ui.screens.orders.OrderManagementScreen
import com.example.ui.screens.products.ProductManagementScreen
import com.example.ui.screens.splash.SplashScreen

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Home : Screen("home")
    object Products : Screen("products")
    object Orders : Screen("orders")
    object Invoices : Screen("invoices")
}

@Composable
fun CeyvanaNavGraph(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Home.route) {
            HomeDashboardScreen(
                onNavigateToProducts = { navController.navigate(Screen.Products.route) },
                onNavigateToOrders = { navController.navigate(Screen.Orders.route) },
                onNavigateToInvoices = { navController.navigate(Screen.Invoices.route) },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Products.route) {
            ProductManagementScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }
        composable(Screen.Orders.route) {
            OrderManagementScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }
        composable(Screen.Invoices.route) {
            InvoiceScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }
    }
}
