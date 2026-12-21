package com.kerjainaja.controller;

import com.kerjainaja.model.CartItem;
import com.kerjainaja.service.AppContext;
import com.kerjainaja.service.CartService;
import com.kerjainaja.util.Formatters;
import javafx.beans.binding.Bindings;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.javafx.FontIcon;

public class CartPanelController implements ShellAware {
    @FXML private VBox cartItems;
    @FXML private Label subtotalLabel;
    @FXML private Button checkoutBtn;

    private MainController shell;
    private final AppContext ctx = AppContext.get();

    @FXML
    private void initialize() {
        CartService cart = ctx.cart;
        cart.getItems().addListener((ListChangeListener<CartItem>) change -> render());
        subtotalLabel.textProperty().bind(Bindings.createStringBinding(
                () -> Formatters.currency(cart.getTotal()), cart.totalProperty()));
        checkoutBtn.disableProperty().bind(Bindings.createBooleanBinding(
                () -> cart.getItems().isEmpty(), cart.getItems()));
        render();
    }

    @Override
    public void setShell(MainController shell) {
        this.shell = shell;
    }

    private void render() {
        cartItems.getChildren().clear();
        if (ctx.cart.getItems().isEmpty()) {
            Label empty = new Label("Keranjang masih kosong. Tambahkan jasa dari katalog.");
            empty.getStyleClass().add("ka-muted");
            empty.setWrapText(true);
            cartItems.getChildren().add(empty);
            return;
        }
        for (CartItem item : ctx.cart.getItems()) {
            cartItems.getChildren().add(itemCard(item));
        }
    }

    private VBox itemCard(CartItem item) {
        VBox card = new VBox(6);
        card.getStyleClass().add("ka-cart-item");

        Label title = new Label(item.getTitle());
        title.getStyleClass().add("ka-cart-item-title");
        title.setWrapText(true);

        Label meta = new Label("Paket " + item.getPackageName() + " · Estimasi " + item.getDelivery() + " hari");
        meta.getStyleClass().add("ka-muted");

        Label price = new Label(Formatters.currency(item.lineTotal()));
        price.getStyleClass().add("ka-price");

        HBox qtyRow = new HBox(6);
        qtyRow.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        Button minus = new Button("−");
        minus.getStyleClass().addAll("ka-btn", "ka-btn-sm");
        minus.setOnAction(e -> ctx.cart.setQuantity(item, item.getQuantity() - 1));
        Label qty = new Label(String.valueOf(item.getQuantity()));
        qty.setMinWidth(22);
        qty.setAlignment(javafx.geometry.Pos.CENTER);
        Button plus = new Button("+");
        plus.getStyleClass().addAll("ka-btn", "ka-btn-sm");
        plus.setOnAction(e -> ctx.cart.setQuantity(item, item.getQuantity() + 1));
        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);
        Button remove = new Button();
        remove.setGraphic(new FontIcon("fth-trash-2:15"));
        remove.getStyleClass().addAll("ka-icon-btn");
        remove.setOnAction(e -> ctx.cart.remove(item));
        qtyRow.getChildren().addAll(minus, qty, plus, spacer, remove);

        HBox priceRow = new HBox(price, new Region());
        HBox.setHgrow(priceRow.getChildren().get(1), javafx.scene.layout.Priority.ALWAYS);
        card.getChildren().addAll(title, meta, priceRow, qtyRow);
        return card;
    }

    @FXML
    private void handleClose() {
        if (shell != null) {
            shell.hideCart();
        }
    }

    @FXML
    private void handleCheckout() {
        if (shell != null) {
            shell.openCheckout();
        }
    }
}
