# KerjainAja Desktop — JavaFX

Versi desktop modern dari marketplace KerjainAja. Aplikasi mempertahankan alur inti web (katalog, paket jasa, keranjang/checkout, siklus pesanan, proyek & proposal, kelola layanan, pesan, notifikasi, item tersimpan, pengaturan) dan berjalan sepenuhnya lokal dengan data demo di memori.

## Stack

| Komponen | Versi / Pilihan |
| --- | --- |
| Java | 21 (Maven compiler `release 21`) |
| JavaFX | 21.0.13.1 (`javafx-controls`, `javafx-fxml`) |
| Build | Maven, plugin `javafx-maven-plugin` 0.0.8 |
| Base Theme | AtlantaFX 2.0.1 — `PrimerLight` |
| Ikon | Ikonli 12.4.0 — Feather (`fth-*`) + Material2 |
| Styling | `src/main/resources/css/kerjainaja.css` di atas PrimerLight |
| Testing | JUnit 5 (`ServiceSmokeTest`, `UiSmokeTest`) |

## Menjalankan Aplikasi

Prasyarat: JDK 21 dan Maven 3.9+.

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

Jalankan pengujian:

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@21
mvn test
```

`mvn test` menjalankan:
- `ServiceSmokeTest` — seed, auth, keranjang, katalog/filter/rating/saved, checkout, siklus order lengkap, reject/cancel, proyek & proposal, pesan/notifikasi, CRUD layanan + transisi status, reset demo.
- `UiSmokeTest` — memuat `MainLayout.fxml` + seluruh view FXML untuk role publik/klien/penyedia, navigasi shell, serta membuka/menutup dialog Product Detail, Auth, Checkout, dan Onboarding tanpa error.

## Akun Demo

| Peran | Email | Password |
| --- | --- | --- |
| Klien | `client@kerjainaja.demo` | `Demo1234` |
| Penyedia jasa | `provider@kerjainaja.demo` | `Demo1234` |

Tombol **Isi akun klien** / **Isi akun penyedia** tersedia di dialog masuk. Pendaftaran akun baru langsung mengarah ke dialog onboarding.

## Struktur Proyek

```text
pom.xml
src/main/java/com/kerjainaja/
  MainApp.java                    # Entry point, AtlantaFX PrimerLight, stage utama
  model/                          # Entity JavaFX Properties + enum
    User, Product, PackageOption, Project, Order, CartItem, Proposal,
    Review, Conversation, Message, AppNotification, SavedItem, ...
  service/                        # State terpusat & aturan bisnis (pengganti localStorage)
    AppContext                    # Singletons + ObservableList koleksi + currentUser
    SeedData                      # Data demo deterministik (15 user, 22 jasa, 6 proyek, 10 order, ...)
    AuthService, CartService, CatalogService, ProductService,
    OrderService, ProjectService, MessagingService, NotificationService
  controller/                     # Controller FXML + dialog
    MainController                # Shell, routing, auth state, toast, cart overlay, checkout
    CatalogController, ProductDetailDialog, SavedController,
    ProjectsController, OrdersController, OrderDetailDialog,
    DashboardController, ServicesController, SettingsController,
    MessagesController, NotificationsController,
    ProductCardController, CartPanelController, CheckoutModalController,
    AuthDialogController, OnboardingDialogController
  util/Formatters.java            # Rupiah, tanggal Indonesia, inisial, truncate
