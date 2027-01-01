package com.example.a206714_yurunhe_rimaniza_project2.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a206714_yurunhe_rimaniza_project2.WaterApp
import com.example.a206714_yurunhe_rimaniza_project2.data.ReadingEntity
import com.example.a206714_yurunhe_rimaniza_project2.data.UserEntity
import com.example.a206714_yurunhe_rimaniza_project2.model.CommunityReading
import com.example.a206714_yurunhe_rimaniza_project2.model.WeatherUi
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * One ViewModel for the whole app. It owns:
 *  - the session (who is logged in)
 *  - the Room readings of that user
 *  - the live weather (Retrofit -> Open-Meteo)
 *  - the public community list (Firestore snapshot listener)
 */
class WaterViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = (app as WaterApp).repository
    private val prefs = app.getSharedPreferences("water_session", Context.MODE_PRIVATE)

    private val _user = MutableStateFlow<UserEntity?>(null)
    val user: StateFlow<UserEntity?> = _user.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val readings: StateFlow<List<ReadingEntity>> = _user
        .flatMapLatest { u ->
            if (u == null) flowOf(emptyList()) else repo.readings(u.email)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _weather = MutableStateFlow<WeatherUi?>(null)
    val weather: StateFlow<WeatherUi?> = _weather.asStateFlow()

    private val _weatherLoading = MutableStateFlow(false)
    val weatherLoading: StateFlow<Boolean> = _weatherLoading.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    private val _community = MutableStateFlow<List<CommunityReading>>(emptyList())
    val community: StateFlow<List<CommunityReading>> = _community.asStateFlow()

    private val _communityError = MutableStateFlow<String?>(null)
    val communityError: StateFlow<String?> = _communityError.asStateFlow()

    private var listener: ListenerRegistration? = null
    private val sharingIds: MutableSet<Long> =
        java.util.Collections.synchronizedSet(mutableSetOf<Long>())

    init {
        // Remember the logged-in user across app restarts.
        val saved = prefs.getString("email", null)
        if (saved != null) {
            viewModelScope.launch {
                val u = repo.findUser(saved)
                if (u != null) _user.value = u else prefs.edit().remove("email").apply()
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    fun showMessage(text: String) {
        _message.value = text
    }

    /**
     * Build a JSON backup of the logged-in user's readings (no password hash is included).
     * Used by the "Export my readings" button on the Profile screen.
     */
    fun buildBackupJson(): String {
        val root = org.json.JSONObject()
        root.put("app", "Water Watch")
        root.put("exportedAt", System.currentTimeMillis())

        _user.value?.let { u ->
            val ju = org.json.JSONObject()
            ju.put("name", u.name)
            ju.put("email", u.email)
            ju.put("createdAt", u.createdAt)
            root.put("user", ju)
        }

        val arr = org.json.JSONArray()
        for (r in readings.value) {
            val o = org.json.JSONObject()
            o.put("id", r.id)
            o.put("station", r.station)
            o.put("score", r.score)
            o.put("note", r.note)
            o.put("latitude", r.latitude ?: org.json.JSONObject.NULL)
            o.put("longitude", r.longitude ?: org.json.JSONObject.NULL)
            o.put("temperatureC", r.temperatureC ?: org.json.JSONObject.NULL)
            o.put("rainMm", r.rainMm ?: org.json.JSONObject.NULL)
            o.put("photoPath", r.photoPath ?: org.json.JSONObject.NULL)
            o.put("createdAt", r.createdAt)
            o.put("shared", r.shared)
            arr.put(o)
        }
        root.put("readings", arr)
        return root.toString(2)
    }

    // --------------------------------------------------------------- auth
    fun login(email: String, password: String) {
        viewModelScope.launch {
            _busy.value = true
            val result = repo.login(email, password)
            _busy.value = false
            result.onSuccess { u ->
                prefs.edit().putString("email", u.email).apply()
                _user.value = u
            }.onFailure { _message.value = it.message ?: "Login failed." }
        }
    }

    fun register(name: String, email: String, password: String, confirm: String) {
        if (password != confirm) {
            _message.value = "Passwords do not match."
            return
        }
        viewModelScope.launch {
            _busy.value = true
            val result = repo.register(name, email, password)
            _busy.value = false
            result.onSuccess { u ->
                prefs.edit().putString("email", u.email).apply()
                _user.value = u
                _message.value = "Account created. Welcome, ${u.name}!"
            }.onFailure { _message.value = it.message ?: "Registration failed." }
        }
    }

    fun logout() {
        prefs.edit().remove("email").apply()
        _user.value = null
        _weather.value = null
        stopCommunity()
        _community.value = emptyList()
        _message.value = null
    }

    // ---------------------------------------------------- sensor -> API
    fun loadWeather(latitude: Double, longitude: Double) {
        viewModelScope.launch {
            _weatherLoading.value = true
            val result = repo.fetchWeather(latitude, longitude)
            _weatherLoading.value = false
            result.onSuccess { _weather.value = it }
                .onFailure { _message.value = it.message ?: "Weather request failed." }
        }
    }

    // ---------------------------------------------------------- readings
    fun saveReading(
        station: String,
        score: Int,
        note: String,
        latitude: Double?,
        longitude: Double?,
        photoPath: String?,
        onDone: (Boolean) -> Unit
    ) {
        val owner = _user.value?.email
        if (owner == null) {
            onDone(false)
            return
        }
        if (station.isBlank()) {
            _message.value = "Please enter a station name."
            onDone(false)
            return
        }
        viewModelScope.launch {
            try {
                repo.addReading(
                    ownerEmail = owner,
                    station = station,
                    score = score.coerceIn(0, 100),
                    note = note,
                    latitude = latitude,
                    longitude = longitude,
                    temperatureC = _weather.value?.temperature,
                    rainMm = _weather.value?.rain,
                    photoPath = photoPath
                )
                _message.value = "Reading saved."
                onDone(true)
            } catch (e: Exception) {
                _message.value = e.message ?: "Could not save the reading."
                onDone(false)
            }
        }
    }

    fun deleteReading(reading: ReadingEntity) {
        viewModelScope.launch {
            repo.deleteReading(reading)
            _message.value = "Reading deleted."
        }
    }

    fun shareReading(reading: ReadingEntity) {
        // Guard: never share the same reading twice (double taps used to create duplicates).
        if (reading.shared) return
        if (!sharingIds.add(reading.id)) return
        val name = _user.value?.name ?: "Anonymous"

        // Optimistic: mark as shared immediately so the button disappears while the write runs.
        viewModelScope.launch { repo.markShared(reading.id, true) }

        repo.shareReading(reading, name) { ok, err ->
            sharingIds.remove(reading.id)
            viewModelScope.launch {
                if (ok) {
                    _message.value = "Shared to the community board."
                } else {
                    repo.markShared(reading.id, false) // rollback so the user can retry
                    _message.value = "Share failed: ${err ?: "unknown error"}"
                }
            }
        }
    }

    // ---------------------------------------------------------- community
    fun startCommunity() {
        if (listener != null) return
        _communityError.value = null
        listener = repo.listenCommunity(
            onChange = { _community.value = it },
            onError = { _communityError.value = it }
        )
    }

    fun stopCommunity() {
        listener?.remove()
        listener = null
    }

    override fun onCleared() {
        super.onCleared()
        stopCommunity()
    }
}
