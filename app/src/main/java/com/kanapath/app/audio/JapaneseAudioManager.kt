package com.kanapath.app.audio

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.provider.Settings
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

enum class TtsAvailability {
    INITIALIZING,
    READY,
    VOICE_PACK_MISSING,
    UNAVAILABLE
}

/**
 * Native offline Japanese TextToSpeech + sound effects manager.
 * Speaks Japanese text offline with Locale.JAPANESE and exposes voice-pack availability
 * so the UI can guide the user to Android Settings if the Japanese voice pack is missing.
 */
class JapaneseAudioManager(context: Context) {

    private val appContext = context.applicationContext
    var soundEnabled: Boolean = true

    private val _ttsAvailability = MutableStateFlow(TtsAvailability.INITIALIZING)
    val ttsAvailability: StateFlow<TtsAvailability> = _ttsAvailability.asStateFlow()

    private val toneGenerator: ToneGenerator? = runCatching {
        ToneGenerator(AudioManager.STREAM_MUSIC, 65)
    }.getOrNull()

    private var tts: TextToSpeech? = null

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts
                if (engine != null) {
                    val result = engine.setLanguage(Locale.JAPANESE)
                    _ttsAvailability.value = when (result) {
                        TextToSpeech.LANG_MISSING_DATA -> TtsAvailability.VOICE_PACK_MISSING
                        TextToSpeech.LANG_NOT_SUPPORTED -> TtsAvailability.VOICE_PACK_MISSING
                        else -> TtsAvailability.READY
                    }
                } else {
                    _ttsAvailability.value = TtsAvailability.UNAVAILABLE
                }
            } else {
                _ttsAvailability.value = TtsAvailability.UNAVAILABLE
            }
        }
    }

    fun speakJapanese(text: String, slow: Boolean = false) {
        if (!soundEnabled || text.isBlank()) return
        val engine = tts ?: return
        if (_ttsAvailability.value != TtsAvailability.READY) {
            // Re-check in case user just downloaded the Japanese voice pack
            val check = engine.setLanguage(Locale.JAPANESE)
            if (check == TextToSpeech.LANG_MISSING_DATA || check == TextToSpeech.LANG_NOT_SUPPORTED) {
                _ttsAvailability.value = TtsAvailability.VOICE_PACK_MISSING
                return
            } else {
                _ttsAvailability.value = TtsAvailability.READY
            }
        }
        engine.setSpeechRate(if (slow) 0.65f else 0.92f)
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "kanapath_${text.hashCode()}")
    }

    fun refreshVoiceAvailability() {
        val engine = tts ?: return
        val result = engine.setLanguage(Locale.JAPANESE)
        _ttsAvailability.value = when (result) {
            TextToSpeech.LANG_MISSING_DATA, TextToSpeech.LANG_NOT_SUPPORTED -> TtsAvailability.VOICE_PACK_MISSING
            else -> TtsAvailability.READY
        }
    }

    fun openVoicePackSettings(context: Context) {
        val installIntent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val ttsSettingsIntent = Intent("com.android.settings.TTS_SETTINGS").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val generalSettingsIntent = Intent(Settings.ACTION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(installIntent)
        }.onFailure {
            runCatching { context.startActivity(ttsSettingsIntent) }
                .onFailure { runCatching { context.startActivity(generalSettingsIntent) } }
        }
    }

    fun playTap() {
        if (!soundEnabled) return
        runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 32) }
    }

    fun playCorrect() {
        if (!soundEnabled) return
        runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 175) }
    }

    fun playWrong() {
        if (!soundEnabled) return
        runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_NACK, 210) }
    }

    fun playComplete() {
        if (!soundEnabled) return
        runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP2, 260) }
    }

    fun release() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        toneGenerator?.release()
    }
}
