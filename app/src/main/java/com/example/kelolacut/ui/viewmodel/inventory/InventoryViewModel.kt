package com.example.kelolacut.ui.viewmodel.inventory

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kelolacut.R
import com.example.kelolacut.data.remote.dto.request.ItemRequest
import com.example.kelolacut.data.remote.dto.request.StockInRequest
import com.example.kelolacut.data.remote.dto.request.StockOutRequest
import com.example.kelolacut.data.remote.dto.response.ItemDto
import com.example.kelolacut.data.remote.dto.response.MovementDto
import com.example.kelolacut.data.repository.InventoryRepository
import com.example.kelolacut.ui.components.resolvePresetOrCustom
import com.example.kelolacut.utils.AppText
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

// Isi formulir tambah atau ubah barang. Angka disimpan sebagai teks tanpa pemisah.
data class InventoryForm(
    val id: Int? = null,
    val nama: String = "",
    val kategori: String = "",
    val isCustomKategori: Boolean = false,
    val satuan: String = "",
    val isCustomSatuan: Boolean = false,
    val hargaBeli: String = "",
    val stokMinimum: String = "",
    val jumlahStok: String = "",              // stok awal, hanya untuk barang baru
    @StringRes val namaErrorRes: Int? = null,
    @StringRes val kategoriErrorRes: Int? = null,
    @StringRes val satuanErrorRes: Int? = null
)

enum class StockMode { IN, OUT }

// Isi dialog stok masuk atau keluar
data class StockForm(
    val jumlah: String = "",
    val tanggal: String = PeriodHelper.todayApi(),     // YYYY-MM-DD
    val catatan: String = "",
    val isCustomCatatan: Boolean = false,
    val dariPembelian: Boolean = false,
    val hargaSatuan: String = "",
    val metode: String = "",
    @StringRes val jumlahErrorRes: Int? = null,
    @StringRes val catatanErrorRes: Int? = null,
    @StringRes val hargaErrorRes: Int? = null
)

data class InventoryUiState(
    // Daftar
    val items: List<ItemDto> = emptyList(),
    val allItems: List<ItemDto> = emptyList(),
    val search: String = "",
    val onlyLowStock: Boolean = false,
    val isLoading: Boolean = false,
    // Formulir barang
    val form: InventoryForm = InventoryForm(),
    val isSaving: Boolean = false,
    // Detail dan riwayat stok
    val detail: ItemDto? = null,
    val movements: List<MovementDto> = emptyList(),
    val stockForm: StockForm = StockForm(),
    // Pesan
    val errorMessage: String? = null,
    @StringRes val successMessageRes: Int? = null
)

