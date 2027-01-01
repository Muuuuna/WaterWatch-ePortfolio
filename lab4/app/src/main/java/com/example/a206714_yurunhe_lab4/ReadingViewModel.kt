package com.example.a206714_yurunhe_lab4

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

/**
 * Lab 4 - Task 2: the ViewModel.
 *
 * The ViewModel outlives the composables, so the list of readings and the text
 * being typed in the form both survive a configuration change (for example when
 * the phone is rotated). Every screen reads from this one instance, which is why
 * the data stays consistent between screens.
 */
class ReadingViewModel : ViewModel() {

    // Observable list of readings. Adding an item redraws every screen that shows it.
    private val _readings = mutableStateListOf(
        Reading(1, "Sungai Langat", 82, "Upstream sample"),
        Reading(2, "Sungai Selangor", 67, "Near the dam"),
        Reading(3, "Sungai Klang", 44, "Downstream, industrial area")
    )
    val readings: List<Reading> get() = _readings

    // Draft of the form. Kept here (not in the screen) so a rotation does not erase it.
    var draftPlace by mutableStateOf("")
    var draftScore by mutableStateOf("")
    var draftNote by mutableStateOf("")

    // Validation message for the form
    var error by mutableStateOf("")
        private set

    private var nextId = 4

    /** Validates the draft and, if it is valid, inserts it at the top. Returns success. */
    fun saveDraft(): Boolean {
        val score = draftScore.toIntOrNull()
        if (draftPlace.isBlank() || score == null || score !in 0..100) {
            error = "Please enter a station name and a WQI between 0 and 100."
            return false
        }
        _readings.add(0, Reading(nextId++, draftPlace.trim(), score, draftNote.trim()))
        draftPlace = ""
        draftScore = ""
        draftNote = ""
        error = ""
        return true
    }

    /** Used by the detail screen: the route carries only the id, the data comes from here. */
    fun readingById(id: Int): Reading? = _readings.firstOrNull { it.id == id }
}
