# USB 偵錯快速開關 Implementation Plan

**Goal:** 快速設定方塊一鍵切換 USB 偵錯。

**Architecture:** `TileService` 透過 `AdbSettings` 讀寫 `Settings.Global.ADB_ENABLED`；點擊決策抽成純函式 `TileLogic` 以便單元測試；`MainActivity` 負責授權引導。

**Tech Stack:** Kotlin 2.0.21、AGP 8.7.3、Gradle 8.10.2、JDK 17、JUnit 4.13.2。

**Spec:** `docs/superpowers/specs/2026-12-06-usb-debug-toggle-design.md`

## Global Constraints

- minSdk 29、targetSdk 35、compileSdk 35
- 套件名稱 `app.usbdebugtoggle`
- 建置輸出與 Gradle 專案快取不得落在 `G:\`

## Review Focus

- 未授權時點方塊：開說明畫面，不得靜默失敗 → `TileLogicTest`
- 鎖定中嘗試開啟：必須先解鎖 → `TileLogicTest`
- 鎖定中關閉：直接允許 → `TileLogicTest`
- 授權在執行中被撤銷，`putInt` 丟 `SecurityException`：不得當機 → `AdbSettings.setEnabled` 回傳 false，實機驗證
- 從系統設定手動改動：方塊要同步 → 實機驗證

## Tasks

### Task 1：專案骨架與點擊決策

- Create: `settings.gradle.kts`、`build.gradle.kts`、`gradle.properties`、`build.ps1`、`.gitignore`、`app/build.gradle.kts`
- Create: `app/src/main/java/app/usbdebugtoggle/TileLogic.kt`
- Test: `app/src/test/java/app/usbdebugtoggle/TileLogicTest.kt`
- Produces: `enum class ClickAction { OPEN_SETUP, ENABLE, ENABLE_AFTER_UNLOCK, DISABLE }`、`TileLogic.clickAction(adbEnabled: Boolean, hasPermission: Boolean, locked: Boolean): ClickAction`、`TileLogic.grantCommand(packageName: String): String`

- [ ] 寫測試 → 跑 `.\build.ps1 testDebugUnitTest` 確認失敗 → 實作 → 確認通過 → commit

### Task 2：方塊服務與說明畫面

- Create: `AdbSettings.kt`、`UsbDebugTileService.kt`、`MainActivity.kt`、`AndroidManifest.xml`、`res/`
- Consumes: Task 1 的 `TileLogic`
- Produces: `AdbSettings(context).isEnabled(): Boolean`、`.hasPermission(): Boolean`、`.setEnabled(enabled: Boolean): Boolean`

- [ ] 實作 → `.\build.ps1 assembleDebug` 通過 → commit

### Task 3：實機驗證與 README

- [ ] `adb install`、授權、用 `adb shell cmd statusbar click-tile` 與 `settings get global adb_enabled` 驗證開關；README；commit
