package com.example.a206714_yurunhe_rimaniza_project1

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

/**
 * PROJECT 1 - the ONE ViewModel required by the guidelines.
 *
 * Everything the app knows lives here: the records, the form draft, the
 * validation message and which station the analysis screen is showing.
 *
 * No Room and no cloud service: the guidelines forbid them for this project,
 * so the state is held in memory only, exactly like Lab 4.
 */
class ReadingViewModel : ViewModel() {

    // ---------- the records (one shared list) ----------
    private val _readings = mutableStateListOf(
        WaterReading(1, "Sungai Langat", 82, "Upstream sample", now() - 9 * DAY),
        WaterReading(2, "Sungai Langat", 71, "After the rain", now() - 4 * DAY),
        WaterReading(3, "Sungai Selangor", 67, "Near the dam", now() - 3 * DAY),
        WaterReading(4, "Sungai Klang", 44, "Downstream, industrial area", now() - 1 * DAY)
    )
    val readings: List<WaterReading> get() = _readings

    private var nextId = 5L

    // ---------- form draft (kept here so a rotation does not erase typing) ----------
    var draftStation by mutableStateOf("")
    var draftScore by mutableStateOf("")
    var draftNote by mutableStateOf("")

    // ---------- validation message ----------
    var error by mutableStateOf("")
        private set

    fun clearError() {
        error = ""
    }

    /**
     * Validate the draft and insert it.
     * Returns true only when a record was really added, so the screen knows
     * whether it may navigate back.
     */
    fun saveDraft(): Boolean {
        val station = draftStation.trim()
        val score = draftScore.trim().toIntOrNull()

        if (station.isEmpty()) {
            error = "Station name cannot be empty."
            return false
        }
        if (score == null) {
            error = "WQI must be a number between 0 and 100."
            return false
        }
        if (score < 0 || score > 100) {
            error = "WQI must be between 0 and 100."
            return false
        }

        _readings.add(
            0,
            WaterReading(
                id = nextId,
                station = station,
                score = score,
                note = draftNote.trim(),
                time = now()
            )
        )
        nextId = nextId + 1

        draftStation = ""
        draftScore = ""
        draftNote = ""
        error = ""
        return true
    }

    fun delete(id: Long) {
        _readings.removeAll { it.id == id }
    }

    fun readingById(id: Long): WaterReading? = _readings.firstOrNull { it.id == id }

    // ---------- which station the analysis screen shows ----------
    // Stored here instead of in the route: station names contain spaces, and the
    // analysis screen is always opened from a station card or from a record.
    var selectedStation by mutableStateOf("")
        private set

    fun selectStation(station: String) {
        selectedStation = station
    }

    fun analysisStation(): String {
        if (selectedStation.isNotEmpty()) return selectedStation
        return readings.maxByOrNull { it.score }?.station ?: ""
    }

    // ---------- values derived for the screens ----------
    fun allStations(): List<String> = readings.map { it.station }.distinct().sorted()

    fun assessmentOf(station: String): Assessment? = assess(readings.historyOf(station))

    fun summary(): Summary = summaryOf(readings)

    fun reportText(): String = buildReport(readings)

    private fun now(): Long = System.currentTimeMillis()

    private companion object {
        const val DAY = 24L * 60 * 60 * 1000
    }
}
