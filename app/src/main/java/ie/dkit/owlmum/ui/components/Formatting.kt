package ie.dkit.owlmum.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import ie.dkit.owlmum.data.model.ComfortStatus
import ie.dkit.owlmum.ui.theme.ColdBlue
import ie.dkit.owlmum.ui.theme.ComfyGreen
import ie.dkit.owlmum.ui.theme.HumidPurple
import ie.dkit.owlmum.ui.theme.WarmOrange
import java.time.format.DateTimeFormatter
import java.util.Locale

val nightFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE d MMM", Locale.UK)
val longNightFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.UK)
val timeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.UK)

fun formatTemp(celsius: Double, fahrenheit: Boolean): String =
    if (fahrenheit) String.format(Locale.UK, "%.1f°F", celsius * 9 / 5 + 32)
    else String.format(Locale.UK, "%.1f°C", celsius)

fun formatHumidity(humidity: Double): String = String.format(Locale.UK, "%.0f%%", humidity)

fun ComfortStatus.color(): Color = when (this) {
    ComfortStatus.COMFY -> ComfyGreen
    ComfortStatus.TOO_COLD -> ColdBlue
    ComfortStatus.TOO_WARM -> WarmOrange
    ComfortStatus.HUMIDITY -> HumidPurple
}

fun ComfortStatus.label(): String = when (this) {
    ComfortStatus.COMFY -> "Within range"
    ComfortStatus.TOO_COLD -> "Too cold"
    ComfortStatus.TOO_WARM -> "Too warm"
    ComfortStatus.HUMIDITY -> "Humidity outside range"
}

fun ComfortStatus.icon(): ImageVector = when (this) {
    ComfortStatus.COMFY -> Icons.Filled.Bedtime
    ComfortStatus.TOO_COLD -> Icons.Filled.AcUnit
    ComfortStatus.TOO_WARM -> Icons.Filled.LocalFireDepartment
    ComfortStatus.HUMIDITY -> Icons.Filled.WaterDrop
}

fun ComfortStatus.message(childName: String): String = when (this) {
    ComfortStatus.COMFY -> "Temperature and humidity are within the configured ranges."
    ComfortStatus.TOO_COLD -> "Temperature is below the configured range."
    ComfortStatus.TOO_WARM -> "Temperature is above the configured range."
    ComfortStatus.HUMIDITY -> "Humidity is outside the configured 40–60% range."
}
