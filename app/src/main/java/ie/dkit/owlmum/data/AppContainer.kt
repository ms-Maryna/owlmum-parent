package ie.dkit.owlmum.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import ie.dkit.owlmum.data.local.OwlMumDatabase
import ie.dkit.owlmum.data.network.OwlMumApiService
import ie.dkit.owlmum.data.prefs.UserPreferencesRepository
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "owlmum_settings")

/** Manual dependency injection container (same pattern as the Android codelabs). */
interface AppContainer {
    val repository: OwlMumRepository
    val preferencesRepository: UserPreferencesRepository
}

class DefaultAppContainer(context: Context) : AppContainer {
    private val appContext = context.applicationContext

    private val json = Json { ignoreUnknownKeys = true }

    private val retrofit: Retrofit = Retrofit.Builder()
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .baseUrl(OwlMumConfig.BASE_URL)
        .build()

    private val apiService: OwlMumApiService by lazy {
        retrofit.create(OwlMumApiService::class.java)
    }

    private val database: OwlMumDatabase by lazy { OwlMumDatabase.getDatabase(appContext) }

    override val repository: OwlMumRepository by lazy {
        OwlMumRepository(apiService, database.readingDao(), database.nightNoteDao(), appContext, json)
    }

    override val preferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(appContext.dataStore)
    }
}
