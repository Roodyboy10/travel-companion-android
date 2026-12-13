package com.example.mobile_dev_project.ui


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.model.Status
import com.example.mobile_dev_project.data.repo.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: SettingsRepository
) : ViewModel() {

    private val errors = MutableStateFlow<Int?>(null)
    val error = errors.asStateFlow()
    val settings = repository.settings.catch { cause ->
        if (cause is CancellationException) throw cause
        errors.value = R.string.settings_read_error
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun setCels(value: Boolean) = update { repository.setSetCelsius(value) }
    fun showCat(value: Boolean) = update { repository.setShowCategories(value) }
    private fun update(action: suspend () -> Unit) {
        viewModelScope.launch {
            try { action(); errors.value = null }
            catch (cause: CancellationException) { throw cause }
            catch (_: Exception) { errors.value = R.string.settings_write_error }
        }
    }
}