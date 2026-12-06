package com.example.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.di.AppContainer
import com.example.navigation.AppScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class NoorViewModel(application: Application) : AndroidViewModel(application) {

    private val _appState = MutableStateFlow<AppState?>(null)
    val appState: StateFlow<AppState?> = _appState.asStateFlow()

    private val _isHydrated = MutableStateFlow(false)
    val isHydrated: StateFlow<Boolean> = _isHydrated.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val app = getApplication<Application>()
            val container = AppContainer.getInstance(app)
            val repository = container.settingsRepository
            val snapshot = repository.ensureHydrated()
            val initialScreen = if (snapshot.onboardingCompleted) {
                AppScreen.DASHBOARD
            } else {
                AppScreen.ONBOARDING
            }
            val hydratedState = AppState(
                initialScreen = initialScreen,
                repository = repository
            )
            withContext(Dispatchers.Main.immediate) {
                _appState.value = hydratedState
                _isHydrated.value = true
            }
            repository.settingsFlow.collectLatest { latestSnapshot ->
                withContext(Dispatchers.Main.immediate) {
                    hydratedState.syncSnapshot(latestSnapshot)
                }
            }
        }
    }
}
