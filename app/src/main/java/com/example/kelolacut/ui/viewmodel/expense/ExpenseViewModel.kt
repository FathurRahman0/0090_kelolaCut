package com.example.kelolacut.ui.viewmodel.expense

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kelolacut.R
import com.example.kelolacut.data.remote.ApiValues
import com.example.kelolacut.data.remote.dto.request.ExpenseRequest
import com.example.kelolacut.data.remote.dto.response.ExpenseDto
import com.example.kelolacut.data.repository.ExpenseRepository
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

// Isi formulir tambah atau ubah pengeluaran. linked = asal pengeluaran ("gaji", "stok", atau null).
data class ExpenseForm(
    val id: Int? = null,
    val nama: String = "",
    val kategori: String = "",
    val isCustomKategori: Boolean = false,
    val jumlah: String = "",
    val tanggal: String = PeriodHelper.todayApi(),     // YYYY-MM-DD
    val metode: String = "",
    val catatan: String = "",
    val linked: String? = null,
    @StringRes val namaErrorRes: Int? = null,
    @StringRes val kategoriErrorRes: Int? = null,
    @StringRes val jumlahErrorRes: Int? = null
)

data class ExpenseUiState(
    // Daftar
    val items: List<ExpenseDto> = emptyList(),
    val total: Double = 0.0,
    val search: String = "",
    val period: FilterPeriod = FilterPeriod.All,
    val categoryFilter: String? = null,                // null = semua kategori
    val categories: List<String> = emptyList(),        // dari server, tanpa kategori Gaji
    val isLoading: Boolean = false,
    // Formulir
    val form: ExpenseForm = ExpenseForm(),
    val isSaving: Boolean = false,
    // Pesan
    val errorMessage: String? = null,
    @StringRes val successMessageRes: Int? = null
)

