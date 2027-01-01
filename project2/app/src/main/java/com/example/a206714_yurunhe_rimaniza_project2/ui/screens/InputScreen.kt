package com.example.a206714_yurunhe_rimaniza_project2.ui.screens

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.a206714_yurunhe_rimaniza_project2.model.Grade
import com.example.a206714_yurunhe_rimaniza_project2.ui.GradeCard
import com.example.a206714_yurunhe_rimaniza_project2.ui.WaterViewModel
import com.example.a206714_yurunhe_rimaniza_project2.ui.theme.Amber
import com.example.a206714_yurunhe_rimaniza_project2.ui.theme.Cyan
import com.example.a206714_yurunhe_rimaniza_project2.ui.theme.PageBg
import com.example.a206714_yurunhe_rimaniza_project2.util.LocationHelper
import com.example.a206714_yurunhe_rimaniza_project2.util.PhotoStore
import java.io.File
import java.util.Locale
import kotlin.math.roundToInt

/** Screen 3: new reading (text fields + GPS sensor + API + optional photo). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputScreen(vm: WaterViewModel, onBack: () -> Unit) {
    val weather by vm.weather.collectAsState()
    val loading by vm.weatherLoading.collectAsState()
    val context = LocalContext.current

    var station by rememberSaveable { mutableStateOf("") }
    var scoreText by rememberSaveable { mutableStateOf("70") }
    var note by rememberSaveable { mutableStateOf("") }
    var lat by rememberSaveable { mutableStateOf<Double?>(null) }
    var lon by rememberSaveable { mutableStateOf<Double?>(null) }
    var photoPath by rememberSaveable { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }

    val score = scoreText.toIntOrNull()?.coerceIn(0, 100) ?: 0

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            LocationHelper.requestSingle(
                context = context,
                onResult = { latitude, longitude ->
                    lat = latitude
                    lon = longitude
                    vm.loadWeather(latitude, longitude)
                },
                onError = { vm.showMessage(it) }
            )
        } else {
            vm.showMessage("Location permission is needed for the GPS sensor.")
        }
    }

    val imageLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val path = PhotoStore.copyToInternal(context, uri)
            if (path != null) {
                if (photoPath != null && photoPath != path) PhotoStore.delete(photoPath)
                photoPath = path
            } else {
                vm.showMessage("Could not read the selected image.")
            }
        }
    }

    // Camera sensor: TakePicture opens the system camera and writes to our FileProvider URI.
    var cameraFile by remember { mutableStateOf<File?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { ok ->
        val file = cameraFile
        if (ok && file != null && file.length() > 0) {
            if (photoPath != null && photoPath != file.absolutePath) PhotoStore.delete(photoPath)
            photoPath = file.absolutePath
        } else {
            file?.delete()
            vm.showMessage("Photo capture cancelled.")
        }
        cameraFile = null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New reading", fontWeight = FontWeight.Bold) },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(PageBg)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = station,
                onValueChange = { station = it },
                label = { Text("Station name (e.g. Sungai Muar)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = scoreText,
                onValueChange = { input -> scoreText = input.filter { it.isDigit() }.take(3) },
                label = { Text("Water quality index (0 - 100)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Slider(
                value = score.toFloat(),
                onValueChange = { scoreText = it.roundToInt().toString() },
                valueRange = 0f..100f
            )

            Text(
                text = "Live preview \u2014 this is the level the reading will receive:",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            GradeCard(grade = Grade.of(score), score = score)

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Notes (colour, smell, surroundings...)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            // ---------------- GPS sensor + live API ----------------
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Location & weather (sensor + API)", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    if (lat != null && lon != null) {
                        Text(
                            text = "GPS: %.5f, %.5f".format(Locale.US, lat, lon),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        Text(
                            text = "No location yet. Tap the button to read the GPS sensor.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = {
                                locationLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            },
                            enabled = !loading,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(if (loading) "Loading..." else "Use GPS")
                        }
                        weather?.let { w ->
                            Text(
                                text = "%.1f\u00B0C \u00b7 rain %.1f mm".format(
                                    Locale.US,
                                    w.temperature ?: 0.0,
                                    w.rain ?: 0.0
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // ---------------- optional photo ----------------
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Photo (optional)", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    if (photoPath != null) {
                        AsyncImage(
                            model = File(photoPath!!),
                            contentDescription = "Selected photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                val file = PhotoStore.newPhotoFile(context)
                                cameraFile = file
                                val uri: Uri = FileProvider.getUriForFile(
                                    context,
                                    context.packageName + ".fileprovider",
                                    file
                                )
                                cameraLauncher.launch(uri)
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Take photo") }
                        OutlinedButton(
                            onClick = { imageLauncher.launch("image/*") },
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Gallery") }
                        if (photoPath != null) {
                            OutlinedButton(
                                onClick = {
                                    PhotoStore.delete(photoPath)
                                    photoPath = null
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) { Text("Remove") }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    if (saving) return@Button
                    saving = true
                    vm.saveReading(
                        station = station,
                        score = score,
                        note = note,
                        latitude = lat,
                        longitude = lon,
                        photoPath = photoPath
                    ) { ok ->
                        saving = false
                        if (ok) onBack()
                    }
                },
                enabled = !saving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Amber, contentColor = Color(0xFF3E2723))
            ) {
                Text(if (saving) "Saving..." else "Save reading", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
