# Kukang Browser B860H

Browser native ringan khusus ZTE B860H (Android 6 / API 23, RAM 1 GB) dengan AdBlock dan update otomatis dari GitHub Releases.

## Fitur
- UI native ala ruang film IDLIX + KukangJawa, bookmark Kukang Jawa / YouTube TV / Google / Wikipedia
- AdBlock domain iklan, pop-up, redirect paksa, cosmetic hide dasar
- Kursor remote D-pad, OK klik, Back kembali, Menu pengaturan
- Mode TV / Desktop, fullscreen video, hapus cache & cookie
- Update otomatis: cek GitHub Releases saat aplikasi dibuka, download, verifikasi SHA256, lalu prompt install Android
- Mesin web: WebView bawaan Android 6

## Batas
- Situs modern tertentu bisa putih/error karena WebView Android 6 tua.
- Iklan di dalam video YouTube tidak bisa diblokir browser biasa.
- Install update tetap butuh klik izin Android (tidak bisa silent tanpa root).

## Install di STB
1. Unduh APK dari GitHub Releases repo ini.
2. Salin ke flashdisk, install dari file manager STB.
3. Izinkan install dari sumber tidak dikenal bila diminta.

## Rilis update baru
1. Naikkan `versionCode`/`versionName` di `AndroidManifest.xml` dan `CURRENT_VERSION_CODE` di `MainActivity.java`.
2. Build: `./build.sh`
3. Publish: `./publish-update.sh "catatan rilis"`
4. Aplikasi versi lama akan menawarkan update saat dibuka.

Keystore penandatangan tidak disimpan di repo ini.
