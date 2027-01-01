package com.example.a206714_yurunhe_rimaniza_project2.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import com.example.a206714_yurunhe_rimaniza_project2.model.CommunityReading
import com.example.a206714_yurunhe_rimaniza_project2.ui.GradeBadge
import com.example.a206714_yurunhe_rimaniza_project2.ui.WaterViewModel
import com.example.a206714_yurunhe_rimaniza_project2.ui.theme.Cyan
import com.example.a206714_yurunhe_rimaniza_project2.ui.theme.PageBg
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Screen 7: the public community board (Firestore, shared by all users). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen(vm: WaterViewModel, onBack: () -> Unit) {
    val items by vm.community.collectAsState()
    val error by vm.communityError.collectAsState()
    var selected by remember { mutableStateOf<CommunityReading?>(null) }

    // Hide exact duplicates that may already exist in Firestore (same share written more than once).
    val shown = remember(items) {
        items.distinctBy { "${it.station}|${it.score}|${it.note}|${it.userName}|${it.createdAt}" }
    }
    var query by remember { mutableStateOf("") }
    val filtered = remember(shown, query) {
        val q = query.trim()
        if (q.isEmpty()) shown
        else shown.filter {
            it.station.contains(q, ignoreCase = true) || it.note.contains(q, ignoreCase = true)
        }
    }

    LaunchedEffect(Unit) { vm.startCommunity() }
    DisposableEffect(Unit) {
        onDispose { vm.stopCommunity() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Community board", fontWeight = FontWeight.Bold) },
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
            item {
                Text(
                    text = "Readings shared by every user (Firebase Firestore). Updates live.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Search station or note") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (error != null) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFCDD2))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Cloud is not connected yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF7F0000)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Replace app/google-services.json with your own Firebase project file, " +
                                    "then create the Firestore collection \u201ccommunity_readings\u201d with the " +
                                    "rules from the README.\n\nDetails: $error",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF7F0000)
                            )
                        }
                    }
                }
            }

            items(filtered.size) { index ->
                val item = filtered[index]
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selected = item },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(item.station, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${item.userName.ifBlank { "Anonymous" }} \u00b7 ${formatDate(item.createdAt)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            GradeBadge(grade = item.grade)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Score ${item.score} / 100 \u2014 ${item.grade.meaning}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (item.note.isNotBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(text = item.note, style = MaterialTheme.typography.bodyMedium)
                        }
                        if (item.lat != null && item.lon != null) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Location: %.3f, %.3f".format(Locale.US, item.lat, item.lon),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (filtered.isEmpty() && error == null) {
                item {
                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = if (shown.isEmpty()) "No sharing yet." else "No match.",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (shown.isEmpty())
                                    "Open one of your readings and tap \u201cShare to the community board\u201d. " +
                                        "Everyone using the app will see it here."
                                else "No reading matches \u201c$query\u201d.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }

    selected?.let { item ->
        AlertDialog(
            onDismissRequest = { selected = null },
            confirmButton = {
                TextButton(onClick = { selected = null }) { Text("Close") }
            },
            title = { Text(item.station, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GradeBadge(grade = item.grade)
                        Text(
                            text = "${item.score} / 100",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Text(
                        text = item.grade.meaning,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Risk: ${item.grade.risk}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Advice: ${item.grade.advice}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (item.note.isNotBlank()) {
                        Text(
                            text = "Note: ${item.note}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Text(
                        text = "Shared by: ${item.userName.ifBlank { "Anonymous" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Time: ${formatDate(item.createdAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (item.lat != null && item.lon != null) {
                        Text(
                            text = "Location: %.5f, %.5f".format(Locale.US, item.lat, item.lon),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        )
    }
}
