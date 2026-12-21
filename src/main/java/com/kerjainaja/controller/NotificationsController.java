package com.kerjainaja.controller;

import com.kerjainaja.model.AppNotification;
import com.kerjainaja.model.User;
import com.kerjainaja.service.AppContext;
import com.kerjainaja.util.Formatters;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.ArrayList;
import java.util.List;

public class NotificationsController implements ShellAware {
    @FXML private VBox root;
    @FXML private Button markAllBtn;
    @FXML private Button filterAllBtn;
    @FXML private Button filterUnreadBtn;
    @FXML private Label unreadCountLabel;
    @FXML private VBox notificationsList;
    @FXML private VBox emptyBox;

    private final AppContext ctx = AppContext.get();
    private MainController shell;
    private boolean unreadOnly;
    private boolean userListenerAttached;

    public NotificationsController() {
    }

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

    public void refresh() {
        notificationsList.getChildren().clear();
        updateFilterButtons();
        User user = ctx.currentUser.get();
        if (user == null) {
            unreadCountLabel.setText("0 belum dibaca");
            markAllBtn.setDisable(true);
            showEmpty(true);
            return;
        }

        int unread = ctx.notificationService.unreadCount(user);
        unreadCountLabel.setText(unread + " belum dibaca");
        markAllBtn.setDisable(unread == 0);

        List<AppNotification> all = ctx.notificationService.notificationsFor(user);
        List<AppNotification> visible = new ArrayList<>();
        if (all != null) {
            for (AppNotification notification : all) {
                if (notification == null) {
                    continue;
                }
                if (unreadOnly && notification.isRead()) {
                    continue;
                }
                visible.add(notification);
            }
        }

        if (visible.isEmpty()) {
            showEmpty(true);
            return;
        }
        showEmpty(false);
        for (AppNotification notification : visible) {
            notificationsList.getChildren().add(buildCard(notification));
        }
    }

    private void showEmpty(boolean empty) {
        emptyBox.setVisible(empty);
        emptyBox.setManaged(empty);
        notificationsList.setVisible(!empty);
        notificationsList.setManaged(!empty);
    }

    private VBox buildCard(AppNotification notification) {
        boolean unread = !notification.isRead();
        VBox card = new VBox(6);
        card.getStyleClass().add("ka-card");
        if (unread) {
            card.getStyleClass().add("ka-notification-unread");
            card.setStyle("-fx-border-color: -forest; -fx-border-width: 1 1 1 4;");
        }

        HBox header = new HBox(8);
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label(notification.getTitle() == null || notification.getTitle().isBlank()
                ? "Notifikasi" : notification.getTitle());
        title.getStyleClass().add("ka-h3");
        title.setWrapText(true);
        header.getChildren().add(title);
        if (unread) {
            Label badge = new Label("Baru");
            badge.getStyleClass().addAll("ka-badge", "ka-badge-info");
            header.getChildren().add(badge);
        }

        Label text = new Label(notification.getText() == null ? "" : notification.getText());
        text.getStyleClass().add("ka-subtitle");
        text.setWrapText(true);

        Label time = new Label(Formatters.dateTime(notification.getCreatedAt()));
        time.getStyleClass().add("ka-muted");

        card.getChildren().addAll(header, text, time);

        HBox actions = new HBox(8);
        actions.setAlignment(Pos.CENTER_LEFT);
        if (unread) {
            Button readBtn = new Button("Tandai dibaca");
            readBtn.getStyleClass().addAll("ka-btn", "ka-btn-sm");
            readBtn.setOnAction(event -> handleMarkRead(notification));
            actions.getChildren().add(readBtn);
        }
        String link = notification.getLink() == null ? "" : notification.getLink().trim();
        if (!link.isEmpty()) {
            Button openBtn = new Button("Buka");
            openBtn.setGraphic(new FontIcon("fth-arrow-right:13"));
            openBtn.getStyleClass().addAll("ka-btn", "ka-btn-primary", "ka-btn-sm");
            openBtn.setOnAction(event -> handleOpen(notification));
            actions.getChildren().add(openBtn);
        }
        if (!actions.getChildren().isEmpty()) {
            card.getChildren().add(actions);
        }
        return card;
    }

    private void updateFilterButtons() {
        setActive(filterAllBtn, !unreadOnly);
        setActive(filterUnreadBtn, unreadOnly);
    }

    private void setActive(Button button, boolean active) {
        button.getStyleClass().remove("active");
        if (active) {
            button.getStyleClass().add("active");
        }
    }

    private void handleMarkRead(AppNotification notification) {
        if (notification == null || notification.isRead()) {
            return;
        }
        try {
            ctx.notificationService.markRead(notification);
        } catch (RuntimeException e) {
            toastError(e, "Gagal menandai notifikasi.");
            return;
        }
        if (shell != null) {
            shell.updateBadges();
        }
        refresh();
    }

    private void handleOpen(AppNotification notification) {
        if (!notification.isRead()) {
            try {
                ctx.notificationService.markRead(notification);
            } catch (RuntimeException ignored) {
                // Navigation still proceeds even if marking read fails.
            }
            if (shell != null) {
                shell.updateBadges();
            }
        }
        if (shell == null) {
            refresh();
            return;
        }
        shell.navigateTo(notification.getLink());
    }

    @FXML
    private void handleMarkAll() {
        User user = ctx.currentUser.get();
        if (user == null) {
            return;
        }
        try {
            ctx.notificationService.markAllRead(user);
        } catch (RuntimeException e) {
            toastError(e, "Gagal menandai semua notifikasi.");
            return;
        }
        if (shell != null) {
            shell.updateBadges();
            shell.toast("Semua notifikasi ditandai dibaca.", "success");
        }
        refresh();
    }

    @FXML
    private void handleFilterAll() {
        unreadOnly = false;
        refresh();
    }

    @FXML
    private void handleFilterUnread() {
        unreadOnly = true;
        refresh();
    }

    private void toastError(RuntimeException e, String fallback) {
        if (shell == null) {
            return;
        }
        String message = e.getMessage();
        shell.toast(message == null || message.isBlank() ? fallback : message, "error");
    }
}
