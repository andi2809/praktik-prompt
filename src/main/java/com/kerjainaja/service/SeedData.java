package com.kerjainaja.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.kerjainaja.model.AppNotification;
import com.kerjainaja.model.Conversation;
import com.kerjainaja.model.Deliverable;
import com.kerjainaja.model.Message;
import com.kerjainaja.model.Order;
import com.kerjainaja.model.OrderEvent;
import com.kerjainaja.model.OrderStatus;
import com.kerjainaja.model.Product;
import com.kerjainaja.model.Project;
import com.kerjainaja.model.ProjectStatus;
import com.kerjainaja.model.Proposal;
import com.kerjainaja.model.ProposalStatus;
import com.kerjainaja.model.Review;
import com.kerjainaja.model.Revision;
import com.kerjainaja.model.Role;
import com.kerjainaja.model.ServiceStatus;
import com.kerjainaja.model.User;

public final class SeedData {
    private static final String PASSWORD = "Demo1234";

    private SeedData() {
    }

    public static void populate(AppContext ctx) {
        LocalDateTime now = LocalDateTime.now();
        LocalDate today = LocalDate.now();

        List<User> users = buildUsers(now);
        ctx.users.setAll(users);

        List<Product> products = buildProducts(now);
        ctx.products.setAll(products);
        ctx.projects.setAll(buildProjects(now, today));
        ctx.orders.setAll(buildOrders(ctx, now, today));
        ctx.proposals.setAll(buildProposals(now));
        ctx.reviews.setAll(buildReviews(now));
        ctx.conversations.setAll(buildConversations(now));
        ctx.messages.setAll(buildMessages(now));
        ctx.notifications.setAll(buildNotifications(now));
        ctx.savedItems.setAll(List.of());
    }

    private static List<User> buildUsers(LocalDateTime now) {
        String[][] providers = {
                {"USR001", "Nadia Putri", "provider@kerjainaja.demo", "Universitas Indonesia", "Desainer UI/UX dan Pengembang Web", "Depok", "Figma", "Riset Pengguna", "HTML/CSS"},
                {"USR002", "Raka Pratama", "talenta2@kerjainaja.demo", "Universitas Gadjah Mada", "Pengembang Web", "Yogyakarta", "JavaScript", "HTML", "CSS"},
                {"USR003", "Alya Maharani", "talenta3@kerjainaja.demo", "Universitas Padjadjaran", "Desainer Grafis", "Bandung", "Branding", "Adobe Illustrator", "CorelDRAW"},
                {"USR004", "Dimas Saputra", "talenta4@kerjainaja.demo", "Institut Teknologi Bandung", "Analis Data", "Bandung", "Excel", "SQL", "Visualisasi Data"},
                {"USR005", "Salsa Rahma", "talenta5@kerjainaja.demo", "Universitas Negeri Jakarta", "Editor Video", "Jakarta", "Premiere Pro", "CapCut", "Motion Graphic"},
                {"USR006", "Bima Aditya", "talenta6@kerjainaja.demo", "Universitas Airlangga", "Fotografer Produk", "Surabaya", "Fotografi", "Lightroom", "Studio Lighting"},
                {"USR007", "Citra Lestari", "talenta7@kerjainaja.demo", "Universitas Diponegoro", "Penulis Konten", "Semarang", "Penulisan", "SEO", "Proofreading"},
                {"USR008", "Fajar Wibowo", "talenta8@kerjainaja.demo", "Universitas Brawijaya", "Spesialis Pemasaran Digital", "Malang", "Strategi Konten", "Analitik Media Sosial", "Copywriting"},
                {"USR009", "Maya Amelia", "talenta9@kerjainaja.demo", "Universitas Pendidikan Indonesia", "Tutor Pemrograman", "Bandung", "Python", "Java", "Mentoring"},
                {"USR010", "Arif Nugroho", "talenta10@kerjainaja.demo", "Universitas Sebelas Maret", "Produser Audio", "Surakarta", "Audio Editing", "Voice Over", "Mixing"},
                {"USR011", "Intan Safira", "talenta11@kerjainaja.demo", "Universitas Hasanuddin", "Konsultan Bisnis Muda", "Makassar", "Riset Pasar", "Penyusunan SOP", "Analisis Bisnis"},
                {"USR012", "Yoga Ramadhan", "talenta12@kerjainaja.demo", "Politeknik Elektronika Negeri Surabaya", "Pengembang Front-end", "Surabaya", "Web", "Aksesibilitas", "React"}
        };
        String[][] clients = {
                {"USR013", "Andi Wijaya", "client@kerjainaja.demo", "Jakarta"},
                {"USR014", "Putri Laksmi", "klien2@kerjainaja.demo", "Bandung"},
                {"USR015", "Kevin Hartono", "klien3@kerjainaja.demo", "Surabaya"}
        };

        List<User> result = new ArrayList<>();
        for (int i = 0; i < providers.length; i++) {
            String[] p = providers[i];
            User user = new User(p[0], Role.PROVIDER, p[1], p[2], PASSWORD);
            user.setAvatar("");
            user.setUniversity(p[3]);
            user.setProfessionalTitle(p[4]);
            user.setLocation(p[5]);
            user.setSkills(List.of(p[6], p[7], p[8]));
            user.setInterests(List.of(AppContext.CATEGORIES.get(i % AppContext.CATEGORIES.size())));
            user.setBio("Mahasiswa " + p[3] + " yang membantu klien mewujudkan proyek " + p[4].toLowerCase()
                    + " dengan komunikasi jelas dan hasil terukur.");
            user.setOnboardingComplete(true);
            user.setOnboardingStep(0);
            user.setCreatedAt(now.minusDays(60 - i));
            result.add(user);
        }
        for (int i = 0; i < clients.length; i++) {
            String[] c = clients[i];
            User user = new User(c[0], Role.CLIENT, c[1], c[2], PASSWORD);
            user.setAvatar("");
            user.setLocation(c[3]);
            user.setUniversity("");
            user.setProfessionalTitle("");
            user.setBio("Klien proyek kreatif dan digital.");
            user.setInterests(List.of(
                    AppContext.CATEGORIES.get(i % AppContext.CATEGORIES.size()),
                    AppContext.CATEGORIES.get((i + 1) % AppContext.CATEGORIES.size())));
            user.setOnboardingComplete(true);
            user.setOnboardingStep(0);
            user.setCreatedAt(now.minusDays(45 - i));
            result.add(user);
        }
        return result;
    }

