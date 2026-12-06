package ie.dkit.owlmum.ui.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ie.dkit.owlmum.data.OwlMumConfig
import ie.dkit.owlmum.data.OwlMumRepository
import ie.dkit.owlmum.data.model.DataSource
import ie.dkit.owlmum.data.prefs.UserPreferences
import ie.dkit.owlmum.data.prefs.UserPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val repository: OwlMumRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesRepository.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserPreferences())

    var feedMessage: String? by mutableStateOf(null)
        private set

    fun setChildName(name: String) {
        viewModelScope.launch {
            preferencesRepository.setChildName(name.trim().ifBlank { UserPreferences.DEFAULT_CHILD_NAME })
        }
    }

    fun setUseFahrenheit(value: Boolean) {
        viewModelScope.launch { preferencesRepository.setUseFahrenheit(value) }
    }

    fun setDarkMode(value: Boolean) {
        viewModelScope.launch { preferencesRepository.setDarkMode(value) }
    }

    fun setComfortRange(range: ClosedFloatingPointRange<Float>) {
        viewModelScope.launch { preferencesRepository.setComfortRange(range.start, range.endInclusive) }
    }

    fun saveFeedUrlAndReload(url: String) {
        val cleanUrl = url.trim().ifBlank { OwlMumConfig.DEFAULT_FEED_URL }
        viewModelScope.launch {
            feedMessage = "Connecting…"
            preferencesRepository.setFeedUrl(cleanUrl)
            feedMessage = when (repository.refreshReadings(cleanUrl)) {
                DataSource.NETWORK -> "Connected – readings updated"
                DataSource.REMOTE_DEMO -> "Online demonstration data loaded"
                DataSource.CACHE -> "Could not reach this feed – showing saved readings"
                DataSource.BUNDLED_MOCK -> "Could not reach this feed – showing demo data"
            }
        }
    }
}
