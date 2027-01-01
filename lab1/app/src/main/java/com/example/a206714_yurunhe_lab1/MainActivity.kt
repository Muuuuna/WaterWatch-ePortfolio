package com.example.a206714_yurunhe_lab1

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.sp
import com.example.a206714_yurunhe_lab1.ui.theme.A206714_YURUNHE_LAB1Theme

// 自己的品牌色
val BrandBlue = Color(0xFF0277BD)
val BrandDark = Color(0xFF01579B)
val AccentTeal = Color(0xFF00897B)
val AccentGreen = Color(0xFF2E7D32)
val AccentOrange = Color(0xFFEF6C00)
val ProgressTrack = Color(0xFFE0E0E0)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            A206714_YURUNHE_LAB1Theme {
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
    // 整个页面
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // (1) 品牌横幅：Box 用来给一块区域加底色和圆角
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(88.dp)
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
            }
        }


        // (2) 自己的 logo
        Image(
            painter = painterResource(id = R.drawable.water_logo),
            contentDescription = "Water Watch logo",
            modifier = Modifier
                .size(80.dp)
                .align(Alignment.CenterHorizontally)
        )

        // (3) 今日进度：Row 让"大数字"和"百分比"左右并排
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

        // (4) 进度条：Box 叠 Box，外层当底、内层是已完成的部分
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

        // (5) 快捷方块：两行，每行两个 —— 照搬标准 App 的 2×2 阵列 调用复用组合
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

        Spacer(modifier = Modifier.height(4.dp))

        Text(text = "Recent Readings", fontWeight = FontWeight.Bold, fontSize = 16.sp)

        // (6) 记录列表：每条抽成一个可复用的 Composable
        listOf(
            Triple("Sungai Langat", "82", "Good"),
            Triple("Sungai Selangor", "67", "Moderate"),
            Triple("Sungai Klang", "44", "Poor")
        ).forEach { (place, score, status) ->
            ReadingItem(place, score, status)
        }

        // (7) 底部按钮 —— Lab 2 会在这里上方插入 TextField
        Button(
            onClick = { },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
        ) {
            Text(text = "Add New Reading")
        }
    }
}

// 快捷加水量方块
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

// 一条水质记录
@Composable
fun ReadingItem(place: String, score: String, status: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF2F7FA))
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
    A206714_YURUNHE_LAB1Theme {
        WaterWatchScreen()
    }
}