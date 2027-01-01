package com.example.a206714_yurunhe_lab4

/**
 * Lab 4 - the data class.
 * Task 2 asks for a data class with at least two fields; this one has four.
 * A single object of this type describes one water quality reading.
 */
data class Reading(
    val id: Int,          // unique key, also used as the navigation argument
    val place: String,    // station name
    val score: Int,       // water quality index, 0 - 100
    val note: String = "" // optional note
) {
    // derived value: not stored, computed from score
    val status: String
        get() = when {
            score >= 80 -> "Good"
            score >= 50 -> "Moderate"
            else -> "Poor"
        }
}
