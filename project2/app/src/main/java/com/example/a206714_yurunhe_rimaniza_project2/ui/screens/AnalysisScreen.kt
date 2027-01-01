package com.example.a206714_yurunhe_rimaniza_project2.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a206714_yurunhe_rimaniza_project2.model.Grade
import com.example.a206714_yurunhe_rimaniza_project2.ui.GradeBadge
import com.example.a206714_yurunhe_rimaniza_project2.ui.GradeCard
import com.example.a206714_yurunhe_rimaniza_project2.ui.WaterViewModel
import com.example.a206714_yurunhe_rimaniza_project2.ui.theme.Cyan
import com.example.a206714_yurunhe_rimaniza_project2.ui.theme.PageBg
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Screen 4: analysis of the newest reading at a station. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalysisScreen(vm: WaterViewModel, onBack: () -> Unit) {
    val readings by vm.readings.collectAsState()
    val stations = readings.map { it.station }.distinct().sorted()
    var selected by remember { mutableStateOf<String?>(null) }
    val station = selected ?: stations.firstOrNull()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Analysis", fontWeight = FontWeight.Bold) },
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
            if (readings.isEmpty() || station == null) {
                item {
                    Text(
                        text = "No readings yet. Add a reading first, then come back here.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            } else {
                item {
                    Text(
                        text = "Station",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(stations.size) { i ->
                            val name = stations[i]
                            FilterChip(
                                selected = name == station,
                                onClick = { selected = name },
                                label = { Text(name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Cyan,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }

                val samples = readings.filter { it.station == station }.sortedByDescending { it.createdAt }
                val latest = samples.first()
                val previous = samples.getOrNull(1)
                val grade = Grade.of(latest.score)

                item {
                    GradeCard(grade = grade, score = latest.score)
                }

                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Compared with the previous sample", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(6.dp))
                            if (previous == null) {
                                Text(
                                    text = "This is the first sample at $station. Take a second reading to see a trend.",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            } else {
                                val diff = latest.score - previous.score
                                val trend = when {
                                    diff > 0 -> "Improved by $diff points"
                                    diff < 0 -> "Worse by ${-diff} points"
                                    else -> "Unchanged"
                                }
                                Text(
                                    text = "$trend  (${previous.score} \u2192 ${latest.score})",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (diff >= 0) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = "Previous sample: ${formatDate(previous.createdAt)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            val gap = when (grade) {
                                Grade.GOOD -> null
                                Grade.MODERATE -> 80 - latest.score
                                Grade.POOR -> 50 - latest.score
                            }
                            Text(
                                text = if (gap == null) "Already in the GOOD level." else
                                    "$gap more points to reach the next level.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F7FA))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "How this was calculated",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF006064)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "\u2022 80 - 100  \u2192  GOOD\n\u2022 50 - 79   \u2192  MODERATE\n" +
                                    "\u2022 0 - 49    \u2192  POOR\n\nThese two thresholds (80 and 50) live in one " +
                                    "place: Grade.of(score). Every screen reads the wording from the same enum, so " +
                                    "the label, the meaning, the risk and the advice can never disagree.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF004D40)
                            )
                        }
                    }
                }

                item {
                    Text("Samples at $station (${samples.size})", style = MaterialTheme.typography.titleMedium)
                }
                items(samples.size) { index ->
                    val item = samples[index]
                    Card(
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
                                Text(formatDate(item.createdAt), style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = "Score ${item.score}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            GradeBadge(grade = Grade.of(item.score))
                        }
                    }
                }
            }
        }
    }
}

fun formatDate(millis: Long): String =
    SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(millis))
