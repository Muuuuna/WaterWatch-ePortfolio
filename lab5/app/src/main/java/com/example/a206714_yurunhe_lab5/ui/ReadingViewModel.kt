package com.example.a206714_yurunhe_lab5.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a206714_yurunhe_lab5.data.ReadingEntity
import com.example.a206714_yurunhe_lab5.data.ReadingRepository
import com.example.a206714_yurunhe_lab5.data.WaterWatchDatabase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Lab 5 - Part 2, item 5: the ViewModel.
 *
 * It owns the repository, exposes the database rows as a StateFlow, and keeps the
 * form draft in MutableState. Because the data now lives in Room, it survives the
 * app being closed entirely - not just a rotation.
 */
class ReadingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ReadingRepository(
        WaterWatchDatabase.getInstance(application).readingDao()
    )

    /** The database rows as a StateFlow that the UI collects. */
    val readings: StateFlow<List<ReadingEntity>> = repository.allReadings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // form draft, kept in the ViewModel so a rotation does not lose it
    var draftPlace by mutableStateOf("")
    var draftScore by mutableStateOf("")
    var draftNote by mutableStateOf("")

    var error by mutableStateOf("")
        private set

    /** Validate the draft and write it to the database. Returns true on success. */
    fun saveDraft(onDone: () -> Unit) {
        val score = draftScore.toIntOrNull()
        if (draftPlace.isBlank() || score == null || score !in 0..100) {
            error = "Please enter a station name and a WQI between 0 and 100."
            return
        }
        viewModelScope.launch {
            repository.insert(
                ReadingEntity(
                    place = draftPlace.trim(),
                    score = score,
                    note = draftNote.trim()
                )
            )
            draftPlace = ""
            draftScore = ""
            draftNote = ""
            error = ""
            onDone()
        }
    }

    fun delete(reading: ReadingEntity) {
        viewModelScope.launch { repository.delete(reading) }
    }

    fun clearAll() {
        viewModelScope.launch { repository.clear() }
    }
}
