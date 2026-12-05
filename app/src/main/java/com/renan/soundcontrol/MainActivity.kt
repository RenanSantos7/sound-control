package com.renan.soundcontrol

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.renan.soundcontrol.media.MediaNotificationListener
import com.renan.soundcontrol.service.ControlForegroundService

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                PrototypeScreen()
            }
        }
    }

    @Composable
    private fun PrototypeScreen() {
        var overlayGranted by remember { mutableStateOf(Settings.canDrawOverlays(this@MainActivity)) }
        var notificationsGranted by remember {
            mutableStateOf(hasPermission(this@MainActivity, Manifest.permission.POST_NOTIFICATIONS))
        }
        var listenerGranted by remember { mutableStateOf(isNotificationAccessEnabled(this@MainActivity)) }

        val overlayLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            overlayGranted = Settings.canDrawOverlays(this@MainActivity)
        }
        val notificationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
            notificationsGranted = it
        }
        val listenerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            listenerGranted = isNotificationAccessEnabled(this@MainActivity)
        }

        val lifecycleOwner = LocalLifecycleOwner.current
        DisposableEffect(lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    overlayGranted = Settings.canDrawOverlays(this@MainActivity)
                    notificationsGranted = hasPermission(this@MainActivity, Manifest.permission.POST_NOTIFICATIONS)
                    listenerGranted = isNotificationAccessEnabled(this@MainActivity)
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.prototype_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(stringResource(R.string.permission_overlay, overlayGranted.toString()))
            Text(stringResource(R.string.permission_notifications, notificationsGranted.toString()))
            Text(stringResource(R.string.permission_listener, listenerGranted.toString()))
            Button(onClick = {
                startOrRequest(
                    overlayGranted = overlayGranted,
                    notificationsGranted = notificationsGranted,
                    listenerGranted = listenerGranted,
                    overlayLauncher = overlayLauncher,
                    notificationLauncher = notificationLauncher,
                    listenerLauncher = listenerLauncher,
                )
            }) {
                Text(stringResource(R.string.action_start_overlay))
            }
            Button(onClick = {
                stopService(Intent(this@MainActivity, ControlForegroundService::class.java))
            }) {
                Text(stringResource(R.string.action_stop_overlay))
            }
        }
    }

    private fun startOrRequest(
        overlayGranted: Boolean,
        notificationsGranted: Boolean,
        listenerGranted: Boolean,
        overlayLauncher: ActivityResultLauncher<Intent>,
        notificationLauncher: ActivityResultLauncher<String>,
        listenerLauncher: ActivityResultLauncher<Intent>,
    ) {
        when {
            !overlayGranted -> overlayLauncher.launch(
                Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName"),
                ),
            )
            !notificationsGranted -> notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            !listenerGranted -> listenerLauncher.launch(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            else -> startForegroundService(Intent(this, ControlForegroundService::class.java))
        }
    }

    private fun hasPermission(context: Context, permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    private fun isNotificationAccessEnabled(context: Context): Boolean {
        val enabled = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners").orEmpty()
        val component = ComponentName(context, MediaNotificationListener::class.java).flattenToString()
        return enabled.split(':').contains(component)
    }
}
