package com.renansantos7.soundcontrol.permission

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.renansantos7.soundcontrol.media.MediaNotificationListener

object SystemPermissionState {
    fun read(context: Context): PermissionChecklist = PermissionChecklist(
        overlay = Settings.canDrawOverlays(context),
        notifications = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED,
        notificationAccess = isNotificationAccessEnabled(context),
    )

    fun allGranted(context: Context): Boolean = read(context).allGranted

    private fun isNotificationAccessEnabled(context: Context): Boolean {
        val enabled = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners").orEmpty()
        val component = ComponentName(context, MediaNotificationListener::class.java).flattenToString()
        return enabled.split(':').contains(component)
    }
}
