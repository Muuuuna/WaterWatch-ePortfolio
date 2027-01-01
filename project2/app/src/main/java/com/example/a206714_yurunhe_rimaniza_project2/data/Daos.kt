package com.example.a206714_yurunhe_rimaniza_project2.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: UserEntity)

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun findByEmail(email: String): UserEntity?
}

@Dao
interface ReadingDao {
    @Query("SELECT * FROM readings WHERE ownerEmail = :owner ORDER BY createdAt DESC")
    fun observeByOwner(owner: String): Flow<List<ReadingEntity>>

    @Query("SELECT * FROM readings WHERE ownerEmail = :owner ORDER BY createdAt DESC")
    suspend fun listByOwner(owner: String): List<ReadingEntity>

    @Query("SELECT * FROM readings WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): ReadingEntity?

    @Insert
    suspend fun insert(reading: ReadingEntity): Long

    @Delete
    suspend fun delete(reading: ReadingEntity)

    @Query("UPDATE readings SET shared = :shared WHERE id = :id")
    suspend fun setShared(id: Long, shared: Boolean)
}
