package com.example.kelolacut.data.remote.api

import com.example.kelolacut.data.remote.dto.request.LoginRequest
import com.example.kelolacut.data.remote.dto.request.RefreshRequest
import com.example.kelolacut.data.remote.dto.request.RegisterRequest
import com.example.kelolacut.data.remote.dto.response.ApiResponse
import com.example.kelolacut.data.remote.dto.response.LoginData
import com.example.kelolacut.data.remote.dto.response.TokenData
import com.example.kelolacut.data.remote.dto.response.UserDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.Response

interface AuthApi {
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<ApiResponse<UserDto>>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<ApiResponse<LoginData>>

    @POST("auth/refresh")
    suspend fun refresh(@Body body: RefreshRequest): Response<ApiResponse<TokenData>>

    @GET("auth/me")
    suspend fun me(): Response<ApiResponse<UserDto>>
}
