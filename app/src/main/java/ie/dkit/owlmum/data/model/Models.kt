package ie.dkit.owlmum.data.model

import java.time.LocalDate
import java.time.LocalDateTime

/** One temperature / humidity sample sent by the OwlMum Raspberry Pi (DHT22 sensor). */
data class Reading(
    val id: Int,
    val time: LocalDateTime,
    val night: LocalDate,
    val temperatureC: Double,
    val humidity: Double
)

/** A note the parent writes about a night (e.g. "woke up at 3am"). Stored in Room. */
data class NightNote(
    val id: Long,
    val night: LocalDate,
    val text: String,
    val createdAt: Long
)

/** A sleep tip downloaded from the internet (image loaded with Coil). */
data class Tip(
    val id: Int,
    val title: String,
    val summary: String,
    val category: String,
    val imageUrl: String
)

/** Where the readings currently shown came from. */
enum class DataSource { NETWORK, REMOTE_DEMO, CACHE, BUNDLED_MOCK }

enum class ComfortStatus { COMFY, TOO_COLD, TOO_WARM, HUMIDITY }

/** Everything the UI needs to show one night in the history list. */
data class NightSummary(
    val night: LocalDate,
    val readings: List<Reading>,
    val minTempC: Double,
    val maxTempC: Double,
    val avgTempC: Double,
    val avgHumidity: Double,
    val status: ComfortStatus,
    val outOfRangeCount: Int,
    val noteCount: Int
)
