package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.admin.AdminScreen
import com.example.ui.cliente.ClienteScreen
import com.example.ui.comercio.ComercioScreen
import com.example.ui.home.HomeScreen
import com.example.ui.theme.FidelizaTheme

object Routes {
    const val HOME = "home"
    const val CLIENTE = "cliente"
    const val COMERCIO = "comercio"
    const val ADMIN = "admin"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
            ),
        )
        setContent {
            FidelizaTheme {
                FidelizaApp()
            }
        }
    }
}

@Composable
fun FidelizaApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        enterTransition = { fadeIn() + slideInHorizontally { it / 12 } },
        exitTransition = { fadeOut() },
        popEnterTransition = { fadeIn() },
        popExitTransition = { fadeOut() + slideOutHorizontally { it / 12 } },
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onNavigateCliente = { navController.navigate(Routes.CLIENTE) },
                onNavigateComercio = { navController.navigate(Routes.COMERCIO) },
                onNavigateAdmin = { navController.navigate(Routes.ADMIN) },
            )
        }
        composable(Routes.CLIENTE) {
            ClienteScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.COMERCIO) {
            ComercioScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.ADMIN) {
            AdminScreen(onBack = { navController.popBackStack() })
        }
    }
}
