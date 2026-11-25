package com.example.kelolacut.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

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
            // Login Screen
        }

        composable(Screen.Register.route) {
            // Register Screen
        }

        composable(Screen.Dashboard.route) {
            // Dashboard Screen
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