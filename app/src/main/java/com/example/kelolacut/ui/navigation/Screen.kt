package com.example.kelolacut.ui.navigation

sealed class Screen(val route: String) {

    data object Welcome : Screen("welcome")
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Dashboard : Screen("dashboard")

    data object Barber : Screen("barber")

    data object BarberDetail : Screen("barber_detail/{barberId}") {
        fun createRoute(barberId: Int) = "barber_detail/$barberId"
    }

    data object AddBarber : Screen("add_barber")

    data object EditBarber : Screen("edit_barber/{barberId}") {
        fun createRoute(barberId: Int) = "edit_barber/$barberId"
    }

    data object BarberSalaryHistory : Screen("barber_salary_history/{barberId}") {
        fun createRoute(barberId: Int) = "barber_salary_history/$barberId"
    }

    // Rute Inventaris
    data object Inventory : Screen("inventory")
    data object AddItem : Screen("add_item")
    data object EditItem : Screen("edit_item/{itemId}") {
        fun createRoute(itemId: Int) = "edit_item/$itemId"
    }
    data object InventoryDetail : Screen("inventory_detail/{itemId}") {
        fun createRoute(itemId: Int) = "inventory_detail/$itemId"
    }
    
    // Rute Income (Pendapatan)
    data object Income : Screen("income")
    data object AddIncome : Screen("add_income")
    data object EditIncome : Screen("edit_income/{incomeId}") {
        fun createRoute(incomeId: Int) = "edit_income/$incomeId"
    }
    
    // Rute Expense (Pengeluaran)
    data object Expense : Screen("expense")
    data object AddExpense : Screen("add_expense")
    data object EditExpense : Screen("edit_expense/{expenseId}") {
        fun createRoute(expenseId: Int) = "edit_expense/$expenseId"
    }
    
    data object Salary : Screen("salary")
    data object SalaryHistory : Screen("salary_history")
    data object Report : Screen("report")
    data object Profile : Screen("profile")
}
