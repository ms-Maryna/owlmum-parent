package ie.dkit.owlmum.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ie.dkit.owlmum.data.OwlMumConfig
import ie.dkit.owlmum.ui.AppViewModelProvider
import ie.dkit.owlmum.ui.components.formatTemp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()

    // Local editing state, initialised from DataStore values
    var name by remember(prefs.childName) { mutableStateOf(prefs.childName) }
    var range by remember(prefs.minComfortC, prefs.maxComfortC) {
        mutableStateOf(prefs.minComfortC..prefs.maxComfortC)
    }
    var feedUrl by remember(prefs.feedUrl) { mutableStateOf(prefs.feedUrl) }

    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text("Settings") }) }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .widthIn(max = 640.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SettingsSection("Child") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Child's name") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = { viewModel.setChildName(name) },
                        modifier = Modifier.padding(start = 8.dp)
                    ) { Text("Save") }
                }
            }

            SettingsSection("Comfort range") {
                Text(
                    "${formatTemp(range.start.toDouble(), prefs.useFahrenheit)} – " +
                        formatTemp(range.endInclusive.toDouble(), prefs.useFahrenheit),
                    style = MaterialTheme.typography.titleMedium
                )
                RangeSlider(
                    value = range,
                    onValueChange = { range = it },
                    valueRange = 12f..26f,
                    steps = 27,
                    onValueChangeFinished = { viewModel.setComfortRange(range) }
                )
                Text(
                    "Default demonstration range: 16–20 °C and 40–60% humidity. Adjust temperature limits for your own monitoring needs.",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            SettingsSection("Display") {
                SwitchRow("Show temperature in °F", prefs.useFahrenheit) { viewModel.setUseFahrenheit(it) }
                SwitchRow("Always use night (dark) theme", prefs.darkMode) { viewModel.setDarkMode(it) }
            }

            SettingsSection("OwlMum device feed") {
                Text(
                    "Enter the JSON URL of your OwlMum Raspberry Pi, or use the demo feed.",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = feedUrl,
                    onValueChange = { feedUrl = it },
                    label = { Text("Feed URL") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { viewModel.saveFeedUrlAndReload(feedUrl) }) { Text("Save & reload") }
                    OutlinedButton(onClick = {
                        feedUrl = OwlMumConfig.DEFAULT_FEED_URL
                        viewModel.saveFeedUrlAndReload(OwlMumConfig.DEFAULT_FEED_URL)
                    }) { Text("Use demo feed") }
                }
                AnimatedVisibility(visible = viewModel.feedMessage != null) {
                    Text(viewModel.feedMessage.orEmpty(), color = MaterialTheme.colorScheme.primary)
                }
            }

            SettingsSection("About") {
                Text(
                    "OwlMum Parent 1.0 – companion app for the OwlMum camera-free night monitor " +
                        "(Raspberry Pi 5 + DHT22 sensor). Settings are stored with DataStore, " +
                        "readings and notes with Room."
                )
            }
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            content()
        }
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
