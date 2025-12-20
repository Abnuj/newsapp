package com.abnuj.newsapp.counterService

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.intl.Locale
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.nio.file.WatchEvent

@Composable
fun AbnujTimerScreen() {
    val abnujTimerViemodel: AbnujTimerViemodel = hiltViewModel()
    val counterState: AbnujCounterUiState.counterValue by abnujTimerViemodel.counterUiValue.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize()
    ) {
        Text("counter value is ${counterState.value}")
        Button(onClick = {
            Toast.makeText(
                context,
                "STARTING counter",
                Toast.LENGTH_SHORT
            ).show()
            abnujTimerViemodel.startService()
        }) {
            Text("starting Service")
        }
        Button(onClick = {
            Toast.makeText(
                context,
                "Stopping counter",
                Toast.LENGTH_SHORT
            ).show()
            abnujTimerViemodel.stopService()
        }) {
            Text("Stop Service")
        }
    }
}