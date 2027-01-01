package com.example.kelolacut.ui.navigation

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.kelolacut.R
import com.example.kelolacut.ui.screens.dashboard.DashboardScreen
import com.example.kelolacut.ui.screens.expense.ExpenseFormScreen
import com.example.kelolacut.ui.screens.expense.ExpenseScreen
import com.example.kelolacut.ui.screens.income.IncomeFormScreen
import com.example.kelolacut.ui.screens.income.IncomeScreen
import com.example.kelolacut.ui.screens.inventory.InventoryDetailScreen
import com.example.kelolacut.ui.screens.inventory.InventoryFormScreen
import com.example.kelolacut.ui.screens.inventory.InventoryScreen
import com.example.kelolacut.ui.screens.inventory.StockFormCallbacks
import com.example.kelolacut.ui.screens.profile.ProfileScreen
import com.example.kelolacut.ui.screens.report.ReportScreen
import com.example.kelolacut.ui.screens.salary.SalaryHistoryScreen
import com.example.kelolacut.ui.screens.salary.SalaryScreen
import com.example.kelolacut.ui.viewmodel.AppViewModelProvider
import com.example.kelolacut.ui.viewmodel.dashboard.DashboardViewModel
import com.example.kelolacut.ui.viewmodel.expense.ExpenseViewModel
import com.example.kelolacut.ui.viewmodel.income.IncomeViewModel
import com.example.kelolacut.ui.viewmodel.inventory.InventoryViewModel
import com.example.kelolacut.ui.viewmodel.profile.ProfileViewModel
import com.example.kelolacut.ui.viewmodel.report.ReportViewModel
import com.example.kelolacut.ui.viewmodel.salary.SalaryViewModel
import com.example.kelolacut.utils.PeriodHelper

// Nama argumen rute
private const val ARG_INCOME_ID = "incomeId"
private const val ARG_EXPENSE_ID = "expenseId"
private const val ARG_ITEM_ID = "itemId"

