<#
.SYNOPSIS
    Generates a local release keystore (if missing) and builds the signed R8-minified release APK.
#>

$ErrorActionPreference = "Stop"
$projectRoot = Split-Path -Parent $PSScriptRoot
$keystoreDir = Join-Path $projectRoot "keystore"
$keystoreFile = Join-Path $keystoreDir "htbm-release.jks"
$propsFile = Join-Path $keystoreDir "keystore.properties"

$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
$env:ANDROID_HOME = "D:\Android\Sdk"
$keytool = Join-Path $env:JAVA_HOME "bin\keytool.exe"
$gradleBat = "C:\Users\Inas\.gradle\wrapper\dists\gradle-9.6.0-bin\42k10rwplmzkhuboz9kdazi7s\gradle-9.6.0\bin\gradle.bat"

if (-not (Test-Path $keystoreDir)) {
    New-Item -ItemType Directory -Path $keystoreDir | Out-Null
}

if (-not (Test-Path $keystoreFile)) {
    $bytes = New-Object byte[] 24
    [System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
    $password = [Convert]::ToBase64String($bytes) -replace '[+/=]', 'x'

    & $keytool -genkeypair `
        -v `
        -keystore $keystoreFile `
        -storetype PKCS12 `
        -keyalg RSA `
        -keysize 2048 `
        -validity 10000 `
        -alias htbm-release `
        -storepass $password `
        -keypass $password `
        -dname "CN=HTBM Kalkan, O=HTBM, C=TR"

    @(
        "storeFile=keystore/htbm-release.jks"
        "storePassword=$password"
        "keyAlias=htbm-release"
        "keyPassword=$password"
    ) | Set-Content -Path $propsFile -Encoding ASCII
}

Push-Location $projectRoot
try {
    & $gradleBat testDebugUnitTest assembleDebug assembleRelease --no-daemon
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
} finally {
    Pop-Location
}

$releaseApk = Join-Path $projectRoot "app\build\outputs\apk\release\app-release.apk"
if (Test-Path $releaseApk) {
    Write-Host "Imzali Release APK hazir: $releaseApk" -ForegroundColor Green
}
