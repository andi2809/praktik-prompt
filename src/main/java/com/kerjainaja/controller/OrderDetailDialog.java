package com.kerjainaja.controller;

import com.kerjainaja.MainApp;
import com.kerjainaja.model.Deliverable;
import com.kerjainaja.model.Order;
import com.kerjainaja.model.OrderEvent;
import com.kerjainaja.model.OrderStatus;
import com.kerjainaja.model.Revision;
import com.kerjainaja.model.Role;
import com.kerjainaja.model.User;
import com.kerjainaja.service.AppContext;
import com.kerjainaja.util.Formatters;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.StringConverter;
import org.kordamp.ikonli.javafx.FontIcon;

import java.net.URL;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

public final class OrderDetailDialog {
    private static final String UPDATED_MESSAGE = "Status pesanan diperbarui.";

    private OrderDetailDialog() {
    }

    public static void show(Window owner, Order order, MainController shell, Runnable onChanged) {
        if (order == null) {
            return;
        }
        AppContext ctx = AppContext.get();
        User user = ctx.currentUser.get();

        Stage stage = new Stage();
        stage.setTitle("Detail Pesanan — KerjainAja");
        if (owner != null) {
            stage.initOwner(owner);
        }
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setMinWidth(560);
        stage.setMinHeight(480);

        VBox content = new VBox();
        content.getStyleClass().add("ka-page");
        content.setStyle("-fx-padding: 24; -fx-spacing: 14;");
        content.setFillWidth(true);

        content.getChildren().add(buildHeader(order));
        content.getChildren().add(buildInfo(ctx, order));
        content.getChildren().add(buildProgress(order));
        content.getChildren().add(buildTimeline(ctx, order));

        VBox deliverables = buildDeliverables(order);
        if (deliverables != null) {
            content.getChildren().add(deliverables);
        }
        VBox revisions = buildRevisions(order);
        if (revisions != null) {
            content.getChildren().add(revisions);
        }
        String rejection = order.getRejectionReason();
        if (notBlank(rejection)) {
            VBox rejectionBox = new VBox(4);
            rejectionBox.getStyleClass().add("ka-list-card");
            rejectionBox.getChildren().addAll(
                    label("Alasan Penolakan", "ka-field-label"),
                    wrapped(rejection, "ka-error"));
            content.getChildren().add(rejectionBox);
        }

        FlowPane actions = buildActions(stage, order, user, shell, ctx, onChanged);
        if (!actions.getChildren().isEmpty()) {
            content.getChildren().add(actions);
        }

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("ka-scroll");

        Scene scene = new Scene(scroll, 760, 700);
        URL css = MainApp.class.getResource("/css/kerjainaja.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }
        stage.setScene(scene);
        stage.showAndWait();
    }

    // ---------- Content builders ----------

    private static VBox buildHeader(Order order) {
        VBox box = new VBox(6);
        String id = safe(order.getId());
        box.getChildren().add(label(id.isBlank() ? "PESANAN" : "PESANAN · " + id, "ka-eyebrow"));
        Label title = wrapped(safe(order.getTitle()), "ka-h2");
        HBox.setHgrow(title, Priority.ALWAYS);
        title.setMaxWidth(Double.MAX_VALUE);
        HBox titleRow = new HBox(10, title);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox metaRow = new HBox(10, OrdersController.statusBadge(order.getStatus()), spacer,
                label(Formatters.currency(order.getPrice()), "ka-price-lg"));
        metaRow.setAlignment(Pos.CENTER_LEFT);
        box.getChildren().addAll(titleRow, metaRow);
        return box;
    }

    private static VBox buildInfo(AppContext ctx, Order order) {
        VBox box = new VBox(8);
        box.getStyleClass().add("ka-list-card");
        box.getChildren().addAll(
                infoRow("Klien", ctx.userName(order.getClientId())),
                infoRow("Penyedia", ctx.userName(order.getProviderId())),
                infoRow("Paket", blankToDash(order.getPackageName())),
                infoRow("Tenggat", Formatters.date(order.getDeadline())),
                infoRow("Metode Pembayaran", blankToDash(order.getPaymentMethod())),
                infoRow("Kebutuhan", blankToDash(order.getRequirements())));
        return box;
    }

    private static HBox infoRow(String key, String value) {
        Label keyLabel = label(key, "ka-muted");
        keyLabel.setMinWidth(140);
        keyLabel.setPrefWidth(140);
        Label valueLabel = wrapped(value, "ka-secondary");
        HBox.setHgrow(valueLabel, Priority.ALWAYS);
        valueLabel.setMaxWidth(Double.MAX_VALUE);
        HBox row = new HBox(10, keyLabel, valueLabel);
        row.setAlignment(Pos.TOP_LEFT);
        return row;
    }

    private static VBox buildProgress(Order order) {
        int progress = Math.max(0, Math.min(100, order.getProgress()));
        ProgressBar bar = new ProgressBar(progress / 100.0);
        bar.getStyleClass().add("ka-progress");
        bar.setPrefWidth(420);
        HBox row = new HBox(10, bar, label(progress + "% selesai", "ka-muted"));
        row.setAlignment(Pos.CENTER_LEFT);
        return new VBox(6, label("Progres Pengerjaan", "ka-field-label"), row);
    }

    private static VBox buildTimeline(AppContext ctx, Order order) {
        VBox box = new VBox(8);
        box.getChildren().add(label("Riwayat Pesanan", "ka-h3"));
        List<OrderEvent> history = order.getHistory();
        if (history == null || history.isEmpty()) {
            box.getChildren().add(label("Belum ada riwayat.", "ka-muted"));
            return box;
        }
        for (OrderEvent event : history) {
            if (event == null) {
                continue;
            }
            VBox item = new VBox(2);
            item.getStyleClass().add("ka-timeline-item");
            HBox top = new HBox(8,
                    label(blankToDash(event.getStatus()), "ka-field-label"),
                    label(Formatters.dateTime(event.getAt()), "ka-muted"));
            top.setAlignment(Pos.CENTER_LEFT);
            item.getChildren().add(top);
            if (notBlank(event.getActorId())) {
                item.getChildren().add(label("oleh " + ctx.userName(event.getActorId()), "ka-muted"));
            }
            if (notBlank(event.getNote())) {
                item.getChildren().add(wrapped(event.getNote(), "ka-secondary"));
            }
            box.getChildren().add(item);
        }
        return box;
    }

    private static VBox buildDeliverables(Order order) {
        List<Deliverable> deliverables = order.getDeliverables();
        if (deliverables == null || deliverables.isEmpty()) {
            return null;
        }
        VBox box = new VBox(8);
        box.getChildren().add(label("Hasil Pekerjaan", "ka-h3"));
        for (Deliverable deliverable : deliverables) {
            if (deliverable == null) {
                continue;
            }
            VBox item = new VBox(3);
            item.getStyleClass().add("ka-list-card");
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            HBox top = new HBox(8, label(blankToDash(deliverable.getName()), "ka-field-label"),
                    spacer, label(Formatters.dateTime(deliverable.getCreatedAt()), "ka-muted"));
            top.setAlignment(Pos.CENTER_LEFT);
            item.getChildren().add(top);
            if (notBlank(deliverable.getNote())) {
                item.getChildren().add(wrapped(deliverable.getNote(), "ka-secondary"));
            }
            box.getChildren().add(item);
        }
        return box;
    }

    private static VBox buildRevisions(Order order) {
        List<Revision> revisions = order.getRevisions();
        if (revisions == null || revisions.isEmpty()) {
            return null;
        }
        VBox box = new VBox(8);
        box.getChildren().add(label("Revisi", "ka-h3"));
        for (Revision revision : revisions) {
            if (revision == null) {
                continue;
            }
            VBox item = new VBox(3);
            item.getStyleClass().add("ka-list-card");
            item.getChildren().addAll(
                    label(Formatters.dateTime(revision.getCreatedAt()), "ka-muted"),
                    wrapped(blankToDash(revision.getNote()), "ka-secondary"));
            box.getChildren().add(item);
        }
        return box;
    }

    // ---------- Actions ----------

    private static FlowPane buildActions(Stage stage, Order order, User user, MainController shell,
                                         AppContext ctx, Runnable onChanged) {
        FlowPane pane = new FlowPane(8, 8);
        pane.setAlignment(Pos.CENTER_RIGHT);
        pane.setStyle("-fx-padding: 6 0 0 0;");

        OrderStatus current = order.getStatus();
        boolean isProvider = user != null && user.getRole() == Role.PROVIDER
                && Objects.equals(user.getId(), order.getProviderId());
        boolean isClient = user != null && user.getRole() == Role.CLIENT
                && Objects.equals(user.getId(), order.getClientId());

        if (current == OrderStatus.IN_PROGRESS && isProvider) {
            Button progressBtn = new Button("Perbarui Progres");
            progressBtn.getStyleClass().addAll("ka-btn", "ka-btn-outline");
            progressBtn.setGraphic(new FontIcon("fth-refresh-cw:14"));
            progressBtn.setOnAction(e -> {
                String input = promptText(stage, "Perbarui Progres",
                        "Masukkan progres baru (0-100):", String.valueOf(order.getProgress()));
                if (input == null) {
                    return;
                }
                int value;
                try {
                    value = Integer.parseInt(input.trim());
                } catch (NumberFormatException ex) {
                    fail(stage, "Progres harus berupa angka 0-100.");
                    return;
                }
                runAction(stage, shell, onChanged, () -> {
                    ctx.orderService.updateProgress(order, user, value);
                    return UPDATED_MESSAGE;
                });
            });
            pane.getChildren().add(progressBtn);
        }

        List<OrderStatus> transitions;
        try {
            transitions = ctx.orderService.availableTransitions(order, user);
        } catch (RuntimeException e) {
            transitions = List.of();
        }
        if (transitions == null) {
            transitions = List.of();
        }
        for (OrderStatus next : transitions) {
            if (next == null) {
                continue;
            }
            Button button = transitionButton(stage, order, user, current, next, shell, ctx, onChanged);
            if (button != null) {
                pane.getChildren().add(button);
            }
        }

        boolean hasReview;
        try {
            hasReview = ctx.orderService.hasReview(order);
        } catch (RuntimeException e) {
            hasReview = true;
        }
        if (current == OrderStatus.COMPLETED && isClient && !hasReview) {
            Button reviewBtn = new Button("Beri Ulasan");
            reviewBtn.getStyleClass().addAll("ka-btn", "ka-btn-primary");
            reviewBtn.setGraphic(new FontIcon("fth-star:14"));
            reviewBtn.setOnAction(e -> openReviewDialog(stage, order, user, shell, ctx, onChanged));
            pane.getChildren().add(reviewBtn);
        }
        return pane;
    }

    private static Button transitionButton(Stage stage, Order order, User user, OrderStatus current,
                                           OrderStatus next, MainController shell, AppContext ctx,
                                           Runnable onChanged) {
        return switch (next) {
            case ACCEPTED -> actionButton("Terima Pesanan", "ka-btn-primary", "fth-check:14", e ->
                    runAction(stage, shell, onChanged, () -> {
                        ctx.orderService.acceptOrder(order, user);
                        return UPDATED_MESSAGE;
                    }));
            case REJECTED -> actionButton("Tolak Pesanan", "ka-btn-danger", "fth-x:14", e -> {
                String reason = promptText(stage, "Tolak Pesanan", "Alasan penolakan (opsional):", "");
                if (reason == null) {
                    return;
                }
                runAction(stage, shell, onChanged, () -> {
                    ctx.orderService.rejectOrder(order, user, reason);
                    return UPDATED_MESSAGE;
                });
            });
            case CANCELLED -> actionButton("Batalkan Pesanan", "ka-btn-danger", "fth-x-circle:14", e -> {
                boolean confirmed = confirm(stage, "Batalkan Pesanan",
                        "Batalkan pesanan ini? Tindakan ini tidak dapat dibatalkan.");
                if (!confirmed) {
                    return;
                }
                runAction(stage, shell, onChanged, () -> {
                    ctx.orderService.cancelOrder(order, user);
                    return UPDATED_MESSAGE;
                });
            });
            case IN_PROGRESS -> actionButton(
                    current == OrderStatus.REVISION ? "Mulai Revisi" : "Mulai Pengerjaan",
                    "ka-btn-primary", "fth-play:14", e ->
                            runAction(stage, shell, onChanged, () -> {
                                ctx.orderService.startOrder(order, user);
                                return UPDATED_MESSAGE;
                            }));
            case IN_REVIEW -> actionButton("Kirim Hasil", "ka-btn-primary", "fth-send:14", e -> {
                String note = promptText(stage, "Kirim Hasil", "Catatan hasil pekerjaan:",
                        "Hasil pekerjaan siap ditinjau.");
                if (note == null) {
                    return;
                }
                runAction(stage, shell, onChanged, () -> {
                    ctx.orderService.deliverOrder(order, user, note);
                    return UPDATED_MESSAGE;
                });
            });
            case REVISION -> actionButton("Minta Revisi", "ka-btn-outline", "fth-rotate-ccw:14", e -> {
                String note = promptText(stage, "Minta Revisi", "Tulis catatan revisi (min. 5 karakter):", "");
                if (note == null) {
                    return;
                }
                runAction(stage, shell, onChanged, () -> {
                    ctx.orderService.requestRevision(order, user, note);
                    return UPDATED_MESSAGE;
                });
            });
            case COMPLETED -> actionButton("Terima Hasil", "ka-btn-primary", "fth-check-circle:14", e -> {
                boolean confirmed = confirm(stage, "Terima Hasil",
                        "Selesaikan pesanan ini? Progres akan ditandai 100%.");
                if (!confirmed) {
                    return;
                }
                runAction(stage, shell, onChanged, () -> {
                    ctx.orderService.completeOrder(order, user);
                    return UPDATED_MESSAGE;
                });
            });
            default -> null;
        };
    }

    private static Button actionButton(String text, String styleClass, String icon,
                                       EventHandler<ActionEvent> handler) {
        Button button = new Button(text);
        button.getStyleClass().addAll("ka-btn", styleClass);
        button.setGraphic(new FontIcon(icon));
        button.setOnAction(handler);
        return button;
    }

    private static void runAction(Stage stage, MainController shell, Runnable onChanged,
                                  Supplier<String> action) {
        String message;
        try {
            message = action.get();
        } catch (RuntimeException e) {
            fail(stage, e.getMessage());
            return;
        }
        if (shell != null) {
            shell.toast(message == null || message.isBlank() ? UPDATED_MESSAGE : message, "success");
            shell.updateBadges();
        }
        stage.close();
        if (onChanged != null) {
            onChanged.run();
        }
    }

    private static void openReviewDialog(Stage owner, Order order, User user, MainController shell,
                                         AppContext ctx, Runnable onChanged) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Beri Ulasan");
        if (owner != null) {
            dialog.initOwner(owner);
        }
        DialogPane pane = dialog.getDialogPane();
        style(pane);
        pane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        Node okNode = pane.lookupButton(ButtonType.OK);
        if (okNode instanceof Button okButton) {
            okButton.setText("Kirim Ulasan");
            okButton.getStyleClass().addAll("ka-btn", "ka-btn-primary");
        }
        Node cancelNode = pane.lookupButton(ButtonType.CANCEL);
        if (cancelNode instanceof Button cancelButton) {
            cancelButton.setText("Batal");
            cancelButton.getStyleClass().addAll("ka-btn", "ka-btn-ghost");
        }

        ComboBox<Integer> rating = new ComboBox<>();
        rating.getItems().setAll(1, 2, 3, 4, 5);
        rating.getSelectionModel().select(Integer.valueOf(5));
        rating.getStyleClass().add("ka-combo");
        rating.setMaxWidth(Double.MAX_VALUE);
        rating.setConverter(new StringConverter<Integer>() {
            @Override
            public String toString(Integer value) {
                return value == null ? "" : value + " bintang";
            }

            @Override
            public Integer fromString(String text) {
                return null;
            }
        });

        TextArea comment = new TextArea();
        comment.setPromptText("Tulis pengalamanmu (min. 10 karakter)");
        comment.setPrefRowCount(4);
        comment.setWrapText(true);
        comment.getStyleClass().addAll("ka-field", "ka-textarea");

        Label error = label("", "ka-error");
        error.setWrapText(true);
        error.setManaged(false);
        error.setVisible(false);

        VBox box = new VBox(10,
                label("Beri Ulasan", "ka-dialog-title"),
                wrapped(safe(order.getTitle()), "ka-muted"),
                field("Rating", rating),
                field("Komentar", comment),
                error);
        box.setPrefWidth(420);
        pane.setContent(box);

        okNode.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                int stars = rating.getValue() == null ? 5 : rating.getValue();
                ctx.orderService.addReview(order, user, stars, comment.getText());
            } catch (RuntimeException ex) {
                event.consume();
                String msg = message(ex);
                error.setText(msg);
                error.setManaged(true);
                error.setVisible(true);
                fail(owner, msg);
            }
        });

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (shell != null) {
                shell.toast("Ulasan berhasil dikirim.", "success");
                shell.updateBadges();
            }
            if (owner != null) {
                owner.close();
            }
            if (onChanged != null) {
                onChanged.run();
            }
        }
    }

    // ---------- Dialog helpers ----------

    private static String promptText(Window owner, String title, String header, String defaultValue) {
        TextInputDialog dialog = new TextInputDialog(defaultValue == null ? "" : defaultValue);
        dialog.setTitle(title);
        dialog.setHeaderText(header);
        if (owner != null) {
            dialog.initOwner(owner);
        }
        style(dialog.getDialogPane());
        Optional<String> result = dialog.showAndWait();
        return result.orElse(null);
    }

    private static boolean confirm(Window owner, String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.OK, ButtonType.CANCEL);
        alert.setTitle(title);
        alert.setHeaderText(title);
        if (owner != null) {
            alert.initOwner(owner);
        }
        style(alert.getDialogPane());
        return alert.showAndWait().filter(button -> button == ButtonType.OK).isPresent();
    }

    private static void fail(Window owner, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Gagal");
        alert.setHeaderText(null);
        alert.setContentText(message == null || message.isBlank() ? "Terjadi kesalahan." : message);
        if (owner != null) {
            alert.initOwner(owner);
        }
        style(alert.getDialogPane());
        alert.showAndWait();
    }

    private static void style(DialogPane pane) {
        URL css = MainApp.class.getResource("/css/kerjainaja.css");
        if (css != null && !pane.getStylesheets().contains(css.toExternalForm())) {
            pane.getStylesheets().add(css.toExternalForm());
        }
        if (!pane.getStyleClass().contains("ka-dialog")) {
            pane.getStyleClass().add("ka-dialog");
        }
    }

    private static VBox field(String labelText, Node control) {
        VBox box = new VBox(5);
        box.getChildren().addAll(label(labelText, "ka-field-label"), control);
        if (control instanceof Region region) {
            region.setMaxWidth(Double.MAX_VALUE);
        }
        return box;
    }

    private static Label label(String text, String... styleClasses) {
        Label label = new Label(text == null ? "" : text);
        label.getStyleClass().addAll(styleClasses);
        return label;
    }

    private static Label wrapped(String text, String... styleClasses) {
        Label label = label(text, styleClasses);
        label.setWrapText(true);
        return label;
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    private static boolean notBlank(String value) {
        return value != null && !value.isBlank();
    }

    private static String blankToDash(String value) {
        return value == null || value.isBlank() ? "—" : value;
    }

    private static String message(Throwable error) {
        if (error == null || error.getMessage() == null || error.getMessage().isBlank()) {
            return "Terjadi kesalahan.";
        }
        return error.getMessage();
    }
}
