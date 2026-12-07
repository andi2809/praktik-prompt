# KerjainAja

Marketplace jasa dan proyek freelance mahasiswa berbasis front-end. Klien dapat menemukan jasa, memesan, menerbitkan proyek, menerima proposal, memantau pekerjaan, meminta revisi, dan memberi ulasan. Penyedia jasa dapat memublikasikan layanan, mengirim proposal, mengelola pesanan, menambahkan portofolio, serta berkirim pesan. Seluruh orang dan transaksi dalam aplikasi adalah data fiktif untuk demonstrasi.

## Menjalankan

Tidak ada instalasi paket atau proses build. Gunakan server statis agar modul JavaScript ES dapat dimuat dengan benar:

```bash
cd kerjainaja
python3 -m http.server 8000
```

Buka `http://localhost:8000/` atau `http://localhost:8000/index.html`. Alternatifnya gunakan **Live Server** di VS Code. Jangan membuka HTML langsung dengan `file://` karena impor modul dapat diblokir browser. Semua halaman dapat dibuka dengan `index.html?page=services`, dan tersedia juga berkas HTML langsung seperti `services.html`, `service-detail.html?id=SRV001`, dan `client-dashboard.html`.

## Akun demo

| Peran | Email | Password |
|---|---|---|
| Klien | `client@kerjainaja.demo` | `Demo1234` |
| Penyedia jasa | `provider@kerjainaja.demo` | `Demo1234` |

Klik tombol **Isi akun klien** atau **Isi akun penyedia** pada halaman masuk untuk mengisi formulir. Akun baru dapat dibuat dan dipakai kembali dengan kata sandi yang dimasukkan saat mendaftar, selama data browser belum dihapus. Jangan memakai kata sandi nyata: mekanisme ini hanya simulasi lokal, bukan autentikasi aman.

## Isi proyek

| Lokasi | Isi |
|---|---|
| `index.html`, `*.html` | Kerangka halaman bersama dan pintu masuk URL langsung |
| `css/style.css` | Token tampilan, komponen, halaman, dan tata letak responsif |
| `js/core/app.js` | Perutean, header, footer, modal, toast, dan bantuan navigasi |
| `js/core/store.js` | Penyimpanan, izin, login simulasi, penilaian, transisi pesanan |
| `js/data/seed.js` | Data demo fiktif dan relasi antarkoleksi |
| `js/pages/*.js` | Halaman publik, autentikasi, ruang kerja, dan akun |
| `assets/images/*.svg` | Ilustrasi lokal untuk kategori, hero, dan favicon |
| `tests/` | Pengujian data, rute, alur kerja, dan halaman tes browser |

Data awal mencakup 10 kategori, 48 jasa, 15 proyek, 12 penyedia, 6 klien, 25 ulasan, 35 pesanan, 12 proposal, 6 percakapan, 30 pesan, dan 15 notifikasi. Data tersimpan di `localStorage`; beberapa tahapan checkout memakai `sessionStorage`. Pembuatan ulang halaman tidak menimpa perubahan pengguna selama versi skema sama.

## Alur demonstrasi

1. **Cari dan pesan jasa:** buka katalog → gunakan pencarian/filter → pilih jasa dan paket → masuk sebagai klien → isi kebutuhan dan metode pembayaran demo → buat pesanan simulasi.
2. **Kelola pesanan:** masuk sebagai penyedia → **Pesanan masuk** → terima → mulai → perbarui progres → kirim hasil. Masuk kembali sebagai klien untuk meminta revisi atau menyelesaikan pesanan dan memberi ulasan.
3. **Terbitkan jasa:** masuk sebagai penyedia → **Buat jasa** → isi tahap formulir → pratinjau → publikasikan. Jasa aktif muncul dalam katalog dan dapat dijeda atau diarsipkan.
4. **Proyek dan proposal:** masuk sebagai klien → **Terbitkan proyek**. Masuk sebagai penyedia → cari proyek → kirim proposal. Kembali ke klien → **Proyek saya** → terima proposal. Kesepakatan menciptakan pesanan lintas akun.
5. **Simpan dan kirim pesan:** simpan jasa/proyek dari katalog; buka **Item tersimpan**. Hubungi penyedia dari profil, kirim pesan, keluar, lalu masuk ke akun penerima untuk membaca dan membalas.

Untuk mencoba alur registrasi, gunakan email baru dan pilih peran. Onboarding disimpan per tahap. Jika mencoba pesan dari akun demo, gunakan profil penyedia USR001 yang terhubung dengan akun `provider@kerjainaja.demo`.

## Mengatur ulang data

Masuk ke akun demo → **Pengaturan akun** → **Data demonstrasi** → **Atur ulang data demo** → konfirmasi. Tindakan ini menghapus perubahan lokal, akun baru, dan riwayat aktivitas tambahan pada browser tersebut.

## Batasan simulasi

Tidak ada server autentikasi, database, gateway pembayaran, email/OTP, unggahan file, verifikasi identitas, atau pesan real time. Lampiran hanya menyimpan nama, jenis, dan ukuran berkas, bukan isinya di server. Penyimpanan lokal tidak cocok untuk data sensitif dan tidak sinkron antarperangkat. Aplikasi produksi membutuhkan backend, kontrol akses di server, penyimpanan aman, sistem pembayaran dan perlindungan privasi yang sesuai. Layanan mendukung pekerjaan profesional dan pendampingan belajar yang jujur, bukan pengerjaan penilaian akademik atas nama orang lain.

Lihat [TESTING.md](TESTING.md) untuk bukti pengujian dan batasannya.