class ExpenseViewModel(
    private val repository: ExpenseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExpenseUiState())
    val uiState: StateFlow<ExpenseUiState> = _uiState.asStateFlow()

    val periods: List<FilterPeriod> = PeriodHelper.filterOptions()

    private var searchJob: Job? = null

    private fun fallbackCategories(): List<String> = listOf(
        AppText.get(R.string.expense_cat_operational),
        AppText.get(R.string.expense_cat_utilities),
        AppText.get(R.string.expense_cat_rent),
        AppText.get(R.string.expense_cat_supplies),
        AppText.get(R.string.expense_cat_maintenance)
    )

    private fun systemLockedCategories(): Set<String> = setOf(
        AppText.get(R.string.expense_sys_cat_salary),
        AppText.get(R.string.expense_sys_cat_salary_alt),
        AppText.get(R.string.expense_sys_cat_stock)
    ).map { it.lowercase() }.toSet()

    // Menghapus kategori otomatis sistem (Gaji / Pembelian Stok) dari input manual sesuai FR-46
    private fun manualServerCategories(serverList: List<String>): List<String> {
        val blocked = systemLockedCategories()
        return serverList.filter { it.trim().lowercase() !in blocked }
    }

    // ---------- Daftar ----------

    fun loadList() {
        loadCategories()
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val state = _uiState.value

            val result = repository.getAll(
                search = state.search.trim().ifBlank { null },
                kategori = state.categoryFilter,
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

    // Daftar kategori diambil dari server, hanya sekali
    private fun loadCategories(onLoaded: () -> Unit = {}) {
        if (_uiState.value.categories.isNotEmpty()) {
            onLoaded()
            return
        }
        viewModelScope.launch {
            val result = repository.categories()
            if (result is Resource.Success) {
                _uiState.update { it.copy(categories = result.data) }
            }
            onLoaded()
        }
    }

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

    // category = null berarti semua kategori
    fun onCategoryFilterSelected(category: String?) {
        _uiState.update { it.copy(categoryFilter = category) }
        loadList()
    }

    fun delete(item: ExpenseDto) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = repository.delete(item.idExpense)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(successMessageRes = R.string.expense_deleted) }
                    loadList()
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    // ---------- Formulir ----------

    fun startForm(id: Int?) {
        loadCategories(onLoaded = {
            if (id == null) {
                val serverOpts = manualServerCategories(_uiState.value.categories)
                val defaultCat = serverOpts.firstOrNull() ?: fallbackCategories().first()
                _uiState.update { state ->
                    state.copy(
                        form = ExpenseForm(
                            kategori = defaultCat,
                            isCustomKategori = false,
                            metode = AppText.get(R.string.pay_method_cash)
                        )
                    )
                }
            } else {
                loadExpenseForEdit(id)
            }
        })
    }

    private fun loadExpenseForEdit(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = repository.getById(id)) {
                is Resource.Success -> {
                    val item = result.data
                    val rawKategori = item.kategori.orEmpty()
                    val serverCats = _uiState.value.categories

                    val (resolvedKategori, isCustom) = when {
                        item.terhubung == ApiValues.LINKED_STOCK -> rawKategori to false
                        serverCats.isNotEmpty() -> {
                            val manualOpts = manualServerCategories(serverCats)
                            val matched = manualOpts.firstOrNull { it.equals(rawKategori.trim(), ignoreCase = true) }
                            (matched ?: rawKategori) to false
                        }
                        else -> resolvePresetOrCustom(rawKategori, fallbackCategories())
                    }

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            form = ExpenseForm(
                                id = item.idExpense,
                                nama = item.namaPengeluaran.orEmpty(),
                                kategori = resolvedKategori,
                                isCustomKategori = isCustom,
                                jumlah = BigDecimal.valueOf(item.jumlah).stripTrailingZeros().toPlainString(),
                                tanggal = item.tanggal ?: PeriodHelper.todayApi(),
                                metode = item.metodePembayaran.orEmpty().ifBlank {
                                    AppText.get(R.string.pay_method_cash)
                                },
                                catatan = item.catatan.orEmpty(),
                                linked = item.terhubung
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

    fun onNamaChange(value: String) = updateForm { it.copy(nama = value, namaErrorRes = null) }

    fun onKategoriPresetSelected(value: String) =
        updateForm { it.copy(kategori = value, isCustomKategori = false, kategoriErrorRes = null) }

    fun onKategoriOtherSelected() =
        updateForm {
            it.copy(
                kategori = if (it.isCustomKategori) it.kategori else "",
                isCustomKategori = true,
                kategoriErrorRes = null
            )
        }

    fun onKategoriCustomChange(value: String) =
        updateForm { it.copy(kategori = value, isCustomKategori = true, kategoriErrorRes = null) }

    fun onKategoriChange(value: String) = onKategoriPresetSelected(value)

    // Hanya angka yang diterima
    fun onJumlahChange(value: String) =
        updateForm { it.copy(jumlah = value.filter { char -> char.isDigit() }, jumlahErrorRes = null) }

    fun onTanggalChange(value: String) = updateForm { it.copy(tanggal = value) }
    fun onMetodeChange(value: String) = updateForm { it.copy(metode = value) }
    fun onCatatanChange(value: String) = updateForm { it.copy(catatan = value) }

    fun save(onSuccess: () -> Unit) {
        val form = _uiState.value.form
        if (_uiState.value.isSaving) return

        val namaError = if (form.nama.isBlank()) R.string.err_field_required else null
        val kategoriError = if (form.kategori.isBlank()) R.string.err_field_required else null
        val amount = form.jumlah.toDoubleOrNull()
        val jumlahError = if (amount == null || amount <= 0.0) R.string.err_amount_invalid else null

        if (namaError != null || kategoriError != null || jumlahError != null) {
            updateForm {
                it.copy(namaErrorRes = namaError, kategoriErrorRes = kategoriError, jumlahErrorRes = jumlahError)
            }
            return
        }

        val request = ExpenseRequest(
            namaPengeluaran = form.nama.trim(),
            kategori = form.kategori.trim(),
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
                        it.copy(isSaving = false, successMessageRes = R.string.expense_saved)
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

    private fun updateForm(transform: (ExpenseForm) -> ExpenseForm) {
        _uiState.update { it.copy(form = transform(it.form)) }
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 400L
    }
}
