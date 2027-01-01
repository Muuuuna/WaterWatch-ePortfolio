package com.example.a206714_yurunhe_rimaniza_project2.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.a206714_yurunhe_rimaniza_project2.model.Grade

val Cyan = Color(0xFF00B8D4)
val CyanDark = Color(0xFF008BA3)
val CyanLight = Color(0xFFB2EBF2)
val Amber = Color(0xFFFFB300)
val AmberLight = Color(0xFFFFE082)
val TealAccent = Color(0xFF00BFA5)
val PageBg = Color(0xFFF2F7FA)
val Ink = Color(0xFF102027)
val Mist = Color(0xFFE0F7FA)

val GoodGreen = Color(0xFF2E7D32)
val ModerateOrange = Color(0xFFF57C00)
val PoorRed = Color(0xFFD32F2F)
val GoodContainer = Color(0xFFC8E6C9)
val ModerateContainer = Color(0xFFFFE0B2)
val PoorContainer = Color(0xFFFFCDD2)

fun gradeColor(grade: Grade): Color = when (grade) {
    Grade.GOOD -> GoodGreen
    Grade.MODERATE -> ModerateOrange
    Grade.POOR -> PoorRed
}

fun gradeContainer(grade: Grade): Color = when (grade) {
    Grade.GOOD -> GoodContainer
    Grade.MODERATE -> ModerateContainer
    Grade.POOR -> PoorContainer
}
