# USB 偵錯快速開關：設計

## 目的

在通知列下拉的快速設定面板放一顆方塊，點一下切換 USB 偵錯，不用每次進開發人員選項。自用工具，只裝在自己的手機。

## 目標與非目標

- 要做：方塊一鍵開關、方塊狀態與系統實際設定同步、未授權時引導使用者完成授權。
- 不做：無線偵錯的獨立開關、桌面小工具、上架 Play 商店、自動排程。
- 不能發生：手機鎖定時，旁人不解鎖就能把 USB 偵錯打開。

## 考慮過的做法

| 做法 | 取捨 | 結論 |
|---|---|---|
| `WRITE_SECURE_SETTINGS` ＋ 一次性 adb 授權 | 要用電腦授權一次，之後永久有效 | 採用 |
| Shizuku | 要多裝一個 app，每次重開機要重新啟動 | 不採用 |
| root | 手機沒有 root | 不適用 |
| 方塊只開啟開發人員選項頁面 | 不需要權限，但不是一鍵 | 不符需求 |

## 設計

- `TileService`（`UsbDebugTileService`）讀寫 `Settings.Global.ADB_ENABLED`。
- 聆聽期間註冊 `ContentObserver`，系統設定被別處改動時方塊跟著更新。
- 點擊行為由純函式 `TileLogic.clickAction` 決定：
  - 沒有權限 → 開啟說明畫面
  - 目前開啟 → 關閉（鎖定狀態下也允許，關閉只會更安全）
  - 目前關閉、已解鎖 → 開啟
  - 目前關閉、鎖定中 → 先要求解鎖再開啟
- `MainActivity`：顯示權限狀態、授權指令（可複製）、把方塊加入面板的按鈕（Android 13 以上）。

## 限制

- minSdk 29、targetSdk 35、Kotlin、除 JUnit 外無第三方相依。
- 專案放在 Google Drive 串流碟，建置輸出與 Gradle 專案快取一律導到 `%LOCALAPPDATA%\usb-debug-toggle-build`，用 `build.ps1` 包裝。

## 以下是實作者（Claude）自行決定的事項

- 套件名稱 `app.usbdebugtoggle`。
- 關閉時只動 `adb_enabled`，不另外處理無線偵錯設定。
- AGP 8.7.3、Gradle 8.10.2、Kotlin 2.0.21、JDK 17。
