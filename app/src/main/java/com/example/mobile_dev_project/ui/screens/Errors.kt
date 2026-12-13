package com.example.mobile_dev_project.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.tts.LanguageAvailability
import com.example.mobile_dev_project.ui.tts.SpeechStatus
import com.example.mobile_dev_project.ui.tts.TtsUiState


@Composable
fun Errors(state: TtsUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Column(modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
            if (state.speechAttempted) {
                if (state.status == SpeechStatus.Error) {
                    Text(
                        stringResource(R.string.status_value, stringResource(state.status.label)),
                        color = MaterialTheme.colorScheme.error
                    )
                }
                state.error?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }
                if (state.voiceName == null) {
                    Text(
                        stringResource(R.string.voice_err),
                        color = MaterialTheme.colorScheme.error
                    )
                }
                state.textError?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }
                if (state.languageAvailability == LanguageAvailability.Unsupported) {
                    Text(
                        stringResource(R.string.language_unsupported),
                        color = MaterialTheme.colorScheme.error
                    )
                }
                if (state.languageAvailability == LanguageAvailability.MissingData) {
                    Text(
                        stringResource(R.string.language_missing_data),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}