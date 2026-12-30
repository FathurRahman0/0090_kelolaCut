package com.example.kelolacut.ui.viewmodel.salary

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kelolacut.R
import com.example.kelolacut.data.remote.dto.response.SalaryOverviewResponse
import com.example.kelolacut.data.remote.dto.response.SalaryPaymentDto
import com.example.kelolacut.data.repository.SalaryPaymentRepository
import com.example.kelolacut.utils.PeriodHelper
import com.example.kelolacut.utils.Resource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SalaryUiState(
    // Pembayaran gaji
    val periode: String = PeriodHelper.currentPeriode(),      // YYYY-MM
    val overview: SalaryOverviewResponse? = null,
    val selectedBarberId: Int? = null,
    val paymentDate: String = PeriodHelper.todayApi(),         // YYYY-MM-DD
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    // Riwayat pembayaran
    val history: List<SalaryPaymentDto> = emptyList(),
    val historyTotal: Double = 0.0,
    val historySearch: String = "",
    val historyPeriode: String? = null,                        // null = semua periode (FR-52)
    val isHistoryLoading: Boolean = false,
    // Pesan: kesalahan dari server berupa teks, pesan sukses berupa id teks di strings.xml
    val errorMessage: String? = null,
    @StringRes val successMessageRes: Int? = null
)

class SalaryViewModel(
    private val repository: SalaryPaymentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SalaryUiState())
    val uiState: StateFlow<SalaryUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    // ---------- Pembayaran gaji ----------

    fun loadOverview() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = repository.overview(_uiState.value.periode)) {
                is Resource.Success -> _uiState.update { state ->
                    val items = result.data.items
                    // Pertahankan karyawan yang sedang dipilih, jika tidak ada pilih yang pertama
                    val selected = items.firstOrNull { it.idBarber == state.selectedBarberId }?.idBarber
                        ?: items.firstOrNull()?.idBarber
                    state.copy(overview = result.data, selectedBarberId = selected, isLoading = false)
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun onPeriodeChange(periode: String) {
        _uiState.update { it.copy(periode = periode) }
        loadOverview()
    }

    fun onBarberSelected(barberId: Int) {
        _uiState.update { it.copy(selectedBarberId = barberId) }
    }

    fun onPaymentDateChange(date: String) {
        _uiState.update { it.copy(paymentDate = date) }
    }

    // Konfirmasi pembayaran: server menyimpan pembayaran dan satu pengeluaran Gaji
    fun confirmPayment() {
        val state = _uiState.value
        val barberId = state.selectedBarberId ?: return
        if (state.isSaving) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }

            when (val result = repository.confirmPayment(barberId, state.periode, state.paymentDate)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(isSaving = false, successMessageRes = R.string.salary_success)
                    }
                    loadOverview()
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isSaving = false, errorMessage = result.message)
                }
            }
        }
    }

    // ---------- Riwayat pembayaran ----------

    fun loadHistory() {
        viewModelScope.launch {
            _uiState.update { it.copy(isHistoryLoading = true) }
            val state = _uiState.value
            val search = state.historySearch.trim().ifBlank { null }

            when (val result = repository.history(periode = state.historyPeriode, search = search)) {
                is Resource.Success -> _uiState.update {
                    it.copy(
                        isHistoryLoading = false,
                        history = result.data.items,
                        historyTotal = result.data.total
                    )
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isHistoryLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    // Pencarian nama karyawan, ditunda sebentar agar tidak memanggil server di setiap huruf
    fun onHistorySearchChange(text: String) {
        _uiState.update { it.copy(historySearch = text) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            loadHistory()
        }
    }

    // Filter periode riwayat pembayaran gaji (FR-52). null = semua periode
    fun onHistoryPeriodeChange(periode: String?) {
        _uiState.update { it.copy(historyPeriode = periode) }
        loadHistory()
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessageRes = null) }
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 400L
    }
}
