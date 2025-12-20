package com.abnuj.newsapp.counterService


import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Build
import android.os.IBinder
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * VIEWMODEL PURPOSE:
 * - Bridge between Service and UI
 * - Manages service binding/unbinding
 * - Combines multiple service StateFlows into single UiState
 * - Handles lifecycle-aware operations
 * - NO BUSINESS LOGIC - just coordination
 *
 * WHY ANDROIDVIEWMODEL?
 * - Need Application context for service binding
 * - Survives configuration changes
 * - Automatically cleans up in onCleared()
 */

class CounterViewModel(application: Application) : AndroidViewModel(application) {

    private var counterService: CounterService? = null
    private var isBound = false

    private val _uiState = MutableStateFlow(CounterUiState())
    val uiState: StateFlow<CounterUiState> = _uiState.asStateFlow()

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as CounterService.CounterBinder
            counterService = binder.getService()
            isBound = true

            observeServiceState()
            updateServiceRunningState(true)
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            counterService = null
            isBound = false
            updateServiceRunningState(false)
        }
    }

    /**
     * OBSERVE SERVICE STATE: Combine all service StateFlows
     */
    private fun observeServiceState() {
        counterService?.let { service ->
            viewModelScope.launch {
                combine(
                    service.counter,
                    service.timeInSeconds,
                    service.timeUpEvent
                ) { count, time, showDialog ->
                    CounterUiState(
                        count = count,
                        timeInSeconds = time,
                        isServiceRunning = isBound,
                        showTimeUpDialog = showDialog
                    )
                }.collect { newState ->
                    _uiState.value = newState
                }
            }
        }
    }

    private fun updateServiceRunningState(isRunning: Boolean) {
        _uiState.value = _uiState.value.copy(isServiceRunning = isRunning)
    }

    /**
     * UI ACTIONS: Forward to service
     */
    fun startService() {
        val intent = Intent(getApplication(), CounterService::class.java)

        // Start foreground service
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getApplication<Application>().startForegroundService(intent)
        } else {
            getApplication<Application>().startService(intent)
        }

        // Bind to service
        getApplication<Application>().bindService(
            intent,
            serviceConnection,
            Context.BIND_AUTO_CREATE
        )
    }

    fun stopService() {
        // Unbind first
        if (isBound) {
            getApplication<Application>().unbindService(serviceConnection)
            isBound = false
        }

        // Stop service
        val intent = Intent(getApplication(), CounterService::class.java)
        getApplication<Application>().stopService(intent)

        // Reset UI state
        _uiState.value = CounterUiState()
    }

    fun incrementCounter() {
        counterService?.incrementCounter()
    }

    fun decrementCounter() {
        counterService?.decrementCounter()
    }

    fun resetTimer() {
        counterService?.resetTimer()
    }

    fun onTimeUpDialogDismissed() {
        counterService?.resetTimeUpEvent()
    }

    override fun onCleared() {
        if (isBound) {
            getApplication<Application>().unbindService(serviceConnection)
        }
        super.onCleared()
    }
}