package com.example.kelolacut.ui.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.kelolacut.KelolaCutApp
import com.example.kelolacut.ui.viewmodel.auth.AuthViewModel
import com.example.kelolacut.ui.viewmodel.barber.BarberViewModel
import com.example.kelolacut.ui.viewmodel.dashboard.DashboardViewModel
import com.example.kelolacut.ui.viewmodel.expense.ExpenseViewModel
import com.example.kelolacut.ui.viewmodel.income.IncomeViewModel
import com.example.kelolacut.ui.viewmodel.inventory.InventoryViewModel
import com.example.kelolacut.ui.viewmodel.profile.ProfileViewModel
import com.example.kelolacut.ui.viewmodel.report.ReportViewModel
import com.example.kelolacut.ui.viewmodel.salary.SalaryViewModel

// Satu pintu untuk membuat semua ViewModel yang membutuhkan repository.
// Pemakaian di layar: viewModel(factory = AppViewModelProvider.Factory)
object AppViewModelProvider {

    val Factory = viewModelFactory {
        initializer {
            AuthViewModel(kelolaCutApp().container.authRepository)
        }
        initializer {
            BarberViewModel(
                barberRepository = kelolaCutApp().container.barberRepository
            )
        }
        initializer {
            val container = kelolaCutApp().container
            DashboardViewModel(
                dashboardRepository = container.dashboardRepository,
                authRepository = container.authRepository
            )
        }
        initializer {
            SalaryViewModel(kelolaCutApp().container.salaryPaymentRepository)
        }
        initializer {
            ProfileViewModel(kelolaCutApp().container.authRepository)
        }
        initializer {
            IncomeViewModel(kelolaCutApp().container.incomeRepository)
        }
        initializer {
            ExpenseViewModel(kelolaCutApp().container.expenseRepository)
        }
        initializer {
            InventoryViewModel(kelolaCutApp().container.inventoryRepository)
        }
        initializer {
            ReportViewModel(kelolaCutApp().container.reportRepository)
        }
    }
}

fun CreationExtras.kelolaCutApp(): KelolaCutApp =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as KelolaCutApp
