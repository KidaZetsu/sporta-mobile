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

## M2 — Katalog Supabase dan cadangan lokal

Pemilik proyek melaporkan bahwa M1 sudah berhasil dibangun dan dijalankan di emulator sebelum pengerjaan M2.

### Perubahan dan alur data

1. Gradle membaca URL HTTPS dan publishable key dari `local.properties` bila tersedia. Nilai kosong atau tidak sesuai format menghasilkan konfigurasi offline. Konfigurasi lokal diabaikan Git. Retrofit 2.11.0 dan converter Gson dikelola melalui version catalog.
2. Semua konsumen mengamati satu katalog dalam memori. Pada awal proses, katalog langsung berisi `GerakanData.semua` dan `ProgramData.semua`, sehingga daftar dan pilihan formulir segera tersedia. Saat aktivitas utama, Pusat Latihan, atau formulir mulai tampil, coroutine meminta penyegaran. Repository mengurutkan penyegaran yang berbarengan.
3. Jika URL atau key kosong, repository memakai katalog lokal tanpa mengirim HTTP. Jika keduanya tersedia, Retrofit mengambil tabel `gerakan`, `program`, lalu `program_gerakan` melalui REST dengan header `apikey`. Ketiga hasil dipublikasikan bersama setelah pemetaan berhasil. Drawable dipilih dari `gambar_key`. Relasi dipasangkan lewat ID dan diurutkan oleh server melalui `order=urutan`. Gerakan berulang tetap tersimpan sebagai langkah terpisah.
4. Bila koneksi gagal, server mengembalikan kode HTTP gagal, atau pemetaan data gagal, seluruh katalog kembali ke bawaan aplikasi. Toolbar memberi tahu pengguna sumber data. Membuka kembali aktivitas memicu percobaan baru. Salinan remote hanya tersimpan dalam memori.
5. Tab Gerakan dan Program, daftar dan badge Pusat Latihan, serta dropdown Catatan Latihan memakai hasil yang sama. Detail gerakan menerima data item yang dipilih. Fitur ikuti program tetap berlaku selama sesi layar sebagaimana sebelumnya. Riwayat pengguna tetap tersimpan di Room. Daftar langkah remote sudah tersedia pada model untuk milestone layar detail.

### File yang disentuh

- `app/build.gradle.kts`
- `app/src/main/java/com/example/sporta/BaseActivity.kt`
- `app/src/main/java/com/example/sporta/Gerakan/GerakanFragment.kt`
- `app/src/main/java/com/example/sporta/Latihan/DaftarGerakanFragment.kt`
- `app/src/main/java/com/example/sporta/Latihan/LatihanActivity.kt`
- `app/src/main/java/com/example/sporta/Latihan/ProgramLatihanFragment.kt`
- `app/src/main/java/com/example/sporta/Latihan/ProgramModel.kt`
- `app/src/main/java/com/example/sporta/Program/ProgramFragment.kt`
- `app/src/main/java/com/example/sporta/Progress/RiwayatFormActivity.kt`
- `app/src/main/java/com/example/sporta/data/KatalogApi.kt`
- `app/src/main/java/com/example/sporta/data/KatalogRepository.kt`
- `app/src/main/res/values/strings.xml`
- `gradle/libs.versions.toml`
- `docs/CHANGELOG_P14.md`

### Verifikasi

- Permintaan baca dari komputer dengan publishable key berhasil mendapatkan 12 gerakan, 6 program, dan 35 baris relasi dari Supabase. Jumlah relasi cocok dengan `jumlah_gerakan` untuk semua program. Ini menguji endpoint dan izin baca, sedangkan pengujian di emulator dilakukan terpisah.
- Dua build bersih `gradlew.bat assembleDebug` berhasil membuat APK debug dari salinan sementara kode M2: satu dengan konfigurasi lokal, satu tanpa SUPABASE_URL dan SUPABASE_KEY (hanya sdk.dir, build Gradle offline). Build langsung di folder proyek ditolak lingkungan ini pada pemeriksaan izin direktori. Build inkremental setelah mengosongkan key sempat terkendala pemindahan berkas sementara; build bersih tanpa key berhasil. Aplikasi M2 belum dijalankan di emulator. Peralihan jaringan, respons 503 dan penyimpanan riwayat melalui UI masih perlu diuji.

