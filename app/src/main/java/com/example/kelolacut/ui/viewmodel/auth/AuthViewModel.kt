package com.example.kelolacut.ui.viewmodel.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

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

class AuthViewModel : ViewModel() {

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
}