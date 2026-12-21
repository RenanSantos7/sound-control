package com.renansantos7.soundcontrol.shortcut

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.net.Uri
import java.util.concurrent.ConcurrentHashMap

data class InstalledApp(
    val packageName: String,
    val label: String,
)

/**
 * Resolves apps for the shortcut grid (RF020/RNF006) and the internal picker (RF021).
 * The grid only touches the packages saved in its slots; the full list is read when the picker opens,
 * and icons are loaded on demand and kept in memory.
 */
class InstalledAppsProvider(private val context: Context) {
    private val icons = ConcurrentHashMap<String, Drawable>()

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
                )
            }
            .sortedBy { it.label.lowercase() }
    }

    fun resolve(packageName: String): InstalledApp? {
        val packageManager = context.packageManager
        return try {
            val app = packageManager.getApplicationInfo(packageName, 0)
            InstalledApp(packageName = packageName, label = app.loadLabel(packageManager).toString())
        } catch (_: PackageManager.NameNotFoundException) {
            null
        }
    }

    fun isInstalled(packageName: String): Boolean = resolve(packageName) != null

    fun icon(packageName: String): Drawable? = icons[packageName] ?: try {
        context.packageManager.getApplicationIcon(packageName).also { icons[packageName] = it }
    } catch (_: PackageManager.NameNotFoundException) {
        null
    }

    fun launchIntent(packageName: String): Intent? =
        context.packageManager.getLaunchIntentForPackage(packageName)
}
