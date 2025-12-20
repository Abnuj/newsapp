package com.abnuj.newsapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.abnuj.newsapp.counterService.AbnujTimerScreen
import com.abnuj.newsapp.counterService.CounterScreen
import com.abnuj.newsapp.counterService.CounterViewModel
import com.abnuj.newsapp.ui.theme.NewsappTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    /**
     * PERMISSION HANDLING: For notification permission (Android 13+)
     */
    private val permissionRequestLaunch =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (!isGranted) {
                // thanks for permission
                Toast.makeText(this, "Thanks for permission", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "We need permission", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        requestNotificationPermission()

        setContent {
            NewsappTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AbnujTimerScreen()
                }
            }
        }
    }


    /**
     * PERMISSION REQUEST: Required for notifications on Android 13+
     */
    private fun requestNotificationPermission() {
        val premission = Manifest.permission.POST_NOTIFICATIONS
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    premission
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                // we have permission continue
            } else {
                // ask for permission
                permissionRequestLaunch.launch(premission)

            }
        }
    }


}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    NewsappTheme {
        Greeting("Android")
    }
}