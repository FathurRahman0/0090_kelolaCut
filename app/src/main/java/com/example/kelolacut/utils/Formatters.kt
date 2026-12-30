package com.example.kelolacut.utils

import com.example.kelolacut.R
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

object CurrencyFormatter {
    private val localeId = Locale("id", "ID")

    fun rupiah(amount: Long): String {
        val formatter = NumberFormat.getNumberInstance(localeId).apply {
            maximumFractionDigits = 0
        }
        val formatted = formatter.format(abs(amount))
        return if (amount < 0) "-Rp $formatted" else "Rp $formatted"
    }

    fun rupiah(amount: Double): String {
        return rupiah(amount.toLong())
    }
}

object DateFormatter {
    private val localeId = Locale("id", "ID")

    fun toApiDate(dateString: String): String? {
        if (dateString.isBlank()) return null
        val formats = listOf("yyyy-MM-dd", "dd/MM/yyyy", "dd-MM-yyyy")
        for (pattern in formats) {
            try {
                val inputFormat = SimpleDateFormat(pattern, Locale.getDefault())
                val date = inputFormat.parse(dateString.trim())
                if (date != null) {
                    val outputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    return outputFormat.format(date)
                }
            } catch (_: Exception) {
            }
        }
        return dateString.trim().ifBlank { null }
    }

    fun toDisplayShort(dateString: String): String {
        if (dateString.isBlank()) return "-"
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val outputFormat = SimpleDateFormat("dd MMM yyyy", localeId)
            val date = inputFormat.parse(dateString)
            if (date != null) outputFormat.format(date) else dateString
        } catch (_: Exception) {
            dateString
        }
    }

    fun toDisplayLong(dateString: String): String {
        if (dateString.isBlank()) return "-"
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val outputFormat = SimpleDateFormat("dd MMMM yyyy", localeId)
            val date = inputFormat.parse(dateString)
            if (date != null) outputFormat.format(date) else dateString
        } catch (_: Exception) {
            dateString
        }
    }

    fun workDuration(joinDateString: String): String {
        if (joinDateString.isBlank()) return "-"
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val joinDate = inputFormat.parse(joinDateString) ?: return "-"
            val now = Calendar.getInstance()
            val start = Calendar.getInstance().apply { time = joinDate }

            var years = now.get(Calendar.YEAR) - start.get(Calendar.YEAR)
            var months = now.get(Calendar.MONTH) - start.get(Calendar.MONTH)

            if (months < 0) {
                years--
                months += 12
            }

            when {
                years > 0 && months > 0 -> AppText.get(R.string.duration_years_months, years, months)
                years > 0 -> AppText.get(R.string.duration_years, years)
                months > 0 -> AppText.get(R.string.duration_months, months)
                else -> AppText.get(R.string.duration_less_than_month)
            }
        } catch (_: Exception) {
            "-"
        }
    }
}
