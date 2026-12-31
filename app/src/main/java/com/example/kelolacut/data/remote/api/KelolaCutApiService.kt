package com.example.kelolacut.data.remote.api

import com.example.kelolacut.data.remote.dto.request.BarberRequest
import com.example.kelolacut.data.remote.dto.request.ChangeSalaryRequest
import com.example.kelolacut.data.remote.dto.request.CreateSalaryPaymentRequest
import com.example.kelolacut.data.remote.dto.request.ExpenseRequest
import com.example.kelolacut.data.remote.dto.request.IncomeRequest
import com.example.kelolacut.data.remote.dto.request.ItemRequest
import com.example.kelolacut.data.remote.dto.request.LoginRequest
import com.example.kelolacut.data.remote.dto.request.RefreshRequest
import com.example.kelolacut.data.remote.dto.request.RegisterRequest
import com.example.kelolacut.data.remote.dto.request.StatusRequest
import com.example.kelolacut.data.remote.dto.request.StockInRequest
import com.example.kelolacut.data.remote.dto.request.StockOutRequest
import com.example.kelolacut.data.remote.dto.response.ApiResponse
import com.example.kelolacut.data.remote.dto.response.BarberDto
import com.example.kelolacut.data.remote.dto.response.DashboardResponse
import com.example.kelolacut.data.remote.dto.response.ExpenseDto
import com.example.kelolacut.data.remote.dto.response.ExpenseList
import com.example.kelolacut.data.remote.dto.response.IncomeDto
import com.example.kelolacut.data.remote.dto.response.IncomeList
import com.example.kelolacut.data.remote.dto.response.ItemDto
import com.example.kelolacut.data.remote.dto.response.LoginData
import com.example.kelolacut.data.remote.dto.response.MovementsResponse
import com.example.kelolacut.data.remote.dto.response.RemoveBarberResult
import com.example.kelolacut.data.remote.dto.response.RemoveExpenseResult
import com.example.kelolacut.data.remote.dto.response.RemoveIncomeResult
import com.example.kelolacut.data.remote.dto.response.RemoveItemResult
import com.example.kelolacut.data.remote.dto.response.ReportResponse
import com.example.kelolacut.data.remote.dto.response.SalaryHistoryDto
import com.example.kelolacut.data.remote.dto.response.SalaryHistoryResponse
import com.example.kelolacut.data.remote.dto.response.SalaryOverviewResponse
import com.example.kelolacut.data.remote.dto.response.SalaryPaymentDto
import com.example.kelolacut.data.remote.dto.response.SalaryPaymentList
import com.example.kelolacut.data.remote.dto.response.StockResult
import com.example.kelolacut.data.remote.dto.response.TokenData
import com.example.kelolacut.data.remote.dto.response.UserDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface KelolaCutApiService {

    // === AUTH ===
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<ApiResponse<UserDto>>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<ApiResponse<LoginData>>

    @POST("auth/refresh")
    suspend fun refreshToken(@Body body: RefreshRequest): Response<ApiResponse<TokenData>>

    @GET("auth/me")
    suspend fun getCurrentUser(): Response<ApiResponse<UserDto>>

    // === DASHBOARD ===
    @GET("dashboard")
    suspend fun getDashboardSummary(
        @Query("start") start: String? = null,
        @Query("end") end: String? = null,
        @Query("preset") preset: String? = null
    ): Response<ApiResponse<DashboardResponse>>

    // === BARBER ===
    @GET("barbers")
    suspend fun getBarbers(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<BarberDto>>>

    @GET("barbers/{id}")
    suspend fun getBarberById(@Path("id") id: Int): Response<ApiResponse<BarberDto>>

    @POST("barbers")
    suspend fun createBarber(@Body body: BarberRequest): Response<ApiResponse<BarberDto>>

    @PUT("barbers/{id}")
    suspend fun updateBarber(
        @Path("id") id: Int,
        @Body body: BarberRequest
    ): Response<ApiResponse<BarberDto>>

    @PATCH("barbers/{id}/status")
    suspend fun updateBarberStatus(
        @Path("id") id: Int,
        @Body body: StatusRequest
    ): Response<ApiResponse<BarberDto>>

    @DELETE("barbers/{id}")
    suspend fun deleteBarber(@Path("id") id: Int): Response<ApiResponse<RemoveBarberResult>>

    @PUT("barbers/{id}/salary")
    suspend fun changeBarberSalary(
        @Path("id") id: Int,
        @Body body: ChangeSalaryRequest
    ): Response<ApiResponse<SalaryHistoryDto>>

    @GET("barbers/{id}/salary-history")
    suspend fun getBarberSalaryHistory(@Path("id") id: Int): Response<ApiResponse<SalaryHistoryResponse>>

    // === INVENTORY ===
    @GET("inventory")
    suspend fun getInventoryItems(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null,
        @Query("stokRendah") stokRendah: String? = null
    ): Response<ApiResponse<List<ItemDto>>>

    @GET("inventory/stok-rendah")
    suspend fun getLowStockItems(): Response<ApiResponse<List<ItemDto>>>

    @GET("inventory/{id}")
    suspend fun getInventoryItemById(@Path("id") id: Int): Response<ApiResponse<ItemDto>>

    @POST("inventory")
    suspend fun createInventoryItem(@Body request: ItemRequest): Response<ApiResponse<ItemDto>>

    @PUT("inventory/{id}")
    suspend fun updateInventoryItem(
        @Path("id") id: Int,
        @Body request: ItemRequest
    ): Response<ApiResponse<ItemDto>>

    @DELETE("inventory/{id}")
    suspend fun deleteInventoryItem(@Path("id") id: Int): Response<ApiResponse<RemoveItemResult>>

    @POST("inventory/{id}/stok-masuk")
    suspend fun recordStockIn(
        @Path("id") id: Int,
        @Body request: StockInRequest
    ): Response<ApiResponse<StockResult>>

    @POST("inventory/{id}/stok-keluar")
    suspend fun recordStockOut(
        @Path("id") id: Int,
        @Body request: StockOutRequest
    ): Response<ApiResponse<StockResult>>

    @GET("inventory/{id}/riwayat")
    suspend fun getInventoryMovements(@Path("id") id: Int): Response<ApiResponse<MovementsResponse>>

    // === INCOME ===
    @GET("incomes")
    suspend fun getIncomes(
        @Query("search") search: String? = null,
        @Query("sumber") sumber: String? = null,
        @Query("start") start: String? = null,
        @Query("end") end: String? = null
    ): Response<ApiResponse<IncomeList>>

    @GET("incomes/{id}")
    suspend fun getIncomeById(@Path("id") id: Int): Response<ApiResponse<IncomeDto>>

    @POST("incomes")
    suspend fun createIncome(@Body body: IncomeRequest): Response<ApiResponse<IncomeDto>>

    @PUT("incomes/{id}")
    suspend fun updateIncome(
        @Path("id") id: Int,
        @Body body: IncomeRequest
    ): Response<ApiResponse<IncomeDto>>

    @DELETE("incomes/{id}")
    suspend fun deleteIncome(@Path("id") id: Int): Response<ApiResponse<RemoveIncomeResult>>

    // === EXPENSE ===
    @GET("expenses/categories")
    suspend fun getExpenseCategories(): Response<ApiResponse<List<String>>>

    @GET("expenses")
    suspend fun getExpenses(
        @Query("search") search: String? = null,
        @Query("kategori") kategori: String? = null,
        @Query("start") start: String? = null,
        @Query("end") end: String? = null
    ): Response<ApiResponse<ExpenseList>>

    @GET("expenses/{id}")
    suspend fun getExpenseById(@Path("id") id: Int): Response<ApiResponse<ExpenseDto>>

    @POST("expenses")
    suspend fun createExpense(@Body body: ExpenseRequest): Response<ApiResponse<ExpenseDto>>

    @PUT("expenses/{id}")
    suspend fun updateExpense(
        @Path("id") id: Int,
        @Body body: ExpenseRequest
    ): Response<ApiResponse<ExpenseDto>>

    @DELETE("expenses/{id}")
    suspend fun deleteExpense(@Path("id") id: Int): Response<ApiResponse<RemoveExpenseResult>>

    // === SALARY PAYMENT ===
    @GET("salary-payments/overview")
    suspend fun getSalaryOverview(@Query("periode") periode: String): Response<ApiResponse<SalaryOverviewResponse>>

    @POST("salary-payments")
    suspend fun createSalaryPayment(@Body body: CreateSalaryPaymentRequest): Response<ApiResponse<SalaryPaymentDto>>

    @GET("salary-payments")
    suspend fun getSalaryPayments(
        @Query("periode") periode: String? = null,
        @Query("barberId") barberId: Int? = null,
        @Query("search") search: String? = null
    ): Response<ApiResponse<SalaryPaymentList>>

    // === REPORT ===
    @GET("reports")
    suspend fun getReport(
        @Query("start") start: String? = null,
        @Query("end") end: String? = null,
        @Query("preset") preset: String? = null
    ): Response<ApiResponse<ReportResponse>>
}
