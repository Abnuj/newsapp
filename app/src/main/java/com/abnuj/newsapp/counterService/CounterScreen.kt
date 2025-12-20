package com.abnuj.newsapp.counterService
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CounterScreen(
    viewModel: CounterViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // POPUP DIALOG: Shows when timer reaches 10 seconds
    if (uiState.showTimeUpDialog) {
        TimeUpDialog(
            currentTime = uiState.timeInSeconds,
            onDismiss = { viewModel.onTimeUpDialogDismissed() }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {

        // SERVICE STATUS
        ServiceStatusCard(
            isRunning = uiState.isServiceRunning,
            timeInSeconds = uiState.timeInSeconds
        )

        Spacer(modifier = Modifier.height(8.dp))

        // VALUES DISPLAY
        ValuesDisplay(
            count = uiState.count,
            timeInSeconds = uiState.timeInSeconds
        )

        Spacer(modifier = Modifier.height(8.dp))

        // COUNTER CONTROLS
        CounterControls(
            onIncrement = viewModel::incrementCounter,
            onDecrement = viewModel::decrementCounter,
            enabled = uiState.isServiceRunning
        )

        Spacer(modifier = Modifier.height(16.dp))

        // SERVICE CONTROLS
        ServiceControls(
            isServiceRunning = uiState.isServiceRunning,
            onStartService = viewModel::startService,
            onStopService = viewModel::stopService
        )

        // RESET BUTTON (for testing)
        if (uiState.isServiceRunning) {
            Button(
                onClick = viewModel::resetTimer,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.tertiary
                )
            ) {
                Text("🔄 Reset Timer")
            }
        }
    }
}

@Composable
private fun ServiceStatusCard(
    isRunning: Boolean,
    timeInSeconds: Int
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isRunning)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (isRunning) "🟢 Service Running" else "🔴 Service Stopped",
                style = MaterialTheme.typography.titleMedium
            )
            if (isRunning) {
                Text(
                    text = "Check notification for live timer updates",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ValuesDisplay(count: Int, timeInSeconds: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(32.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // COUNTER VALUE
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$count",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Counter",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // TIMER VALUE
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${timeInSeconds}s",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = if (timeInSeconds >= 10)
                    MaterialTheme.colorScheme.error
                else
                    MaterialTheme.colorScheme.secondary
            )
            Text(
                text = "Timer",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CounterControls(
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    enabled: Boolean
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Button(
            onClick = onDecrement,
            enabled = enabled
        ) {
            Text("➖ Decrement")
        }

        Button(
            onClick = onIncrement,
            enabled = enabled
        ) {
            Text("➕ Increment")
        }
    }
}

@Composable
private fun ServiceControls(
    isServiceRunning: Boolean,
    onStartService: () -> Unit,
    onStopService: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Button(
            onClick = onStartService,
            enabled = !isServiceRunning,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary
            )
        ) {
            Text("🚀 Start Service")
        }

        Button(
            onClick = onStopService,
            enabled = isServiceRunning,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error
            )
        ) {
            Text("🛑 Stop Service")
        }
    }
}

/**
 * POPUP DIALOG: Shows when timer reaches 10 seconds
 *
 * WHEN IT SHOWS:
 * - Exactly when timer hits 10 seconds
 * - Only once (until reset)
 * - Even if app was in background
 * - Survives configuration changes
 */
@Composable
private fun TimeUpDialog(
    currentTime: Int,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("⏰ Time Limit Reached!")
        },
        text = {
            Text("Timer has reached $currentTime seconds.\n\nThe timer continues running in the background.")
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Got it!")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}