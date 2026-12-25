# HTBM Kalkan — Android Öz-Kontrol, +18 ve Kısa Video Kalkanı

**HTBM Kalkan**, gençlerin ve iradesini korumak isteyen herkesin **+18 içerik**, **Reels / Shorts / TikTok**, **boş canlı yayınlar (Kick, Twitch vb.)** ve **bağımlılık yapan oyunlar** karşısında kendi öz-kontrolünü güçlendirmesi için geliştirilmiş **açık kaynaklı, reklamsız ve tamamen cihaz içi** bir Android öz-kontrol uygulamasıdır.

> **Özet Güvence:** 0 reklam, 0 izleme SDK'sı, 0 sunucu kaydı. Tüm kaynak kodu açıktır ve güncel sürüm (`HTBM-Kalkan-v1.0.0.apk`) [GitHub Releases](https://github.com/ramimumin/htbm-kalkan/releases/latest) üzerinden indirilebilir.

* **Resmi APK SHA-256:** `c00fadf434c9a8162b721665cabf1717d0429477a0d0864887842ae2e1b3adb8`

---

## Temel Özellikler

* **Cerrahi Reels & Shorts Engeli:** Instagram DM ve YouTube uzun videoları açık kalırken **Instagram Reels / Keşfet**, **YouTube Shorts**, **TikTok** ve tarayıcı kısa video linklerini anında keser.
* **Çok Katmanlı +18 Kalkanı (Türkçe, İngilizce & Arapça):**
  * Tamamen cihaz içi yerel VPN (`VpnService`) ile +18 alan adlarını ve DoH bypass uç noktalarını engeller, Google/Bing **SafeSearch** zorlar.
  * Chrome, Samsung Internet, Mi Browser, Google Arama, X, Reddit ve Telegram'da +18 aramaları ve hassas içerik uyarılarını algılayıp müdahale eder.
  * Yandex, Opera Mini/GX, UC Browser, Aloha, Tor gibi proxy/bypass tarayıcılarını kapatır.
* **Kademeli Tarayıcı Cezası & Zorunlu 5× Motivasyon Görevi:**
  * 1 saat içinde 3 kez +18 girişimi olursa tüm tarayıcılara erişim **1 saatliğine** kilitlenir.
  * Aynı gün içinde 2 kez 1 saatlik kilit tetiklenirse, önceden yazdığın **Kişisel Motivasyon Sözünü** kopyala-yapıştır yapmadan **5 kez elinle yazman** zorunlu olur.
* **Manevi & Değer Odaklı Tam Ekran Hatırlatıcılar:**
  * +18 müdahalelerinde *Nûr 30-31*, *Zümer 53*, *Furkân 70*, *Hûd 114*, *Mü'minûn 1-11* ayetleri ile tövbe ümidi ve ahiret motivasyonu hadisleri gösterilir.
  * Reels/Shorts/yayın engellerinde *Asr 1-3*, *İnşirâh 7-8* ve zamanın önemi hadisleri hatırlatılır.
* **Yasaklı Kanallar, Oyunlar, Özel Siteler & Play Store Kilidi:**
  * Bağımlı olduğun YouTube kanallarını, Instagram hesaplarını, sildiğin oyunları (tekrar indirmemek için) veya özel siteleri ekleyebilirsin — ayrıca **"Paylaş → HTBM ile Yasakla"** menüsüyle tek dokunuşla eklenir.
  * Kilitliyken listeye yeni yasak **eklenir**, ama kilit açılmadan **silinmez**.
