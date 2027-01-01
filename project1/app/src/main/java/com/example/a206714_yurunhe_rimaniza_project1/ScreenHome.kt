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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * SCREEN 1 - Home Menu.
 *
 * Answers two questions before anything else:
 *   1. what is this app for (problem + solution in four lines),
 *   2. what does the current record look like (numbers + newest graded sample).
 */
@Composable //项目名 + 关键数字 + 为什么用 + 三档图例
fun HomeScreen(
    viewModel: ReadingViewModel,
    onAdd: () -> Unit,
    onAnalysis: () -> Unit,
    onSummary: () -> Unit,
    onReading: (Long) -> Unit
) {
    val summary = viewModel.summary()
    val newest = viewModel.readings.maxByOrNull { it.time }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // ---------- banner (project name is a VSR requirement) ----------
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
                    "Water Watch",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    "SDG 6 - Clean Water and Sanitation",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    "A206714_YURUNHE_RIMANIZA_Project1",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        // ---------- why this app (problem - solution) ----------
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    "Why record a reading?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "A river is used for swimming, fishing and watering crops, but nobody " +
                        "knows whether it is safe today. Official reports are months old and " +
                        "never about your own stream.",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "One reading becomes GOOD, MODERATE or POOR, and the app says what that " +
                        "means, what can go wrong, and what to do next.",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // ---------- the record in three numbers ----------
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Card(modifier = Modifier.weight(1f)) {
                Column(Modifier.padding(12.dp)) {
                    Text(
                        "${summary.total}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text("samples", style = MaterialTheme.typography.bodySmall)
                }
            }
            Card(modifier = Modifier.weight(1f)) {
                Column(Modifier.padding(12.dp)) {
                    Text(
                        "${summary.stations}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text("stations", style = MaterialTheme.typography.bodySmall)
                }
            }
            Card(modifier = Modifier.weight(1f)) {
                Column(Modifier.padding(12.dp)) {
                    Text(
                        "${summary.average}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text("average WQI", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        // ---------- routes ----------
        Button(onClick = onAdd, modifier = Modifier.fillMaxWidth()) {
            Text("+ Record a reading")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onAnalysis, modifier = Modifier.weight(1f)) {
                Text("Analysis")
            }
            OutlinedButton(onClick = onSummary, modifier = Modifier.weight(1f)) {
                Text("Summary")
            }
        }

        // ---------- newest sample, graded ----------
        if (newest != null) {
            Text("Newest sample", style = MaterialTheme.typography.titleMedium)
            val assessment = viewModel.assessmentOf(newest.station)
            if (assessment != null) {
                GradeCard(grade = assessment.grade, score = assessment.score)
            }
            ReadingRow(reading = newest, onClick = { onReading(newest.id) })
        }

        // ---------- the three levels ----------
        GradeLegend()
    }
}
