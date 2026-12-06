package ie.dkit.owlmum.ui.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ie.dkit.owlmum.data.OwlMumRepository
import ie.dkit.owlmum.data.model.ComfortRules
import ie.dkit.owlmum.data.model.ComfortStatus
import ie.dkit.owlmum.data.model.DataSource
import ie.dkit.owlmum.data.model.Reading
import ie.dkit.owlmum.data.prefs.UserPreferences
import ie.dkit.owlmum.data.prefs.UserPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val isRefreshing: Boolean = true,
    val source: DataSource? = null,
    val latest: Reading? = null,
    val tonight: List<Reading> = emptyList(),
    val prefs: UserPreferences = UserPreferences(),
    val status: ComfortStatus = ComfortStatus.COMFY
)

class HomeViewModel(
    private val repository: OwlMumRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val isRefreshing = MutableStateFlow(true)

    val uiState: StateFlow<HomeUiState> = combine(
        repository.readings,
        preferencesRepository.preferences,
        isRefreshing,
        repository.lastSource
    ) { readings, prefs, refreshing, source ->
        val latest = readings.maxByOrNull { it.time }
        val tonight = if (latest == null) emptyList()
        else readings.filter { it.night == latest.night }.sortedBy { it.time }
        val status = if (latest == null) ComfortStatus.COMFY
        else ComfortRules.evaluate(latest.temperatureC, latest.humidity, prefs.minComfortC, prefs.maxComfortC)
        HomeUiState(refreshing, source, latest, tonight, prefs, status)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            isRefreshing.value = true
            val url = preferencesRepository.preferences.first().feedUrl
            val source = repository.refreshReadings(url)
            Log.d(TAG, "Refresh finished, source = $source")
            isRefreshing.value = false
        }
    }

    private companion object {
        const val TAG = "HomeViewModel"
    }
}
