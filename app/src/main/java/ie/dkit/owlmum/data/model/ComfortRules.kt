package ie.dkit.owlmum.data.model

import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Business rules of OwlMum: decides whether the child's room is comfortable
 * and groups readings into "nights" (a night runs from 12:00 to 12:00 next day).
 */
object ComfortRules {
    const val MIN_HUMIDITY = 40.0
    const val MAX_HUMIDITY = 60.0

    fun evaluate(tempC: Double, humidity: Double, minC: Float, maxC: Float): ComfortStatus = when {
        tempC < minC -> ComfortStatus.TOO_COLD
        tempC > maxC -> ComfortStatus.TOO_WARM
        humidity < MIN_HUMIDITY || humidity > MAX_HUMIDITY -> ComfortStatus.HUMIDITY
        else -> ComfortStatus.COMFY
    }

    /** Readings taken after midnight belong to the night that started the evening before. */
    fun nightFor(time: LocalDateTime): LocalDate =
        if (time.hour < 12) time.toLocalDate().minusDays(1) else time.toLocalDate()

    fun summarise(
        readings: List<Reading>,
        noteCounts: Map<LocalDate, Int>,
        minC: Float,
        maxC: Float
    ): List<NightSummary> =
        readings.groupBy { it.night }
            .map { (night, list) ->
                val sorted = list.sortedBy { it.time }
                val problems = sorted
                    .map { evaluate(it.temperatureC, it.humidity, minC, maxC) }
                    .filter { it != ComfortStatus.COMFY }
                val mostCommonProblem = problems.groupingBy { it }.eachCount()
                    .maxByOrNull { it.value }?.key ?: ComfortStatus.COMFY
                // A night is flagged only if more than 20% of readings were out of range
                val status = if (problems.size * 5 > sorted.size) mostCommonProblem else ComfortStatus.COMFY
                NightSummary(
                    night = night,
                    readings = sorted,
                    minTempC = sorted.minOf { it.temperatureC },
                    maxTempC = sorted.maxOf { it.temperatureC },
                    avgTempC = sorted.map { it.temperatureC }.average(),
                    avgHumidity = sorted.map { it.humidity }.average(),
                    status = status,
                    outOfRangeCount = problems.size,
                    noteCount = noteCounts[night] ?: 0
                )
            }
            .sortedByDescending { it.night }
}
