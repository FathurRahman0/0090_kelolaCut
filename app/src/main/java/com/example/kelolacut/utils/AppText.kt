package com.example.kelolacut.utils

import android.content.Context
import androidx.annotation.StringRes

// Mengambil teks dari strings.xml di luar layar Compose (repository, safeApiCall).
// Diisi sekali di KelolaCutApp.
object AppText {
    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun get(@StringRes id: Int, vararg args: Any): String = appContext.getString(id, *args)
}
