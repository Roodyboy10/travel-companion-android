package com.example.mobile_dev_project.data.tts


import java.util.Locale

// The ViewModel tests use a fake at this boundary instead of starting an Android service.
interface SpeechEngine {
    val maxInputLength: Int
    fun initialize(
        onInitialized: (EngineInfo) -> Unit,
        onProgress: (String, SpeechProgress) -> Unit,
    )
    fun selectLanguage(locale: Locale): LanguageSelection
    fun setParameters(rate: Float, pitch: Float): Boolean
    fun speak(text: String, utteranceId: String): Boolean
    fun stop(): Boolean
    fun shutdown()
}