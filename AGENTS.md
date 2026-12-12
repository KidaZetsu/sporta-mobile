# AGENTS.md — Sporta (Android, Kotlin)

Dokumen ini adalah briefing untuk agent yang mengedit proyek ini. Baca seluruhnya sebelum mengubah apa pun.

## 1. Tentang aplikasi

Sporta adalah aplikasi direktori latihan di rumah tanpa alat dengan tema Spartan (disiplin, konsisten, di mana saja). Target pengguna: umum. Pengguna bisa masuk sebagai tamu atau dengan akun. Ini proyek kuliah Mobile Programming (Politeknik Caltex Riau) yang akan dipresentasikan saat UAS dan dinilai, jadi kode harus rapi dan bisa dijelaskan oleh mahasiswanya.

- Repo: https://github.com/KidaZetsu/sporta-mobile (branch master)
- Package dan applicationId: `com.example.sporta`
- Bahasa UI: Indonesia (semua teks lewat `strings.xml`, bukan hardcode)
- Pemilik: Gede Abhita (KidaZetsu)

## 2. Aturan teknis yang tidak boleh dilanggar

- Tetap **XML layout + View Binding**. Jangan migrasi ke Jetpack Compose.
- Tetap Kotlin dengan **AGP 9.4.1 built-in Kotlin**. Jangan menambah plugin `kotlin-android`.
- **Jangan menaikkan atau mengganti versi** AGP, KSP (2.3.13), Room (2.8.5), compileSdk/targetSdk 37, minSdk 29. Versi dikelola di `gradle/libs.versions.toml`. Dependensi baru boleh ditambahkan lewat version catalog.
- Fitur **Catatan Latihan (Room)** sudah berjalan dan **tidak boleh rusak**: `data/AppDatabase`, `data/dao/RiwayatDao`, `data/entity/RiwayatEntity` (tabel `riwayat_latihan`: id, namaGerakan, jumlahSet, jumlahRep, catatan, tanggal), `Progress/ProgressFragment`, `Progress/RiwayatFormActivity`, `Progress/RiwayatAdapter`. Jika skema berubah, naikkan versi database dan sediakan migrasi.
- Jangan commit rahasia. URL dan key Supabase dibaca dari `local.properties` (sudah di `.gitignore`) lewat `buildConfigField`. Aplikasi **harus tetap bisa di-build dan dijalankan tanpa key** (masuk mode offline dengan data lokal).
- Hanya publishable key yang boleh dipakai di aplikasi. Jangan pernah memakai secret key atau service_role.
- Setiap kali selesai satu milestone: jalankan `./gradlew assembleDebug` jika bisa. Jika tidak bisa dijalankan di lingkunganmu, katakan terus terang, jangan mengaku sudah teruji.
- Jangan menghapus file atau folder di luar yang jelas tidak terpakai (lihat bagian 5). Jangan `git push --force`.

## 3. Struktur kode saat ini

```
app/src/main/java/com/example/sporta/
  BaseActivity            Bottom Navigation + fragment utama (replaceFragment)
  SplashScreenActivity    Splash, lanjut ke Login atau Beranda
  LoginActivity           Login (masih palsu: username == password) dan "Masuk sebagai Tamu"
  DetailActivity          Detail gerakan
  WebViewActivity         Panduan online
  Home/                   HomeFragment, tutorial/ (ViewPager2 + DotsIndicator)
  Gerakan/                GerakanFragment (ListView lama, 4 item hardcode), GerakanAdapter, GerakanModel
  Program/                ProgramFragment (ListView lama, 8 item hardcode)
  Latihan/                LatihanActivity (Pusat Latihan: TabLayout + ViewPager2),
                          DaftarGerakanFragment, ProgramLatihanFragment, TipsFragment,
                          GerakanData (12 gerakan), ProgramData (6 program), adapter RecyclerView
  Progress/               ProgressFragment, RiwayatAdapter, RiwayatFormActivity (Room)
  data/                   AppDatabase, dao/RiwayatDao, entity/RiwayatEntity
```

