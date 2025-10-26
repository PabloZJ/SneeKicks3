package com.example.sneekicks

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.sneekicks.data.remote.AppDatabase
import com.example.sneekicks.navigation.BottomBar
import com.example.sneekicks.navigation.BottomNavItem
import com.example.sneekicks.navigation.Routes
import com.example.sneekicks.ui.components.AppTopBar
import com.example.sneekicks.ui.screens.CartScreen
import com.example.sneekicks.ui.theme.SneeKicksTheme
import com.example.sneekicks.ui.screens.HomeScreen
import com.example.sneekicks.ui.screens.LoginScreen
import com.example.sneekicks.ui.screens.ProductDetailScreen
import com.example.sneekicks.ui.screens.ProfileScreen
import com.example.sneekicks.ui.screens.RegisterScreen
import com.example.sneekicks.ui.screens.StoreScreen
import com.example.sneekicks.ui.viewmodel.CartViewModel
import com.example.sneekicks.ui.viewmodel.CartViewModelFactory
import com.example.sneekicks.ui.viewmodel.StoreViewModel
import com.example.sneekicks.ui.viewmodel.StoreViewModelFactory
import com.example.sneekicks.ui.viewmodel.UserViewModel
import com.example.sneekicks.ui.viewmodel.UserViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SneeKicksTheme { App() }
        }
    }
}
@SuppressLint("StateFlowValueCalledInComposition")
@Composable
fun App() {
    val context = LocalContext.current
    val application = context.applicationContext as android.app.Application
    val db = AppDatabase.getDatabase(context)

    val storeViewModel: StoreViewModel = viewModel(
        factory = StoreViewModelFactory(db.productDao())
    )
    val cartViewModel: CartViewModel = viewModel(
        factory = CartViewModelFactory(db.cartDao())
    )
    val userViewModel: UserViewModel = viewModel(
        factory = UserViewModelFactory(db.userDao(), application)
    )

    val navController = rememberNavController()
    val bottomItems = listOf(
        BottomNavItem.Home,
        BottomNavItem.Store,
        BottomNavItem.Cart,
        BottomNavItem.Profile
    )

    Scaffold(
        topBar = { AppTopBar() },
        bottomBar = { BottomBar(navController, bottomItems) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.HOME) { HomeScreen() }
            composable(Routes.STORE) {
                StoreScreen(
                    storeViewModel = storeViewModel,
                    cartViewModel = cartViewModel,
                    navController = navController
                )
            }
            composable(Routes.CART) {
                val isUserLoggedIn = userViewModel.isLoggedIn.value
                CartScreen(
                    cartViewModel = cartViewModel,
                    isUserLoggedIn = isUserLoggedIn
                )
            }
            composable(Routes.PROFILE) {
                ProfileScreen(
                    userViewModel = userViewModel,
                    onLogin = { navController.navigate(Routes.LOGIN) },
                    onRegister = { navController.navigate(Routes.REGISTER) }
                )
            }
            composable(Routes.LOGIN) {
                LoginScreen(
                    userViewModel = userViewModel,
                    onLoginSuccess = { navController.popBackStack() },
                    onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
                )
            }
            composable(Routes.REGISTER) {
                RegisterScreen(
                    userViewModel = userViewModel,
                    onRegisterSuccess = { navController.popBackStack() }
                )
            }
            composable(
                route = Routes.DETAIL,
                arguments = listOf(navArgument("itemId") { type = NavType.IntType })
            ) { backStackEntry ->
                val itemId = backStackEntry.arguments?.getInt("itemId") ?: 0
                ProductDetailScreen(
                    productId = itemId,
                    storeViewModel = storeViewModel,
                    cartViewModel = cartViewModel
                )
            }
        }
    }
}