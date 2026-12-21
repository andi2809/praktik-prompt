package com.kerjainaja.controller;

import java.math.BigDecimal;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.kerjainaja.MainApp;
import com.kerjainaja.model.Product;
import com.kerjainaja.model.Role;
import com.kerjainaja.model.ServiceStatus;
import com.kerjainaja.model.User;
import com.kerjainaja.service.AppContext;
import com.kerjainaja.util.Formatters;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class ServicesController implements ShellAware {
    @FXML private Button createBtn;
    @FXML private FlowPane servicesBox;
    @FXML private VBox emptyBox;
    @FXML private Label emptyTitleLabel;
    @FXML private Label emptyTextLabel;
    @FXML private Button emptyActionBtn;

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

    // ---------- Render ----------

    private void render() {
        User user = currentUser();
        servicesBox.getChildren().clear();
        if (user == null || user.getRole() != Role.PROVIDER) {
            toggle(createBtn, false);
            toggle(servicesBox, false);
            toggle(emptyBox, true);
            emptyTitleLabel.setText("Khusus penyedia");
            emptyTextLabel.setText("Masuk dengan akun penyedia untuk mengelola layanan.");
            toggle(emptyActionBtn, false);
            return;
        }
        toggle(createBtn, true);
        List<Product> products = ctx.catalog.productsByProvider(user.getId());
        if (products.isEmpty()) {
            toggle(servicesBox, false);
            toggle(emptyBox, true);
            emptyTitleLabel.setText("Belum ada layanan");
            emptyTextLabel.setText("Buat jasa pertamamu agar klien dapat menemukan dan memesannya.");
            toggle(emptyActionBtn, true);
            return;
        }
        toggle(servicesBox, true);
        toggle(emptyBox, false);
        for (Product product : products) {
            if (product != null) {
                servicesBox.getChildren().add(serviceCard(user, product));
            }
        }
    }

    private VBox serviceCard(User user, Product product) {
        ServiceStatus status = product.getStatus() == null ? ServiceStatus.ACTIVE : product.getStatus();
        VBox card = new VBox(10);
        card.getStyleClass().add("ka-card");
        card.setPrefWidth(340);
        card.setMaxWidth(340);

        Label category = new Label(safe(product.getCategory()).isBlank() ? "Lainnya" : product.getCategory());
        category.getStyleClass().add("ka-product-category");
        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);
        HBox top = new HBox(8, category, topSpacer, statusBadge(status));
        top.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label(safe(product.getTitle()).isBlank() ? "Jasa tanpa judul" : product.getTitle());
        title.getStyleClass().add("ka-h3");
        title.setWrapText(true);
        title.setMaxWidth(Double.MAX_VALUE);

        String shortText = safe(product.getShortDescription());
        if (shortText.isBlank()) {
            shortText = Formatters.truncate(product.getDescription(), 120);
        }
        if (shortText.isBlank()) {
            shortText = "Belum ada deskripsi singkat.";
        }
        Label desc = new Label(shortText);
        desc.getStyleClass().add("ka-muted");
        desc.setWrapText(true);
        desc.setMaxWidth(Double.MAX_VALUE);

        Label price = new Label(Formatters.currency(product.getPrice()));
        price.getStyleClass().add("ka-price");
        Label delivery = new Label("Estimasi " + product.getDelivery() + " hari");
        delivery.getStyleClass().add("ka-muted");
        Region priceSpacer = new Region();
        HBox.setHgrow(priceSpacer, Priority.ALWAYS);
        HBox priceRow = new HBox(8, price, priceSpacer, delivery);
        priceRow.setAlignment(Pos.CENTER_LEFT);

        HBox actions = new HBox(6);
        actions.setAlignment(Pos.CENTER_LEFT);

        Button edit = new Button("Edit");
        edit.getStyleClass().addAll("ka-btn", "ka-btn-sm");
        edit.setDisable(status == ServiceStatus.ARCHIVED);
        edit.setOnAction(e -> openForm(product));
        actions.getChildren().add(edit);

        if (status == ServiceStatus.ACTIVE) {
            Button pause = new Button("Jeda");
            pause.getStyleClass().addAll("ka-btn", "ka-btn-sm");
            pause.setOnAction(e -> changeStatus(user, product, ServiceStatus.PAUSED));
            actions.getChildren().add(pause);
        } else if (status == ServiceStatus.PAUSED) {
            Button activate = new Button("Aktifkan");
            activate.getStyleClass().addAll("ka-btn", "ka-btn-sm");
            activate.setOnAction(e -> changeStatus(user, product, ServiceStatus.ACTIVE));
            actions.getChildren().add(activate);
        }
        if (status != ServiceStatus.ARCHIVED) {
            Button archive = new Button("Arsipkan");
            archive.getStyleClass().addAll("ka-btn", "ka-btn-sm");
            archive.setOnAction(e -> confirmArchive(user, product));
            actions.getChildren().add(archive);
        }

        card.getChildren().addAll(top, title, desc, priceRow, actions);
        return card;
    }

    private Label statusBadge(ServiceStatus status) {
        Label badge = new Label(status.label());
        badge.getStyleClass().add("ka-badge");
        switch (status) {
            case ACTIVE -> badge.getStyleClass().add("ka-badge-success");
            case PAUSED -> badge.getStyleClass().add("ka-badge-warning");
            case ARCHIVED -> { }
        }
        return badge;
    }

    // ---------- Status changes ----------

    private void changeStatus(User user, Product product, ServiceStatus next) {
        try {
            ctx.productService.setStatus(user, product, next);
            if (shell != null) {
                shell.toast("Status jasa diubah menjadi " + next.label() + ".", "success");
            }
            render();
        } catch (RuntimeException e) {
            if (shell != null) {
                shell.toast(e.getMessage() == null ? "Gagal mengubah status jasa." : e.getMessage(), "error");
            }
        }
    }

    private void confirmArchive(User user, Product product) {
        ButtonType archiveType = new ButtonType("Arsipkan", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelType = new ButtonType("Batal", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Arsipkan Jasa");
        alert.setHeaderText("Arsipkan \"" + safe(product.getTitle()) + "\"?");
        alert.setContentText("Jasa yang diarsipkan tidak dapat diaktifkan kembali.");
        alert.getButtonTypes().setAll(archiveType, cancelType);
        styleAlert(alert);
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == archiveType) {
            changeStatus(user, product, ServiceStatus.ARCHIVED);
        }
    }

    // ---------- Create / edit dialog ----------

    private void openForm(Product existing) {
        User user = currentUser();
        if (user == null || user.getRole() != Role.PROVIDER) {
            if (shell != null) {
                shell.toast("Hanya penyedia yang dapat mengelola jasa.", "error");
            }
            return;
        }
        if (existing != null && existing.getStatus() == ServiceStatus.ARCHIVED) {
            if (shell != null) {
                shell.toast("Jasa yang diarsipkan tidak dapat diedit.", "warning");
            }
            return;
        }

        VBox root = new VBox(12);
        root.getStyleClass().add("ka-dialog");
        root.setPrefWidth(600);

        Label eyebrow = new Label(existing == null ? "LAYANAN BARU" : "EDIT LAYANAN");
        eyebrow.getStyleClass().add("ka-eyebrow");
        Label heading = new Label(existing == null ? "Buat Jasa Baru" : "Edit Jasa");
        heading.getStyleClass().add("ka-dialog-title");
        Label subtitle = new Label("Isi detail jasa yang akan ditampilkan di katalog. Harga minimal Rp50.000.");
        subtitle.getStyleClass().add("ka-muted");
        subtitle.setWrapText(true);
        VBox header = new VBox(4, eyebrow, heading, subtitle);

        TextField titleField = textField("Contoh: Desain Poster Event Kampus");
        ComboBox<String> categoryCombo = new ComboBox<>();
        categoryCombo.getStyleClass().add("ka-combo");
        categoryCombo.setMaxWidth(Double.MAX_VALUE);
        categoryCombo.setPromptText("Pilih kategori");
        categoryCombo.getItems().setAll(AppContext.CATEGORIES);
        TextField shortField = textField("Ringkasan singkat yang tampil di kartu katalog");
        TextArea descArea = new TextArea();
        descArea.getStyleClass().addAll("ka-field", "ka-textarea");
        descArea.setPromptText("Jelaskan lingkup pekerjaan, hasil yang didapat klien, dan hal yang perlu disiapkan.");
        descArea.setWrapText(true);
        descArea.setPrefRowCount(4);
        TextField priceField = textField("Contoh: 250000");
        TextField deliveryField = textField("Contoh: 3");
        TextField imageField = textField("Kosongkan untuk gambar bawaan kategori (opsional)");
        TextField tagsField = textField("Contoh: Figma, UI/UX, Landing Page");

        if (existing != null) {
            titleField.setText(safe(existing.getTitle()));
            String category = existing.getCategory();
            if (category != null && !category.isBlank()) {
                if (!categoryCombo.getItems().contains(category)) {
                    categoryCombo.getItems().add(category);
                }
                categoryCombo.getSelectionModel().select(category);
            }
            shortField.setText(safe(existing.getShortDescription()));
            descArea.setText(safe(existing.getDescription()));
            priceField.setText(existing.getPrice() == null ? "" : existing.getPrice().toPlainString());
            deliveryField.setText(String.valueOf(existing.getDelivery()));
            imageField.setText(safe(existing.getImage()));
            tagsField.setText(String.join(", ", existing.getTags()));
        }

        VBox priceBox = fieldBox("Harga (Rp)", priceField);
        VBox deliveryBox = fieldBox("Waktu pengerjaan (hari)", deliveryField);
        HBox priceRow = new HBox(12, priceBox, deliveryBox);
        HBox.setHgrow(priceBox, Priority.ALWAYS);
        HBox.setHgrow(deliveryBox, Priority.ALWAYS);
        priceBox.setMaxWidth(Double.MAX_VALUE);
        deliveryBox.setMaxWidth(Double.MAX_VALUE);

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("ka-error");
        errorLabel.setWrapText(true);
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        Button cancelBtn = new Button("Batal");
        cancelBtn.getStyleClass().addAll("ka-btn", "ka-btn-ghost");
        Button saveBtn = new Button("Simpan");
        saveBtn.getStyleClass().addAll("ka-btn", "ka-btn-primary");
        saveBtn.setDefaultButton(true);
        HBox actions = new HBox(8, cancelBtn, saveBtn);
        actions.setAlignment(Pos.CENTER_RIGHT);
        actions.getStyleClass().add("ka-dialog-actions");

        root.getChildren().addAll(
                header,
                fieldBox("Judul jasa", titleField),
                fieldBox("Kategori", categoryCombo),
                fieldBox("Deskripsi singkat", shortField),
                fieldBox("Deskripsi lengkap", descArea),
                priceRow,
                fieldBox("URL gambar (opsional)", imageField),
                fieldBox("Tag (pisahkan dengan koma)", tagsField),
                errorLabel,
                actions);

        Stage stage = new Stage();
        if (shell != null && shell.window() != null) {
            stage.initOwner(shell.window());
        }
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle(existing == null ? "Buat Jasa Baru — KerjainAja" : "Edit Jasa — KerjainAja");
        stage.setResizable(false);
        Scene scene = new Scene(root);
        URL css = MainApp.class.getResource("/css/kerjainaja.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }
        stage.setScene(scene);

        cancelBtn.setOnAction(e -> stage.close());
        saveBtn.setOnAction(e -> {
            hideError(errorLabel);
            try {
                BigDecimal price;
                try {
                    price = new BigDecimal(trim(priceField.getText()));
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException("Harga harus berupa angka, contoh 250000.");
                }
                int delivery;
                try {
                    delivery = Integer.parseInt(trim(deliveryField.getText()));
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException("Waktu pengerjaan harus berupa angka bulat dalam hari.");
                }
                String title = trim(titleField.getText());
                String category = categoryCombo.getValue();
                String shortDescription = trim(shortField.getText());
                String description = trim(descArea.getText());
                String image = trim(imageField.getText());
                List<String> tags = parseCsv(tagsField.getText());

                if (existing == null) {
                    ctx.productService.createProduct(user, title, category, shortDescription, description,
                            price, delivery, image, tags);
                } else {
                    ctx.productService.updateProduct(existing, title, category, shortDescription, description,
                            price, delivery, image, tags);
                }
                stage.close();
                if (shell != null) {
                    shell.toast(existing == null ? "Jasa berhasil dibuat." : "Jasa diperbarui.", "success");
                }
                render();
            } catch (RuntimeException ex) {
                showError(errorLabel, ex.getMessage() == null ? "Gagal menyimpan jasa." : ex.getMessage());
            }
        });

        stage.showAndWait();
    }

    // ---------- Helpers ----------

    private static TextField textField(String prompt) {
        TextField field = new TextField();
        field.getStyleClass().add("ka-field");
        field.setPromptText(prompt);
        field.setMaxWidth(Double.MAX_VALUE);
        return field;
    }

    private static VBox fieldBox(String label, Node control) {
        Label fieldLabel = new Label(label);
        fieldLabel.getStyleClass().add("ka-field-label");
        if (control instanceof Region region) {
            region.setMaxWidth(Double.MAX_VALUE);
        }
        return new VBox(5, fieldLabel, control);
    }

    private static List<String> parseCsv(String text) {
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

    private void styleAlert(Alert alert) {
        if (shell != null && shell.window() != null) {
            alert.initOwner(shell.window());
        }
        URL css = MainApp.class.getResource("/css/kerjainaja.css");
        if (css != null) {
            alert.getDialogPane().getStylesheets().add(css.toExternalForm());
        }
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

    // ---------- Actions ----------

    @FXML
    private void handleCreate() {
        openForm(null);
    }
}
