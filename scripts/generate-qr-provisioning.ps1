<#
.SYNOPSIS
    Generates an Android Enterprise QR Provisioning JSON payload for zero-touch Device Owner setup.
#>

param(
    [string]$DownloadUrl = "https://github.com/ramimumin/htbm-kalkan/releases/download/v2.0.0/HTBM-Kalkan-v2.0.0.apk"
)

$ErrorActionPreference = "Stop"
$projectRoot = Split-Path -Parent $PSScriptRoot
$releaseApk = Join-Path $projectRoot "app\build\outputs\apk\release\app-release.apk"
$debugApk = Join-Path $projectRoot "app\build\outputs\apk\debug\app-debug.apk"

$apkPath = if (Test-Path $releaseApk) { $releaseApk } elseif (Test-Path $debugApk) { $debugApk } else {
    throw "APK bulunamadi. Once build-release.ps1 calistirin."
}

$sha = [System.Security.Cryptography.SHA256]::Create()
$stream = [System.IO.File]::OpenRead($apkPath)
try {
    $hashBytes = $sha.ComputeHash($stream)
} finally {
    $stream.Dispose()
    $sha.Dispose()
}

# Android QR provisioning requires URL-safe Base64 without padding.
$checksum = [Convert]::ToBase64String($hashBytes).TrimEnd('=').Replace('+', '-').Replace('/', '_')

$payload = [ordered]@{
    "android.app.extra.PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME" = "com.htbm.shield/.admin.HtbmDeviceAdminReceiver"
    "android.app.extra.PROVISIONING_DEVICE_ADMIN_PACKAGE_DOWNLOAD_LOCATION" = $DownloadUrl
    "android.app.extra.PROVISIONING_DEVICE_ADMIN_PACKAGE_CHECKSUM" = $checksum
    "android.app.extra.PROVISIONING_SKIP_ENCRYPTION" = $false
}

$outFile = Join-Path $projectRoot "qr-provisioning.json"
$payload | ConvertTo-Json -Depth 3 | Set-Content -Path $outFile -Encoding UTF8
Write-Host "QR Provisioning JSON olusturuldu: $outFile" -ForegroundColor Green
Write-Host "APK SHA-256 Checksum: $checksum" -ForegroundColor Cyan
