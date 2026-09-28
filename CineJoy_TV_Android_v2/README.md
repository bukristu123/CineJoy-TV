# CineJoy TV v2

Versi ini mempertahankan interface website CineJoy dan menambahkan lapisan navigasi khusus TV.

## Yang ditambahkan

- Remote D-pad kiri/kanan/atas/bawah.
- Tombol OK/Enter untuk memilih elemen.
- Spatial navigation: aplikasi memilih elemen terdekat sesuai arah remote, bukan mengandalkan posisi mouse.
- Scroll otomatis mengikuti elemen yang sedang fokus.
- Focus ring putih + sedikit zoom agar pilihan mudah dilihat dari sofa.
- Back kembali ke halaman sebelumnya.
- Video fullscreen.
- Layar tetap fullscreen.
- User agent diberi penanda CineJoyTV/2.0.

## Catatan

Ini masih WebView. Karena layout HTML CineJoy tetap dipakai, kualitas "seperti Netflix" bergantung pada struktur tombol/kartu yang tersedia di website. Jika website sudah memiliki kartu film yang bisa diklik, spatial navigation akan mencoba mengarahkan fokus antar-kartu secara otomatis.

## Build

Buka folder ini di Android Studio, lakukan Gradle Sync, lalu:
Build > Build APK(s)

APK debug:
app/build/outputs/apk/debug/app-debug.apk