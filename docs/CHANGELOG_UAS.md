# Sporta untuk UAS

## U1 — Identitas visual, akses akun, Beranda, dan navigasi

Basis pengerjaan adalah commit 1210411 pada p14-redesign. Implementasi memakai layout XML, View Binding, Material Components dan animasi bawaan Android.

### Perubahan

- Logo raster kecil diganti dengan perisai vektor. Splash memakai animasi skala dan transparansi. Saat animasi sistem dimatikan, aplikasi langsung memilih layar sesuai sesi.
- Masuk dan Daftar berbagi satu formulir dengan TabLayout. LoginViewModel tetap mengelola mode, validasi, status proses, dan pesan. Pengguna dapat masuk sebagai tamu saat konfigurasi akun kosong.
- Beranda menyapa pengguna dengan nama depan. Inisial nama membuka Profil. Kartu program menampilkan program pertama yang diikuti menurut urutan katalog, atau program pertama sebagai rekomendasi.
- Ketuk kartu Target mingguan untuk memilih 1 sampai 7 hari. Angka awal 4 hari mengikuti mockup. SharedPreferences menyimpan target menurut ID pemilik. Flow Room memberi daftar catatan pemilik yang sama. Tanggal lokal yang unik pada Senin sampai hari ini menentukan jumlah hari aktif. Streak tetap dihitung lintas minggu.
- Enam ilustrasi otot membuka Direktori dengan filter terkait. Lihat semua membuka katalog lengkap. Rekomendasi harian, tip, dan tutorial tetap tersedia. Kartu masuk secara bertahap saat animasi diaktifkan.
- Foto Login dan banner serta ilustrasi anatomi dibuat dengan ImageGen berdasarkan mockup Sporta dan dikemas sebagai resource lokal. Thumbnail rekomendasi mengikuti foto katalog P14 hingga pembaruan Direktori di U2.

### Pengujian

- Gradle menolak direktori proyek asli dalam sandbox saat pemeriksaan izin tulis. Gradle Wrapper dengan JBR Android Studio dan cache offline berhasil menjalankan assembleDebug dari salinan sementara dengan applicationId asli dan konfigurasi lokal. Build uji tanpa kunci juga berhasil. Paket emulator memakai applicationId terpisah com.example.sporta.u1cek.
- Pixel 7 tanpa kunci berhasil membuka tab Daftar, masuk sebagai Tamu, mengubah target dari 4 ke 3, membuka Spartan Pemula dan mengikutinya. Filter Perut menghasilkan tiga gerakan. Avatar membuka Profil dan rekomendasi membuka detail Pistol Squat.
- Dua catatan pada tanggal yang sama, Push Up Klasik 3 × 10 dan Diamond Push Up 2 × 8, menghasilkan 2 sesi, 46 repetisi, 1 hari beruntun dan target 1/3 hari. Setelah pembaruan APK uji dan pembukaan ulang, target serta data awal tersimpan.

- Dengan konfigurasi Supabase, formulir Daftar kosong menampilkan tiga pesan validasi. Masuk sebagai Tamu lalu Lihat semua membuka 12 gerakan dengan label Katalog dari Supabase. Login dan pendaftaran akun sungguhan belum diuji ulang. Paket uji dihapus setelah pemeriksaan.

### Pemeriksaan lanjutan

1. Jalankan dari Android Studio. Uji masuk dengan akun sendiri dan periksa pemisahan target antara Tamu dan akun.
2. Uji pembesaran font, rotasi, pembaca layar, dan mode animasi sistem nonaktif. Pastikan tombol Tamu dapat dijangkau dengan menggulir saat keyboard terbuka.
3. Ubah target dan catatan pada data uji. Pastikan indikator hari baru kosong setelah catatan terakhir pada hari tersebut dihapus.

### Berkas implementasi U1

- app/src/main/java/com/example/sporta/BaseActivity.kt
- app/src/main/java/com/example/sporta/Home/HomeFragment.kt
- app/src/main/java/com/example/sporta/LoginActivity.kt
- app/src/main/java/com/example/sporta/SplashScreenActivity.kt
- app/src/main/res/color/nav_warna.xml
- app/src/main/res/drawable-nodpi/banner_program.jpg
- app/src/main/res/drawable-nodpi/login_atlet.jpg
- app/src/main/res/drawable-nodpi/otot_bahu.png
- app/src/main/res/drawable-nodpi/otot_bokong.png
- app/src/main/res/drawable-nodpi/otot_dada.png
- app/src/main/res/drawable-nodpi/otot_kaki.png
- app/src/main/res/drawable-nodpi/otot_lengan.png
- app/src/main/res/drawable-nodpi/otot_perut.png
- app/src/main/res/drawable/bg_aktif.xml
- app/src/main/res/drawable/bg_avatar.xml
- app/src/main/res/drawable/bg_form.xml
- app/src/main/res/drawable/bg_ini.xml
- app/src/main/res/drawable/bg_kosong.xml
- app/src/main/res/drawable/bg_splash.xml
- app/src/main/res/drawable/bg_tombol_program.xml
- app/src/main/res/drawable/ic_api.xml
- app/src/main/res/drawable/ic_centang.xml
- app/src/main/res/drawable/ic_gerakan.xml
- app/src/main/res/drawable/ic_home.xml
- app/src/main/res/drawable/ic_kanan.xml
- app/src/main/res/drawable/ic_kunci.xml
- app/src/main/res/drawable/ic_login.xml
- app/src/main/res/drawable/ic_profil.xml
- app/src/main/res/drawable/ic_program.xml
- app/src/main/res/drawable/ic_progress.xml
- app/src/main/res/drawable/ic_surat.xml
- app/src/main/res/drawable/logo_sporta.png
- app/src/main/res/drawable/logo_sporta.xml
- app/src/main/res/layout/activity_base.xml
- app/src/main/res/layout/activity_login.xml
- app/src/main/res/layout/activity_splash_screen.xml
- app/src/main/res/layout/fragment_home.xml
- app/src/main/res/layout/item_hari.xml
- app/src/main/res/layout/item_otot.xml
- app/src/main/res/values/strings.xml
- app/src/main/res/values/styles.xml
