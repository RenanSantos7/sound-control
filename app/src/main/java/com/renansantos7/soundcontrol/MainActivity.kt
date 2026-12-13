package com.renansantos7.soundcontrol

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.renansantos7.soundcontrol.macro.MacroTokenStore
import com.renansantos7.soundcontrol.permission.SystemPermissionState
import com.renansantos7.soundcontrol.service.ControlForegroundService
import com.renansantos7.soundcontrol.service.NotificationFactory
import com.renansantos7.soundcontrol.service.ServiceStateHolder
import com.renansantos7.soundcontrol.shortcut.AppIcon
import com.renansantos7.soundcontrol.shortcut.AppPickerDialog
import com.renansantos7.soundcontrol.shortcut.InstalledApp
import com.renansantos7.soundcontrol.shortcut.InstalledAppsProvider
import com.renansantos7.soundcontrol.shortcut.ShortcutRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private val shortcutRepository: ShortcutRepository by lazy { ShortcutRepository.create(this) }
    private val installedApps: InstalledAppsProvider by lazy { InstalledAppsProvider(this) }
    private val macroTokens: MacroTokenStore by lazy { MacroTokenStore(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ServiceStateHolder.init(applicationContext)
        WindowCompat.setDecorFitsSystemWindows(window, true)
        applyStatusBarAppearance()
        setContent {
            val context = LocalContext.current
            val colorScheme = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                dynamicDarkColorScheme(context)
            } else {
                darkColorScheme()
            }
            MaterialTheme(colorScheme = colorScheme) {
                ControlScreen()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        applyStatusBarAppearance()
    }

    private fun applyStatusBarAppearance() {
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = false
    }

    @Composable
    private fun ControlScreen() {
        var checklist by remember { mutableStateOf(readChecklist()) }
        var notificationDenied by remember { mutableStateOf(false) }
        var shortcuts by remember { mutableStateOf(List(ShortcutRepository.SLOT_COUNT) { null as String? }) }
        var apps by remember { mutableStateOf<List<InstalledApp>>(emptyList()) }
        var pickerSlot by remember { mutableStateOf<Int?>(null) }
        var removalSlot by remember { mutableStateOf<Int?>(null) }
        val running by ServiceStateHolder.running.collectAsStateWithLifecycle()
        val scope = rememberCoroutineScope()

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

        LaunchedEffect(checklist.allGranted) {
            if (!checklist.allGranted) return@LaunchedEffect
            val installed = withContext(Dispatchers.IO) { installedApps.launchable() }
            apps = installed
            shortcuts = withContext(Dispatchers.IO) {
                shortcutRepository.loadClearingMissing(installed.map { it.packageName }.toSet())
            }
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
                if (!checklist.allGranted) {
                    PermissionChecklist(
                        checklist = checklist,
                        notificationDenied = notificationDenied,
                        onRequestOverlay = {
                            overlayLauncher.launch(
                                Intent(
                                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                    "package:${this@MainActivity.packageName}".toUri(),
                                ),
                            )
                        },
                        onRequestNotifications = {
                            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        },
                        onRequestListener = {
                            listenerLauncher.launch(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                        },
                    )
                    Button(
                        enabled = false,
                        onClick = {},
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stringResource(R.string.action_start_service))
                    }
                } else {
                    ShortcutSection(
                        slots = shortcuts,
                        apps = apps,
                        onEmptyClick = { slot -> pickerSlot = slot },
                        onFilledClick = { slot ->
                            if (!openShortcut(slot, shortcuts, running)) {
                                shortcuts = shortcuts.toMutableList().also { it[slot] = null }
                            }
                        },
                        onFilledLongClick = { slot -> removalSlot = slot },
                    )
                    Button(
                        onClick = {
                            if (running) requestStop() else startControlService()
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            stringResource(
                                if (running) R.string.action_stop_service else R.string.action_start_service,
                            ),
                        )
                    }
                    AutomationSection(token = remember { macroTokens.token() })
                }
            }
        }

        pickerSlot?.let { slot ->
            AppPickerDialog(
                apps = apps,
                onPick = { app ->
                    pickerSlot = null
                    shortcuts = shortcuts.toMutableList().also { it[slot] = app.packageName }
                    scope.launch(Dispatchers.IO) { shortcutRepository.save(slot, app.packageName) }
                },
                onDismiss = { pickerSlot = null },
            )
        }

        removalSlot?.let { slot ->
            val packageName = shortcuts.getOrNull(slot)
            val label = apps.firstOrNull { it.packageName == packageName }?.label ?: packageName.orEmpty()
            AlertDialog(
                onDismissRequest = { removalSlot = null },
                title = { Text(stringResource(R.string.shortcut_remove_title)) },
                text = { Text(stringResource(R.string.shortcut_remove_message, label)) },
                confirmButton = {
                    TextButton(
                        onClick = {
                            removalSlot = null
                            shortcuts = shortcuts.toMutableList().also { it[slot] = null }
                            scope.launch(Dispatchers.IO) { shortcutRepository.clear(slot) }
                        },
                    ) {
                        Text(stringResource(R.string.action_remove))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { removalSlot = null }) {
                        Text(stringResource(R.string.action_cancel))
                    }
                },
            )
        }
    }

    /** Returns false when the app is no longer installed, so the caller can empty the slot. */
    private fun openShortcut(slot: Int, shortcuts: List<String?>, running: Boolean): Boolean {
        val packageName = shortcuts.getOrNull(slot) ?: return true
        val launchIntent = installedApps.launchIntent(packageName)
        if (launchIntent == null) {
            shortcutRepository.clear(slot)
            return false
        }
        val serviceIntent = Intent(this, ControlForegroundService::class.java)
        if (running) {
            serviceIntent.action = ControlForegroundService.ACTION_EXPAND
            startService(serviceIntent)
        } else {
            serviceIntent.action = ControlForegroundService.ACTION_START
            ContextCompat.startForegroundService(this, serviceIntent)
        }
        val launched = runCatching { startActivity(launchIntent) }.isSuccess
        if (!launched) shortcutRepository.clear(slot)
        return launched
    }

    private fun startControlService() {
        ContextCompat.startForegroundService(
            this,
            Intent(this, ControlForegroundService::class.java).setAction(ControlForegroundService.ACTION_START),
        )
    }

    private fun requestStop() {
        startService(
            Intent(this, ControlForegroundService::class.java).setAction(NotificationFactory.ACTION_STOP),
        )
    }

    private fun readChecklist() = SystemPermissionState.read(this)
}