src/main/resources/
  fxml/MainLayout.fxml            # BorderPane + top bar + ScrollPane + overlay cart + toast host
  fxml/ProductCard.fxml           # Kartu produk dengan gambar rounded + heart + Add to Cart
  fxml/CartPanel.fxml             # Slide-over cart panel
  fxml/CheckoutModal.fxml         # Dialog checkout
  fxml/*.fxml                     # CatalogView, ProjectsView, OrdersView, DashboardView,
                                  # ServicesView, MessagesView, NotificationsView, SavedView,
                                  # SettingsView, AuthDialog, OnboardingDialog
  css/kerjainaja.css              # Token & komponen .ka-*
  images/*.png                    # Hasil rasterisasi aset SVG web (background loading)
src/test/java/com/kerjainaja/    # ServiceSmokeTest + UiSmokeTest
```

File web legacy (`*.html`, `css/`, `js/`, `tests/` Node, aset SVG) sudah dihapus dari repositori; aplikasi hanya memakai source JavaFX di `src/`.

## Arsitektur

- **Model** (`model/`) — entity memakai `StringProperty`, `ObjectProperty`, `IntegerProperty`, `BooleanProperty`, `ObservableList`; uang memakai `BigDecimal`, waktu memakai `LocalDateTime`/`LocalDate`.
- **Service** (`service/`) — `AppContext.get()` menyimpan seluruh `ObservableList` koleksi dan `ObjectProperty<User> currentUser`. `CartService` memegang `ObservableList<CartItem>` dengan `totalProperty()` dan `countProperty()` yang di-bind ke badge header. Semua validasi/otorisasi/transisi status ada di service layer:
  - `OrderStatus`: `PENDING → ACCEPTED → IN_PROGRESS → IN_REVIEW → COMPLETED`, cabang `REVISION`, `REJECTED`, `CANCELLED`; transisi divalidasi berdasarkan aktor/role/kepemilikan.
  - `ProjectService.acceptProposal` membuat order, menutup proyek, dan menolak proposal lain.
  - `ProductService` mengatur transisi `ACTIVE ↔ PAUSED → ARCHIVED` (arsip terminal).
  - `CatalogService` menghitung rating, filter/pencarian/sort, dan saved toggle.
- **View** (`src/main/resources/fxml`) — layout modular; `MainLayout` memakai `BorderPane` (Top: navbar + search + cart/notification badge; Center: `ScrollPane` berisi view aktif; overlay kanan: `CartPanel`; toast host di kanan bawah). Grid produk memakai `FlowPane` responsif.
- **Controller** (`controller/`) — event handling & binding; view implement `ShellAware` dan menerima `MainController` setelah FXML dimuat. Dialog memakai modal `Stage` dengan stylesheet yang sama.
- **Animasi** — `FadeTransition`/`TranslateTransition` untuk slide-over cart, scrim, toast, pulse badge, dan fade ganti view.
- **State** — seluruh data demo in-memory (reset lewat Pengaturan → Reset Data Demo). Tidak ada file/DB/sesi persisten.

## Pemetaan Fitur Web ke Desktop

| Web | Desktop JavaFX |
| --- | --- |
| Home + katalog jasa/filter/sort | `CatalogView` (hero, filter kategori, sort, grid kartu, pencarian top bar) |
| Detail jasa + paket + ulasan | `ProductDetailDialog` (galeri gambar, pilih paket, ulasan, jasa terkait, hubungi penyedia, simpan) |
| Checkout per jasa | Slide-over `CartPanel` + `CheckoutModal` (multi-item, kebutuhan, metode bayar simulasi) |
| Orders + provider orders + detail | `OrdersView` + `OrderDetailDialog` (filter status, timeline, progres, deliverable, revisi, aksi per peran, ulasan) |
| Proyek + proposal | `ProjectsView` (tab Jelajahi / Proyek Saya / Proposal Saya, buat proyek, kirim proposal, terima/tolak) |
| Publikasi/kelola jasa | `ServicesView` (buat/edit, jeda/aktifkan/arsipkan) |
| Dashboard + earnings | `DashboardView` (metrik per peran, pesanan terbaru, ringkasan pendapatan bulanan penyedia) |
| Saved / Messages / Notifications / Settings | `SavedView`, `MessagesView`, `NotificationsView`, `SettingsView` (profil, portofolio penyedia, reset, logout) |
| Auth + onboarding | `AuthDialog` (login/daftar/demo quick-fill) + `OnboardingDialog` |
| Info statis (about/help/privacy/terms) | Tidak dibuat sebagai halaman terpisah di desktop; konten utama ada di README/dokumen ini |

## Solusi Error Umum

1. **`Unable to locate a Java Runtime` / Maven memakai JDK salah**
   ```bash
   export JAVA_HOME=/opt/homebrew/opt/openjdk@21
   mvn -version   # pastikan "Java version: 21.x"
   ```
   Jika `/usr/bin/java` belum ada di macOS, arahkan `JAVA_HOME` ke JDK Homebrew atau install Temurin 21.

2. **`JavaFX runtime components are missing`**
   Jalankan lewat `mvn javafx:run`, jangan `java -jar` atau classpath manual. Plugin menempatkan JavaFX di module path.

3. **`Unsupported JavaFX configuration: classes were loaded from 'unnamed module'`**
   Muncul sebagai warning saat test JUnit karena JavaFX berada di classpath. Tidak memengaruhi aplikasi saat `mvn javafx:run`.

4. **Error arsitektur di Apple Silicon (`UnsatisfiedLinkError` / wrong architecture)**
   Gunakan JDK/Maven arm64 dan jangan menambahkan `<classifier>` manual di dependency JavaFX. Cek dengan `mvn dependency:tree -Dincludes=org.openjfx`; seharusnya `mac-aarch64`.

5. **Error kompilasi AtlantaFX 3.x pada JDK 21**
   `pom.xml` sengaja mem-pin `atlantafx-base:2.0.1` (versi 3.x butuh class file Java 25). Jangan upgrade tanpa menaikkan JDK.

6. **`javafx.fxml.LoadException` / `Location is not set`**
   Pastikan path resource diawali `/` (`/fxml/MainLayout.fxml`) dan file ada di `src/main/resources/fxml/`. Jalankan `mvn clean javafx:run` setelah menambah/mengubah FXML.

7. **Ikon tidak muncul / error `Cannot resolve 'mdi-...'`**
   Ikonli Feather memakai prefix `fth-` (mis. `fth-search`), Material2 memakai prefix `mdoal-`/`mdal-`, bukan `mdi-`. Pastikan `ikonli-feather-pack` ada di classpath (sudah di `pom.xml`).

8. **Gambar produk kosong**
   JavaFX `Image` tidak memuat SVG. Aset sudah dikonversi ke PNG di `src/main/resources/images/` (`category-1.png` … `category-10.png`, `hero.png`, `favicon.png`). Jangan kembali menunjuk ke `.svg` dari kode JavaFX.

9. **Dialog tidak terbuka / layar blank di lingkungan headless**
   JavaFX butuh display (macOS/Windows/Linux desktop). Untuk CI tanpa display gunakan Xvfb (Linux) atau jalankan test service (`ServiceSmokeTest`) saja: `mvn -Dtest=ServiceSmokeTest test`.

10. **Perubahan CSS tidak terlihat**
    CSS di-load dari `target/classes/css/kerjainaja.css`; jalankan `mvn clean javafx:run` atau pastikan proses build menyalin resource terbaru.

11. **Data tidak kembali ke awal**
    Klik avatar kanan atas → **Pengaturan** → **Reset Data Demo** (konfirmasi). Semua data demo in-memory di-seed ulang dan sesi keluar.

## Batasan

- Data demo hanya di memori proses; menutup aplikasi menghapus perubahan (tidak ada localStorage/DB).
- Auth, pembayaran, lampiran, dan notifikasi hanya simulasi; tidak ada backend/email/upload nyata.
- Belum ada halaman info statis terpisah, pencarian riwayat, atau paginasi katalog (grid menampilkan semua hasil filter).
