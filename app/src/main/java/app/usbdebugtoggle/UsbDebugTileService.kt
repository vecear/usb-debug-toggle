package app.usbdebugtoggle

import android.app.PendingIntent
import android.content.Intent
import android.database.ContentObserver
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast

class UsbDebugTileService : TileService() {

    private lateinit var adb: AdbSettings

    private val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) = refresh()
    }

    override fun onCreate() {
        super.onCreate()
        adb = AdbSettings(this)
    }

    override fun onStartListening() {
        contentResolver.registerContentObserver(AdbSettings.URI, false, observer)
        refresh()
    }

    override fun onStopListening() {
        contentResolver.unregisterContentObserver(observer)
    }

    override fun onClick() {
        when (TileLogic.clickAction(adb.isEnabled(), adb.hasPermission(), isLocked)) {
            ClickAction.OPEN_SETUP -> openSetup()
            ClickAction.DISABLE -> apply(false)
            ClickAction.ENABLE -> apply(true)
            ClickAction.ENABLE_AFTER_UNLOCK -> unlockAndRun { apply(true) }
        }
    }

    private fun apply(enabled: Boolean) {
        if (!adb.setEnabled(enabled)) {
            Toast.makeText(this, R.string.toast_write_failed, Toast.LENGTH_LONG).show()
        }
        refresh()
    }

    private fun refresh() {
        val tile = qsTile ?: return
        val enabled = adb.isEnabled()
        tile.state = if (enabled) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = getString(R.string.tile_label)
        tile.subtitle = getString(if (enabled) R.string.state_on else R.string.state_off)
        tile.updateTile()
    }

    private fun openSetup() {
        val intent = Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startActivityAndCollapse(
                PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE),
            )
        } else {
            @Suppress("DEPRECATION", "StartActivityAndCollapseDeprecated")
            startActivityAndCollapse(intent)
        }
    }
}