@Composable
private fun PermissionChecklist(
    checklist: com.renansantos7.soundcontrol.permission.PermissionChecklist,
    notificationDenied: Boolean,
    onRequestOverlay: () -> Unit,
    onRequestNotifications: () -> Unit,
    onRequestListener: () -> Unit,
) {
    Text(
        text = stringResource(R.string.onboarding_description),
        style = MaterialTheme.typography.bodyMedium,
    )
    PermissionItem(
        title = stringResource(R.string.permission_overlay_title),
        description = stringResource(R.string.permission_overlay_description),
        granted = checklist.overlay,
        onRequest = onRequestOverlay,
    )
    PermissionItem(
        title = stringResource(R.string.permission_notifications_title),
        description = stringResource(R.string.permission_notifications_description),
        granted = checklist.notifications,
        onRequest = onRequestNotifications,
    )
    PermissionItem(
        title = stringResource(R.string.permission_listener_title),
        description = stringResource(R.string.permission_listener_description),
        granted = checklist.notificationAccess,
        onRequest = onRequestListener,
    )
    if (notificationDenied && !checklist.notifications) {
        Text(
            text = stringResource(R.string.permission_denied_message),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun ShortcutSection(
    slots: List<String?>,
    apps: List<InstalledApp>,
    onEmptyClick: (Int) -> Unit,
    onFilledClick: (Int) -> Unit,
    onFilledLongClick: (Int) -> Unit,
) {
    Text(
        text = stringResource(R.string.shortcuts_title),
        style = MaterialTheme.typography.titleMedium,
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (row in 0 until ROWS) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (column in 0 until COLUMNS) {
                    val slot = row * COLUMNS + column
                    val packageName = slots.getOrNull(slot)
                    val app = apps.firstOrNull { it.packageName == packageName }
                    ShortcutSlotCard(
                        app = app,
                        onClick = { if (app == null) onEmptyClick(slot) else onFilledClick(slot) },
                        onLongClick = { if (app != null) onFilledLongClick(slot) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ShortcutSlotCard(
    app: InstalledApp?,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .aspectRatio(1f)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (app == null) {
                Text(
                    text = "+",
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    text = stringResource(R.string.shortcut_empty),
                    style = MaterialTheme.typography.bodySmall,
                )
            } else {
                AppIcon(app = app, size = 40.dp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun AutomationSection(token: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.automation_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.automation_description),
                style = MaterialTheme.typography.bodySmall,
            )
            SelectionContainer {
                Text(
                    text = stringResource(R.string.automation_token, token),
                    style = MaterialTheme.typography.bodySmall,
                )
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

private const val COLUMNS = 3
private const val ROWS = 2
