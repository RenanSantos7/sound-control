package com.renansantos7.soundcontrol.shortcut

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.net.Uri

data class InstalledApp(
    val packageName: String,
    val label: String,
    val icon: Drawable,
)

/** Enumerates launchable apps for the internal picker (RF021), minus the excluded ones. */
class InstalledAppsProvider(private val context: Context) {
    fun launchable(): List<InstalledApp> {
        val packageManager = context.packageManager
        val mailPackages = packageManager.queryIntentActivities(
            Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")),
            PackageManager.ResolveInfoFlags.of(0),
        ).mapNotNull { it.activityInfo?.packageName }.toSet()
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = packageManager.queryIntentActivities(
            intent,
            PackageManager.ResolveInfoFlags.of(0),
        )
        return resolved
            .mapNotNull { info -> info.activityInfo?.applicationInfo }
            .distinctBy { it.packageName }
            .filter { it.packageName != context.packageName }
            .filterNot { AppExclusions.isExcluded(it.packageName, it.packageName in mailPackages) }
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
