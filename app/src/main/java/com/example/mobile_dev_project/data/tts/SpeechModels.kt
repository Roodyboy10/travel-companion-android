package com.example.mobile_dev_project.data.tts

import java.util.Locale

enum class SpeechLanguage(val locale: Locale) {
    English(Locale.ENGLISH),
    French(Locale.FRENCH),
}

enum class LanguageAvailability {
    Supported,
    MissingData,
    Unsupported,
}

// The engine reports an inclusive start and an exclusive end in the submitted text.
data class SpokenTextRange(val start: Int, val endExclusive: Int)

data class EngineInfo(
    val ready: Boolean,
    val hasEngine: Boolean,
    val defaultEngine: String?,
    val connectedEngine: String? = null,
)

data class LanguageSelection(
    val availability: LanguageAvailability,
    val voiceName: String? = null,
)

sealed interface SpeechProgress {
    data object Started : SpeechProgress
    data class RangeStarted(val range: SpokenTextRange) : SpeechProgress
    data object Completed : SpeechProgress
    data object Stopped : SpeechProgress
    data object MissingVoice : SpeechProgress
    data object Error : SpeechProgress
}

