# Güvenlik ve Doğrulama Rehberi (SECURITY.md)

## 1. İndirilen APK Dosyasının Doğrulanması
İnternetten indirdiğiniz `HTBM-Kalkan-v*.apk` dosyasının geliştirici tarafından imzalandığını ve değiştirilmediğini doğrulamak için:

### Windows PowerShell'de SHA-256 Kontrolü
```powershell
Get-FileHash .\HTBM-Kalkan-v1.0.0.apk -Algorithm SHA256
```
Çıkan SHA-256 değerinin, resmi sürüm yanındaki `SHA256SUMS.txt` dosyası ile birebir aynı olduğunu kontrol edin.

### Android SDK `apksigner` ile İmza Sertifikası Kontrolü
```powershell
apksigner verify --print-certs .\HTBM-Kalkan-v1.0.0.apk
```

### VirusTotal Kontrolü
Paylaşım paketini indirmeden veya kurmadan önce `virustotal.com` üzerinden dosyanın SHA-256 özetini sorgulayabilirsiniz.

## 2. Güvenlik Mimarisi Özeti
- **Şahit PIN Kodu:** Düz metin olarak saklanmaz; her cihaz için rastgele üretilen 16 byte tuz (salt) ile **SHA-256** özetine dönüştürülür ve sabit zamanlı (`MessageDigest.isEqual`) doğrulanır ([LockPolicyEngine.kt](app/src/main/java/com/htbm/shield/data/LockPolicyEngine.kt)).
- **Yedekleme Kapalı (`allowBackup="false"`):** Kilit ve kalkan ayarlarının ADB yedeklemeleriyle değiştirilmemesi için Android Manifest'te `allowBackup="false"` tanımlıdır.
- **Güvenli Açık Bildirimi:** Bir güvenlik açığı veya bypass yöntemi bulursanız lütfen uygulamadaki **Geri Bildirim** ekranı veya GitHub **Issues** üzerinden paylaşın.