    private static List<Product> buildProducts(LocalDateTime now) {
        String[][] rows = {
                {"SRV001", "Pembuatan Website Landing Page Responsif", "Pemrograman & IT", "650000", "USR001", "4", "images/category-1.png", "ACTIVE", "HTML/CSS"},
                {"SRV002", "Pengembangan Website Company Profile", "Pemrograman & IT", "1450000", "USR002", "7", "images/category-1.png", "ACTIVE", "JavaScript"},
                {"SRV003", "Desain Logo Profesional untuk UMKM", "Desain Grafis", "450000", "USR003", "4", "images/category-2.png", "ACTIVE", "Branding"},
                {"SRV004", "Desain Poster Event", "Desain Grafis", "175000", "USR003", "3", "images/category-2.png", "ACTIVE", "Adobe Illustrator"},
                {"SRV005", "Editing Video Reels dan TikTok", "Video & Animasi", "180000", "USR005", "3", "images/category-3.png", "ACTIVE", "CapCut"},
                {"SRV006", "Editing Video Dokumentasi Event", "Video & Animasi", "650000", "USR005", "6", "images/category-3.png", "ACTIVE", "Premiere Pro"},
                {"SRV007", "Fotografi Produk", "Fotografi", "650000", "USR006", "5", "images/category-4.png", "ACTIVE", "Fotografi"},
                {"SRV008", "Dokumentasi Acara", "Fotografi", "1100000", "USR006", "7", "images/category-4.png", "ACTIVE", "Lightroom"},
                {"SRV009", "Penulisan Artikel Website", "Penulisan & Penerjemahan", "250000", "USR007", "3", "images/category-5.png", "ACTIVE", "SEO"},
                {"SRV010", "Proofreading Dokumen", "Penulisan & Penerjemahan", "125000", "USR007", "2", "images/category-5.png", "ACTIVE", "Proofreading"},
                {"SRV011", "Strategi Konten Media Sosial", "Pemasaran Digital", "500000", "USR008", "5", "images/category-6.png", "ACTIVE", "Strategi Konten"},
                {"SRV012", "Audit Instagram UMKM", "Pemasaran Digital", "275000", "USR008", "4", "images/category-6.png", "ACTIVE", "Analitik Media Sosial"},
                {"SRV013", "Analisis Data Penjualan", "Data & Analisis", "700000", "USR004", "5", "images/category-7.png", "ACTIVE", "Excel"},
                {"SRV014", "Visualisasi Data", "Data & Analisis", "450000", "USR004", "4", "images/category-7.png", "ACTIVE", "Visualisasi Data"},
                {"SRV015", "Penyusunan SOP Operasional", "Bisnis & Administrasi", "650000", "USR011", "6", "images/category-8.png", "ACTIVE", "Penyusunan SOP"},
                {"SRV016", "Riset Kompetitor UMKM", "Bisnis & Administrasi", "550000", "USR011", "5", "images/category-8.png", "ACTIVE", "Riset Pasar"},
                {"SRV017", "Mentoring Dasar Pemrograman", "Edukasi & Konsultasi", "100000", "USR009", "3", "images/category-9.png", "ACTIVE", "Python"},
                {"SRV018", "Konsultasi Desain UI/UX", "Edukasi & Konsultasi", "175000", "USR001", "3", "images/category-9.png", "ACTIVE", "Figma"},
                {"SRV019", "Pembuatan Jingle Singkat", "Audio & Musik", "650000", "USR010", "5", "images/category-10.png", "ACTIVE", "Audio Editing"},
                {"SRV020", "Editing Audio Podcast", "Audio & Musik", "220000", "USR010", "3", "images/category-10.png", "ACTIVE", "Mixing"},
                {"SRV021", "Editing Video YouTube", "Video & Animasi", "500000", "USR001", "6", "images/category-3.png", "PAUSED", "Premiere Pro"},
                {"SRV022", "Perancangan UI/UX Aplikasi Mobile", "Pemrograman & IT", "950000", "USR001", "8", "images/category-1.png", "ACTIVE", "Figma"}
        };

        List<Product> result = new ArrayList<>();
        for (int i = 0; i < rows.length; i++) {
            String[] r = rows[i];
            BigDecimal price = new BigDecimal(r[3]);
            int delivery = Integer.parseInt(r[5]);
            Product product = new Product(r[0], r[4], r[1], r[2], price, delivery, r[6]);
            product.setShortDescription(r[1]);
            product.setDescription("Layanan " + r[1] + " untuk kebutuhan personal maupun UMKM. Proses dimulai dari diskusi "
                    + "kebutuhan, pengerjaan sesuai brief, hingga penyerahan hasil akhir yang siap digunakan.");
            product.setTags(List.of(r[2], r[8]));
            product.setPackages(ProductService.buildPackages(price, delivery));
            product.setWorkType("Remote");
            product.setExperienceLevel("Menengah");
            product.setStatus(ServiceStatus.valueOf(r[7]));
            LocalDateTime created = now.minusDays(i);
            product.setCreatedAt(created);
            product.setUpdatedAt(created);
            result.add(product);
        }
        return result;
    }