### Cara membuktikan sumber data di emulator

1. Jalankan varian debug dengan internet aktif. Di Android Studio buka **App Inspection → Network Inspector** dan pilih proses `com.example.sporta`. Dengan inspector merekam, buka Pusat Latihan. Pastikan ada tiga GET ke `/rest/v1/gerakan`, `/rest/v1/program`, dan `/rest/v1/program_gerakan` dengan respons sukses. Cocokkan nama dari response body dengan nama di daftar dan pastikan subtitle menunjukkan **Katalog dari Supabase**. Untuk bukti laporan, ambil tangkapan layar path, status, dan daftar aplikasi tanpa menyertakan header key. Jumlah item saja tidak membedakan kedua sumber.
2. Coba cari dan filter gerakan, lalu buka detailnya. Bandingkan nama pada navigasi bawah, tab Pusat Latihan, dan dropdown formulir catatan. Coba ikuti program, lalu berganti tab dan kembali.
3. Aktifkan mode pesawat dan pastikan Wi-Fi emulator juga mati. Kembali ke Beranda lalu buka Pusat Latihan lagi. Setelah percobaan selesai, subtitle harus menyatakan katalog online tidak tersedia dan data lokal dipakai. Cek 12 gerakan, 6 program, gambar lokal serta detail. Tambah satu catatan uji dan pastikan tersimpan. Nyalakan internet dan buka kembali Pusat Latihan untuk melihat status Supabase kembali.
4. Untuk uji tanpa key, kosongkan sementara hanya nilai `SUPABASE_KEY` di konfigurasi lokal, pertahankan `sdk.dir`, lalu build dan jalankan kembali. Status harus **Katalog lokal** dan Network Inspector tidak mencatat GET katalog. Pulihkan key dan build kembali setelah pengujian.
5. Untuk menguji HTTP gagal tanpa mengubah database server, gunakan aturan respons Network Inspector pada build debug untuk mengembalikan 503 pada endpoint `program_gerakan`. Buka kembali Pusat Latihan dan pastikan seluruh katalog jatuh balik ke lokal meski dua GET pertama sukses. Nonaktifkan aturan setelah pengujian.

## M3 — Akun Supabase dan riwayat per pemilik

Pemilik proyek melaporkan M2 sudah berjalan di emulator sebelum M3 dimulai.

### Perubahan dan keputusan

- Layar Masuk mendukung email dan kata sandi, pendaftaran dengan nama pengguna, serta Tamu. Validasi dan status tersedia dalam bahasa Indonesia. Form dapat digulir saat keyboard terbuka. ViewModel menjaga permintaan yang sedang berjalan saat layar berputar.
- Pendaftaran mengirim nama sebagai metadata melalui Supabase Auth; trigger database yang sudah dikonfigurasi membuat profil. Sapaan memakai nama dari metadata pengguna. Aplikasi tidak menyimpan kata sandi. Tanpa konfigurasi Supabase tombol Tamu tetap tersedia.
- Sesi akun menyimpan ID pengguna, nama, token akses, refresh token, dan waktu kedaluwarsa dalam preferensi privat aplikasi yang dikecualikan dari backup dan transfer perangkat. Setelah masuk, permintaan katalog memakai publishable key serta token akses pengguna. Menjelang kedaluwarsa, token diperbarui sebelum permintaan katalog. Gangguan jaringan tetap memungkinkan penggunaan riwayat lokal. Jika server menolak refresh token sebagai tidak valid, aplikasi meminta login lagi.
- Keluar langsung membersihkan sesi di perangkat. Saat ada token, aplikasi juga mencoba menutup sesi perangkat tersebut di Supabase. Jika offline, pencabutan di server tidak dapat dikonfirmasi. Login simulasi versi lama meminta pengguna memilih mode Tamu atau masuk dengan akun asli sekali setelah pembaruan.
- Room versi 2 menambahkan kolom pemilik. Migrasi 1 → 2 menetapkan semua catatan lama sebagai milik Tamu dan mempertahankan ID, tanggal, set, repetisi, serta catatan. Akun memakai UUID dari Supabase. Daftar dan ringkasan dibatasi per pemilik; baca detail, ubah, dan hapus menggunakan ID catatan sekaligus pemilik. Catatan akun disimpan di perangkat ini. Akun yang sama bisa membukanya lagi setelah logout dan login pada instalasi tersebut.

