package com.sistemkp.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.sistemkp.app.designsystem.KpAppTheme
import com.sistemkp.app.navigation.KpRootNavHost
import dagger.hilt.android.AndroidEntryPoint

/**
 * Single-activity entry point for the app.
 * Annotated with @AndroidEntryPoint to enable Hilt injection.
 * Sets up the Compose content tree: KpAppTheme wrapping KpRootNavHost.
 *
 * Screen orientation is locked to portrait via AndroidManifest.xml
 * (android:screenOrientation="portrait").
 *
 * Deep link handling from FCM notifications is done inside [KpRootNavHost]
 * via the NavController. The NavController automatically handles intent data
 * when the activity receives a new intent (R12.4).
 *
 * Requirements: 12.4, 27.2
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        // Izin diberikan atau ditolak
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        askNotificationPermission()
        setContent {
            KpAppTheme {
                KpRootNavHost()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Deep link handling is done inside KpRootNavHost via NavController.
        // The NavController automatically handles intent data when the activity
        // receives a new intent from an FCM notification tap (R12.4).
        setIntent(intent)
    }

    private fun askNotificationPermission() {
        // Hanya perlu meminta izin secara eksplisit di Android 13+ (API 33)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            ) {
                // Izin sudah ada
            } else {
                // Minta izin
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
