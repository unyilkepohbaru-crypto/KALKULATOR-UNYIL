# KALKULATOR UNYIL

Aplikasi kalkulator Android dengan tombol angka dan operasi seperti kalkulator pada umumnya, ditambah:

- Sambungkan Printer: membuka pengaturan layanan cetak Android.
- Cetak Struk: mencetak riwayat perhitungan melalui dialog cetak Android.
- Mendukung printer yang sudah ditambahkan/diaktifkan pada layanan cetak Android, termasuk printer jaringan atau Bluetooth jika tersedia layanan/driver Android dari produsennya.

## Build APK

GitHub Actions menjalankan build melalui workflow **Build APK Android**. Buka tab Actions, jalankan workflow, lalu unduh artifact bernama `kalkulator-unyil-apk`.

## Catatan printer

Tombol Sambungkan Printer membuka pengaturan cetak Android. Pasang atau aktifkan layanan/driver printer terlebih dahulu. Untuk printer Bluetooth thermal tertentu, mungkin diperlukan aplikasi layanan printer/driver dari produsennya; dukungan bergantung pada model printer.
