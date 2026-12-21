# PROJECT.md — Dokumentasi Proyek KerjainAja Desktop

## 1. Gambaran Umum

**KerjainAja** adalah marketplace jasa dan proyek freelance mahasiswa yang telah dimigrasikan dari aplikasi web statis (HTML/CSS/JS) menjadi aplikasi desktop **JavaFX**.

Aplikasi mempertahankan alur inti marketplace:
- Klien mencari jasa, memilih paket, memasukkan ke keranjang, checkout, memantau pesanan, meminta revisi, menyelesaikan pesanan, dan memberi ulasan.
- Klien dapat menerbitkan proyek dan menerima proposal dari penyedia.
- Penyedia dapat memublikasikan/mengelola jasa, mengirim proposal, memproses pesanan masuk, mengirim hasil, dan mengelola portofolio.
- Kedua peran dapat bertukar pesan, menerima notifikasi, menyimpan item, dan mengatur profil.

Seluruh data bersifat fiktif/demo dan disimpan **di memori proses** (in-memory), bukan database atau `localStorage`. Data kembali ke kondisi awal saat aplikasi ditutup atau saat **Reset Data Demo** dijalankan.

## 2. Tech Stack

| Kategori | Teknologi |
| --- | --- |
| Bahasa | Java 21 (`maven.compiler.release=21`) |
| UI Framework | JavaFX 21.0.13.1 |
| Build Tool | Maven (`javafx-maven-plugin`) |
| Arsitektur | MVC/MVVM: Model JavaFX Properties, Service layer terpusat, View FXML, Controller |
| Theme Dasar | AtlantaFX `PrimerLight` |
| Ikon | Ikonli (Feather + Material2) |
| Styling | CSS JavaFX `-fx-*` kustom (`kerjainaja.css`) |
| Pengujian | JUnit 5 + smoke test JavaFX |
| Penyimpanan State | In-memory (`AppContext` + `ObservableList`) |

## 3. Library & Fungsinya

### Dependency Aplikasi

| Library / Artifact | Versi | Fungsi |
| --- | --- | --- |
| `org.openjfx:javafx-controls` | 21.0.13.1 | Menyediakan kontrol UI JavaFX (Button, Label, TextField, ComboBox, ScrollPane, Stage, Scene, animasi, Property binding). |
| `org.openjfx:javafx-fxml` | 21.0.13.1 | Memuat layout UI dari file `.fxml` dan menghubungkannya dengan controller (`FXMLLoader`). |
| `io.github.mkpaz:atlantafx-base` | 2.0.1 | Base theme modern; aplikasi memakai `PrimerLight` sebagai user-agent stylesheet agar kontrol tidak memakai tampilan default JavaFX yang kaku. Dipin di 2.0.1 karena 3.x membutuhkan Java 25. |
| `org.kordamp.ikonli:ikonli-javafx` | 12.4.0 | Menyediakan komponen `FontIcon` untuk ikon vektor di FXML/Java. |
| `org.kordamp.ikonli:ikonli-feather-pack` | 12.4.0 | Paket ikon Feather (literal `fth-*`, mis. `fth-search`, `fth-shopping-cart`, `fth-heart`, `fth-star`) yang dipakai di navbar, kartu, tombol, dan dialog. |
| `org.kordamp.ikonli:ikonli-material2-pack` | 12.4.0 | Paket ikon Material Design 2 (prefix `mdoal-*`/`mdal-*`) tersedia sebagai alternatif ikon. |
| `org.junit.jupiter:junit-jupiter` | 5.11.4 | Framework testing unit/smoke (`ServiceSmokeTest`, `UiSmokeTest`), scope test. |

### Plugin Maven

