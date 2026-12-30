package com.example.kelolacut.ui.viewmodel.income

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kelolacut.R
import com.example.kelolacut.data.remote.dto.request.IncomeRequest
import com.example.kelolacut.data.remote.dto.response.IncomeDto
import com.example.kelolacut.data.repository.IncomeRepository
import com.example.kelolacut.ui.components.resolvePresetOrCustom
import com.example.kelolacut.utils.AppText
import com.example.kelolacut.utils.FilterPeriod
import com.example.kelolacut.utils.PeriodHelper
import com.example.kelolacut.utils.Resource
import java.math.BigDecimal
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Isi formulir tambah atau ubah pemasukan. jumlah berupa angka tanpa pemisah.
data class IncomeForm(
    val id: Int? = null,
    val sumber: String = "",
    val isCustomSumber: Boolean = false,
    val jumlah: String = "",
    val tanggal: String = PeriodHelper.todayApi(),     // YYYY-MM-DD
    val metode: String = "",
    val catatan: String = "",
    @StringRes val sumberErrorRes: Int? = null,
    @StringRes val jumlahErrorRes: Int? = null
)

data class IncomeUiState(
    // Daftar
    val items: List<IncomeDto> = emptyList(),
    val total: Double = 0.0,
    val search: String = "",
    val period: FilterPeriod = FilterPeriod.All,
    val isLoading: Boolean = false,
    // Formulir
    val form: IncomeForm = IncomeForm(),
    val isSaving: Boolean = false,
    // Pesan: kesalahan dari server berupa teks, pesan sukses berupa id teks di strings.xml
    val errorMessage: String? = null,
    @StringRes val successMessageRes: Int? = null
)

class IncomeViewModel(
    private val repository: IncomeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(IncomeUiState())
    val uiState: StateFlow<IncomeUiState> = _uiState.asStateFlow()

    // Daftar pilihan filter periode
    val periods: List<FilterPeriod> = PeriodHelper.filterOptions()

    private var searchJob: Job? = null

    private fun sourcePresets(): List<String> = listOf(
        AppText.get(R.string.income_src_haircut),
        AppText.get(R.string.income_src_grooming),
        AppText.get(R.string.income_src_treatment),
        AppText.get(R.string.income_src_product)
    )

    // ---------- Daftar ----------

    fun loadList() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val state = _uiState.value

            val result = repository.getAll(
                search = state.search.trim().ifBlank { null },
                start = state.period.start,
                end = state.period.end
            )
            when (result) {
                is Resource.Success -> _uiState.update {
                    it.copy(isLoading = false, items = result.data.items, total = result.data.total)
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    // Pencarian ditunda sebentar agar tidak memanggil server di setiap huruf
    fun onSearchChange(text: String) {
        _uiState.update { it.copy(search = text) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            loadList()
        }
    }

    fun onPeriodSelected(period: FilterPeriod) {
        _uiState.update { it.copy(period = period) }
        loadList()
    }

    fun delete(item: IncomeDto) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = repository.delete(item.idIncome)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(successMessageRes = R.string.income_deleted) }
                    loadList()
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    // ---------- Formulir ----------

    // id = null untuk tambah baru, selain itu memuat data yang akan diubah
    fun startForm(id: Int?) {
        if (id == null) {
            _uiState.update {
                it.copy(
                    form = IncomeForm(
                        sumber = AppText.get(R.string.income_src_haircut),
                        isCustomSumber = false,
                        metode = AppText.get(R.string.pay_method_cash)
                    )
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = repository.getById(id)) {
                is Resource.Success -> {
                    val item = result.data
                    val (resolvedSumber, isCustom) = resolvePresetOrCustom(
                        rawValue = item.sumber.orEmpty(),
                        presets = sourcePresets()
                    )
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            form = IncomeForm(
                                id = item.idIncome,
                                sumber = resolvedSumber,
                                isCustomSumber = isCustom,
                                jumlah = BigDecimal.valueOf(item.jumlah).stripTrailingZeros().toPlainString(),
                                tanggal = item.tanggal ?: PeriodHelper.todayApi(),
                                metode = item.metodePembayaran.orEmpty().ifBlank {
                                    AppText.get(R.string.pay_method_cash)
                                },
                                catatan = item.catatan.orEmpty()
                            )
                        )
                    }
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun onSumberPresetSelected(value: String) =
        updateForm { it.copy(sumber = value, isCustomSumber = false, sumberErrorRes = null) }

    fun onSumberOtherSelected() =
        updateForm {
            it.copy(
                sumber = if (it.isCustomSumber) it.sumber else "",
                isCustomSumber = true,
                sumberErrorRes = null
            )
        }

    fun onSumberCustomChange(value: String) =
        updateForm { it.copy(sumber = value, isCustomSumber = true, sumberErrorRes = null) }

    fun onSumberChange(value: String) = onSumberCustomChange(value)

    // Hanya angka yang diterima
    fun onJumlahChange(value: String) =
        updateForm { it.copy(jumlah = value.filter { char -> char.isDigit() }, jumlahErrorRes = null) }

    fun onTanggalChange(value: String) = updateForm { it.copy(tanggal = value) }
    fun onMetodeChange(value: String) = updateForm { it.copy(metode = value) }
    fun onCatatanChange(value: String) = updateForm { it.copy(catatan = value) }

    fun save(onSuccess: () -> Unit) {
        val form = _uiState.value.form
        if (_uiState.value.isSaving) return

        val sumberError = if (form.sumber.isBlank()) R.string.err_field_required else null
        val amount = form.jumlah.toDoubleOrNull()
        val jumlahError = if (amount == null || amount <= 0.0) R.string.err_amount_invalid else null

        if (sumberError != null || jumlahError != null) {
            updateForm { it.copy(sumberErrorRes = sumberError, jumlahErrorRes = jumlahError) }
            return
        }

        val request = IncomeRequest(
            sumber = form.sumber.trim(),
            jumlah = amount ?: 0.0,
            tanggal = form.tanggal,
            metodePembayaran = form.metode.trim().ifBlank { null },
            catatan = form.catatan.trim().ifBlank { null }
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }

            val result = if (form.id == null) repository.create(request) else repository.update(form.id, request)
            when (result) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(isSaving = false, successMessageRes = R.string.income_saved)
                    }
                    onSuccess()
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isSaving = false, errorMessage = result.message)
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessageRes = null) }
    }

    private fun updateForm(transform: (IncomeForm) -> IncomeForm) {
        _uiState.update { it.copy(form = transform(it.form)) }
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 400L
    }
}