* **3 Dil Desteği (`Oto | TR | EN | عربي`):** Tüm arayüz, servis bildirimleri, kurulum rehberi ve manevi hatırlatmalar **Türkçe, İngilizce ve Arapça (tam RTL)** olarak anında değiştirilebilir.
* **Silinemezlik & Öz-Kontrol Kilit Motoru:**
  * **Normal Kurulum (Bilgisayarsız):** `Device Admin` + Android/MIUI/Samsung Erişilebilirlik & Kaldırma Kalkanı (Ayarlar normal açılır, yalnızca HTBM'yi Erişilebilirlikten kapatma veya kaldırma engellenir) + **Sadece Şahit PIN Kilidi** (zamanla kendi kendine açılma yoktur).
  * **Tam Sistem Kilidi (`Device Owner` — Opsiyonel):** ADB veya sıfır cihazda QR kod ile kurulduğunda OS seviyesinde kaldırma bloğu, Güvenli Mod ve Always-On VPN zorlaması sağlar.
* **Kriz / Sakinleşme Molası & Gece Kilidi:**
  * Anlık dürtüde 5/10/15 dakikalık kilitleme + 4-4-6 nefes egzersizi, Gece Dinlenme Kilidi (`23:00–06:00` vb.) ve Temiz Gün Serisi (Streak).

---

## Güvenilirlik ve Şeffaflık Kanıtları

İnternetten `.apk` indirirken güvenmek zorundasınız değil, **doğrulayabilirsiniz**:

1. **Sıfır İzleme ve Sıfır Reklam Bağımlılığı:**
   * [gradle/libs.versions.toml](gradle/libs.versions.toml) ve [app/build.gradle.kts](app/build.gradle.kts) dosyalarını inceleyebilirsiniz: Projede **Firebase Analytics, Crashlytics, AdMob, Facebook SDK veya herhangi bir reklam/izleme kütüphanesi yoktur.** Yalnızca resmi AndroidX ve Jetpack Compose kütüphaneleri kullanılmıştır.
2. **Yerel VPN Trafik Güvencesi:**
   * [HtbmLocalVpnService.kt](app/src/main/java/com/htbm/shield/vpn/HtbmLocalVpnService.kt) tüm internet trafiğini değil **yalnızca sanal DNS sunucusu (`10.88.0.1` / `fd88::1`) ve bilinen filtresiz DoT/DoH IP'lerini** tünele alır.
   * Tarayıcı geçmişiniz, şifreleriniz veya uygulama içerikleriniz **hiçbir HTBM sunucusuna gönderilmez** (HTBM'nin bir backend sunucusu yoktur). Engellenmeyen normal DNS sorguları yalnızca **Cloudflare Family (`1.1.1.3`)** / **CleanBrowsing Family (`185.228.168.168`)** ile çözülür.
3. **Erişilebilirlik (`AccessibilityService`) Sınırı:**
   * [HtbmAccessibilityService.kt](app/src/main/java/com/htbm/shield/accessibility/HtbmAccessibilityService.kt) içinde hiçbir ağ çağrısı, dosya kaydı veya tuş kaydedici (keylogger) yoktur; ekran düğümleri yalnızca anlık bellekte kontrol edilip unutulur.
4. **Kriptografik İmza ve SHA-256 Doğrulaması:**
   * Her sürümle birlikte `SHA256SUMS.txt` ve `DOGRULAMA_VE_GUVENLIK_RAPORU.txt` üretilir. İndirdiğiniz APK'nın SHA-256 özetini kontrol ederek dosyanın değiştirilmediğinden emin olabilirsiniz.
   * Ayrıntılar için [PRIVACY.md](PRIVACY.md), [SECURITY.md](SECURITY.md), [DISCLAIMER.md](DISCLAIMER.md) ve [LICENSE](LICENSE) dosyalarına bakın.

---

## Kurulum (Bilgisayar Gerekmez)

Ayrıntılı adımlar için [KURULUM_REHBERI.md](KURULUM_REHBERI.md) dosyasına bakın; özetle:

1. [GitHub Releases](https://github.com/ramimumin/htbm-kalkan/releases/latest) üzerinden `HTBM-Kalkan-v1.0.0.apk` dosyasını indirin ve SHA-256 özetini (`c00fadf434c9a8162b721665cabf1717d0429477a0d0864887842ae2e1b3adb8`) doğrulayın.
2. Kurup açın; **4 adımlı Kurulum Rehberi** sizi otomatik yönlendirecektir:
   * Bildirim ve Pil Muafiyeti izni (Xiaomi cihazlarda *Uygulama Bilgisi > Otomatik Başlatma*'yı açın).
   * Erişilebilirlik izni (*Android 13+ "Kısıtlı ayar"* uyarısında *Uygulama Bilgisi > sağ üst 3 nokta > Kısıtlı ayarlara izin ver*).
   * Yerel +18 VPN başlatma (*Ayarlar > Özel DNS* varsa **Kapalı** veya `family.cloudflare-dns.com` yapın).
   * Kişisel motivasyon sözü ve kilit aktifleştirme.

---

## Geri Bildirim ve Katkı

* **Uygulama İçinden:** **Özet > Geri Bildirim** (veya **Kilit & Kurulum > Güvenlik & Görüş**) butonundan hata bildirimi, yeni +18/bahis/yayın sitesi veya özellik önerisi oluşturup tek dokunuşla paylaşabilirsiniz.
* **GitHub Üzerinden:** Yeni hata raporu veya site/özellik önerisi için [GitHub Issues](https://github.com/ramimumin/htbm-kalkan/issues) sekmesindeki şablonları kullanabilirsiniz.

---

## Kaynaktan Kendiniz Derlemek İçin

```powershell
# Birim testlerini çalıştır + imzalı Debug ve Release APK üret
powershell -ExecutionPolicy Bypass -File scripts\build-release.ps1

# Paylaşılabilir doğrulamalı sürüm paketini (dist/) hazırla
powershell -ExecutionPolicy Bypass -File scripts\prepare-public-release.ps1
```

---

## Yasal Uyarı ve Sorumluluk Reddi

* **Açık Rıza Şartı:** Uygulama ilk açılışta *"Telefonda olacakları (kilitlenme, kaldırma engeli, izin kısıtlamaları, PIN unutma riski) ve sorumluluk reddini önceden okudum, anladım ve kendi rızamla kabul ediyorum"* onayını ister.
* **Olduğu Gibi Sunum (MIT Lisansı):** HTBM Kalkan hiçbir açık veya zımni garanti verilmeksizin **"olduğu gibi"** sunulmaktadır. Şahit PIN unutulması, 1 saatlik tarayıcı cezaları, `Device Owner` sıfırlama gereksinimi, kaçırılan/istenmeyen engellemeler veya yetkisiz kullanım dahil hiçbir durumdan geliştirici sorumlu değildir.
* **Yasal Kullanım:** Yazılım yalnızca kullanıcının kendi cihazında gönüllü öz-kontrol (veya velayet altındaki reşit olmayan çocuğun cihazında açık bilgilendirmeyle ebeveyn kontrolü) içindir; başkasının cihazına izinsiz kurulması yasaktır. Tam metin: [DISCLAIMER.md](DISCLAIMER.md) | [LICENSE](LICENSE)
