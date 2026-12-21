package com.kerjainaja.controller;

import com.kerjainaja.MainApp;
import com.kerjainaja.model.Product;
import com.kerjainaja.model.Review;
import com.kerjainaja.model.Role;
import com.kerjainaja.model.SavedItem;
import com.kerjainaja.model.User;
import com.kerjainaja.service.AppContext;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.collections.ListChangeListener;
import javafx.collections.WeakListChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.util.List;

public class CatalogController implements ShellAware {
    private static final String ALL_CATEGORIES = "Semua kategori";
    private static final String DEFAULT_SORT = "Populer";

    @FXML private Label activeCountLabel;
    @FXML private Label providerCountLabel;
    @FXML private Label categoryCountLabel;
    @FXML private ImageView heroImage;
    @FXML private ComboBox<String> categoryFilter;
    @FXML private ComboBox<String> sortFilter;
    @FXML private Button resetFilterBtn;
    @FXML private Label resultCountLabel;
    @FXML private FlowPane productGrid;
    @FXML private VBox emptyBox;
    @FXML private Label emptyHintLabel;

    private final AppContext ctx = AppContext.get();
    private MainController shell;
    private String query = "";
    private boolean ready;
    private boolean initialized;
    private boolean listenersAttached;
    private boolean refreshing;

    // Strong references keep the weakly registered listeners alive while this view is mounted.
    private final ChangeListener<User> userListener = (obs, oldUser, newUser) -> refreshIfReady();
    private final ListChangeListener<Product> productsListener = change -> refreshIfReady();
    private final ListChangeListener<Review> reviewsListener = change -> refreshIfReady();
    private final ListChangeListener<User> usersListener = change -> refreshIfReady();
    private final ListChangeListener<SavedItem> savedListener = change -> refreshIfReady();

    @FXML
    private void initialize() {
        if (categoryFilter != null) {
            categoryFilter.getItems().setAll(ALL_CATEGORIES);
            categoryFilter.getItems().addAll(AppContext.CATEGORIES);
            categoryFilter.getSelectionModel().selectFirst();
            categoryFilter.valueProperty().addListener((obs, oldValue, newValue) -> onFilterChanged());
        }
        if (sortFilter != null) {
            sortFilter.getItems().setAll("Populer", "Harga terendah", "Harga tertinggi", "Rating tertinggi", "Terbaru");
            sortFilter.getSelectionModel().selectFirst();
            sortFilter.valueProperty().addListener((obs, oldValue, newValue) -> onFilterChanged());
        }
        if (productGrid != null) {
            productGrid.prefWrapLengthProperty().bind(productGrid.widthProperty());
        }
        loadHeroImage();
        ready = true;
    }

    private void loadHeroImage() {
        if (heroImage == null) {
            return;
        }
        URL heroUrl = MainApp.class.getResource("/images/hero.png");
        if (heroUrl == null) {
            heroImage.setVisible(false);
            heroImage.setManaged(false);
            return;
        }
        heroImage.setImage(new Image(heroUrl.toExternalForm(), 360, 360, true, true, true));
    }

    @Override
    public void setShell(MainController shell) {
        this.shell = shell;
        if (!listenersAttached) {
            listenersAttached = true;
            ctx.currentUser.addListener(new WeakChangeListener<>(userListener));
            ctx.products.addListener(new WeakListChangeListener<>(productsListener));
            ctx.reviews.addListener(new WeakListChangeListener<>(reviewsListener));
            ctx.users.addListener(new WeakListChangeListener<>(usersListener));
            ctx.savedItems.addListener(new WeakListChangeListener<>(savedListener));
        }
        initialized = true;
        refresh(false);
    }

    public void setQuery(String query) {
        String normalized = query == null ? "" : query.trim();
        if (normalized.equals(this.query)) {
            return;
        }
        this.query = normalized;
        if (initialized) {
            refresh(false);
        }
    }

    private void onFilterChanged() {
        if (!ready || refreshing) {
            return;
        }
        refresh(false);
    }

