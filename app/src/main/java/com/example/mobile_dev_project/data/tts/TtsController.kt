package com.example.mobile_dev_project.data.tts

import android.content.Context
import android.media.AudioAttributes
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject

class TtsController @Inject constructor(
    @param:ApplicationContext private val appContext: Context,
) : SpeechEngine {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var engine: TextToSpeech? = null

    override val maxInputLength: Int = TextToSpeech.getMaxSpeechInputLength()

    override fun initialize(
        onInitialized: (EngineInfo) -> Unit,
        onProgress: (String, SpeechProgress) -> Unit,
    ) {
        engine = TextToSpeech(appContext) { result ->
            // Posting also handles a failure callback delivered inside the constructor.
            mainHandler.post {
                val tts = engine ?: return@post
                // The API accepts speech requests once initialization and callback setup succeed.
                val ready = result == TextToSpeech.SUCCESS &&
                        tts.setOnUtteranceProgressListener(progressListener(onProgress)) == TextToSpeech.SUCCESS
                if (ready) {
                    // Spoken guide content uses normal media playback and device routing.
                    tts.setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build(),
                    )
                }
                val installedEngines = tts.engines
                // The public API exposes the preference. A single installed engine identifies the connection.
                val connectedEngine = if (ready) installedEngines.singleOrNull()?.name else null
                onInitialized(EngineInfo(ready, installedEngines.isNotEmpty(), tts.defaultEngine, connectedEngine))
            }
        }
    }

    private fun progressListener(onProgress: (String, SpeechProgress) -> Unit) =
        object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String) = dispatch(utteranceId, SpeechProgress.Started)
            override fun onDone(utteranceId: String) = dispatch(utteranceId, SpeechProgress.Completed)
            override fun onStop(utteranceId: String, interrupted: Boolean) =
                dispatch(utteranceId, SpeechProgress.Stopped)

            @Deprecated("Older engines can report an error without a code.")
            override fun onError(utteranceId: String) = dispatch(utteranceId, SpeechProgress.Error)

            override fun onError(utteranceId: String, errorCode: Int) {
                val progress = if (errorCode == TextToSpeech.ERROR_NOT_INSTALLED_YET) {
                    SpeechProgress.MissingVoice
                } else {
                    SpeechProgress.Error
                }
                dispatch(utteranceId, progress)
            }

            override fun onRangeStart(utteranceId: String, start: Int, end: Int, frame: Int) {
                dispatch(utteranceId, SpeechProgress.RangeStarted(SpokenTextRange(start, end)))
            }

            private fun dispatch(utteranceId: String, progress: SpeechProgress) {
                // Engine callbacks can arrive on different threads. Handle them with UI events on main.
                mainHandler.post {
                    if (engine != null) onProgress(utteranceId, progress)
                }
            }
        }

    override fun selectLanguage(locale: Locale): LanguageSelection {
        val tts = checkNotNull(engine)
        val availability = languageAvailability(tts.isLanguageAvailable(locale))
        if (availability != LanguageAvailability.Supported) return LanguageSelection(availability)

        val applied = languageAvailability(tts.setLanguage(locale))
        if (applied != LanguageAvailability.Supported) return LanguageSelection(applied)

        val defaultVoice = tts.voice
        if (defaultVoice?.isInstalledOffline(locale) == true) {
            return LanguageSelection(LanguageAvailability.Supported, defaultVoice.name)
        }

        // An engine's preferred voice can require a network connection or extra data.
        val offlineVoice = tts.voices?.firstOrNull { it.isInstalledOffline(locale) }
        if (offlineVoice != null && tts.setVoice(offlineVoice) == TextToSpeech.SUCCESS) {
            return LanguageSelection(LanguageAvailability.Supported, offlineVoice.name)
        }
        return LanguageSelection(LanguageAvailability.MissingData)
    }

    private fun Voice.isInstalledOffline(locale: Locale): Boolean =
        this.locale.language == locale.language &&
                !isNetworkConnectionRequired &&
                features?.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) != true

    private fun languageAvailability(result: Int): LanguageAvailability = when (result) {
        TextToSpeech.LANG_AVAILABLE,
        TextToSpeech.LANG_COUNTRY_AVAILABLE,
        TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE -> LanguageAvailability.Supported
        TextToSpeech.LANG_MISSING_DATA -> LanguageAvailability.MissingData
        else -> LanguageAvailability.Unsupported
    }

    override fun setParameters(rate: Float, pitch: Float): Boolean {
        val tts = checkNotNull(engine)
        val rateResult = tts.setSpeechRate(rate)
        val pitchResult = tts.setPitch(pitch)
        return rateResult == TextToSpeech.SUCCESS && pitchResult == TextToSpeech.SUCCESS
    }

    // QUEUE_FLUSH replaces pending speech from this app. The null Bundle uses the current settings.
    override fun speak(text: String, utteranceId: String): Boolean =
        engine?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId) == TextToSpeech.SUCCESS

    override fun stop(): Boolean = engine?.stop() == TextToSpeech.SUCCESS

    override fun shutdown() {
        engine?.shutdown()
        engine = null
    }
}