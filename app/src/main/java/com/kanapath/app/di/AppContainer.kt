package com.kanapath.app.di

import android.content.Context
import com.kanapath.app.audio.JapaneseAudioManager
import com.kanapath.app.data.local.ProgressDataStore

/**
 * Lightweight manual dependency container scoped to the Application lifecycle.
 * Centralizes shared singletons so ViewModels remain decoupled and testable.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val progressDataStore: ProgressDataStore by lazy {
        ProgressDataStore(appContext)
    }

    val audioManager: JapaneseAudioManager by lazy {
        JapaneseAudioManager(appContext)
    }
}
