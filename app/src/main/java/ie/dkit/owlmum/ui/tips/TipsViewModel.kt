package ie.dkit.owlmum.ui.tips

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ie.dkit.owlmum.data.OwlMumRepository
import ie.dkit.owlmum.data.model.Tip
import kotlinx.coroutines.launch

sealed interface TipsUiState {
    data object Loading : TipsUiState
    data class Success(val tips: List<Tip>, val fromNetwork: Boolean) : TipsUiState
    data class Error(val message: String) : TipsUiState
}

class TipsViewModel(private val repository: OwlMumRepository) : ViewModel() {

    var uiState: TipsUiState by mutableStateOf(TipsUiState.Loading)
        private set

    /** null = show all categories */
    var selectedCategory: String? by mutableStateOf(null)
        private set

    init {
        loadTips()
    }

    fun loadTips() {
        viewModelScope.launch {
            uiState = TipsUiState.Loading
            uiState = try {
                val (tips, fromNetwork) = repository.getTips()
                Log.d(TAG, "Loaded ${tips.size} tips (network = $fromNetwork)")
                TipsUiState.Success(tips, fromNetwork)
            } catch (e: Exception) {
                Log.e(TAG, "Could not load tips", e)
                TipsUiState.Error("Could not load sleep tips.")
            }
        }
    }

    fun selectCategory(category: String?) {
        selectedCategory = category
    }

    private companion object {
        const val TAG = "TipsViewModel"
    }
}
