package com.renan.soundcontrol

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.renan.soundcontrol.media.MediaNotificationListener
import com.renan.soundcontrol.permission.PermissionChecklist
import com.renan.soundcontrol.service.ControlForegroundService

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                OnboardingScreen()
            }
        }
    }

    @Composable
    private fun OnboardingScreen() {
        var checklist by remember { mutableStateOf(readChecklist()) }
        var notificationDenied by remember { mutableStateOf(false) }

        fun refresh() {
            checklist = readChecklist()
        }

        val overlayLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            refresh()
        }
        val notificationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            refresh()
            notificationDenied = !granted
        }
        val listenerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            refresh()
        }

        val lifecycleOwner = LocalLifecycleOwner.current
        DisposableEffect(lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) refresh()
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }

        Scaffold { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = stringResource(R.string.onboarding_title),
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    text = stringResource(R.string.onboarding_description),
                    style = MaterialTheme.typography.bodyMedium,
                )
                PermissionItem(
                    title = stringResource(R.string.permission_overlay_title),
                    description = stringResource(R.string.permission_overlay_description),
                    granted = checklist.overlay,
                    onRequest = {
                        overlayLauncher.launch(
                            Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                "package:${this@MainActivity.packageName}".toUri(),
                            ),
                        )
                    },
                )
                PermissionItem(
                    title = stringResource(R.string.permission_notifications_title),
                    description = stringResource(R.string.permission_notifications_description),
                    granted = checklist.notifications,
                    onRequest = {
                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    },
                )
                PermissionItem(
                    title = stringResource(R.string.permission_listener_title),
                    description = stringResource(R.string.permission_listener_description),
                    granted = checklist.notificationAccess,
                    onRequest = {
                        listenerLauncher.launch(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                    },
                )
                if (notificationDenied && !checklist.notifications) {
                    Text(
                        text = stringResource(R.string.permission_denied_message),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Button(
                    enabled = checklist.allGranted,
                    onClick = {
                        startForegroundService(Intent(this@MainActivity, ControlForegroundService::class.java))
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.action_start_service))
                }
                OutlinedButton(
                    onClick = { stopService(Intent(this@MainActivity, ControlForegroundService::class.java)) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.action_stop_service))
                }
            }
        }
    }

    @Composable
    private fun PermissionItem(
        title: String,
        description: String,
        granted: Boolean,
        onRequest: () -> Unit,
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(text = description, style = MaterialTheme.typography.bodySmall)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(if (granted) R.string.permission_granted else R.string.permission_pending),
                        style = MaterialTheme.typography.labelMedium,
                    )
                    OutlinedButton(onClick = onRequest, enabled = !granted) {
                        Text(stringResource(R.string.action_grant))
                    }
                }
            }
        }
    }

    private fun readChecklist(): PermissionChecklist = PermissionChecklist(
        overlay = Settings.canDrawOverlays(this),
        notifications = hasPermission(this, Manifest.permission.POST_NOTIFICATIONS),
        notificationAccess = isNotificationAccessEnabled(this),
    )

    private fun hasPermission(context: Context, permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    private fun isNotificationAccessEnabled(context: Context): Boolean {
        val enabled = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners").orEmpty()
        val component = ComponentName(context, MediaNotificationListener::class.java).flattenToString()
        return enabled.split(':').contains(component)
    }
}
