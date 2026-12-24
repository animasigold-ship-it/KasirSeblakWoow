# Kasir Seblak Wow

Aplikasi kasir Android offline untuk Seblak Wow.

## Fitur versi awal
- Paket seblak, topping, dan minuman sesuai poster.
- Pilihan level pedas 1–15 dan biaya tambahan.
- Keranjang dan perhitungan total.
- Pembayaran tunai atau pencatatan QRIS.
- Hitung kembalian untuk tunai.
- Riwayat transaksi dan laporan omzet harian/bulanan.
- Data transaksi disimpan lokal di HP.

## Build APK melalui GitHub
1. Buat repository GitHub baru, misalnya `KasirSeblakWow`.
2. Upload seluruh isi folder project ini ke repository (bukan folder ZIP-nya).
3. Buka tab **Actions** dan izinkan workflow jika diminta.
4. Pilih workflow **Build APK Kasir Seblak Wow**, lalu tekan **Run workflow**.
5. Setelah selesai, buka hasil run dan unduh artifact **KasirSeblakWow-APK**.
6. Ekstrak ZIP artifact, lalu pasang `app-debug.apk` di Android.

Catatan: QRIS pada versi ini hanya menandai metode pembayaran; belum membuat kode QR pembayaran otomatis.
