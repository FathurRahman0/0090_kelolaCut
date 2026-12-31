
package com.example.kelolacut.di

import android.content.Context
import com.example.kelolacut.data.local.preferences.TokenManager
import com.example.kelolacut.data.remote.ApiConfig
import com.example.kelolacut.data.remote.api.KelolaCutApiService
import com.example.kelolacut.data.remote.interceptor.AuthInterceptor
import com.example.kelolacut.data.remote.interceptor.TokenAuthenticator
import com.example.kelolacut.data.repository.AuthRepository
import com.example.kelolacut.data.repository.BarberRepositoryImpl
import com.example.kelolacut.data.repository.DashboardRepository
import com.example.kelolacut.data.repository.ExpenseRepository
import com.example.kelolacut.data.repository.IncomeRepository
import com.example.kelolacut.data.repository.InventoryRepository
import com.example.kelolacut.data.repository.ReportRepository
import com.example.kelolacut.data.repository.SalaryPaymentRepository
import com.example.kelolacut.domain.repository.BarberRepository
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Tempat membuat dan menyimpan semua objek bersama.
class AppContainer(context: Context) {

    val tokenManager = TokenManager(context.applicationContext)

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(tokenManager))
        .authenticator(
            TokenAuthenticator(tokenManager, ApiConfig.BASE_URL)
        )
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
        )
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(ApiConfig.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    // API
    private val apiService: KelolaCutApiService =
        retrofit.create(KelolaCutApiService::class.java)

    // Repository
    val authRepository = AuthRepository(apiService, tokenManager)

    val barberRepository: BarberRepository =
        BarberRepositoryImpl(apiService)

    val inventoryRepository =
        InventoryRepository(apiService)

    val incomeRepository =
        IncomeRepository(apiService)

    val expenseRepository =
        ExpenseRepository(apiService)

    val salaryPaymentRepository =
        SalaryPaymentRepository(apiService)

    val dashboardRepository =
        DashboardRepository(apiService)

    val reportRepository =
        ReportRepository(apiService)
}
