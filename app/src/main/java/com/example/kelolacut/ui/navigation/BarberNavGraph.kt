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
import com.example.kelolacut.ui.screens.barber.BarberDetailScreen
import com.example.kelolacut.ui.screens.barber.BarberFormScreen
import com.example.kelolacut.ui.screens.barber.BarberSalaryHistoryScreen
import com.example.kelolacut.ui.screens.barber.BarberScreen
import com.example.kelolacut.ui.viewmodel.AppViewModelProvider
import com.example.kelolacut.ui.viewmodel.barber.BarberViewModel

// Nama argumen rute (sama dengan yang ada di Screen.kt)
private const val ARG_BARBER_ID = "barberId"

// Rute Karyawan: daftar, detail, tambah, ubah, dan riwayat gaji.
// Dipanggil di dalam NavHost: barberGraph(navController)
fun NavGraphBuilder.barberGraph(navController: NavHostController) {

    // ---------- DAFTAR KARYAWAN ----------
    composable(Screen.Barber.route) {
        val viewModel: BarberViewModel = viewModel(factory = AppViewModelProvider.Factory)
        val state by viewModel.uiState.collectAsState()

        LaunchedEffect(Unit) { viewModel.loadBarbers() }
        ToastEffect(message = state.errorMessage, onShown = viewModel::clearMessages)

        BarberScreen(
            state = state,
            onBackClick = { navController.popBackStack() },
            onSearchChange = viewModel::onSearchChange,
            onFilterChange = viewModel::onFilterChange,
            onAddClick = { navController.navigate(Screen.AddBarber.route) },
            onBarberClick = { navController.navigate(Screen.BarberDetail.createRoute(it.id)) },
            onRetry = viewModel::loadBarbers
        )
    }

    // ---------- DETAIL KARYAWAN ----------
    composable(
        route = Screen.BarberDetail.route,
        arguments = listOf(navArgument(ARG_BARBER_ID) { type = NavType.IntType })
    ) { backStackEntry ->
        val barberId = backStackEntry.arguments?.getInt(ARG_BARBER_ID) ?: 0
        val context = LocalContext.current
        val viewModel: BarberViewModel = viewModel(factory = AppViewModelProvider.Factory)
        val state by viewModel.uiState.collectAsState()

        // Dimuat ulang setiap halaman dibuka (termasuk setelah kembali dari formulir ubah)
        LaunchedEffect(barberId) { viewModel.loadDetail(barberId) }
        ToastEffect(message = state.errorMessage, onShown = viewModel::clearMessages)

        BarberDetailScreen(
            state = state,
            onBackClick = { navController.popBackStack() },
            onEditClick = { navController.navigate(Screen.EditBarber.createRoute(it.id)) },
            onHistoryClick = { navController.navigate(Screen.BarberSalaryHistory.createRoute(barberId)) },
            onDeleteConfirmed = { barber ->
                viewModel.deleteBarber(barber.id) { deactivated ->
                    val messageRes = if (deactivated) R.string.barber_deactivated else R.string.barber_deleted
                    Toast.makeText(context, context.getString(messageRes), Toast.LENGTH_LONG).show()
                    navController.popBackStack()
                }
            },
            onRetry = { viewModel.loadDetail(barberId) }
        )
    }

    // ---------- TAMBAH DAN UBAH KARYAWAN ----------
    composable(Screen.AddBarber.route) {
        BarberFormRoute(navController = navController, barberId = null)
    }

    composable(
        route = Screen.EditBarber.route,
        arguments = listOf(navArgument(ARG_BARBER_ID) { type = NavType.IntType })
    ) { backStackEntry ->
        BarberFormRoute(
            navController = navController,
            barberId = backStackEntry.arguments?.getInt(ARG_BARBER_ID)
        )
    }

    // ---------- RIWAYAT DAN UBAH GAJI ----------
    composable(
        route = Screen.BarberSalaryHistory.route,
        arguments = listOf(navArgument(ARG_BARBER_ID) { type = NavType.IntType })
    ) { backStackEntry ->
        val barberId = backStackEntry.arguments?.getInt(ARG_BARBER_ID) ?: 0
        val viewModel: BarberViewModel = viewModel(factory = AppViewModelProvider.Factory)
        val state by viewModel.uiState.collectAsState()

        LaunchedEffect(barberId) { viewModel.loadDetail(barberId) }

        val successText = state.successMessageRes?.let { stringResource(it) }
        ToastEffect(message = state.errorMessage, onShown = viewModel::clearMessages)
        ToastEffect(message = successText, onShown = viewModel::clearMessages)

        BarberSalaryHistoryScreen(
            state = state,
            onBackClick = { navController.popBackStack() },
            onChangeSalaryClick = viewModel::resetSalaryInput,
            onSalaryInputChange = viewModel::onSalaryInputChange,
            onSubmitSalary = { onDone -> viewModel.submitSalary(barberId, onDone) },
            onRetry = { viewModel.loadDetail(barberId) }
        )
    }
}

@Composable
private fun BarberFormRoute(navController: NavHostController, barberId: Int?) {
    val context = LocalContext.current
    val viewModel: BarberViewModel = viewModel(factory = AppViewModelProvider.Factory)
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(barberId) { viewModel.startForm(barberId) }
    ToastEffect(message = state.errorMessage, onShown = viewModel::clearMessages)

    BarberFormScreen(
        state = state,
        onBackClick = { navController.popBackStack() },
        onNamaChange = viewModel::onNamaChange,
        onTeleponChange = viewModel::onTeleponChange,
        onAlamatChange = viewModel::onAlamatChange,
        onTanggalChange = viewModel::onTanggalChange,
        onPhotoChange = viewModel::onPhotoChange,
        onStatusChange = viewModel::onStatusChange,
        onSaveClick = {
            viewModel.save {
                Toast.makeText(context, context.getString(R.string.barber_saved), Toast.LENGTH_SHORT).show()
                navController.popBackStack()
            }
        }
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
