plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
}

// 專案放在雲端串流碟時，建置輸出留在本機磁碟，避免檔案鎖卡死建置。
val localBuildRoot = File(
    System.getenv("LOCALAPPDATA") ?: System.getProperty("java.io.tmpdir"),
    "usb-debug-toggle-build",
)

allprojects {
    layout.buildDirectory.set(File(localBuildRoot, name))
}
