# Sporta

Aplikasi Android untuk memilih latihan di rumah, mengikuti sesi terpandu, dan meninjau riwayat latihan. Katalog bawaan memuat 12 gerakan dan 6 program.

## Menjalankan proyek

1. Ekstrak arsip dan buka folder **Sporta** yang memuat `settings.gradle.kts` di Android Studio.
2. Gunakan Gradle Wrapper bawaan. Sediakan SDK Android 37 dan JDK 25 sesuai konfigurasi Gradle proyek. Izinkan sinkronisasi mengunduh dependensi saat pertama kali dibuka.
3. Pilih modul **app** serta emulator atau ponsel Android API 29 ke atas. Tekan **Run**.
4. Pilih **Masuk sebagai Tamu**. Pemberitahuan bahwa layanan akun belum dikonfigurasi merupakan kondisi normal jika kunci Supabase belum tersedia. Semua latihan dan pencatatan lokal dapat dicoba dalam mode ini.

## Alur demonstrasi

- Dari **Gerakan**, cari Plank, buka detail, lalu simpan sebagai favorit. Panduan YouTube memerlukan koneksi internet.
- Dari **Program**, buka Spartan Pemula. Periksa urutan gerakan dan tekan **Ikuti program**. Mulai latihan dan konfirmasi set setelah menyelesaikan repetisi.
- Untuk demo singkat, akhiri setelah satu set. Pilih **Ringkasan sesi** lalu **Simpan dan lihat Progress**. Sesi yang diakhiri lebih awal hanya mencatat set yang selesai.
- Tambahkan catatan manual menggunakan tombol tambah di **Progress**. Ketuk catatan untuk mengubahnya atau gunakan ikon tempat sampah untuk menghapusnya. Untuk sesi terpandu, ketuk baris untuk melihat rincian.
- Di **Profil**, ubah target mingguan dan periksa hasilnya di Beranda serta Progress. Pengaturan istirahat berlaku pada sesi berikutnya.

## Konfigurasi daring opsional

Untuk memakai akun dan katalog daring, gunakan proyek Supabase Sporta yang sudah disiapkan. Tambahkan `SUPABASE_URL` dan `SUPABASE_KEY` (publishable key dengan awalan `sb_publishable_`) di `local.properties` pada akar proyek, satu properti per baris dalam bentuk nama=nilai. Pertahankan properti SDK. Bangun ulang aplikasi setelah perubahan. Jangan gunakan kunci administratif atau menyertakan berkas konfigurasi lokal dalam distribusi.

Aplikasi membaca tabel gerakan, program, dan program_gerakan. Jika konfigurasi tidak tersedia atau permintaan katalog gagal, aplikasi memakai data bawaan. Riwayat di Room, program yang diikuti, favorit, nama tampilan, foto, dan pengaturan tersimpan di perangkat. Setiap akun memiliki data terpisah dari Tamu. Masuk di perangkat lain tidak menyinkronkan riwayat.

## Pemeriksaan build dan pengujian

Jalankan dari akar proyek setelah SDK tersedia.

- Windows PowerShell — `.\gradlew.bat assembleDebug testDebugUnitTest`
- Linux atau macOS — `sh gradlew assembleDebug testDebugUnitTest`

APK debug dihasilkan di `app/build/outputs/apk/debug/`. Pengujian unit mencakup katalog, urutan gerakan, timer, perhitungan repetisi, dan aktivitas mingguan.
