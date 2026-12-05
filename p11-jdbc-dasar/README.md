# P11: Akses Database dengan JDBC

Nama: Muhammad Randy Firmansyah
NPM: 2410010268

## Jawaban Eksperimen Praktikum 6

### 1. MySQL dihentikan
Pesan: `Koneksi gagal: Communications link failure`

Aplikasi tidak dapat terhubung karena server MySQL tidak aktif. SQLException ditangkap oleh blok catch, sehingga program hanya menampilkan pesan dan tetap berakhir BUILD SUCCESS.

### 2. config.properties diganti nama
Exception: `java.lang.IllegalStateException: File config.properties tidak ditemukan.`

Exception dilempar dari method `bacaKonfigurasi()` di class `KoneksiDatabase`, yang dipanggil oleh `buka()` dari `UjiKoneksi.main()`. Blok catch hanya menangani SQLException, sehingga program berhenti.

### 3. Kode PBO-101 diubah menjadi PBO-001
Pesan: `SQLIntegrityConstraintViolationException: Duplicate entry 'PBO-001' for key 'buku.kode'`

INSERT ditolak karena kode PBO-001 sudah dipakai buku lain. Constraint yang bekerja adalah UNIQUE pada kolom kode.

### 4. Baris ps.setString dihapus pada method cariJudul
Pesan: `java.sql.SQLException: No value specified for parameter 1`

Parameter tanda tanya belum diberi nilai, sehingga query gagal dijalankan. Karena program berhenti sebelum method hapus, buku PBO-101 tertinggal di database.

## Latihan: Mengapa anggota 2410010001 tidak bisa dihapus?
Anggota tersebut masih dirujuk oleh data di tabel peminjaman melalui foreign key `fk_peminjaman_anggota`. MySQL menolak penghapusan agar data peminjaman tidak kehilangan anggotanya.

## Output CrudAnggotaKonsol
![![c:\Users\MyBook Hype AMD\Documents\pbo2-2410010268\p11-jdbc-dasar\Screenshot 2026-12-05 210217.png](<Screenshot 2026-12-05 210217-1.png>)]

## Deklarasi Penggunaan AI
Saya menggunakan Claude (AI) untuk membantu saat salah langkah praktikum, memperbaiki error, kode CrudAnggotaKonsol.
