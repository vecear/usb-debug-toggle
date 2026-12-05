package app.usbdebugtoggle

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.util.Log

/** 讀寫系統的 USB 偵錯設定。 */
class AdbSettings(private val context: Context) {

    fun isEnabled(): Boolean =
        Settings.Global.getInt(context.contentResolver, Settings.Global.ADB_ENABLED, 0) != 0

    fun hasPermission(): Boolean =
        context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) ==
            PackageManager.PERMISSION_GRANTED

    /** 回傳是否寫入成功；權限被撤銷時回傳 false 而不是當機。 */
    fun setEnabled(enabled: Boolean): Boolean =
        try {
            Settings.Global.putInt(
                context.contentResolver,
                Settings.Global.ADB_ENABLED,
                if (enabled) 1 else 0,
            )
        } catch (e: SecurityException) {
            Log.w(TAG, "寫入 adb_enabled 被拒絕", e)
            false
        }

    companion object {
        private const val TAG = "AdbSettings"
        val URI: Uri = Settings.Global.getUriFor(Settings.Global.ADB_ENABLED)
    }
}