    private static List<Project> buildProjects(LocalDateTime now, LocalDate today) {
        String[][] rows = {
                {"PRJ001", "Desain identitas visual untuk kedai kopi baru", "Desain Grafis", "1200000", "USR013", "21",
                        "Kedai kopi kami baru membuka cabang kedua dan membutuhkan identitas visual yang hangat serta mudah dikenali. Kami mencari desain logo, palet warna, dan panduan penerapan sederhana untuk kemasan dan media sosial."},
                {"PRJ002", "Landing page acara komunitas teknologi", "Pemrograman & IT", "1800000", "USR013", "28",
                        "Komunitas teknologi kami mengadakan acara tahunan dan membutuhkan landing page untuk pendaftaran peserta. Halaman perlu menampilkan jadwal, profil pembicara, dan formulir pendaftaran yang ramah seluler."},
                {"PRJ003", "Video pendek promosi produk ramah lingkungan", "Video & Animasi", "850000", "USR014", "18",
                        "Kami meluncurkan produk ramah lingkungan dan ingin menjangkau audiens muda lewat video pendek. Video akan digunakan untuk Instagram Reels dan TikTok dengan durasi sekitar 30 detik."},
                {"PRJ004", "Dashboard sederhana untuk laporan penjualan", "Data & Analisis", "2250000", "USR014", "30",
                        "Tim kami masih merekap penjualan manual dan membutuhkan dashboard sederhana untuk memantau tren penjualan bulanan. Dashboard sebaiknya menampilkan ringkasan kategori produk, wilayah, dan target penjualan."},
                {"PRJ005", "Rencana konten Instagram selama satu bulan", "Pemasaran Digital", "950000", "USR015", "14",
                        "Akun Instagram kami membutuhkan rencana konten selama satu bulan penuh agar posting lebih konsisten. Rencana mencakup tema mingguan, ide konten, caption, dan jadwal unggah."},
                {"PRJ006", "Editing empat episode podcast", "Audio & Musik", "1000000", "USR015", "20",
                        "Kami memiliki empat rekaman podcast yang perlu diedit agar kualitas suaranya lebih jernih. Pekerjaan meliputi pembersihan noise, pengaturan level suara, dan pemotongan bagian yang tidak perlu."}
        };

        List<Project> result = new ArrayList<>();
        for (int i = 0; i < rows.length; i++) {
            String[] r = rows[i];
            Project project = new Project(r[0], r[4], r[1], r[2], new BigDecimal(r[3]), today.plusDays(Integer.parseInt(r[5])));
            project.setDescription(r[6]);
            project.setSkills(List.of(r[2]));
            project.setWorkType("Remote");
            project.setExperienceLevel("Menengah");
            project.setDuration("1–2 minggu");
            project.setStatus("PRJ006".equals(r[0]) ? ProjectStatus.CLOSED : ProjectStatus.OPEN);
            LocalDateTime created = now.minusDays(i + 2);
            project.setCreatedAt(created);
            project.setUpdatedAt(created);
            result.add(project);
        }
        return result;
    }

