package com.renansantos7.soundcontrol.shortcut

import android.content.Context

/**
 * Local persistence of the fixed 3 x 2 shortcut grid (RF021/RN007/RNF006). The repository keeps
 * no Android dependency, so it can be exercised by unit tests with any key/value backend.
 */
class ShortcutRepository(
    private val read: (Int) -> String?,
    private val write: (Int, String?) -> Unit,
) {
    fun load(): List<String?> = (0 until SLOT_COUNT).map(read)

    fun save(slot: Int, packageName: String?) {
        require(slot in 0 until SLOT_COUNT) { "slot out of range: $slot" }
        write(slot, packageName)
    }

    fun clear(slot: Int) = save(slot, null)

    /** Loads every slot and clears the ones whose app is no longer installed (RN007). */
    fun loadClearingMissing(installedPackages: Set<String>): List<String?> =
        (0 until SLOT_COUNT).map { slot ->
            val packageName = read(slot)
            if (packageName != null && packageName !in installedPackages) {
                write(slot, null)
                null
            } else {
                packageName
            }
        }

    companion object {
        const val SLOT_COUNT = 6

        private const val PREFERENCES = "shortcuts"

        fun create(context: Context): ShortcutRepository {
            val preferences = context.applicationContext
                .getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            return ShortcutRepository(
                read = { slot -> preferences.getString(key(slot), null) },
                write = { slot, packageName ->
                    preferences.edit().apply {
                        if (packageName == null) remove(key(slot)) else putString(key(slot), packageName)
                    }.apply()
                },
            )
        }

        private fun key(slot: Int) = "slot_$slot"
    }
}
