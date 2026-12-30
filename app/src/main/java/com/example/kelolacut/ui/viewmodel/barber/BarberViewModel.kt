package com.example.kelolacut.ui.viewmodel.barber

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kelolacut.R
import com.example.kelolacut.domain.model.Barber
import com.example.kelolacut.domain.model.BarberSalaryHistory
import com.example.kelolacut.domain.repository.BarberRepository
import com.example.kelolacut.utils.AppText
import com.example.kelolacut.utils.BusinessRules
import com.example.kelolacut.utils.PeriodHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class BarberStatusFilter { ALL, ACTIVE, INACTIVE }

// Isi formulir tambah atau ubah karyawan. Tanggal berformat YYYY-MM-DD, foto berupa alamat file lokal.
data class BarberForm(
    val id: Int? = null,
    val nama: String = "",
    val telepon: String = "",
    val alamat: String = "",
    val tanggalBergabung: String = PeriodHelper.todayApi(),
    val foto: String? = null,
    val isActive: Boolean = true,
    @StringRes val namaErrorRes: Int? = null,
    @StringRes val teleponErrorRes: Int? = null
)

data class BarberUiState(
    // Daftar
    val barbers: List<Barber> = emptyList(),
    val search: String = "",
    val statusFilter: BarberStatusFilter = BarberStatusFilter.ALL,
    val isLoading: Boolean = false,
    // Detail dan riwayat gaji
    val selected: Barber? = null,
    val salaryHistory: List<BarberSalaryHistory> = emptyList(),
    val salaryInput: String = "",
    @StringRes val salaryErrorRes: Int? = null,
    // Formulir
    val form: BarberForm = BarberForm(),
    val isSaving: Boolean = false,
    // Pesan
    val errorMessage: String? = null,
    @StringRes val successMessageRes: Int? = null
) {
    // Daftar yang tampil setelah pencarian (nama atau telepon) dan filter status
    val visibleBarbers: List<Barber>
        get() = barbers.filter { barber ->
            val matchesSearch = search.isBlank() ||
                    barber.name.contains(search, ignoreCase = true) ||
                    barber.phone.contains(search)
            val matchesStatus = when (statusFilter) {
                BarberStatusFilter.ALL -> true
                BarberStatusFilter.ACTIVE -> barber.isActive
                BarberStatusFilter.INACTIVE -> !barber.isActive
            }
            matchesSearch && matchesStatus
        }
}

