
package com.example.kelolacut.di

import android.content.Context
import com.example.kelolacut.data.local.preferences.TokenManager
import com.example.kelolacut.data.remote.ApiConfig
import com.example.kelolacut.data.remote.api.AuthApi
import com.example.kelolacut.data.remote.api.BarberApi
import com.example.kelolacut.data.remote.api.DashboardApi
import com.example.kelolacut.data.remote.api.ExpenseApi
import com.example.kelolacut.data.remote.api.IncomeApi
import com.example.kelolacut.data.remote.api.InventoryApi
import com.example.kelolacut.data.remote.api.ReportApi
import com.example.kelolacut.data.remote.api.SalaryPaymentApi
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
    private val authApi: AuthApi =
        retrofit.create(AuthApi::class.java)

    private val barberApi: BarberApi =
        retrofit.create(BarberApi::class.java)

    private val inventoryApi: InventoryApi =
        retrofit.create(InventoryApi::class.java)

    private val incomeApi: IncomeApi =
        retrofit.create(IncomeApi::class.java)

    private val expenseApi: ExpenseApi =
        retrofit.create(ExpenseApi::class.java)

    private val salaryPaymentApi: SalaryPaymentApi =
        retrofit.create(SalaryPaymentApi::class.java)

    private val dashboardApi: DashboardApi =
        retrofit.create(DashboardApi::class.java)

    private val reportApi: ReportApi =
        retrofit.create(ReportApi::class.java)

    // Repository
    val authRepository = AuthRepository(authApi, tokenManager)

    val barberRepository: BarberRepository =
        BarberRepositoryImpl(barberApi)

    val inventoryRepository =
        InventoryRepository(inventoryApi)

    val incomeRepository =
        IncomeRepository(incomeApi)

    val expenseRepository =
        ExpenseRepository(expenseApi)

    val salaryPaymentRepository =
        SalaryPaymentRepository(salaryPaymentApi)

    val dashboardRepository =
        DashboardRepository(dashboardApi)

    val reportRepository =
        ReportRepository(reportApi)
}
