package com.example.kelolacut.data.remote

import com.example.kelolacut.R
import com.example.kelolacut.data.remote.dto.response.ApiResponse
import com.example.kelolacut.data.remote.dto.response.ErrorBody
import com.example.kelolacut.utils.AppText
import com.example.kelolacut.utils.Resource
import com.google.gson.Gson
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import retrofit2.Response

// Membungkus pemanggilan API supaya hasilnya selalu Resource (tidak pernah melempar error ke ViewModel)
suspend fun <T> safeApiCall(call: suspend () -> Response<ApiResponse<T>>): Resource<T> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            val data = body?.data
            if (data != null) {
                Resource.Success(data, body?.message)
            } else {
                Resource.Error(AppText.get(R.string.error_empty_response), response.code())
            }
        } else {
            Resource.Error(parseErrorMessage(response), response.code())
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        Resource.Error(AppText.get(R.string.error_network))
    } catch (e: Exception) {
        val reason = e.message ?: AppText.get(R.string.error_unknown_reason)
        Resource.Error(AppText.get(R.string.error_unknown, reason))
    }
}

private const val SERVER_ERROR_FIRST = 500
private const val SERVER_ERROR_LAST = 599

private fun parseErrorMessage(response: Response<*>): String {
    val raw = try {
        response.errorBody()?.string()
    } catch (e: Exception) {
        null
    }
    val parsed = try {
        Gson().fromJson(raw, ErrorBody::class.java)?.message
    } catch (e: Exception) {
        null
    }
    // Pesan dari server dipakai apa adanya; jika tidak ada, pakai teks bawaan sesuai kode
    return parsed ?: when (val code = response.code()) {
        401 -> AppText.get(R.string.error_401)
        403 -> AppText.get(R.string.error_403)
        404 -> AppText.get(R.string.error_404)
        409 -> AppText.get(R.string.error_409)
        in SERVER_ERROR_FIRST..SERVER_ERROR_LAST -> AppText.get(R.string.error_5xx)
        else -> AppText.get(R.string.error_other_code, code)
    }
}
