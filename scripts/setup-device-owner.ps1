<#
.SYNOPSIS
    Installs HTBM Kalkan (if present) and provisions it as Android Device Owner via ADB.
.DESCRIPTION
    Device Owner enables OS-level uninstall blocking, Safe Boot blocking, and Always-On VPN.
    Note: Android requires that no Google/work accounts are signed in on the device at the
    moment `set-device-owner` is executed (you can re-add your accounts immediately afterward).
#>

$ErrorActionPreference = "Stop"

function Resolve-AdbPath {
    $cmd = Get-Command adb -ErrorAction SilentlyContinue
    if ($cmd) { return $cmd.Source }

    $candidates = @(
        "D:\Android\Sdk\platform-tools\adb.exe",
        (Join-Path $env:LOCALAPPDATA "Android\Sdk\platform-tools\adb.exe")
    )
    foreach ($candidate in $candidates) {
        if (Test-Path $candidate) { return $candidate }
    }

    throw "adb.exe bulunamadi. Android SDK platform-tools kurulu oldugundan emin olun."
}

$adb = Resolve-AdbPath
Write-Host "ADB yolu: $adb" -ForegroundColor Cyan

$devicesOutput = & $adb devices
Write-Host $devicesOutput

$connectedLines = $devicesOutput | Select-String -Pattern "\tdevice$"
if (-not $connectedLines) {
    Write-Host "Bagli ve USB Hata Ayiklama onayli bir Android cihaz bulunamadi." -ForegroundColor Yellow
    Write-Host "1. Telefonda Gelistirici Secenekleri > USB Hata Ayiklama'yi acin."
    Write-Host "2. Kabloyla baglayip telefondaki RSA onay penceresini kabul edin."
    exit 1
}

$apkPath = Join-Path $PSScriptRoot "..\app\build\outputs\apk\debug\app-debug.apk"
if (Test-Path $apkPath) {
    Write-Host "APK yukleniyor: $apkPath" -ForegroundColor Cyan
    & $adb install -r $apkPath
}

Write-Host "Device Owner yetkisi atanıyor..." -ForegroundColor Cyan
$result = & $adb shell dpm set-device-owner com.htbm.shield/.admin.HtbmDeviceAdminReceiver 2>&1
Write-Host $result

if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "Device Owner atanamadi." -ForegroundColor Red
    Write-Host "Eger 'already some accounts on the device' hatasi aldiysaniz:" -ForegroundColor Yellow
    Write-Host "1. Telefonda Ayarlar > Hesaplar kismindan Google/uygulama hesaplarini gecici olarak kaldirin."
    Write-Host "2. Bu scripti tekrar calistirin."
    Write-Host "3. Yetki verildikten hemen sonra hesaplarinizi tekrar ekleyebilirsiniz."
    exit $LASTEXITCODE
}

Write-Host "Basarili! HTBM Kalkan artik Device Owner (OS seviyesinde silinemez)." -ForegroundColor Green
