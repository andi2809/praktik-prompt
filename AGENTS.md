# AGENTS.md — Konteks Proyek KerjainAja Desktop (JavaFX)

Dokumen ini adalah peta konteks untuk AI agent yang bekerja pada repositori ini. Baca ini sebelum menyentuh kode. Detail fitur, library, dan cara menjalankan ada di [PROJECT.md](PROJECT.md) dan [JAVAFX.md](JAVAFX.md).

## 1. Ringkasan

KerjainAja adalah aplikasi desktop marketplace jasa dan proyek freelance mahasiswa. Proyek web lama (HTML/CSS/JS) sudah dihapus; repositori sekarang hanya berisi aplikasi JavaFX + dokumentasi.

- Java 21, JavaFX 21.0.13.1, Maven, tema AtlantaFX `PrimerLight`, ikon Ikonli Feather/Material2.
- Tidak ada database/backend/persistensi file. Semua data demo in-memory di `AppContext`.
- Akun demo: `client@kerjainaja.demo` dan `provider@kerjainaja.demo`, password `Demo1234`.
- Arsitektur: `model/` (JavaFX Properties) → `service/` (state + aturan bisnis) → `controller/` + `resources/fxml/` (UI).

## 2. Menjalankan & Test

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@21
mvn clean javafx:run
mvn test
```

- `ServiceSmokeTest` (10 test) tidak butuh display.
- `UiSmokeTest` (2 test) butuh display JavaFX; headless gunakan `mvn -Dtest=ServiceSmokeTest test`.
- Jangan jalankan via `java -jar`; gunakan `mvn javafx:run`.

## 3. Struktur Kode

```text
src/main/java/com/kerjainaja/
  MainApp.java                  # Entry point, apply PrimerLight, load /fxml/MainLayout.fxml
  util/Formatters.java          # Rupiah, tanggal Indonesia, inisial, truncate
  model/                        # 23 file entity JavaFX Properties + enum
  service/                      # 10 file: AppContext, SeedData, AuthService, CartService,
                                # CatalogService, ProductService, OrderService, ProjectService,
                                # MessagingService, NotificationService
  controller/                   # 21 file controller FXML + dialog
