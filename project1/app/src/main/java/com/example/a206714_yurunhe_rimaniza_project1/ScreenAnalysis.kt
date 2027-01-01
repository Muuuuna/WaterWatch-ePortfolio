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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * SCREEN 3 - Calculation / Processing.
 *
 * This screen is the answer to "where is the calculation?": it shows the level
 * of the newest sample at a station, the change against the previous sample, how
 * many points are missing to reach the next level, and the rule used.
 */
@Composable //档位 + 与上一条对比 + 还差几分 + 规则原文
fun AnalysisScreen(
    viewModel: ReadingViewModel,
    onReading: (Long) -> Unit,
    onBack: () -> Unit
) {
    val station = viewModel.analysisStation()
    val stations = viewModel.allStations()
    val history = if (station.isEmpty()) emptyList() else viewModel.readings.historyOf(station)
    val assessment = assess(history)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Analysis", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Choose a station. The app grades its newest sample and compares it with older ones.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // ---------- choose station ----------
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            stations.forEach { name ->
                if (name == station) {
                    OutlinedButton(onClick = { viewModel.selectStation(name) }) {
                        Text("[$name]")
                    }
                } else {
                    OutlinedButton(onClick = { viewModel.selectStation(name) }) {
                        Text(name)
                    }
                }
            }
        }

        if (assessment == null) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("No sample recorded for this station yet.")
                }
            }
        } else {
            // the level, with its meaning, risk and advice
            GradeCard(grade = assessment.grade, score = assessment.score)

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        "Compared with the previous sample",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(assessment.trendText, style = MaterialTheme.typography.bodyMedium)
                    if (assessment.previousScore != null) {
                        Text(
                            "Previous score: ${assessment.previousScore}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Text(
                        "Samples at this station: ${assessment.samples}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (assessment.toNextBand != null) {
                        Text(
                            "${assessment.toNextBand} more points to reach the next level",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = assessment.grade.color
                        )
                    }
                }
            }

            // the samples behind the result
            Text("Samples behind this result", style = MaterialTheme.typography.titleMedium)
            history.reversed().forEach { reading ->
                ReadingRow(reading = reading, onClick = { onReading(reading.id) })
            }

            // the rule, written out
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("How this was calculated", style = MaterialTheme.typography.titleMedium)
                    Text("80 and above  ->  GOOD", style = MaterialTheme.typography.bodySmall)
                    Text("50 to 79      ->  MODERATE", style = MaterialTheme.typography.bodySmall)
                    Text("below 50       ->  POOR", style = MaterialTheme.typography.bodySmall)
                    Text(
                        "Change is the newest score minus the previous score at the same station. " +
                            "A difference smaller than 3 points is reported as stable.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Back")
        }
    }
}
