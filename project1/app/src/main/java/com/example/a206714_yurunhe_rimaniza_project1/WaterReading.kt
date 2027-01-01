package com.example.a206714_yurunhe_rimaniza_project1

import androidx.compose.ui.graphics.Color

/* =====================================================================
 * MODEL + CALCULATION
 *
 * Only Kotlin language features from Lab 1-4 are used here:
 * data class, enum, when, list operations. No database, no coroutines.
 * ===================================================================== */

data class WaterReading(
    val id: Long,
    val station: String,
    val score: Int,
    val note: String = "",
    val time: Long = System.currentTimeMillis()
)

/**
 * The three levels. Each one carries the information a user needs:
 * what it means, what problem can happen, and what to do about it.
 */
enum class Grade(
    val label: String,
    val range: String,
    val color: Color,
    val meaning: String,
    val risk: String,
    val advice: String
) {
    GOOD(
        label = "GOOD",
        range = "80 - 100",
        color = Color(0xFF2E7D32),
        meaning = "Clean water. Safe for recreation and for fish.",
        risk = "Low risk, but it is still not treated drinking water.",
        advice = "Keep it clean: never dump waste near the bank."
    ),
    MODERATE(
        label = "MODERATE",
        range = "50 - 79",
        color = Color(0xFFED6C02),
        meaning = "Polluted water. It needs treatment before real use.",
        risk = "Skin irritation after contact, and fish start to suffer.",
        advice = "Avoid swimming. Check upstream and take another sample."
    ),
    POOR(
        label = "POOR",
        range = "0 - 49",
        color = Color(0xFFC62828),
        meaning = "Heavily polluted water.",
        risk = "Health risk: do not drink, swim, or eat fish from here.",
        advice = "Report it to the local authority and take a second sample."
    );

    companion object {
        fun of(score: Int): Grade = when {
            score >= 80 -> GOOD
            score >= 50 -> MODERATE
            else -> POOR
        }
    }
}

/** What the app can say about one station, computed from its own samples. */
data class Assessment(
    val score: Int,
    val grade: Grade,
    val previousScore: Int?,
    val change: Int?,
    val trendText: String,
    val toNextBand: Int?,
    val samples: Int
)

/**
 * The calculation used by the analysis and detail screens.
 * history must be sorted oldest first.
 */
fun assess(history: List<WaterReading>): Assessment? {
    if (history.isEmpty()) return null

    val latest = history[history.size - 1]
    val grade = Grade.of(latest.score)
    val previous = if (history.size >= 2) history[history.size - 2] else null
    val change = if (previous != null) latest.score - previous.score else null

    val trendText = when {
        change == null -> "First sample at this station"
        change >= 3 -> "Improving (up $change)"
        change <= -3 -> "Getting worse (down ${-change})"
        else -> "Stable (change $change)"
    }

    val toNextBand = when (grade) {
        Grade.POOR -> 50 - latest.score
        Grade.MODERATE -> 80 - latest.score
        Grade.GOOD -> null
    }

    return Assessment(
        score = latest.score,
        grade = grade,
        previousScore = previous?.score,
        change = change,
        trendText = trendText,
        toNextBand = toNextBand,
        samples = history.size
    )
}

/** All samples of one station, oldest first. */
fun List<WaterReading>.historyOf(station: String): List<WaterReading> =
    filter { it.station.equals(station, ignoreCase = true) }.sortedBy { it.time }

/** Headline numbers for the summary screen. */
data class Summary(
    val total: Int,
    val stations: Int,
    val average: Int,
    val good: Int,
    val moderate: Int,
    val poor: Int,
    val worstStation: String?,
    val worstScore: Int?
)

fun summaryOf(readings: List<WaterReading>): Summary {
    if (readings.isEmpty()) return Summary(0, 0, 0, 0, 0, 0, null, null)

    val worst = readings.minByOrNull { it.score }
    return Summary(
        total = readings.size,
        stations = readings.map { it.station }.distinct().size,
        average = readings.sumOf { it.score } / readings.size,
        good = readings.count { Grade.of(it.score) == Grade.GOOD },
        moderate = readings.count { Grade.of(it.score) == Grade.MODERATE },
        poor = readings.count { Grade.of(it.score) == Grade.POOR },
        worstStation = worst?.station,
        worstScore = worst?.score
    )
}

/** A plain-text report the user can copy into an assignment or a message. */
fun buildReport(readings: List<WaterReading>): String {
    if (readings.isEmpty()) return "No readings recorded yet."

    val summary = summaryOf(readings)
    val builder = StringBuilder()

    builder.appendLine("WATER WATCH - WATER QUALITY REPORT")
    builder.appendLine("Project: A206714_YURUNHE_RIMANIZA_Project1")
    builder.appendLine("SDG 6 - Clean Water and Sanitation")
    builder.appendLine()
    builder.appendLine("Samples: ${summary.total} at ${summary.stations} station(s)")
    builder.appendLine("Average WQI: ${summary.average}")
    builder.appendLine("Good / Moderate / Poor: ${summary.good} / ${summary.moderate} / ${summary.poor}")
    builder.appendLine()
    builder.appendLine("Stations:")

    readings.groupBy { it.station }.forEach { (station, list) ->
        val sorted = list.sortedBy { it.time }
        val latest = sorted[sorted.size - 1]
        builder.appendLine(
            "- $station: latest ${latest.score} (${Grade.of(latest.score).label}), " +
                "${sorted.size} sample(s)"
        )
    }

    val poorStations = readings.filter { Grade.of(it.score) == Grade.POOR }.map { it.station }.distinct()
    if (poorStations.isNotEmpty()) {
        builder.appendLine()
        builder.appendLine("Action required:")
        poorStations.forEach { station ->
            builder.appendLine(
                "- $station is POOR. Do not use the water for contact, fishing or irrigation. " +
                    "Report it to the local authority."
            )
        }
    }

    builder.appendLine()
    builder.appendLine("How the level is decided:")
    builder.appendLine("- 80 and above: GOOD")
    builder.appendLine("- 50 to 79: MODERATE")
    builder.appendLine("- below 50: POOR")

    return builder.toString()
}

/** "2 days ago" without any date library. */
fun dayLabel(time: Long): String {
    val diff = System.currentTimeMillis() - time
    return when {
        diff < 60L * 60 * 1000 -> "just now"
        diff < 24L * 60 * 60 * 1000 -> "today"
        diff < 48L * 60 * 60 * 1000 -> "yesterday"
        else -> "${diff / (24L * 60 * 60 * 1000)} days ago"
    }
}