### File yang disentuh

- `app/src/main/java/com/example/sporta/BaseActivity.kt`
- `app/src/main/java/com/example/sporta/Home/HomeFragment.kt`
- `app/src/main/java/com/example/sporta/Latihan/LatihanActivity.kt`
- `app/src/main/java/com/example/sporta/LoginActivity.kt`
- `app/src/main/java/com/example/sporta/Progress/ProgressFragment.kt`
- `app/src/main/java/com/example/sporta/Progress/RiwayatFormActivity.kt`
- `app/src/main/java/com/example/sporta/SplashScreenActivity.kt`
- `app/src/main/java/com/example/sporta/data/AppDatabase.kt`
- `app/src/main/java/com/example/sporta/data/AuthApi.kt`
- `app/src/main/java/com/example/sporta/data/KatalogApi.kt`
- `app/src/main/java/com/example/sporta/data/KatalogRepository.kt`
- `app/src/main/java/com/example/sporta/data/Sesi.kt`
- `app/src/main/java/com/example/sporta/data/dao/RiwayatDao.kt`
- `app/src/main/java/com/example/sporta/data/entity/RiwayatEntity.kt`
- `app/src/main/res/layout/activity_login.xml`
- `app/src/main/res/layout/fragment_home.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/res/xml/backup_rules.xml`
- `app/src/main/res/xml/data_extraction_rules.xml`
- `docs/CHANGELOG_P14.md`

### Verifikasi

- Skrip uji SQLite menjalankan pernyataan migrasi serta kueri DAO dari kode M3 pada database sementara. Seluruh nilai baris lama identik setelah migrasi dan pemiliknya Tamu. Pengujian Tamu, akun A, dan akun B berhasil untuk daftar, baca per ID, ubah dan hapus, termasuk percobaan lintas pemilik yang memengaruhi nol baris.
- Build bersih `gradlew.bat assembleDebug` dengan konfigurasi Supabase lokal berhasil membuat APK debug di salinan sementara proyek, memakai cache dependensi Gradle offline. Build M3 tanpa konfigurasi Supabase belum diuji terpisah.
- Pendaftaran, login, refresh, logout server dan tampilan M3 belum diuji lewat emulator pada proyek Supabase pengguna.

### Pemeriksaan di emulator

1. Dengan satu catatan uji di instalasi M2, pasang M3 sebagai pembaruan lewat Run di Android Studio pada emulator yang sama. Pertahankan data aplikasi dan signing key debug. Pilih Tamu lalu periksa nama, jumlah set, repetisi dan tanggal catatan lama.
2. Keluar, daftar akun uji A dengan email, nama dan kata sandi. Periksa sapaan nama dan riwayat awal kosong. Tambah satu catatan khas A. Tutup dan buka kembali aplikasi; pastikan sesi dan catatan A tetap tersedia.
3. Keluar lalu masuk sebagai akun B atau Tamu. Periksa catatan A tidak muncul. Ubah catatan uji milik B atau Tamu. Masuk kembali sebagai A; pastikan riwayat A utuh. Pada mode Tamu, cek lagi catatan dari versi M2.
4. Coba alamat email salah format, kata sandi kosong, kredensial salah, dan jaringan terputus. Pastikan pesan dapat dipahami, tombol dapat digunakan kembali, serta pilihan Tamu berfungsi offline. Pada akun yang sudah masuk, periksa katalog online dan fallback lokal.
5. Untuk memeriksa pembaruan sesi, buka kembali aplikasi setelah masa berlaku token akses. Pastikan katalog kembali online dan pemilik riwayat tetap sama. Gunakan email uji dan sembunyikan kata sandi/token pada bukti laporan.

## M4 — Navigasi dan layar latihan

Pemilik proyek sudah menguji login serta pemisahan riwayat akun dan Tamu pada M3 di emulator.

### Perubahan dan keputusan

