package com.perezagruzka.app

import android.app.Application
import androidx.room.Room
import com.perezagruzka.app.data.MeetingDatabase
import com.perezagruzka.app.data.MeetingRepository
import com.perezagruzka.app.data.UserPreferences

class PerezagruzkaApplication : Application() {
    private val database by lazy {
        Room.databaseBuilder(this, MeetingDatabase::class.java, "meetings.db").build()
    }

    val meetingRepository by lazy { MeetingRepository(database.meetingDao()) }
    val userPreferences by lazy { UserPreferences(this) }
}
