# Perubahan Pertemuan 14

## M1 — Fondasi desain

### Perubahan dan alasan

- Tema Material 3 memakai palet Sporta dalam mode terang, termasuk saat perangkat memakai tema gelap. Warna tutorial dan level mahir merujuk warna merek agar tetap selaras.
- Judul memakai Montserrat Bold dan isi memakai Inter Regular melalui text appearance Material. Tombol Material memakai Inter Semibold dan token sudut 12 dp. Dua tombol masuk mempertahankan warna masing-masing. Ikon empat tujuan navigasi memakai ukuran 24 dp dan tint dari komponen navigasi.
- Layout XML status bersama menyediakan indikator muat, pesan yang diumumkan ke layanan aksesibilitas, dan tombol Coba lagi. Daftar Catatan Latihan menampilkan status sesuai hasil Flow. Daftar dan ringkasan muncul setelah data tersedia. Tombol coba lagi membatalkan pengamatan lama dan berlangganan kembali. Skema Room dan operasi simpan, ubah, serta hapus tetap memakai implementasi semula.
- Graph navigasi contoh dan string placeholder dilepas setelah pengecekan referensi. ID tujuan navigasi aplikasi tetap sama.

### File yang disentuh

- `app/src/main/java/com/example/sporta/Progress/ProgressFragment.kt`
- `app/src/main/res/drawable/ic_gerakan.xml`
- `app/src/main/res/drawable/ic_home.xml`
- `app/src/main/res/drawable/ic_program.xml`
- `app/src/main/res/drawable/ic_progress.xml`
- `app/src/main/res/layout/activity_base.xml`
- `app/src/main/res/layout/activity_login.xml`
- `app/src/main/res/layout/fragment_progress.xml`
- `app/src/main/res/layout/view_content_state.xml`
- `app/src/main/res/menu/bottom_nav_menu.xml`
- `app/src/main/res/navigation/nav_graph.xml`
- `app/src/main/res/values-night/themes.xml`
- `app/src/main/res/values/colors.xml`
- `app/src/main/res/values/dimens.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/res/values/styles.xml`
- `app/src/main/res/values/themes.xml`
- `docs/CHANGELOG_P14.md`

### Build dan batas verifikasi

- AAPT2 36.0.0 berhasil mengompilasi seluruh direktori resource aplikasi. Style Material yang dipakai tersedia di arsip dependensi lokal. Pemeriksaan whitespace Git lulus.
- Gradle Wrapper 9.6.0 dengan JBR Android Studio gagal pada tahap konfigurasi `assembleDebug`. Gradle melaporkan direktori proyek tidak ada atau tidak dapat ditulis. Percobaan kedua dari salinan persis file yang di-stage, dengan daemon baru dan mode offline, mengalami pesan yang sama. Kompilasi Kotlin, resource linking, pembuatan APK M1, dan pengujian emulator belum terverifikasi.

### Cara memeriksa di emulator

1. Di branch `p14-redesign`, jalankan `.\gradlew.bat assembleDebug` dari terminal proyek lalu jalankan aplikasi lewat Android Studio.
2. Bandingkan tampilan Masuk pada mode sistem terang dan gelap. Pastikan teks tombol terbaca, latar aplikasi tetap terang dan label serta keempat ikon navigasi terbaca saat dipilih maupun tidak.
3. Pada emulator uji tanpa catatan, masuk sebagai tamu dan buka Progress. Indikator muat dapat berlalu sangat cepat. Pastikan pesan kosong dan tombol tambah terlihat.
4. Tambahkan catatan uji 3 set × 8 repetisi. Periksa ringkasan 1 sesi dan 24 repetisi. Buka kembali aplikasi, ubah jumlah repetisi menjadi 10, periksa total 30, lalu hapus hanya catatan uji itu. Pesan kosong harus muncul kembali pada database uji yang semula kosong.
5. Untuk menguji kegagalan baca secara terkontrol, gunakan build debug uji dengan Flow DAO pengganti yang gagal pada pengamatan pertama dan mengembalikan daftar pada percobaan kedua. Pastikan pesan gagal serta tombol Coba lagi tampil, lalu daftar kembali setelah tombol ditekan. Mode pesawat tidak memicu kegagalan baca Room. Skenario simulasi ini belum dijalankan.
