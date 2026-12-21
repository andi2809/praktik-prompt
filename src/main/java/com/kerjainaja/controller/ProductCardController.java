package com.kerjainaja.controller;

import com.kerjainaja.MainApp;
import com.kerjainaja.model.Product;
import com.kerjainaja.model.Role;
import com.kerjainaja.model.SavedType;
import com.kerjainaja.model.User;
import com.kerjainaja.service.AppContext;
import com.kerjainaja.util.Formatters;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import org.kordamp.ikonli.javafx.FontIcon;

import java.net.URL;

public class ProductCardController {
    @FXML private VBox root;
    @FXML private StackPane imageWrap;
    @FXML private ImageView imageView;
    @FXML private Label imageFallback;
    @FXML private Label categoryLabel;
    @FXML private Button saveBtn;
    @FXML private Label titleLabel;
    @FXML private Label descLabel;
    @FXML private Label providerInitials;
    @FXML private Label providerLabel;
    @FXML private Label ratingLabel;
    @FXML private Label priceLabel;
    @FXML private Button addCartBtn;

    private final AppContext ctx = AppContext.get();
    private Product product;
    private MainController shell;

    @FXML
    private void initialize() {
        Rectangle clip = new Rectangle(221, 148);
        clip.setArcWidth(20);
        clip.setArcHeight(20);
        imageView.setClip(clip);
        imageWrap.setOnMouseClicked(this::handleOpen);
    }

    public void setProduct(Product product, MainController shell) {
        this.product = product;
        this.shell = shell;
        refresh();
    }

    public void refresh() {
        if (product == null) {
            return;
        }
        categoryLabel.setText(product.getCategory().toUpperCase());
        titleLabel.setText(product.getTitle());
        descLabel.setText(Formatters.truncate(product.getShortDescription().isBlank()
                ? product.getDescription() : product.getShortDescription(), 96));
        priceLabel.setText(Formatters.currency(product.getPrice()));

        String providerName = ctx.userName(product.getProviderId());
        providerLabel.setText(providerName);
        providerInitials.setText(Formatters.initials(providerName));

        int count = ctx.catalog.reviewCount(product.getId());
        ratingLabel.setText(count == 0
                ? "Baru"
                : String.format("%.1f (%d)", ctx.catalog.averageRating(product.getId()), count));

        loadImage(product.getImage());
        refreshSaved();
    }

    private void loadImage(String path) {
        if (path == null || path.isBlank()) {
            imageView.setVisible(false);
            imageFallback.setVisible(true);
            return;
        }
        URL url = MainApp.class.getResource("/" + path);
        if (url == null) {
            imageView.setVisible(false);
            imageFallback.setVisible(true);
            return;
        }
        Image image = new Image(url.toExternalForm(), 442, 296, true, true, true);
        imageView.setImage(image);
        imageView.setVisible(true);
        imageFallback.setVisible(false);
    }

    private void refreshSaved() {
        User user = ctx.currentUser.get();
        boolean saved = user != null
                && ctx.catalog.isSaved(user.getId(), SavedType.SERVICE, product.getId());
        saveBtn.getStyleClass().remove("saved");
        if (saved) {
            saveBtn.getStyleClass().add("saved");
        }
    }

    @FXML
    private void handleOpen(MouseEvent event) {
        if (product != null && shell != null) {
            shell.openProductDetail(product);
        }
    }

    @FXML
    private void handleSave() {
        if (product == null || shell == null) {
            return;
        }
        User user = ctx.currentUser.get();
        if (user == null) {
            shell.requireLogin("Masuk dulu untuk menyimpan jasa.");
            return;
        }
        ctx.catalog.toggleSaved(user.getId(), SavedType.SERVICE, product.getId());
        refreshSaved();
        boolean saved = ctx.catalog.isSaved(user.getId(), SavedType.SERVICE, product.getId());
        shell.toast(saved ? "Jasa disimpan." : "Dihapus dari simpanan.", "success");
    }

    @FXML
    private void handleAddCart() {
        if (product == null || shell == null) {
            return;
        }
        User user = ctx.currentUser.get();
        if (user == null) {
            shell.requireLogin("Masuk dulu untuk menambahkan jasa ke keranjang.");
            return;
        }
        if (user.getRole() == Role.PROVIDER) {
            shell.toast("Pesanan jasa hanya dapat dibuat dengan akun klien.", "warning");
            return;
        }
        shell.addToCart(product, product.firstPackage());
    }
}
