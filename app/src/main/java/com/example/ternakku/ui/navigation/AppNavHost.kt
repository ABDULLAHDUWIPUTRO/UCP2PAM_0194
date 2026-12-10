package com.example.ternakku.ui.navigation

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.ternakku.ui.screen.HewanDetailScreen
import com.example.ternakku.ui.screen.HewanFormScreen
import com.example.ternakku.ui.screen.HomeScreen
import com.example.ternakku.ui.screen.LoginScreen
import com.example.ternakku.ui.screen.RegisterScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: String
) {
    val context = LocalContext.current

    // Kembali ke Login dan hapus seluruh back stack
    val goToLogin: () -> Unit = {
        navController.navigate(Routes.LOGIN) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = {
                    Toast.makeText(context, "Registrasi berhasil, silakan masuk", Toast.LENGTH_SHORT).show()
                    navController.popBackStack()
                },
                onNavigateToLogin = { navController.popBackStack() }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                onLoggedOut = goToLogin,
                onHewanClick = { id -> navController.navigate(Routes.detail(id)) },
                onAddClick = { navController.navigate(Routes.ADD) }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) {
            HewanDetailScreen(
                onBack = { navController.popBackStack() },
                onEdit = { id -> navController.navigate(Routes.edit(id)) },
                onDeleted = {
                    Toast.makeText(context, "Data hewan berhasil dihapus", Toast.LENGTH_SHORT).show()
                    navController.popBackStack()
                },
                onLoggedOut = goToLogin
            )
        }

        composable(Routes.ADD) {
            HewanFormScreen(
                onBack = { navController.popBackStack() },
                onSaved = {
                    Toast.makeText(context, "Data hewan berhasil ditambahkan", Toast.LENGTH_SHORT).show()
                    navController.popBackStack()
                },
                onLoggedOut = goToLogin
            )
        }

        composable(
            route = Routes.EDIT,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) {
            HewanFormScreen(
                onBack = { navController.popBackStack() },
                onSaved = {
                    Toast.makeText(context, "Data hewan berhasil diubah", Toast.LENGTH_SHORT).show()
                    navController.popBackStack()
                },
                onLoggedOut = goToLogin
            )
        }
    }
}