    private static List<Order> buildOrders(AppContext ctx, LocalDateTime now, LocalDate today) {
        List<Order> result = new ArrayList<>();
        String defaultReq = "Pengerjaan sesuai brief, komunikasi melalui chat, dan hasil akhir dikirim dalam format digital.";

        // ORD001 - PENDING
        LocalDateTime c1 = now.minusDays(12);
        Order o1 = baseOrder(ctx, "ORD001", "USR013", "SRV001", OrderStatus.PENDING, "650000", 10, 5,
                "Landing page untuk promo menu baru kedai kopi, tampil mobile dan tombol pesan via WhatsApp.", c1, c1, null, null);
        result.add(o1);

        // ORD002 - ACCEPTED
        LocalDateTime c2 = now.minusDays(11);
        result.add(baseOrder(ctx, "ORD002", "USR013", "SRV003", OrderStatus.ACCEPTED, "450000", 15, 4,
                "Logo untuk UMKM kedai kopi, gaya minimalis dengan unsur biji kopi dan nama brand.", c2, c2.plusHours(2),
                "Pesanan diterima penyedia.", "USR003"));

        // ORD003 - IN_PROGRESS
        LocalDateTime c3 = now.minusDays(10);
        result.add(baseOrder(ctx, "ORD003", "USR013", "SRV005", OrderStatus.IN_PROGRESS, "180000", 45, 3,
                "Tiga video reels berdurasi 30 detik untuk promosi menu mingguan, sudah ada footage mentah.", c3, c3.plusHours(3),
                "Pekerjaan dimulai.", "USR005"));

        // ORD004 - IN_REVIEW
        LocalDateTime c4 = now.minusDays(9);
        LocalDateTime u4 = c4.plusHours(4);
        Order o4 = baseOrder(ctx, "ORD004", "USR013", "SRV002", OrderStatus.IN_REVIEW, "1450000", 100, 2,
                "Website company profile untuk bisnis keluarga, terdiri dari lima halaman dan formulir kontak.", c4, u4,
                "Hasil pekerjaan dikirim untuk ditinjau.", "USR002");
        o4.getDeliverables().add(new Deliverable("Hasil pekerjaan",
                "Website company profile sudah selesai dan tautan pratinjau telah disiapkan untuk ditinjau.", u4));
        result.add(o4);

        // ORD005 - REVISION
        LocalDateTime c5 = now.minusDays(8);
        LocalDateTime u5 = c5.plusHours(5);
        Order o5 = baseOrder(ctx, "ORD005", "USR013", "SRV007", OrderStatus.REVISION, "650000", 100, 4,
                "Foto produk untuk 10 menu kopi dan 5 produk kemasan, latar polos dengan pencahayaan hangat.", c5, u5,
                "Mohon perbaiki pencahayaan pada beberapa foto agar lebih terang.", "USR013");
        o5.getDeliverables().add(new Deliverable("Hasil pekerjaan",
                "Draf hasil fotografi produk sudah diunggah untuk ditinjau.", u5.minusHours(6)));
        o5.getRevisions().add(new Revision(
                "Mohon perbaiki pencahayaan pada beberapa foto agar lebih terang dan warna produk lebih alami.", u5));
        result.add(o5);

        // ORD006 - COMPLETED
        LocalDateTime c6 = now.minusDays(7);
        result.add(baseOrder(ctx, "ORD006", "USR013", "SRV019", OrderStatus.COMPLETED, "650000", 100, -2,
                "Jingle singkat 15 detik untuk pembuka video promosi kedai kopi, nuansa ceria dan akustik.", c6, c6.plusHours(6),
                "Pesanan diselesaikan oleh klien.", "USR013"));

        // ORD007 - COMPLETED
        LocalDateTime c7 = now.minusDays(6);
        result.add(baseOrder(ctx, "ORD007", "USR013", "SRV013", OrderStatus.COMPLETED, "700000", 100, -4,
                "Analisis data penjualan tiga bulan terakhir untuk melihat produk terlaris dan tren mingguan.", c7, c7.plusHours(6),
                "Pesanan diselesaikan oleh klien.", "USR013"));

        // ORD008 - REJECTED
        LocalDateTime c8 = now.minusDays(5);
        Order o8 = baseOrder(ctx, "ORD008", "USR013", "SRV009", OrderStatus.REJECTED, "250000", 0, 5,
                "Empat artikel website tentang sejarah dan proses pembuatan kopi, masing-masing 600 kata.", c8, c8.plusHours(5),
                "Jadwal bentrok", "USR007");
        o8.setRejectionReason("Jadwal bentrok");
        result.add(o8);

        // ORD009 - CANCELLED
        LocalDateTime c9 = now.minusDays(4);
        result.add(baseOrder(ctx, "ORD009", "USR014", "SRV002", OrderStatus.CANCELLED, "1450000", 0, 6,
                "Website company profile untuk usaha katering, rencana awal lima halaman.", c9, c9.plusHours(2),
                "Dibatalkan oleh klien.", "USR014"));

        // ORD010 - COMPLETED
        LocalDateTime c10 = now.minusDays(3);
        result.add(baseOrder(ctx, "ORD010", "USR014", "SRV004", OrderStatus.COMPLETED, "175000", 100, -6,
                "Poster event bazar kuliner akhir pekan, ukuran A3, format cetak dan media sosial.", c10, c10.plusHours(6),
                "Pesanan diselesaikan oleh klien.", "USR014"));

        return result;
    }