- Lima tujuan navigasi bawah: Beranda, Gerakan, Program, Progress, Profil. Daftar Gerakan dan Program memakai RecyclerView. Layar Pusat Latihan lama, daftar duplikat dan adapter pendukungnya dilepas; tips dan akses tutorial tersedia di Beranda.
- Beranda menyapa pengguna aktif, membaca tanggal latihan dari Room, menampilkan fokus otot dari katalog, rekomendasi gerakan dan tips harian. Tombol utama membuka daftar gerakan atau program yang diikuti. Jika beberapa program diikuti, Beranda menampilkan yang pertama menurut urutan katalog.
- Gerakan menggabungkan pencarian nama/otot, pilihan level, dan filter otot. Hasil kosong menyediakan reset. Detail dibuka sebagai Activity sehingga kembali dari detail membawa pengguna ke daftar. Tombol Catat latihan ini mengisi nama di formulir. Setelah simpan, aplikasi menampilkan ringkasan dan catatan di Progress.
- Detail Program memakai ID program dan menampilkan urutan langkah Supabase, termasuk pengulangan. Data bawaan memuat salinan 35 langkah awal untuk enam program, diperiksa terhadap isi server menurut program_id dan urutan. Dalam mode lokal aplikasi memakai salinan awal ini. Setiap langkah dapat dibuka untuk melihat detail gerakan.
- Pilihan ikuti/berhenti disimpan dalam preferensi perangkat berdasarkan ID pemilik sesi dan ID program. Catatan latihan tetap memakai Room versi 2. Streak memakai tanggal kalender perangkat, menghitung satu hari sekali dan tetap aktif jika latihan terakhir kemarin. Jeda sehari penuh sebelum kemarin memutus rangkaian.
- Profil memuat nama, status akun atau tamu, dan aksi sesi. Tamu bisa membuka Masuk/Daftar dan melihat keterangan tentang penyimpanan lokal. Splash memakai charcoal dan aksen oranye. Judul dan instruksi formulir masuk/daftar mengikuti mode.

### Verifikasi

- Seluruh 35 langkah cadangan dibandingkan satu per satu dengan hasil REST Supabase. Keenam urutan cocok.
- Build bersih assembleDebug berhasil menghasilkan APK dari salinan sementara sumber M4. Gradle testDebugUnitTest terkendala izin mengganti nama berkas laporan. Ketiga tes dijalankan langsung melalui JUnitCore menggunakan hasil kompilasi yang sama dan semuanya lulus (dua tes M4 dan satu tes bawaan).
- ADB tidak mendeteksi emulator aktif. Tampilan aktual, interaksi, rotasi dan seluruh alur pengguna M4 belum diverifikasi pada perangkat.

### Pemeriksaan di emulator

1. Masuk sebagai Tamu. Dari Beranda ketuk Dada. Pastikan filter otot aktif, lalu kombinasikan dengan level dan kata kunci. Coba pencarian tanpa hasil dan gunakan Reset filter.
2. Buka detail lalu kembali; cek pencarian dan posisi daftar. Buka lagi, tekan Catat latihan ini, periksa nama, isi set dan repetisi, lalu simpan. Progress harus membuka catatan milik sesi tersebut. Dua sesi hari ini hanya menambah satu hari streak.
3. Periksa program Perut Baja online. Urutannya Plank, Side Plank, Plank Angkat Kaki, Plank. Ikuti program, kembali ke Beranda, buka lewat tombol Lanjutkan dan restart aplikasi. Aktifkan mode pesawat dengan Wi-Fi mati, buka ulang aplikasi; urutan awal dan foto lokal tetap tersedia.
4. Buka Profil sebagai Tamu, lalu masuk dengan akun uji. Pastikan program yang diikuti dan riwayat Tamu terpisah dari akun. Ikuti dan berhenti dari program melalui detail. Cek pula tambah/ubah/hapus catatan dan logout dari Profil.
5. Periksa kelima label navigasi, daftar program panjang, keyboard saat memfilter dan saat mendaftar, serta ukuran teks di layar kecil sebelum mengambil screenshot laporan.

### File yang disentuh