src/main/resources/
  fxml/                         # 15 FXML modular
  css/kerjainaja.css            # Style .ka-* di atas PrimerLight
  images/*.png                  # 22 gambar (background loading; JavaFX tidak baca SVG)
src/test/java/com/kerjainaja/   # ServiceSmokeTest, UiSmokeTest
```

## 4. Service Layer (API Utama)

`AppContext.get()` adalah singleton; field `ObservableList` koleksi: `users, products, projects, orders, proposals, reviews, conversations, messages, notifications, savedItems`; `currentUser` (`ObjectProperty<User>`); service: `auth, cart, catalog, orderService, projectService, productService, messagingService, notificationService`; helper `userById/productById/projectById/orderById/conversationById`, `userName(id)`, `uid(prefix)`, `resetDemoData()`, `CATEGORIES` (10 kategori).

- `AuthService`: `login`, `register`, `logout`, `completeOnboarding`, `saveProfile`.
- `CartService`: `ObservableList<CartItem> getItems()`, `totalProperty()`, `countProperty()`, `add(Product, PackageOption)`, `remove`, `setQuantity`, `clear`.
- `CatalogService`: `activeProducts`, `filterProducts(query, category, sort)`, `averageRating(serviceId)`, `reviewCount(serviceId)`, `providerAverageRating`, `reviewsForService`, `relatedProducts`, `productsByProvider`, `isSaved`, `toggleSaved`, `savedFor`.
- `ProductService`: `createProduct`, `updateProduct`, `setStatus` (`ACTIVE ↔ PAUSED → ARCHIVED`, arsip terminal).
- `OrderService`: `ordersForRole(user)`, `availableTransitions(order, actor)`, `checkout(client, items, requirements, payment)`, `acceptOrder`, `rejectOrder`, `cancelOrder`, `startOrder`, `updateProgress` (monotonik), `deliverOrder`, `requestRevision`, `completeOrder`, `addReview`, `hasReview`.
- `ProjectService`: `openProjects`, `projectsByClient`, `proposalsForProject`, `proposalsByProvider`, `createProject`, `closeProject`, `hasProposed`, `submitProposal`, `rejectProposal`, `acceptProposal` (membuat order, menutup proyek, menolak proposal pending lain), `updateProject`.
- `MessagingService`: `conversationsFor`, `openConversation`, `messagesFor`, `sendMessage` (pesan baru `read=false`), `markRead`, `unreadMessageCount`, `otherParticipant`, `preview`.
- `NotificationService`: `notificationsFor`, `unreadFor`, `unreadCount`, `markRead`, `markAllRead`, `create`.
- Mutator melempar `IllegalArgumentException`/`IllegalStateException` dengan pesan Indonesia; controller menangkap dan menampilkan toast/Alert.

## 5. UI / Controller

- `MainController`: shell `BorderPane` (top bar + search + badge cart/notif), routing (`navigateCatalog/Projects/Orders/Services/Messages/Saved/Dashboard/Notifications/Settings`, `showCatalog(query)`), `toast(message, type)` (`success`/`error`/`info`/`warning`), slide-over cart (`showCart`/`hideCart`), `openCheckout`, `openProductDetail`, `requireLogin`, `openAuth`, `openConversation`, `refreshShell`, `logout`, `resetDemo`.
- View controller implements `ShellAware` (`void setShell(MainController shell)`); `MainController.showView` memanggilnya setelah `FXMLLoader.load()`. Jangan akses `shell` di `initialize()`.
- Dialog memakai modal `Stage` dengan stylesheet `/css/kerjainaja.css`; `AuthDialogController`, `CheckoutModalController`, `OnboardingDialogController`, `ProductDetailDialog`, `OrderDetailDialog` punya static `show(...)`.
- FXML root view adalah `VBox` (parent `contentHost` sudah di dalam `ScrollPane`); JANGAN tambah `ScrollPane` root lagi.
- `ProductCardController.setProduct(product, shell)` merender kartu; gambar di-load dengan `new Image(url, ..., true, true, true)` (background loading).
- Gunakan class CSS yang ada di `kerjainaja.css` (`ka-*`) dan Ikonli literal `fth-*` (Feather) atau `mdoal-*`/`mdal-*` (Material2). `mdi-*` tidak valid.

## 6. Konvensi Kerja

- Ikuti arsitektur: aturan bisnis/otorisasi di `service/`, controller tipis, model pakai JavaFX Properties.
- Setelah mutasi data, refresh UI view saat ini (`refresh()`/`render()`) atau panggil `shell.refreshCurrentView()` / `shell.updateBadges()` sesuai kebutuhan.
- Validasi input dan cek role/kepemilikan di service layer (jangan hanya mengandalkan tombol UI).
- Jangan menambah dependency di luar stack kecuali perlu; jangan hardcode SVG (gunakan PNG di `src/main/resources/images/`).
- Jangan pakai `app.e`/HTML escaping (web lama sudah dihapus); JavaFX `Label` aman dari HTML injection, tetapi validasi URL/skema tetap wajib.
- Setelah perubahan, jalankan `mvn test` (atau minimal `ServiceSmokeTest` bila headless).

## 7. Pitfall yang Diketahui

- State in-memory: menutup aplikasi menghapus perubahan; reset demo lewat `AppContext.resetDemoData()` atau Pengaturan.
- Data seed: 15 user, 22 produk (21 aktif + SRV021 dijeda), 6 proyek, 10 order, 6 proposal, 8 review, 2 percakapan, 8 pesan, 6 notifikasi.
- `servis`/`product`: field `price` = harga paket pertama; `ProductService` membuat 3 paket otomatis.
- Jangan memanggil `Stage.showAndWait()` dari `initialize()` FXML (memblokir load); dialog dipanggil dari handler/controller setelah shell siap.
- Jangan panggil `shell.navigateX` di `initialize()` controller sebelum `setShell` selesai.
- Test UI memakai singleton `AppContext`; `reuseForks=false` di Surefire memisahkan JVM per class test.
- Halaman info statis web, paginasi, riwayat pencarian, dan lampiran file belum ada di desktop.
