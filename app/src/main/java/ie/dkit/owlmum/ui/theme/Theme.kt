package ie.dkit.owlmum.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Brand colours: muted sage and warm neutral surfaces
val ComfyGreen = Color(0xFF397354)
val ColdBlue = Color(0xFF39769C)
val WarmOrange = Color(0xFFB05A36)
val HumidPurple = Color(0xFF805A88)
val OwlBrown = Color(0xFF547D70)

private val LightColors = lightColorScheme(
    primary = Color(0xFF466F61),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDFEAE2),
    onPrimaryContainer = Color(0xFF233D43),
    secondary = Color(0xFF536B63),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE7EDE8),
    onSecondaryContainer = Color(0xFF233D43),
    tertiary = Color(0xFF006A60),
    background = Color(0xFFF6F7F4),
    onBackground = Color(0xFF233D43),
    onSurface = Color(0xFF233D43),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFFFFFFF),
    outline = Color(0xFF74877D),
    outlineVariant = Color(0xFFDDE5DE),
    surface = Color(0xFFF6F7F4),
    surfaceVariant = Color(0xFFFFFFFF),
    onSurfaceVariant = Color(0xFF526660)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA8D1BF),
    onPrimary = Color(0xFF183D32),
    primaryContainer = Color(0xFF294B40),
    onPrimaryContainer = Color(0xFFE0F0E6),
    secondary = Color(0xFFB8CBBE),
    onSecondary = Color(0xFF25382E),
    secondaryContainer = Color(0xFF35483E),
    onSecondaryContainer = Color(0xFFE0F0E6),
    tertiary = Color(0xFF53DBC9),
    background = Color(0xFF14221F),
    onBackground = Color(0xFFE4EFE7),
    onSurface = Color(0xFFE4EFE7),
    surfaceContainer = Color(0xFF243630),
    surfaceContainerLow = Color(0xFF243630),
    surfaceContainerHigh = Color(0xFF2B4037),
    surface = Color(0xFF14221F),
    surfaceVariant = Color(0xFF243630),
    onSurfaceVariant = Color(0xFFCBD9D0)
)

private val OwlShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun OwlMumTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography(),
        shapes = OwlShapes,
        content = content
    )
}