    private static Order baseOrder(
            AppContext ctx,
            String id,
            String clientId,
            String serviceId,
            OrderStatus status,
            String price,
            int progress,
            int deadlineOffsetDays,
            String requirements,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            String currentNote,
            String currentActorId) {
        Product product = ctx.productById(serviceId);
        String providerId = product == null ? "" : product.getProviderId();
        String title = product == null ? "" : product.getTitle();
        Order order = new Order(id, clientId, providerId, title, new BigDecimal(price), status);
        order.setServiceId(serviceId);
        order.setPackageName("Dasar");
        order.setRequirements(requirements);
        order.setPaymentMethod("Transfer Bank");
        order.setDeadline(LocalDate.now().plusDays(deadlineOffsetDays));
        order.setProgress(progress);
        order.setCreatedAt(createdAt);
        order.setUpdatedAt(updatedAt);
        order.getHistory().add(new OrderEvent(OrderStatus.PENDING.label(), clientId, "Pesanan dibuat", createdAt));
        if (status != OrderStatus.PENDING && currentNote != null) {
            order.getHistory().add(new OrderEvent(status.label(),
                    currentActorId == null ? clientId : currentActorId, currentNote, updatedAt));
        }
        return order;
    }

    private static List<Proposal> buildProposals(LocalDateTime now) {
        List<Proposal> result = new ArrayList<>();
        result.add(proposal("PRP001", "PRJ001", "USR001", "1150000", 10, ProposalStatus.PENDING,
                "Saya memiliki pengalaman membuat identitas visual untuk beberapa UMKM kuliner. Saya akan menyiapkan konsep logo, palet warna, dan panduan penggunaan sederhana.",
                now.minusDays(6)));
        result.add(proposal("PRP002", "PRJ001", "USR003", "1200000", 8, ProposalStatus.PENDING,
                "Saya siap mengerjakan desain logo dan palet warna yang hangat sesuai karakter kedai kopi Anda, lengkap dengan revisi hingga hasil disetujui.",
                now.minusDays(5)));
        result.add(proposal("PRP003", "PRJ002", "USR002", "1750000", 12, ProposalStatus.PENDING,
                "Saya berpengalaman membangun landing page acara dengan formulir pendaftaran dan tampilan responsif. Pengerjaan mencakup pengujian di perangkat seluler.",
                now.minusDays(4)));
        result.add(proposal("PRP004", "PRJ003", "USR005", "850000", 7, ProposalStatus.PENDING,
                "Saya dapat membuat video pendek 30 detik yang menarik untuk Reels dan TikTok, termasuk penyesuaian musik dan takarir berbahasa Indonesia.",
                now.minusDays(3)));
        result.add(proposal("PRP005", "PRJ004", "USR001", "2100000", 14, ProposalStatus.PENDING,
                "Saya memiliki pengalaman merancang dashboard laporan penjualan sederhana yang mudah dipahami tim non-teknis, lengkap dengan pelatihan singkat.",
                now.minusDays(2)));
        Proposal accepted = proposal("PRP006", "PRJ006", "USR003", "1000000", 10, ProposalStatus.ACCEPTED,
                "Saya dapat mengedit empat episode podcast dengan pembersihan noise dan penyeimbangan suara agar nyaman didengarkan.",
                now.minusDays(9));
        result.add(accepted);
        return result;
    }

