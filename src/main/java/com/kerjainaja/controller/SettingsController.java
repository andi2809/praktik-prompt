package com.kerjainaja.controller;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.kerjainaja.MainApp;
import com.kerjainaja.model.PortfolioItem;
import com.kerjainaja.model.Role;
import com.kerjainaja.model.User;
import com.kerjainaja.service.AppContext;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class SettingsController implements ShellAware {
    @FXML private Label accountAvatarLabel;
    @FXML private Label accountNameLabel;
    @FXML private Label accountEmailLabel;
    @FXML private Label accountRoleLabel;
    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private TextField locationField;
    @FXML private TextField universityField;
    @FXML private TextField professionalTitleField;
    @FXML private VBox providerSkillsBox;
    @FXML private TextField skillsField;
    @FXML private VBox clientInterestsBox;
    @FXML private TextField interestsField;
    @FXML private TextArea bioArea;
    @FXML private Label profileErrorLabel;
    @FXML private Button saveProfileBtn;
    @FXML private VBox portfolioSection;
    @FXML private VBox portfolioList;
    @FXML private TextField portfolioTitleField;
    @FXML private TextArea portfolioDescriptionField;
    @FXML private TextField portfolioLinkField;
    @FXML private Label portfolioErrorLabel;

    private final AppContext ctx = AppContext.get();
    private MainController shell;

    @Override
    public void setShell(MainController shell) {
        this.shell = shell;
        render();
    }

    private User currentUser() {
        return shell != null ? shell.currentUser() : ctx.currentUser.get();
    }

    private void render() {
        User user = currentUser();
        if (user == null) {
            return;
        }
        boolean provider = user.getRole() == Role.PROVIDER;

        String initials = user.initials();
        accountAvatarLabel.setText(initials == null || initials.isBlank() ? "?" : initials);
        accountNameLabel.setText(safe(user.getName()).isBlank() ? "Pengguna" : user.getName());
        accountEmailLabel.setText(safe(user.getEmail()));
        accountRoleLabel.setText(user.getRole() == null ? Role.CLIENT.label() : user.getRole().label());
        accountRoleLabel.getStyleClass().removeAll("ka-badge-success", "ka-badge-info");
        accountRoleLabel.getStyleClass().add(provider ? "ka-badge-success" : "ka-badge-info");

        nameField.setText(safe(user.getName()));
        emailField.setText(safe(user.getEmail()));
        locationField.setText(safe(user.getLocation()));
        universityField.setText(safe(user.getUniversity()));
        professionalTitleField.setText(safe(user.getProfessionalTitle()));
        skillsField.setText(String.join(", ", user.getSkills()));
        interestsField.setText(String.join(", ", user.getInterests()));
        bioArea.setText(safe(user.getBio()));

        hideError(profileErrorLabel);
        hideError(portfolioErrorLabel);
        toggle(providerSkillsBox, provider);
        toggle(clientInterestsBox, !provider);
        toggle(portfolioSection, provider);
        if (provider) {
            renderPortfolio(user);
        } else {
            portfolioList.getChildren().clear();
        }
    }

    // ---------- Portfolio ----------

    private void renderPortfolio(User user) {
        portfolioList.getChildren().clear();
        if (user.getPortfolio().isEmpty()) {
            Label empty = new Label("Belum ada karya di portofolio.");
            empty.getStyleClass().add("ka-muted");
            empty.setWrapText(true);
            portfolioList.getChildren().add(empty);
            return;
        }
        for (PortfolioItem item : new ArrayList<>(user.getPortfolio())) {
            if (item == null) {
                continue;
            }
            portfolioList.getChildren().add(portfolioRow(user, item));
        }
    }

    private HBox portfolioRow(User user, PortfolioItem item) {
        Label title = new Label(safe(item.getTitle()).isBlank() ? "Karya tanpa judul" : item.getTitle());
        title.getStyleClass().add("ka-order-title");
        title.setWrapText(true);

        Label desc = new Label(safe(item.getDescription()));
        desc.getStyleClass().add("ka-muted");
        desc.setWrapText(true);

        VBox info = new VBox(3, title, desc);
        if (!safe(item.getLink()).isBlank()) {
            Label link = new Label(item.getLink());
            link.getStyleClass().add("ka-muted");
            link.setWrapText(true);
            info.getChildren().add(link);
        }
        info.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(info, Priority.ALWAYS);

        Button remove = new Button("Hapus");
        remove.getStyleClass().addAll("ka-btn", "ka-btn-sm");
        remove.setOnAction(e -> confirmDeletePortfolio(user, item));

        HBox row = new HBox(12, info, remove);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("ka-cart-item");
        return row;
    }

    private void confirmDeletePortfolio(User user, PortfolioItem item) {
        ButtonType deleteType = new ButtonType("Hapus", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelType = new ButtonType("Batal", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Hapus Karya");
        alert.setHeaderText("Hapus \"" + safe(item.getTitle()) + "\" dari portofolio?");
        alert.setContentText("Tindakan ini tidak dapat dibatalkan.");
        alert.getButtonTypes().setAll(deleteType, cancelType);
        styleAlert(alert);
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == deleteType) {
            user.getPortfolio().remove(item);
            if (shell != null) {
                shell.toast("Karya portofolio dihapus.", "success");
            }
            renderPortfolio(user);
        }
    }

    // ---------- Actions ----------

    @FXML
    private void handleSaveProfile() {
        User user = currentUser();
        if (user == null) {
            return;
        }
        hideError(profileErrorLabel);
        try {
            ctx.auth.saveProfile(user, nameField.getText(), emailField.getText(),
                    locationField.getText(), bioArea.getText(),
                    universityField.getText(), professionalTitleField.getText());
            if (user.getRole() == Role.PROVIDER) {
                user.setSkills(parseCsv(skillsField.getText()));
            } else {
                user.setInterests(parseCsv(interestsField.getText()));
            }
            render();
            if (shell != null) {
                shell.refreshShell();
                shell.toast("Profil diperbarui.", "success");
            }
        } catch (RuntimeException e) {
            showError(profileErrorLabel, e.getMessage() == null ? "Gagal menyimpan profil." : e.getMessage());
        }
    }

    @FXML
    private void handleAddPortfolio() {
        User user = currentUser();
        if (user == null || user.getRole() != Role.PROVIDER) {
            return;
        }
        hideError(portfolioErrorLabel);
        String title = trim(portfolioTitleField.getText());
        String description = trim(portfolioDescriptionField.getText());
        String link = trim(portfolioLinkField.getText());
        if (title.length() < 4) {
            showError(portfolioErrorLabel, "Judul karya minimal 4 karakter.");
            return;
        }
        if (description.length() < 10) {
            showError(portfolioErrorLabel, "Deskripsi karya minimal 10 karakter.");
            return;
        }
        PortfolioItem item = new PortfolioItem(ctx.uid("PFL"), title, description, link, "");
        user.getPortfolio().add(item);
        portfolioTitleField.clear();
        portfolioDescriptionField.clear();
        portfolioLinkField.clear();
        if (shell != null) {
            shell.toast("Karya ditambahkan ke portofolio.", "success");
        }
        renderPortfolio(user);
    }

    @FXML
    private void handleResetDemo() {
        ButtonType resetType = new ButtonType("Reset", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelType = new ButtonType("Batal", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Reset Data Demo");
        alert.setHeaderText("Reset semua data demo?");
        alert.setContentText("Semua perubahan lokal akan dihapus dan data awal dikembalikan. Kamu akan keluar dari akun saat ini.");
        alert.getButtonTypes().setAll(resetType, cancelType);
        styleAlert(alert);
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == resetType && shell != null) {
            shell.resetDemo();
        }
    }

    @FXML
    private void handleLogout() {
        if (shell != null) {
            shell.logout();
        }
    }

    // ---------- Helpers ----------

    private List<String> parseCsv(String text) {
        List<String> result = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return result;
        }
        for (String part : text.split(",")) {
            String clean = part.trim();
            if (!clean.isEmpty() && !result.contains(clean)) {
                result.add(clean);
            }
        }
        return result;
    }

    private void styleAlert(Alert alert) {
        if (shell != null && shell.window() != null) {
            alert.initOwner(shell.window());
        }
        URL css = MainApp.class.getResource("/css/kerjainaja.css");
        if (css != null) {
            alert.getDialogPane().getStylesheets().add(css.toExternalForm());
        }
    }

    private static void showError(Label label, String message) {
        label.setText(message == null ? "Terjadi kesalahan." : message);
        label.setVisible(true);
        label.setManaged(true);
    }

    private static void hideError(Label label) {
        label.setText("");
        label.setVisible(false);
        label.setManaged(false);
    }

    private static void toggle(Node node, boolean visible) {
        if (node == null) {
            return;
        }
        node.setVisible(visible);
        node.setManaged(visible);
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
