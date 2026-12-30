package com.example.kelolacut.utils

import java.time.LocalDate
import java.time.Year
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

// Pilihan periode bulanan (untuk Pembayaran Gaji). value = "YYYY-MM"
data class PeriodChoice(val value: String, val label: String)

// Pilihan periode Dashboard (diproses server lewat preset atau rentang tanggal)
sealed class DashboardPeriod {
    abstract val start: String?
    abstract val end: String?
    abstract val preset: String?

    data object ThisMonth : DashboardPeriod() {
        override val start: String? = null
        override val end: String? = null
        override val preset: String? = PeriodHelper.PRESET_THIS_MONTH
    }

    data object ThisYear : DashboardPeriod() {
        override val start: String? = null
        override val end: String? = null
        override val preset: String? = PeriodHelper.PRESET_THIS_YEAR
    }

    // periode berformat YYYY-MM
    data class Month(val periode: String) : DashboardPeriod() {
        override val start: String? = "$periode-01"
        override val end: String? = YearMonth.parse(periode).atEndOfMonth().toString()
        override val preset: String? = null
    }
}

// Pilihan filter periode pada daftar (rentang tanggal dihitung di aplikasi)
sealed class FilterPeriod {
    abstract val start: String?
    abstract val end: String?

    data object All : FilterPeriod() {
        override val start: String? = null
        override val end: String? = null
    }

    data object ThisMonth : FilterPeriod() {
        override val start: String? get() = YearMonth.now().atDay(1).toString()
        override val end: String? get() = YearMonth.now().atEndOfMonth().toString()
    }

    data object ThisYear : FilterPeriod() {
        override val start: String? get() = Year.now().atDay(1).toString()
        override val end: String? get() = Year.now().let { it.atDay(it.length()) }.toString()
    }

    // periode berformat YYYY-MM
    data class Month(val periode: String) : FilterPeriod() {
        override val start: String? = "$periode-01"
        override val end: String? = YearMonth.parse(periode).atEndOfMonth().toString()
    }

    // rentang tanggal khusus YYYY-MM-DD (FR-60)
    data class Custom(
        override val start: String,
        override val end: String
    ) : FilterPeriod()
}

object PeriodHelper {

    // Nilai preset yang dikenali API
    const val PRESET_THIS_MONTH = "bulan_ini"
    const val PRESET_THIS_YEAR = "tahun_ini"

    // Jumlah bulan yang ditawarkan pada pilihan periode
    const val PERIOD_MONTH_COUNT = 12

    private val localeId = Locale("id", "ID")

    fun todayApi(): String = LocalDate.now().toString()

    fun currentPeriode(): String = YearMonth.now().toString()

    // "2026-12" -> "Desember 2026" (nama bulan dari sistem, bukan ditulis tetap)
    fun label(periode: String): String {
        val ym = try {
            YearMonth.parse(periode)
        } catch (e: Exception) {
            return periode
        }
        return "${ym.month.getDisplayName(TextStyle.FULL, localeId)} ${ym.year}"
    }

    // "2026-12-01" -> "Desember 2026"
    fun labelFromDate(date: String?): String {
        val prefix = date?.takeIf { it.length >= YEAR_MONTH_LENGTH }?.substring(0, YEAR_MONTH_LENGTH)
        return if (prefix == null) "" else label(prefix)
    }

    // Bulan ini dan bulan-bulan sebelumnya, terbaru di atas
    fun recentPeriods(count: Int = PERIOD_MONTH_COUNT): List<PeriodChoice> {
        val now = YearMonth.now()
        return List(count) { index ->
            val ym = now.minusMonths(index.toLong())
            PeriodChoice(value = ym.toString(), label = label(ym.toString()))
        }
    }

    // Bulan ini, tahun ini, lalu bulan-bulan sebelumnya
    fun dashboardOptions(): List<DashboardPeriod> {
        val now = YearMonth.now()
        val previousMonths = (1 until PERIOD_MONTH_COUNT).map {
            DashboardPeriod.Month(now.minusMonths(it.toLong()).toString())
        }
        return listOf(DashboardPeriod.ThisMonth, DashboardPeriod.ThisYear) + previousMonths
    }

    // Semua periode, bulan ini, tahun ini, lalu bulan-bulan sebelumnya
    fun filterOptions(): List<FilterPeriod> {
        val now = YearMonth.now()
        val previousMonths = (1 until PERIOD_MONTH_COUNT).map {
            FilterPeriod.Month(now.minusMonths(it.toLong()).toString())
        }
        return listOf(FilterPeriod.All, FilterPeriod.ThisMonth, FilterPeriod.ThisYear) + previousMonths
    }

    private const val YEAR_MONTH_LENGTH = 7   // panjang "YYYY-MM"
}