| Plugin | Versi | Fungsi |
| --- | --- | --- |
| `maven-compiler-plugin` | 3.16.0 | Compile source dengan target Java 21. |
| `maven-surefire-plugin` | 3.5.2 | Menjalankan test JUnit; `reuseForks=false` mengisolasi tiap class test agar state singleton/JavaFX tidak saling memengaruhi. |
| `javafx-maven-plugin` | 0.0.8 | Menjalankan aplikasi JavaFX lewat `mvn javafx:run` dengan konfigurasi module path JavaFX yang benar. |

## 4. Fitur Aplikasi

### Autentikasi & Akun
- Login akun demo dengan tombol isi cepat klien/penyedia.
- Registrasi akun baru (pilih peran Klien atau Penyedia) dengan validasi email unik, password minimal 8 karakter.
- Onboarding setelah registrasi (profil singkat; klien mengisi minat, penyedia mengisi kampus/profesi/keahlian/bio).
- Logout, edit profil (nama, email, lokasi, universitas, gelar profesional, bio, keahlian/minat).
- Kelola portofolio penyedia: tambah dan hapus karya.
- Reset data demo dari halaman Pengaturan.

### Katalog & Detail Jasa
- Hero marketplace + statistik jumlah jasa aktif, penyedia, dan kategori.
- Pencarian dari search bar top navbar.
- Filter kategori (10 kategori), sortir: Populer, Harga terendah, Harga tertinggi, Rating tertinggi, Terbaru.
- Grid produk responsif memakai `FlowPane`.
- Kartu produk: gambar rounded corners, kategori, judul, deskripsi singkat, penyedia, rating, harga, tombol simpan (heart), tombol **Tambah ke Keranjang**, hover effect.
- Detail jasa (dialog modal): gambar, deskripsi lengkap, pilihan paket (Dasar/Standar/Premium dengan harga, estimasi hari, revisi, fitur), rating & ulasan, penyedia, tombol hubungi penyedia, simpan, jasa terkait.
- Gambar dimuat secara background loading dari `src/main/resources/images/`.

### Keranjang & Checkout
- Panel keranjang slide-over dengan animasi `TranslateTransition` + `FadeTransition`, scrim, dan badge jumlah item di navbar.
- Tambah item, ubah jumlah (+/-), hapus item, subtotal otomatis via binding `CartService`.
- Checkout modal: ringkasan item, input kebutuhan/brief, pilih metode pembayaran simulasi (Transfer Bank, E-Wallet, Virtual Account).
- Checkout membuat satu pesanan per item keranjang dengan status awal `Menunggu Konfirmasi`, lalu mengosongkan keranjang.

### Pesanan (Order Lifecycle)
- Daftar pesanan sesuai peran (klien: pesanan saya; penyedia: pesanan masuk).
- Filter status: Semua, Menunggu Konfirmasi, Diterima, Dalam Pengerjaan, Menunggu Review, Revisi Diminta, Selesai, Ditolak, Dibatalkan.
- Detail pesanan: ringkasan, pihak lawan, paket, deadline, metode pembayaran, kebutuhan, progress bar, timeline riwayat, deliverables, revisi, alasan penolakan.
- Aksi berdasarkan status dan peran:
  - Penyedia: Terima, Tolak (dengan alasan), Mulai Pengerjaan, Perbarui Progres, Kirim Hasil, Mulai Revisi.
  - Klien: Batalkan, Minta Revisi, Terima Hasil, Beri Ulasan.
- Transisi status divalidasi di service layer (role, kepemilikan, status asal-tujuan).
- Ulasan (rating 1–5 + komentar) hanya bisa dibuat klien setelah pesanan `Selesai` dan sekali per pesanan.

### Proyek & Proposal
- Jelajahi proyek terbuka: pencarian, filter kategori, detail anggaran/tenggat/keahlian/klien/jumlah proposal.
- Klien: terbitkan proyek baru, lihat proyek saya, kelola proposal masuk, terima/tolak proposal, tutup proyek.
- Penyedia: kirim proposal (harga, estimasi hari, pesan), lihat daftar proposal saya.
- Menerima proposal otomatis: membuat order lintas akun, menutup proyek, dan menolak proposal lain yang masih pending.

