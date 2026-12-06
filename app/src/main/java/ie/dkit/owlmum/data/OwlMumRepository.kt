package ie.dkit.owlmum.data

import android.content.Context
import android.util.Log
import ie.dkit.owlmum.data.local.NightNoteDao
import ie.dkit.owlmum.data.local.NightNoteEntity
import ie.dkit.owlmum.data.local.ReadingDao
import ie.dkit.owlmum.data.local.ReadingEntity
import ie.dkit.owlmum.data.model.ComfortRules
import ie.dkit.owlmum.data.model.DataSource
import ie.dkit.owlmum.data.model.NightNote
import ie.dkit.owlmum.data.model.Reading
import ie.dkit.owlmum.data.model.Tip
import ie.dkit.owlmum.data.network.OwlMumApiService
import ie.dkit.owlmum.data.network.ReadingDto
import ie.dkit.owlmum.data.network.ReadingsFeedDto
import ie.dkit.owlmum.data.network.TipDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.coroutines.cancellation.CancellationException

/**
 * Single source of truth for the app ("offline-first"):
 * network (Retrofit) -> Room cache -> UI. If the network fails we keep the cached
 * readings, and on the very first run we fall back to mock data bundled in assets.
 */
class OwlMumRepository(
    private val api: OwlMumApiService,
    private val readingDao: ReadingDao,
    private val noteDao: NightNoteDao,
    private val context: Context,
    private val json: Json
) {
    private val _lastSource = MutableStateFlow<DataSource?>(null)
    val lastSource: StateFlow<DataSource?> = _lastSource.asStateFlow()

    val readings: Flow<List<Reading>> =
        readingDao.getAll().map { list -> list.map { it.toDomain() } }

    val noteCounts: Flow<Map<LocalDate, Int>> =
        noteDao.noteCounts().map { list -> list.associate { LocalDate.parse(it.nightDate) to it.count } }

    fun notesForNight(night: LocalDate): Flow<List<NightNote>> =
        noteDao.getForNight(night.toString()).map { list -> list.map { it.toDomain() } }

    suspend fun refreshReadings(feedUrl: String): DataSource = withContext(Dispatchers.IO) {
        val source = try {
            Log.d(TAG, "Fetching readings")
            val feed = api.getReadings(feedUrl)
            require(feed.readings.isNotEmpty()) { "Empty feed" }
            readingDao.replaceAll(feed.readings.map { it.toEntity() })
            Log.i(TAG, "Saved ${feed.readings.size} readings from device ${feed.deviceId} (${feed.room})")
            if (feedUrl == OwlMumConfig.DEFAULT_FEED_URL) DataSource.REMOTE_DEMO else DataSource.NETWORK
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Network fetch failed: ${e.javaClass.simpleName}: ${e.message}")
            if (readingDao.count() > 0) {
                Log.i(TAG, "Using cached readings from Room")
                DataSource.CACHE
            } else {
                val feed = json.decodeFromString(ReadingsFeedDto.serializer(), readAsset("readings.json"))
                readingDao.replaceAll(feed.readings.map { it.toEntity() })
                Log.i(TAG, "Loaded ${feed.readings.size} bundled mock readings")
                DataSource.BUNDLED_MOCK
            }
        }
        _lastSource.value = source
        source
    }

    /** Returns the tips and whether they came from the internet (true) or the bundled copy (false). */
    suspend fun getTips(): Pair<List<Tip>, Boolean> = withContext(Dispatchers.IO) {
        try {
            val tips = api.getTips(OwlMumConfig.TIPS_URL)
            Log.d(TAG, "Fetched ${tips.size} tips from network")
            tips.map { it.toDomain() } to true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Tips fetch failed, using bundled tips: ${e.message}")
            json.decodeFromString(ListSerializer(TipDto.serializer()), readAsset("tips.json")).map { it.toDomain() } to false
        }
    }

    suspend fun addNote(night: LocalDate, text: String) {
        noteDao.insert(
            NightNoteEntity(nightDate = night.toString(), text = text.trim(), createdAt = System.currentTimeMillis())
        )
        Log.d(TAG, "Note added for $night: $text")
    }

    suspend fun deleteNote(id: Long) {
        noteDao.deleteById(id)
        Log.d(TAG, "Note $id deleted")
    }

    private fun readAsset(name: String): String =
        context.assets.open(name).bufferedReader().use { it.readText() }

    private companion object {
        const val TAG = "OwlMumRepository"
    }
}

// ---- Mappers between network / database / domain models ----

private fun ReadingDto.toEntity(): ReadingEntity {
    val time = LocalDateTime.parse(timestamp)
    return ReadingEntity(
        id = id,
        timestamp = timestamp,
        nightDate = ComfortRules.nightFor(time).toString(),
        temperatureC = temperatureC,
        humidity = humidity
    )
}

private fun ReadingEntity.toDomain() = Reading(
    id = id,
    time = LocalDateTime.parse(timestamp),
    night = LocalDate.parse(nightDate),
    temperatureC = temperatureC,
    humidity = humidity
)

private fun NightNoteEntity.toDomain() = NightNote(
    id = id,
    night = LocalDate.parse(nightDate),
    text = text,
    createdAt = createdAt
)

private fun TipDto.toDomain() = Tip(id, title, summary, category, imageUrl)
