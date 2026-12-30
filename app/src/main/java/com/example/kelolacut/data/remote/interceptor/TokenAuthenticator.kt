package com.example.kelolacut.data.remote.interceptor

import com.example.kelolacut.data.local.preferences.TokenManager
import com.example.kelolacut.data.remote.dto.response.ApiResponse
import com.example.kelolacut.data.remote.dto.response.TokenData
import com.example.kelolacut.data.remote.dto.request.RefreshRequest
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route

// Dipanggil OkHttp otomatis saat server menjawab 401 (Access Token kedaluwarsa).
// Menukar Refresh Token dengan token baru, lalu mengulang request yang gagal.
class TokenAuthenticator(
    private val tokenManager: TokenManager,
    private val baseUrl: String
) : Authenticator {

    // Client terpisah tanpa authenticator agar tidak berputar-putar
    private val refreshClient = OkHttpClient()
    private val gson = Gson()

    private sealed class RefreshResult {
        data class Success(val access: String, val refresh: String) : RefreshResult()
        object Rejected : RefreshResult()   // server menolak -> sesi berakhir
        object Failed : RefreshResult()     // gangguan jaringan atau server -> sesi dipertahankan
    }

    override fun authenticate(route: Route?, response: Response): Request? {
        val path = response.request.url.encodedPath
        if (path.endsWith("/auth/login") || path.endsWith("/auth/register") || path.endsWith("/auth/refresh")) {
            return null
        }
        if (responseCount(response) >= 2) return null

        return synchronized(this) { refreshAndRetry(response) }
    }

    private fun refreshAndRetry(response: Response): Request? {
        val usedToken = response.request.header("Authorization")?.removePrefix("Bearer ")
        val currentToken = runBlocking { tokenManager.getAccessToken() }

        // Token sudah diperbarui oleh request lain: cukup ulangi dengan token terbaru
        if (!currentToken.isNullOrBlank() && currentToken != usedToken) {
            return response.request.newBuilder().header("Authorization", "Bearer $currentToken").build()
        }

        val refreshToken = runBlocking { tokenManager.getRefreshToken() }
        if (refreshToken.isNullOrBlank()) {
            expireSession()
            return null
        }

        return when (val result = requestNewTokens(refreshToken)) {
            is RefreshResult.Success -> {
                runBlocking { tokenManager.saveTokens(result.access, result.refresh) }
                response.request.newBuilder().header("Authorization", "Bearer ${result.access}").build()
            }
            is RefreshResult.Rejected -> {
                expireSession()
                null
            }
            is RefreshResult.Failed -> null
        }
    }

    private fun requestNewTokens(refreshToken: String): RefreshResult {
        return try {
            val json = gson.toJson(RefreshRequest(refreshToken))
            val body = json.toRequestBody("application/json".toMediaType())
            val request = Request.Builder().url(baseUrl + "auth/refresh").post(body).build()

            refreshClient.newCall(request).execute().use { res ->
                if (res.code == 401) return@use RefreshResult.Rejected
                if (!res.isSuccessful) return@use RefreshResult.Failed

                val raw = res.body?.string() ?: return@use RefreshResult.Failed
                val type = object : TypeToken<ApiResponse<TokenData>>() {}.type
                val parsed = gson.fromJson<ApiResponse<TokenData>>(raw, type)
                val access = parsed?.data?.accessToken
                val refresh = parsed?.data?.refreshToken

                if (access.isNullOrBlank() || refresh.isNullOrBlank()) {
                    RefreshResult.Failed
                } else {
                    RefreshResult.Success(access, refresh)
                }
            }
        } catch (e: Exception) {
            RefreshResult.Failed
        }
    }

    private fun expireSession() {
        runBlocking { tokenManager.clear() }
        tokenManager.notifySessionExpired()
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
