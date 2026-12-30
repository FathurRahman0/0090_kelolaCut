package com.example.kelolacut.ui.viewmodel.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kelolacut.R
import com.example.kelolacut.data.repository.AuthRepository
import com.example.kelolacut.utils.AppText
import com.example.kelolacut.utils.BusinessRules
import com.example.kelolacut.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Kode status HTTP "sudah ada" dari server (email atau akun Owner sudah terdaftar)
private const val HTTP_CONFLICT = 409

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false
) {
    // True kalau email dan password sudah terisi, dipakai untuk mengaktifkan tombol Masuk
    val isFormFilled: Boolean
        get() = email.isNotBlank() && password.isNotBlank()
}

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val isLoading: Boolean = false
) {
    // True kalau semua field sudah terisi, dipakai untuk mengaktifkan tombol Daftar
    val isFormFilled: Boolean
        get() = name.isNotBlank() &&
                email.isNotBlank() &&
                password.isNotBlank() &&
                confirmPassword.isNotBlank()
}

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    // Aturan penilaian email dipakai di Login dan Register
    private fun emailErrorOf(email: String): String? = when {
        email.isBlank() -> AppText.get(R.string.auth_err_email_empty)
        !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> AppText.get(R.string.auth_err_email_format)
        else -> null
    }

    // ---------- Login ----------

    private val _loginState = MutableStateFlow(LoginUiState())
    val loginState: StateFlow<LoginUiState> = _loginState.asStateFlow()

    fun onEmailChange(newEmail: String) {
        _loginState.update { it.copy(email = newEmail, emailError = null) }
    }

    fun onPasswordChange(newPassword: String) {
        _loginState.update { it.copy(password = newPassword, passwordError = null) }
    }

    fun onLoginClick(onSuccess: () -> Unit) {
        val current = _loginState.value

        // Cegah tombol ditekan dua kali saat masih loading
        if (current.isLoading) return

        val email = current.email.trim()
        val emailError = emailErrorOf(email)
        val passwordError = if (current.password.isBlank()) {
            AppText.get(R.string.auth_err_password_empty)
        } else null

        _loginState.update { it.copy(emailError = emailError, passwordError = passwordError) }

        if (emailError == null && passwordError == null) {
            viewModelScope.launch {
                _loginState.update { it.copy(isLoading = true) }

                when (val result = authRepository.login(email, current.password)) {
                    is Resource.Success -> {
                        _loginState.update { it.copy(isLoading = false) }
                        onSuccess()
                    }
                    is Resource.Error -> {
                        // Pesan dari server (misalnya email atau password salah) tampil di bawah kolom password
                        _loginState.update { it.copy(isLoading = false, passwordError = result.message) }
                    }
                }
            }
        }
    }

    // ---------- Register ----------

    private val _registerState = MutableStateFlow(RegisterUiState())
    val registerState: StateFlow<RegisterUiState> = _registerState.asStateFlow()

    fun onRegisterNameChange(newName: String) {
        _registerState.update { it.copy(name = newName, nameError = null) }
    }

    fun onRegisterEmailChange(newEmail: String) {
        _registerState.update { it.copy(email = newEmail, emailError = null) }
    }

    fun onRegisterPasswordChange(newPassword: String) {
        _registerState.update { it.copy(password = newPassword, passwordError = null) }
    }

    fun onRegisterConfirmPasswordChange(newConfirm: String) {
        _registerState.update { it.copy(confirmPassword = newConfirm, confirmPasswordError = null) }
    }

    fun onRegisterClick(onSuccess: () -> Unit) {
        val current = _registerState.value

        // Cegah tombol ditekan dua kali saat masih loading
        if (current.isLoading) return

        val email = current.email.trim()

        val nameError = if (current.name.isBlank()) AppText.get(R.string.auth_err_name_empty) else null
        val emailError = emailErrorOf(email)

        val passwordError = when {
            current.password.isBlank() -> AppText.get(R.string.auth_err_password_empty)
            current.password.length < BusinessRules.MIN_PASSWORD_LENGTH ->
                AppText.get(R.string.auth_err_password_min, BusinessRules.MIN_PASSWORD_LENGTH)
            else -> null
        }

        val confirmPasswordError = when {
            current.confirmPassword.isBlank() -> AppText.get(R.string.auth_err_confirm_empty)
            current.confirmPassword != current.password -> AppText.get(R.string.auth_err_confirm_mismatch)
            else -> null
        }

        _registerState.update {
            it.copy(
                nameError = nameError,
                emailError = emailError,
                passwordError = passwordError,
                confirmPasswordError = confirmPasswordError
            )
        }

        if (nameError == null && emailError == null &&
            passwordError == null && confirmPasswordError == null
        ) {
            viewModelScope.launch {
                _registerState.update { it.copy(isLoading = true) }

                val result = authRepository.register(
                    nama = current.name.trim(),
                    email = email,
                    password = current.password,
                    konfirmasiPassword = current.confirmPassword
                )

                when (result) {
                    is Resource.Success -> {
                        _registerState.update { it.copy(isLoading = false) }
                        onSuccess()
                    }
                    is Resource.Error -> {
                        // 409 = email atau akun Owner sudah ada -> tampil di kolom email.
                        // Kesalahan lain (misalnya koneksi) tampil di bawah kolom konfirmasi password.
                        _registerState.update {
                            if (result.code == HTTP_CONFLICT) {
                                it.copy(isLoading = false, emailError = result.message)
                            } else {
                                it.copy(isLoading = false, confirmPasswordError = result.message)
                            }
                        }
                    }
                }
            }
        }
    }
}
