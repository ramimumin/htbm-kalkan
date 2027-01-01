# Değişiklik Günlüğü (CHANGELOG)

## v2.1.0 (2027-01-01)
- **Sağdan Açılan Menü (Drawer) & Sadeleştirilmiş Tek Sayfa:** Alt gezinme çubuğu kaldırıldı; tüm dillerde (TR, EN, AR) sağ kenardan açılan temiz bir yan menü (`ModalNavigationDrawer`) eklendi.
- **4 Net Sayfa Yapısı:** `Özet`, `Kalkanlar`, `Yasaklı Listeler` ve `Kilit` ayrı sayfalara bölündü; böylece `Kalkanlar` sayfası sade ve ferah hale geldi.
- **Daha Temiz Üst Alan:** Dil seçici çipler (`Oto | TR | EN | عربي`), `Kurulum Rehberi` ve `Geri Bildirim & Güvenlik` kısayolları sağ menüye taşındı.

## v2.0.0 (2027-01-01)
- **Bildirim Tabanlı Sakin Engelleme (Tam Ekran Uygulama Açılmaz):** Yasaklı bir şey açıldığında HTBM artık ekranı kaplayarak açılmıyor; yalnızca üstte sessiz bir uyarı bandı ve dokunulabilir bildirim (*"açma"*) gösterip içeriği kapatıyor.
- **YouTube Yasaklı Kanal & Shorts İyileştirmesi:** Yasaklı kanalların ana sayfada/aramada görünmesi veya kanal profilini açmak artık engellenmiyor; **sadece yasaklı kanalın videosu oynatıldığında** `BACK` ile videoyu kapatıyor (YouTube'dan çıkmıyor).
- **+18 Yanlış Alarm Düzeltmesi:** Arka plan/reklam DNS istekleri artık yanlış `+18` uyarısı ve tarayıcı kilidi tetiklemiyor (siteler `NXDOMAIN` ile sessizce engellenmeye devam ediyor); arama sonucu/öneri satırları ve uzun sohbet mesajları hariç tutuldu.
- **MIUI / Android Erişilebilirlik Kapatma Koruması:** Tüm normal Ayarlar menüleri açık kalırken, Erişilebilirlik içinden HTBM'yi kapatma ve zorla durdurma denemeleri `180 ms` tepki süresiyle anında engelleniyor.

## v1.0.0 (2026-12-25)
- **Öz-Kontrol & Silinemezlik Çekirdeği:** Kalıcı Kalkan Kilidi (zamanlayıcı/PIN olmadan geri dönüşsüz koruma), `Device Admin` / `Device Owner` korumaları ve Android/MIUI/Samsung Erişilebilirlik & Kaldırma Kalkanı (Ayarlar normal açılır, HTBM durdurma/kaldırma engellenir).
- **Tam 3 Dil & `(!)` Açıklama Rozetleri:** Türkçe, İngilizce ve Arapça (`Oto | TR | EN | عربي`, tam RTL) arayüz, ayet/hadisler ve her bölüm için tıklanabilir `(!)` açıklamaları.
- **Reels & Shorts Cerrahi Engeli:** Instagram Reels/Keşfet, YouTube Shorts, TikTok ve tarayıcı kısa videolarını DM ve uzun videoları bozmadan durdurma.
- **Yerel +18 DNS VPN & Arapça/Türkçe/İngilizce İçerik Kalkanı:** Çevrimdışı blocklist, IPv4/IPv6 DNS filtresi, DoT/DoH IP bypass engeli, bölgesel Google/Bing SafeSearch zorlaması, X/Reddit/Telegram hassas içerik koruması ve alternatif proxy tarayıcı engeli.
- **Manevi Hatırlatmalar & Kademeli Ceza:** Tam ekran Nûr 30-31, tövbe/ahiret ve zamanın önemi ayet/hadisleri; 1 saatte 3 +18 girişiminde 1 saat tarayıcı kilidi ve günde 2. kilitte kopyala-yapıştır engelli 5× motivasyon yazma görevi.
- **Kişisel Engel Listeleri & Paylaşım Kısayolu:** Yasaklı Kanallar, Yasaklı Oyun/Uygulamalar (Yüklüden Seç + silinmiş oyun adı ekleme), Yasaklı Özel Siteler, Play Store & APK indirme kilidi, Kick/Twitch canlı yayın engeli ve *"Paylaş > HTBM ile Yasakla"*.
- **Kullanıcı Deneyimi:** Ferah 3 sekmeli tasarım, Kriz/Nefes egzersizi, Gece Dinlenme Kilidi, Temiz Gün Serisi, 4 adımlı Kurulum Rehberi ve Geri Bildirim & Şeffaflık ekranı.
