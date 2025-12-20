package com.abnuj.newsapp.counterService

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Binder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.abnuj.newsapp.MainActivity
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow


/**
 * COUNTER SERVICE with proper notification updates
 *
 * KEY FEATURES:
 * - Timer updates every second (even in background)
 * - Notification shows TIMER value (not counter)
 * - Popup triggers at 10 seconds exactly once
 * - Counter operations are separate from timer
 */
class CounterService : Service() {

    companion object {
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "counter_service_channel"
        private const val TIMER_INTERVAL_MS = 1000L
        private const val TIME_LIMIT_SECONDS = 10
    }

    // Binder for client communication
    private val binder = CounterBinder()

    // Service scope for coroutines
    private val serviceScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var timerJob: Job? = null

    // SEPARATE STATE: Counter and Timer are independent
    private val _counter = MutableStateFlow(0)
    val counter: StateFlow<Int> = _counter.asStateFlow()

    private val _timeInSeconds = MutableStateFlow(0)
    val timeInSeconds: StateFlow<Int> = _timeInSeconds.asStateFlow()

    // ONE-TIME POPUP EVENT: Triggers exactly once at 10 seconds
    private val _timeUpEvent = MutableStateFlow(false)
    val timeUpEvent: StateFlow<Boolean> = _timeUpEvent.asStateFlow()

    private var hasShownPopup = false // Prevent multiple popups

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForegroundService()
        startTimer()
    }

    override fun onBind(intent: Intent): IBinder = binder

    override fun onDestroy() {
        timerJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    /**
     * COUNTER OPERATIONS: Independent of timer
     */
    fun incrementCounter() {
        _counter.value += 1
        // Note: We don't update notification here - only timer updates notification
    }

    fun decrementCounter() {
        _counter.value -= 1
        // Note: We don't update notification here - only timer updates notification
    }

    /**
     * RESET TIMER: For testing purposes
     */
    fun resetTimer() {
        _timeInSeconds.value = 0
        hasShownPopup = false
        _timeUpEvent.value = false
        updateNotification() // Update notification with reset timer
    }

    /**
     * EVENT CONSUMPTION: Reset popup event after UI shows dialog
     */
    fun resetTimeUpEvent() {
        _timeUpEvent.value = false
    }

    /**
     * TIMER LOGIC: Runs continuously and updates notification
     */
    private fun startTimer() {
        timerJob = serviceScope.launch {
            while (isActive) {
                delay(TIMER_INTERVAL_MS)

                // INCREMENT TIMER
                _timeInSeconds.value += 1
                val currentTime = _timeInSeconds.value

                // UPDATE NOTIFICATION with new timer value
                updateNotification()

                // POPUP TRIGGER: Show exactly once when reaching time limit
                if (currentTime == TIME_LIMIT_SECONDS && !hasShownPopup) {
                    hasShownPopup = true
                    _timeUpEvent.value = true
                    // Note: Timer continues running even after popup
                }

                // Optional: Reset timer after a certain limit (e.g., 60 seconds)
                // if (currentTime >= 60) {
                //     resetTimer()
                // }
            }
        }
    }

    /**
     * NOTIFICATION CHANNEL: Required for Android 8+
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Timer Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows timer progress"
                setShowBadge(false)
                enableVibration(false)
                setSound(null, null)
            }

            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * START FOREGROUND: Initial notification
     */
    private fun startForegroundService() {
        val notification = buildNotification()
        startForeground(NOTIFICATION_ID, notification)
    }

    /**
     * UPDATE NOTIFICATION: Called every second with new timer value
     */
    private fun updateNotification() {
        try {
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.notify(NOTIFICATION_ID, buildNotification())
        } catch (e: Exception) {
            // Handle notification update errors gracefully
            e.printStackTrace()
        }
    }

    /**
     * BUILD NOTIFICATION: Shows TIMER value (not counter)
     */
    private fun buildNotification(): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )

        val currentTime = _timeInSeconds.value
        val currentCounter = _counter.value

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Timer Service Running")
            .setContentText("Timer: ${currentTime}s | Counter: $currentCounter")
            .setSmallIcon(android.R.drawable.ic_menu_info_details) // Timer icon
            .setContentIntent(pendingIntent)
            .setOngoing(true) // Cannot be dismissed
            .setSilent(true) // No sound/vibration for updates
            .setOnlyAlertOnce(true) // Only alert on first show, not updates
            .build()
    }

    /**
     * BINDER: Provides access to service methods
     */
    inner class CounterBinder : Binder() {
        fun getService(): CounterService = this@CounterService
    }
}