### Kelola Layanan Penyedia
- Daftar semua jasa milik penyedia (aktif, dijeda, diarsipkan).
- Buat jasa baru (judul, kategori, ringkasan, deskripsi, harga, estimasi hari, gambar, tag) dengan otomatis 3 paket.
- Edit jasa tanpa mengubah status.
- Jeda/Aktifkan jasa; arsipkan jasa (status arsip terminal, tidak bisa diaktifkan kembali).

### Dashboard & Pendapatan
- Dashboard klien: metrik pesanan aktif, menunggu konfirmasi, selesai, total belanja, proyek saya, pesanan terbaru, aksi cepat.
- Dashboard penyedia: metrik jasa aktif, pesanan masuk, sedang dikerjakan, pendapatan selesai, ringkasan pendapatan bulanan, pesanan terbaru, aksi cepat.

### Pesan & Notifikasi
- Daftar percakapan dengan preview pesan, waktu update, unread badge.
- Buka percakapan menandai pesan masuk sudah dibaca.
- Chat bubble kiri/kanan, kirim pesan via tombol atau Enter, auto-scroll ke bawah.
- Notifikasi: filter Semua/Belum dibaca, badge jumlah unread di navbar, tandai satu/semua dibaca, tombol buka yang mengarahkan ke halaman terkait (`orders`, `messages`, `projects`, `services`, `saved`, `settings`, `dashboard`).

### Tersimpan
- Tab Jasa / Proyek untuk item yang disimpan.
- Hapus item tersimpan (dengan cek kepemilikan).
- Item jasa nonaktif/null disaring dari daftar tersimpan.

## 5. Cara Menjalankan

### Prasyarat
- JDK 21
- Maven 3.9+

### Menjalankan Aplikasi

macOS (Homebrew JDK 21):

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@21
mvn clean javafx:run
```

Linux:

```bash
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
mvn clean javafx:run
```

Windows PowerShell:

```powershell
$env:JAVA_HOME="C:\Program Files\Java\jdk-21"
mvn clean javafx:run
```

Pastikan `mvn -version` menunjukkan Java 21. Jangan menjalankan via `java -jar` atau `file://`; gunakan `mvn javafx:run`.

