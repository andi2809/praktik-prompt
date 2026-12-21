package com.kerjainaja.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import com.kerjainaja.model.CartItem;
import com.kerjainaja.model.Deliverable;
import com.kerjainaja.model.Order;
import com.kerjainaja.model.OrderEvent;
import com.kerjainaja.model.OrderStatus;
import com.kerjainaja.model.Review;
import com.kerjainaja.model.Revision;
import com.kerjainaja.model.Role;
import com.kerjainaja.model.User;

public class OrderService {
    private final AppContext ctx;

    public OrderService(AppContext ctx) {
        this.ctx = ctx;
    }

    public List<Order> ordersFor(User user) {
        List<Order> result = new ArrayList<>();
        if (user == null) {
            return result;
        }
        for (Order order : ctx.orders) {
            if (order != null
                    && (Objects.equals(order.getClientId(), user.getId())
                            || Objects.equals(order.getProviderId(), user.getId()))) {
                result.add(order);
            }
        }
        result.sort(Comparator.comparing(Order::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())));
        return result;
    }

    public List<Order> ordersForRole(User user) {
        List<Order> result = new ArrayList<>();
        if (user == null || user.getRole() == null) {
            return result;
        }
        for (Order order : ctx.orders) {
            if (order == null) {
                continue;
            }
            boolean match = user.getRole() == Role.CLIENT
                    ? Objects.equals(order.getClientId(), user.getId())
                    : Objects.equals(order.getProviderId(), user.getId());
            if (match) {
                result.add(order);
            }
        }
        result.sort(Comparator.comparing(Order::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())));
        return result;
    }

    public List<Order> checkout(User client, List<CartItem> items, String requirements, String paymentMethod) {
        if (client == null || client.getRole() != Role.CLIENT) {
            throw new IllegalArgumentException("Hanya klien yang dapat melakukan checkout.");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Keranjang masih kosong.");
        }
        String cleanRequirements = requirements == null ? "" : requirements.trim();
        if (cleanRequirements.length() < 10) {
            throw new IllegalArgumentException("Kebutuhan minimal 10 karakter.");
        }
        String cleanPayment = paymentMethod == null ? "" : paymentMethod.trim();
        if (cleanPayment.isEmpty()) {
            throw new IllegalArgumentException("Metode pembayaran wajib dipilih.");
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDate today = LocalDate.now();
        List<Order> created = new ArrayList<>();
        for (CartItem item : items) {
            if (item == null) {
                throw new IllegalArgumentException("Item keranjang tidak valid.");
            }
            Order order = new Order(ctx.uid("ORD"), client.getId(), item.getProviderId(), item.getTitle(),
                    item.getPrice(), OrderStatus.PENDING);
            order.setServiceId(item.getServiceId());
            order.setPackageName(item.getPackageName());
            order.setRequirements(cleanRequirements);
            order.setPaymentMethod(cleanPayment);
            order.setDeadline(today.plusDays(Math.max(1, item.getDelivery())));
            order.setProgress(0);
            order.setCreatedAt(now);
            order.setUpdatedAt(now);
            order.getHistory().add(new OrderEvent(OrderStatus.PENDING.label(), client.getId(), "Pesanan dibuat", now));
            ctx.orders.add(order);
            created.add(order);
            notifyUser(order.getProviderId(), "Pesanan baru",
                    "Pesanan baru untuk " + safe(order.getTitle()) + " dari " + safe(client.getName()) + ".",
                    "orders");
        }
        return created;
    }

    public List<OrderStatus> availableTransitions(Order order, User actor) {
        if (order == null || actor == null || order.getStatus() == null || actor.getRole() == null) {
            return List.of();
        }
        boolean isClient = actor.getRole() == Role.CLIENT && Objects.equals(actor.getId(), order.getClientId());
        boolean isProvider = actor.getRole() == Role.PROVIDER && Objects.equals(actor.getId(), order.getProviderId());
        if (!isClient && !isProvider) {
            return List.of();
        }
        return switch (order.getStatus()) {
            case PENDING -> isProvider
                    ? List.of(OrderStatus.ACCEPTED, OrderStatus.REJECTED)
                    : List.of(OrderStatus.CANCELLED);
            case ACCEPTED -> isProvider ? List.of(OrderStatus.IN_PROGRESS) : List.of();
            case IN_PROGRESS -> isProvider ? List.of(OrderStatus.IN_REVIEW) : List.of();
            case IN_REVIEW -> isClient
                    ? List.of(OrderStatus.COMPLETED, OrderStatus.REVISION)
                    : List.of();
            case REVISION -> isProvider ? List.of(OrderStatus.IN_PROGRESS) : List.of();
            case COMPLETED, REJECTED, CANCELLED -> List.of();
        };
    }

    public void acceptOrder(Order order, User actor) {
        transition(order, actor, OrderStatus.ACCEPTED, "Pesanan diterima oleh penyedia.");
        notifyUser(order.getClientId(), "Pesanan diterima",
                "Penyedia telah menerima pesanan " + safe(order.getTitle()) + ".", "orders");
    }

    public void rejectOrder(Order order, User actor, String reason) {
        String cleanReason = reason == null || reason.isBlank() ? "Ditolak penyedia" : reason.trim();
        transition(order, actor, OrderStatus.REJECTED, cleanReason);
        order.setRejectionReason(cleanReason);
        notifyUser(order.getClientId(), "Pesanan ditolak",
                "Pesanan " + safe(order.getTitle()) + " ditolak: " + cleanReason + ".", "orders");
    }

    public void cancelOrder(Order order, User actor) {
        transition(order, actor, OrderStatus.CANCELLED, "Pesanan dibatalkan oleh klien.");
        notifyUser(order.getProviderId(), "Pesanan dibatalkan",
                "Pesanan " + safe(order.getTitle()) + " dibatalkan oleh klien.", "orders");
    }

    public void startOrder(Order order, User actor) {
        OrderStatus previous = order == null ? null : order.getStatus();
        boolean fromRevision = previous == OrderStatus.REVISION;
        transition(order, actor, OrderStatus.IN_PROGRESS,
                fromRevision ? "Pekerjaan dilanjutkan setelah revisi." : "Pekerjaan dimulai.");
        if (fromRevision) {
            order.setProgress(25);
        }
        notifyUser(order.getClientId(), "Pesanan dikerjakan",
                "Penyedia mulai mengerjakan pesanan " + safe(order.getTitle()) + ".", "orders");
    }

    public void updateProgress(Order order, User actor, int progress) {
        if (order == null) {
            throw new IllegalArgumentException("Pesanan tidak ditemukan.");
        }
        if (actor == null || actor.getRole() != Role.PROVIDER
                || !Objects.equals(actor.getId(), order.getProviderId())) {
            throw new IllegalArgumentException("Hanya penyedia pemilik pesanan yang dapat memperbarui progres.");
        }
        if (order.getStatus() != OrderStatus.IN_PROGRESS) {
            throw new IllegalArgumentException("Progres hanya dapat diperbarui saat pesanan dalam pengerjaan.");
        }
        int clamped = Math.max(0, Math.min(100, progress));
        if (clamped < order.getProgress()) {
            throw new IllegalArgumentException("Progres tidak boleh menurun.");
        }
        LocalDateTime now = LocalDateTime.now();
        order.setProgress(clamped);
        order.setUpdatedAt(now);
        order.getHistory().add(new OrderEvent(OrderStatus.IN_PROGRESS.label(), actor.getId(),
                "Progres diperbarui menjadi " + clamped + "%.", now));
        notifyUser(order.getClientId(), "Progres pesanan diperbarui",
                "Progres pesanan " + safe(order.getTitle()) + " kini " + clamped + "%.", "orders");
    }

    public void deliverOrder(Order order, User actor, String note) {
        if (order == null) {
            throw new IllegalArgumentException("Pesanan tidak ditemukan.");
        }
        if (order.getStatus() != OrderStatus.IN_PROGRESS) {
            throw new IllegalArgumentException("Hasil hanya dapat dikirim saat pesanan dalam pengerjaan.");
        }
        String cleanNote = note == null || note.isBlank()
                ? "Hasil pekerjaan telah dikirim dan siap ditinjau."
                : note.trim();
        LocalDateTime now = LocalDateTime.now();
        transition(order, actor, OrderStatus.IN_REVIEW, "Hasil pekerjaan dikirim.");
        order.getDeliverables().add(new Deliverable("Hasil pekerjaan", cleanNote, now));
        order.setProgress(100);
        notifyUser(order.getClientId(), "Hasil pekerjaan siap ditinjau",
                "Hasil pekerjaan untuk pesanan " + safe(order.getTitle()) + " sudah dikirim.", "orders");
    }

    public void requestRevision(Order order, User actor, String note) {
        if (order == null) {
            throw new IllegalArgumentException("Pesanan tidak ditemukan.");
        }
        String cleanNote = note == null ? "" : note.trim();
        if (cleanNote.length() < 5) {
            throw new IllegalArgumentException("Catatan revisi minimal 5 karakter.");
        }
        LocalDateTime now = LocalDateTime.now();
        transition(order, actor, OrderStatus.REVISION, cleanNote);
        order.getRevisions().add(new Revision(cleanNote, now));
        notifyUser(order.getProviderId(), "Permintaan revisi",
                "Klien meminta revisi untuk pesanan " + safe(order.getTitle()) + ".", "orders");
    }

    public void completeOrder(Order order, User actor) {
        transition(order, actor, OrderStatus.COMPLETED, "Pesanan diselesaikan oleh klien.");
        notifyUser(order.getProviderId(), "Pesanan selesai",
                "Pesanan " + safe(order.getTitle()) + " telah diselesaikan oleh klien.", "orders");
    }

    public Review addReview(Order order, User actor, int rating, String comment) {
        if (order == null) {
            throw new IllegalArgumentException("Pesanan tidak ditemukan.");
        }
        if (actor == null || actor.getRole() != Role.CLIENT
                || !Objects.equals(actor.getId(), order.getClientId())) {
            throw new IllegalArgumentException("Hanya klien pemilik pesanan yang dapat memberi ulasan.");
        }
        if (order.getStatus() != OrderStatus.COMPLETED) {
            throw new IllegalArgumentException("Ulasan hanya dapat diberikan untuk pesanan yang sudah selesai.");
        }
        if (hasReview(order)) {
            throw new IllegalArgumentException("Pesanan ini sudah diberi ulasan.");
        }
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating harus antara 1 dan 5.");
        }
        String cleanComment = comment == null ? "" : comment.trim();
        if (cleanComment.length() < 10) {
            throw new IllegalArgumentException("Komentar ulasan minimal 10 karakter.");
        }
        LocalDateTime now = LocalDateTime.now();
        Review review = new Review(ctx.uid("REV"), order.getId(), order.getServiceId(), order.getProviderId(),
                order.getClientId(), rating, cleanComment);
        review.setCreatedAt(now);
        ctx.reviews.add(review);
        notifyUser(order.getProviderId(), "Ulasan baru",
                "Klien memberi ulasan " + rating + " bintang untuk pesanan " + safe(order.getTitle()) + ".",
                "orders");
        return review;
    }

    public boolean hasReview(Order order) {
        if (order == null || order.getId() == null || order.getId().isBlank()) {
            return false;
        }
        for (Review review : ctx.reviews) {
            if (review != null && order.getId().equals(review.getOrderId())) {
                return true;
            }
        }
        return false;
    }

    private void transition(Order order, User actor, OrderStatus next, String note) {
        if (order == null) {
            throw new IllegalArgumentException("Pesanan tidak ditemukan.");
        }
        if (actor == null) {
            throw new IllegalArgumentException("Pengguna tidak valid.");
        }
        boolean owner = Objects.equals(actor.getId(), order.getClientId())
                || Objects.equals(actor.getId(), order.getProviderId());
        if (!owner) {
            throw new IllegalArgumentException("Anda tidak berwenang mengubah pesanan ini.");
        }
        List<OrderStatus> allowed = availableTransitions(order, actor);
        if (next == null || !allowed.contains(next)) {
            OrderStatus current = order.getStatus();
            String target = next == null ? "" : " ke " + next.label();
            throw new IllegalArgumentException("Status pesanan " + (current == null ? "" : current.label())
                    + " tidak dapat diubah" + target + ".");
        }
        LocalDateTime now = LocalDateTime.now();
        order.setStatus(next);
        order.setUpdatedAt(now);
        order.getHistory().add(new OrderEvent(next.label(), actor.getId(), note == null ? "" : note, now));
        if (next == OrderStatus.COMPLETED) {
            order.setProgress(100);
        }
    }

    private void notifyUser(String userId, String title, String text, String link) {
        if (userId == null || userId.isBlank()) {
            return;
        }
        ctx.notificationService.create(userId, title, text, link);
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
