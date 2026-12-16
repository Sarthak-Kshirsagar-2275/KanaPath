package com.kanapath.app

import android.app.Application
import com.kanapath.app.di.AppContainer

class KanaPathApplication : Application() {
    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
    }
}
