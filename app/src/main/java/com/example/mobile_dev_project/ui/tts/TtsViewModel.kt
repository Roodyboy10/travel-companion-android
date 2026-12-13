package com.example.mobile_dev_project.ui.tts

import androidx.lifecycle.ViewModel
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.tts.EngineInfo
import com.example.mobile_dev_project.data.tts.LanguageAvailability
import com.example.mobile_dev_project.data.tts.LanguageSelection
import com.example.mobile_dev_project.data.tts.SpeechEngine
import com.example.mobile_dev_project.data.tts.SpeechLanguage
import com.example.mobile_dev_project.data.tts.SpeechProgress
import com.example.mobile_dev_project.data.tts.SpokenTextRange
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale
import javax.inject.Inject
import kotlin.compareTo
import kotlin.text.compareTo

@HiltViewModel
class TtsViewModel @Inject constructor(
    private val engine: SpeechEngine,
) : ViewModel() {
    private val state = MutableStateFlow(
        TtsUiState("dummy value so it doesn't think there is an error because of empty string",
            engine.maxInputLength),
    )
    val uiState = state.asStateFlow()
    private var nextUtteranceId = 0L
    private var activeUtteranceId: String? = null

    init {
        engine.initialize(::onInitialized, ::onProgress)
    }

    private fun onInitialized(info: EngineInfo) {
        if (!info.ready) {
            val error = if (info.hasEngine) R.string.error_initialization else R.string.error_no_engine
            state.update { it.copy(defaultEngine = info.defaultEngine, status = SpeechStatus.Error, error = error) }
            return
        }
        state.update {
            it.copy(engineReady = true, defaultEngine = info.defaultEngine, connectedEngine = info.connectedEngine)
        }
        selectLanguage()
    }

    fun setText(text: String) = state.update { it.copy(text = text) }

    fun selectLanguage() {
        val locale = Locale.getDefault()
        if (!state.value.engineReady || state.value.canStop) return
        applyLanguage(engine.selectLanguage(locale))
    }

    private fun applyLanguage(selection: LanguageSelection) {
        val current = state.value
        val supported = selection.availability == LanguageAvailability.Supported
        val error = if (supported && !engine.setParameters(current.rate, current.pitch)) {
            R.string.error_parameters
        } else {
            null
        }
        state.update {
            it.copy(
                languageAvailability = selection.availability,
                voiceName = selection.voiceName,
                status = if (supported && error == null) SpeechStatus.Ready else SpeechStatus.Error,
                error = error,
            )
        }
    }

    fun setRate(rate: Float) = state.update { it.copy(rate = rate.coerceIn(0.5f, 1.5f)) }

    fun setPitch(pitch: Float) = state.update { it.copy(pitch = pitch.coerceIn(0.5f, 1.5f)) }

    fun speak(text: String) {
        setText(text)
        val current = state.value
        if (!current.speechAttempted)
            state.update { it.copy(speechAttempted = true) }
        if (!current.canSpeak) return
        if (!engine.setParameters(current.rate, current.pitch)) {
            reportRequestError(R.string.error_parameters)
            return
        }

        val utteranceId = "guide-${++nextUtteranceId}"
        val spokenText = current.text.trim()
        if (!engine.speak(spokenText, utteranceId)) {
            reportRequestError(R.string.error_queue)
            return
        }

        activeUtteranceId = utteranceId
        state.update {
            it.copy(status = SpeechStatus.Queued, error = null, playback = SpeechPlayback(spokenText))
        }
    }

    fun stop() {
        if (activeUtteranceId == null) return
        if (!engine.stop()) {
            reportRequestError(R.string.error_stop)
            return
        }

        activeUtteranceId = null
        state.update { it.copy(status = SpeechStatus.Stopped, error = null, playback = null) }
    }

    private fun onProgress(utteranceId: String, progress: SpeechProgress) {
        // Replaced and stopped requests can still report progress.
        if (utteranceId != activeUtteranceId) return

        val status = when (progress) {
            is SpeechProgress.RangeStarted -> {
                updateSpokenRange(progress.range)
                return
            }
            SpeechProgress.Started -> SpeechStatus.Speaking
            SpeechProgress.Completed -> SpeechStatus.Completed
            SpeechProgress.Stopped -> SpeechStatus.Stopped
            SpeechProgress.MissingVoice, SpeechProgress.Error -> SpeechStatus.Error
        }
        if (status != SpeechStatus.Speaking) activeUtteranceId = null

        state.update {
            it.copy(
                status = status,
                playback = if (status == SpeechStatus.Speaking) it.playback else null,
                error = if (progress == SpeechProgress.Error) R.string.error_playback else null,
                languageAvailability = if (progress == SpeechProgress.MissingVoice) {
                    LanguageAvailability.MissingData
                } else {
                    it.languageAvailability
                },
                voiceName = if (progress == SpeechProgress.MissingVoice) null else it.voiceName,
            )
        }
    }

    private fun updateSpokenRange(range: SpokenTextRange) {
        state.update { current ->
            val playback = current.playback ?: return@update current
            if (range.start < 0 || range.endExclusive <= range.start ||
                range.endExclusive > playback.text.length
            ) {
                return@update current
            }
            current.copy(playback = playback.copy(range = range))
        }
    }

    private fun reportRequestError(error: Int) {
        state.update {
            // A failed replacement may leave the previous request active and stoppable.
            val status = if (activeUtteranceId == null) SpeechStatus.Error else it.status
            it.copy(status = status, error = error, playback = null)
        }
    }

    override fun onCleared() {
        stop()
        activeUtteranceId = null
        state.update { it.copy(playback = null) }
        engine.shutdown()
    }
}