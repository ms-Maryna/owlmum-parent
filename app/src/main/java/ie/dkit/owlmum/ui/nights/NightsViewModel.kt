package ie.dkit.owlmum.ui.nights

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ie.dkit.owlmum.data.OwlMumRepository
import ie.dkit.owlmum.data.model.ComfortRules
import ie.dkit.owlmum.data.model.NightNote
import ie.dkit.owlmum.data.model.NightSummary
import ie.dkit.owlmum.data.prefs.UserPreferences
import ie.dkit.owlmum.data.prefs.UserPreferencesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class NightsUiState(
    val nights: List<NightSummary> = emptyList(),
    val prefs: UserPreferences = UserPreferences(),
    val selectedNight: LocalDate? = null,
    val isLoaded: Boolean = false
) {
    val selected: NightSummary? get() = nights.firstOrNull { it.night == selectedNight }
}

class NightsViewModel(
    private val repository: OwlMumRepository,
    preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val selectedNight = MutableStateFlow<LocalDate?>(null)

    val uiState: StateFlow<NightsUiState> = combine(
        repository.readings,
        repository.noteCounts,
        preferencesRepository.preferences,
        selectedNight
    ) { readings, counts, prefs, selected ->
        NightsUiState(
            nights = ComfortRules.summarise(readings, counts, prefs.minComfortC, prefs.maxComfortC),
            prefs = prefs,
            selectedNight = selected,
            isLoaded = true
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NightsUiState())

    @OptIn(ExperimentalCoroutinesApi::class)
    val notes: StateFlow<List<NightNote>> = selectedNight
        .flatMapLatest { night -> if (night == null) flowOf(emptyList()) else repository.notesForNight(night) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun select(night: LocalDate) {
        Log.d(TAG, "Night selected: $night")
        selectedNight.value = night
    }

    fun addNote(text: String) {
        val night = selectedNight.value ?: return
        if (text.isBlank()) return
        viewModelScope.launch { repository.addNote(night, text) }
    }

    fun deleteNote(note: NightNote) {
        viewModelScope.launch { repository.deleteNote(note.id) }
    }

    private companion object {
        const val TAG = "NightsViewModel"
    }
}
