package com.kerjainaja.controller;

import com.kerjainaja.model.Order;
import com.kerjainaja.model.OrderStatus;
import com.kerjainaja.model.Role;
import com.kerjainaja.model.User;
import com.kerjainaja.service.AppContext;
import com.kerjainaja.util.Formatters;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.ArrayList;
import java.util.List;

public class OrdersController implements ShellAware {
    private static final String ALL_STATUS = "Semua Status";

    @FXML private VBox root;
    @FXML private Label titleLabel;
    @FXML private Label subtitleLabel;
    @FXML private ComboBox<String> statusFilter;
    @FXML private Label countLabel;
    @FXML private VBox ordersList;
    @FXML private VBox emptyBox;
    @FXML private Label emptyTitleLabel;
    @FXML private Label emptyTextLabel;

    private final AppContext ctx = AppContext.get();
    private MainController shell;

    @FXML
    private void initialize() {
        statusFilter.getItems().add(ALL_STATUS);
        for (OrderStatus status : OrderStatus.values()) {
            statusFilter.getItems().add(status.label());
        }
        statusFilter.getSelectionModel().selectFirst();
        statusFilter.valueProperty().addListener((obs, old, value) -> {
            if (shell != null) {
                renderList();
            }
        });
        ctx.currentUser.addListener((obs, old, user) -> {
            if (shell != null) {
                refresh();
            }
        });
    }

    @Override
    public void setShell(MainController shell) {
        this.shell = shell;
        refresh();
    }

    private void refresh() {
        User user = ctx.currentUser.get();
        boolean provider = user != null && user.getRole() == Role.PROVIDER;
        titleLabel.setText(provider ? "Pesanan Masuk" : "Pesanan Saya");
        subtitleLabel.setText(provider
                ? "Kelola pesanan dari klien dan perbarui progres pekerjaan."
                : "Pantau status pesanan jasa yang kamu buat.");
        renderList();
    }

    private void renderList() {
        ordersList.getChildren().clear();
        User user = ctx.currentUser.get();
        List<Order> all = new ArrayList<>();
        if (user != null) {
            try {
                List<Order> fetched = ctx.orderService.ordersForRole(user);
                if (fetched != null) {
                    all.addAll(fetched);
                }
            } catch (RuntimeException e) {
                showEmpty("Gagal memuat pesanan.", message(e));
                countLabel.setText("0 pesanan");
                if (shell != null) {
                    shell.toast(message(e), "error");
                }
                return;
            }
        }

        String filter = statusFilter.getValue();
        List<Order> filtered = new ArrayList<>();
        for (Order order : all) {
            if (order == null) {
                continue;
            }
            if (filter == null || ALL_STATUS.equals(filter)
                    || (order.getStatus() != null && filter.equals(order.getStatus().label()))) {
                filtered.add(order);
            }
        }

        countLabel.setText(filtered.size() + " pesanan");
        if (filtered.isEmpty()) {
            boolean provider = user != null && user.getRole() == Role.PROVIDER;
            if (user == null) {
                showEmpty("Belum masuk", "Masuk dulu untuk melihat pesananmu.");
            } else if (all.isEmpty()) {
                showEmpty(provider ? "Belum ada pesanan masuk." : "Belum ada pesanan.",
                        provider
                                ? "Pesanan dari klien akan muncul di sini."
                                : "Pesan jasa dari katalog untuk membuat pesanan pertamamu.");
            } else {
                showEmpty("Tidak ada pesanan dengan status ini.", "Pilih status lain untuk melihat pesanan.");
            }
            return;
        }

        ordersList.setVisible(true);
        ordersList.setManaged(true);
        emptyBox.setVisible(false);
        emptyBox.setManaged(false);
        for (Order order : filtered) {
            ordersList.getChildren().add(buildOrderCard(order, user));
        }
    }

    private void showEmpty(String title, String text) {
        ordersList.setVisible(false);
        ordersList.setManaged(false);
        emptyBox.setVisible(true);
        emptyBox.setManaged(true);
        emptyTitleLabel.setText(title);
        emptyTextLabel.setText(text);
    }

    private VBox buildOrderCard(Order order, User user) {
        VBox card = new VBox(10);
        card.getStyleClass().add("ka-card");

        boolean provider = user != null && user.getRole() == Role.PROVIDER;
        String otherId = provider ? order.getClientId() : order.getProviderId();

        Label title = new Label(safe(order.getTitle()));
        title.getStyleClass().add("ka-order-title");
        title.setWrapText(true);
        title.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(title, Priority.ALWAYS);

        Label subtitle = new Label(safe(order.getId()) + " · "
                + (provider ? "Klien: " : "Penyedia: ") + ctx.userName(otherId));
        subtitle.getStyleClass().add("ka-muted");
        Label deadline = new Label("Tenggat: " + Formatters.date(order.getDeadline()));
        deadline.getStyleClass().add("ka-muted");
        VBox info = new VBox(4, title, subtitle, deadline);
        HBox.setHgrow(info, Priority.ALWAYS);
        info.setMaxWidth(Double.MAX_VALUE);

        Label price = new Label(Formatters.currency(order.getPrice()));
        price.getStyleClass().add("ka-price");
        VBox right = new VBox(4, price, statusBadge(order.getStatus()));
        right.setAlignment(Pos.CENTER_RIGHT);

        HBox top = new HBox(12, info, right);
        top.getStyleClass().add("ka-order-row");
        top.setAlignment(Pos.CENTER_LEFT);

        int progress = Math.max(0, Math.min(100, order.getProgress()));
        ProgressBar bar = new ProgressBar(progress / 100.0);
        bar.getStyleClass().add("ka-progress");
        bar.setPrefWidth(160);
        Label percent = new Label(progress + "%");
        percent.getStyleClass().add("ka-muted");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button detailBtn = new Button("Detail & Aksi");
        detailBtn.getStyleClass().addAll("ka-btn", "ka-btn-sm");
        detailBtn.setGraphic(new FontIcon("fth-eye:14"));
        detailBtn.setOnAction(e -> OrderDetailDialog.show(
                shell == null ? null : shell.window(), order, shell, this::refresh));

        HBox bottom = new HBox(8, bar, percent, spacer, detailBtn);
        bottom.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(top, bottom);
        return card;
    }

    static Label statusBadge(OrderStatus status) {
        Label label = new Label(status == null ? "—" : status.label());
        label.getStyleClass().add("ka-badge");
        String kind = statusKind(status);
        if (!kind.isEmpty()) {
            label.getStyleClass().add("ka-badge-" + kind);
        }
        return label;
    }

    static String statusKind(OrderStatus status) {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case COMPLETED, ACCEPTED -> "success";
            case PENDING, IN_PROGRESS, REVISION -> "warning";
            case IN_REVIEW -> "info";
            case REJECTED, CANCELLED -> "error";
        };
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    private static String message(Throwable error) {
        if (error == null || error.getMessage() == null || error.getMessage().isBlank()) {
            return "Terjadi kesalahan.";
        }
        return error.getMessage();
    }
}
