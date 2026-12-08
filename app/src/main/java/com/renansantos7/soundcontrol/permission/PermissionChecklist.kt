package com.renansantos7.soundcontrol.permission

data class PermissionChecklist(
    val overlay: Boolean,
    val notifications: Boolean,
    val notificationAccess: Boolean,
) {
    val allGranted: Boolean
        get() = overlay && notifications && notificationAccess

    fun missing(): List<Permission> = buildList {
        if (!overlay) add(Permission.OVERLAY)
        if (!notifications) add(Permission.NOTIFICATIONS)
        if (!notificationAccess) add(Permission.NOTIFICATION_ACCESS)
    }

    enum class Permission {
        OVERLAY,
        NOTIFICATIONS,
        NOTIFICATION_ACCESS,
    }
}
