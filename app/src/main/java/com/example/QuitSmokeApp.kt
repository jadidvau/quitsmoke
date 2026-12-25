package com.example

import android.app.Application
import com.example.data.local.QuitSmokeDatabase
import com.example.data.local.UserPreferences
import com.example.data.repository.QuitSmokeRepository
import com.example.data.update.AppUpdater
import com.example.notifications.ReminderWorker

class AppContainer(application: Application) {
    val database: QuitSmokeDatabase = QuitSmokeDatabase.getInstance(application)
    val userPreferences: UserPreferences = UserPreferences(application)
    val repository: QuitSmokeRepository = QuitSmokeRepository(
        dao = database.quitSmokeDao(),
        prefs = userPreferences
    )
    val appUpdater: AppUpdater = AppUpdater(application)
}

class QuitSmokeApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        ReminderWorker.createChannel(this)
    }
}
