package com.kerjainaja.controller;

import com.kerjainaja.MainApp;
import com.kerjainaja.model.CartItem;
import com.kerjainaja.model.Order;
import com.kerjainaja.model.User;
import com.kerjainaja.service.AppContext;
import com.kerjainaja.util.Formatters;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.net.URL;
import java.util.List;
import java.util.function.Consumer;

public class CheckoutModalController {
    @FXML private VBox root;
    @FXML private VBox summaryBox;
    @FXML private TextArea requirementsArea;
    @FXML private ComboBox<String> paymentCombo;
    @FXML private Label errorLabel;

    private final AppContext ctx = AppContext.get();
    private Stage stage;
    private MainController shell;
    private Consumer<List<Order>> onSuccess;

    @FXML
    private void initialize() {
        paymentCombo.getItems().setAll("Transfer Bank", "E-Wallet", "Virtual Account");
        paymentCombo.getSelectionModel().selectFirst();
        if (ctx.currentUser.get() == null || ctx.currentUser.get().getRole() == com.kerjainaja.model.Role.PROVIDER) {
            errorLabel.setText("Checkout hanya tersedia untuk akun klien yang sudah masuk.");
            errorLabel.setManaged(true);
        }
        renderSummary();
    }

    private void renderSummary() {
        summaryBox.getChildren().clear();
        if (ctx.cart.getItems().isEmpty()) {
            Label empty = new Label("Keranjang kosong.");
            empty.getStyleClass().add("ka-muted");
            summaryBox.getChildren().add(empty);
            return;
        }
        for (CartItem item : ctx.cart.getItems()) {
            HBox row = new HBox(8);
            row.setAlignment(Pos.CENTER_LEFT);
            Label name = new Label(item.getTitle() + " · Paket " + item.getPackageName()
                    + (item.getQuantity() > 1 ? " ×" + item.getQuantity() : ""));
            name.getStyleClass().add("ka-secondary");
            name.setWrapText(true);
            name.setMaxWidth(410);
            Region spacer = new Region();
            HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);
            Label price = new Label(Formatters.currency(item.lineTotal()));
            price.getStyleClass().add("ka-price");
            row.getChildren().addAll(name, spacer, price);
            summaryBox.getChildren().add(row);
        }
        HBox totalRow = new HBox(8);
        totalRow.setAlignment(Pos.CENTER_LEFT);
        Label totalLabel = new Label("Total");
        totalLabel.getStyleClass().add("ka-secondary");
        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);
        Label total = new Label(Formatters.currency(ctx.cart.getTotal()));
        total.getStyleClass().add("ka-summary-total");
        totalRow.getChildren().addAll(totalLabel, spacer, total);
        summaryBox.getChildren().add(totalRow);
    }

    public static void show(Window owner, MainController shell, Consumer<List<Order>> onSuccess) {
        try {
            URL fxml = MainApp.class.getResource("/fxml/CheckoutModal.fxml");
            FXMLLoader loader = new FXMLLoader(fxml);
            Parent root = loader.load();
            CheckoutModalController controller = loader.getController();
            controller.shell = shell;
            controller.onSuccess = onSuccess;

            Stage stage = new Stage();
            stage.setTitle("Checkout — KerjainAja");
            if (owner != null) {
                stage.initOwner(owner);
            }
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setResizable(false);
            Scene scene = new Scene(root, 620, 560);
            URL css = MainApp.class.getResource("/css/kerjainaja.css");
            if (css != null) {
                scene.getStylesheets().add(css.toExternalForm());
            }
            stage.setScene(scene);
            controller.stage = stage;
            stage.showAndWait();
        } catch (Exception e) {
            if (shell != null) {
                shell.toast("Gagal membuka checkout: " + e.getMessage(), "error");
            }
        }
    }

    @FXML
    private void handleConfirm() {
        errorLabel.setManaged(false);
        try {
            User user = ctx.currentUser.get();
            if (user == null) {
                throw new IllegalArgumentException("Masuk dulu untuk melakukan checkout.");
            }
            List<Order> created = ctx.orderService.checkout(
                    user, ctx.cart.getItems(), requirementsArea.getText(), paymentCombo.getValue());
            ctx.cart.clear();
            if (stage != null) {
                stage.close();
            }
            if (shell != null) {
                shell.toast(created.size() + " pesanan berhasil dibuat.", "success");
            }
            if (onSuccess != null) {
                onSuccess.accept(created);
            }
        } catch (RuntimeException e) {
            errorLabel.setText(e.getMessage() == null ? "Checkout gagal." : e.getMessage());
            errorLabel.setManaged(true);
        }
    }

    @FXML
    private void handleCancel() {
        if (stage != null) {
            stage.close();
        }
    }
}
