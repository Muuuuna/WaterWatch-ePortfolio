package com.example.a206714_yurunhe_lab5.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a206714_yurunhe_lab5.data.ReadingEntity

/* =====================================================================
 * Lab 5 - the four screens now read their data from the ROOM database
 * (through the ViewModel), instead of from an in-memory list.
 * ===================================================================== */

@Composable
fun HomeScreen(
    viewModel: ReadingViewModel,
    onAddClick: () -> Unit,
    onSummaryClick: () -> Unit,
    onReadingClick: (Int) -> Unit
) {
    // collectAsState() turns the StateFlow from the ViewModel into a Compose state:
    // when a row is inserted, the Flow emits, the state changes, the UI recomposes.
    val readings by viewModel.readings.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Water Watch",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    text = "SDG 6 - Clean Water and Sanitation",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    text = "A206714  |  Lab 5  |  Room",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        Text(
            text = "Saved Readings (${readings.size})",
            style = MaterialTheme.typography.titleLarge
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(onClick = onAddClick, modifier = Modifier.weight(1f)) {
                Text("+ Add reading")
            }
            OutlinedButton(onClick = onSummaryClick, modifier = Modifier.weight(1f)) {
                Text("Summary")
            }
        }

        Text(
            text = "These rows come from the Room database, so they are still here after " +
                "the app is closed and reopened.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(readings, key = { it.id }) { reading ->
                ReadingRow(reading = reading, onClick = { onReadingClick(reading.id) })
            }
        }
    }
}

@Composable
fun ReadingRow(reading: ReadingEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = reading.place, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "WQI: ${reading.score}   ·   row id = ${reading.id}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = reading.status,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = statusColor(reading.status)
            )
        }
    }
}

@Composable
fun statusColor(status: String): Color = when (status) {
    "Poor" -> MaterialTheme.colorScheme.error
    "Moderate" -> MaterialTheme.colorScheme.tertiary
    else -> MaterialTheme.colorScheme.primary
}

@Composable
fun AddReadingScreen(
    viewModel: ReadingViewModel,
    onSaved: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Add a reading", style = MaterialTheme.typography.headlineMedium)

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("Where does this row go?", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "The three fields become the three columns of the readings table: " +
                        "place, score and note. The id is generated by SQLite.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        OutlinedTextField(
            value = viewModel.draftPlace,
            onValueChange = { viewModel.draftPlace = it },
            label = { Text("Station name") },
            supportingText = { Text("Example: Sungai Muar") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = viewModel.draftScore,
            onValueChange = { viewModel.draftScore = it },
            label = { Text("Water Quality Index (0 - 100)") },
            supportingText = { Text("0 - 100. Good >= 80, Moderate 50-79, Poor < 50") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = viewModel.draftNote,
            onValueChange = { viewModel.draftNote = it },
            label = { Text("Note (optional)") },
            modifier = Modifier.fillMaxWidth()
        )

        if (viewModel.error.isNotBlank()) {
            Text(
                text = viewModel.error,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Button(
            onClick = { viewModel.saveDraft(onDone = onSaved) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save to database")
        }
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Back to list")
        }
    }
}

@Composable
fun DetailScreen(
    viewModel: ReadingViewModel,
    readingId: Int,
    onBack: () -> Unit
) {
    val readings by viewModel.readings.collectAsState()
    val reading = readings.firstOrNull { it.id == readingId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Reading detail", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "route argument readingId = $readingId (it is the primary key in the table)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (reading == null) {
            Text("Reading not found.", color = MaterialTheme.colorScheme.error)
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = reading.place, style = MaterialTheme.typography.titleLarge)
                    Text("Water Quality Index: ${reading.score}")
                    Text(
                        text = "Status: ${reading.status}",
                        fontWeight = FontWeight.Bold,
                        color = statusColor(reading.status)
                    )
                    if (reading.note.isNotBlank()) {
                        Text(
                            text = "Note: ${reading.note}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Table: readings   |   row id: ${reading.id}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedButton(
                onClick = { viewModel.delete(reading) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Delete this row")
            }
        }

        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Back to list")
        }
    }
}

@Composable
fun SummaryScreen(
    viewModel: ReadingViewModel,
    onBack: () -> Unit
) {
    val readings by viewModel.readings.collectAsState()
    val total = readings.size
    val average = if (total == 0) 0 else readings.sumOf { it.score } / total

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Summary", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "$total rows, average index $average",
            style = MaterialTheme.typography.bodyLarge
        )
        Text(
            text = "Because the data comes from a Flow, this screen updates itself as soon " +
                "as a row is inserted or deleted.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Button(onClick = { viewModel.clearAll() }, modifier = Modifier.fillMaxWidth()) {
            Text("Clear all rows")
        }
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Back to list")
        }
    }
}
