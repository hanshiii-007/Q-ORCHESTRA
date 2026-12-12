package com.qorchestra.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

private enum class Destination(val label: String) {
    Workspace("Workspace"),
    ControlRoom("Control Room"),
    CircuitLab("Circuit Lab"),
    Arena("Arena"),
    Results("Results Studio")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { QOrchestraApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QOrchestraApp() {
    var selected by remember { mutableStateOf(Destination.Workspace) }
    var apiStatus by remember { mutableStateOf("Not checked") }
    var problem by remember { mutableStateOf("") }
    var qubits by remember { mutableIntStateOf(2) }
    var isChecking by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    MaterialTheme(colorScheme = darkColorScheme(
        primary = androidx.compose.ui.graphics.Color(0xFF63D6C8),
        secondary = androidx.compose.ui.graphics.Color(0xFF8CB7FF)
    )) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("Q-ORCHESTRA", fontWeight = FontWeight.Bold)
                            Text("Quantum Agent Platform · Phase 1", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    Destination.entries.forEach { destination ->
                        val icon = when (destination) {
                            Destination.Workspace -> Icons.Default.Home
                            Destination.ControlRoom -> Icons.Default.AccountTree
                            Destination.CircuitLab -> Icons.Default.Memory
                            Destination.Arena -> Icons.Default.EmojiEvents
                            Destination.Results -> Icons.Default.Analytics
                        }
                        NavigationBarItem(
                            selected = selected == destination,
                            onClick = { selected = destination },
                            icon = { Icon(icon, contentDescription = destination.label) },
                            label = { Text(destination.label, maxLines = 1) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier.padding(padding).fillMaxSize()
                    .verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (selected) {
                    Destination.Workspace -> {
                        Text("Workspace", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text("Describe the quantum problem you want Q-ORCHESTRA to work on.")
                        OutlinedTextField(
                            value = problem,
                            onValueChange = { problem = it },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 4,
                            label = { Text("Natural-language problem") },
                            placeholder = { Text("Example: Create and simulate a two-qubit Bell state.") }
                        )
                        Text("Number of qubits: $qubits")
                        Slider(value = qubits.toFloat(), onValueChange = { qubits = it.toInt() }, valueRange = 1f..12f, steps = 10)
                        Button(onClick = { selected = Destination.ControlRoom }, enabled = problem.isNotBlank()) {
                            Text("Continue to Control Room")
                        }
                        StatusCard(apiStatus, isChecking) {
                            scope.launch {
                                isChecking = true
                                apiStatus = checkBackend()
                                isChecking = false
                            }
                        }
                    }
                    Destination.ControlRoom -> PlaceholderScreen(
                        "Control Room",
                        "Agent execution, LangGraph state, checkpoints and feedback loops will be implemented in the next milestones."
                    )
                    Destination.CircuitLab -> PlaceholderScreen(
                        "Circuit Lab",
                        "Generated Qiskit circuits, circuit diagrams and Python source will appear here."
                    )
                    Destination.Arena -> PlaceholderScreen(
                        "Optimization Arena",
                        "Candidate A, B, C and D comparisons will appear here using measured circuit metrics."
                    )
                    Destination.Results -> PlaceholderScreen(
                        "Results Studio",
                        "Simulation counts, distributions, validation reports and execution history will appear here."
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusCard(status: String, loading: Boolean, onCheck: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Backend connection", fontWeight = FontWeight.SemiBold)
            Text(status, style = MaterialTheme.typography.bodyMedium)
            Button(onClick = onCheck, enabled = !loading) {
                if (loading) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                else Text("Check API connection")
            }
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String, description: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Card {
            Text(description, modifier = Modifier.padding(18.dp))
        }
        AssistChip(onClick = {}, label = { Text("Planned for upcoming milestone") }, leadingIcon = {
            Icon(Icons.Default.Schedule, contentDescription = null)
        })
    }
}

private suspend fun checkBackend(): String = withContext(Dispatchers.IO) {
    try {
        val connection = (URL(BuildConfig.API_BASE_URL + "health").openConnection() as HttpURLConnection)
        connection.requestMethod = "GET"
        connection.connectTimeout = 5000
        connection.readTimeout = 5000
        val code = connection.responseCode
        connection.disconnect()
        if (code == 200) "Connected successfully (HTTP 200)" else "Backend responded with HTTP $code"
    } catch (exception: Exception) {
        "Connection failed: ${exception.localizedMessage ?: "Check backend URL and network."}"
    }
}
