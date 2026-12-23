# Vision Offline Full

Proyek Android Kotlin untuk Dynamic Pill lokal.

## Build
Proyek ini menggunakan Android Gradle Plugin 8.7.3, Kotlin 2.0.21, Gradle 8.9, Java 17, dan Android SDK 35.

GitHub Actions akan membangun APK saat ada push ke branch `main` atau saat workflow dijalankan manual. Hasil APK tersedia sebagai artifact `Vision-Offline-Full-APK`.

## Instalasi dan izin
1. Instal APK debug.
2. Buka Vision Offline.
3. Aktifkan akses notifikasi pada pengaturan Android.
4. Aktifkan izin tampil di atas aplikasi.
5. Kembali ke aplikasi dan tekan Jalankan Vision Pill.

Pada HyperOS, izinkan autostart dan atur baterai aplikasi ke tanpa pembatasan bila pill sering dihentikan sistem.

## Fitur saat ini
- Dashboard aktivasi dan panduan izin.
- NotificationListenerService untuk membaca judul/isi notifikasi yang diizinkan Android.
- Overlay pill yang bisa diketuk untuk membuka detail dan digeser.
- Pemrosesan notifikasi di perangkat.

## Batasan Android
Balas cepat hanya dapat dilakukan bila aplikasi asal menyediakan RemoteInput. Kontrol panggilan penuh membutuhkan role/izin sistem yang tidak tersedia untuk aplikasi overlay biasa. Media, timer, alarm, dan navigasi bergantung pada sesi media atau notifikasi yang dipublikasikan aplikasi sumber.

## Catatan status
Ini adalah fondasi aplikasi fungsional yang dapat dibangun, bukan salinan aplikasi Vision/KitoStudio dan belum setara fitur penuh aplikasi tersebut. Uji perangkat nyata tetap diperlukan sebelum menyatakan semua fitur stabil.