    private void refreshIfReady() {
        if (initialized) {
            refresh(false);
        }
    }

    private void refresh(boolean clearQuery) {
        if (refreshing || productGrid == null) {
            return;
        }
        refreshing = true;
        try {
            if (clearQuery) {
                query = "";
            }
            updateHeroStats();

            String category = categoryFilter == null || categoryFilter.getValue() == null
                    ? ALL_CATEGORIES : categoryFilter.getValue();
            String sort = sortFilter == null || sortFilter.getValue() == null
                    ? DEFAULT_SORT : sortFilter.getValue();
            List<Product> products = ctx.catalog.filterProducts(query, category, sort);

            productGrid.getChildren().clear();
            for (Product product : products) {
                if (product == null) {
                    continue;
                }
                try {
                    URL cardUrl = MainApp.class.getResource("/fxml/ProductCard.fxml");
                    FXMLLoader loader = new FXMLLoader(cardUrl);
                    Node card = loader.load();
                    ProductCardController controller = loader.getController();
                    controller.setProduct(product, shell);
                    productGrid.getChildren().add(card);
                } catch (Exception cardError) {
                    toastError("Gagal menampilkan salah satu jasa.");
                }
            }

            boolean hasProducts = !productGrid.getChildren().isEmpty();
            productGrid.setVisible(hasProducts);
            productGrid.setManaged(hasProducts);
            if (emptyBox != null) {
                emptyBox.setVisible(!hasProducts);
                emptyBox.setManaged(!hasProducts);
            }
            if (emptyHintLabel != null) {
                emptyHintLabel.setText(emptyHint(category));
            }
            updateResultCount(products.size(), category);
            if (resetFilterBtn != null) {
                boolean atDefault = query.isBlank() && ALL_CATEGORIES.equals(category) && DEFAULT_SORT.equals(sort);
                resetFilterBtn.setDisable(atDefault);
            }
        } catch (RuntimeException e) {
            toastError("Gagal memuat katalog: "
                    + (e.getMessage() == null ? "terjadi kesalahan." : e.getMessage()));
        } finally {
            refreshing = false;
        }
    }

    private String emptyHint(String category) {
        if (!query.isBlank()) {
            return "Tidak ada jasa yang cocok dengan \u201C" + query
                    + "\u201D. Coba kata kunci lain atau reset filter.";
        }
        if (!ALL_CATEGORIES.equals(category)) {
            return "Belum ada jasa aktif di kategori " + category + ". Coba kategori lain atau reset filter.";
        }
        return "Belum ada jasa yang dapat ditampilkan saat ini.";
    }

    private void updateResultCount(int count, String category) {
        if (resultCountLabel == null) {
            return;
        }
        StringBuilder text = new StringBuilder();
        text.append(count).append(" jasa tersedia");
        if (!query.isBlank()) {
            text.append(" untuk \u201C").append(query).append("\u201D");
        }
        if (!ALL_CATEGORIES.equals(category)) {
            text.append(" di ").append(category);
        }
        resultCountLabel.setText(text.toString());
    }

    private void updateHeroStats() {
        if (activeCountLabel != null) {
            activeCountLabel.setText(String.valueOf(ctx.catalog.activeProducts().size()));
        }
        if (providerCountLabel != null) {
            int providers = 0;
            for (User user : ctx.users) {
                if (user != null && user.getRole() == Role.PROVIDER) {
                    providers++;
                }
            }
            providerCountLabel.setText(String.valueOf(providers));
        }
        if (categoryCountLabel != null) {
            categoryCountLabel.setText(String.valueOf(AppContext.CATEGORIES.size()));
        }
    }

    private void toastError(String message) {
        if (shell != null) {
            shell.toast(message, "error");
        }
    }

    @FXML
    private void handleResetFilter() {
        if (shell != null) {
            shell.showCatalog("");
            return;
        }
        query = "";
        if (categoryFilter != null) {
            categoryFilter.getSelectionModel().selectFirst();
        }
        if (sortFilter != null) {
            sortFilter.getSelectionModel().selectFirst();
        }
        refresh(true);
    }
}
