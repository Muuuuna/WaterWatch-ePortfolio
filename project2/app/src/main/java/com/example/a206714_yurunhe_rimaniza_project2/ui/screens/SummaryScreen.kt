package com.example.a206714_yurunhe_rimaniza_project2.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a206714_yurunhe_rimaniza_project2.data.ReadingEntity
import com.example.a206714_yurunhe_rimaniza_project2.model.Grade
import com.example.a206714_yurunhe_rimaniza_project2.ui.GradeBadge
import com.example.a206714_yurunhe_rimaniza_project2.ui.StatBox
import com.example.a206714_yurunhe_rimaniza_project2.ui.WaterViewModel
import com.example.a206714_yurunhe_rimaniza_project2.ui.theme.Cyan
import com.example.a206714_yurunhe_rimaniza_project2.ui.theme.PageBg
import com.example.a206714_yurunhe_rimaniza_project2.ui.theme.gradeColor

/** Screen 6: summary of all personal readings + a plain-text report. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummaryScreen(
    vm: WaterViewModel,
    onBack: () -> Unit,
    onDetail: (Long) -> Unit,
    onCommunity: () -> Unit
) {
    val readings by vm.readings.collectAsState()
    var filter by remember { mutableStateOf<Grade?>(null) }
    val filtered = if (filter == null) readings else readings.filter { Grade.of(it.score) == filter }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Summary", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Cyan,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(PageBg)
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val total = readings.size
            val stations = readings.map { it.station.lowercase() }.distinct().size
            val average = if (total == 0) 0 else readings.sumOf { it.score } / total
            val good = readings.count { Grade.of(it.score) == Grade.GOOD }
            val moderate = readings.count { Grade.of(it.score) == Grade.MODERATE }
            val poor = readings.count { Grade.of(it.score) == Grade.POOR }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatBox(value = total.toString(), label = "Samples", modifier = Modifier.weight(1f), tint = Cyan)
                    StatBox(value = stations.toString(), label = "Stations", modifier = Modifier.weight(1f), tint = Cyan)
                    StatBox(value = average.toString(), label = "Avg score", modifier = Modifier.weight(1f), tint = Cyan)
                }
            }

            // distribution
            item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Distribution", style = MaterialTheme.typography.titleMedium)
                        listOf(
                            Grade.GOOD to good,
                            Grade.MODERATE to moderate,
                            Grade.POOR to poor
                        ).forEach { (grade, count) ->
                            val fraction = if (total == 0) 0f else count.toFloat() / total
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(grade.label, modifier = Modifier.width(76.dp), style = MaterialTheme.typography.bodySmall)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(14.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(Color(0xFFECEFF1))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(fraction)
                                            .height(14.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(gradeColor(grade))
                                    )
                                }
                                Text("$count", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = onCommunity,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Color.White)
                ) { Text("Open the community board", fontWeight = FontWeight.Bold) }
            }

            // report text
            item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F7FA))) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Report text",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFF006064)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = buildReport(readings),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF004D40)
                        )
                    }
                }
            }

            item {
                Text("All readings (${filtered.size})", style = MaterialTheme.typography.titleMedium)
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val options = listOf(null, Grade.GOOD, Grade.MODERATE, Grade.POOR)
                    items(options.size) { i ->
                        val g = options[i]
                        FilterChip(
                            selected = filter == g,
                            onClick = { filter = g },
                            label = { Text(g?.label ?: "All") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Cyan,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            items(filtered.size) { index ->
                val r = filtered[index]
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onDetail(r.id) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(r.station, style = MaterialTheme.typography.titleSmall)
                            Text(formatDate(r.createdAt), style = MaterialTheme.typography.bodySmall)
                            if (r.shared) {
                                Text(
                                    text = "shared",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${r.score}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            GradeBadge(grade = Grade.of(r.score))
                        }
                    }
                }
            }

            if (readings.isEmpty()) {
                item {
                    Text(
                        text = "No readings yet. Add one from the home screen.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            } else if (filtered.isEmpty()) {
                item {
                    Text(
                        text = "No readings in this level.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}

private fun buildReport(readings: List<ReadingEntity>): String {
    if (readings.isEmpty()) return "No samples recorded yet."
    val total = readings.size
    val stations = readings.map { it.station }.distinct().sorted()
    val average = readings.sumOf { it.score } / total
    val good = readings.count { Grade.of(it.score) == Grade.GOOD }
    val moderate = readings.count { Grade.of(it.score) == Grade.MODERATE }
    val poor = readings.count { Grade.of(it.score) == Grade.POOR }
    val worst = readings.minByOrNull { it.score }
    val sb = StringBuilder()
    sb.append("Water Watch \u2014 SDG 6 water quality report\n")
    sb.append("Samples: $total across ${stations.size} station(s): ${stations.joinToString(", ")}\n")
    sb.append("Average score: $average / 100\n")
    sb.append("Levels: GOOD $good, MODERATE $moderate, POOR $poor\n")
    if (worst != null) {
        sb.append("Lowest reading: ${worst.score} at ${worst.station} (${Grade.of(worst.score).label})\n")
    }
    sb.append("Thresholds: 80 = GOOD, 50 = MODERATE, below 50 = POOR.\n")
    sb.append("This report was generated from readings stored on the device (Room).")
    return sb.toString()
}