- `app/src/main/AndroidManifest.xml`
- `app/src/main/java/com/example/sporta/BaseActivity.kt`
- `app/src/main/java/com/example/sporta/DetailActivity.kt`
- `app/src/main/java/com/example/sporta/Gerakan/GerakanAdapter.kt`
- `app/src/main/java/com/example/sporta/Gerakan/GerakanFragment.kt`
- `app/src/main/java/com/example/sporta/Home/HomeFragment.kt`
- `app/src/main/java/com/example/sporta/Latihan/DaftarGerakanFragment.kt`
- `app/src/main/java/com/example/sporta/Latihan/LatihanActivity.kt`
- `app/src/main/java/com/example/sporta/Latihan/LatihanTabsAdapter.kt`
- `app/src/main/java/com/example/sporta/Latihan/ProgramAdapter.kt`
- `app/src/main/java/com/example/sporta/Latihan/ProgramLatihanFragment.kt`
- `app/src/main/java/com/example/sporta/Latihan/ProgramModel.kt`
- `app/src/main/java/com/example/sporta/Latihan/TipsFragment.kt`
- `app/src/main/java/com/example/sporta/LoginActivity.kt`
- `app/src/main/java/com/example/sporta/Profil/ProfilFragment.kt`
- `app/src/main/java/com/example/sporta/Program/DetailProgramActivity.kt`
- `app/src/main/java/com/example/sporta/Program/ProgramFragment.kt`
- `app/src/main/java/com/example/sporta/Progress/ProgressFragment.kt`
- `app/src/main/java/com/example/sporta/Progress/RiwayatFormActivity.kt`
- `app/src/main/java/com/example/sporta/Progress/Streak.kt`
- `app/src/main/java/com/example/sporta/data/KatalogRepository.kt`
- `app/src/main/java/com/example/sporta/data/ProgramDiikuti.kt`
- `app/src/main/res/drawable/bg_hero_sporta.xml`
- `app/src/main/res/drawable/ic_profil.xml`
- `app/src/main/res/layout/activity_base.xml`
- `app/src/main/res/layout/activity_detail.xml`
- `app/src/main/res/layout/activity_detail_program.xml`
- `app/src/main/res/layout/activity_latihan.xml`
- `app/src/main/res/layout/activity_login.xml`
- `app/src/main/res/layout/activity_splash_screen.xml`
- `app/src/main/res/layout/fragment_daftar_gerakan.xml`
- `app/src/main/res/layout/fragment_gerakan.xml`
- `app/src/main/res/layout/fragment_home.xml`
- `app/src/main/res/layout/fragment_profil.xml`
- `app/src/main/res/layout/fragment_program.xml`
- `app/src/main/res/layout/fragment_program_latihan.xml`
- `app/src/main/res/layout/fragment_tips.xml`
- `app/src/main/res/layout/item_gerakan.xml`
- `app/src/main/res/layout/item_langkah.xml`
- `app/src/main/res/layout/item_tip.xml`
- `app/src/main/res/menu/bottom_nav_menu.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/test/java/com/example/sporta/LatihanM4Test.kt`
- `docs/CHANGELOG_P14.md`

## M5 — Poles interaksi dan aksesibilitas

### Apa yang berubah

- Pergantian tujuan navigasi memakai transisi alpha 140 ms. Transisi dilewati saat animasi sistem dimatikan. Setiap Activity menerapkan inset bilah sistem, cutout dan keyboard sekali pada akar layout sambil mempertahankan padding desain. Navigasi bawah memberi ruang bagi keyboard saat mencari gerakan.
- Filter level dapat digeser mendatar. Header Gerakan dapat bergulir sehingga hasil pencarian mendapat lebih banyak ruang. Jumlah kolom kartu menyesuaikan lebar layar dan ukuran font. Deskripsi serta langkah detail program dapat digulir di antara tombol kembali dan ikuti.
- Label tingkat pemula dan menengah memakai warna teks yang lebih gelap. Rasio kontras terhadap putih masing-masing 6,92:1 dan 6,72:1. Pada halaman tutorial oranye, teks charcoal memberi rasio 6,46:1. Nilai dihitung dari luminansi relatif warna resource.
- Tombol hapus riwayat berukuran 48 × 48 dp dengan deskripsi yang menyebut nama gerakan. Target chip, tombol utama dan baris langkah latihan mendapat batas minimum. Tutorial dapat digulir dan menyediakan tombol Kembali, Lanjut dan Selesai beserta posisi halaman.
- Label formulir, tutorial, dialog, notifikasi, deskripsi aksesibilitas dan format ringkasan dipusatkan di strings.xml. Isi katalog tetap berasal dari Supabase atau data bawaan. Struktur Room, pemilik catatan dan ID program tidak berubah.

