package com.example.kelolacut

import android.app.Application
import com.example.kelolacut.di.AppContainer
import com.example.kelolacut.utils.AppText

class KelolaCutApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        AppText.init(this)
        container = AppContainer(this)
    }
}