// Rute Dashboard, Pembayaran Gaji, Riwayat Gaji, Profil, Pemasukan, Pengeluaran, Inventaris, dan Laporan.
// Dipanggil di dalam NavHost: financeGraph(navController)
fun NavGraphBuilder.financeGraph(navController: NavHostController) {

    // ---------- DASHBOARD ----------
    composable(Screen.Dashboard.route) {
        val viewModel: DashboardViewModel = viewModel(factory = AppViewModelProvider.Factory)
        val state by viewModel.uiState.collectAsState()

        // Dimuat ulang setiap Dashboard dibuka, supaya angka mengikuti data terbaru
        LaunchedEffect(Unit) { viewModel.load() }

        DashboardScreen(
            state = state,
            periods = PeriodHelper.dashboardOptions(),
            onPeriodSelected = viewModel::selectPeriod,
            onRetry = viewModel::load,
            onIncomeClick = { navController.navigate(Screen.Income.route) },
            onExpenseClick = { navController.navigate(Screen.Expense.route) },
            onReportClick = { navController.navigate(Screen.Report.route) },
            onSalaryClick = { navController.navigate(Screen.Salary.route) },
            onInventoryClick = { navController.navigate(Screen.Inventory.route) },
            onProfileClick = { navController.navigate(Screen.Profile.route) },
            onBarberClick = { navController.navigate(Screen.Barber.route) }
        )
    }

    // ---------- PEMBAYARAN GAJI ----------
    composable(Screen.Salary.route) {
        val viewModel: SalaryViewModel = viewModel(factory = AppViewModelProvider.Factory)
        val state by viewModel.uiState.collectAsState()

        LaunchedEffect(Unit) { viewModel.loadOverview() }

        val successText = state.successMessageRes?.let { stringResource(it) }
        ToastEffect(message = state.errorMessage, onShown = viewModel::clearMessages)
        ToastEffect(message = successText, onShown = viewModel::clearMessages)

        SalaryScreen(
            state = state,
            periods = PeriodHelper.recentPeriods(),
            onBackClick = { navController.popBackStack() },
            onPeriodSelected = viewModel::onPeriodeChange,
            onBarberSelected = viewModel::onBarberSelected,
            onDateChange = viewModel::onPaymentDateChange,
            onConfirmPayment = viewModel::confirmPayment,
            onHistoryClick = { navController.navigate(Screen.SalaryHistory.route) },
            onRetry = viewModel::loadOverview
        )
    }

    composable(Screen.SalaryHistory.route) {
        val viewModel: SalaryViewModel = viewModel(factory = AppViewModelProvider.Factory)
        val state by viewModel.uiState.collectAsState()

        LaunchedEffect(Unit) { viewModel.loadHistory() }
        ToastEffect(message = state.errorMessage, onShown = viewModel::clearMessages)

        SalaryHistoryScreen(
            state = state,
            onBackClick = { navController.popBackStack() },
            onSearchChange = viewModel::onHistorySearchChange,
            periods = PeriodHelper.recentPeriods(),
            onPeriodSelected = viewModel::onHistoryPeriodeChange
        )
    }

    // ---------- PROFIL OWNER ----------
    composable(Screen.Profile.route) {
        val viewModel: ProfileViewModel = viewModel(factory = AppViewModelProvider.Factory)
        val state by viewModel.uiState.collectAsState()

        LaunchedEffect(Unit) { viewModel.load() }
        ToastEffect(message = state.errorMessage, onShown = viewModel::clearError)

        ProfileScreen(
            state = state,
            onBackClick = { navController.popBackStack() },
            onLogoutConfirmed = {
                viewModel.logout {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            }
        )
    }

    // ---------- PEMASUKAN ----------
    composable(Screen.Income.route) {
        val viewModel: IncomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
        val state by viewModel.uiState.collectAsState()

        LaunchedEffect(Unit) { viewModel.loadList() }

        val successText = state.successMessageRes?.let { stringResource(it) }
        ToastEffect(message = state.errorMessage, onShown = viewModel::clearMessages)
        ToastEffect(message = successText, onShown = viewModel::clearMessages)

        IncomeScreen(
            state = state,
            periods = viewModel.periods,
            onBackClick = { navController.popBackStack() },
            onSearchChange = viewModel::onSearchChange,
            onPeriodSelected = viewModel::onPeriodSelected,
            onAddClick = { navController.navigate(Screen.AddIncome.route) },
            onEditClick = { navController.navigate(Screen.EditIncome.createRoute(it.idIncome)) },
            onDeleteConfirmed = viewModel::delete,
            onRetry = viewModel::loadList
        )
    }

    composable(Screen.AddIncome.route) {
        IncomeFormRoute(navController = navController, incomeId = null)
    }

    composable(
        route = Screen.EditIncome.route,
        arguments = listOf(navArgument(ARG_INCOME_ID) { type = NavType.IntType })
    ) { backStackEntry ->
        IncomeFormRoute(
            navController = navController,
            incomeId = backStackEntry.arguments?.getInt(ARG_INCOME_ID)
        )
    }

    // ---------- PENGELUARAN ----------
    composable(Screen.Expense.route) {
        val viewModel: ExpenseViewModel = viewModel(factory = AppViewModelProvider.Factory)
        val state by viewModel.uiState.collectAsState()

        LaunchedEffect(Unit) { viewModel.loadList() }

        val successText = state.successMessageRes?.let { stringResource(it) }
        ToastEffect(message = state.errorMessage, onShown = viewModel::clearMessages)
        ToastEffect(message = successText, onShown = viewModel::clearMessages)

        ExpenseScreen(
            state = state,
            periods = viewModel.periods,
            onBackClick = { navController.popBackStack() },
            onSearchChange = viewModel::onSearchChange,
            onPeriodSelected = viewModel::onPeriodSelected,
            onCategorySelected = viewModel::onCategoryFilterSelected,
            onAddClick = { navController.navigate(Screen.AddExpense.route) },
            onEditClick = { navController.navigate(Screen.EditExpense.createRoute(it.idExpense)) },
            onDeleteConfirmed = viewModel::delete,
            onRetry = viewModel::loadList,
            onSalaryClick = { navController.navigate(Screen.Salary.route) }
        )
    }

    composable(Screen.AddExpense.route) {
        ExpenseFormRoute(navController = navController, expenseId = null)
    }

    composable(
        route = Screen.EditExpense.route,
        arguments = listOf(navArgument(ARG_EXPENSE_ID) { type = NavType.IntType })
    ) { backStackEntry ->
        ExpenseFormRoute(
            navController = navController,
            expenseId = backStackEntry.arguments?.getInt(ARG_EXPENSE_ID)
        )
    }

    // ---------- INVENTARIS ----------
    composable(Screen.Inventory.route) {
        val viewModel: InventoryViewModel = viewModel(factory = AppViewModelProvider.Factory)
        val state by viewModel.uiState.collectAsState()

        LaunchedEffect(Unit) { viewModel.loadList() }
        ToastEffect(message = state.errorMessage, onShown = viewModel::clearMessages)

        InventoryScreen(
            state = state,
            onBackClick = { navController.popBackStack() },
            onSearchChange = viewModel::onSearchChange,
            onLowStockToggle = viewModel::onLowStockToggle,
            onAddClick = { navController.navigate(Screen.AddItem.route) },
            onItemClick = { navController.navigate(Screen.InventoryDetail.createRoute(it.idItem)) },
            onRetry = viewModel::loadList,
            onEditItemClick = { navController.navigate(Screen.EditItem.createRoute(it.idItem)) }
        )
    }

    composable(Screen.AddItem.route) {
        InventoryFormRoute(navController = navController, itemId = null)
    }

    composable(
        route = Screen.EditItem.route,
        arguments = listOf(navArgument(ARG_ITEM_ID) { type = NavType.IntType })
    ) { backStackEntry ->
        InventoryFormRoute(
            navController = navController,
            itemId = backStackEntry.arguments?.getInt(ARG_ITEM_ID)
        )
    }

    composable(
        route = Screen.InventoryDetail.route,
        arguments = listOf(navArgument(ARG_ITEM_ID) { type = NavType.IntType })
    ) { backStackEntry ->
        InventoryDetailRoute(
            navController = navController,
            itemId = backStackEntry.arguments?.getInt(ARG_ITEM_ID) ?: 0
        )
    }

    // ---------- LAPORAN ----------
    composable(Screen.Report.route) {
        val viewModel: ReportViewModel = viewModel(factory = AppViewModelProvider.Factory)
        val state by viewModel.uiState.collectAsState()

        LaunchedEffect(Unit) { viewModel.load() }

        ReportScreen(
            state = state,
            periods = viewModel.periods,
            onBackClick = { navController.popBackStack() },
            onPeriodSelected = viewModel::onPeriodSelected,
            onRetry = viewModel::load
        )
    }
}

@Composable
private fun IncomeFormRoute(navController: NavHostController, incomeId: Int?) {
    val context = LocalContext.current
    val viewModel: IncomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(incomeId) { viewModel.startForm(incomeId) }
    ToastEffect(message = state.errorMessage, onShown = viewModel::clearMessages)

    IncomeFormScreen(
        state = state,
        onBackClick = { navController.popBackStack() },
        onSumberChange = viewModel::onSumberChange,
        onJumlahChange = viewModel::onJumlahChange,
        onTanggalChange = viewModel::onTanggalChange,
        onMetodeChange = viewModel::onMetodeChange,
        onCatatanChange = viewModel::onCatatanChange,
        onSaveClick = {
            viewModel.save {
                Toast.makeText(context, context.getString(R.string.income_saved), Toast.LENGTH_SHORT).show()
                navController.popBackStack()
            }
        },
        onSumberPresetSelected = viewModel::onSumberPresetSelected,
        onSumberOtherSelected = viewModel::onSumberOtherSelected
    )
}

@Composable
private fun ExpenseFormRoute(navController: NavHostController, expenseId: Int?) {
    val context = LocalContext.current
    val viewModel: ExpenseViewModel = viewModel(factory = AppViewModelProvider.Factory)
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(expenseId) { viewModel.startForm(expenseId) }
    ToastEffect(message = state.errorMessage, onShown = viewModel::clearMessages)

    ExpenseFormScreen(
        state = state,
        onBackClick = { navController.popBackStack() },
        onNamaChange = viewModel::onNamaChange,
        onKategoriChange = viewModel::onKategoriChange,
        onJumlahChange = viewModel::onJumlahChange,
        onTanggalChange = viewModel::onTanggalChange,
        onMetodeChange = viewModel::onMetodeChange,
        onCatatanChange = viewModel::onCatatanChange,
        onSaveClick = {
            viewModel.save {
                Toast.makeText(context, context.getString(R.string.expense_saved), Toast.LENGTH_SHORT).show()
                navController.popBackStack()
            }
        },
        onKategoriOtherSelected = viewModel::onKategoriOtherSelected,
        onKategoriCustomChange = viewModel::onKategoriCustomChange
    )
}

@Composable
private fun InventoryFormRoute(navController: NavHostController, itemId: Int?) {
    val context = LocalContext.current
    val viewModel: InventoryViewModel = viewModel(factory = AppViewModelProvider.Factory)
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(itemId) { viewModel.startForm(itemId) }
    ToastEffect(message = state.errorMessage, onShown = viewModel::clearMessages)

    InventoryFormScreen(
        state = state,
        onBackClick = { navController.popBackStack() },
        onNamaChange = viewModel::onNamaChange,
        onKategoriChange = viewModel::onKategoriChange,
        onSatuanChange = viewModel::onSatuanChange,
        onHargaBeliChange = viewModel::onHargaBeliChange,
        onStokMinimumChange = viewModel::onStokMinimumChange,
        onJumlahStokChange = viewModel::onJumlahStokChange,
        onSaveClick = {
            viewModel.save {
                Toast.makeText(context, context.getString(R.string.inv_saved), Toast.LENGTH_SHORT).show()
                navController.popBackStack()
            }
        },
        onKategoriPresetSelected = viewModel::onKategoriPresetSelected,
        onKategoriOtherSelected = viewModel::onKategoriOtherSelected,
        onSatuanPresetSelected = viewModel::onSatuanPresetSelected,
        onSatuanOtherSelected = viewModel::onSatuanOtherSelected
    )
}

@Composable
private fun InventoryDetailRoute(navController: NavHostController, itemId: Int) {
    val context = LocalContext.current
    val viewModel: InventoryViewModel = viewModel(factory = AppViewModelProvider.Factory)
    val state by viewModel.uiState.collectAsState()

    // Dimuat ulang setiap halaman dibuka (termasuk setelah kembali dari formulir ubah)
    LaunchedEffect(itemId) { viewModel.loadDetail(itemId) }

    val successText = state.successMessageRes?.let { stringResource(it) }
    ToastEffect(message = if (state.detail != null) state.errorMessage else null, onShown = viewModel::clearMessages)
    ToastEffect(message = successText, onShown = viewModel::clearMessages)

    InventoryDetailScreen(
        state = state,
        onBackClick = { navController.popBackStack() },
        onEditClick = { navController.navigate(Screen.EditItem.createRoute(it.idItem)) },
        onDeleteConfirmed = { item ->
            viewModel.delete(item.idItem) { deactivated ->
                val messageRes = if (deactivated) R.string.inv_deactivated else R.string.inv_deleted
                Toast.makeText(context, context.getString(messageRes), Toast.LENGTH_LONG).show()
                navController.popBackStack()
            }
        },
        onOpenStockDialog = viewModel::resetStockForm,
        onSubmitStock = { mode, onDone -> viewModel.submitStock(mode, itemId, onDone) },
        stockCallbacks = StockFormCallbacks(
            onJumlahChange = viewModel::onStockJumlahChange,
            onTanggalChange = viewModel::onStockTanggalChange,
            onCatatanChange = viewModel::onStockCatatanChange,
            onPurchaseChange = viewModel::onStockPurchaseChange,
            onHargaChange = viewModel::onStockHargaChange,
            onMetodeChange = viewModel::onStockMetodeChange,
            onReasonPresetSelected = viewModel::onStockReasonPresetSelected,
            onReasonOtherSelected = viewModel::onStockReasonOtherSelected
        ),
        onRetry = { viewModel.loadDetail(itemId) }
    )
}

// Menampilkan pesan sebagai Toast satu kali, lalu memanggil onShown untuk menghapusnya dari state
@Composable
private fun ToastEffect(message: String?, onShown: () -> Unit) {
    val context = LocalContext.current
    LaunchedEffect(message) {
        if (message != null) {
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            onShown()
        }
    }
}
