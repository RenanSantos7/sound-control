package com.renansantos7.soundcontrol.permission

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PermissionChecklistTest {
    @Test
    fun allGranted_onlyWhenEveryPermissionIsGranted() {
        assertFalse(PermissionChecklist(overlay = true, notifications = true, notificationAccess = false).allGranted)
        assertTrue(PermissionChecklist(overlay = true, notifications = true, notificationAccess = true).allGranted)
    }

    @Test
    fun missing_listsOnlyPendingPermissions() {
        val checklist = PermissionChecklist(
            overlay = false,
            notifications = true,
            notificationAccess = false,
        )

        assertEquals(
            listOf(
                PermissionChecklist.Permission.OVERLAY,
                PermissionChecklist.Permission.NOTIFICATION_ACCESS,
            ),
            checklist.missing(),
        )
        assertTrue(PermissionChecklist(true, true, true).missing().isEmpty())
    }
}
