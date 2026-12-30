package com.example.kelolacut.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.kelolacut.ui.navigation.Screen
import com.example.kelolacut.ui.theme.BorderBeige
import com.example.kelolacut.ui.theme.WarmCream

// Halaman yang menampilkan menu bawah (formulir tambah dan ubah tidak menampilkannya)
private val routesWithBottomBar = setOf(
    Screen.Dashboard.route,
    Screen.Barber.route,
    Screen.Inventory.route,
    Screen.Report.route,
    Screen.Income.route,
    Screen.Expense.route,
    Screen.Salary.route,
    Screen.Profile.route
)

private fun tabFor(route: String?): BottomTab? = when (route) {
    Screen.Dashboard.route -> BottomTab.Dashboard
    Screen.Barber.route -> BottomTab.Barber
    Screen.Inventory.route -> BottomTab.Inventory
    Screen.Report.route -> BottomTab.Report
    else -> null
}

private fun routeFor(tab: BottomTab): String = when (tab) {
    BottomTab.Dashboard -> Screen.Dashboard.route
    BottomTab.Barber -> Screen.Barber.route
    BottomTab.Inventory -> Screen.Inventory.route
    BottomTab.Report -> Screen.Report.route
}

// Pembungkus NavHost: menambahkan menu bawah dan menu Plus.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(
    navController: NavHostController,
    content: @Composable (Modifier) -> Unit
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route
    val showBottomBar = route != null && route in routesWithBottomBar
    var showPlusMenu by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = WarmCream,
        bottomBar = {
            if (showBottomBar) {
                KelolaCutBottomBar(
                    selected = tabFor(route),
                    onTabClick = { tab ->
                        navController.navigate(routeFor(tab)) {
                            popUpTo(Screen.Dashboard.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onPlusClick = { showPlusMenu = true }
                )
            }
        }
    ) { innerPadding ->
        content(
            Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        )
    }

    // Tepat 3 shortcut sesuai SRS FR-59
    if (showPlusMenu) {
        ModalBottomSheet(
            onDismissRequest = { showPlusMenu = false },
            containerColor = WarmCream,
            tonalElevation = 0.dp,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp, bottom = 10.dp)
                        .width(40.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(BorderBeige)
                )
            }
        ) {
            PlusMenuContent(
                onAddIncomeClick = {
                    showPlusMenu = false
                    navController.navigate(Screen.AddIncome.route)
                },
                onAddExpenseClick = {
                    showPlusMenu = false
                    navController.navigate(Screen.AddExpense.route)
                },
                onSalaryClick = {
                    showPlusMenu = false
                    navController.navigate(Screen.Salary.route)
                }
            )
        }
    }
}
