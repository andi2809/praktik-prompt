package com.kerjainaja.controller;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import com.kerjainaja.model.Order;
import com.kerjainaja.model.OrderStatus;
import com.kerjainaja.model.Product;
import com.kerjainaja.model.Project;
import com.kerjainaja.model.ProjectStatus;
import com.kerjainaja.model.Role;
import com.kerjainaja.model.ServiceStatus;
import com.kerjainaja.model.User;
import com.kerjainaja.service.AppContext;
import com.kerjainaja.util.Formatters;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.javafx.FontIcon;

public class DashboardController implements ShellAware {
    private static final DateTimeFormatter MONTH_FORMAT =
            DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("id-ID"));
    private static final int RECENT_ORDER_LIMIT = 5;
    private static final int MONTHLY_LIMIT = 4;

    @FXML private Label greetingLabel;
    @FXML private Label roleSubtitleLabel;
    @FXML private HBox metricRow;
    @FXML private Button ordersActionBtn;
    @FXML private Button projectsActionBtn;
    @FXML private Button servicesActionBtn;
    @FXML private VBox earningsSection;
    @FXML private VBox earningsBox;
    @FXML private VBox recentOrdersBox;
    @FXML private VBox projectsSection;
    @FXML private VBox projectsBox;

    private final AppContext ctx = AppContext.get();
    private MainController shell;
    private boolean userListenerAttached;

    @Override
    public void setShell(MainController shell) {
        this.shell = shell;
        if (!userListenerAttached) {
            ctx.currentUser.addListener((obs, oldUser, newUser) -> {
                if (this.shell != null) {
                    refresh();
                }
            });
            userListenerAttached = true;
        }
        refresh();
    }

    private User currentUser() {
        return shell != null ? shell.currentUser() : ctx.currentUser.get();
    }

    private void refresh() {
        User user = currentUser();
        if (user == null) {
            greetingLabel.setText("Halo");
            roleSubtitleLabel.setText("Masuk untuk melihat dasbor dan aktivitasmu.");
            metricRow.getChildren().clear();
            recentOrdersBox.getChildren().clear();
            earningsSection.setVisible(false);
            earningsSection.setManaged(false);
            earningsBox.getChildren().clear();
            projectsSection.setVisible(false);
            projectsSection.setManaged(false);
            projectsBox.getChildren().clear();
            return;
        }
        boolean provider = user.getRole() == Role.PROVIDER;
        String name = user.getName() == null || user.getName().isBlank() ? "Pengguna" : user.firstName();
        greetingLabel.setText("Halo, " + name);
        roleSubtitleLabel.setText(provider
                ? "Kelola layanan, pesanan masuk, dan pendapatanmu di satu tempat."
                : "Pantau pesanan dan proyekmu di satu tempat.");

        ordersActionBtn.setText(provider ? "Pesanan Masuk" : "Pesanan Saya");
        toggle(servicesActionBtn, provider);
        toggle(projectsActionBtn, !provider);
        toggle(projectsSection, !provider);
        toggle(earningsSection, provider);

        List<Order> orders = ctx.orderService.ordersForRole(user);
        if (provider) {
            renderProviderMetrics(user, orders);
            renderEarnings(orders);
        } else {
            renderClientMetrics(user, orders);
            renderProjects(user);
        }
        renderRecentOrders(user, orders);
    }

    // ---------- Metrics ----------

    private void renderClientMetrics(User user, List<Order> orders) {
        int active = 0;
        int pending = 0;
        int completed = 0;
        for (Order order : orders) {
            OrderStatus status = order.getStatus();
            if (isNonTerminal(status)) {
                active++;
            }
            if (status == OrderStatus.PENDING) {
                pending++;
            }
            if (status == OrderStatus.COMPLETED) {
                completed++;
            }
        }
        BigDecimal spend = BigDecimal.ZERO;
        for (Order order : ctx.orders) {
            if (order != null && user.getId().equals(order.getClientId()) && order.getPrice() != null) {
                spend = spend.add(order.getPrice());
            }
        }
        metricRow.getChildren().setAll(
                metricCard(String.valueOf(active), "Pesanan Aktif"),
                metricCard(String.valueOf(pending), "Menunggu Konfirmasi"),
                metricCard(String.valueOf(completed), "Selesai"),
                metricCard(Formatters.currency(spend), "Total Belanja"));
    }

    private void renderProviderMetrics(User user, List<Order> orders) {
        int activeServices = 0;
        for (Product product : ctx.catalog.productsByProvider(user.getId())) {
            if (product != null && product.getStatus() == ServiceStatus.ACTIVE) {
                activeServices++;
            }
        }
        int inProgress = 0;
        BigDecimal earnings = BigDecimal.ZERO;
        for (Order order : orders) {
            OrderStatus status = order.getStatus();
            if (status == OrderStatus.ACCEPTED || status == OrderStatus.IN_PROGRESS
                    || status == OrderStatus.IN_REVIEW || status == OrderStatus.REVISION) {
                inProgress++;
            }
            if (status == OrderStatus.COMPLETED && order.getPrice() != null) {
                earnings = earnings.add(order.getPrice());
            }
        }
        metricRow.getChildren().setAll(
                metricCard(String.valueOf(activeServices), "Jasa Aktif"),
                metricCard(String.valueOf(orders.size()), "Pesanan Masuk"),
                metricCard(String.valueOf(inProgress), "Sedang Dikerjakan"),
                metricCard(Formatters.currency(earnings), "Pendapatan"));
    }

    private void renderEarnings(List<Order> orders) {
        BigDecimal totalCompleted = BigDecimal.ZERO;
        BigDecimal potentialActive = BigDecimal.ZERO;
        int completedCount = 0;
        Map<YearMonth, BigDecimal> monthly = new TreeMap<>(Comparator.reverseOrder());
        for (Order order : orders) {
            if (order == null) {
                continue;
            }
            BigDecimal price = order.getPrice() == null ? BigDecimal.ZERO : order.getPrice();
            OrderStatus status = order.getStatus();
            if (status == OrderStatus.COMPLETED) {
                totalCompleted = totalCompleted.add(price);
                completedCount++;
                if (order.getCreatedAt() != null) {
                    monthly.merge(YearMonth.from(order.getCreatedAt()), price, BigDecimal::add);
                }
            } else if (isNonTerminal(status)) {
                potentialActive = potentialActive.add(price);
            }
        }

        HBox summary = new HBox(14);
        summary.getStyleClass().add("ka-metric-row");
        summary.getChildren().addAll(
                metricCard(Formatters.currency(totalCompleted), "Total Pendapatan Selesai"),
                metricCard(Formatters.currency(potentialActive), "Potensi Pesanan Aktif"),
                metricCard(String.valueOf(completedCount), "Pesanan Selesai"));

        VBox monthlyCard = new VBox(8);
        monthlyCard.getStyleClass().add("ka-card");
        Label monthlyTitle = new Label("Ringkasan Bulanan");
        monthlyTitle.getStyleClass().add("ka-field-label");
        monthlyCard.getChildren().add(monthlyTitle);

        if (monthly.isEmpty()) {
            Label empty = new Label("Belum ada pendapatan dari pesanan selesai.");
            empty.getStyleClass().add("ka-muted");
            empty.setWrapText(true);
            monthlyCard.getChildren().add(empty);
        } else {
            int shown = 0;
            for (Map.Entry<YearMonth, BigDecimal> entry : monthly.entrySet()) {
                if (shown >= MONTHLY_LIMIT) {
                    break;
                }
                Label month = new Label(entry.getKey().format(MONTH_FORMAT));
                month.getStyleClass().add("ka-secondary");
                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);
                Label total = new Label(Formatters.currency(entry.getValue()));
                total.getStyleClass().add("ka-price");
                HBox row = new HBox(8, month, spacer, total);
                row.setAlignment(Pos.CENTER_LEFT);
                monthlyCard.getChildren().add(row);
                shown++;
            }
        }

        earningsBox.getChildren().setAll(summary, monthlyCard);
    }

    // ---------- Recent orders ----------

    private void renderRecentOrders(User user, List<Order> orders) {
        recentOrdersBox.getChildren().clear();
        boolean provider = user.getRole() == Role.PROVIDER;
        if (orders.isEmpty()) {
            recentOrdersBox.getChildren().add(emptyOrdersState(provider));
            return;
        }
        int shown = 0;
        for (Order order : orders) {
            if (order == null) {
                continue;
            }
            if (shown >= RECENT_ORDER_LIMIT) {
                break;
            }
            recentOrdersBox.getChildren().add(orderRow(user, order));
            shown++;
        }
    }

    private VBox emptyOrdersState(boolean provider) {
        VBox empty = new VBox(8);
        empty.getStyleClass().add("ka-empty");
        FontIcon icon = new FontIcon("fth-inbox:28");
        icon.setStyle("-fx-icon-color: -muted;");
        Label title = new Label("Belum ada pesanan");
        title.getStyleClass().add("ka-empty-title");
        Label text = new Label(provider
                ? "Pesanan masuk dari klien akan muncul di sini."
                : "Jelajahi jasa lalu buat pesanan pertamamu.");
        text.getStyleClass().add("ka-empty-text");
        text.setWrapText(true);
        empty.getChildren().addAll(icon, title, text);
        return empty;
    }

    private HBox orderRow(User user, Order order) {
        boolean provider = user.getRole() == Role.PROVIDER;
        String titleText = order.getTitle() == null || order.getTitle().isBlank() ? "Pesanan tanpa judul" : order.getTitle();
        Label title = new Label(titleText);
        title.getStyleClass().add("ka-order-title");
        title.setWrapText(true);

        String counterpartId = provider ? order.getClientId() : order.getProviderId();
        Label meta = new Label("#" + safe(order.getId()) + " · " + Formatters.dateTime(order.getCreatedAt())
                + " · " + ctx.userName(counterpartId));
        meta.getStyleClass().add("ka-muted");

        VBox info = new VBox(2, title, meta);
        info.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(info, Priority.ALWAYS);

        Label price = new Label(Formatters.currency(order.getPrice()));
        price.getStyleClass().add("ka-price");

        OrderStatus status = order.getStatus();
        Label badge = new Label(status == null ? "—" : status.label());
        badge.getStyleClass().add("ka-badge");
        String variant = orderBadgeVariant(status);
        if (!variant.isEmpty()) {
            badge.getStyleClass().add(variant);
        }

        Button detail = new Button("Detail");
        detail.getStyleClass().addAll("ka-btn", "ka-btn-sm");
        detail.setOnAction(e -> OrderDetailDialog.show(
                shell == null ? null : shell.window(), order, shell, this::refresh));

        HBox row = new HBox(12, info, price, badge, detail);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().addAll("ka-card", "ka-order-row");
        return row;
    }

    private static String orderBadgeVariant(OrderStatus status) {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case PENDING, REVISION -> "ka-badge-warning";
            case ACCEPTED, IN_PROGRESS, IN_REVIEW -> "ka-badge-info";
            case COMPLETED -> "ka-badge-success";
            case REJECTED, CANCELLED -> "ka-badge-error";
        };
    }

    // ---------- Client projects ----------

    private void renderProjects(User user) {
        projectsBox.getChildren().clear();
        List<Project> projects = new ArrayList<>();
        int open = 0;
        for (Project project : ctx.projects) {
            if (project != null && user.getId().equals(project.getClientId())) {
                projects.add(project);
                if (project.getStatus() == ProjectStatus.OPEN) {
                    open++;
                }
            }
        }
        if (projects.isEmpty()) {
            Label text = new Label("Belum ada proyek. Buat proyek pertamamu agar penyedia dapat mengirim proposal.");
            text.getStyleClass().add("ka-muted");
            text.setWrapText(true);
            HBox.setHgrow(text, Priority.ALWAYS);
            Button create = new Button("Buat Proyek");
            create.getStyleClass().addAll("ka-btn", "ka-btn-sm");
            create.setOnAction(e -> handleProjects());
            HBox row = new HBox(12, text, create);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().addAll("ka-card", "ka-order-row");
            projectsBox.getChildren().add(row);
            return;
        }
        Label title = new Label(open + " proyek terbuka");
        title.getStyleClass().add("ka-order-title");
        Label meta = new Label("Total " + projects.size() + " proyek · " + (projects.size() - open) + " ditutup");
        meta.getStyleClass().add("ka-muted");
        VBox info = new VBox(2, title, meta);
        info.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(info, Priority.ALWAYS);
        Button manage = new Button("Kelola Proyek");
        manage.getStyleClass().addAll("ka-btn", "ka-btn-sm");
        manage.setOnAction(e -> handleProjects());
        HBox row = new HBox(12, info, manage);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().addAll("ka-card", "ka-order-row");
        projectsBox.getChildren().add(row);
    }

    // ---------- Helpers ----------

    private VBox metricCard(String value, String label) {
        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("ka-metric-value");
        Label labelNode = new Label(label);
        labelNode.getStyleClass().add("ka-metric-label");
        VBox card = new VBox(4, valueLabel, labelNode);
        card.getStyleClass().add("ka-metric-card");
        card.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private static boolean isNonTerminal(OrderStatus status) {
        return status != null
                && status != OrderStatus.COMPLETED
                && status != OrderStatus.REJECTED
                && status != OrderStatus.CANCELLED;
    }

    private static void toggle(javafx.scene.Node node, boolean visible) {
        if (node == null) {
            return;
        }
        node.setVisible(visible);
        node.setManaged(visible);
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    // ---------- Actions ----------

    @FXML
    private void handleSettings() {
        if (shell != null) {
            shell.navigateSettings();
        }
    }

    @FXML
    private void handleCatalog() {
        if (shell != null) {
            shell.navigateCatalog();
        }
    }

    @FXML
    private void handleOrders() {
        if (shell != null) {
            shell.navigateOrders();
        }
    }

    @FXML
    private void handleProjects() {
        if (shell != null) {
            shell.navigateProjects();
        }
    }

    @FXML
    private void handleServices() {
        if (shell != null) {
            shell.navigateServices();
        }
    }
}
