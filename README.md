# Aplikasi Manajemen Car Wash

Aplikasi desktop untuk membantu operasional usaha cuci kendaraan. Aplikasi dibuat dengan Java Swing dan menyimpan data secara lokal dalam berkas CSV.

## Fitur

- Login dengan dua peran: **Manager** dan **Kasir**.
- Pendaftaran pelanggan dengan nama, nomor telepon, dan nomor polisi kendaraan.
- Pengelolaan katalog layanan dan produk, termasuk harga dan stok.
- Transaksi kasir dengan keranjang, validasi stok dan pembayaran, perhitungan kembalian, serta opsi menyimpan struk ke berkas.
- Program loyalitas: setiap 10 layanan cuci berbayar menghasilkan satu layanan cuci gratis. Program tidak aktif pada hari Minggu dan tanggal merah yang terdaftar.
- Koreksi hitungan loyalitas oleh kasir dengan pencatatan alasan dan riwayat koreksi.
- Riwayat transaksi dan dashboard ringkasan penjualan per kasir berdasarkan rentang tanggal.
- Pengelolaan tanggal merah oleh manager.

## Teknologi

- Java 21
- Maven
- Java Swing untuk antarmuka desktop
- CSV untuk penyimpanan data lokal
- NetBeans GUI Builder untuk sebagian form (`.form`)
- Dependensi Maven: `AbsoluteLayout`

## Persyaratan

- JDK 21 atau lebih baru
- Apache Maven
- NetBeans (opsional, disarankan untuk menjalankan proyek dan mengedit form GUI)

## Build dan menjalankan aplikasi

Jalankan perintah dari direktori utama proyek, yaitu direktori yang berisi `pom.xml` dan folder `data`.

### Dengan Maven

```bash
mvn clean package
mvn exec:java
```

Class utama untuk aplikasi adalah `com.kelompok2.ta.car_wash_pbo_c.Car_wash_PBO_C`. Konfigurasi Maven proyek sudah menunjuk ke class tersebut. Jika Maven belum memiliki plugin `exec`, perintah `mvn exec:java` mungkin perlu mengunduh plugin dari repositori Maven.

### Dengan NetBeans

1. Buka folder proyek di NetBeans sebagai proyek Maven.
2. Pastikan NetBeans menggunakan JDK 21.
3. Jalankan proyek (Run Project). Entry point aplikasi adalah `com.kelompok2.ta.car_wash_pbo_c.Car_wash_PBO_C`.

Jalankan aplikasi dari direktori proyek agar folder data relatif `data/` ditemukan dan perubahan tersimpan di lokasi yang diharapkan.

## Akun awal

Jika `data/users.csv` belum ada, aplikasi membuat akun demo Manager (`manager` / `manager123`) dan Kasir (`kasir` / `kasir123`) secara otomatis. Setelah file pengguna ada, aplikasi menggunakan akun yang tercatat di file tersebut. Ganti kredensial demo sebelum penggunaan operasional dan jangan mengandalkan akun contoh untuk lingkungan produksi.

## Alur penggunaan

1. Login sebagai Manager atau Kasir.
2. Kasir mendaftarkan pelanggan baru atau memilih pelanggan yang sudah ada.
3. Kasir memilih layanan/produk, mengatur jumlah, lalu meninjau total belanja dan informasi loyalitas.
4. Kasir memproses pembayaran. Setelah berhasil, transaksi disimpan dan struk dapat disimpan ke `data/struk/`.
5. Manager dapat memeriksa katalog, mengatur tanggal merah, melihat riwayat dan log koreksi, serta membuka dashboard ringkasan.

Hak akses diterapkan sesuai peran: halaman transaksi dan pendaftaran pelanggan ditujukan untuk Kasir, sedangkan pengelolaan tanggal merah, riwayat, dan dashboard ditujukan untuk Manager. Katalog dapat dilihat oleh kedua peran; pengeditan katalog tersedia bagi Kasir.

## Struktur proyek

```text
src/main/java/
  carwash/
    data/       # Repository untuk baca/tulis CSV
    exception/  # Exception domain dan validasi
    logic/      # Layanan aplikasi, aturan bisnis, dan konteks aplikasi
    main/       # Entry point internal dan program tes manual
    model/      # Model data domain
    ui/         # Form dan dialog Java Swing
  com/kelompok2/ta/car_wash_pbo_c/
              # Entry point yang dikonfigurasi untuk Maven
data/           # Data operasional CSV dan struk
pom.xml         # Konfigurasi Maven dan versi Java
```

Form Swing memiliki pasangan berkas `.java` dan `.form`. Untuk form yang dibuat dengan NetBeans GUI Builder, lakukan perubahan tata letak melalui GUI Builder agar kode hasil generasi tetap konsisten.

## Penyimpanan data

Data dibaca dan ditulis di folder `data/`, relatif terhadap direktori kerja saat aplikasi dijalankan. File CSV menggunakan UTF-8, tanpa baris header, dan pemisah koma.

| File | Isi |
| --- | --- |
| `users.csv` | Akun: `id,username,passwordHash,role,nama` |
| `customers.csv` | Pelanggan: `id,nama,telepon,platNomor` |
| `catalog.csv` | Item katalog: `SERVICE` atau `PRODUCT`, ID, nama, harga, dan atribut layanan/stok |
| `holidays.csv` | Satu tanggal per baris dengan format `yyyy-MM-dd` |
| `transactions.csv` | Ringkasan transaksi: ID, tanggal, pelanggan, kasir, total, jumlah reward, uang diterima, dan kembalian |
| `transaction_lines.csv` | Rincian transaksi: ID transaksi, nama item, harga satuan, jumlah, dan penanda reward |
| `loyalty.csv` | ID pelanggan dan hitungan loyalitas |
| `koreksi.csv` | Log koreksi: tanggal, pelanggan, kasir, nilai lama, nilai baru, dan alasan |
| `struk/` | Struk transaksi yang disimpan pengguna |

Sebagian file dibuat atau diisi otomatis saat pertama kali diperlukan. Sebelum mengubah CSV secara manual, tutup aplikasi dan buat salinan cadangan. Jangan gunakan koma di dalam nilai teks karena format penyimpanan saat ini memisahkan kolom menggunakan koma.

## Pengujian

Beberapa pemeriksaan logika disediakan sebagai class Java dengan metode `main` di `src/main/java/carwash/main/` (nama class diawali `Tes`). Pemeriksaan tersebut bukan rangkaian unit test JUnit yang dijalankan otomatis oleh Maven; jalankan class yang dibutuhkan melalui NetBeans dan periksa implementasinya terlebih dahulu karena beberapa tes dapat membaca atau menulis data.

