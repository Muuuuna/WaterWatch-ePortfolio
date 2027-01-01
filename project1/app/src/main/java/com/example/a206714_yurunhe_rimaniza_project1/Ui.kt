package com.example.a206714_yurunhe_rimaniza_project1

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/* =====================================================================
 * Small building blocks shared by the five screens.
 * Only Card, Text, Row, Column, Spacer and Modifier - the same components
 * used in Lab 3 and Lab 4.
 * ===================================================================== */

/** The coloured label: GOOD / MODERATE / POOR. */
@Composable
fun GradeBadge(grade: Grade) {
    Text(
        text = grade.label,
        color = Color.White,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .background(grade.color, RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

/**
 * The important card: one level, explained.
 * meaning = what it means, risk = what problem can happen, advice = what to do.
 */
@Composable
fun GradeCard(grade: Grade, score: Int? = null) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = grade.color.copy(alpha = 0.12f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GradeBadge(grade)
                Spacer(Modifier.width(10.dp))
                if (score != null) {
                    Text(
                        "WQI $score",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = grade.color
                    )
                } else {
                    Text(
                        grade.range,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = grade.color
                    )
                }
            }
            Text(grade.meaning, style = MaterialTheme.typography.bodyMedium)
            Text(
                "What can go wrong: ${grade.risk}",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                "What to do: ${grade.advice}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = grade.color
            )
        }
    }
}

/** The three levels side by side, so a new user learns the difference at once. */
@Composable
fun GradeLegend() {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                "The three levels",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Grade.entries.forEach { grade ->
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GradeBadge(grade)
                        Spacer(Modifier.width(8.dp))
                        Text(grade.range, style = MaterialTheme.typography.labelLarge)
                    }
                    Text(grade.meaning, style = MaterialTheme.typography.bodySmall)
                    Text(
                        "Risk: ${grade.risk}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/** One record in a list. */
@Composable
fun ReadingRow(reading: WaterReading, onClick: () -> Unit) {
    val grade = Grade.of(reading.score)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "${reading.score}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = grade.color
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(reading.station, style = MaterialTheme.typography.titleMedium)
                Text(
                    "id ${reading.id}   ${dayLabel(reading.time)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (reading.note.isNotEmpty()) {
                    Text(
                        reading.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            GradeBadge(grade)
        }
    }
}

/** A single number with a label, used on the home and summary screens. */
@Composable
fun StatBox(label: String, value: String, valueColor: Color? = null) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = valueColor ?: MaterialTheme.colorScheme.onSurface
            )
            Text(label, style = MaterialTheme.typography.bodySmall)
        }
    }
}

/** A simple bar: how many samples fall into each level. */
@Composable
fun GradeBar(good: Int, moderate: Int, poor: Int) {
    val total = good + moderate + poor
    if (total == 0) {
        Text("No samples yet.", style = MaterialTheme.typography.bodySmall)
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            if (good > 0) {
                Spacer(
                    modifier = Modifier
                        .weight(good.toFloat())
                        .height(14.dp)
                        .background(Grade.GOOD.color, RoundedCornerShape(4.dp))
                )
            }
            if (moderate > 0) {
                Spacer(
                    modifier = Modifier
                        .weight(moderate.toFloat())
                        .height(14.dp)
                        .background(Grade.MODERATE.color, RoundedCornerShape(4.dp))
                )
            }
            if (poor > 0) {
                Spacer(
                    modifier = Modifier
                        .weight(poor.toFloat())
                        .height(14.dp)
                        .background(Grade.POOR.color, RoundedCornerShape(4.dp))
                )
            }
        }
        Text(
            "Good $good   |   Moderate $moderate   |   Poor $poor",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