class InventoryViewModel(
    private val repository: InventoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(InventoryUiState())
    val uiState: StateFlow<InventoryUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    private fun categoryPresets(): List<String> = listOf(
        AppText.get(R.string.inv_cat_hair_product),
        AppText.get(R.string.inv_cat_shaving_tool),
        AppText.get(R.string.inv_cat_supplies),
        AppText.get(R.string.inv_cat_hygiene)
    )

    private fun unitPresets(): List<String> = listOf(
        AppText.get(R.string.inv_unit_pcs),
        AppText.get(R.string.inv_unit_bottle),
        AppText.get(R.string.inv_unit_pack),
        AppText.get(R.string.inv_unit_box),
        AppText.get(R.string.inv_unit_unit),
        AppText.get(R.string.inv_unit_tube)
    )

    // ---------- Daftar ----------

    fun loadList() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val state = _uiState.value
            val isUnfiltered = state.search.isBlank() && !state.onlyLowStock

            val result = repository.getAll(
                search = state.search.trim().ifBlank { null },
                stokRendah = state.onlyLowStock
            )
            when (result) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            items = result.data,
                            allItems = if (isUnfiltered) result.data else it.allItems
                        )
                    }
                    if (!isUnfiltered) {
                        val summaryResult = repository.getAll(search = null, stokRendah = false)
                        if (summaryResult is Resource.Success) {
                            _uiState.update { it.copy(allItems = summaryResult.data) }
                        }
                    }
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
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

    fun onLowStockToggle(onlyLow: Boolean) {
        _uiState.update { it.copy(onlyLowStock = onlyLow) }
        loadList()
    }

    // ---------- Formulir barang ----------

    // id = null untuk tambah baru, selain itu memuat data yang akan diubah
    fun startForm(id: Int?) {
        if (id == null) {
            _uiState.update {
                it.copy(
                    form = InventoryForm(
                        kategori = AppText.get(R.string.inv_cat_hair_product),
                        isCustomKategori = false,
                        satuan = AppText.get(R.string.inv_unit_pcs),
                        isCustomSatuan = false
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
                    val (resolvedKat, customKat) = resolvePresetOrCustom(
                        rawValue = item.kategori.orEmpty(),
                        presets = categoryPresets()
                    )
                    val (resolvedSat, customSat) = resolvePresetOrCustom(
                        rawValue = item.satuan.orEmpty(),
                        presets = unitPresets()
                    )
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            form = InventoryForm(
                                id = item.idItem,
                                nama = item.namaBarang.orEmpty(),
                                kategori = resolvedKat,
                                isCustomKategori = customKat,
                                satuan = resolvedSat,
                                isCustomSatuan = customSat,
                                hargaBeli = BigDecimal.valueOf(item.hargaBeli).stripTrailingZeros().toPlainString(),
                                stokMinimum = item.stokMinimum.toString()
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

    fun onKategoriChange(value: String) = onKategoriCustomChange(value)

    fun onSatuanPresetSelected(value: String) =
        updateForm { it.copy(satuan = value, isCustomSatuan = false, satuanErrorRes = null) }

    fun onSatuanOtherSelected() =
        updateForm {
            it.copy(
                satuan = if (it.isCustomSatuan) it.satuan else "",
                isCustomSatuan = true,
                satuanErrorRes = null
            )
        }

    fun onSatuanCustomChange(value: String) =
        updateForm { it.copy(satuan = value, isCustomSatuan = true, satuanErrorRes = null) }

    fun onSatuanChange(value: String) = onSatuanCustomChange(value)

    fun onHargaBeliChange(value: String) = updateForm { it.copy(hargaBeli = value.filter { c -> c.isDigit() }) }
    fun onStokMinimumChange(value: String) = updateForm { it.copy(stokMinimum = value.filter { c -> c.isDigit() }) }
    fun onJumlahStokChange(value: String) = updateForm { it.copy(jumlahStok = value.filter { c -> c.isDigit() }) }

    fun save(onSuccess: () -> Unit) {
        val form = _uiState.value.form
        if (_uiState.value.isSaving) return

        val namaError = if (form.nama.isBlank()) R.string.err_field_required else null
        val kategoriError = if (form.isCustomKategori && form.kategori.isBlank()) R.string.err_field_required else null
        val satuanError = if (form.isCustomSatuan && form.satuan.isBlank()) R.string.err_field_required else null

        if (namaError != null || kategoriError != null || satuanError != null) {
            updateForm {
                it.copy(
                    namaErrorRes = namaError,
                    kategoriErrorRes = kategoriError,
                    satuanErrorRes = satuanError
                )
            }
            return
        }

        val request = ItemRequest(
            namaBarang = form.nama.trim(),
            kategori = form.kategori.trim().ifBlank { null },
            satuan = form.satuan.trim().ifBlank { null },
            hargaBeli = form.hargaBeli.toDoubleOrNull(),
            stokMinimum = form.stokMinimum.toIntOrNull(),
            // Stok awal hanya dikirim saat menambah barang baru
            jumlahStok = if (form.id == null) form.jumlahStok.toIntOrNull() else null
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }

            val result = if (form.id == null) repository.create(request) else repository.update(form.id, request)
            when (result) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isSaving = false, successMessageRes = R.string.inv_saved) }
                    onSuccess()
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isSaving = false, errorMessage = result.message)
                }
            }
        }
    }

    // ---------- Detail dan riwayat stok ----------

    fun loadDetail(id: Int) {
        viewModelScope.launch {
            _uiState.update { state ->
                // Buang data barang lain agar tidak sempat tampil
                if (state.detail?.idItem != id) {
                    state.copy(isLoading = true, errorMessage = null, detail = null, movements = emptyList())
                } else {
                    state.copy(isLoading = true, errorMessage = null)
                }
            }

            when (val result = repository.movements(id)) {
                is Resource.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        detail = result.data.barang,
                        movements = result.data.riwayat
                    )
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    // onDone(true) = dinonaktifkan karena punya riwayat, onDone(false) = dihapus permanen
    fun delete(id: Int, onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = repository.delete(id)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    onDone(result.data.dinonaktifkan)
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    // ---------- Stok masuk dan keluar ----------

    // Mengosongkan dialog dengan preset default; harga awal pembelian diambil dari harga beli barang
    fun resetStockForm(mode: StockMode = StockMode.IN) {
        val price = _uiState.value.detail?.hargaBeli
        val defaultReason = AppText.get(
            if (mode == StockMode.IN) R.string.stock_in_reason_restock else R.string.stock_out_reason_operational
        )
        _uiState.update {
            it.copy(
                stockForm = StockForm(
                    catatan = defaultReason,
                    isCustomCatatan = false,
                    metode = AppText.get(R.string.pay_method_cash),
                    hargaSatuan = price?.takeIf { value -> value > 0.0 }
                        ?.let { value -> BigDecimal.valueOf(value).stripTrailingZeros().toPlainString() }
                        .orEmpty()
                )
            )
        }
    }

    fun onStockJumlahChange(value: String) =
        updateStock { it.copy(jumlah = value.filter { c -> c.isDigit() }, jumlahErrorRes = null) }

    fun onStockTanggalChange(value: String) = updateStock { it.copy(tanggal = value) }

    fun onStockReasonPresetSelected(value: String) =
        updateStock { it.copy(catatan = value, isCustomCatatan = false, catatanErrorRes = null) }

    fun onStockReasonOtherSelected() =
        updateStock {
            it.copy(
                catatan = if (it.isCustomCatatan) it.catatan else "",
                isCustomCatatan = true,
                catatanErrorRes = null
            )
        }

    fun onStockCatatanChange(value: String) =
        updateStock { it.copy(catatan = value, isCustomCatatan = true, catatanErrorRes = null) }

    fun onStockPurchaseChange(value: Boolean) = updateStock {
        it.copy(
            dariPembelian = value,
            hargaErrorRes = null,
            metode = it.metode.ifBlank { AppText.get(R.string.pay_method_cash) }
        )
    }

    fun onStockHargaChange(value: String) =
        updateStock { it.copy(hargaSatuan = value.filter { c -> c.isDigit() }, hargaErrorRes = null) }

    fun onStockMetodeChange(value: String) = updateStock { it.copy(metode = value) }

    fun submitStock(mode: StockMode, itemId: Int, onSuccess: () -> Unit) {
        val form = _uiState.value.stockForm
        if (_uiState.value.isSaving) return

        val quantity = form.jumlah.toIntOrNull()
        val jumlahError = if (quantity == null || quantity <= 0) R.string.err_amount_invalid else null
        val catatanError = if (form.isCustomCatatan && form.catatan.isBlank()) R.string.err_field_required else null

        val buyPrice = form.hargaSatuan.toDoubleOrNull()
        val needsPrice = mode == StockMode.IN && form.dariPembelian
        val hargaError = if (needsPrice && (buyPrice == null || buyPrice <= 0.0)) R.string.stock_error_price else null

        if (jumlahError != null || catatanError != null || hargaError != null) {
            updateStock {
                it.copy(
                    jumlahErrorRes = jumlahError,
                    catatanErrorRes = catatanError,
                    hargaErrorRes = hargaError
                )
            }
            return
        }

        val amount = quantity ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }

            val result = if (mode == StockMode.IN) {
                repository.stockIn(
                    itemId,
                    StockInRequest(
                        jumlah = amount,
                        tanggal = form.tanggal,
                        catatan = form.catatan.trim().ifBlank { null },
                        dariPembelian = if (form.dariPembelian) true else null,
                        hargaBeliSatuan = if (needsPrice) buyPrice else null,
                        metodePembayaran = if (needsPrice) form.metode.trim().ifBlank { null } else null
                    )
                )
            } else {
                repository.stockOut(
                    itemId,
                    StockOutRequest(
                        jumlah = amount,
                        tanggal = form.tanggal,
                        catatan = form.catatan.trim().ifBlank { null }
                    )
                )
            }

            when (result) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isSaving = false, successMessageRes = R.string.stock_saved) }
                    loadDetail(itemId)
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

    private fun updateForm(transform: (InventoryForm) -> InventoryForm) {
        _uiState.update { it.copy(form = transform(it.form)) }
    }

    private fun updateStock(transform: (StockForm) -> StockForm) {
        _uiState.update { it.copy(stockForm = transform(it.stockForm)) }
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 400L
    }
}
