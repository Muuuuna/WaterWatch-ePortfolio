package com.example.a206714_yurunhe_lab2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.sp
import com.example.a206714_yurunhe_lab2.ui.theme.A206714_YURUNHE_LAB2Theme

// 自己的品牌色（与 Lab 1 相同）
val BrandBlue = Color(0xFF0277BD)
val BrandDark = Color(0xFF01579B)
val AccentTeal = Color(0xFF00897B)
val AccentGreen = Color(0xFF2E7D32)
val AccentOrange = Color(0xFFEF6C00)
val ProgressTrack = Color(0xFFE0E0E0)
val SoftCard = Color(0xFFF2F7FA)

// 一条水质记录的数据模型
data class Reading(val place: String, val score: String)

// 由分数推导状态文字（Lab 2 新增：输入的数字会影响显示内容）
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
            A206714_YURUNHE_LAB2Theme {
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
    // ---------- Lab 2 的核心：状态（State） ----------
    // 输入框里的文字。mutableStateOf 让 Compose 能观察到它的变化。
    var location by remember { mutableStateOf("") }
    var score by remember { mutableStateOf("") }

    // 点击按钮后显示的提示文字
    var message by remember { mutableStateOf("") }

    // 记录列表。mutableStateListOf 是"可以观察变化的列表"：
    // 往里加一条，界面就会自动重画。
    val readings = remember {
        mutableStateListOf(
            Reading("Sungai Langat", "82"),
            Reading("Sungai Selangor", "67"),
            Reading("Sungai Klang", "44")
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // (1) 品牌横幅：加了一行学号，VSR 录屏时要求学号清晰可见
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(BrandBlue),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Water Watch",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "SDG 6 - Clean Water and Sanitation",
                    color = Color.White,
                    fontSize = 12.sp
                )
                Text(
                    text = "A206714  |  Lab 2",
                    color = Color.White,
                    fontSize = 11.sp
                )
            }
        }

        // (2) 自己的 logo
        Image(
            painter = painterResource(id = R.drawable.water_logo),
            contentDescription = "Water Watch logo",
            modifier = Modifier
                .size(72.dp)
                .align(Alignment.CenterHorizontally)
        )

        // (3) 今日进度
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = "Today", fontSize = 13.sp)
                Text(
                    text = "2.4 L",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandDark
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "60%",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandBlue
                )
                Text(text = "Remaining 1.6 L", fontSize = 12.sp)
            }
        }

        // (4) 进度条：Box 叠 Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(ProgressTrack)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(14.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(BrandBlue)
            )
        }

        // (5) 快捷方块（Lab 1 的静态块，保持不变）
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickBlock("250 ml", BrandBlue, Modifier.weight(1f))
            QuickBlock("500 ml", AccentTeal, Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickBlock("750 ml", AccentGreen, Modifier.weight(1f))
            QuickBlock("1 L", AccentOrange, Modifier.weight(1f))
        }

        // ================= (6) Lab 2 新增：输入区 =================
        Text(text = "Add a new reading", fontWeight = FontWeight.Bold, fontSize = 16.sp)

        // TextField 1：站点名称
        TextField(
            value = location,
            onValueChange = { location = it },
            label = { Text("Station name") },
            modifier = Modifier.fillMaxWidth()
        )

        // TextField 2：水质指数（0-100）
        TextField(
            value = score,
            onValueChange = { score = it },
            label = { Text("Water Quality Index (0 - 100)") },
            modifier = Modifier.fillMaxWidth()
        )

        // 实时回显：每敲一个字，这行都会跟着变 —— 这就是"重组"（recomposition）
        Text(
            text = if (location.isBlank() && score.isBlank()) {
                "Start typing to see the live preview."
            } else {
                "Typing: $location" + if (score.isBlank()) "" else "  |  WQI $score"
            },
            fontSize = 12.sp,
            color = BrandDark
        )

        // (7) 按钮：把输入的内容加入列表
        Button(
            onClick = {
                val value = score.toIntOrNull()
                if (location.isBlank() || value == null || value !in 0..100) {
                    // 输入不合法：只改提示文字，界面立刻更新
                    message = "Please enter a station name and a WQI between 0 and 100."
                } else {
                    // 合法：往列表里加一条，新记录出现在最上面
                    readings.add(0, Reading(location.trim(), value.toString()))
                    message = "Reading added for ${location.trim()} (WQI $value)."
                    // 清空输入框，方便继续录入
                    location = ""
                    score = ""
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
        ) {
            Text(text = "Add New Reading")
        }

        // 点击后显示的提示（message 变化 → 这一行出现/改变）
        if (message.isNotBlank()) {
            Text(text = message, fontSize = 13.sp, color = BrandDark)
        }

        Spacer(modifier = Modifier.height(4.dp))

        // ================= (8) Lab 2 新增：动态列表 =================
        Text(
            text = "Recent Readings (${readings.size})",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )

        // 列表来自 readings 状态：加一条就自动多画一条
        readings.forEach { reading ->
            ReadingItem(reading.place, reading.score, statusOf(reading.score))
        }
    }
}

// 快捷加水量方块（与 Lab 1 相同）
@Composable
fun QuickBlock(label: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(64.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
    }
}

// 一条水质记录（与 Lab 1 相同）
@Composable
fun ReadingItem(place: String, score: String, status: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SoftCard)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = place, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(text = "Water Quality Index: $score", fontSize = 12.sp)
        }
        Text(
            text = status,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = if (status == "Poor") Color(0xFFC62828) else BrandDark
        )
    }
}

@Preview(showBackground = true)
@Composable
fun WaterWatchScreenPreview() {
    A206714_YURUNHE_LAB2Theme {
        WaterWatchScreen()
    }
}
