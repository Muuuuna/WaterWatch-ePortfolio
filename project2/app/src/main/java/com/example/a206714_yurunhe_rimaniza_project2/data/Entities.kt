package com.example.a206714_yurunhe_rimaniza_project2.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Local account. Passwords are stored as a salted SHA-256 hash, never in plain text. */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val email: String,
    val name: String,
    val passwordHash: String,
    val createdAt: Long
)

/** One field reading. Saved locally in Room; optionally shared to Firestore. */
@Entity(tableName = "readings")
data class ReadingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val station: String,
    val score: Int,
    val note: String,
    val latitude: Double?,
    val longitude: Double?,
    val temperatureC: Double?,
    val rainMm: Double?,
    val photoPath: String?,
    val createdAt: Long,
    val ownerEmail: String,
    val shared: Boolean = false
)
