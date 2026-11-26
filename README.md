# Luna Beauty Salon - Thread dan Database pada Java

Latihan **5C - Java Coding Practice - Thread and Database - 2026** (Pemrograman Berorientasi Objek).
Aplikasi desktop (Java Swing) untuk mengelola **daftar perawatan salon** (nama, kategori, durasi, harga)
dengan database MySQL, dan semua proses database berjalan di thread terpisah.

- NIM  : F1D02410005
- Nama : Elsa Ayu Ramadani

## Fitur

| Fitur | Keterangan |
|---|---|
| CRUD | Tambah, tampil, ubah, hapus perawatan lewat `TreatmentDAO` |
| Cari | Cari berdasarkan nama atau kategori |
| Transaction 1 | Tombol **Isi Contoh Data**: 9 data masuk dalam satu transaksi (gagal satu = batal semua / rollback) |
| Transaction 2 | **Ubah harga satu kategori** (naik/turun persen) dalam satu transaksi |
| Thread + GUI | Klik tombol -> semua tombol di-disable -> label "Saving..." -> selesai -> tombol aktif lagi |

## Struktur

```
PBO_Thread_DB/
├── .vscode/settings.json    <- supaya VS Code otomatis membaca jar di lib/
├── lib/                     <- taruh mysql-connector-j-x.x.x.jar di sini
├── screenshots/
├── src/
│   ├── Main.java                titik masuk aplikasi
│   ├── DaoConsoleTest.java      tes DAO lewat console tanpa GUI
│   ├── model/Treatment.java     model data (1 baris tabel)
│   ├── dao/DBConnection.java    koneksi ke MySQL
│   ├── dao/TreatmentDAO.java    semua SQL: CRUD + transaction
│   ├── util/AsyncRunner.java    pola: DB di thread -> invokeLater -> UI
│   ├── gui/SalonGUI.java        jendela utama
│   └── gui/RoundedButton.java   tombol bergaya (hanya tampilan)
├── database.sql             <- script database + tabel
└── README.md
```

## Cara menjalankan

1. Pasang **JDK 17+**, jalankan **XAMPP** (Apache dan MySQL).
2. Buka phpMyAdmin -> tab SQL -> jalankan isi `database.sql`.
3. Download **MySQL Connector/J** (Platform Independent), ambil file `.jar`, copy ke folder `lib/`.
4. VS Code: panel **JAVA PROJECTS -> Referenced Libraries -> tombol +** -> pilih jar di `lib/`.
5. Kalau user/password MySQL berbeda dari default XAMPP (`root`, kosong), ubah di `src/DBConnection.java`.
6. (Opsional) jalankan `src/DaoConsoleTest.java` dulu untuk memastikan koneksi dan CRUD berhasil.
7. Jalankan `src/Main.java`.

Lewat terminal (Windows, ganti versi jar sesuai file kamu):

```
javac -cp "lib/*" -d out src/Main.java src/DaoConsoleTest.java src/*/*.java
java -cp "out;lib/*" Main
```

(Di Linux/Mac pemisah classpath memakai `:` bukan `;`.)

## Penjelasan pola thread

Swing hanya boleh disentuh oleh **EDT** (thread GUI). Kalau query database dijalankan di EDT,
jendela akan membeku. Karena itu:

1. **Event handler tombol** (di EDT): `setBusy(true, "Saving...")` -> tombol di-disable dan label berubah.
2. `AsyncRunner.run(...)` mengirim pekerjaan database ke **satu thread background**
   (`ExecutorService` single thread bernama `db-worker`).
3. Setelah database selesai, hasilnya dikembalikan lewat **`SwingUtilities.invokeLater`**
   untuk memperbarui tabel dan label, lalu tombol diaktifkan kembali.

Error dari database juga dikembalikan lewat `invokeLater` dan ditampilkan sebagai dialog.

## Catatan penting

- Di `src/gui/SalonGUI.java` ada konstanta `DEMO_DELAY_MS = 800`: **jeda buatan** 0,8 detik di dalam thread
  background supaya tulisan "Saving..." sempat terlihat saat demo dan screenshot (query ke database
  lokal terlalu cepat). Ini bukan waktu query sebenarnya. Set ke `0` untuk menonaktifkannya.
- Semua query memakai `PreparedStatement` dan koneksi ditutup otomatis dengan try-with-resources.

## Screenshot

**Tampilan awal**
![Tampilan awal](screenshots/1-tampilan-awal.png)

**Saat menyimpan ("Saving...", tombol disabled)**
![Saving](screenshots/2-saving.png)

**Setelah berhasil**
![Berhasil](screenshots/3-berhasil.png)

**Ubah dan hapus data**
![Ubah dan hapus](screenshots/4-ubah-hapus.png)

**Ubah harga satu kategori (transaction)**
![Ubah harga](screenshots/5-ubah-harga.png)
