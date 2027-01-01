package com.example.a206714_yurunhe_lab5.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Lab 5 - Part 2, item 1: the Entity.
 *
 * A Room entity is a data class annotated with @Entity. Each instance becomes one
 * row in the table. The table is called "readings" and the primary key is generated
 * automatically by SQLite (autoGenerate = true), so id = 0 means "not inserted yet".
 */
@Entity(tableName = "readings")
data class ReadingEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val place: String,
    val score: Int,
    val note: String = ""
) {
    /** Derived value: computed from score, never stored in the database. */
    val status: String
        get() = when {
            score >= 80 -> "Good"
            score >= 50 -> "Moderate"
            else -> "Poor"
        }
}
