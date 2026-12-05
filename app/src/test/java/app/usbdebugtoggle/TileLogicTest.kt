package app.usbdebugtoggle

import org.junit.Assert.assertEquals
import org.junit.Test

class TileLogicTest {

    @Test
    fun `沒有權限時一律開啟說明畫面`() {
        for (enabled in listOf(true, false)) {
            for (locked in listOf(true, false)) {
                assertEquals(
                    ClickAction.OPEN_SETUP,
                    TileLogic.clickAction(adbEnabled = enabled, hasPermission = false, locked = locked),
                )
            }
        }
    }

    @Test
    fun `已關閉且已解鎖時直接開啟`() {
        assertEquals(
            ClickAction.ENABLE,
            TileLogic.clickAction(adbEnabled = false, hasPermission = true, locked = false),
        )
    }

    @Test
    fun `已關閉且鎖定中要先解鎖才開啟`() {
        assertEquals(
            ClickAction.ENABLE_AFTER_UNLOCK,
            TileLogic.clickAction(adbEnabled = false, hasPermission = true, locked = true),
        )
    }

    @Test
    fun `已開啟時不論是否鎖定都直接關閉`() {
        for (locked in listOf(true, false)) {
            assertEquals(
                ClickAction.DISABLE,
                TileLogic.clickAction(adbEnabled = true, hasPermission = true, locked = locked),
            )
        }
    }

    @Test
    fun `授權指令帶入套件名稱`() {
        assertEquals(
            "adb shell pm grant app.usbdebugtoggle android.permission.WRITE_SECURE_SETTINGS",
            TileLogic.grantCommand("app.usbdebugtoggle"),
        )
    }
}
