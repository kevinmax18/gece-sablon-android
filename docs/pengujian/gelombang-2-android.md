# Pengujian Black Box — Gelombang 2 Sesi A (Android)

Cakupan: ukuran sablon (`PrintSize`), formulir pemesanan sederhana, perbaikan layout label-angka, bentuk jamak (`plurals`), Nota PDF, dan layar Owner **Kelola Ukuran Sablon**.

| No | Skenario | Langkah Uji | Hasil yang Diharapkan | Status |
|---|---|---|---|---|
| 1 | Baris label–angka tidak patah per huruf | Buka Form Pesanan, Konfirmasi, Detail Pesanan (Pelanggan & Staf) pada lebar 320–360 dp dalam bahasa Inggris & Indonesia dengan jumlah besar (mis. 999 pcs) | Label boleh membungkus maksimal 2 baris (`weight(1f)`), angka Rupiah tetap 1 baris (`maxLines = 1`, `softWrap = false`) dan tidak patah per huruf | Belum diuji |
| 2 | Bentuk jamak opsi (ID & EN) | Buka Form Pesanan & Detail Produk pada produk dengan 1 warna/bahan dan >1 warna/bahan | Bahasa Inggris: `1 Option` / `1 Color Option` dan `2 Options` / `2 Color Options`. Bahasa Indonesia: `1 Opsi`, `2 Opsi` | Belum diuji |
| 3 | Urutan form pesanan sederhana | Buka Form Pesanan dari Detail Produk | Urutan gulir: ringkasan produk → (pemilih bahan hanya jika >1) → warna → ukuran baju → jumlah → ukuran sablon → desain & catatan → ringkasan biaya | Belum diuji |
| 4 | Bahan tunggal tidak menampilkan pemilih | Pilih produk dengan 1 pilihan bahan lalu buka Form Pesanan | Tidak ada kartu/chip pemilih bahan; nama bahan hanya tampil sebagai info di ringkasan produk | Belum diuji |
| 5 | Baris "Digital Proofing Sample" dihapus | Buka Form Pesanan dan gulir ke kartu Ringkasan Biaya | Tidak ada baris "Digital Proofing Sample / Gratis" / "Proofing Sample Digital / Gratis" | Belum diuji |
| 6 | Chip ukuran pertama tidak terpotong | Buka Form Pesanan pada layar 320 dp | Tepi kiri chip ukuran pertama terlihat utuh dan dapat diketuk | Belum diuji |
| 7 | Validasi wajib & tombol lanjut nonaktif | Buka Form Pesanan sebelum memilih ukuran sablon dan sebelum isi desain/catatan | Tombol **Lanjut ke Konfirmasi** nonaktif sampai semua isian wajib terisi; saat belum lengkap, pesan kesalahan tampil di bagian terkait setelah validasi | Belum diuji |
| 8 | Ukuran sablon tanpa pilihan bawaan | Buka Form Pesanan dan Pesanan Manual Staf | Daftar ukuran sablon dimuat dari `GET /api/print-sizes` sesuai urutan, menampilkan nama & keterangan, dan tidak ada item terpilih di awal | Belum diuji |
| 9 | Ukuran sablon tidak memengaruhi harga | Pilih ukuran sablon berbeda (mis. Kecil vs Sedang vs Besar) pada Form Pesanan dan Pesanan Manual | Harga satuan dan total tetap identik untuk semua ukuran sablon | Belum diuji |
| 10 | Ukuran sablon tampil di konfirmasi, detail, & Nota | Buat pesanan baru lalu buka Konfirmasi, Detail Pelanggan, Detail Staf, dan unduh/bagikan Nota PDF | Nama ukuran sablon tampil di semua layar tersebut dan di PDF Nota (bahasa Indonesia) | Belum diuji |
| 11 | Pesanan lama tanpa ukuran sablon (`null`) | Buka Detail Pesanan (Pelanggan/Staf) dan Nota PDF pesanan lama yang `ukuran_sablon = null` | Tampil `—` tanpa crash | Belum diuji |
| 12 | Kelola Ukuran Sablon khusus OWNER | Masuk sebagai Owner → Akun → Pengelolaan Workshop → Kelola Ukuran Sablon | Dapat tambah, ubah nama/keterangan, aktif/nonaktif, ubah urutan (naik/turun), dan hapus dengan dialog konfirmasi. Admin dan Pelanggan tidak melihat menu/ditolak di navigasi dan repository | Belum diuji |
| 13 | Tolak hapus/nonaktifkan ukuran sablon aktif terakhir | Pada Owner Kelola Ukuran Sablon, coba nonaktifkan/hapus satu-satunya ukuran aktif (respons server `422 LAST_ACTIVE_PRINT_SIZE`) | Tampil pesan terlokalisasi bahwa ukuran sablon aktif terakhir tidak dapat dinonaktifkan atau dihapus | Belum diuji |
| 14 | Tema gelap & lebar 320–360 dp | Uji Form Pesanan, Konfirmasi, Detail, Pesanan Manual, dan Kelola Ukuran Sablon pada tema gelap | Seluruh teks, tombol, radio card, dan garis tepi terbaca jelas tanpa kontras rendah atau terpotong | Belum diuji |

