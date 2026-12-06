package ie.dkit.owlmum.ui.nights

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ie.dkit.owlmum.data.model.ComfortRules
import ie.dkit.owlmum.data.model.NightNote
import ie.dkit.owlmum.data.model.NightSummary
import ie.dkit.owlmum.data.prefs.UserPreferences
import ie.dkit.owlmum.ui.AppViewModelProvider
import ie.dkit.owlmum.ui.components.LoadingView
import ie.dkit.owlmum.ui.components.StatTile
import ie.dkit.owlmum.ui.components.StatusChip
import ie.dkit.owlmum.ui.components.TemperatureChart
import ie.dkit.owlmum.ui.components.color
import ie.dkit.owlmum.ui.components.formatHumidity
import ie.dkit.owlmum.ui.components.formatTemp
import ie.dkit.owlmum.ui.components.longNightFormatter
import ie.dkit.owlmum.ui.components.timeFormatter
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

private val quickNotes = listOf("Woke up", "Bad dream", "Asked for water", "Kicked off blanket", "Slept through")

/** Detail screen used on phones (reached through Navigation with the night date as an argument). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NightDetailScreen(
    night: LocalDate,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NightsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    LaunchedEffect(night) { viewModel.select(night) }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(night.format(longNightFormatter)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        val summary = uiState.selected
        if (summary == null) {
            LoadingView(Modifier.padding(padding))
        } else {
            NightDetailContent(
                summary = summary,
                notes = notes,
                prefs = uiState.prefs,
                onAddNote = { viewModel.addNote(it) },
                onDeleteNote = { viewModel.deleteNote(it) },
                modifier = Modifier.padding(padding)
            )
        }
    }
}

/** Shared by the phone detail screen and the tablet list-detail layout. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NightDetailContent(
    summary: NightSummary,
    notes: List<NightNote>,
    prefs: UserPreferences,
    onAddNote: (String) -> Unit,
    onDeleteNote: (NightNote) -> Unit,
    modifier: Modifier = Modifier
) {
    var noteText by rememberSaveable(summary.night) { mutableStateOf("") }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    summary.night.format(longNightFormatter),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                StatusChip(summary.status)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile(Icons.Filled.Thermostat, "Average", formatTemp(summary.avgTempC, prefs.useFahrenheit), Modifier.weight(1f))
                StatTile(Icons.Filled.Thermostat, "Min / Max",
                    "${formatTemp(summary.minTempC, prefs.useFahrenheit)}\n${formatTemp(summary.maxTempC, prefs.useFahrenheit)}",
                    Modifier.weight(1f))
                StatTile(Icons.Filled.WaterDrop, "Humidity", formatHumidity(summary.avgHumidity), Modifier.weight(1f))
            }
        }
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Temperature", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    TemperatureChart(
                        summary.readings, prefs.minComfortC, prefs.maxComfortC,
                        Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                    )
                }
            }
        }

        // ---- Parent notes (Room database) ----
        item {
          Column {
            Text("Night notes", style = MaterialTheme.typography.titleMedium)
            Row(
                Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickNotes.forEach { q ->
                    AssistChip(onClick = { onAddNote(q) }, label = { Text(q) })
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Write a note") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        onAddNote(noteText)
                        noteText = ""
                    }),
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        onAddNote(noteText)
                        noteText = ""
                    },
                    enabled = noteText.isNotBlank()
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add note")
                }
            }
          }
        }
        if (notes.isEmpty()) {
            item {
                Text(
                    "No notes for this night yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        items(notes, key = { "note-${it.id}" }) { note ->
            Card(Modifier.animateItem()) {
                Row(Modifier.padding(start = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(note.text, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            Instant.ofEpochMilli(note.createdAt).atZone(ZoneId.systemDefault())
                                .toLocalTime().format(timeFormatter),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    IconButton(onClick = { onDeleteNote(note) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete note")
                    }
                }
            }
        }

        // ---- All readings of the night ----
        item {
            Text(
                "All readings",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        items(summary.readings, key = { "reading-${it.id}" }) { r ->
            val status = ComfortRules.evaluate(r.temperatureC, r.humidity, prefs.minComfortC, prefs.maxComfortC)
            Column {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(10.dp)
                            .background(status.color(), CircleShape)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(r.time.format(timeFormatter), modifier = Modifier.weight(1f))
                    Text(formatTemp(r.temperatureC, prefs.useFahrenheit), modifier = Modifier.weight(1f))
                    Text(formatHumidity(r.humidity))
                }
                HorizontalDivider()
            }
        }
    }
}