Login memakai `SharedPreferences("user_pref")` dengan kunci `isLogin` dan `username`; tamu memakai username "Tamu".

Catatan jujur tentang kondisi sekarang:
- Dua versi data: tab Gerakan dan Program di bottom nav (data lama, sedikit) berbeda dengan Pusat Latihan (data baru, lengkap). Ini harus disatukan.
- Kartu streak di Beranda masih angka tetap (7 hari).
- Halaman Detail belum terhubung ke Catatan Latihan.
- Login belum memakai akun sungguhan.
- Sisa template yang tidak terpakai: `res/navigation/nav_graph.xml` merujuk ke `Latihan.FirstFragment`/`SecondFragment` yang tidak ada, dan `strings.xml` berisi `lorem_ipsum` serta string template. Boleh dibersihkan.

## 4. Identitas visual

Warna (`res/values/colors.xml`): merah `#D62828` (utama), merah tua `#9B1C1C`, oranye `#F77F00` (aksen), charcoal `#1C1C21`, latar `#F8F6F3`, surface putih, border `#E7E4DF`. Level: pemula hijau `#2E9E5B`, menengah kuning `#F5A524`, mahir merah `#D62828`. Mode terang saja.
Font: Montserrat (bold, extrabold) untuk judul, Inter (regular, medium, semibold) untuk isi. File ada di `res/font/`. Tema: `Theme.Material3.Light.NoActionBar`. Logo: `logo_sporta.png`, dekorasi perisai: `deco_shield*.png`. Gaya: energik, tegas, bersih, bukan ramai.

## 5. Misi: Pertemuan 14 (tenggat Minggu 13 Des 2026 pukul 23.59)

Tujuan: mengubah Sporta dari "tugas modul" menjadi aplikasi yang terasa profesional seperti aplikasi di Play Store, tanpa terikat konsep modul praktikum. Komponen di luar modul diperbolehkan. Hasil akan dilaporkan dengan kode, layout, hasil emulator, dan analisa, jadi **setiap perubahan harus bisa dijelaskan**.

Kerjakan **berurutan per milestone**. Tiap milestone harus meninggalkan aplikasi dalam keadaan bisa di-build, lalu di-commit sendiri dengan pesan berawalan `P14-M<n>:`. Jangan lanjut ke milestone berikutnya sebelum yang sekarang selesai dan beres. Jika waktu habis, milestone yang sudah selesai harus tetap utuh dan berguna.

**M1. Fondasi desain.** Rapikan tema dan design system: token warna/dimens/tipografi/shape, style teks dan tombol yang konsisten, ikon yang seragam, dan bersihkan sisa template. Tambahkan state yang konsisten: loading (skeleton atau progress), kosong, dan error dengan tombol coba lagi.

**M2. Data dan Supabase.** Lihat bagian 6. Buat lapisan data (Repository) yang mengambil katalog gerakan dan program dari Supabase dan **jatuh balik ke data lokal** (`GerakanData`, `ProgramData`) jika offline atau key kosong. Satukan sumber data semua halaman.

**M3. Akun.** Daftar dan masuk lewat Supabase Auth (email dan password), simpan sesi, logout, dan tetap ada mode tamu. Hapus login palsu `username == password`. Tampilkan validasi dan pesan error dalam bahasa Indonesia.

**M4. Perombakan layar.** Navigasi bawah: Beranda, Gerakan, Program, Progress, Profil. Pusat Latihan (tab Gerakan/Program/Tips) dilebur ke struktur baru, tips dipindah menjadi bagian di Beranda atau Gerakan. Semua daftar memakai RecyclerView. Layar:
- Splash dan Masuk/Daftar yang rapi.
- Beranda: sapaan, kartu streak yang dihitung dari Room (hari berturut-turut berdasarkan `tanggal` di `riwayat_latihan`), program yang sedang diikuti, rekomendasi, tips.
- Gerakan: pencarian, filter otot dan level, kartu yang bagus.
- Detail gerakan: foto besar, otot, level, target set/rep, langkah, tombol **Catat latihan ini** (membuka form Catatan Latihan dengan nama gerakan terisi), tombol panduan online.
- Program: daftar program dengan level dan durasi, detail program berisi daftar gerakan berurutan, dan tombol ikuti/berhenti.
- Progress: ringkasan (sesi, total repetisi, streak), riwayat, tambah/ubah/hapus tetap berfungsi.
- Profil: nama, status tamu atau akun, tombol logout.

