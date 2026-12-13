package com.example.mobile_dev_project.ui.tts

import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.tts.LanguageAvailability
import com.example.mobile_dev_project.data.tts.SpeechLanguage
import com.example.mobile_dev_project.data.tts.SpokenTextRange


enum class SpeechStatus(val label: Int) {
    Initializing(R.string.status_initializing),
    Ready(R.string.status_ready),
    Queued(R.string.status_queued),
    Speaking(R.string.status_speaking),
    Stopped(R.string.status_stopped),
    Completed(R.string.status_completed),
    Error(R.string.status_error),
}

data class SpeechPlayback(val text: String, val range: SpokenTextRange? = null)

data class TtsUiState(
    val text: String,
    val maxInputLength: Int,
    val languageAvailability: LanguageAvailability? = null,
    val defaultEngine: String? = null,
    val connectedEngine: String? = null,
    val voiceName: String? = null,
    val engineReady: Boolean = false,
    val rate: Float = 1f,
    val pitch: Float = 1f,
    val status: SpeechStatus = SpeechStatus.Initializing,
    val error: Int? = null,
    val playback: SpeechPlayback? = null,
    val speechAttempted: Boolean = false,
) {
    val textError: Int?
        get() = when {
            text.isBlank() -> R.string.error_empty_text
            text.trim().length > maxInputLength -> R.string.error_text_too_long
            else -> null
        }

    val canSpeak: Boolean
        get() = engineReady && languageAvailability == LanguageAvailability.Supported && textError == null

    val canStop: Boolean
        get() = status == SpeechStatus.Queued || status == SpeechStatus.Speaking
}
