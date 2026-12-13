package com.example.mobile_dev_project.ui.tts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.tts.LanguageAvailability
import com.example.mobile_dev_project.data.tts.SpeechLanguage

@Composable
fun SpeechToggle(
    ttsViewModel : TtsViewModel,
    text : String,
) {
    Row() {
        Button({ ttsViewModel.speak(text) }) {
            Text(stringResource(R.string.speak),
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center)
        }
        Button({ ttsViewModel.stop() }) {
            Text(stringResource(R.string.stop),
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun TextWithSpeechToggle(
    ttsViewModel : TtsViewModel,
    text : String,
    textStyle : TextStyle
) {
    Text(text, style = textStyle)
    SpeechToggle(
        ttsViewModel,
        text
    )
}