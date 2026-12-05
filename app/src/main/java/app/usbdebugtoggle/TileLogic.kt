package app.usbdebugtoggle

enum class ClickAction { OPEN_SETUP, ENABLE, ENABLE_AFTER_UNLOCK, DISABLE }

/** 不依賴 Android 的決策邏輯，方便單元測試。 */
object TileLogic {

    private const val PERMISSION = "android.permission.WRITE_SECURE_SETTINGS"

    fun clickAction(adbEnabled: Boolean, hasPermission: Boolean, locked: Boolean): ClickAction =
        when {
            !hasPermission -> ClickAction.OPEN_SETUP
            adbEnabled -> ClickAction.DISABLE
            // 鎖定時不讓旁人直接打開偵錯；關閉則只會更安全，不必解鎖。
            locked -> ClickAction.ENABLE_AFTER_UNLOCK
            else -> ClickAction.ENABLE
        }

    fun grantCommand(packageName: String): String = "adb shell pm grant $packageName $PERMISSION"
}
