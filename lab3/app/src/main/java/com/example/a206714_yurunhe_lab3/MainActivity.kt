package com.example.a206714_yurunhe_lab3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.a206714_yurunhe_lab3.ui.theme.A206714_YURUNHE_LAB3Theme
import androidx.compose.animation.core.tween

// 一条水质记录。id 用来在列表变化时保持每条卡片的展开/收起状态。
data class Reading(val id: Long, val place: String, val score: String)

// 由分数推导状态（Lab 2 已有，Lab 3 保留）
fun statusOf(score: String): String {
    val value = score.toIntOrNull() ?: return "Unknown"
    return when {
        value >= 80 -> "Good"
        value >= 50 -> "Moderate"
        else -> "Poor"
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            A206714_YURUNHE_LAB3Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    WaterWatchScreen()
                }
            }
        }
    }
}

@Composable
fun WaterWatchScreen() {
    // ---------- 状态（Lab 2 原样保留）----------
    var location by remember { mutableStateOf("") }
    var score by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    val readings = remember {
        mutableStateListOf(
            Reading(1L, "Sungai Langat", "82"),
            Reading(2L, "Sungai Selangor", "67"),
            Reading(3L, "Sungai Klang", "44")
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // ---------- (1) 顶部横幅：Card + 主题主色 ----------
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp),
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
                    text = "A206714  |  Lab 3",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        // ---------- (2) logo ----------
        Image(
            painter = painterResource(id = R.drawable.water_logo),
            contentDescription = "Water Watch logo",
            modifier = Modifier
                .size(72.dp)
                .align(Alignment.CenterHorizontally)
        )

        // ---------- (3) 今日进度：Card ----------
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Today",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "2.4 L",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "60%",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Remaining 1.6 L",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                // 进度条
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.6f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
            }
        }

        // ---------- (4) 快捷方块：小 Card ----------
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickCard("250 ml", MaterialTheme.colorScheme.primaryContainer,
                MaterialTheme.colorScheme.onPrimaryContainer, Modifier.weight(1f))
            QuickCard("500 ml", MaterialTheme.colorScheme.secondaryContainer,
                MaterialTheme.colorScheme.onSecondaryContainer, Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickCard("750 ml", MaterialTheme.colorScheme.tertiaryContainer,
                MaterialTheme.colorScheme.onTertiaryContainer, Modifier.weight(1f))
            QuickCard("1 L", MaterialTheme.colorScheme.surfaceVariant,
                MaterialTheme.colorScheme.onSurfaceVariant, Modifier.weight(1f))
        }

        // ---------- (5) 输入区：整块放进 Card ----------
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Add a new reading",
                    style = MaterialTheme.typography.titleMedium
                )

                TextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Station name") },
                    modifier = Modifier.fillMaxWidth()
                )

                TextField(
                    value = score,
                    onValueChange = { score = it },
                    label = { Text("Water Quality Index (0 - 100)") },
                    modifier = Modifier.fillMaxWidth()
                )

                // 实时回显：每敲一个字都刷新，证明重组在发生
                Text(
                    text = if (location.isBlank() && score.isBlank()) {
                        "Start typing to see the live preview."
                    } else {
                        "Typing: $location" + if (score.isBlank()) "" else "  |  WQI $score"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )

                Button(
                    onClick = {
                        val value = score.toIntOrNull()
                        if (location.isBlank() || value == null || value !in 0..100) {
                            message = "Please enter a station name and a WQI between 0 and 100."
                        } else {
                            val newId = (readings.maxOfOrNull { it.id } ?: 0L) + 1L
                            readings.add(0, Reading(newId, location.trim(), value.toString()))
                            message = "Reading added for ${location.trim()} (WQI $value)."
                            location = ""
                            score = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Add New Reading")
                }

                if (message.isNotBlank()) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // ---------- (6) 列表标题 ----------
        Text(
            text = "Recent Readings (${readings.size})",
            style = MaterialTheme.typography.titleLarge
        )

        // ---------- (7) 每条记录一张可展开的 Card ----------
        readings.forEach { reading ->
            key(reading.id) {
                ReadingCard(reading = reading, status = statusOf(reading.score))
            }
        }
    }
}

// 快捷方块（Lab 3 改成小 Card，颜色全部来自主题）
@Composable
fun QuickCard(
    label: String,
    container: Color,
    content: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(64.dp),
        shape = MaterialTheme.shapes.small,
        colors = CardDefaults.cardColors(containerColor = container)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = content
            )
        }
    }
}

// ================== Lab 3 核心：可展开的动画卡片 ==================
// 点击卡片 → expanded 翻转 → 内容变多/变少 → animateContentSize() 让高度平滑过渡
@Composable
fun ReadingCard(reading: Reading, status: String) {
    var expanded by remember { mutableStateOf(false) }

    val statusColor = when (status) {
        "Poor" -> MaterialTheme.colorScheme.error
        "Moderate" -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = tween(durationMillis =600))               // 高度变化加动画
            .clickable { expanded = !expanded }, // 点击切换
        shape = MaterialTheme.shapes.medium,

        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            // 收起时也显示的部分
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = reading.place,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Water Quality Index: ${reading.score}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = status,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = statusColor
                )
            }

            // 展开后才显示的部分
            if (expanded) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Category : $status",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Range : 0 - 100 (Good >= 80, Moderate 50 - 79, Poor < 50)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Tap the card again to collapse.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WaterWatchScreenPreview() {
    A206714_YURUNHE_LAB3Theme {
        WaterWatchScreen()
    }
}
