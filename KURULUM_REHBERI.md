# HTBM Kalkan — Kurulum ve Paylaşım Rehberi

## 1. Hızlı Kurulum (Bilgisayar Gerekmez — Herkes İçin)
Arkadaşlarınla paylaşacağın resmi sürüm: **[GitHub Releases — `HTBM-Kalkan-v1.0.0.apk`](https://github.com/ramimumin/htbm-kalkan/releases/latest)** (veya yerel derleme: `app/build/outputs/apk/release/app-release.apk`)

1. APK dosyasını telefona indirip kurun (uygulama içindeki **Kurulum Rehberi** ilk açılışta otomatik açılır).
2. **Bildirim & Pil Muafiyeti:** Kalıcı bildirim iznini ve arka plan pil muafiyetini onaylayın.
   - *Xiaomi / Redmi / POCO:* Uygulama Bilgisi içinden **Otomatik Başlatma**yı açın.
3. **Erişilebilirlik (Reels, Shorts & Ayarlar Koruması):**
   - *Android 13+ "Kısıtlı ayar" uyarısı çıkarsa:* Telefonun *Ayarlar > Uygulamalar > HTBM > sağ üst 3 nokta > Kısıtlı ayarlara izin ver* seçeneğine dokunup tekrar Erişilebilirlik'ten `HTBM Reels/Shorts ve Ayarlar Kalkanı`nı açın.
4. **Yerel +18 DNS VPN:** *Yerel +18 VPN'i Başlat* butonuna basıp onaylayın.
   - Telefonunuzda *Ayarlar > Özel DNS* açıksa **Kapalı** (veya `family.cloudflare-dns.com`) yapın.
5. **Motivasyon Sözü & Kilit:** *Kilit & Kurulum* sekmesinden kendi motivasyon sözünüzü kaydedin, Cihaz Yöneticisini açın ve kilidi başlatın.

---

## 2. Opsiyonel: En Üst Seviye Sistem Kilidi (`Device Owner`)
Yalnızca Güvenli Mod, USB Hata Ayıklama ve sistem Kaldır butonunu OS seviyesinde tamamen kilitlemek isteyenler içindir:

### Yöntem A — Bilgisayardan Tek Tık ADB
1. Telefonda *Geliştirici Seçenekleri > USB Hata Ayıklama*yı açın.
2. *Ayarlar > Hesaplar* kısmındaki Google/cihaz hesaplarını ve varsa İkinci Alan / Çift Uygulamaları geçici kaldırın (yetki verildikten sonra hesaplarınızı tekrar ekleyebilirsiniz).
3. PowerShell'de çalıştırın:
   ```powershell
   powershell -ExecutionPolicy Bypass -File scripts\setup-device-owner.ps1
   ```

### Yöntem B — Sıfırlanmış Cihazda QR Kod Kurulumu
1. `scripts\generate-qr-provisioning.ps1 -DownloadUrl "<APK_INDIRME_URL>"` ile `qr-provisioning.json` dosyasını üretin ve QR koda çevirin.
2. Fabrika ayarlarına sıfırlanmış Android cihazın hoş geldiniz ekranında boş bir yere **6 kez dokunun** ve QR kodu okutun.

---

## 3. Paylaşım Öncesi Kontrol ve Yasal Uyarı
- Yalnızca kendi cihazınızda (veya yasal velisi olduğunuz çocuğun cihazında açık bilgilendirmeyle) kullanın. Kurulum öncesinde uygulama içindeki bilgilendirme ve rıza onayını okuyup kabul etmeniz gerekir. Tam metin için [DISCLAIMER.md](DISCLAIMER.md) dosyasına bakın.
- [keystore/htbm-release.jks](keystore/htbm-release.jks) ve [keystore/keystore.properties](keystore/keystore.properties) dosyalarını mutlaka yedekleyin; sonraki güncellemeler aynı imzayla çıkarsa kimsenin serisi ve ayarları kaybolmaz.
