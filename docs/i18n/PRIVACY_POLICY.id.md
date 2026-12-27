# Kebijakan Privasi — LaneDeck

**Tanggal Efektif:** 27-12-2026  
**Pengembang:** Northfield Software LTD (Maani Singh)  
**Alamat Terdaftar:** 89 Queens Head Road, Birmingham, UK  
**Email Kontak:** maanindersinghsidhu@gmail.com  
**ID Paket:** `com.northfield.lanedeck`

## 1. Arsitektur Lokal-Pertama & Offline
LaneDeck dirancang untuk berjalan sepenuhnya offline di dek kolam tanpa memerlukan akun. Dek latihan, entri uji Critical Swim Speed (CSS), catatan dayung SWOLF, dan preferensi tampilan disimpan secara lokal di perangkat Anda dalam database Room SQLite yang dienkripsi saat istirahat dan Jetpack DataStore. Kami tidak mengumpulkan analitik, telemetri perilaku, atau pengenal iklan pihak ketiga.

## 2. Masuk Google Opsional & Sinkronisasi Cloud Regu
Jika Anda memilih untuk masuk melalui Google Credential Manager di dalam layar Pro & Sinkronisasi:
- Autentikasi menggunakan isolasi penyewa Google Identity Platform (`lane-deck-fw42h`).
- UID dan email yang Anda masukan digunakan semata-mata untuk mencakup dokumen pribadi Anda di dalam database Cloud Firestore bernama kami (`lane-deck`), dilindungi oleh aturan keamanan yang dikunci penyewa.
- Anda dapat keluar kapan saja; dek lokal tetap dapat diakses secara offline.

## 3. Whiteboard OCR Pelatih Opsional (Firebase AI Logic)
Ketika pengguna Pro mengetuk **Impor ke Dek** pada catatan papan tulis atau foto latihan yang dilampirkan, gambar yang dipilih dan prompt singkatan pelatih dikirim melalui TLS ke Firebase AI Logic (`gemini-2.5-flash`) semata-mata untuk mengurai blok latihan terstruktur untuk dek Anda. Gambar tidak pernah dijual, digunakan untuk iklan, atau dipindai di latar belakang. Jika offline atau tidak dikonfigurasi, LaneDeck kembali ke parser deterministik pada perangkat.

## 4. Penagihan Google Play
Langganan (`lanedeck_pro_monthly`, `lanedeck_pro_yearly`) dan buka kunci seumur hidup (`lanedeck_pro_lifetime`) diproses secara eksklusif oleh Google Play Billing Library v8. Northfield Software LTD tidak pernah menerima atau menyimpan detail kartu pembayaran Anda.

## 5. Ekspor & Izin
- `POST_NOTIFICATIONS` dan `FOREGROUND_SERVICE_SPECIAL_USE`: digunakan semata-mata saat Anda memulai notifikasi timer send-off pinggir kolam yang aktif.
- Ekspor CSV, JSON, dan PDF papan selancar yang dilaminasi ditulis ke file yang dicakup aplikasi atau ditampilkan untuk pembagian pengguna yang eksplisit; spreadsheet yang diekspor menetralkan awalan rumus CSV.

## 6. Penghapusan Data & Dukungan
Untuk meminta penghapusan dek yang disinkronkan cloud opsional atau mengajukan pertanyaan privasi, hubungi `maanindersinghsidhu@gmail.com` atau tulis ke Northfield Software LTD, 89 Queens Head Road, Birmingham, UK.
