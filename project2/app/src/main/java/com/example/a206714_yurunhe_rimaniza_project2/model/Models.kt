package com.example.a206714_yurunhe_rimaniza_project2.model

/**
 * The three quality levels. Every screen reads its wording from this enum so the
 * label, the meaning, the risk and the advice can never disagree.
 */
enum class Grade(
    val label: String,
    val range: String,
    val meaning: String,
    val risk: String,
    val advice: String
) {
    GOOD(
        label = "GOOD",
        range = "80 - 100",
        meaning = "Clean water. Safe for playing, fishing and watering.",
        risk = "Low risk, but still not drinking water.",
        advice = "Keep the area clean and retest next month."
    ),
    MODERATE(
        label = "MODERATE",
        range = "50 - 79",
        meaning = "Polluted. Needs treatment before use.",
        risk = "Skin irritation on contact, fish are affected.",
        advice = "Do not swim. Check the upstream source and retest."
    ),
    POOR(
        label = "POOR",
        range = "0 - 49",
        meaning = "Heavily polluted.",
        risk = "Health risk: do not drink, swim or eat fish.",
        advice = "Report to the local authority and retest to confirm."
    );

    companion object {
        fun of(score: Int): Grade = when {
            score >= 80 -> GOOD
            score >= 50 -> MODERATE
            else -> POOR
        }
    }
}

/** A reading that has been shared to the public community board (Firestore). */
data class CommunityReading(
    var id: String = "",
    var station: String = "",
    var score: Int = 0,
    var note: String = "",
    var userName: String = "",
    var lat: Double? = null,
    var lon: Double? = null,
    var createdAt: Long = 0L
) {
    val grade: Grade get() = Grade.of(score)
}

/** Live weather/rain data fetched from Open-Meteo at the reading's coordinates. */
data class WeatherUi(
    val temperature: Double? = null,
    val rain: Double? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val place: String = "Current location"
)
