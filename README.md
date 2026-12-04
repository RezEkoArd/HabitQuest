# HabitQuest

HabitQuest adalah aplikasi Android untuk mencatat kebiasaan harian, melihat konsistensi, dan mengumpulkan XP. Aplikasi berjalan **offline**, tanpa akun atau server. Data disimpan di perangkat dan dapat dipindahkan menggunakan file backup.

Dokumen ini menjelaskan penggunaan fitur yang tersedia pada versi saat ini. Bagian pengembangan project tersedia setelah panduan penggunaan.

## Daftar isi

- [Mulai menggunakan aplikasi](#mulai-menggunakan-aplikasi)
- [Mengenal tiga halaman utama](#mengenal-tiga-halaman-utama)
- [Membuat habit dan memilih hari](#membuat-habit-dan-memilih-hari)
- [Mencatat progres hari ini](#mencatat-progres-hari-ini)
- [Mengoreksi progres](#mengoreksi-progres)
- [Menulis dan menghapus catatan](#menulis-dan-menghapus-catatan)
- [Mengedit habit](#mengedit-habit)
- [Mengatur urutan habit](#mengatur-urutan-habit)
- [Mengarsipkan dan memulihkan habit](#mengarsipkan-dan-memulihkan-habit)
- [Mengatur pengingat dan snooze](#mengatur-pengingat-dan-snooze)
- [Melihat kalender dan riwayat](#melihat-kalender-dan-riwayat)
- [Membaca ringkasan mingguan dan bulanan](#membaca-ringkasan-mingguan-dan-bulanan)
- [Memahami XP, level, streak, dan badge](#memahami-xp-level-streak-dan-badge)
- [Mengganti nama dan melihat profil](#mengganti-nama-dan-melihat-profil)
- [Menghitung hari bebas PMO](#menghitung-hari-bebas-pmo)
- [Membuat backup dan memulihkan data](#membuat-backup-dan-memulihkan-data)
- [Pertanyaan dan kendala umum](#pertanyaan-dan-kendala-umum)
- [Penyimpanan lokal](#penyimpanan-lokal)
- [Membuka dan menjalankan project](#membuka-dan-menjalankan)
- [Verifikasi](#verifikasi)
- [Batasan fitur saat ini](#belum-tersedia)

## Mulai menggunakan aplikasi

1. Pasang dan buka HabitQuest pada perangkat Android 8.0 atau lebih baru.
2. Di halaman sambutan, masukkan **Nama panggilan**, maksimal 30 karakter.
3. Tekan **Mulai perjalanan**.
4. Pilih satu contoh habit, lalu tekan **Atur habit ini**, atau tekan **Buat sendiri dari awal**. Contoh hanya mengisi form; habit baru dibuat setelah kamu menyimpannya.
5. Tekan panah kembali jika ingin melewati langkah itu. Aplikasi membuka **Hari Ini** dengan kebun kosong, 0 XP, dan level 1; tekan **Tanam habit pertama** kapan saja untuk memulai.

Nama tersimpan dan digunakan pada sapaan serta Profil. Saat aplikasi dibuka kembali, kamu tidak perlu mengisi nama lagi. Tidak ada habit atau progres contoh yang dibuat otomatis.

Jika sudah memiliki file backup dari perangkat sebelumnya, pilih **Pulihkan dari backup** di halaman sambutan. Ikuti langkah pada bagian [backup dan pemulihan](#membuat-backup-dan-memulihkan-data).

## Mengenal tiga halaman utama

Gunakan navigasi di bagian bawah aplikasi.

| Halaman | Kegunaan |
| --- | --- |
| **Hari Ini** | Melihat kebun dan habit hari ini, menyelesaikan atau mencatat aktivitas, dan meninjau hari lain di minggu berjalan |
| **Progres** | Melihat konsistensi semua habit per minggu atau bulan, lalu membuka detail tiap habit termasuk arsip |
| **Profil** | Melihat level, XP, badge, dan statistik; membuka **Kelola habit** serta **Pengaturan** untuk nama, tampilan, notifikasi, dan backup |

Deretan tanggal pada **Hari Ini** menunjukkan jumlah habit selesai setiap hari di minggu berjalan. Tekan tanggal yang sudah lewat untuk melihat dan melengkapi habit tanggal itu; tekan tab **Hari Ini** untuk kembali. Untuk tanggal sebelum minggu ini, tekan kartu habit dan gunakan kalender di halaman detailnya.

### Kebun

Setiap habit memiliki satu tanaman yang tumbuh mengikuti jumlah hari selesai sejak habit dibuat. Tanaman tampil redup sampai target hari itu selesai. Hari terlewat tidak membuat tanaman layu atau mundur; tahap hanya bisa turun jika progres yang sudah selesai dikoreksi menjadi belum selesai.

| Tahap | Hari selesai |
| --- | --- |
| Tunas | 0–6 |
| Daun | 7–13 |
| Kuncup | 14–29 |
| Mekar | 30 ke atas |

## Membuat habit dan memilih hari

1. Buka **Hari Ini**.
2. Tekan **Tanam habit pertama** atau **Tambah → Habit baru**. Jika penghitung hari bebas sudah dibuat, tombolnya langsung bernama **Tambah habit**.
3. Isi **Nama habit**, maksimal 60 karakter.
4. Pilih kategori: **Olahraga**, **Belajar**, **Kreativitas**, atau **Personal**.
5. Atur **Target setiap hari** dengan tombol **−** dan **+**, atau tekan angkanya untuk mengetik 1–10.000. Isi **Satuan**, maksimal 20 karakter.
6. Di **Hari pelaksanaan**, pilih minimal satu hari. Tekan **Pilih setiap hari** jika ingin memilih seluruh hari.
7. Jika ingin diingatkan, aktifkan **Pengingat**, lalu pilih jam dan menitnya. Menit bergeser per 5; tekan angkanya untuk mengetik menit yang tepat.
8. Tekan **Tanam habit ini**. Izinkan notifikasi jika diminta Android.

Contoh pengaturan:

| Nama habit | Kategori | Target dan satuan | Hari | Pengingat |
| --- | --- | --- | --- | --- |
| Workout pagi | Olahraga | 30 menit | Senin, Rabu, Jumat | 07:00 |
| Baca buku | Belajar | 15 halaman | Setiap hari | 20:00 |
| Buat konten | Kreativitas | 1 konten | Senin–Jumat | 19:00 |

Memilih kategori pada form pembuatan mengisi satuan awal secara otomatis; satuan yang sudah kamu ketik sendiri tidak diganti. Kategori tidak mengubah jumlah XP.

Habit muncul di **Hari Ini** hanya pada hari pelaksanaannya. Jika hari ini tidak dipilih, habit tetap tersimpan dan dapat ditemukan melalui **Profil → Kelola habit dan arsip** atau daftar habit di **Progres**.

## Mencatat progres hari ini

**Jika target sudah selesai:** tekan tombol centang pada kartu habit. Seluruh sisa target langsung tercatat. Salah tekan? Pilih **Batalkan** pada pesan yang muncul.

**Jika baru sebagian:**

1. Buka **Hari Ini**, lalu cari habit yang dikerjakan.
2. Tekan tombol **+** pada kartu habit. Tombol ini tidak tampil untuk target 1.
3. Atur **jumlah tambahan** aktivitas yang baru selesai dengan tombol **−** dan **+**, atau tekan angkanya untuk mengetik. Tombol seperti **+5** menambah angka itu, **Sisa** mengisi seluruh sisa target, dan **Ulang** kembali ke 1.
4. Tekan **Simpan progres**.
5. Periksa angka progres dan batang pencapaian pada kartu.

Progres hari ini juga bisa dicatat dari **Catat progres** di halaman detail habit.

Contoh: progres membaca sudah **5/15 halaman**. Kamu membaca 4 halaman lagi. Masukkan **4**, sehingga hasilnya menjadi **9/15 halaman**.

Pencatatan dapat dilakukan beberapa kali sehari. Jumlah akhir dibatasi sampai target: memasukkan 10 halaman ketika sudah 9/15 menghasilkan 15/15. Saat target tercapai, kartu ditandai selesai dan mendapat **20 XP**. Menyelesaikan target yang sama berulang kali pada tanggal yang sama tidak menggandakan XP.

Saat berganti tanggal, progres harian berikutnya dimulai dari nol. Catatan hari sebelumnya tetap tersedia pada kalender.

## Mengoreksi progres

Gunakan koreksi jika salah memasukkan jumlah atau ingin melengkapi catatan progres tanggal lampau.

Di **Hari Ini**, tekan kartu habit untuk membuka halaman detailnya. Pilih tanggal pada kalender, lalu tekan **Koreksi**. Habit yang tidak tampil di Hari Ini bisa dibuka dari daftar di **Progres**. Tanggal harus sudah tiba, tidak mendahului pembuatan habit, dan dijadwalkan atau masih memiliki progres tersimpan.

1. Atur **jumlah akhir** yang benar, dari 0 sampai target tanggal tersebut. Panel menunjukkan jumlah sebelumnya dan perubahan XP.
2. Tekan **Simpan koreksi**.
3. Periksa kembali progres serta total XP.

Contoh: progres saat ini **12/15**, tetapi jumlah yang benar **8 halaman**. Masukkan **8**, bukan selisihnya. Ini berbeda dari **Catat progres**, yang menambahkan jumlah baru.

Koreksi menjadi selesai memberi 20 XP pada tanggal tersebut. Koreksi dari selesai menjadi belum selesai mengurangi kembali 20 XP; level dan badge juga dapat berubah mengikuti riwayat terbaru. Target tanggal lama tetap memakai target historisnya.

## Menulis dan menghapus catatan

Di **Hari Ini**, tekan kartu habit, pilih tanggal pada kalender, lalu tekan **Tambah catatan** atau **Edit catatan**. Habit yang tidak tampil di Hari Ini bisa dibuka dari daftar di **Progres**.

1. Tulis detail pada **Catatan aktivitas**, misalnya judul buku, jenis latihan, atau kendala hari itu.
2. Tekan **Simpan catatan**.
3. Buka kembali tombol catatan jika ingin mengubahnya.

Catatan maksimal 2.000 karakter dan tersimpan terpisah untuk setiap habit dan tanggal. Kamu dapat menulis pada hari istirahat atau riwayat habit arsip, mulai tanggal pembuatan habit sampai hari ini. Catatan tanggal terpilih tampil di bawah kalender. Panel catatan tidak tertutup oleh geseran selama ada perubahan yang belum disimpan; tekan **Buang perubahan** untuk membatalkannya.

Untuk menghapus, buka catatannya lalu tekan **Hapus catatan**. Pilih **Batalkan** pada pesan yang muncul untuk mengembalikannya. Menulis atau menghapus catatan tidak mengubah progres, XP, atau streak. Catatan ikut disimpan dalam backup.

## Mengedit habit

Buka editor melalui salah satu akses berikut:

- **Hari Ini → tekan kartu habit → Edit habit** di kanan atas.
- **Progres → tekan nama habit → Edit habit**.
- **Profil → Kelola habit dan arsip**, atau **Hari Ini → Kelola**, lalu tekan habit dan **Edit habit** di kanan atas.

1. Ubah nama, kategori, target, atau hari pelaksanaan.
2. Pastikan minimal satu hari dipilih.
3. Tekan **Simpan perubahan**.

**Nama dan kategori langsung diperbarui. Target dan jadwal baru berlaku mulai besok.** Riwayat tetap memakai versi target dan jadwal yang berlaku pada tanggalnya.

Contoh: target membaca hari ini 15 halaman, lalu kamu menggantinya menjadi 20. Target hari ini tetap 15, sedangkan mulai besok menjadi 20 pada hari yang dijadwalkan.

Satuan tidak dapat diubah setelah habit dibuat, agar total riwayat tetap dapat dijumlahkan. Jam pengingat diubah melalui **Pengingat** di halaman detail habit, bukan melalui editor ini.

## Mengatur urutan habit

1. Buka **Hari Ini → Kelola** atau **Profil → Kelola habit dan arsip**.
2. Pilih tab **Aktif**.
3. Tahan dan geser ikon dua garis di kiri habit ke posisi yang diinginkan, atau tekan panah naik dan turun di kanannya.

Perubahan langsung tersimpan dan dipakai pada daftar **Hari Ini** serta daftar habit di **Progres**. Panah naik dinonaktifkan pada habit aktif pertama, dan panah turun pada habit aktif terakhir. Urutan tetap ada setelah aplikasi ditutup dan ikut dalam backup. Habit baru ditempatkan di akhir urutan.

## Mengarsipkan dan memulihkan habit

### Mengarsipkan

1. Buka halaman detail habit dari **Hari Ini**, **Progres**, atau **Kelola habit**.
2. Tekan **Arsipkan habit** di bagian bawah.
3. Baca konfirmasinya, lalu tekan **Arsipkan**.

Habit langsung berhenti muncul di Hari Ini. Pengingat dan snooze dihentikan. Progres, catatan, dan XP tetap tersimpan; riwayatnya masih bisa dibuka dari daftar di Progres.

### Memulihkan habit

1. Buka **Kelola habit → Arsip**.
2. Tekan **Pulihkan** pada habit.
3. Tekan **Pulihkan** pada konfirmasi.

Jadwal diaktifkan kembali **mulai besok**, sesuai hari pelaksanaannya. Hari selama masa arsip tidak menambah atau memutus streak. Tidak ada penghapusan permanen habit pada versi ini.

## Mengatur pengingat dan snooze

### Mengubah atau mematikan jam pengingat

1. Pada **Hari Ini**, tekan kartu habit, lalu pilih **Pengingat** di bawah kalender. Habit yang tidak tampil di Hari Ini bisa dibuka dari daftar di **Progres**.
2. Pilih jam dan menitnya, atau tekan angkanya untuk mengetik.
3. Tekan **Simpan pengingat**.
4. Untuk mematikan, tekan **Matikan pengingat**.

Pengingat mengikuti **jam lokal perangkat dan hari pelaksanaan**, bukan 24 jam setelah terakhir mencatat aktivitas. Misalnya, mencatat aktivitas hari ini pukul 07:15 tidak menggeser pengingat besok dari jam 07:00 yang sudah diatur.

### Kondisi pengiriman

| Kondisi | Perilaku |
| --- | --- |
| Hari terjadwal dan target belum selesai | Pengingat otomatis dapat dikirim pada jam yang diatur |
| Progres baru sebagian | Notifikasi menampilkan sisa target |
| Target sudah selesai | Pengingat dilewati; notifikasi yang masih tampil dihapus |
| Hari istirahat atau habit diarsipkan | Tidak ada pengingat untuk habit tersebut |
| Notifikasi digeser/dihapus | Pengingat otomatis tidak dikirim ulang pada tanggal yang sama |
| Jam diubah setelah pengingat hari ini terkirim | Tidak menghasilkan pengingat otomatis kedua pada hari itu |
| Izin notifikasi ditolak atau kanal diblokir | Habit dan jam tetap tersimpan, tetapi notifikasi tidak dikirim |

Ketuk isi notifikasi untuk membuka pencatatan progres habit yang bersangkutan. Notifikasi sendiri tidak memberi XP.

### Menunda dengan snooze

1. Saat notifikasi muncul, perluas notifikasinya jika tombol aksi belum terlihat.
2. Tekan **Tunda 10 menit** atau **Tunda 30 menit**.
3. Notifikasi ditutup dan pengingat tambahan dijadwalkan sesuai pilihanmu.

Snooze adalah pengingat tambahan atas permintaanmu. Snooze dibatalkan jika target selesai, habit diarsipkan, jam pengingat diubah/dimatikan, atau izin notifikasi tidak tersedia. Snooze hanya berlaku pada tanggal yang sama; pilihan yang melewati tengah malam tidak dijadwalkan.

Pengingat menggunakan alarm Android biasa. Penghemat baterai dapat membuat notifikasi terlambat, termasuk snooze. Menutup aplikasi biasa tetap memungkinkan alarm berjalan. Setelah **Paksa berhenti**, buka aplikasi lagi untuk memasang ulang jadwal. Jadwal diperiksa kembali saat aplikasi aktif, perangkat restart, APK diperbarui, atau jam/zona waktu berubah.

## Melihat kalender dan riwayat

Tekan kartu habit di **Hari Ini**, atau nama habit di **Progres** untuk membuka habit arsip dan habit yang tidak dijadwalkan hari ini. Halaman detail menampilkan tahap tanaman, **streak berjalan**, **streak terbaik**, persentase bulan yang dibuka, kalender, dan pengaturan habit itu. Streak berjalan menghitung target selesai berturut-turut pada hari terjadwal; hari ini yang belum selesai belum memutusnya.

1. Gunakan panah pada kalender untuk berpindah bulan, dari bulan pembuatan habit sampai bulan berjalan.
2. Tekan tanggal untuk melihat status, jumlah aktivitas, dan catatan tanggal tersebut.
3. Pada tanggal yang memenuhi syarat, gunakan **Koreksi** atau tombol catatan di bawah kalender.

| Status | Arti |
| --- | --- |
| Selesai | Jumlah aktivitas telah mencapai target tanggal itu |
| Sebagian | Sudah ada progres, tetapi belum mencapai target |
| Terlewat | Hari terjadwal sudah berlalu tanpa progres |
| Belum dikerjakan | Hari ini dijadwalkan, tetapi belum ada progres |
| Tidak dijadwalkan | Hari istirahat habit |
| Diarsipkan | Tanggal berada pada masa habit dijeda melalui arsip |
| Belum dimulai / Belum tiba | Sebelum tanggal pembuatan / tanggal mendatang |

Jika ada progres yang sudah tersimpan pada hari habit diarsipkan, progres itu tetap ditampilkan. Total aktivitas bulan itu dalam satuan habit tampil di atas kalender.

## Membaca ringkasan mingguan dan bulanan

1. Buka **Progres**.
2. Pilih **Minggu** atau **Bulan**.
3. Gunakan panah kiri untuk periode sebelumnya dan panah kanan untuk kembali menuju periode sekarang.
4. Baca persentase konsistensi, jumlah target selesai, hari aktif, dan XP periode tersebut. Grafik menunjukkan target selesai per hari, atau per minggu kalender jika memilih **Bulan**.
5. Di **Per habit**, lihat persentase tiap habit dan tekan namanya untuk membuka detail pada periode itu.

Ringkasan mencakup seluruh habit, termasuk riwayat habit arsip. Habit tanpa target pada periode itu tetap bisa dibuka dari daftar **Tanpa jadwal pada periode ini**. Navigasi mundur berhenti di periode pembuatan habit pertama, paling jauh 120 periode. Minggu dimulai Senin.

**Target selesai** dihitung per habit per tanggal. Menyelesaikan 3 habit dalam 1 hari berarti 3 target selesai dan 1 hari aktif. Hari aktif berarti tanggal yang memiliki progres lebih dari nol, walaupun targetnya belum selesai.

Persentase konsistensi adalah jumlah target selesai dibagi jumlah target terjadwal yang sudah tiba. Hari istirahat, tanggal sebelum habit dibuat, dan tanggal mendatang tidak masuk pembagi. Aktivitas yang tersimpan pada hari pengarsipan tetap diperhitungkan.

Periode berjalan dibandingkan dengan jumlah hari yang sama pada periode sebelumnya. Periode yang sudah selesai dibandingkan secara utuh, sehingga panjang bulan dapat berbeda. Selisih ditampilkan dalam **poin persentase**: perubahan dari 40% menjadi 60% ditulis **Naik 20 poin**. Jika salah satu periode tidak memiliki jadwal, aplikasi tidak menampilkan perbandingan.

## Memahami XP, level, streak, dan badge

### XP dan level

- Setiap target habit yang selesai pada satu tanggal mendapat **20 XP**.
- Progres sebagian tidak mendapat XP. Catatan, notifikasi, dan snooze tidak memberi XP.
- Total XP dipertahankan saat habit diarsipkan dan saat aplikasi ditutup.
- Setiap **100 XP** menaikkan 1 level. Mulai dari level 1; saat ini tidak ada batas level yang ditetapkan.
- Melewatkan hari tidak mengurangi XP. Koreksi dari selesai menjadi belum selesai dapat menurunkan XP dan level.

| Level | Total XP untuk mencapai level |
| --- | --- |
| 1 | 0 |
| 2 | 100 |
| 3 | 200 |
| 4 | 300 |
| 5 | 400 |
| 10 | 900 |

Rumus level adalah `total XP / 100`, dibulatkan ke bawah, lalu ditambah 1. Gelarnya **Pemula** (level 1–2), **Perintis** (3–4), **Penumbuh** (5–9), dan **Konsisten** (10 ke atas).

Naik level dan badge baru dirayakan dengan satu halaman penuh. Tekan **Lanjut** untuk menutupnya. Jika kenaikan itu berasal dari salah tekan, **Batalkan** tetap bisa dipilih selama pesannya tampil.

### Streak

Streak menghitung penyelesaian **hari terjadwal berturut-turut pada habit yang sama**. Hari istirahat dan masa arsip dilewati. Melewatkan satu hari terjadwal memutus rangkaian.

Contoh: workout dijadwalkan Senin–Rabu–Jumat. Menyelesaikan ketiganya menghasilkan streak 3 hari terjadwal, meskipun Selasa dan Kamis tidak beraktivitas. Profil menampilkan **streak terbaik** dari riwayat, sehingga tidak otomatis menjadi nol ketika rangkaian terbaru terputus. Streak berjalan tiap habit ada di halaman detailnya.

### Badge dan milestone

Buka **Profil**, lalu tekan badge untuk membaca syarat dan progresnya.

| Badge | Syarat |
| --- | --- |
| Langkah awal | Menyelesaikan satu target harian pertama |
| 7 hari konsisten | Menyelesaikan habit yang sama selama 7 hari terjadwal berturut-turut |
| 30 hari tumbuh | Menyelesaikan habit yang sama pada 30 hari; tidak harus berturut-turut |

Tahap tanaman dan hitungan menuju mekar di halaman detail memakai jumlah hari selesai habit itu. Badge dihitung dari riwayat terkini, sehingga koreksi progres dapat mengubah statusnya.

## Mengganti nama dan melihat profil

1. Buka **Profil**, tekan ikon pengaturan di kanan atas, lalu pilih **Nama panggilan**.
2. Masukkan nama panggilan baru, maksimal 30 karakter.
3. Tekan **Simpan nama**.

Sapaan diperbarui tanpa mengulang onboarding. Habit, progres, catatan, dan XP tetap tersimpan.

### Mode gelap

Di **Pengaturan → Tampilan**, pilih **Ikuti perangkat**, **Terang**, atau **Gelap**. Pilihan ini hanya berlaku di perangkat itu dan tidak ikut dalam backup.

### Isi Profil

Profil menampilkan level, gelar, total XP, XP menuju level berikutnya, badge, hari aktif bulan ini, streak terbaik, dan jumlah habit aktif. **Habit aktif** mengecualikan arsip, tetapi dapat mencakup habit yang tidak dijadwalkan hari ini.

## Menghitung hari bebas PMO

Penghitung ini membantu melihat sudah berapa lama bebas dari PMO, mencatat relapse, dan mengenali pemicunya. Datanya terpisah dari habit serta tidak memengaruhi XP, level, streak, dan badge. Hanya satu penghitung yang dapat dibuat.

### Memulai

1. Di **Hari Ini**, tekan **Tambah → Hitung hari bebas**.
2. Pilih **Mulai dari sekarang**, atau **Sebelum ini** lalu isi tanggal dan jamnya.
3. Atur **Nama di aplikasi**. Hanya nama ini yang tampil di Hari Ini dan Profil.
4. Pilih apakah halaman dikunci dan apakah kartunya tampil di Hari Ini, lalu tekan **Mulai menghitung**.

Buka kembali lewat kartu di **Hari Ini** atau baris bernama sama di **Profil**. Baris di Profil tetap ada walaupun kartunya dimatikan.

### Mencatat relapse

1. Tekan **Catat relapse**, lalu pilih **Baru saja** atau **Waktu lain**.
2. Pilih pemicu dan tulis catatan jika perlu, lalu tekan **Simpan**.
3. Salah catat? Tekan **Salah catat, batalkan**. Catatan lama dapat diubah atau dihapus dari **Riwayat dan pola**.

### Cara menghitung

| Angka | Arti |
| --- | --- |
| Hari bebas | Jumlah 24 jam penuh sejak relapse terakhir atau waktu mulai; di bawah 24 jam ditampilkan dalam jam |
| Rekor terbaik | Jarak terpanjang tanpa relapse, termasuk yang sedang berjalan |
| Total hari bebas | Tanggal yang sudah lewat penuh tanpa relapse, dihitung sejak sehari setelah tanggal mulai |
| Bunga | Setiap 30 total hari bebas menjadi satu bunga mekar |

Hari ini belum masuk total, sehingga relapse hari ini mengulang hitungan tetapi tidak mengurangi total, rekor, dan bunga. Relapse yang dicatat untuk tanggal lampau dapat menguranginya. Kesimpulan pola baru tampil setelah tiga relapse.

### Privasi

Buka ikon pengaturan di halaman penghitung untuk mengganti nama, mengunci halaman, menyembunyikan kartu atau angkanya, mengikutkan data ke backup, dan menghapus semua data penghitung.

- **Kunci** memakai sidik jari, PIN, pola, atau sandi HP. Aplikasi tidak pernah menerima atau menyimpannya. Halaman terkunci lagi setelah ditutup atau aplikasi ditinggalkan, dan isinya kosong di daftar aplikasi terakhir serta tangkapan layar. PIN dan sidik jari diatur di Setelan HP, bukan di aplikasi; tekan **Atur PIN dan sidik jari** di halaman ini atau di form awal untuk membukanya. HP tanpa kunci layar belum dapat memakai pilihan ini.
- **Backup** tidak memuat penghitung kecuali **Ikutkan ke backup** diaktifkan. Tanpa itu, datanya hilang saat ganti HP atau uninstall.

## Membuat backup dan memulihkan data

### Menyimpan backup

1. Buka **Profil → Pengaturan → Buat backup**.
2. Pilih folder tujuan dan nama file melalui pemilih dokumen Android.
3. Simpan file JSON dan tunggu pesan **Backup berhasil disimpan.**
4. Simpan salinan file di tempat yang dapat diakses setelah pindah HP atau instal ulang, misalnya komputer atau penyimpanan eksternal.

Backup berisi nama, habit aktif/arsip, urutan, versi target dan jadwal, progres, XP, catatan harian, serta catatan pengingat yang telah dikirim. File maksimal 10 MB dan berupa teks JSON yang tidak dienkripsi. Snooze yang sedang menunggu dan izin Android tidak ikut dipindahkan. Penghitung hari bebas hanya ikut jika diaktifkan di halaman privasinya.

### Memulihkan backup

1. Di perangkat tujuan, buka **Profil → Pengaturan → Pulihkan backup**. Jika masih di halaman sambutan, pilih **Pulihkan dari backup**.
2. Pilih file backup HabitQuest.
3. Periksa pratinjau nama profil, jumlah habit/arsip, serta catatan progres harian.
4. Jika data di perangkat masih diperlukan, tekan **Backup data sekarang dulu**.
5. Tekan **Ganti dan pulihkan** untuk menerapkan isi file, atau **Batal** untuk mempertahankan data perangkat. Di halaman sambutan tombolnya bernama **Pulihkan** karena belum ada data yang diganti.
6. Tunggu pesan **Backup berhasil dipulihkan** lalu tekan **Mengerti**.
7. Periksa data dan pastikan izin notifikasi perangkat tujuan aktif jika ingin menerima pengingat.

**Restore mengganti seluruh habit, riwayat, dan catatan di perangkat dengan isi file, bukan menggabungkannya.** Penghitung hari bebas di perangkat hanya diganti jika file memuatnya; pratinjau menampilkannya sebagai **Penghitung pribadi**. Buat backup data yang sekarang terlebih dahulu jika masih diperlukan. File tidak valid, terlalu besar, atau versi tidak didukung ditolak sebelum penggantian data.

Backup memakai format versi 2, atau versi 3 jika memuat penghitung hari bebas. File versi 3 tidak dapat dibaca aplikasi yang lebih lama. File versi 1 tetap didukung, tanpa catatan harian dan dengan urutan awal. Setelah restore, jadwal pengingat dipasang kembali sesuai izin perangkat tujuan.

Menghapus data aplikasi atau uninstall menghapus database lokal. Pemulihan setelah itu membutuhkan file backup yang sudah disimpan. Tidak tersedia sinkronisasi cloud atau backup otomatis.

## Pertanyaan dan kendala umum

| Kendala | Yang dapat dilakukan |
| --- | --- |
| Habit tidak muncul di Hari Ini | Periksa hari pelaksanaan dan tab Arsip di Kelola habit. Perubahan jadwal dan pemulihan arsip baru berlaku mulai besok. |
| Target baru belum terlihat hari ini | Perubahan target berlaku besok; target hari ini dan riwayat lama tetap memakai versi sebelumnya. |
| Salah memasukkan angka | Gunakan Koreksi progres dan isi jumlah akhir yang benar. |
| XP atau level turun | Periksa koreksi progres atau backup yang baru dipulihkan. Target yang dikoreksi menjadi belum selesai tidak lagi menyumbang 20 XP. |
| Pengingat tidak muncul | Periksa jam, hari pelaksanaan, status arsip, dan apakah target sudah selesai. Tekan Izinkan pada pemberitahuan di Hari Ini atau pengaturan notifikasi Android; buka kembali aplikasi setelah Paksa berhenti. |
| Pengingat terlambat | Waktu alarm dapat bergeser karena penghemat baterai Android. |
| Snooze menjelang tengah malam tidak muncul | Snooze tidak dijadwalkan jika melewati tanggal target. |
| Tidak bisa mengisi progres tanggal mendatang | Pencatatan/koreksi hanya untuk tanggal yang sudah tiba, mulai tanggal pembuatan habit. |
| Tombol atau rincian belum terlihat | Gulir halaman atau isi dialog; sejumlah pengaturan berada di bagian bawah. |
| Backup ditolak | Pilih file JSON backup HabitQuest versi yang didukung dan berukuran maksimal 10 MB. Data saat ini dipertahankan jika validasi gagal. |
| Data lokal belum dapat dibuka | Tekan Coba lagi pada halaman kesalahan. Hindari menghapus data aplikasi sebelum memiliki backup. |

## Penyimpanan lokal

Database `habitquest.db` menggunakan Room 2.8.5 dan memiliki tabel:

| Tabel | Isi |
| --- | --- |
| `user_profile` | Nama panggilan; keberadaan profil menandakan onboarding sudah selesai |
| `habits` | Nama, kategori, target, satuan, jam pengingat, dan tanggal mulai |
| `daily_progress` | Habit, tanggal, target pada hari tersebut, progres, dan XP yang diberikan |
| `reminder_deliveries` | Habit dan tanggal pengingat yang sudah dikirim, untuk mencegah pengiriman ganda |
| `habit_plans` | Versi target, satuan, dan hari pelaksanaan beserta tanggal mulai berlakunya |
| `habit_notes` | Catatan teks per habit dan tanggal, terpisah dari progres |
| `reminder_snoozes` | Pengingat tunda yang sedang menunggu, dengan tanggal dan waktu pemicu |
| `free_day_counter` | Nama samaran, waktu mulai, dan pilihan privasi penghitung; paling banyak satu baris |
| `relapses` | Waktu, pemicu, dan catatan relapse; tidak terhubung ke tabel habit |

Kunci unik progres adalah **habit + tanggal**. Perubahan progres dan pemberian XP dilakukan dalam satu transaksi. Total XP dihitung dari catatan tersimpan sehingga tidak kembali nol ketika aplikasi ditutup.

Hari baru membaca catatan tanggal baru (atau progres nol jika belum ada), tanpa menghapus riwayat sebelumnya. Kalender dan statistik dihitung dari catatan yang sama. Tanggal sebelum pembuatan habit dan tanggal mendatang tidak masuk pembagi persentase.

Skema versi 1–5 diekspor di `app/schemas/` dan perlu ikut disimpan di Git. Migrasi 1 → 2 menambahkan catatan pengingat; 2 → 3 menambahkan arsip dan versi jadwal; 3 → 4 menambahkan urutan, catatan harian, dan snooze; 4 → 5 menambahkan tabel penghitung hari bebas. Setelah database naik ke versi 5, APK yang lebih lama tidak dapat membukanya. Habit lama tetap berjadwal setiap hari dan berurutan menurut ID sampai pengguna mengaturnya. Nama, habit, progres, dan XP dipertahankan. Proyek ini tidak menggunakan destructive migration.

Data tetap ada setelah aplikasi ditutup atau build baru dipasang sebagai pembaruan. Menghapus data aplikasi atau uninstall akan menghapus database; data dapat dipulihkan jika file backup sudah disimpan sebelumnya. Sinkronisasi belum tersedia. Tidak ada akun, server, atau izin internet di aplikasi. Izin notifikasi diminta saat pengguna menyimpan pengingat pertama; izin boot dipakai untuk memasang jadwal kembali setelah restart; izin biometrik dipakai untuk kunci halaman penghitung.

## Membuka dan menjalankan

1. Android Studio → **Open** → folder `HabitQuest`.
2. Gunakan Gradle JDK **jbr / Embedded JDK**.
3. Tunggu Gradle Sync; pengunduhan dependency build pertama membutuhkan internet.
4. Pilih emulator atau ponsel dengan USB debugging, lalu klik Run.

Stack: AGP 9.3.3, Gradle 9.5.0, Kotlin bawaan AGP, Compose compiler 2.2.10, KSP 2.3.12, Room 2.8.5. SDK compile/target 36; minimum Android 8.0 (API 26).

```powershell
.\build.ps1
.\build.ps1 -Tasks 'testDebugUnitTest','lintDebug'
.\build.ps1 -Tasks 'connectedDebugAndroidTest','-Pandroid.injected.androidTest.leaveApksInstalledAfterRun=true'
```

APK debug: `app/build/outputs/apk/debug/app-debug.apk`. `build.ps1` memakai Java bawaan Android Studio tanpa mengubah environment Windows permanen.

## Verifikasi

- Build APK dan 55 unit test berhasil. Lint selesai dengan 0 error dan 13 warning.
- 30 pengujian Android berhasil di emulator: penyimpanan lokal, migrasi 1 → 2 → 3 → 4 → 5, penghitung hari bebas beserta backup-nya, pengingat/snooze, edit/arsip, koreksi XP, jadwal hari, nama profil, catatan, urutan, serta backup/restore dan penolakan backup tidak valid.
- Uji antarmuka mencakup membuat, mencatat, menyelesaikan, membatalkan, mengedit, dan mengarsipkan habit melalui layar baru, menyimpan catatan, pilihan ringkasan mingguan/bulanan, edit nama, ekspor file backup, pembatalan restore, dan pemulihan beserta catatan. Pemilih dokumen menerima URI file cache pengujian; tidak menyentuh penyimpanan dokumen pengguna.
- Kunci penghitung diuji manual di emulator Android 17 dengan PIN dan sidik jari simulasi: terkunci saat dibuka, terbuka dengan keduanya, menolak jari yang tidak terdaftar, terkunci lagi setelah aplikasi ditinggalkan, dan tangkapan layar kosong. Jalur kode untuk Android 8–10, yang memakai layar kunci bawaan lama, sudah dicoba di emulator yang sama dengan mengaktifkannya sementara, tetapi belum di Android 8–10 atau sensor HP sungguhan.
- Pengujian menggunakan database sementara atau habit sementara yang dibersihkan setelah pengujian; tidak membuat data contoh permanen.
- Screenshot halaman sambutan: [welcome.png](docs/screenshots/welcome.png).
- Screenshot tampilan awal kosong: [today-empty.png](docs/screenshots/today-empty.png).
- Screenshot dengan data contoh di emulator sementara: [Hari Ini](docs/screenshots/today-garden.png), [mode gelap](docs/screenshots/today-dark.png), [Profil](docs/screenshots/profile-level.png), [Progres](docs/screenshots/progress-week.png), [detail habit](docs/screenshots/habit-detail.png), [form habit](docs/screenshots/habit-form.png), dan [penghitung hari bebas](docs/screenshots/free-days.png).
- Uji alur onboarding sebelumnya lulus: mengisi nama, masuk ke Hari Ini kosong, memeriksa Progres/Profil bernilai nol, membuka form habit pertama, dan membuka ulang proses aplikasi tanpa mengulang onboarding.
- Screenshot lama `today.png`, `progress.png`, dan `profile.png` mendokumentasikan prototipe sebelum data contoh dihapus.

## Belum tersedia

- Penghapusan permanen habit; gunakan arsip untuk mempertahankan riwayat.
- Timer saat ada dorongan dan lebih dari satu penghitung hari bebas.
- Sinkronisasi cloud, backup otomatis, jadwal berupa jumlah bebas per minggu, dan perubahan satuan habit lama.
