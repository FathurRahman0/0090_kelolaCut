package com.example.kelolacut.data.repository

import com.example.kelolacut.data.local.preferences.TokenManager
import com.example.kelolacut.data.remote.api.KelolaCutApiService
import com.example.kelolacut.data.remote.safeApiCall
import com.example.kelolacut.data.remote.dto.request.LoginRequest
import com.example.kelolacut.data.remote.dto.request.RegisterRequest
import com.example.kelolacut.data.remote.dto.response.UserDto
import com.example.kelolacut.utils.Resource

class AuthRepository(
    private val api: KelolaCutApiService,
    private val tokenManager: TokenManager
) {
    // Dipancarkan saat sesi berakhir (Refresh Token ditolak) -> arahkan ke Login
    val sessionExpired = tokenManager.sessionExpired

    suspend fun register(
        nama: String,
        email: String,
        password: String,
        konfirmasiPassword: String
    ): Resource<UserDto> = safeApiCall {
        api.register(RegisterRequest(nama, email, password, konfirmasiPassword))
    }

    // Jika berhasil, Access Token dan Refresh Token langsung disimpan di perangkat
    suspend fun login(email: String, password: String): Resource<UserDto> {
        return when (val result = safeApiCall { api.login(LoginRequest(email, password)) }) {
            is Resource.Success -> {
                val access = result.data.accessToken
                val refresh = result.data.refreshToken
                if (access.isNullOrBlank() || refresh.isNullOrBlank()) {
                    Resource.Error("Respons login tidak lengkap.")
                } else {
                    tokenManager.saveTokens(access, refresh)
                    Resource.Success(result.data.user ?: UserDto(), result.message)
                }
            }
            is Resource.Error -> result
        }
    }

    suspend fun me(): Resource<UserDto> = safeApiCall { api.getCurrentUser() }

    // Logout: token dihapus dari perangkat (sesuai SRS, sesi JWT tidak disimpan di server)
    suspend fun logout() {
        tokenManager.clear()
    }

    suspend fun hasSession(): Boolean = tokenManager.hasSession()
}
