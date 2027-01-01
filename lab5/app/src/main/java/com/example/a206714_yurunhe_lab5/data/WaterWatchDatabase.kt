package com.example.a206714_yurunhe_lab5.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Lab 5 - Part 2, item 3: the Room database, as a singleton.
 *
 * Why a singleton: building a database is expensive and the whole app must share
 * the same instance, otherwise two connections would keep separate caches.
 * @Volatile + synchronized guarantee that only one instance is created even if
 * two threads ask for it at the same time.
 */
@Database(
    entities = [ReadingEntity::class],
    version = 1,
    exportSchema = false
)
abstract class WaterWatchDatabase : RoomDatabase() {

    abstract fun readingDao(): ReadingDao

    companion object {
        @Volatile
        private var INSTANCE: WaterWatchDatabase? = null

        fun getInstance(context: Context): WaterWatchDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    WaterWatchDatabase::class.java,
                    "waterwatch.db"
                ).build().also { INSTANCE = it }
            }
    }
}
