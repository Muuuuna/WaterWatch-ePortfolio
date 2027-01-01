package com.example.a206714_yurunhe_rimaniza_project2.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.a206714_yurunhe_rimaniza_project2.ui.StatBox
import com.example.a206714_yurunhe_rimaniza_project2.ui.WaterViewModel
import com.example.a206714_yurunhe_rimaniza_project2.ui.theme.Cyan
import com.example.a206714_yurunhe_rimaniza_project2.ui.theme.PageBg
import com.example.a206714_yurunhe_rimaniza_project2.ui.theme.PoorRed
import java.io.File

/** Screen 8: profile + logout. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(vm: WaterViewModel, onBack: () -> Unit, onLogout: () -> Unit) {
    val user by vm.user.collectAsState()
    val readings by vm.readings.collectAsState()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile", fontWeight = FontWeight.Bold) },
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
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = user?.name ?: "Not logged in",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = user?.email ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Member since ${user?.createdAt?.let { formatDate(it) } ?: "--"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatBox(value = readings.size.toString(), label = "Readings", modifier = Modifier.weight(1f), tint = Cyan)
                StatBox(
                    value = readings.count { it.shared }.toString(),
                    label = "Shared",
                    modifier = Modifier.weight(1f),
                    tint = Cyan
                )
                StatBox(
                    value = readings.map { it.station.lowercase() }.distinct().size.toString(),
                    label = "Stations",
                    modifier = Modifier.weight(1f),
                    tint = Cyan
                )
            }

            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("About this app", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Water Watch helps communities record river water quality and share it.\n\n" +
                            "\u2022 Local data: Room database (readings + accounts on this device)\n" +
                            "\u2022 Internet: Open-Meteo weather API (temperature, rain)\n" +
                            "\u2022 Sensor: GPS location\n" +
                            "\u2022 Cloud: Firebase Firestore community board\n" +
                            "\u2022 SDG 6: Clean water and sanitation",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    try {
                        val dir = File(context.filesDir, "exports").apply { mkdirs() }
                        val file = File(dir, "waterwatch_backup_${System.currentTimeMillis()}.json")
                        file.writeText(vm.buildBackupJson())
                        val uri = FileProvider.getUriForFile(
                            context,
                            context.packageName + ".fileprovider",
                            file
                        )
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = "application/json"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            putExtra(Intent.EXTRA_SUBJECT, "Water Watch backup")
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(share, "Share backup"))
                    } catch (e: Exception) {
                        vm.showMessage("Export failed: ${e.message}")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Export my readings (JSON)", fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PoorRed, contentColor = Color.White)
            ) {
                Text("Log out", fontWeight = FontWeight.Bold)
            }

            Text(
                text = "Logging out clears the session on this device. Your readings stay in the local database " +
                    "until you delete them.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
