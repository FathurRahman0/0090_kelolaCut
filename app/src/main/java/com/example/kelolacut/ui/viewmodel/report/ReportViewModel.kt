package com.example.kelolacut.ui.viewmodel.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kelolacut.data.remote.dto.response.ReportResponse
import com.example.kelolacut.data.repository.ReportRepository
import com.example.kelolacut.utils.FilterPeriod
import com.example.kelolacut.utils.PeriodHelper
import com.example.kelolacut.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReportUiState(
    val isLoading: Boolean = false,
    val data: ReportResponse? = null,
    val errorMessage: String? = null,
    val period: FilterPeriod = FilterPeriod.ThisMonth
)

class ReportViewModel(
    private val repository: ReportRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    // Laporan selalu punya periode, jadi pilihan "Semua periode" tidak ditawarkan
    val periods: List<FilterPeriod> = PeriodHelper.filterOptions().filter { it != FilterPeriod.All }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val period = _uiState.value.period

            when (val result = repository.report(start = period.start, end = period.end)) {
                is Resource.Success -> _uiState.update { it.copy(isLoading = false, data = result.data) }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun onPeriodSelected(period: FilterPeriod) {
        _uiState.update { it.copy(period = period) }
        load()
    }
}
