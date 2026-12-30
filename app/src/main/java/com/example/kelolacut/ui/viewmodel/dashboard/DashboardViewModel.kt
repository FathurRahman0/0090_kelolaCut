package com.example.kelolacut.ui.viewmodel.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kelolacut.data.remote.dto.response.DashboardResponse
import com.example.kelolacut.data.repository.AuthRepository
import com.example.kelolacut.data.repository.DashboardRepository
import com.example.kelolacut.utils.DashboardPeriod
import com.example.kelolacut.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DashboardUiState(
    val isLoading: Boolean = false,
    val data: DashboardResponse? = null,
    val errorMessage: String? = null,
    val ownerName: String = "",
    val selectedPeriod: DashboardPeriod = DashboardPeriod.ThisMonth
)

class DashboardViewModel(
    private val dashboardRepository: DashboardRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    fun load() {
        loadOwnerName()
        loadSummary()
    }

    fun selectPeriod(period: DashboardPeriod) {
        _uiState.update { it.copy(selectedPeriod = period) }
        loadSummary()
    }

    // Nama Owner diambil dari server, hanya sekali
    private fun loadOwnerName() {
        if (_uiState.value.ownerName.isNotBlank()) return
        viewModelScope.launch {
            val result = authRepository.me()
            if (result is Resource.Success) {
                _uiState.update { it.copy(ownerName = result.data.nama.orEmpty()) }
            }
        }
    }

    private fun loadSummary() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val period = _uiState.value.selectedPeriod

            when (val result = dashboardRepository.summary(period.start, period.end, period.preset)) {
                is Resource.Success -> _uiState.update {
                    it.copy(isLoading = false, data = result.data)
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }
}
