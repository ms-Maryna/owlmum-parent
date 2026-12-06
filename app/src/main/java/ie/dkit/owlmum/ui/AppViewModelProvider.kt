package ie.dkit.owlmum.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ie.dkit.owlmum.OwlMumApplication
import ie.dkit.owlmum.ui.home.HomeViewModel
import ie.dkit.owlmum.ui.nights.NightsViewModel
import ie.dkit.owlmum.ui.settings.SettingsViewModel
import ie.dkit.owlmum.ui.tips.TipsViewModel

/** Creates every ViewModel with its dependencies from the AppContainer. */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            val c = owlMumApplication().container
            HomeViewModel(c.repository, c.preferencesRepository)
        }
        initializer {
            val c = owlMumApplication().container
            NightsViewModel(c.repository, c.preferencesRepository)
        }
        initializer {
            TipsViewModel(owlMumApplication().container.repository)
        }
        initializer {
            val c = owlMumApplication().container
            SettingsViewModel(c.repository, c.preferencesRepository)
        }
    }
}

fun CreationExtras.owlMumApplication(): OwlMumApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as OwlMumApplication)
