package com.example.mobile_dev_project.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import com.example.mobile_dev_project.data.repo.*
import com.example.mobile_dev_project.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings?,
    error: Int?,
    setCelsius: (Boolean) -> Unit,
    showCategories: (Boolean) -> Unit,
    back: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings)) },
                navigationIcon = {
                    TextButton(onClick = back) {
                        Text(stringResource(R.string.back))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (error != null) {
                Text(
                    stringResource(error),
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (settings == null) {
                if (error == null) {
                    CircularProgressIndicator()
                }
            } else {
                SettingToggle(
                    stringResource(R.string.use_celsius),
                    stringResource(R.string.use_celsius_description),
                    settings.setCelsius,
                    setCelsius,
                    enabled = (error != R.string.settings_read_error)
                )
                SettingToggle(
                    stringResource(R.string.show_categories),
                    stringResource(R.string.show_categories_description),
                    settings.showCategories,
                    showCategories,
                    enabled = (error != R.string.settings_read_error)
                )
            }
        }
    }
}

@Composable
private fun SettingToggle(title: String, description: String, value: Boolean, change: (Boolean) -> Unit,  enabled: Boolean = true) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f)) { Text(title, style = MaterialTheme.typography.titleMedium); Text(description) }
        Switch(checked = value, onCheckedChange = change, enabled = enabled, modifier = Modifier.minimumInteractiveComponentSize().semantics { contentDescription = title } )
    }
}