**M5. Poles.** Transisi dan animasi halus, ukuran sentuh minimal 48dp, kontras teks, dukungan layar kecil, edge-to-edge yang benar, dan tidak ada teks hardcode.

Setiap perubahan yang menyentuh data pengguna atau jaringan harus menangani kegagalan dengan pesan yang jelas, tidak crash.

## 6. Supabase

- Pemilik akan membuat proyek dan memberi `SUPABASE_URL` dan `SUPABASE_KEY` (publishable) di `local.properties`:
  ```
  SUPABASE_URL=https://xxxx.supabase.co
  SUPABASE_KEY=sb_publishable_xxx
  ```
  Baca keduanya di `app/build.gradle.kts` dan jadikan `BuildConfig` (aktifkan `buildFeatures { buildConfig = true }`). Jika kosong, aplikasi memakai mode offline.
- Akses lewat REST dengan **Retrofit + Gson** (gaya yang dipelajari di kelas). Semua request memakai header `apikey`. Untuk key `sb_publishable_...` **jangan** kirim `Authorization: Bearer <key>`. Setelah login, kirim `Authorization: Bearer <access_token>` dari sesi pengguna.
- Endpoint:
  - Katalog: `GET {URL}/rest/v1/gerakan?select=*&order=id`, `GET {URL}/rest/v1/program?select=*`, `GET {URL}/rest/v1/program_gerakan?select=*&order=urutan`
  - Daftar: `POST {URL}/auth/v1/signup` dengan JSON `{"email","password"}`
  - Masuk: `POST {URL}/auth/v1/token?grant_type=password` dengan JSON `{"email","password"}`; respons memuat `access_token`, `refresh_token`, dan `user.id`
  - Profil: `GET/POST/PATCH {URL}/rest/v1/profiles` (RLS: hanya baris milik sendiri)
- Skema tabel (dibuat oleh pemilik di schema `public`):
  - `gerakan(id, nama, otot, level, set_rep, deskripsi, gambar_key)`; `gambar_key` dipetakan ke drawable lokal (`pushup`, `diamond`, `plank`, `pistol`) supaya foto tetap tampil offline.
  - `program(id, nama, durasi, level, jumlah_gerakan, deskripsi)`
  - `program_gerakan(program_id, gerakan_id, urutan)`
  - `profiles(id uuid = auth.users.id, username, created_at)`
- Catatan Latihan tetap di Room (lokal). Jangan memindahkannya ke Supabase pada tahap ini.
- Setiap respons jaringan dijalankan di coroutine (`lifecycleScope`/`viewModelScope`), dan jangan blok main thread.

## 7. Dokumentasi yang harus dihasilkan

Buat dan terus perbarui `docs/CHANGELOG_P14.md`. Untuk tiap milestone tulis: apa yang berubah, file yang disentuh (daftar path), alasan teknis dan keputusan desain, hal yang belum teruji, dan bagaimana mahasiswa dapat memverifikasinya di emulator. Tulis jujur apa yang sudah di-build dan apa yang belum. Dokumen ini dipakai untuk menulis laporan dan analisa, jadi akurasi lebih penting daripada kerapian.

## 8. Gaya kerja

- Jelaskan rencana singkat sebelum menulis kode besar, lalu kerjakan.
- Komentar kode ditulis dalam bahasa Indonesia, singkat, dan menjelaskan alasan, bukan mengulang kode.
- Nama kelas dan paket mengikuti pola yang ada (folder fitur berhuruf kapital seperti `Gerakan/`, `Progress/`).
- Jika ada yang ambigu atau berisiko merusak fitur yang sudah ada, berhenti dan tanyakan.
