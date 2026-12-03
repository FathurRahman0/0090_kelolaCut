package com.example.kelolacut.ui.navigation

sealed class Screen(val route: String) {


    data object Welcome : Screen("welcome")
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Dashboard : Screen("dashboard")
    data object Barber : Screen("barber")
    data object Inventory : Screen("inventory")
    data object Income : Screen("income")
    data object Expense : Screen("expense")
    data object Salary : Screen("salary")
    data object Report : Screen("report")
}
