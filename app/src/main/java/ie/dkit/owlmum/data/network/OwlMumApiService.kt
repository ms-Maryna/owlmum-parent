package ie.dkit.owlmum.data.network

import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Url

/** JSON published by the OwlMum Raspberry Pi (or the mock feed on GitHub). */
@Serializable
data class ReadingsFeedDto(
    val deviceId: String,
    val room: String,
    val sensor: String = "DHT22",
    val readings: List<ReadingDto>
)

@Serializable
data class ReadingDto(
    val id: Int,
    val timestamp: String,
    val temperatureC: Double,
    val humidity: Double
)

@Serializable
data class TipDto(
    val id: Int,
    val title: String,
    val summary: String,
    val category: String,
    val imageUrl: String
)

/**
 * Retrofit service. @Url lets the parent point the app at ANY feed URL
 * (mock JSON on GitHub or the real Raspberry Pi) – the URL is stored in DataStore.
 */
interface OwlMumApiService {
    @GET
    suspend fun getReadings(@Url url: String): ReadingsFeedDto

    @GET
    suspend fun getTips(@Url url: String): List<TipDto>
}
