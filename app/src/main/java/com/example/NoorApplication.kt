package com.example

import android.app.Application
import com.example.di.AppContainer
import com.example.notifications.PrayerWorkScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NoorApplication : Application() {

    val container: AppContainer by lazy {
        AppContainer.initialize(this)
    }

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        val initializedContainer = container
        appScope.launch {
            runCatching {
                initializedContainer.settingsRepository.ensureHydrated()
            }
        }
        PrayerWorkScheduler.schedulePeriodicWatchdog(this)
    }
}
