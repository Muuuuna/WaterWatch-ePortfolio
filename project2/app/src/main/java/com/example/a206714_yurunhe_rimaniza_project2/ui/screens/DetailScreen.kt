package com.example.a206714_yurunhe_rimaniza_project2.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.a206714_yurunhe_rimaniza_project2.model.Grade
import com.example.a206714_yurunhe_rimaniza_project2.ui.GradeCard
import com.example.a206714_yurunhe_rimaniza_project2.ui.WaterViewModel
import com.example.a206714_yurunhe_rimaniza_project2.ui.theme.Amber
import com.example.a206714_yurunhe_rimaniza_project2.ui.theme.Cyan
import com.example.a206714_yurunhe_rimaniza_project2.ui.theme.PageBg
import java.io.File
import java.util.Locale

/** Screen 5: one reading in detail (photo, note, GPS, share, delete). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(vm: WaterViewModel, id: Long, onBack: () -> Unit) {
    val readings by vm.readings.collectAsState()
    val reading = readings.firstOrNull { it.id == id }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reading detail", fontWeight = FontWeight.Bold) },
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
        if (reading == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PageBg)
                    .padding(padding)
                    .padding(20.dp)
            ) {
                Text("Reading not found. It may have been deleted.", style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(10.dp))
                OutlinedButton(onClick = onBack, shape = RoundedCornerShape(14.dp)) { Text("Go back") }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PageBg)
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = reading.station,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = formatDate(reading.createdAt),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                GradeCard(grade = Grade.of(reading.score), score = reading.score)

                reading.photoPath?.let { path ->
                    val file = File(path)
                    if (file.exists()) {
                        Card(shape = RoundedCornerShape(18.dp)) {
                            AsyncImage(
                                model = file,
                                contentDescription = "Reading photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                                    .clip(RoundedCornerShape(18.dp))
                            )
                        }
                    }
                }

                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Details", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (reading.note.isBlank()) "No notes." else "Note: ${reading.note}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (reading.latitude != null && reading.longitude != null) {
                            Text(
                                text = "GPS: %.5f, %.5f".format(Locale.US, reading.latitude, reading.longitude),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        if (reading.temperatureC != null || reading.rainMm != null) {
                            Text(
                                text = "Weather at that time: %.1f\u00B0C, rain %.1f mm".format(
                                    Locale.US,
                                    reading.temperatureC ?: 0.0,
                                    reading.rainMm ?: 0.0
                                ),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Text(
                            text = if (reading.shared) "Shared to the community board \u2713"
                            else "Not shared yet",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (reading.shared) MaterialTheme.colorScheme.tertiary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (!reading.shared) {
                    Button(
                        onClick = { vm.shareReading(reading) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Color.White)
                    ) { Text("Share to the community board", fontWeight = FontWeight.Bold) }
                }

                OutlinedButton(
                    onClick = {
                        vm.deleteReading(reading)
                        onBack()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete this reading") }

                Spacer(Modifier.height(6.dp))
            }
        }
    }
}
