package ie.dkit.owlmum.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ie.dkit.owlmum.data.model.ComfortRules
import ie.dkit.owlmum.data.model.ComfortStatus
import ie.dkit.owlmum.data.model.DataSource
import ie.dkit.owlmum.data.model.Reading
import ie.dkit.owlmum.ui.theme.ComfyGreen
import ie.dkit.owlmum.ui.theme.OwlBrown

/**
 * The OwlMum mascot, drawn with Canvas. It "breathes" (infinite animation), its halo
 * changes colour with the room status (animateColorAsState) and its eyes are closed
 * when the room is comfy and wide open when something needs attention.
 */
@Composable
fun OwlMascot(status: ComfortStatus, modifier: Modifier = Modifier) {
    val haloColor by animateColorAsState(
        targetValue = status.color(),
        animationSpec = tween(durationMillis = 800),
        label = "owlHalo"
    )
    val transition = rememberInfiniteTransition(label = "owlBreath")
    val scale by transition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "owlScale"
    )
    val sleeping = status == ComfortStatus.COMFY
    val description = if (sleeping) "Sleeping owl – room is comfy" else "Owl awake – ${status.label()}"

    Canvas(
        modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics { contentDescription = description }
    ) {
        val w = size.width
        val h = size.height
        drawCircle(haloColor.copy(alpha = 0.25f), radius = minOf(w, h) * 0.5f, center = center)

        val ears = Path().apply {
            moveTo(w * 0.27f, h * 0.32f); lineTo(w * 0.31f, h * 0.10f); lineTo(w * 0.43f, h * 0.24f); close()
            moveTo(w * 0.73f, h * 0.32f); lineTo(w * 0.69f, h * 0.10f); lineTo(w * 0.57f, h * 0.24f); close()
        }
        drawPath(ears, OwlBrown)
        drawOval(OwlBrown, topLeft = Offset(w * 0.24f, h * 0.18f), size = Size(w * 0.52f, h * 0.70f))
        drawOval(Color(0xFFB8CFC0), topLeft = Offset(w * 0.35f, h * 0.50f), size = Size(w * 0.30f, h * 0.33f))

        val eyeRadius = w * 0.09f
        listOf(Offset(w * 0.40f, h * 0.38f), Offset(w * 0.60f, h * 0.38f)).forEach { c ->
            drawCircle(Color.White, eyeRadius, c)
            if (sleeping) {
                drawArc(
                    color = Color(0xFF263238),
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(c.x - eyeRadius * 0.6f, c.y - eyeRadius * 0.3f),
                    size = Size(eyeRadius * 1.2f, eyeRadius * 0.6f),
                    style = Stroke(width = w * 0.02f, cap = StrokeCap.Round)
                )
            } else {
                drawCircle(Color(0xFFAAC3B5), eyeRadius * 0.65f, c)
                drawCircle(Color(0xFF263238), eyeRadius * 0.32f, c)
            }
        }
        val beak = Path().apply {
            moveTo(w * 0.46f, h * 0.47f); lineTo(w * 0.54f, h * 0.47f); lineTo(w * 0.50f, h * 0.55f); close()
        }
        drawPath(beak, Color(0xFFB98C60))
    }
}

/**
 * Line chart of the night's temperature drawn with Canvas.
 * Green band = comfort range chosen in Settings; dots are coloured by status.
 * The line "draws itself" from left to right using an Animatable.
 */
@Composable
fun TemperatureChart(
    readings: List<Reading>,
    minComfortC: Float,
    maxComfortC: Float,
    modifier: Modifier = Modifier
) {
    if (readings.size < 2) {
        Box(modifier, contentAlignment = Alignment.Center) { Text("Not enough data yet") }
        return
    }
    val lineColor = MaterialTheme.colorScheme.primary
    val progress = remember(readings) { Animatable(0f) }
    LaunchedEffect(readings) {
        progress.animateTo(1f, tween(durationMillis = 1200, easing = FastOutSlowInEasing))
    }

    Canvas(modifier.semantics { contentDescription = "Temperature chart for the night" }) {
        val temps = readings.map { it.temperatureC }
        val lo = minOf(temps.min(), minComfortC.toDouble()) - 1.0
        val hi = maxOf(temps.max(), maxComfortC.toDouble()) + 1.0
        fun y(t: Double): Float = (size.height * (1.0 - (t - lo) / (hi - lo))).toFloat()
        val stepX = size.width / (readings.size - 1)

        val bandTop = y(maxComfortC.toDouble())
        drawRect(
            color = ComfyGreen.copy(alpha = 0.15f),
            topLeft = Offset(0f, bandTop),
            size = Size(size.width, y(minComfortC.toDouble()) - bandTop)
        )

        val path = Path()
        readings.forEachIndexed { i, r ->
            val x = i * stepX
            if (i == 0) path.moveTo(x, y(r.temperatureC)) else path.lineTo(x, y(r.temperatureC))
        }
        clipRect(right = size.width * progress.value) {
            drawPath(
                path,
                color = lineColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            readings.forEachIndexed { i, r ->
                val status = ComfortRules.evaluate(r.temperatureC, r.humidity, minComfortC, maxComfortC)
                drawCircle(status.color(), radius = 3.5.dp.toPx(), center = Offset(i * stepX, y(r.temperatureC)))
            }
        }
    }
}

@Composable
fun StatusChip(status: ComfortStatus, modifier: Modifier = Modifier) {
    val color by animateColorAsState(status.color(), label = "chipColor")
    Surface(shape = CircleShape, color = color.copy(alpha = 0.18f), modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Icon(status.icon(), contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(status.label(), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
fun StatTile(icon: ImageVector, label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier) {
        Column(Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.size(8.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun SourceBanner(source: DataSource?, modifier: Modifier = Modifier) {
    if (source == null) return
    val (icon, text) = when (source) {
        DataSource.NETWORK -> Icons.Filled.CloudDone to "Remote feed – latest received readings"
        DataSource.REMOTE_DEMO -> Icons.Filled.Science to "Demo mode – online sample data"
        DataSource.CACHE -> Icons.Filled.CloudOff to "Offline – saved readings (may be sample data)"
        DataSource.BUNDLED_MOCK -> Icons.Filled.Science to "Demo mode – bundled sample data"
    }
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = MaterialTheme.shapes.small,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(text, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun LoadingView(modifier: Modifier = Modifier, text: String = "Loading readings…") {
    Column(
        modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
        Spacer(Modifier.size(16.dp))
        Text(text)
    }
}

@Composable
fun MessageView(message: String, modifier: Modifier = Modifier, actionLabel: String? = null, onAction: () -> Unit = {}) {
    Column(
        modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(message, textAlign = TextAlign.Center)
        if (actionLabel != null) {
            Spacer(Modifier.size(16.dp))
            Button(onClick = onAction) { Text(actionLabel) }
        }
    }
}
