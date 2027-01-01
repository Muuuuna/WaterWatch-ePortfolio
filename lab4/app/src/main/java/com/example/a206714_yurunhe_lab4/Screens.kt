package com.example.a206714_yurunhe_lab4

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/* =====================================================================
 * Lab 4 - the four screens.
 *   1. HomeScreen    -> list of readings  (route: "home")
 *   2. AddReadingScreen -> form           (route: "add")
 *   3. DetailScreen  -> one reading       (route: "detail/{readingId}")
 *   4. SummaryScreen -> statistics        (route: "summary")
 * All four read the SAME ReadingViewModel, so the data is shared.
 * ===================================================================== */

@Composable
fun HomeScreen(
    viewModel: ReadingViewModel,
    onAddClick: () -> Unit,
    onSummaryClick: () -> Unit,
    onReadingClick: (Int) -> Unit
) {
    //纵向堆叠，占满屏幕，内边距 16dp，子元素之间 12dp
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header card, using the Lab 3 theme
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
                    text = "Water Watch",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    text = "SDG 6 - Clean Water and Sanitation",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    text = "A206714  |  Lab 4",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                //三行：应用名、SDG 标语、以及 VSR 要求出现的学号
            }
        }

        //读列表长度；添加记录时这个数会自己变。
        Text(
            text = "Recent Readings (${viewModel.readings.size})",
            style = MaterialTheme.typography.titleLarge
        )

        // 两个目的并排。weight(1f) 让它们平分宽度
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(onClick = onAddClick, modifier = Modifier.weight(1f)) {
                Text("+ Add reading")
            }
            OutlinedButton(onClick = onSummaryClick, modifier = Modifier.weight(1f)) {
                Text("Summary")
            }
        }
        //界面自解释
        Text(
            text = "Tap a card to open its detail screen. The route carries only the id; " +
                    "the data comes from the ViewModel.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // The list. Tapping a row navigates to the detail screen with the id.
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(viewModel.readings, key = { it.id }) { reading ->
                ReadingRow(reading = reading, onClick = { onReadingClick(reading.id) })
            }
        }
    }
}

@Composable
fun ReadingRow(reading: Reading, onClick: () -> Unit) {
    //整张卡片都可点。
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        //左列占剩余宽度显示名称与分数；状态标签在右侧
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = reading.place, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Water Quality Index: ${reading.score}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = reading.status,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = statusColor(reading.status)
            )
        }
    }
}

@Composable
//列表行和详情页共用同一函数，同一状态不可能出现两种颜色
fun statusColor(status: String): Color = when (status) {
    "Poor" -> MaterialTheme.colorScheme.error
    "Moderate" -> MaterialTheme.colorScheme.tertiary
    else -> MaterialTheme.colorScheme.primary
}

/* ---------------------------------------------------------------------
 * Screen 2: the form. The text lives in the ViewModel, so rotating the
 * phone in the middle of typing does not lose anything.
 * ------------------------------------------------------------------- */
@Composable
fun AddReadingScreen(
    viewModel: ReadingViewModel,
    onSaved: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Add a new reading", style = MaterialTheme.typography.headlineMedium)

        //界面内的“为什么”说明卡
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Why these three fields?",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Station name = where the sample was taken. WQI = the 0-100 water " +
                            "quality index used to grade a river. Note = optional context. " +
                            "Together they form one Reading object, and every screen reads that " +
                            "same object from the ViewModel.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        //每个按键直接写回。状态在界面之外，所以旋转不会丢
        OutlinedTextField(
            value = viewModel.draftPlace,
            onValueChange = { viewModel.draftPlace = it },
            label = { Text("Station name") },
            supportingText = { Text("Example: Sungai Muar") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = viewModel.draftScore,
            onValueChange = { viewModel.draftScore = it },
            label = { Text("Water Quality Index (0 - 100)") },
            supportingText = { Text("0 - 100. Good >= 80, Moderate 50-79, Poor < 50") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = viewModel.draftNote,
            onValueChange = { viewModel.draftNote = it },
            label = { Text("Note (optional)") },
            supportingText = { Text("e.g. upstream, near the dam, industrial area") },
            modifier = Modifier.fillMaxWidth()
        )

        //只有有错误时才画这行
        if (viewModel.error.isNotBlank()) {
            Text(
                text = viewModel.error,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        //保存返回 Boolean：只有成功才返回
        Button(
            onClick = { if (viewModel.saveDraft()) onSaved() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save reading")
        }
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Back to list")
        }
    }
}

/* ---------------------------------------------------------------------
 * Screen 3: detail. The route only carries an Int id; the actual object
 * is fetched from the ViewModel, which is the Lab 4 data-passing pattern.
 * ------------------------------------------------------------------- */
@Composable
fun DetailScreen(
    viewModel: ReadingViewModel,
    readingId: Int,
    onBack: () -> Unit
) {
    //全文唯一的查询，普通变量，函数每次执行都重算。
    val reading = viewModel.readingById(readingId)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        //把收到的 id 打在屏幕上，传参模式就看得见。
        Text(text = "Reading detail", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "route argument readingId = $readingId",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (reading == null) {
            Text("Reading not found.", color = MaterialTheme.colorScheme.error)
        } else {
            //详情卡片展示对象的每个字段，并复用 statusColor，颜色与首页完全一致
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = reading.place, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Water Quality Index: ${reading.score}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Status: ${reading.status}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = statusColor(reading.status)
                    )
                    if (reading.note.isNotBlank()) {
                        Text(
                            text = "Note: ${reading.note}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Good >= 80, Moderate 50 - 79, Poor < 50",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        //返回按钮与表单页一致
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Back to list")
        }
    }
}

/* ---------------------------------------------------------------------
 * Screen 4: summary. Shows that the same ViewModel feeds a third view.
 * ------------------------------------------------------------------- */
@Composable
fun SummaryScreen(
    viewModel: ReadingViewModel,
    onBack: () -> Unit
) {
    //把列表取成局部变量，下面所有统计都基于同一个快照
    val readings = viewModel.readings
    val total = readings.size
    val average = if (total == 0) 0 else readings.sumOf { it.score } / total
    val good = readings.count { it.score >= 80 }
    val moderate = readings.count { it.score in 50..79 }
    val poor = readings.count { it.score < 50 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Summary", style = MaterialTheme.typography.headlineMedium)

        //同一个可复用卡片调三次
        StatCard("Stations recorded", "$total")
        StatCard("Average index", "$average")
        StatCard("Good / Moderate / Poor", "$good / $moderate / $poor")

        Text(
            text = "These numbers are computed from the same ViewModel that feeds the home "
                + "and detail screens, so nothing is duplicated.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Back to list")
        }
    }
}

@Composable
fun StatCard(label: String, value: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
