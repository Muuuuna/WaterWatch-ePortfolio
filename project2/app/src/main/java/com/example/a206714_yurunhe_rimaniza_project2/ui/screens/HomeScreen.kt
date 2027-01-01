package com.example.a206714_yurunhe_rimaniza_project2.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.a206714_yurunhe_rimaniza_project2.model.Grade
import com.example.a206714_yurunhe_rimaniza_project2.ui.GradeLegend
import com.example.a206714_yurunhe_rimaniza_project2.ui.StatBox
import com.example.a206714_yurunhe_rimaniza_project2.ui.WaterViewModel
import com.example.a206714_yurunhe_rimaniza_project2.ui.theme.Amber
import com.example.a206714_yurunhe_rimaniza_project2.ui.theme.Cyan
import com.example.a206714_yurunhe_rimaniza_project2.ui.theme.PageBg
import com.example.a206714_yurunhe_rimaniza_project2.util.LocationHelper
import java.util.Locale

/** Screen 2: dashboard. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    vm: WaterViewModel,
    onInput: () -> Unit,
    onAnalysis: () -> Unit,
    onSummary: () -> Unit,
    onCommunity: () -> Unit,
    onProfile: () -> Unit
) {
    val user by vm.user.collectAsState()
    val readings by vm.readings.collectAsState()
    val weather by vm.weather.collectAsState()
    val loading by vm.weatherLoading.collectAsState()
    val context = LocalContext.current

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            LocationHelper.requestSingle(
                context = context,
                onResult = { lat, lon -> vm.loadWeather(lat, lon) },
                onError = { vm.showMessage(it) }
            )
        } else {
            vm.showMessage("Location permission is needed for GPS and live weather.")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Water Watch", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Cyan,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                actions = {
                    IconButton(onClick = onProfile) {
                        Icon(Icons.Default.Person, contentDescription = "Profile")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(PageBg)
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // -------- greeting
            item {
                Column {
                    Text(
                        text = "Hello, ${user?.name ?: "friend"} \uD83D\uDC4B",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "SDG 6 \u00b7 Clean water and sanitation",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // -------- live weather (GPS + REST API)
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Live conditions (GPS + API)",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Open-Meteo weather at your location",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = { locationLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)) },
                                enabled = !loading,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Amber, contentColor = Color(0xFF3E2723))
                            ) {
                                Text(if (loading) "Loading..." else "Use GPS")
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        if (weather == null) {
                            Text(
                                text = "Tap \u201cUse GPS\u201d to read the location sensor and fetch live weather.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                StatBox(
                                    value = weather?.temperature?.let { String.format(Locale.US, "%.1f\u00B0C", it) } ?: "--",
                                    label = "Temperature",
                                    modifier = Modifier.weight(1f),
                                    tint = Cyan
                                )
                                StatBox(
                                    value = weather?.rain?.let { String.format(Locale.US, "%.1f mm", it) } ?: "--",
                                    label = "Rain now",
                                    modifier = Modifier.weight(1f),
                                    tint = Cyan
                                )
                                StatBox(
                                    value = weather?.place ?: "--",
                                    label = "Lat, Lon",
                                    modifier = Modifier.weight(1f),
                                    tint = Cyan
                                )
                            }
                        }
                    }
                }
            }

            // -------- stats
            item {
                val total = readings.size
                val stations = readings.map { it.station.lowercase() }.distinct().size
                val average = if (total == 0) 0 else readings.sumOf { it.score } / total
                val good = readings.count { Grade.of(it.score) == Grade.GOOD }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatBox(value = total.toString(), label = "Samples", modifier = Modifier.weight(1f), tint = Cyan)
                    StatBox(value = stations.toString(), label = "Stations", modifier = Modifier.weight(1f), tint = Cyan)
                    StatBox(value = average.toString(), label = "Avg score", modifier = Modifier.weight(1f), tint = Cyan)
                    StatBox(value = good.toString(), label = "Good", modifier = Modifier.weight(1f), tint = MaterialTheme.colorScheme.tertiary)
                }
            }

            // -------- add reading
            item {
                Button(
                    onClick = onInput,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Color.White)
                ) {
                    Text("+  Add a new reading", fontWeight = FontWeight.Bold)
                }
            }

            // -------- quick navigation
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onAnalysis,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text("Analysis") }
                    OutlinedButton(
                        onClick = onSummary,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text("Summary") }
                    OutlinedButton(
                        onClick = onCommunity,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text("Community") }
                }
            }

            // -------- why + legend
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Why record a reading?",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "A river is used for swimming, fishing and watering crops, but nobody knows " +
                                "whether it is safe today \u2014 official reports are months old. " +
                                "One reading becomes a level, a meaning and a recommendation, and it can be shared " +
                                "so everyone can see it.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            item {
                Column {
                    Text(
                        text = "The three levels",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    GradeLegend()
                }
            }
        }
    }
}