class BarberViewModel(
    private val barberRepository: BarberRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BarberUiState())
    val uiState: StateFlow<BarberUiState> = _uiState.asStateFlow()

    private fun startLoading() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
    }

    private fun showError(message: String?) {
        _uiState.update {
            it.copy(
                isLoading = false,
                isSaving = false,
                errorMessage = message ?: AppText.get(R.string.error_generic)
            )
        }
    }

    // ---------- Daftar ----------

    fun loadBarbers() {
        viewModelScope.launch {
            startLoading()
            barberRepository.getBarbers().fold(
                onSuccess = { list -> _uiState.update { it.copy(isLoading = false, barbers = list) } },
                onFailure = { error -> showError(error.message) }
            )
        }
    }

    fun onSearchChange(text: String) {
        _uiState.update { it.copy(search = text) }
    }

    fun onFilterChange(filter: BarberStatusFilter) {
        _uiState.update { it.copy(statusFilter = filter) }
    }

    // ---------- Detail dan riwayat gaji ----------

    fun loadDetail(id: Int) {
        viewModelScope.launch {
            _uiState.update { state ->
                // Buang data karyawan lain agar tidak sempat tampil
                if (state.selected?.id != id) {
                    state.copy(isLoading = true, errorMessage = null, selected = null, salaryHistory = emptyList())
                } else {
                    state.copy(isLoading = true, errorMessage = null)
                }
            }
            barberRepository.getBarberDetail(id).fold(
                onSuccess = { barber -> _uiState.update { it.copy(isLoading = false, selected = barber) } },
                onFailure = { error -> showError(error.message) }
            )
        }
        loadSalaryHistory(id)
    }

    fun loadSalaryHistory(id: Int) {
        viewModelScope.launch {
            barberRepository.getSalaryHistory(id).fold(
                onSuccess = { history -> _uiState.update { it.copy(salaryHistory = history) } },
                onFailure = { error -> showError(error.message) }
            )
        }
    }

    // onDone(true) = dinonaktifkan karena punya riwayat, onDone(false) = dihapus permanen
    fun deleteBarber(id: Int, onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            startLoading()
            barberRepository.deleteBarber(id).fold(
                onSuccess = { deactivated ->
                    _uiState.update { it.copy(isLoading = false, selected = null) }
                    onDone(deactivated)
                },
                onFailure = { error -> showError(error.message) }
            )
        }
    }

    // ---------- Ubah gaji (berlaku mulai tanggal 1 bulan berikutnya) ----------

    fun resetSalaryInput() {
        _uiState.update { it.copy(salaryInput = "", salaryErrorRes = null) }
    }

    fun onSalaryInputChange(value: String) {
        _uiState.update { it.copy(salaryInput = value.filter { c -> c.isDigit() }, salaryErrorRes = null) }
    }

    fun submitSalary(barberId: Int, onSuccess: () -> Unit) {
        if (_uiState.value.isSaving) return

        val amount = _uiState.value.salaryInput.toLongOrNull()
        if (amount == null || amount <= 0L) {
            _uiState.update { it.copy(salaryErrorRes = R.string.err_amount_invalid) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            barberRepository.changeSalary(barberId, amount).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSaving = false, successMessageRes = R.string.salaryhist_saved) }
                    loadDetail(barberId)
                    onSuccess()
                },
                onFailure = { error -> showError(error.message) }
            )
        }
    }

    // ---------- Formulir ----------

    // id = null untuk tambah baru, selain itu memuat data yang akan diubah
    fun startForm(id: Int?) {
        if (id == null) {
            _uiState.update { it.copy(form = BarberForm()) }
            return
        }
        viewModelScope.launch {
            startLoading()
            barberRepository.getBarberDetail(id).fold(
                onSuccess = { barber ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            form = BarberForm(
                                id = barber?.id ?: 0,
                                nama = barber?.name ?: "",
                                telepon = barber?.phone ?: "",
                                alamat = barber?.address ?: "",
                                tanggalBergabung = barber?.joinDate ?: "",
                                foto = barber?.photoUrl,
                                isActive = barber?.isActive ?: true
                            )
                        )
                    }
                },
                onFailure = { error -> showError(error.message) }
            )
        }
    }

    fun onNamaChange(value: String) = updateForm { it.copy(nama = value, namaErrorRes = null) }
    fun onTeleponChange(value: String) = updateForm { it.copy(telepon = value, teleponErrorRes = null) }
    fun onAlamatChange(value: String) = updateForm { it.copy(alamat = value) }
    fun onTanggalChange(value: String) = updateForm { it.copy(tanggalBergabung = value) }
    fun onPhotoChange(path: String?) = updateForm { it.copy(foto = path) }
    fun onStatusChange(value: Boolean) = updateForm { it.copy(isActive = value) }

    fun save(onSuccess: () -> Unit) {
        val form = _uiState.value.form
        if (_uiState.value.isSaving) return

        val namaError = if (form.nama.isBlank()) R.string.err_field_required else null
        val phone = form.telepon.trim()
        val teleponError = if (phone.isNotEmpty() && !BusinessRules.PHONE_PATTERN.matches(phone)) {
            R.string.err_phone_invalid
        } else null

        if (namaError != null || teleponError != null) {
            updateForm { it.copy(namaErrorRes = namaError, teleponErrorRes = teleponError) }
            return
        }

        // Jabatan tidak ada di database, jadi dikosongkan
        val barber = Barber(
            id = form.id ?: 0,
            name = form.nama.trim(),
            role = "",
            phone = phone,
            address = form.alamat.trim(),
            joinDate = form.tanggalBergabung,
            photoUrl = form.foto,
            isActive = form.isActive
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }

            val result = if (form.id == null) barberRepository.addBarber(barber) else barberRepository.updateBarber(barber)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isSaving = false, successMessageRes = R.string.barber_saved) }
                    onSuccess()
                },
                onFailure = { error -> showError(error.message) }
            )
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessageRes = null) }
    }

    private fun updateForm(transform: (BarberForm) -> BarberForm) {
        _uiState.update { it.copy(form = transform(it.form)) }
    }
}
