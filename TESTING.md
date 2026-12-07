# Pengujian KerjainAja

## Perintah

Jalankan dari folder `kerjainaja`:

```bash
node tests/data-smoke.js
node tests/routes-smoke.js
node tests/workflow-smoke.js
```

Untuk suite di browser, jalankan server statis lalu buka `http://localhost:8000/tests/smoke-tests.html` dan klik **Jalankan pengujian**. Suite ini mengatur ulang data demo sebelum dan sesudah pengujian; gunakan profil browser khusus pengujian.

## Hasil yang dieksekusi

| Skenario | Hasil yang diharapkan | Hasil aktual | Status |
|---|---|---|---|
| Data awal dan relasi | Jumlah koleksi minimum dan referensi konsisten | 48 jasa, 15 proyek, 25 ulasan, 30 pesan; pemeriksaan relasi lulus | Lulus |
| Login, peran, pendaftaran | Akun demo masuk; tindakan lintas peran ditolak; email ganda gagal; akun baru dapat masuk ulang | Asersi Node lulus | Lulus |
| Harga, rating, status pesanan | Rupiah benar; rating dihitung dari ulasan; transisi ilegal ditolak | Asersi Node lulus | Lulus |
| Simpan dan reset | Koleksi persisten dalam penyimpanan demo; reset kembali ke data awal | Asersi Node lulus | Lulus |
| Render halaman | Halaman publik, klien, dan penyedia menghasilkan konten tanpa error saat dipasang ke DOM stub | 41 rute lulus | Lulus |
| Katalog publik | Filter kategori sesuai data dan simpan jasa memperbarui koleksi | Pemeriksaan Node mock DOM lulus; Desain Grafis menghasilkan 7 jasa | Lulus (simulasi DOM) |
| Alur proyek, proposal, checkout, publikasi jasa | Mutasi lintas koleksi menghasilkan proyek, proposal, pesanan, dan jasa aktif | Pengujian handler dengan DOM stub lulus | Lulus (simulasi DOM) |
| Sintaks modul | Semua berkas JS lolos parser Node | `node --check` pada modul dan tes lulus | Lulus |

## Belum diuji di browser sungguhan

Browser otomatis di lingkungan pengerjaan ini gagal diluncurkan: launcher Chromium sistem mengarah ke executable yang tidak ada, dan binary Playwright belum terpasang. Karena itu tata letak visual desktop/tablet/ponsel, interaksi keyboard, navigasi kembali/maju, pengunggahan metadata berkas, dan alur end-to-end klik di browser belum dinyatakan lulus. Halaman `tests/smoke-tests.html` disediakan untuk dijalankan di browser lokal. Setelah membuka aplikasi di perangkat Anda, uji terutama alur berikut:

1. Tamu membuka jasa, memilih paket, diminta masuk, lalu kembali ke checkout.
2. Klien membuat pesanan; penyedia menerimanya, mengirim hasil; klien meminta revisi, menyelesaikan, dan menulis ulasan.
3. Penyedia menerbitkan jasa baru lalu menemukannya di katalog setelah refresh.
4. Klien menerbitkan proyek; penyedia mengajukan proposal; klien menerima dan melihat pesanan baru.
5. Pesan dua arah, notifikasi, simpanan setelah refresh, dan penolakan akses lintas akun.

## Batasan yang diketahui

- Pengujian Node DOM stub menguji pembuatan markup dan sebagian handler; ini tidak menggantikan pemeriksaan tampilan dan perilaku browser.
- Semua data tersimpan di satu browser. Sesi dua peran diuji dengan keluar dan masuk kembali; tidak ada sinkronisasi lintas perangkat.
- Jika `localStorage` tidak tersedia atau penuh, lapisan data menggunakan memori sementara; perubahan dapat hilang setelah halaman ditutup.
- Autentikasi dan metode pembayaran hanya demonstrasi; kata sandi baru disimpan sebagai verifier demo yang tidak aman untuk produksi.
