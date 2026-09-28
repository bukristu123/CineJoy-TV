# Cara membuat APK CineJoy tanpa Android Studio

## 1. Buat akun GitHub

Buka https://github.com/ lalu buat akun jika belum punya.

## 2. Buat repository

Setelah login:
- klik `+` → `New repository`
- beri nama: `CineJoy-TV`
- pilih `Public` atau `Private`
- klik `Create repository`

## 3. Upload project

Upload **isi folder CineJoy_TV_Android_v2**, bukan file ZIP-nya.

Di repository:
- `Add file`
- `Upload files`
- upload semua isi project
- pastikan folder `.github/workflows/build-apk.yml` ikut ter-upload
- klik `Commit changes`

## 4. Jalankan build

Buka tab:

`Actions`

Pilih:

`Build CineJoy TV APK`

Klik:

`Run workflow`

Tunggu sampai selesai.

## 5. Download APK

Jika status sudah hijau:
- buka hasil workflow tersebut
- cari bagian `Artifacts`
- download `CineJoy-TV-debug`
- extract ZIP
- di dalamnya ada:

`app-debug.apk`

Itulah APK yang bisa disideload ke Google TV.

## Catatan

Workflow ini membuat APK debug. Untuk penggunaan pribadi di TV, APK debug cukup untuk pengujian/sideload. Untuk publikasi ke Google Play, perlu signing/release build tersendiri.