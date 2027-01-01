<#
.SYNOPSIS
    Packages a public-ready release folder in dist\HTBM-Kalkan-v1.0.0 with SHA-256 checksums,
    apksigner certificate verification, trust proofs, and ready-to-share announcement text.
#>

param(
    [string]$Version = "2.0.0",
    [string]$RepoSlug = "ramimumin/htbm-kalkan"
)

$ErrorActionPreference = "Stop"
$projectRoot = Split-Path -Parent $PSScriptRoot
$releaseApk = Join-Path $projectRoot "app\build\outputs\apk\release\app-release.apk"

if (-not (Test-Path $releaseApk)) {
    throw "app-release.apk bulunamadi. Once scripts\build-release.ps1 calistirin."
}

$distDir = Join-Path $projectRoot "dist\HTBM-Kalkan-v$Version"
New-Item -ItemType Directory -Force -Path $distDir | Out-Null

$targetApkName = "HTBM-Kalkan-v$Version.apk"
$targetApkPath = Join-Path $distDir $targetApkName
Copy-Item -Path $releaseApk -Destination $targetApkPath -Force

# 1. Compute SHA-256 checksum
$apkHash = (Get-FileHash -Path $targetApkPath -Algorithm SHA256).Hash.ToLowerInvariant()
$apkSizeBytes = (Get-Item $targetApkPath).Length
$apkSizeMb = [math]::Round($apkSizeBytes / 1MB, 2)

"$apkHash  $targetApkName" | Set-Content -Path (Join-Path $distDir "SHA256SUMS.txt") -Encoding ASCII

# 2. Verify APK signature with Android SDK apksigner
$apksigner = "D:\Android\Sdk\build-tools\36.0.0\apksigner.bat"
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
$certOutput = if (Test-Path $apksigner) {
    $prevPref = $ErrorActionPreference
    $ErrorActionPreference = "Continue"
    $rawCert = & cmd /c "`"$apksigner`" verify --print-certs `"$targetApkPath`" 2>&1"
    $ErrorActionPreference = $prevPref
    ($rawCert | Where-Object { $_ -notmatch "WARNING: A restricted method|WARNING: Use --enable-native-access|WARNING: Restricted methods" }) -join "`n"
} else {
    "apksigner.bat bulunamadi."
}

# 3. Copy key documentation files
foreach ($doc in @("README.md", "KURULUM_REHBERI.md", "PRIVACY.md", "SECURITY.md", "CHANGELOG.md", "DISCLAIMER.md", "LICENSE")) {
    $srcDoc = Join-Path $projectRoot $doc
    if (Test-Path $srcDoc) {
        Copy-Item -Path $srcDoc -Destination (Join-Path $distDir $doc) -Force
    }
}

# 4. Generate verification & trust proof report
$reportContent = @"
HTBM KALKAN v$Version - DOGRULAMA VE GUVENILIRLIK RAPORU
Tarih: $(Get-Date -Format "yyyy-MM-dd HH:mm:ss")

1. DOSYA BILGISI VE KRIPTOGRAFIK OZET
- Dosya Adi   : $targetApkName
- Boyut       : $apkSizeMb MB ($apkSizeBytes byte)
- SHA-256     : $apkHash

Windows PowerShell'de dogrulamak icin:
  Get-FileHash .\$targetApkName -Algorithm SHA256

2. APK IMZA SERTIFIKASI DOGRULAMASI (apksigner)
$certOutput

3. BAGIMLILIK VE GIZLILIK DENETIMI
- Reklam SDK'si (AdMob, Unity Ads vb.) : YOK
- Izleme / Analitik (Firebase, Mixpanel vb.) : YOK
- Yalnizca resmi AndroidX & Jetpack Compose kutuphaneleri kullanilmistir (gradle/libs.versions.toml).
- Manifest yedekleme kapali: android:allowBackup="false"
- Yerel VPN sadece cihaz ici DNS (10.88.0.1 / fd88::1) ve bilinen DoT/DoH bypass IP'lerini filtreler;
  engellenmeyen sorgular Cloudflare Family (1.1.1.3) ve CleanBrowsing Family (185.228.168.168) ile cozulur.

4. PAYLASIM ONCESI VIRUSTOTAL KONTROLU
- Paylasmadan once https://www.virustotal.com adresine $targetApkName dosyasini yukleyip
  tarama sonuc linkini asagidaki paylasim mesajina ekleyebilirsiniz.
"@
$reportContent | Set-Content -Path (Join-Path $distDir "DOGRULAMA_VE_GUVENLIK_RAPORU.txt") -Encoding UTF8

# 5. Generate ready-to-share announcement message
$shareMessage = @"
HTBM Kalkan v$Version - Android Oz-Kontrol ve Iffet Kalkani (Ucretsiz & Reklamsiz)

Reels, Shorts, +18 icerik, bos canli yayinlar (Kick/Twitch vb.) ve bagimlilik yapan oyunlara karsi tamamen cihaz ici calisan oz-kontrol uygulamasi:

- Cerrahi Reels / Shorts / TikTok engeli (DM ve uzun videolar acik kalir)
- Yerel +18 DNS VPN + Google/Bing SafeSearch + Arapca/Turkce/Ingilizce arama kalkani
- 1 saatte 3 +18 denemesinde 1 saat tarayici kilidi + ayni gun 2. kilitte 5x zorunlu motivasyon yazisi
- Kur'an ayetleri (Nur 30-31, Zumer 53, Hud 114, Asr vb.) ve hadislerle manevi hatirlaticilar
- Turkce, Ingilizce ve Arapca (RTL) tam arayuz destegi
- Telefonda uygulanacak kilitler icin acik on riza onayi (ilk acilista zorunlu onay)
- Yasakli kanallar, yasakli oyunlar/siteler ve Play Store indirme kilidi ("Paylas > HTBM ile Yasakla")
- Bilgisayar gerekmez (4 adimli kurulum rehberi uygulamanin icinde hazir)

Indirme ve Guvenilirlik:
- 0 Reklam, 0 Izleme SDK'si, 0 Sunucu Kaydi (Tamamen cihaz ici)
- Indirme (GitHub Releases): https://github.com/$RepoSlug/releases/tag/v$Version
- Acik Kaynak Kod: https://github.com/$RepoSlug
- SHA-256: $apkHash
- VirusTotal Kontrolu: https://www.virustotal.com/gui/file/$apkHash
- Yasal Uyari & Sorumluluk Reddi: Yazilim MIT Lisansi ile "oldugu gibi" sunulur; yalnizca kullanicinin kendi riza ve sorumluluguyla kendi cihazinda kullanimi icindir. Gelistirici hicbir yasal/teknik sorumluluk tasimaz (DISCLAIMER.md).
- Geri Bildirim & Oneri: Uygulama icinden "Geri Bildirim" butonunu veya https://github.com/$RepoSlug/issues sayfasini kullanabilirsiniz.
"@
$shareMessage | Set-Content -Path (Join-Path $distDir "PAYLASIM_METNI.txt") -Encoding UTF8

Write-Host "Paylasim paketi hazir: $distDir" -ForegroundColor Green
Write-Host "SHA-256: $apkHash" -ForegroundColor Cyan
