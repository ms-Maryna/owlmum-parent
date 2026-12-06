package ie.dkit.owlmum.ui.nights

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ie.dkit.owlmum.data.model.NightSummary
import ie.dkit.owlmum.data.prefs.UserPreferences
import ie.dkit.owlmum.ui.AppViewModelProvider
import ie.dkit.owlmum.ui.components.LoadingView
import ie.dkit.owlmum.ui.components.MessageView
import ie.dkit.owlmum.ui.components.StatusChip
import ie.dkit.owlmum.ui.components.TemperatureChart
import ie.dkit.owlmum.ui.components.formatHumidity
import ie.dkit.owlmum.ui.components.formatTemp
import ie.dkit.owlmum.ui.components.nightFormatter
import java.time.LocalDate

/**
 * Night history. Compact screens: list -> tap -> detail screen (navigation).
 * Expanded screens (tablets): list-detail layout side by side.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NightsScreen(
    windowWidth: WindowWidthSizeClass,
    onNightClick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NightsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val isExpanded = windowWidth == WindowWidthSizeClass.Expanded

    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text("Night history") }) }
    ) { padding ->
        when {
            !uiState.isLoaded -> LoadingView(Modifier.padding(padding))
            uiState.nights.isEmpty() -> MessageView(
                "No nights recorded yet. Open the Home tab to load data.",
                Modifier.padding(padding)
            )
            isExpanded -> {
                LaunchedEffect(uiState.nights) {
                    if (uiState.selectedNight == null) viewModel.select(uiState.nights.first().night)
                }
                Row(Modifier.padding(padding)) {
                    NightsList(
                        nights = uiState.nights,
                        prefs = uiState.prefs,
                        selectedNight = uiState.selectedNight,
                        onNightClick = { viewModel.select(it) },
                        modifier = Modifier.weight(1f)
                    )
                    VerticalDivider()
                    uiState.selected?.let { summary ->
                        NightDetailContent(
                            summary = summary,
                            notes = notes,
                            prefs = uiState.prefs,
                            onAddNote = { viewModel.addNote(it) },
                            onDeleteNote = { viewModel.deleteNote(it) },
                            modifier = Modifier
                                .weight(1.4f)
                                .fillMaxHeight()
                        )
                    }
                }
            }
            else -> NightsList(
                nights = uiState.nights,
                prefs = uiState.prefs,
                selectedNight = null,
                onNightClick = onNightClick,
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@Composable
private fun NightsList(
    nights: List<NightSummary>,
    prefs: UserPreferences,
    selectedNight: LocalDate?,
    onNightClick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(nights, key = { it.night.toString() }) { night ->
            NightCard(
                summary = night,
                prefs = prefs,
                selected = night.night == selectedNight,
                onClick = { onNightClick(night.night) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NightCard(
    summary: NightSummary,
    prefs: UserPreferences,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        summary.night.format(nightFormatter),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "${formatTemp(summary.minTempC, prefs.useFahrenheit)} – " +
                            "${formatTemp(summary.maxTempC, prefs.useFahrenheit)} · " +
                            "humidity ${formatHumidity(summary.avgHumidity)}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                StatusChip(summary.status)
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = if (expanded) "Show less" else "Show more"
                    )
                }
            }
            AnimatedVisibility(visible = expanded) {
                Column {
                    Spacer(Modifier.height(8.dp))
                    TemperatureChart(
                        readings = summary.readings,
                        minComfortC = prefs.minComfortC,
                        maxComfortC = prefs.maxComfortC,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "${summary.readings.size} readings · ${summary.outOfRangeCount} out of range · " +
                            "${summary.noteCount} note(s)",
                        style = MaterialTheme.typography.bodySmall
                    )
                    TextButton(onClick = onClick) { Text("Open night") }
                }
            }
        }
    }
}
