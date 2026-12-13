package com.renansantos7.soundcontrol.shortcut

/**
 * Apps that never make sense as a shortcut: system tools, cameras, storage and email clients.
 * Email apps are also excluded by their `mailto:` handling, so unknown mail clients are covered.
 */
object AppExclusions {
    private val packages = setOf(
        "com.android.settings",
        "com.android.camera2",
        "com.motorola.camera5",
        "com.google.android.apps.docs",
        "com.android.stk",
        "com.google.android.gm",
        "com.microsoft.office.outlook",
    )

    fun isExcluded(packageName: String, handlesEmail: Boolean): Boolean =
        packageName in packages || handlesEmail
}
