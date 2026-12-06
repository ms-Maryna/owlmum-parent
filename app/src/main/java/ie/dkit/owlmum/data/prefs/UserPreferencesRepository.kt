package ie.dkit.owlmum.data.prefs

import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import ie.dkit.owlmum.data.OwlMumConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

data class UserPreferences(
    val childName: String = DEFAULT_CHILD_NAME,
    val useFahrenheit: Boolean = false,
    val minComfortC: Float = 16f,
    val maxComfortC: Float = 20f,
    val feedUrl: String = OwlMumConfig.DEFAULT_FEED_URL,
    val darkMode: Boolean = false
) {
    companion object {
        const val DEFAULT_CHILD_NAME = "Child"
    }
}

/** Parent settings saved with Jetpack DataStore (Preferences). */
class UserPreferencesRepository(private val dataStore: DataStore<Preferences>) {

    private companion object {
        const val TAG = "UserPrefsRepo"
        val CHILD_NAME = stringPreferencesKey("child_name")
        val USE_FAHRENHEIT = booleanPreferencesKey("use_fahrenheit")
        val MIN_COMFORT_C = floatPreferencesKey("min_comfort_c")
        val MAX_COMFORT_C = floatPreferencesKey("max_comfort_c")
        val FEED_URL = stringPreferencesKey("feed_url")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
    }

    val preferences: Flow<UserPreferences> = dataStore.data
        .catch { e ->
            if (e is IOException) {
                Log.e(TAG, "Error reading preferences", e)
                emit(emptyPreferences())
            } else {
                throw e
            }
        }
        .map { p ->
            UserPreferences(
                childName = p[CHILD_NAME] ?: UserPreferences.DEFAULT_CHILD_NAME,
                useFahrenheit = p[USE_FAHRENHEIT] ?: false,
                minComfortC = p[MIN_COMFORT_C] ?: 16f,
                maxComfortC = p[MAX_COMFORT_C] ?: 20f,
                feedUrl = p[FEED_URL] ?: OwlMumConfig.DEFAULT_FEED_URL,
                darkMode = p[DARK_MODE] ?: false
            )
        }

    suspend fun setChildName(name: String) {
        dataStore.edit { it[CHILD_NAME] = name }
        Log.d(TAG, "Child name saved")
    }

    suspend fun setUseFahrenheit(value: Boolean) {
        dataStore.edit { it[USE_FAHRENHEIT] = value }
    }

    suspend fun setComfortRange(minC: Float, maxC: Float) {
        dataStore.edit {
            it[MIN_COMFORT_C] = minC
            it[MAX_COMFORT_C] = maxC
        }
        Log.d(TAG, "Comfort range saved: $minC – $maxC °C")
    }

    suspend fun setFeedUrl(url: String) {
        dataStore.edit { it[FEED_URL] = url }
        Log.d(TAG, "Feed URL saved")
    }

    suspend fun setDarkMode(value: Boolean) {
        dataStore.edit { it[DARK_MODE] = value }
    }
}
