package com.example.a206714_yurunhe_rimaniza_project1

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * SCREEN 5 - Summary List.
 *
 * Statistics, the distribution across the three levels, the worst station, the
 * full list, and a plain-text report that can be copied into a document.
 */
@Composable //统计 + 分布条 + 全列表 + 报告文本
fun SummaryScreen(
    viewModel: ReadingViewModel,
    onReading: (Long) -> Unit,
    onBack: () -> Unit
) {
    val summary = viewModel.summary()
    val readings = viewModel.readings

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Summary", style = MaterialTheme.typography.headlineMedium)
        Text(
            "All numbers below are calculated from the same records that the other screens show.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // ---------- statistics ----------
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "${summary.total} samples at ${summary.stations} station(s)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text("Average WQI: ${summary.average}", style = MaterialTheme.typography.bodyMedium)
                GradeBar(summary.good, summary.moderate, summary.poor)
                if (summary.worstStation != null) {
                    Text(
                        "Worst station: ${summary.worstStation} (${summary.worstScore})",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = Grade.of(summary.worstScore ?: 0).color
                    )
                }
            }
        }

        // ---------- the list ----------
        Text("All records", style = MaterialTheme.typography.titleMedium)
        if (readings.isEmpty()) {
            Text("No records yet.", style = MaterialTheme.typography.bodySmall)
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(readings, key = { it.id }) { reading ->
                    ReadingRow(reading = reading, onClick = { onReading(reading.id) })
                }
            }
        }

        // ---------- report ----------
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    "Report text",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Copy this into your assignment or send it to the local authority.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    viewModel.reportText(),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Back")
        }
    }
}
