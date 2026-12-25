# Gizlilik Politikası (HTBM Kalkan)

Son güncelleme: 2026-12-19

**HTBM Kalkan**, kullanıcı mahremiyetini en üst düzeyde korumak üzere **%100 cihaz içi (on-device)** çalışacak şekilde tasarlanmıştır.

## 1. Toplanmayan Veriler
HTBM Kalkan **hiçbir kişisel veriyi toplamaz, saklamaz ve dış sunuculara iletmez**:
- Tarama geçmişi, ziyaret edilen siteler veya arama sorguları sunucuya gönderilmez.
- Mesajlar, şifreler, banka/ödeme bilgileri veya ekran görüntüleri okunmaz ve kaydedilmez.
- Reklam kimliği, konum bilgisi, rehber veya cihaz kimlikleri toplanmaz.
- Uygulamada **hiçbir analitik, çökme raporu veya reklam SDK'sı** bulunmaz ([gradle/libs.versions.toml](gradle/libs.versions.toml)).

## 2. Hassas İzinlerin Kullanım Amacı
- **Yerel VPN (`BIND_VPN_SERVICE`):** Trafiği uzak bir VPN sunucusuna yönlendirmez; yalnızca cihaz içinde sanal TUN (`10.88.0.1` / `fd88::1`) üzerinden DNS sorgularını +18/yayın/özel yasaklı liste ile kontrol eder. Engellenmeyen normal alan adları **Cloudflare Family (`1.1.1.3`)** ve **CleanBrowsing Family (`185.228.168.168`)** DNS sunucularına sorulur.
- **Erişilebilirlik (`BIND_ACCESSIBILITY_SERVICE`):** Yalnızca Reels/Shorts kesme, yasaklı kanal/oyun/site kontrolü, +18 arama koruması ve katı kilit aktifken Ayarlar kurcalamasını durdurma amacıyla anlık ekran bilgisini bellekte kontrol eder; hiçbir yere kaydetmez.
- **Cihaz Yöneticisi (`BIND_DEVICE_ADMIN`):** Öz-kontrol kilidi aktifken uygulamanın kolayca devre dışı bırakılmasını önlemek için kullanılır.

## 3. Geri Bildirim Verileri
Kullanıcı **Geri Bildirim** ekranından rapor oluşturduğunda hiçbir veri otomatik gönderilmez. Metin tamamen kullanıcının kontrolünde oluşturulur ve yalnızca kullanıcının seçtiği paylaşım kanalıyla (Telegram, E-posta, GitHub vb.) kullanıcı tarafından gönderilir.

## 4. Yasal Uyarı ve Sorumluluk Reddi
HTBM Kalkan [MIT Lisansı](LICENSE) ve [DISCLAIMER.md](DISCLAIMER.md) kapsamında **"olduğu gibi"** sunulur; yalnızca kullanıcının açık ön rızası ile kendi cihazında kullanılır. Geliştirici herhangi bir garanti vermez ve kullanımdan doğabilecek hiçbir hukuki veya teknik sorumluluk taşımaz.
