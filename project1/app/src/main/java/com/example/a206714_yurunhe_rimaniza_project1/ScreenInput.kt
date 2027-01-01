package com.example.a206714_yurunhe_rimaniza_project1

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * SCREEN 2 - Form Input.
 *
 * The user types a station, a score and a note. While typing, the app already
 * shows which level that score belongs to, so the difference between the three
 * levels is visible before anything is saved.
 */
@Composable //输入并实时预览会评为哪一档
fun InputScreen(
    viewModel: ReadingViewModel,
    onSaved: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Record a reading", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Use the same station name to build a history for that station.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = viewModel.draftStation,
            onValueChange = {
                viewModel.draftStation = it
                viewModel.clearError()
            },
            label = { Text("Station name") },
            supportingText = { Text("Example: Sungai Langat") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = viewModel.draftScore,
            onValueChange = {
                viewModel.draftScore = it
                viewModel.clearError()
            },
            label = { Text("Water Quality Index (0 - 100)") },
            supportingText = { Text("80 and above Good  |  50-79 Moderate  |  below 50 Poor") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = viewModel.draftNote,
            onValueChange = { viewModel.draftNote = it },
            label = { Text("Note (optional)") },
            supportingText = { Text("What you saw: colour, smell, rubbish") },
            modifier = Modifier.fillMaxWidth()
        )

        // ---------- live preview: the level and its meaning before saving ----------
        val preview = viewModel.draftScore.trim().toIntOrNull()
        if (preview != null && preview in 0..100) {
            val grade = Grade.of(preview)
            Text("This reading will be graded:", style = MaterialTheme.typography.titleMedium)
            GradeCard(grade = grade, score = preview)
        }

        if (viewModel.error.isNotEmpty()) {
            Text(
                viewModel.error,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Button(
            onClick = { if (viewModel.saveDraft()) onSaved() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save reading")
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) {
                Text("Back")
            }
            Spacer(Modifier.width(8.dp))
        }
    }
}
