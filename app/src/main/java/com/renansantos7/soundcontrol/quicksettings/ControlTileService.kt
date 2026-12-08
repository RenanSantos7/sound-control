package com.renansantos7.soundcontrol.quicksettings

import android.app.PendingIntent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.content.Intent
import android.graphics.drawable.Icon
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.renansantos7.soundcontrol.MainActivity
import com.renansantos7.soundcontrol.R
import com.renansantos7.soundcontrol.permission.SystemPermissionState
import com.renansantos7.soundcontrol.service.ControlForegroundService
import com.renansantos7.soundcontrol.service.NotificationFactory
import com.renansantos7.soundcontrol.service.ServiceStateHolder

class ControlTileService : TileService() {
    override fun onClick() {
        super.onClick()
        if (isLocked) return
        if (!SystemPermissionState.allGranted(this)) {
            Toast.makeText(this, R.string.tile_permission_required, Toast.LENGTH_SHORT).show()
            val intent = Intent(this, MainActivity::class.java).addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP,
            )
            val pendingIntent = PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            startActivityAndCollapse(pendingIntent)
            return
        }

        val intent = Intent(this, ControlForegroundService::class.java)
        val active = ServiceStateHolder.running.value
        if (active) {
            startService(intent.setAction(NotificationFactory.ACTION_STOP))
        } else {
            startForegroundService(intent)
        }
        updateTile(activeOverride = !active)
    }

    override fun onStartListening() {
        super.onStartListening()
        updateTile()
    }

    private fun updateTile(activeOverride: Boolean? = null) {
        val tile = qsTile ?: return
        val active = activeOverride ?: ServiceStateHolder.running.value
        val label = getString(if (active) R.string.tile_label_active else R.string.tile_label_inactive)
        tile.state = if (active) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.icon = appIcon()
        tile.label = label
        tile.stateDescription = label
        tile.updateTile()
    }

    private fun appIcon(): Icon {
        val drawable = ContextCompat.getDrawable(this, R.drawable.icon_quick_settings)
            ?: return Icon.createWithResource(this, R.drawable.icon_quick_settings)
        val size = (48 * resources.displayMetrics.density).toInt()
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, size, size)
        drawable.draw(canvas)
        return Icon.createWithBitmap(bitmap)
    }
}
