package com.kanapath.app.audio

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.ToneGenerator
import android.provider.Settings
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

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
    private val audioScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var fallbackJob: Job? = null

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
        val engine = tts
        if (engine == null) {
            playSynthesizedMoraFallback(text, slow)
            return
        }
        if (_ttsAvailability.value != TtsAvailability.READY) {
            // Re-check in case user just downloaded the Japanese voice pack
            val check = engine.setLanguage(Locale.JAPANESE)
            if (check == TextToSpeech.LANG_MISSING_DATA || check == TextToSpeech.LANG_NOT_SUPPORTED) {
                _ttsAvailability.value = TtsAvailability.VOICE_PACK_MISSING
                playSynthesizedMoraFallback(text, slow)
                return
            } else {
                _ttsAvailability.value = TtsAvailability.READY
            }
        }
        engine.setSpeechRate(if (slow) 0.65f else 0.92f)
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "kanapath_${text.hashCode()}")
    }

    /**
     * Offline PCM mora-cadence fallback used when the device lacks a Japanese TTS voice pack.
     * Plays a gentle pentatonic pulse per mora/character so audio cues remain responsive.
     */
    private fun playSynthesizedMoraFallback(text: String, slow: Boolean) {
        fallbackJob?.cancel()
        val moraCount = text.count { !it.isWhitespace() && it !in "・、。,.!?" }.coerceIn(1, 6)
        fallbackJob = audioScope.launch {
            runCatching {
                val sampleRate = 22_050
                val noteMs = if (slow) 130 else 85
                val gapMs = if (slow) 70 else 45
                val noteSamples = sampleRate * noteMs / 1000
                val gapSamples = sampleRate * gapMs / 1000
                val totalSamples = moraCount * (noteSamples + gapSamples)
                val buffer = ShortArray(totalSamples)
                val pentatonicHz = doubleArrayOf(523.25, 587.33, 659.25, 783.99, 880.00, 1046.50)

                for (m in 0 until moraCount) {
                    val freq = pentatonicHz[(text.hashCode().ushr(m * 3) + m) % pentatonicHz.size]
                    val start = m * (noteSamples + gapSamples)
                    for (i in 0 until noteSamples) {
                        val env = sin(PI * i / noteSamples)
                        val wave = sin(2.0 * PI * freq * i / sampleRate)
                        buffer[start + i] = (wave * env * 0.25 * Short.MAX_VALUE).toInt().toShort()
                    }
                }

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(buffer, 0, buffer.size)
                track.play()
                kotlinx.coroutines.delay((totalSamples * 1000L / sampleRate) + 40L)
                track.stop()
                track.release()
            }
        }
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
        fallbackJob?.cancel()
        audioScope.cancel()
        tts?.stop()
        tts?.shutdown()
        tts = null
        toneGenerator?.release()
    }
}
