package com.renansantos7.soundcontrol.macro

import android.content.Context
import java.security.MessageDigest
import java.util.UUID

object MacroDroidContract {
    const val ACTION_START = "com.renansantos7.soundcontrol.action.MACRO_START"
    const val ACTION_STOP = "com.renansantos7.soundcontrol.action.MACRO_STOP"
    const val EXTRA_TOKEN = "com.renansantos7.soundcontrol.extra.MACRO_TOKEN"
}

/** Token generated on first use and kept only on the device (RN006/RNF006). */
class MacroTokenStore(context: Context) {
    private val preferences =
        context.applicationContext.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)

    fun token(): String = synchronized(LOCK) {
        preferences.getString(KEY_TOKEN, null) ?: UUID.randomUUID().toString().also { generated ->
            preferences.edit().putString(KEY_TOKEN, generated).apply()
        }
    }

    companion object {
        private const val PREFERENCES = "macro_droid"
        private const val KEY_TOKEN = "token"
        private val LOCK = Any()
    }
}

object MacroToken {
    /** Constant-time comparison so a wrong token never shortens the validation path. */
    fun matches(received: String?, expected: String): Boolean {
        if (received == null) return false
        return MessageDigest.isEqual(received.toByteArray(), expected.toByteArray())
    }
}
