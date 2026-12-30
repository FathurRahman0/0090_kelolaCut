package com.example.kelolacut.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "kelolacut_session")

// Menyimpan Access Token dan Refresh Token di perangkat
class TokenManager(private val context: Context) {

    private val accessKey = stringPreferencesKey("access_token")
    private val refreshKey = stringPreferencesKey("refresh_token")

    // Ada isinya jika Owner sedang login
    val accessTokenFlow: Flow<String?> = context.sessionDataStore.data.map { it[accessKey] }

    private val _sessionExpired = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    // Dipancarkan saat Refresh Token ditolak server; UI mengarahkan Owner ke halaman Login
    val sessionExpired: SharedFlow<Unit> = _sessionExpired.asSharedFlow()

    suspend fun getAccessToken(): String? = context.sessionDataStore.data.first()[accessKey]

    suspend fun getRefreshToken(): String? = context.sessionDataStore.data.first()[refreshKey]

    suspend fun hasSession(): Boolean = !getRefreshToken().isNullOrBlank()

    suspend fun saveTokens(accessToken: String, refreshToken: String) {
        context.sessionDataStore.edit {
            it[accessKey] = accessToken
            it[refreshKey] = refreshToken
        }
    }

    // Dipakai saat logout (menghapus kedua token dari perangkat)
    suspend fun clear() {
        context.sessionDataStore.edit { it.clear() }
    }

    fun notifySessionExpired() {
        _sessionExpired.tryEmit(Unit)
    }
}
