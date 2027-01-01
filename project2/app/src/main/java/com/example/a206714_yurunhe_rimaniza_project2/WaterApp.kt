package com.example.a206714_yurunhe_rimaniza_project2

import android.app.Application
import com.example.a206714_yurunhe_rimaniza_project2.data.WaterDatabase
import com.example.a206714_yurunhe_rimaniza_project2.data.WaterRepository

class WaterApp : Application() {

    lateinit var database: WaterDatabase
        private set

    lateinit var repository: WaterRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = WaterDatabase.get(this)
        repository = WaterRepository(database.userDao(), database.readingDao())
    }
}
