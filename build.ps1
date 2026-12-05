# 用法：.\build.ps1 [gradle 工作...]，預設 assembleDebug
# 設定 JDK 與 Android SDK 位置，並把 Gradle 專案快取導到本機磁碟。
[string[]]$gradleArgs = if ($args.Count -gt 0) { $args } else { 'assembleDebug' }

if (-not $env:JAVA_HOME) {
    $jdk = Get-ChildItem "$env:USERPROFILE\.jdks" -Directory -Filter 'jdk-17*' -ErrorAction SilentlyContinue |
        Sort-Object Name -Descending | Select-Object -First 1
    if (-not $jdk) { Write-Error '找不到 JDK 17，請設定 JAVA_HOME'; exit 1 }
    $env:JAVA_HOME = $jdk.FullName
}
if (-not $env:ANDROID_HOME) {
    $env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
}

$cacheDir = "$env:LOCALAPPDATA\usb-debug-toggle-build\.gradle"
& "$PSScriptRoot\gradlew.bat" --project-cache-dir $cacheDir @gradleArgs
exit $LASTEXITCODE
