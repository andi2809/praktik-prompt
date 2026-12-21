# KerjainAja Desktop

Marketplace jasa dan proyek freelance mahasiswa berbasis **JavaFX 21**. Aplikasi desktop modern ini mempertahankan alur inti KerjainAja: klien mencari jasa, memesan, menerbitkan proyek, memantau pesanan, meminta revisi, dan memberi ulasan; penyedia memublikasikan layanan, mengirim proposal, memproses pesanan, dan berkirim pesan.

Seluruh data bersifat fiktif/demo dan disimpan di memori aplikasi.

## Fitur Utama

- Login akun demo, registrasi, onboarding, edit profil, portofolio penyedia, reset data demo.
- Katalog jasa dengan pencarian, filter kategori, sortir, kartu produk, simpan, dan detail paket + ulasan.
- Keranjang slide-over, checkout multi-item, dan pembayaran simulasi.
- Siklus pesanan lengkap: terima/tolak/batalkan, mulai pengerjaan, progres, kirim hasil, revisi, selesai, ulasan.
- Proyek & proposal: buat proyek, kirim proposal, terima/tolak proposal (otomatis membuat pesanan).
- Kelola layanan penyedia: buat, edit, jeda/aktifkan, arsipkan.
- Dashboard klien/penyedia dengan metrik, pesanan terbaru, dan ringkasan pendapatan.
- Pesan, notifikasi, item tersimpan, dan pengaturan akun.

## Tech Stack

| Komponen | Versi / Fungsi |
| --- | --- |
| Java | 21 |
| JavaFX | 21.0.13.1 (`javafx-controls`, `javafx-fxml`) |
| Maven | Build tool + `javafx-maven-plugin` 0.0.8 |
| AtlantaFX | 2.0.1 — tema `PrimerLight` |
| Ikonli | 12.4.0 — Feather + Material2 |
| JUnit 5 | 5.11.4 — smoke test service & UI |
| CSS | `src/main/resources/css/kerjainaja.css` |

## Menjalankan

Prasyarat: JDK 21 dan Maven 3.9+.

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@21
mvn clean javafx:run
```

Di Linux/Windows sesuaikan `JAVA_HOME` ke lokasi JDK 21. Jangan menjalankan lewat `java -jar`; gunakan `mvn javafx:run`.

## Akun Demo

| Peran | Email | Password |
| --- | --- | --- |
| Klien | `client@kerjainaja.demo` | `Demo1234` |
| Penyedia jasa | `provider@kerjainaja.demo` | `Demo1234` |

## Pengujian

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@21
mvn test
```

- `ServiceSmokeTest` — 10 test service layer.
- `UiSmokeTest` — 2 test load FXML + navigasi shell + dialog (butuh display).
- Headless: `mvn -Dtest=ServiceSmokeTest test`.

## Struktur Singkat

```text
pom.xml
src/main/java/com/kerjainaja/       # MainApp, model/, service/, controller/, util/
src/main/resources/
  fxml/                             # 15 layout FXML modular
  css/kerjainaja.css
  images/*.png
src/test/java/com/kerjainaja/       # ServiceSmokeTest, UiSmokeTest
```

## Dokumentasi

- [PROJECT.md](PROJECT.md) — gambaran proyek, tech stack, daftar library + fungsi, fitur lengkap, struktur kode, cara menjalankan.
- [JAVAFX.md](JAVAFX.md) — arsitektur, pemetaan fitur, run guide, dan solusi error umum.
- [AGENTS.md](AGENTS.md) — konteks ringkas untuk AI agent yang bekerja pada kode JavaFX.
