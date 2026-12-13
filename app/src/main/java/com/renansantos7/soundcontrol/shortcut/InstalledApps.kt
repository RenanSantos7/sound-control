package com.renansantos7.soundcontrol.shortcut

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable

data class InstalledApp(
    val packageName: String,
    val label: String,
    val icon: Drawable,
)

/** Enumerates launchable apps for the internal picker (RF021). */
class InstalledAppsProvider(private val context: Context) {
    fun launchable(): List<InstalledApp> {
        val packageManager = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = packageManager.queryIntentActivities(
            intent,
            PackageManager.ResolveInfoFlags.of(0),
        )
        return resolved
            .mapNotNull { info -> info.activityInfo?.applicationInfo }
            .distinctBy { it.packageName }
            .filter { it.packageName != context.packageName }
            .map { app ->
                InstalledApp(
                    packageName = app.packageName,
                    label = app.loadLabel(packageManager).toString(),
                    icon = app.loadIcon(packageManager),
                )
            }
            .sortedBy { it.label.lowercase() }
    }

    fun launchIntent(packageName: String): Intent? =
        context.packageManager.getLaunchIntentForPackage(packageName)
}