    private static Proposal proposal(
            String id, String projectId, String providerId, String amount, int delivery,
            ProposalStatus status, String message, LocalDateTime createdAt) {
        Proposal proposal = new Proposal(id, projectId, providerId, new BigDecimal(amount), message, delivery);
        proposal.setStatus(status);
        proposal.setCreatedAt(createdAt);
        return proposal;
    }

    private static List<Review> buildReviews(LocalDateTime now) {
        List<Review> result = new ArrayList<>();
        result.add(review("REV001", "ORD011", "SRV001", "USR001", "USR013", 5,
                "Hasil landing page rapi dan responsif. Komunikasi enak dan revisi dikerjakan cepat.", now.minusDays(18)));
        result.add(review("REV002", "ORD012", "SRV001", "USR001", "USR014", 5,
                "Pengerjaan tepat waktu dan hasilnya sesuai brief. Sangat puas dengan hasil akhirnya.", now.minusDays(15)));
        result.add(review("REV003", "ORD013", "SRV003", "USR003", "USR013", 4,
                "Logo bagus dan profesional. Sempat ada sedikit revisi, tetapi hasil akhirnya memuaskan.", now.minusDays(14)));
        result.add(review("REV004", "ORD014", "SRV003", "USR003", "USR015", 5,
                "Desain logo kreatif dan sangat cocok untuk UMKM saya. Terima kasih atas masukannya.", now.minusDays(11)));
        result.add(review("REV005", "ORD015", "SRV005", "USR005", "USR014", 5,
                "Editing reels menarik dan mengikuti tren. Hasilnya langsung bisa dipakai untuk promosi.", now.minusDays(9)));
        result.add(review("REV006", "ORD016", "SRV007", "USR006", "USR015", 4,
                "Foto produk jernih dan pencahayaan bagus. Proses pengerjaannya juga cukup cepat.", now.minusDays(8)));
        result.add(review("REV007", "ORD006", "SRV019", "USR010", "USR013", 5,
                "Jingle-nya catchy dan pas dengan karakter brand kami. Recommended untuk promosi.", now.minusDays(5)));
        result.add(review("REV008", "ORD007", "SRV013", "USR004", "USR013", 5,
                "Analisis data penjualan sangat membantu kami mengambil keputusan. Penjelasannya detail dan jelas.", now.minusDays(4)));
        return result;
    }

    private static Review review(
            String id, String orderId, String serviceId, String providerId, String clientId,
            int rating, String comment, LocalDateTime createdAt) {
        Review review = new Review(id, orderId, serviceId, providerId, clientId, rating, comment);
        review.setCreatedAt(createdAt);
        return review;
    }

