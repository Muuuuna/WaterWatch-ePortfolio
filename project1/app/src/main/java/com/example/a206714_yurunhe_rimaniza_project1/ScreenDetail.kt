package com.example.a206714_yurunhe_rimaniza_project1

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * SCREEN 4 - Item Detail / Profile.
 *
 * The route carries only the record id; the record itself and the level of its
 * station come from the shared ViewModel.
 */
@Composable //单条记录档案 + 所属站点趋势 + 删除
fun DetailScreen(
    viewModel: ReadingViewModel,
    readingId: Long,
    onAnalysis: (String) -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit
) {
    val reading = viewModel.readingById(readingId)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Reading detail", style = MaterialTheme.typography.headlineMedium)
        Text(
            "readingId = $readingId",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (reading == null) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        "Reading not found.",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "The record may have been deleted.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        } else {
            // ---------- the record ----------
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            reading.station,
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.weight(1f)
                        )
                        GradeBadge(Grade.of(reading.score))
                    }
                    Text(
                        "Water Quality Index: ${reading.score}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        "Record id ${reading.id}   ${dayLabel(reading.time)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (reading.note.isNotEmpty()) {
                        Text("Note: ${reading.note}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            // ---------- what this level means ----------
            val assessment = viewModel.assessmentOf(reading.station)
            if (assessment != null) {
                GradeCard(grade = assessment.grade, score = assessment.score)
                Text(
                    "Station trend: ${assessment.trendText}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = { onAnalysis(reading.station) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Open the analysis for ${reading.station}")
            }

            OutlinedButton(onClick = onDelete, modifier = Modifier.fillMaxWidth()) {
                Text("Delete this record")
            }
        }

        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Back")
        }
    }
}