## Gelombang 2 Sesi B (Android)

Cakupan: halaman **Semua Warna**, pratinjau warna baju (Compose Canvas), lokalisasi nama warna berbahasa Inggris (`ColorNameLocalizer`), dan perbaikan bug reaktivasi ukuran sablon nonaktif.

| No | Skenario | Langkah Uji | Hasil yang Diharapkan | Status |
|---|---|---|---|---|
| 15 | Buka halaman Semua Warna dari 3 layar | Tekan tombol **Lihat semua warna** di Detail Produk, Form Pesanan, dan Pesanan Manual Staf | Membuka satu layar bersama `AllColorsScreen` yang hanya menampilkan warna milik produk tersebut | Belum diuji |
| 16 | Pengelompokan & urutan warna terang ke gelap | Buka Semua Warna pada produk dengan banyak warna lintas keluarga | Warna dikelompokkan per `ColorFamily`, ditampilkan berdampingan (2 kolom), dan tiap kelompok urut dari terang ke gelap | Belum diuji |
| 17 | Pencarian & tanda centang warna terpilih | Ketik nama warna di kolom pencarian lalu pilih satu warna | Daftar tersaring sesuai nama (ID atau EN saat mode English), warna terpilih bertanda centang, dan kembali ke layar asal dengan warna baru terpilih | Belum diuji |
| 18 | Pratinjau warna baju di tema terang & gelap | Ganti warna ke hitam dan putih pada Detail Produk & Form Pesanan di tema terang maupun gelap | Siluet kaos Compose berubah warna seketika, garis tepi tetap terlihat jelas di kedua tema, dengan label **Pratinjau warna (perkiraan)** | Belum diuji |
| 19 | Lokalisasi nama warna hanya di mode English | Ubah bahasa ke English lalu buka Detail Produk, Form Pesanan, Semua Warna, Konfirmasi; kemudian buat pesanan & unduh Nota PDF | Nama warna dikenal tampil berbahasa Inggris di UI (kata tak dikenal tetap asli; nama produk/kategori/bahan tidak berubah), sedangkan data tersimpan & Nota PDF tetap nama asli bahasa Indonesia | Belum diuji |
| 20 | Bahasa Indonesia tidak mengubah nama warna | Ubah bahasa kembali ke Indonesia | Seluruh nama warna tampil sesuai nama asli dari server | Belum diuji |
| 21 | Reaktivasi ukuran sablon nonaktif (Butir 8) | Masuk Owner → Kelola Ukuran Sablon → nonaktifkan satu ukuran (selain aktif terakhir) → aktifkan kembali lewat sakelar | Ukuran nonaktif tetap tampil dengan badge **Nonaktif**, body PUT mengirim `aktif: true`, dan setelah refresh ukuran kembali aktif | Belum diuji |
| 22 | Responsivitas 320–360 dp (Sesi B) | Uji Semua Warna dan Pratinjau Warna Baju pada lebar layar 320–360 dp | Kartu swatch 2 kolom, kolom pencarian, tombol **Lihat semua warna**, dan label pratinjau tidak terpotong atau patah per huruf | Belum diuji |
