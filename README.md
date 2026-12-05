# USB 偵錯開關

在 Android 通知列下拉的快速設定面板加一顆方塊，點一下開、再點一下關 USB 偵錯，不用每次進開發人員選項。

## 運作方式

方塊直接改系統設定 `adb_enabled`。Android 不讓一般 app 改這個值，所以安裝後要用電腦授權一次 `WRITE_SECURE_SETTINGS`。授權會一直留著，重開機、關掉偵錯再打開都不用重做；解除安裝後重裝才需要再授權。

手機鎖定時點方塊：關閉會直接生效，開啟則要先解鎖。

## 需求

- Android 10 以上的手機，已啟用開發人員選項
- 電腦上有 adb（只有授權那一次會用到）
- 自行建置的話：JDK 17、Android SDK（platform 35）

## 安裝

1. 建置 APK（見下節），或拿現成的 `app-debug.apk`。
2. 手機開著 USB 偵錯接上電腦，安裝：

   ```powershell
   adb install -r "$env:LOCALAPPDATA\usb-debug-toggle-build\app\outputs\apk\debug\app-debug.apk"
   ```

3. 授權（只要做一次）：

   ```powershell
   adb shell pm grant app.usbdebugtoggle android.permission.WRITE_SECURE_SETTINGS
   ```

4. 打開手機上的「USB 偵錯開關」，按「加入快速設定方塊」。Android 12 以下沒有這顆按鈕，請自己編輯快速設定面板，把「USB 偵錯」拖進去。

沒授權就點方塊，會跳到 app 的說明畫面，上面有同一行指令可以複製。

## 建置

```powershell
.\build.ps1
```

預設跑 `assembleDebug`，也可以帶其他 Gradle 工作：

```powershell
.\build.ps1 testDebugUnitTest
```

`build.ps1` 做三件事：找 `%USERPROFILE%\.jdks` 下的 JDK 17、把 `ANDROID_HOME` 指到 `%LOCALAPPDATA%\Android\Sdk`、把 Gradle 專案快取導到本機。已經設好 `JAVA_HOME` 或 `ANDROID_HOME` 的話會沿用你的設定。

建置輸出放在 `%LOCALAPPDATA%\usb-debug-toggle-build\`，專案資料夾裡看不到 `build`。這個專案放在 Google Drive 串流碟，Gradle 的檔案鎖在那上面會卡住，所以輸出與快取都留在本機。專案路徑含中文，`gradle.properties` 因此開了 `android.overridePathCheck=true`。

## 測試

- 單元測試：`.\build.ps1 testDebugUnitTest`，涵蓋點擊決策（有無權限、開或關、是否鎖定）。
- 實機：關掉 USB 偵錯會讓 adb 斷線，所以「關→開」這一段只能在手機上手動點方塊驗證，電腦端無法自動化。

## 專案結構

| 檔案 | 用途 |
|---|---|
| `TileLogic.kt` | 點擊後該做什麼的決策，純函式 |
| `AdbSettings.kt` | 讀寫 `adb_enabled`、檢查權限 |
| `UsbDebugTileService.kt` | 快速設定方塊 |
| `MainActivity.kt` | 權限狀態與授權指令的說明畫面 |

## 注意

- 關掉 USB 偵錯會同時中斷經由 `adb tcpip` 建立的無線 adb 連線。
- 圖示取自 Material Icons 的「adb」，Apache License 2.0。
