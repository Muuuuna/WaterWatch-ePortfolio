package com.example.a206714_yurunhe_lab5.data

import kotlinx.coroutines.flow.Flow

/**
 * Lab 5 - Part 2, item 4: the Repository.
 *
 * The repository sits between the ViewModel and the DAO. The ViewModel never sees
 * Room at all: it only sees this class. That keeps the database swappable and makes
 * the ViewModel easy to test.
 */
class ReadingRepository(private val dao: ReadingDao) {

    /** Observable list of all readings, straight from the DAO. */
    val allReadings: Flow<List<ReadingEntity>> = dao.getAll()

    suspend fun insert(reading: ReadingEntity) = dao.insert(reading)

    suspend fun delete(reading: ReadingEntity) = dao.delete(reading)

    suspend fun clear() = dao.clear()
}
