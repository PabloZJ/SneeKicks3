package com.example.sneekicks

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.sneekicks.data.local.AppDatabase
import com.example.sneekicks.data.remote.RetrofitInstance
import com.example.sneekicks.navigation.BottomBar
import com.example.sneekicks.navigation.BottomNavItem
import com.example.sneekicks.navigation.Routes
import com.example.sneekicks.repository.AuthRepository
import com.example.sneekicks.repository.ProductRepository
import com.example.sneekicks.ui.components.AppTopBar
import com.example.sneekicks.ui.screens.CartScreen
import com.example.sneekicks.ui.screens.HomeScreen
import com.example.sneekicks.ui.screens.LoginScreen
import com.example.sneekicks.ui.screens.ProductDetailScreen
import com.example.sneekicks.ui.screens.ProfileScreen
import com.example.sneekicks.ui.screens.RegisterScreen
import com.example.sneekicks.ui.screens.StoreScreen
import com.example.sneekicks.ui.theme.SneeKicksTheme
import com.example.sneekicks.utils.isInternetAvailable
import com.example.sneekicks.viewmodel.CartViewModel
import com.example.sneekicks.viewmodel.CartViewModelFactory
import com.example.sneekicks.viewmodel.StoreViewModel
import com.example.sneekicks.viewmodel.StoreViewModelFactory
import com.example.sneekicks.viewmodel.UserViewModel
import com.example.sneekicks.viewmodel.UserViewModelFactory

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

    val productRepository = ProductRepository(
        RetrofitInstance.productApi,
        db.productDao()
    )

    val storeViewModel: StoreViewModel = viewModel(
        factory = StoreViewModelFactory(productRepository)
    )

    val cartViewModel: CartViewModel = viewModel(
        factory = CartViewModelFactory(db.cartDao())
    )

    val userApiService = RetrofitInstance.userApi
    val authRepository = AuthRepository(userApiService)

    val userViewModel: UserViewModel = viewModel(
        factory = UserViewModelFactory(db.userDao(), authRepository, application)
    )

    val navController = rememberNavController()

    val bottomItems = listOf(
        BottomNavItem.Home,
        BottomNavItem.Store,
        BottomNavItem.Cart,
        BottomNavItem.Profile
    )

    var showNoInternetDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!context.isInternetAvailable()) {
            showNoInternetDialog = true
        }
    }

    if (showNoInternetDialog) {
        AlertDialog(
            onDismissRequest = {}, // No se puede cerrar tocando fuera
            title = { Text("Sin conexión") },
            text = { Text("No hay internet disponible. La aplicación se cerrará.") },
            confirmButton = {
                Button(onClick = {
                    (context as? android.app.Activity)?.finish()
                }) {
                    Text("Cerrar")
                }
            }
        )
    }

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
                StoreScreen(storeViewModel, cartViewModel, navController)
            }

            composable(Routes.CART) {
                CartScreen(cartViewModel, userViewModel.isLoggedIn.value)
            }

            composable(Routes.PROFILE) {
                ProfileScreen(
                    userViewModel,
                    onLogin = { navController.navigate(Routes.LOGIN) },
                    onRegister = { navController.navigate(Routes.REGISTER) }
                )
            }

            composable(Routes.LOGIN) {
                LoginScreen(
                    userViewModel,
                    onLoginSuccess = { navController.popBackStack() },
                    onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
                )
            }

            composable(Routes.REGISTER) {
                RegisterScreen(
                    userViewModel,
                    onRegisterSuccess = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.DETAIL,
                arguments = listOf(navArgument("itemId") { type = NavType.LongType })
            ) { backStackEntry ->
                val itemId = backStackEntry.arguments?.getLong("itemId") ?: 0L
                ProductDetailScreen(itemId, storeViewModel, cartViewModel, navController)
            }
        }
    }
}

