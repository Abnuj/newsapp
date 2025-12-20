package com.abnuj.newsapp.counterService

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class TimerBroadcast: BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val abnujTimerIntent = Intent(context, AbnujCounterService::class.java)
        intent?.apply {
            abnujTimerIntent.action = this.action
        }
        context.startForegroundService(abnujTimerIntent)
    }
}