### Menjalankan Test

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@21
mvn test
```

Test yang tersedia:
- `ServiceSmokeTest` (10 test): seed data, auth/login/register/logout, keranjang & total, katalog/filter/rating/saved, checkout & siklus order lengkap, reject/cancel, proyek & proposal, messaging & notifikasi, CRUD layanan & transisi status, reset demo.
- `UiSmokeTest` (2 test): load `MainLayout.fxml` dan seluruh FXML view untuk role publik/klien/penyedia, navigasi shell, serta buka/tutup dialog Product Detail, Auth, Checkout, dan Onboarding.

Di lingkungan tanpa display (CI headless), jalankan test service saja:

```bash
mvn -Dtest=ServiceSmokeTest test
```

### Akun Demo

| Peran | Email | Password |
| --- | --- | --- |
| Klien | `client@kerjainaja.demo` | `Demo1234` |
| Penyedia jasa | `provider@kerjainaja.demo` | `Demo1234` |

Data seed: 15 user (12 penyedia + 3 klien), 22 jasa (21 aktif, 1 dijeda), 6 proyek, 10 pesanan, 6 proposal, 8 ulasan, 2 percakapan, 8 pesan, 6 notifikasi.

## 6. Struktur Kode Saat Ini

```text
kerjainaja/
├── pom.xml                         # Konfigurasi Maven + dependency JavaFX/AtlantaFX/Ikonli/JUnit
├── JAVAFX.md                       # Panduan run guide + solusi error detail
├── PROJECT.md                      # Dokumen ini
├── README.md / AGENTS.md / JAVAFX.md / PROJECT.md
├── src/
│   ├── main/java/com/kerjainaja/
│   │   ├── MainApp.java            # Entry point JavaFX, apply PrimerLight, load MainLayout.fxml
│   │   ├── util/Formatters.java    # Format Rupiah, tanggal Indonesia, inisial, truncate
│   │   ├── model/                  # 23 file: entity JavaFX Properties + enum status/peran
│   │   ├── service/                # 10 file: AppContext, SeedData, AuthService, CartService,
│   │   │                           # CatalogService, ProductService, OrderService, ProjectService,
│   │   │                           # MessagingService, NotificationService
│   │   └── controller/             # 21 file: MainController + controller view & dialog
│   ├── main/resources/
│   │   ├── fxml/                   # 15 file FXML modular
│   │   ├── css/kerjainaja.css      # Styling kustom .ka-*
│   │   └── images/*.png            # 22 gambar (hasil rasterisasi SVG web), background loading
│   └── test/java/com/kerjainaja/
│       ├── ServiceSmokeTest.java
│       └── UiSmokeTest.java
└── .gitignore                      # target/, .idea/, .DS_Store
```

### FXML yang tersedia
`MainLayout`, `ProductCard`, `CartPanel`, `CheckoutModal`, `AuthDialog`, `OnboardingDialog`, `CatalogView`, `ProjectsView`, `OrdersView`, `DashboardView`, `ServicesView`, `MessagesView`, `NotificationsView`, `SavedView`, `SettingsView`.

## 7. Alur Singkat Aplikasi

1. **Buka aplikasi** → katalog jasa tampil (21 jasa aktif) tanpa wajib login.
2. **Klien**: Masuk akun demo klien → buka detail jasa → pilih paket → Tambah ke Keranjang → buka keranjang → Checkout → isi brief & metode bayar → pesanan dibuat.
3. **Penyedia**: Masuk akun demo penyedia → Pesanan Masuk → Terima → Mulai → Perbarui Progres → Kirim Hasil.
4. **Klien**: Pesanan → Detail & Aksi → Minta Revisi atau Terima Hasil → Beri Ulasan.
5. **Proyek**: Klien terbitkan proyek → Penyedia kirim proposal → Klien terima proposal → order otomatis dibuat.
6. **Layanan**: Penyedia buka Layanan Saya → Buat Jasa Baru / Edit / Jeda / Arsipkan.
7. **Pesan & notifikasi**: Hubungi penyedia dari detail jasa → kirim pesan → badge notifikasi/pesan diperbarui.

## 8. File Web Lama Sudah Dihapus

Seluruh file web legacy sudah dihapus dari repositori:

- 38 file HTML root, `css/style.css`, 7 file JavaScript di `js/`, test web di `tests/`, dan aset SVG di `assets/images/`.
- Dokumen web lama `CONTRACT.md` dan `TESTING.md` juga sudah dihapus.

Repositori sekarang hanya berisi aplikasi JavaFX (`src/`, `pom.xml`), dokumentasi (`README.md`, `PROJECT.md`, `JAVAFX.md`, `AGENTS.md`), `.gitignore`, dan aset PNG hasil konversi di `src/main/resources/images/`.

## 9. Catatan & Batasan

- Tidak ada persistensi ke disk/database; data hilang saat aplikasi ditutup (gunakan menu Pengaturan → Reset Data Demo untuk mengembalikan seed kapan saja).
- Auth, pembayaran, lampiran, dan notifikasi hanya simulasi lokal.
- Halaman info statis web (`about`, `help`, `privacy`, `terms`, `how-it-works`) tidak dibuat sebagai halaman terpisah di desktop.
- Riwayat pencarian, suggestion pencarian, paginasi katalog, dan lampiran file belum diimplementasikan di desktop.
- Error handling dan solusi masalah umum (JAVA_HOME, JavaFX runtime, AtlantaFX 3.x, ikon Ikonli, gambar SVG, dsb.) terdokumentasi di `JAVAFX.md`.
