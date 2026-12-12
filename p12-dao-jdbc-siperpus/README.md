# P12 - Integrasi GUI dan Database dengan DAO

**Nama** : Muhammad Randy Firmansyah
**NPM** : 2410010268
**Proyek** : p12-dao-jdbc-siperpus

Aplikasi SiPerpus (data buku) yang sebelumnya menyimpan data di memori (Pertemuan 10) kini menyimpan data di MySQL (database `pbo2_perpustakaan`) melalui `BukuDaoJdbc`. Lapisan view dan controller tidak diubah secara logika, hanya implementasi DAO yang diganti.

## Jawaban Eksperimen Praktikum 6

### Eksperimen 1: Tambah buku, tutup aplikasi, lalu jalankan lagi

**Hasil:** Saya menambahkan satu buku (MTK-003). Setelah aplikasi ditutup dan dijalankan lagi, buku tersebut masih tampil di tabel (total 9 buku).

**Penjelasan:** Pada Pertemuan 10, data disimpan di `List` dalam memori melalui `BukuDaoMemori`, sehingga hilang saat aplikasi ditutup dan kembali ke data contoh. Pada Pertemuan 12, `BukuDaoJdbc.tambah()` menjalankan `INSERT` ke tabel `buku` di MySQL. Data tersimpan di database, sehingga tidak bergantung pada aplikasi yang sedang berjalan.

### Eksperimen 2: Hapus buku PBO-001

**Hasil:** Penghapusan ditolak. Muncul dialog "Tidak Dapat Diproses" berisi pesan "Buku tidak dapat dihapus karena sudah memiliki riwayat peminjaman", disertai detail `Cannot delete or update a parent row: a foreign key constraint fails` dengan constraint `fk_peminjaman_buku`. Buku PBO-001 tetap ada di tabel.

**Penjelasan:** Tabel `peminjaman` memiliki foreign key `buku_id` yang merujuk ke `buku.id`, dan PBO-001 sudah dipakai pada data peminjaman. Karena itu MySQL menolak `DELETE` dan JDBC melempar `SQLIntegrityConstraintViolationException`. Exception ini ditangkap di `BukuDaoJdbc.hapus()` lalu dibungkus menjadi `DataAksesException` dengan pesan ramah. Pesan utama berasal dari DAO, sedangkan bagian "Detail" berasal dari MySQL dan ditambahkan oleh method `jalankan()` di `BukuController` melalui `e.getCause().getMessage()`.

### Eksperimen 3: Stop MySQL di Laragon, lalu klik Cari

**Hasil:** Muncul dialog "Tidak Dapat Diproses" berisi "Data buku gagal dibaca" dengan detail "Communications link failure". Aplikasi tidak berhenti dan tetap bisa dipakai. Setelah MySQL dinyalakan lagi, tabel kembali tampil.

**Penjelasan:** Koneksi ke MySQL gagal sehingga JDBC melempar `SQLException`. Exception itu dibungkus oleh `BukuDaoJdbc.query()` menjadi `DataAksesException` dengan pesan "Data buku gagal dibaca." Controller menangkapnya di `jalankan()` dan meminta view menampilkannya sebagai dialog, sehingga pengguna melihat pesan yang bisa dipahami, bukan aplikasi berhenti atau stack trace.

### Eksperimen 4: UPDATE lewat HeidiSQL, lalu klik Cari

**Hasil:** Setelah menjalankan `UPDATE buku SET judul = 'Pro Git Edisi 2' WHERE kode = 'GIT-001'` di HeidiSQL lalu mengklik Cari, judul GIT-001 di aplikasi langsung berubah menjadi "Pro Git Edisi 2" tanpa aplikasi dijalankan ulang. Data kemudian saya kembalikan menjadi "Pro Git".

**Penjelasan:** Aplikasi tidak menyimpan salinan data sendiri. Setiap klik Cari memanggil `muatData()`, yang memanggil `dao.semua()` atau `dao.cari()`. `BukuDaoJdbc` membuka koneksi dan menjalankan `SELECT` ke MySQL, sehingga perubahan yang dibuat dari luar aplikasi ikut terbaca karena sumber datanya selalu database.

### Eksperimen 5: Ganti kembali ke BukuDaoMemori.denganContoh(), MySQL dimatikan

**Hasil:** Aplikasi tetap berjalan walaupun MySQL mati dan menampilkan 5 buku contoh (GIT-001, HCI-001, PBO-001, PBO-002, RPL-001). Setelah itu kode saya kembalikan ke `new BukuDaoJdbc()` dan MySQL saya nyalakan lagi, sehingga tabel kembali menampilkan 9 buku dari database.

**Penjelasan:** `BukuController` dan view hanya mengenal interface `BukuDao`, bukan implementasinya. Variabel `dao` bertipe `BukuDao`, jadi `BukuDaoMemori` maupun `BukuDaoJdbc` dapat dipasang tanpa mengubah controller dan view. `BukuDaoMemori` tidak memakai database, sehingga tidak terpengaruh MySQL yang mati. Satu-satunya tempat yang menentukan implementasi adalah baris pembuatan DAO di `AplikasiBuku`.

## Deklarasi Penggunaan AI

**Alat yang dipakai:** Claude (Anthropic)

**Keperluan:**
- Membantu Memahami isi modul dan langkah pengerjaan Tugas 12.
- Menelusuri error build (dependency FlatLaf yang belum ada di `pom.xml`).
- Memeriksa `BukuDaoJdbc`, `AplikasiBuku`, dan `BukuController` terhadap kode di modul, termasuk menemukan bagian yang belum diubah (DAO masih memori dan controller belum memakai `jalankan()`).