    private static List<Conversation> buildConversations(LocalDateTime now) {
        List<Conversation> result = new ArrayList<>();
        Conversation c1 = new Conversation("CNV001", List.of("USR013", "USR001"));
        c1.setRelatedServiceId("SRV001");
        c1.setUpdatedAt(now.minusHours(2));
        result.add(c1);

        Conversation c2 = new Conversation("CNV002", List.of("USR014", "USR003"));
        c2.setRelatedServiceId("SRV004");
        c2.setUpdatedAt(now.minusDays(1));
        result.add(c2);
        return result;
    }

    private static List<Message> buildMessages(LocalDateTime now) {
        List<Message> result = new ArrayList<>();
        LocalDateTime base1 = now.minusHours(2);
        result.add(message("MSG001", "CNV001", "USR013",
                "Halo Nadia, saya tertarik dengan jasa landing page. Apakah bisa disesuaikan dengan brand kedai kopi saya?",
                base1.minusHours(4), true));
        result.add(message("MSG002", "CNV001", "USR001",
                "Halo Andi, tentu bisa. Boleh kirimkan referensi warna dan contoh website yang Anda sukai?",
                base1.minusHours(3), true));
        result.add(message("MSG003", "CNV001", "USR013",
                "Baik, nanti saya kirimkan. Estimasi pengerjaannya berapa lama ya?",
                base1.minusHours(2), true));
        result.add(message("MSG004", "CNV001", "USR001",
                "Untuk paket Dasar sekitar 4 hari kerja setelah materi lengkap.",
                base1.minusHours(1), true));
        result.add(message("MSG005", "CNV001", "USR001",
                "Saya tunggu referensinya ya, terima kasih!",
                base1, false));

        LocalDateTime base2 = now.minusDays(1);
        result.add(message("MSG006", "CNV002", "USR014",
                "Halo Alya, saya mau pesan desain poster untuk acara komunitas. Apakah masih ada slot minggu ini?",
                base2.minusHours(3), true));
        result.add(message("MSG007", "CNV002", "USR003",
                "Halo Putri, masih ada. Acaranya kapan dan ukuran posternya berapa?",
                base2.minusHours(1), true));
        result.add(message("MSG008", "CNV002", "USR014",
                "Acaranya Sabtu depan, ukuran A3. Nanti saya kirim detail teksnya ya.",
                base2, false));
        return result;
    }

    private static Message message(
            String id, String conversationId, String senderId, String text,
            LocalDateTime createdAt, boolean read) {
        Message message = new Message(id, conversationId, senderId, text);
        message.setCreatedAt(createdAt);
        message.setRead(read);
        return message;
    }

    private static List<AppNotification> buildNotifications(LocalDateTime now) {
        List<AppNotification> result = new ArrayList<>();
        result.add(notification("NTF001", "USR013", "Pesanan menunggu review",
                "Penyedia telah mengirim hasil untuk pesanan Website Company Profile. Silakan tinjau hasilnya.",
                "orders", false, now.minusHours(1)));
        result.add(notification("NTF002", "USR013", "Pesan baru",
                "Nadia Putri mengirim pesan baru kepada Anda.", "messages", false, now.minusHours(2)));
        result.add(notification("NTF003", "USR013", "Pesanan selesai",
                "Pesanan Analisis Data Penjualan telah selesai. Berikan ulasan untuk penyedia.",
                "orders", true, now.minusHours(3)));
        result.add(notification("NTF004", "USR001", "Pesanan baru",
                "Andi Wijaya memesan Pembuatan Website Landing Page Responsif.", "orders", false, now.minusHours(4)));
        result.add(notification("NTF005", "USR001", "Pesanan menunggu konfirmasi",
                "Pesanan Pembuatan Website Landing Page Responsif menunggu konfirmasi Anda.",
                "orders", false, now.minusHours(5)));
        result.add(notification("NTF006", "USR001", "Layanan dijeda",
                "Layanan Editing Video YouTube sedang dijeda dan tidak tampil di katalog.",
                "services", true, now.minusHours(6)));
        return result;
    }

    private static AppNotification notification(
            String id, String userId, String title, String text, String link,
            boolean read, LocalDateTime createdAt) {
        AppNotification notification = new AppNotification(id, userId, title, text, link);
        notification.setRead(read);
        notification.setCreatedAt(createdAt);
        return notification;
    }
}
