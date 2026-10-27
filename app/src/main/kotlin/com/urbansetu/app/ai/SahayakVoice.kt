package com.urbansetu.app.ai

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import android.util.Log
import java.util.Locale

/**
 * SahayakVoice — Unified AI Assistant Voice Engine for UrbanSetu.
 * Ensures an identical, calibrated, natural, high-quality voice across:
 * 1. Bike Hands-Free Traffic Mobility Screen
 * 2. Citizen AI Sahayak Chat Assistant
 * 3. Grievance & Scheme Audio Readers
 */
class SahayakVoice private constructor(private val context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isReady = false
    private var pendingSpeech: String? = null

    init {
        tts = TextToSpeech(context.applicationContext, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isReady = true
            calibrateVoice(Locale.forLanguageTag("en-IN"))
            pendingSpeech?.let {
                speak(it)
                pendingSpeech = null
            }
        } else {
            Log.e("SahayakVoice", "TextToSpeech initialization failed with code: $status")
        }
    }

    /**
     * Calibrate the TTS engine for warm, natural, human pacing.
     */
    fun setLanguage(targetLocale: Locale) {
        calibrateVoice(targetLocale)
    }

    private fun calibrateVoice(targetLocale: Locale) {
        val engine = tts ?: return

        try {
            // 1. Set Indian English Locale as primary
            val result = engine.setLanguage(targetLocale)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.language = Locale.ENGLISH
            }

            // 2. Select the highest quality natural/neural voice available on device
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                val voices: Set<Voice>? = engine.voices
                if (!voices.isNullOrEmpty()) {
                    val preferredVoice = voices.firstOrNull { voice ->
                        val name = voice.name.lowercase()
                        val locale = voice.locale
                        (locale.language == "en" && locale.country.equals("IN", ignoreCase = true)) &&
                                (name.contains("network") || name.contains("neural") || name.contains("local") || !voice.isNetworkConnectionRequired)
                    } ?: voices.firstOrNull { voice ->
                        val locale = voice.locale
                        locale.language == "en" && locale.country.equals("IN", ignoreCase = true)
                    } ?: voices.firstOrNull { voice ->
                        voice.locale.language == "en" && !voice.name.lowercase().contains("compact")
                    }

                    if (preferredVoice != null) {
                        engine.voice = preferredVoice
                        Log.d("SahayakVoice", "Selected voice: ${preferredVoice.name}")
                    }
                }
            }

            // 3. Cadence tuning: 0.92f gives human assistant pacing without robotic rush
            engine.setSpeechRate(0.92f)
            // 4. Natural pitch: 1.0f preserves normal speaking register
            engine.setPitch(1.0f)

        } catch (e: Exception) {
            Log.w("SahayakVoice", "Voice calibration exception", e)
        }
    }

    /**
     * Speak using the unified Sahayak voice.
     * Automatically adjusts language if text is in an Indian vernacular script.
     */
    fun speak(text: String, playChime: Boolean = false, onComplete: (() -> Unit)? = null) {
        val clean = cleanTextForSpeech(text)
        if (clean.isBlank()) return

        if (!isReady) {
            pendingSpeech = clean
            return
        }

        // Optional pleasant automotive chime before audio alerts
        if (playChime) {
            try {
                val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75)
                tone.startTone(ToneGenerator.TONE_PROP_BEEP, 120)
            } catch (_: Exception) {}
        }

        // Detect vernacular script if present
        val detectedLocale = when {
            clean.any { it in '\u0C80'..'\u0CFF' } -> Locale.forLanguageTag("kn-IN") // Kannada
            clean.any { it in '\u0900'..'\u097F' } -> Locale.forLanguageTag("hi-IN") // Hindi
            clean.any { it in '\u0B80'..'\u0BFF' } -> Locale.forLanguageTag("ta-IN") // Tamil
            clean.any { it in '\u0C00'..'\u0C7F' } -> Locale.forLanguageTag("te-IN") // Telugu
            clean.any { it in '\u0D00'..'\u0D7F' } -> Locale.forLanguageTag("ml-IN") // Malayalam
            else -> Locale.forLanguageTag("en-IN") // Default: Indian English
        }

        calibrateVoice(detectedLocale)

        val params = android.os.Bundle()
        params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        tts?.speak(clean, TextToSpeech.QUEUE_FLUSH, params, "SahayakVoice_${System.currentTimeMillis()}")
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
    }

    companion object {
        @Volatile
        private var instance: SahayakVoice? = null

        fun getInstance(context: Context): SahayakVoice {
            return instance ?: synchronized(this) {
                instance ?: SahayakVoice(context).also { instance = it }
            }
        }

        fun cleanTextForSpeech(raw: String): String {
            return raw
                .replace(Regex("[*#_~`>]"), " ")
                .replace(Regex("\\[([^\\]]+)\\]\\([^)]+\\)"), "$1")
                .replace(Regex("https?://\\S+"), "")
                .replace(Regex("^\\s*[•\\-+*]\\s*", RegexOption.MULTILINE), "")
                .replace(Regex("[\\uD800-\\uDBFF][\\uDC00-\\uDFFF]"), "") // Emojis
                .replace(Regex("\\s+"), " ")
                .trim()
        }
    }
}
