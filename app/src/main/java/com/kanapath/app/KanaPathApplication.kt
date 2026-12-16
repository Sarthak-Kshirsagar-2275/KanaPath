package com.kanapath.app

import android.app.Application
import com.kanapath.app.data.curriculum.CurriculumJsonLoader
import com.kanapath.app.di.AppContainer
import com.kanapath.app.domain.tracing.CharacterTemplates

class KanaPathApplication : Application() {
    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        CharacterTemplates.initFromAssets(this)
        CurriculumJsonLoader.initFromAssets(this)
        appContainer = AppContainer(this)
    }
}
