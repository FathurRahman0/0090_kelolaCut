package com.example.kelolacut.ui.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.kelolacut.ui.screens.auth.login.LoginScreen
import com.example.kelolacut.ui.screens.auth.register.RegisterScreen
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun KelolaCutNavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Login.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

        composable(Screen.Login.route) {
            LoginScreen(
                onLoginClick = {
                    navController.navigate(Screen.Dashboard.route) {
                        // Hapus Login dari tumpukan supaya Back tidak kembali ke Login
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onRegisterClick = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onRegisterSuccess = {
                    // Setelah daftar, kembali ke halaman Login
                    navController.popBackStack()
                },
                onLoginClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Dashboard.route) {
            // Sementara, diganti DashboardScreen nanti
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Halaman Dashboard (sementara)",
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        composable(Screen.Barber.route) {
            // Barber Screen
        }

        composable(Screen.Inventory.route) {
            // Inventory Screen
        }

        composable(Screen.Income.route) {
            // Income Screen
        }

        composable(Screen.Expense.route) {
            // Expense Screen
        }

        composable(Screen.Salary.route) {
            // Salary Screen
        }

        composable(Screen.Report.route) {
            // Report Screen
        }
    }
}