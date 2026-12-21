package com.kerjainaja.service;

import com.kerjainaja.model.AppNotification;
import com.kerjainaja.model.CartItem;
import com.kerjainaja.model.Conversation;
import com.kerjainaja.model.Order;
import com.kerjainaja.model.OrderStatus;
import com.kerjainaja.model.Product;
import com.kerjainaja.model.Project;
import com.kerjainaja.model.Proposal;
import com.kerjainaja.model.Role;
import com.kerjainaja.model.SavedType;
import com.kerjainaja.model.ServiceStatus;
import com.kerjainaja.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ServiceSmokeTest {
    private AppContext ctx;

    @BeforeEach
    void setUp() {
        ctx = AppContext.get();
        ctx.resetDemoData();
    }

    @Test
    void seedDataIsComplete() {
        assertEquals(15, ctx.users.size());
        assertEquals(22, ctx.products.size());
        assertEquals(6, ctx.projects.size());
        assertEquals(10, ctx.orders.size());
        assertEquals(6, ctx.proposals.size());
        assertEquals(8, ctx.reviews.size());
        assertEquals(2, ctx.conversations.size());
        assertEquals(8, ctx.messages.size());
        assertEquals(6, ctx.notifications.size());
        assertEquals(10, AppContext.CATEGORIES.size());
    }

    @Test
    void authLoginRegisterLogout() {
        User client = ctx.auth.login("client@kerjainaja.demo", "Demo1234");
        assertEquals(Role.CLIENT, client.getRole());
        assertEquals("USR013", client.getId());
        assertSame(client, ctx.currentUser.get());

        assertThrows(IllegalArgumentException.class,
                () -> ctx.auth.login("client@kerjainaja.demo", "salah"));
        ctx.auth.logout();
        assertNull(ctx.currentUser.get());

        User provider = ctx.auth.login("PROVIDER@kerjainaja.demo", "Demo1234");
        assertEquals(Role.PROVIDER, provider.getRole());
        ctx.auth.logout();

        User created = ctx.auth.register("Budi Santoso", "budi@example.com", "rahasia123", Role.CLIENT);
        assertFalse(created.isOnboardingComplete());
        assertSame(created, ctx.currentUser.get());
        assertThrows(IllegalArgumentException.class,
                () -> ctx.auth.register("Budi Lain", "budi@example.com", "rahasia123", Role.CLIENT));
        assertThrows(IllegalArgumentException.class,
                () -> ctx.auth.register("X", "bukan-email", "123", Role.CLIENT));
    }

    @Test
    void cartCalculatesTotalsAndQuantity() {
        Product product = ctx.productById("SRV001");
        assertNotNull(product);
        ctx.cart.add(product, product.firstPackage());
        assertEquals(1, ctx.cart.getCount());
        assertEquals(0, ctx.cart.getTotal().compareTo(product.firstPackage().getPrice()));

        ctx.cart.add(product, product.firstPackage());
        assertEquals(2, ctx.cart.getCount());
        assertEquals(0, ctx.cart.getTotal().compareTo(product.firstPackage().getPrice().multiply(BigDecimal.valueOf(2))));

        CartItem item = ctx.cart.getItems().get(0);
        ctx.cart.setQuantity(item, 1);
        assertEquals(1, ctx.cart.getCount());
        ctx.cart.setQuantity(item, 0);
        assertTrue(ctx.cart.getItems().isEmpty());
        assertEquals(0, ctx.cart.getTotal().compareTo(BigDecimal.ZERO));
    }

    @Test
    void catalogFilteringRatingAndSaved() {
        List<Product> active = ctx.catalog.activeProducts();
        assertEquals(21, active.size());
        assertTrue(active.stream().noneMatch(p -> p.getStatus() == ServiceStatus.PAUSED));

        List<Product> design = ctx.catalog.filterProducts("", "Desain Grafis", "");
        assertEquals(2, design.size());
        List<Product> logo = ctx.catalog.filterProducts("logo", "", "");
        assertTrue(logo.stream().anyMatch(p -> p.getId().equals("SRV003")));
        List<Product> cheapest = ctx.catalog.filterProducts("", "", "Harga terendah");
        assertTrue(cheapest.get(0).getPrice().compareTo(cheapest.get(cheapest.size() - 1).getPrice()) <= 0);

        assertTrue(ctx.catalog.reviewCount("SRV001") >= 1);
        assertTrue(ctx.catalog.averageRating("SRV001") > 0);
        assertEquals(0, ctx.catalog.averageRating("SRV021"), 0.001);

        assertFalse(ctx.catalog.isSaved("USR013", SavedType.SERVICE, "SRV001"));
        ctx.catalog.toggleSaved("USR013", SavedType.SERVICE, "SRV001");
        assertTrue(ctx.catalog.isSaved("USR013", SavedType.SERVICE, "SRV001"));
        assertEquals(1, ctx.catalog.savedFor("USR013", SavedType.SERVICE).size());
        ctx.catalog.toggleSaved("USR013", SavedType.SERVICE, "SRV001");
        assertFalse(ctx.catalog.isSaved("USR013", SavedType.SERVICE, "SRV001"));
    }

    @Test
    void checkoutAndFullOrderLifecycle() {
        User client = ctx.auth.login("client@kerjainaja.demo", "Demo1234");
        Product product = ctx.productById("SRV001");
        ctx.cart.add(product, product.firstPackage());

        assertThrows(IllegalArgumentException.class,
                () -> ctx.orderService.checkout(client, ctx.cart.getItems(), "pendek", "Transfer Bank"));

        List<Order> created = ctx.orderService.checkout(client, ctx.cart.getItems(),
                "Butuh company profile lengkap untuk bisnis kami.", "Transfer Bank");
        assertEquals(1, created.size());
        Order order = created.get(0);
        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertEquals(client.getId(), order.getClientId());
        assertEquals(product.getProviderId(), order.getProviderId());
        assertTrue(ctx.notificationService.unreadCount(ctx.userById(product.getProviderId())) > 0);

        ctx.cart.clear();
        ctx.auth.logout();
        User provider = ctx.auth.login("provider@kerjainaja.demo", "Demo1234");
        assertTrue(ctx.orderService.availableTransitions(order, provider).contains(OrderStatus.ACCEPTED));
        assertFalse(ctx.orderService.availableTransitions(order, client).contains(OrderStatus.REJECTED));

        ctx.orderService.acceptOrder(order, provider);
        assertEquals(OrderStatus.ACCEPTED, order.getStatus());
        assertThrows(IllegalArgumentException.class, () -> ctx.orderService.acceptOrder(order, provider));

        ctx.orderService.startOrder(order, provider);
        assertEquals(OrderStatus.IN_PROGRESS, order.getStatus());
        ctx.orderService.updateProgress(order, provider, 55);
        assertEquals(55, order.getProgress());
        assertThrows(IllegalArgumentException.class, () -> ctx.orderService.updateProgress(order, provider, 20));
        ctx.orderService.deliverOrder(order, provider, "Hasil siap ditinjau.");
        assertEquals(OrderStatus.IN_REVIEW, order.getStatus());
        assertEquals(100, order.getProgress());

        ctx.auth.logout();
        ctx.auth.login("client@kerjainaja.demo", "Demo1234");
        assertThrows(IllegalArgumentException.class, () -> ctx.orderService.completeOrder(order, provider));
        ctx.orderService.requestRevision(order, client, "Mohon perbaiki halaman kontak.");
        assertEquals(OrderStatus.REVISION, order.getStatus());

        ctx.auth.logout();
        ctx.auth.login("provider@kerjainaja.demo", "Demo1234");
        ctx.orderService.startOrder(order, provider);
        assertEquals(OrderStatus.IN_PROGRESS, order.getStatus());
        ctx.orderService.deliverOrder(order, provider, "Revisi selesai.");
        ctx.auth.logout();
        ctx.auth.login("client@kerjainaja.demo", "Demo1234");
        ctx.orderService.completeOrder(order, client);
        assertEquals(OrderStatus.COMPLETED, order.getStatus());
        assertFalse(ctx.orderService.hasReview(order));
        ctx.orderService.addReview(order, client, 5, "Hasil bekerja sangat baik dan tepat waktu.");
        assertTrue(ctx.orderService.hasReview(order));
        assertThrows(IllegalArgumentException.class,
                () -> ctx.orderService.addReview(order, client, 5, "Ulasan kedua tidak boleh ditambahkan."));
    }

    @Test
    void providerRejectAndClientCancelFlow() {
        User client = ctx.auth.login("client@kerjainaja.demo", "Demo1234");
        Product product = ctx.productById("SRV001");
        ctx.cart.add(product, product.firstPackage());
        Order order1 = ctx.orderService.checkout(client, ctx.cart.getItems(),
                "Butuh logo untuk UMKM kami yang baru.", "E-Wallet").get(0);
        ctx.cart.clear();
        Order order2 = ctx.orderService.checkout(client, List.of(
                new CartItem(product, product.firstPackage())),
                "Butuh logo kedua untuk cabang kami.", "E-Wallet").get(0);
        ctx.cart.clear();

        ctx.orderService.cancelOrder(order2, client);
        assertEquals(OrderStatus.CANCELLED, order2.getStatus());

        ctx.auth.logout();
        User provider = ctx.auth.login("provider@kerjainaja.demo", "Demo1234");
        ctx.orderService.rejectOrder(order1, provider, "Sedang penuh");
        assertEquals(OrderStatus.REJECTED, order1.getStatus());
        assertEquals("Sedang penuh", order1.getRejectionReason());
    }

    @Test
    void projectAndProposalWorkflow() {
        User client = ctx.auth.login("client@kerjainaja.demo", "Demo1234");
        Project project = ctx.projectService.createProject(client, "Landing page profil kampus kami",
                "Pemrograman & IT", "Kami membutuhkan landing page profil kampus yang responsif dan mudah dikelola.",
                new BigDecimal("2000000"), LocalDate.now().plusDays(21), List.of("HTML", "CSS"));
        assertEquals("USR013", project.getClientId());
        assertTrue(ctx.projectService.openProjects("kampus", "Pemrograman & IT").stream()
                .anyMatch(p -> p.getId().equals(project.getId())));

        ctx.auth.logout();
        User provider = ctx.auth.login("provider@kerjainaja.demo", "Demo1234");
        Proposal proposal = ctx.projectService.submitProposal(provider, project,
                new BigDecimal("1900000"), 10, "Saya berpengalaman membangun landing page kampus.");
        assertThrows(IllegalArgumentException.class,
                () -> ctx.projectService.submitProposal(provider, project,
                        new BigDecimal("1800000"), 9, "Pengajuan kedua seharusnya ditolak."));
        assertTrue(ctx.projectService.hasProposed(project, provider));

        ctx.auth.logout();
        ctx.auth.login("client@kerjainaja.demo", "Demo1234");
        Order order = ctx.projectService.acceptProposal(client, proposal);
        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertEquals(project.getId(), order.getProjectId());
        assertEquals(proposal.getId(), order.getProposalId());
        assertEquals(com.kerjainaja.model.ProjectStatus.CLOSED, project.getStatus());
        assertEquals(com.kerjainaja.model.ProposalStatus.ACCEPTED, proposal.getStatus());
    }

    @Test
    void messagingAndNotifications() {
        User client = ctx.auth.login("client@kerjainaja.demo", "Demo1234");
        User provider = ctx.userById("USR001");
        Conversation conversation = ctx.messagingService.openConversation(client, provider.getId(), "SRV001");
        assertNotNull(conversation);
        int before = ctx.messagingService.messagesFor(conversation).size();
        ctx.messagingService.sendMessage(conversation, client, "Halo, saya tertarik dengan jasa ini.");
        assertEquals(before + 1, ctx.messagingService.messagesFor(conversation).size());
        assertThrows(IllegalArgumentException.class,
                () -> ctx.messagingService.sendMessage(conversation, client, "   "));

        ctx.auth.logout();
        ctx.auth.login("provider@kerjainaja.demo", "Demo1234");
        assertTrue(ctx.messagingService.unreadMessageCount(provider) > 0);
        ctx.messagingService.markRead(conversation, provider);
        assertFalse(ctx.messagingService.messagesFor(conversation).stream()
                .anyMatch(m -> !m.getSenderId().equals(provider.getId()) && !m.isRead()));

        List<AppNotification> notifications = ctx.notificationService.notificationsFor(provider);
        assertFalse(notifications.isEmpty());
        int unreadBefore = ctx.notificationService.unreadCount(provider);
        assertTrue(unreadBefore > 0);
        ctx.notificationService.markAllRead(provider);
        assertEquals(0, ctx.notificationService.unreadCount(provider));
    }

    @Test
    void providerServiceCrudAndStatusTransitions() {
        User provider = ctx.auth.login("provider@kerjainaja.demo", "Demo1234");
        Product created = ctx.productService.createProduct(provider, "Desain Feed Instagram Premium",
                "Desain Grafis", "Paket desain feed untuk kebutuhan promosi.",
                "Paket lengkap berisi desain feed, caption, dan panduan visual.", new BigDecimal("350000"), 4,
                "", List.of("Desain", "Instagram"));
        assertEquals(ServiceStatus.ACTIVE, created.getStatus());
        assertEquals(3, created.getPackages().size());
        assertEquals("350000", created.getPrice().toPlainString());

        ctx.productService.setStatus(provider, created, ServiceStatus.PAUSED);
        assertEquals(ServiceStatus.PAUSED, created.getStatus());
        ctx.productService.setStatus(provider, created, ServiceStatus.ACTIVE);
        assertEquals(ServiceStatus.ACTIVE, created.getStatus());
        ctx.productService.setStatus(provider, created, ServiceStatus.ARCHIVED);
        assertEquals(ServiceStatus.ARCHIVED, created.getStatus());
        assertThrows(RuntimeException.class,
                () -> ctx.productService.setStatus(provider, created, ServiceStatus.ACTIVE));

        User otherProvider = ctx.userById("USR002");
        Product foreign = ctx.productById("SRV001");
        assertThrows(RuntimeException.class,
                () -> ctx.productService.setStatus(otherProvider, foreign, ServiceStatus.PAUSED));
    }

    @Test
    void resetDemoDataRestoresSeedState() {
        ctx.auth.login("client@kerjainaja.demo", "Demo1234");
        Product product = ctx.productById("SRV001");
        ctx.cart.add(product, product.firstPackage());
        ctx.catalog.toggleSaved("USR013", SavedType.SERVICE, "SRV001");
        ctx.orderService.checkout(ctx.currentUser.get(), ctx.cart.getItems(),
                "Kebutuhan proyek untuk pengujian reset data.", "Transfer Bank");

        ctx.resetDemoData();
        assertNull(ctx.currentUser.get());
        assertTrue(ctx.cart.getItems().isEmpty());
        assertEquals(10, ctx.orders.size());
        assertTrue(ctx.savedItems.isEmpty());
    }
}
