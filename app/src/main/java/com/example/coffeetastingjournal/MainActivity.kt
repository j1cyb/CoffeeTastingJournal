package com.example.coffeetastingjournal

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CoffeeTheme {
                CoffeeApp()
            }
        }
    }
}

@Composable
fun CoffeeApp() {
    val navController = rememberNavController()
    val repository = remember { CoffeeRepository() }
    val authRepository = remember { AuthRepository() }

    // Skip the sign-in screen if the user is already signed in
    val startDestination = if (authRepository.currentUser != null) "list" else "auth"

    NavHost(navController = navController, startDestination = startDestination) {

        composable("auth") {
            AuthScreen(
                authRepository = authRepository,
                onAuthenticated = {
                    navController.navigate("list") {
                        popUpTo("auth") { inclusive = true }
                    }
                }
            )
        }

        composable("list") {
            CoffeeListScreen(
                repository = repository,
                userEmail = authRepository.currentUser?.email,
                onSignOut = {
                    authRepository.signOut()
                    navController.navigate("auth") {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onAddClick = { navController.navigate("add") },
                onCoffeeClick = { coffee ->
                    navController.navigate("detail/${coffee.id}")
                }
            )
        }

        composable("add") {
            AddCoffeeScreen(onDone = { navController.popBackStack() })
        }

        composable(
            route = "detail/{coffeeId}",
            arguments = listOf(navArgument("coffeeId") { type = NavType.StringType })
        ) { backStackEntry ->
            val coffeeId = backStackEntry.arguments?.getString("coffeeId") ?: ""
            CoffeeDetailScreen(
                coffeeId = coffeeId,
                repository = repository,
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate("edit/$coffeeId") }
            )
        }

        composable(
            route = "edit/{coffeeId}",
            arguments = listOf(navArgument("coffeeId") { type = NavType.StringType })
        ) { backStackEntry ->
            val coffeeId = backStackEntry.arguments?.getString("coffeeId") ?: ""
            EditCoffeeScreen(
                coffeeId = coffeeId,
                repository = repository,
                onDone = { navController.popBackStack() }
            )
        }
    }
}