# LaneDeck

LaneDeck adalah aplikasi pendamping renang profesional yang diutamakan offline (offline-first) yang dirancang untuk perenang kompetitif, regu Masters, dan pelatih renang. Aplikasi ini menggabungkan jam tempo sapuan 4 warna di pinggir kolam, penghitungan Critical Swim Speed (CSS), pelacakan efisiensi dayung SWOLF, dan manajemen set kartu basah.

## Fitur

- **Jam Tempo Pinggir Kolam**: Timer sapuan 4 warna analog/digital yang dioptimalkan untuk dek kolam renang yang terang dan penggunaan tahan air.
- **Kalkulator Critical Swim Speed (CSS)**: Secara instan menghitung tempo ambang batas 100m yang tepat dari uji waktu 400m dan 200m.
- **Pelacak SWOLF**: Penghitungan dayung waktu nyata dan penentuan waktu interval untuk optimalisasi golf renang.
- **Dek Set Jari Basah**: Kelola latihan renang khusus dan set rep secara mulus tanpa meraba-raba tetesan air.
- **Ubin Pengaturan Cepat & Widget**: Luncurkan jam tempo secara instan dari laci notifikasi atau layar beranda.
- **Whiteboard OCR Gemini**: Pindai papan tulis latihan pelatih secara offline untuk mengubah tulisan tangan menjadi set digital terstruktur.
- **Hak Istimewa Tingkat Ganda**: Tingkat offline gratis yang berfungsi penuh dengan peningkatan Pro opsional untuk sinkronisasi cloud dan analitik tingkat lanjut.

## Matriks Fitur Tingkat Ganda

| Fitur | Tingkat Gratis | Tingkat Pro |
| :--- | :---: | :---: |
| Jam Tempo Pinggir Kolam & Ubin | Ya | Ya |
| Kalkulator CSS & SWOLF | Ya | Ya |
| Dek Set Jari Basah | Ya | Ya |
| Pindaian Whiteboard OCR | Lokal Saja | Ditingkatkan Cloud |
| Analitik Interval Tingkat Lanjut | Dasar | Penuh |
| Sinkronisasi & Cadangan Cloud | Tidak | Ya |

## Petunjuk Pembuatan

1. Pastikan JDK 17 dan Android SDK 35 (`ANDROID_HOME`) dikonfigurasi.
2. Jalankan build debug:
   ```bash
   ./gradlew assembleFossDebug
   ```

## Kebijakan Privasi

LaneDeck 100% mengutamakan offline tanpa telemetri atau pelacakan. Baca kebijakan privasi lengkap di [Kebijakan Privasi Northfield Software LTD](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#lane-deck).

## Lisensi

Hak Cipta 2026 Northfield Software LTD. Dilisensikan di bawah Lisensi Apache-2.0.
