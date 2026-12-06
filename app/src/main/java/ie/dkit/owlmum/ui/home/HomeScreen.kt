package ie.dkit.owlmum.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ie.dkit.owlmum.ui.AppViewModelProvider
import ie.dkit.owlmum.ui.components.LoadingView
import ie.dkit.owlmum.ui.components.MessageView
import ie.dkit.owlmum.ui.components.OwlMascot
import ie.dkit.owlmum.ui.components.SourceBanner
import ie.dkit.owlmum.ui.components.StatTile
import ie.dkit.owlmum.ui.components.StatusChip
import ie.dkit.owlmum.ui.components.TemperatureChart
import ie.dkit.owlmum.ui.components.formatHumidity
import ie.dkit.owlmum.ui.components.formatTemp
import ie.dkit.owlmum.ui.components.message
import ie.dkit.owlmum.ui.components.timeFormatter
import java.time.LocalDate

private enum class HomeScreenState { LOADING, EMPTY, CONTENT }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onOpenNight: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("OwlMum Parent", fontWeight = FontWeight.SemiBold) },
                actions = {
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh readings")
                    }
                }
            )
        }
    ) { padding ->
        val screenState = when {
            uiState.latest != null -> HomeScreenState.CONTENT
            uiState.isRefreshing -> HomeScreenState.LOADING
            else -> HomeScreenState.EMPTY
        }
        Column(Modifier.padding(padding)) {
            AnimatedVisibility(visible = uiState.isRefreshing && uiState.latest != null) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
            }
            Crossfade(targetState = screenState, label = "homeState") { state ->
                when (state) {
                    HomeScreenState.LOADING -> LoadingView()
                    HomeScreenState.EMPTY -> MessageView(
                        message = "No readings yet. Check the feed URL in Settings.",
                        actionLabel = "Try again",
                        onAction = { viewModel.refresh() }
                    )
                    HomeScreenState.CONTENT -> HomeContent(uiState, onOpenNight)
                }
            }
        }
    }
}

@Composable
private fun HomeContent(uiState: HomeUiState, onOpenNight: (LocalDate) -> Unit) {
    val latest = uiState.latest ?: return
    val prefs = uiState.prefs

    // Adapting for screen sizes: side-by-side layout on wide screens (tablet / landscape)
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth > 600.dp
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("NURSERY MONITORING", style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Your nursery", style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold)
            SourceBanner(uiState.source)
            if (wide) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    StatusHeroCard(uiState, Modifier.weight(1f))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        StatsRow(uiState)
                        NightChartCard(uiState, onOpenNight)
                    }
                }
            } else {
                StatusHeroCard(uiState, Modifier.fillMaxWidth())
                StatsRow(uiState)
                NightChartCard(uiState, onOpenNight)
            }
            Text(
                "Last reading: ${latest.time.toLocalDate()} at ${latest.time.format(timeFormatter)} · comfort range " +
                    "${formatTemp(prefs.minComfortC.toDouble(), prefs.useFahrenheit)} – " +
                    formatTemp(prefs.maxComfortC.toDouble(), prefs.useFahrenheit),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StatusHeroCard(uiState: HomeUiState, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.animateContentSize(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("ROOM CONDITIONS", style = MaterialTheme.typography.labelMedium)
                Text("${uiState.prefs.childName}'s room", style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold)
                StatusChip(uiState.status)
                Text(uiState.status.message(uiState.prefs.childName), style = MaterialTheme.typography.bodyMedium)
            }
            // Retain the animated brand mark, without a large cartoon or decorative text.
            OwlMascot(uiState.status, Modifier.size(64.dp))
        }
    }
}

@Composable
private fun StatsRow(uiState: HomeUiState) {
    val latest = uiState.latest ?: return
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        StatTile(
            icon = Icons.Filled.Thermostat,
            label = "Temperature",
            value = formatTemp(latest.temperatureC, uiState.prefs.useFahrenheit),
            modifier = Modifier.weight(1f)
        )
        StatTile(
            icon = Icons.Filled.WaterDrop,
            label = "Humidity",
            value = formatHumidity(latest.humidity),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun NightChartCard(uiState: HomeUiState, onOpenNight: (LocalDate) -> Unit) {
    val latest = uiState.latest ?: return
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Temperature through the night", style = MaterialTheme.typography.titleMedium)
            Text(
                "Green band = comfort range",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            TemperatureChart(
                readings = uiState.tonight,
                minComfortC = uiState.prefs.minComfortC,
                maxComfortC = uiState.prefs.maxComfortC,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            )
            Spacer(Modifier.height(12.dp))
            FilledTonalButton(onClick = { onOpenNight(latest.night) }) {
                Text("See full night & notes")
            }
        }
    }
}
