package com.abnuj.newsapp.counterService

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Binder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.lang.Exception

/**
 * 1. bound and foreground service
 * 1.1 create nofitication channel , then create notification
 * 2. start, update, and stop the notification
 * 3. manager counter value
 */
class AbnujCounterService() : Service() {
    companion object {
        const val ACTION_STOP_TIMER = "ACTION_STOP_TIMER"
    }

    private val context = this
    val serviceScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    var timerJob: Job? = null

    private val _isServiceRunning = MutableStateFlow(true)
      val isServiceRunning = _isServiceRunning.asStateFlow()

    private val _timerValue = MutableStateFlow(0)
    val timerValue: StateFlow<Int> = _timerValue.asStateFlow()

    val notificationChannelId = "counter_notification_id"
    val notificationId = 101

    private val binder = AbnujCounterBinder()

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startTimer()
        startForegroundService()
    }

    private fun startTimer() {
        timerJob = serviceScope.launch {
            while (isActive) {
                _isServiceRunning.value = true
                delay(1000)
                _timerValue.value = _timerValue.value + 1
                // update Notification for new value
                updateNotification()
            }
        }
    }

    fun stopTimerService() {
        _isServiceRunning.value = false
        _timerValue.value = 0
        printLog("on stop timer service")
        timerJob?.cancel()
        serviceScope.cancel()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun updateNotification() {
        try {
            val notification = createNotification()
            val notiManager = context.getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            notiManager.notify(notificationId, notification)
        } catch (_: Exception) {
        }
    }

    override fun onBind(p0: Intent?): IBinder? {
        return binder
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP_TIMER -> stopTimerService()
        }
        return START_STICKY
    }

    fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                notificationChannelId, "Timer Notificaiton",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "show abnuj timer progress bar"
                this.importance = NotificationManager.IMPORTANCE_DEFAULT
            }
            val notiManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notiManager.createNotificationChannel(channel)
        }
    }

    fun createNotification(): Notification {
        val stopServiceIntent =
            Intent(context, TimerBroadcast::class.java).apply { action = ACTION_STOP_TIMER }
        val stopNotiPendingIntent = PendingIntent.getBroadcast(
            context, 1, stopServiceIntent,
            PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(this, notificationChannelId).apply {
            setContentTitle("Timer Notification Title")
            setContentText("timer value:${_timerValue.value}")
            setOngoing(true)
            setSmallIcon(android.R.drawable.star_on)
        }
        notification.addAction(
            android.R.drawable.ic_menu_close_clear_cancel,
            "Stop Counter",
            stopNotiPendingIntent
        )
        return notification.build()
    }

    fun startForegroundService() {
        val notification = createNotification()
        startForeground(notificationId, notification)
    }


    inner class AbnujCounterBinder() : Binder() {
        fun getService(): AbnujCounterService = this@AbnujCounterService
    }
}