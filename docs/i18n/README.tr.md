# LaneDeck

LaneDeck, rekabetçi yüzücüler, Master takımları ve yüzme antrenörleri için tasarlanmış, çevrimdışı öncelikli profesyonel bir yüzme refakatçi uygulamasıdır. Havuz kenarı 4 renkli yelkovanlı tempo saati, Kritik Yüzme Hızı (CSS) hesaplaması, SWOLF vuruş verimliliği takibi ve ıslak parmak kart set yönetimini birleştirir.

## Özellikler

- **Havuz Kenarı Tempo Saati**: Parlak havuz kenarları ve suya dayanıklı kullanım için optimize edilmiş analog/dijital 4 renkli yelkovanlı zamanlayıcı.
- **Kritik Yüzme Hızı (CSS) Hesaplayıcı**: 400m ve 200m zaman denemelerinden tam 100m eşik temposunu anında hesaplar.
- **SWOLF Takibi**: Yüzme golfü optimizasyonu için gerçek zamanlı vuruş sayımı ve aralık zamanlaması.
- **Islak Parmak Deste Seti**: Su damlacıklarıyla uğraşmadan özel yüzme antrenmanlarını ve tekrar setlerini sorunsuzca yönetin.
- **Hızlı Ayar Kutucuğu ve Widget'lar**: Bildirim panelinizden veya ana ekranınızdan tempo saatini anında başlatın.
- **Gemini Yazı Tahtası OCR**: El yazısını yapılandırılmış dijital setlere dönüştürmek için antrenör antrenman yazı tahtalarını çevrimdışı tarayın.
- **Çift Katmanlı Hak**: Bulut senkronizasyonu ve gelişmiş analitik için isteğe bağlı Pro yükseltmesiyle tam işlevsel ücretsiz çevrimdışı katman.

## Çift Katmanlı Özellik Matrisi

| Özellik | Ücretsiz Katman | Pro Katman |
| :--- | :---: | :---: |
| Havuz Kenarı Tempo Saati ve Kutucuk | Evet | Evet |
| CSS ve SWOLF Hesaplayıcı | Evet | Evet |
| Islak Parmak Deste Seti | Evet | Evet |
| Yazı Tahtası OCR Taramaları | Yalnızca Yerel | Bulut Destekli |
| Gelişmiş Aralık Analitiği | Temel | Tam |
| Bulut Senkronizasyonu ve Yedekleme | Hayır | Evet |

## Derleme Talimatları

1. JDK 17 ve Android SDK 35 (`ANDROID_HOME`) ayarlarının yapıldığından emin olun.
2. Hata ayıklama derlemesini çalıştırın:
   ```bash
   ./gradlew assembleFossDebug
   ```

## Gizlilik Politikası

LaneDeck, sıfır telemetri veya izleme ile %100 çevrimdışı önceliklidir. Gizlilik politikasının tamamını [Northfield Software LTD Gizlilik Politikası](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#lane-deck) adresinden okuyun.

## Lisans

Telif Hakkı 2026 Northfield Software LTD. Apache-2.0 Lisansı altında lisanslanmıştır.
