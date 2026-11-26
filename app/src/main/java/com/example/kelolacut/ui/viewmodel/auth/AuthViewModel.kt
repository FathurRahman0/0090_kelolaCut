package com.example.kelolacut.ui.viewmodel.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// Batas minimal panjang password saat daftar
private const val MIN_PASSWORD_LENGTH = 6

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null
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
    val confirmPasswordError: String? = null
) {
    // True kalau semua field sudah terisi, dipakai untuk mengaktifkan tombol Daftar
    val isFormFilled: Boolean
        get() = name.isNotBlank() &&
                email.isNotBlank() &&
                password.isNotBlank() &&
                confirmPassword.isNotBlank()
}

class AuthViewModel : ViewModel() {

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
        val email = current.email.trim()

        val emailError = when {
            email.isBlank() -> "Email tidak boleh kosong"
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Format email tidak valid"
            else -> null
        }
        val passwordError = if (current.password.isBlank()) {
            "Password tidak boleh kosong"
        } else null

        _loginState.update {
            it.copy(emailError = emailError, passwordError = passwordError)
        }

        if (emailError == null && passwordError == null) {
            onSuccess()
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
        val email = current.email.trim()

        val nameError = if (current.name.isBlank()) "Nama tidak boleh kosong" else null

        val emailError = when {
            email.isBlank() -> "Email tidak boleh kosong"
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Format email tidak valid"
            else -> null
        }

        val passwordError = when {
            current.password.isBlank() -> "Password tidak boleh kosong"
            current.password.length < MIN_PASSWORD_LENGTH ->
                "Password minimal $MIN_PASSWORD_LENGTH karakter"
            else -> null
        }

        val confirmPasswordError = when {
            current.confirmPassword.isBlank() -> "Konfirmasi password tidak boleh kosong"
            current.confirmPassword != current.password -> "Konfirmasi password tidak sama"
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
            onSuccess()
        }
    }
}