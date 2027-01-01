package com.example.a206714_yurunhe_lab5.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Lab 5 - Part 2, item 2: the DAO (Data Access Object).
 *
 * The DAO is an interface; Room writes the implementation. Each method is either
 * a @Query / @Insert / @Delete annotation, and the compiler checks the SQL against
 * the entity at build time.
 *
 * getAll() returns Flow<List<ReadingEntity>>, so the UI is notified automatically
 * whenever the table changes - no manual refresh is needed.
 */
@Dao
interface ReadingDao {

    /** Insert one reading. REPLACE keeps the code safe if the same id is inserted twice. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reading: ReadingEntity)

    /** Every reading, newest first. Flow = observable stream. */
    @Query("SELECT * FROM readings ORDER BY id DESC")
    fun getAll(): Flow<List<ReadingEntity>>

    /** Optional: delete one row. */
    @Delete
    suspend fun delete(reading: ReadingEntity)

    /** Optional: empty the table (used by the "Clear all" button). */
    @Query("DELETE FROM readings")
    suspend fun clear()
}
