# Gizlilik Politikası — LaneDeck

**Yürürlük Tarihi:** 27.12.2026  
**Geliştirici:** Northfield Software LTD (Maani Singh)  
**Kayıtlı Adres:** 89 Queens Head Road, Birmingham, UK  
**İletişim E-postası:** maanindersinghsidhu@gmail.com  
**Paket Kimliği:** `com.northfield.lanedeck`

## 1. Yerel Öncelikli ve Çevrimdışı Mimari
LaneDeck, havuz kenarında bir hesap gerektirmeden tamamen çevrimdışı çalışacak şekilde tasarlanmıştır. Antrenman desteleri, Kritik Yüzme Hızı (CSS) test girişleri, SWOLF vuruş günlükleri ve görünüm tercihleri, cihazınızda şifrelenmiş Room SQLite veritabanında ve Jetpack DataStore'da yerel olarak saklanır. Analitik, davranışsal telemetri veya üçüncü taraf reklam tanımlayıcıları toplamıyoruz.

## 2. İsteğe Bağlı Google ile Oturum Açma ve Bulut Takım Senkronizasyonu
Pro & Senkronizasyon ekranı içinde Google Kimlik Bilgisi Yöneticisi aracılığıyla oturum açmayı seçerseniz:
- Kimlik doğrulama, Google Kimlik Platformu kiracı izolasyonunu (`lane-deck-fw42h`) kullanır.
- Oturum açtığınız UID ve e-posta adresiniz, kiracı kilitli güvenlik kurallarıyla korunan adlandırılmış Cloud Firestore veritabanımız (`lane-deck`) içinde özel belgelerinizi kapsamlandırmak için münhasıran kullanılır.
- İstediğiniz zaman oturumu kapatabilirsiniz; yerel desteler çevrimdışı olarak erişilebilir kalmaya devam eder.

## 3. İsteğe Bağlı Antrenör Yazı Tahtası OCR (Firebase Yapay Zeka Mantığı)
Bir Pro kullanıcı, yazı tahtası notunda veya eklenen antrenman fotoğrafında **Desteye Aktar** öğesine dokunduğunda, seçilen görüntü ve antrenör kısaltma komutu, desteniz için yapılandırılmış antrenman bloklarını ayrıştırmak amacıyla münhasıran TLS üzerinden Firebase Yapay Zeka Mantığına (`gemini-2.5-flash`) gönderilir. Görüntüler asla satılmaz, reklam için kullanılmaz veya arka planda taranmaz. Çevrimdışıysa veya yapılandırılmamışsa, LaneDeck cihaz içi belirleyici ayrıştırıcısına geri döner.

## 4. Google Play Faturalandırma
Abonelikler (`lanedeck_pro_monthly`, `lanedeck_pro_yearly`) ve ömür boyu kilit açma (`lanedeck_pro_lifetime`) münhasıran Google Play Faturalandırma Kitaplığı v8 tarafından işlenir. Northfield Software LTD, ödeme kartı bilgilerinizi asla almaz veya saklamaz.

## 5. Dışa Aktarımlar ve İzinler
- `POST_NOTIFICATIONS` ve `FOREGROUND_SERVICE_SPECIAL_USE`: Yalnızca aktif havuz kenarı çıkış zamanlayıcısı bildirimini başlattığınızda kullanılır.
- CSV, JSON ve lamine ayak tahtası PDF dışa aktarımları, uygulamaya özel dosyalara yazılır veya açık kullanıcı paylaşımı için gösterilir; dışa aktarılan elektronik tablolar CSV formül öneklerini etkisiz hale getirir.

## 6. Veri Silme ve Destek
İsteğe bağlı bulut senkronizasyonlu destelerin silinmesini talep etmek veya gizlilik soruları sormak için `maanindersinghsidhu@gmail.com` adresine e-posta gönderin veya Northfield Software LTD, 89 Queens Head Road, Birmingham, UK adresine yazın.
