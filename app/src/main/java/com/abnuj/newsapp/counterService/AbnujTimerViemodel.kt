package com.abnuj.newsapp.counterService

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AbnujTimerViemodel @Inject constructor (val application: Application): ViewModel(){

    private var abnujCounterService: AbnujCounterService? = null
    private var isBound = false
    private var collectionJob: Job? = null
    private val _counterUiValue  = MutableStateFlow(AbnujCounterUiState.counterValue(0))
    val counterUiValue = _counterUiValue.asStateFlow()
    init {
        observerFlow()
    }

    private fun observerFlow() {
        abnujCounterService?.let { service ->
            viewModelScope.launch (Dispatchers.IO){
                service.isServiceRunning.collect {isrunning ->
                    if(!isrunning){
                        stopService()
                    }
                }
            }
        }
    }

    private val serviceConnection = object : ServiceConnection  {
        override fun onServiceConnected(
            name: ComponentName?,
            service: IBinder?
        ) {
            printLog("on service connected")
            val binder = service as AbnujCounterService.AbnujCounterBinder
            abnujCounterService = binder.getService()
            isBound = true
            observeServiceState()
        }

        private fun observeServiceState() {
       collectionJob =  abnujCounterService?.let {
              viewModelScope.launch {
                  it.timerValue.collect {
                      _counterUiValue.value = AbnujCounterUiState.counterValue(it)
                  }
              }
          }
        }

        override fun onServiceDisconnected(p0: ComponentName?) {
            printLog("on service disconnected")
            abnujCounterService = null
            isBound = false
            collectionJob?.cancel()
        }

    }

    fun startService(){
        val intent = Intent(application, AbnujCounterService::class.java)
        // start foreground and bound service -> we have to start
        application.startForegroundService(intent)
        // start bound service
        application.bindService(intent,serviceConnection, Context.BIND_AUTO_CREATE)
    }

    fun stopService(){
        if(isBound){
            application.unbindService(serviceConnection)
            abnujCounterService?.stopTimerService()
            isBound = false
        }
    }

    override fun onCleared() {
        if(isBound){
            application.unbindService(serviceConnection)
        }
        super.onCleared()
    }
}

fun Any.printLog(msg: String){
    Log.d("ACS", "$msg ")
}