### Verifikasi

- Build debug bersih berhasil. Tiga tes JUnit lulus, termasuk perhitungan streak dan urutan program offline. Pemeriksaan atribut teks UI pada XML tidak menemukan teks literal.
- Pada emulator Android, build uji terpisah tanpa kunci Supabase berhasil menjalankan mode Tamu, tutorial 3 halaman, pencarian Plank, formulir 3 set × 8 repetisi, ringkasan 24 repetisi, batal hapus, ikuti program, dan Profil. Target hapus terukur 126 × 126 px pada 420 dpi (48 × 48 dp) dengan label “Hapus catatan Plank”. Pada lebar 320 dp dengan font 130%, keyboard muncul saat mencari Squat, hasil pencarian tepat 3 gerakan, dan tombol pada detail program dapat digunakan. Paket sementara dihapus dan pengaturan emulator dipulihkan. TalkBack, orientasi mendatar, dan alur login Supabase belum diuji ulang pada M5.

### Pemeriksaan manual

1. Bandingkan tab Gerakan saat keyboard terbuka dan tertutup, gunakan pencarian dan reset filter. Ulangi dengan ukuran teks besar.
2. Dari detail gerakan, catat satu sesi uji lalu periksa ringkasan. Dengan TalkBack, fokuskan tombol hapus dan pastikan nama gerakan disebut. Gunakan Batal untuk mempertahankan data.
3. Buka Panduan aplikasi dan baca ketiga halaman dengan tombol maupun geser. Lihat label Menengah di atas kartu putih dan teks pada halaman tutorial oranye.
4. Buka program dengan urutan panjang dalam posisi mendatar. Pastikan deskripsi dan langkah dapat digulir serta tombol ikuti dapat dijangkau. Aktifkan opsi sistem untuk mengurangi animasi dan cek perpindahan tab.

### File yang disentuh

- `app/src/main/java/com/example/sporta/BaseActivity.kt`
- `app/src/main/java/com/example/sporta/DetailActivity.kt`
- `app/src/main/java/com/example/sporta/Home/HomeFragment.kt`
- `app/src/main/java/com/example/sporta/Home/tutorial/TutorialHomeActivity.kt`
- `app/src/main/java/com/example/sporta/Latihan/DaftarGerakanFragment.kt`
- `app/src/main/java/com/example/sporta/Latihan/GerakanGridAdapter.kt`
- `app/src/main/java/com/example/sporta/Latihan/ProgramAdapter.kt`
- `app/src/main/java/com/example/sporta/LoginActivity.kt`
- `app/src/main/java/com/example/sporta/Program/DetailProgramActivity.kt`
- `app/src/main/java/com/example/sporta/Progress/ProgressFragment.kt`
- `app/src/main/java/com/example/sporta/Progress/RiwayatAdapter.kt`
- `app/src/main/java/com/example/sporta/Progress/RiwayatFormActivity.kt`
- `app/src/main/java/com/example/sporta/SplashScreenActivity.kt`
- `app/src/main/java/com/example/sporta/WebViewActivity.kt`
- `app/src/main/java/com/example/sporta/ui/Insets.kt`
- `app/src/main/res/animator/tab_keluar.xml`
- `app/src/main/res/animator/tab_masuk.xml`
- `app/src/main/res/layout/activity_detail_program.xml`
- `app/src/main/res/layout/activity_riwayat_form.xml`
- `app/src/main/res/layout/activity_tutorial_home.xml`
- `app/src/main/res/layout/fragment_daftar_gerakan.xml`
- `app/src/main/res/layout/fragment_tutorial1.xml`
- `app/src/main/res/layout/fragment_tutorial2.xml`
- `app/src/main/res/layout/fragment_tutorial3.xml`
- `app/src/main/res/layout/item_gerakan_grid.xml`
- `app/src/main/res/layout/item_langkah.xml`
- `app/src/main/res/layout/item_program.xml`
- `app/src/main/res/layout/item_riwayat.xml`
- `app/src/main/res/menu/home_toolbar_menu.xml`
- `app/src/main/res/values/colors.xml`
- `app/src/main/res/values/dimens.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/res/values/styles.xml`
- `docs/CHANGELOG_P14.md`
