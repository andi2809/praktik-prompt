package com.kerjainaja.controller;

import com.kerjainaja.MainApp;
import com.kerjainaja.model.AppNotification;
import com.kerjainaja.model.Conversation;
import com.kerjainaja.model.PackageOption;
import com.kerjainaja.model.Product;
import com.kerjainaja.model.Role;
import com.kerjainaja.model.User;
import com.kerjainaja.service.AppContext;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import javafx.util.Duration;
import org.kordamp.ikonli.javafx.FontIcon;

import java.net.URL;

public class MainController {
    @FXML private StackPane rootStack;
    @FXML private Button brandBtn;
    @FXML private Button navCatalog;
    @FXML private Button navProjects;
    @FXML private Button navOrders;
    @FXML private Button navServices;
    @FXML private Button navMessages;
    @FXML private Button navSaved;
    @FXML private TextField searchField;
    @FXML private Button notifBtn;
    @FXML private Label notifBadge;
    @FXML private Button cartBtn;
    @FXML private Label cartCountLabel;
    @FXML private Button loginBtn;
    @FXML private Button registerBtn;
    @FXML private MenuButton userMenu;
    @FXML private ScrollPane contentScroll;
    @FXML private VBox contentHost;
    @FXML private StackPane cartOverlay;
    @FXML private Region cartScrim;
    @FXML private VBox cartPanel;
    @FXML private CartPanelController cartPanelController;
    @FXML private StackPane toastHost;

    private final AppContext ctx = AppContext.get();
    private boolean cartVisible;
    private Object currentViewController;
    private String activeNav = "";
    private String pendingCatalogQuery = "";
    private Conversation pendingConversation;

    @FXML
    private void initialize() {
        StackPane.setAlignment(cartPanel, Pos.CENTER_RIGHT);
        if (cartPanelController != null) {
            cartPanelController.setShell(this);
        }
        cartCountLabel.textProperty().bind(ctx.cart.countProperty().asString());
        ctx.currentUser.addListener((obs, old, user) -> {
            applyAuthState();
            updateBadges();
        });
        ctx.notifications.addListener((ListChangeListener<AppNotification>) change -> updateBadges());
        applyAuthState();
        updateBadges();
        showCatalog("");
    }

    // ---------- Shell helpers ----------

    public Window window() {
        return rootStack.getScene() == null ? null : rootStack.getScene().getWindow();
    }

    public User currentUser() {
        return ctx.currentUser.get();
    }

    public void updateBadges() {
        User user = ctx.currentUser.get();
        if (user == null) {
            notifBadge.setText("0");
            notifBadge.setVisible(false);
            notifBadge.setManaged(false);
            return;
        }
        int unread = ctx.notificationService.unreadCount(user);
        notifBadge.setText(String.valueOf(unread));
        notifBadge.setVisible(unread > 0);
        notifBadge.setManaged(unread > 0);
    }

    private void applyAuthState() {
        User user = ctx.currentUser.get();
        boolean loggedIn = user != null;
        boolean provider = loggedIn && user.getRole() == Role.PROVIDER;
        toggle(loginBtn, !loggedIn);
        toggle(registerBtn, !loggedIn);
        toggle(userMenu, loggedIn);
        toggle(notifBtn, loggedIn);
        toggle(navOrders, loggedIn);
        toggle(navServices, provider);
        toggle(navMessages, loggedIn);
        toggle(navSaved, loggedIn);
        navOrders.setText(provider ? "Pesanan Masuk" : "Pesanan");
        if (loggedIn) {
            userMenu.setText(user.initials());
            buildUserMenu(user, provider);
        }
    }

    private void buildUserMenu(User user, boolean provider) {
        userMenu.getItems().clear();
        MenuItem dashboard = new MenuItem("Dasbor", new FontIcon("fth-home:15"));
        dashboard.setOnAction(e -> navigateDashboard());
        MenuItem saved = new MenuItem("Tersimpan", new FontIcon("fth-bookmark:15"));
        saved.setOnAction(e -> navigateSaved());
        MenuItem notifications = new MenuItem("Notifikasi", new FontIcon("fth-bell:15"));
        notifications.setOnAction(e -> navigateNotifications());
        MenuItem settings = new MenuItem("Pengaturan", new FontIcon("fth-settings:15"));
        settings.setOnAction(e -> navigateSettings());
        MenuItem logout = new MenuItem("Keluar", new FontIcon("fth-log-out:15"));
        logout.setOnAction(e -> logout());
        userMenu.getItems().addAll(dashboard);
        if (provider) {
            MenuItem services = new MenuItem("Layanan Saya", new FontIcon("fth-layers:15"));
            services.setOnAction(e -> navigateServices());
            userMenu.getItems().add(services);
        }
        userMenu.getItems().addAll(saved, notifications, settings, new SeparatorMenuItem(), logout);
    }

    private void toggle(Node node, boolean visible) {
        if (node == null) {
            return;
        }
        node.setVisible(visible);
        node.setManaged(visible);
    }

    private void setActiveNav(String key) {
        activeNav = key;
        String[] all = {"catalog", "projects", "orders", "services", "messages", "saved"};
        for (String k : all) {
            Button btn = switch (k) {
                case "catalog" -> navCatalog;
                case "projects" -> navProjects;
                case "orders" -> navOrders;
                case "services" -> navServices;
                case "messages" -> navMessages;
                case "saved" -> navSaved;
                default -> null;
            };
            if (btn != null) {
                btn.getStyleClass().remove("active");
                if (k.equals(key)) {
                    btn.getStyleClass().add("active");
                }
            }
        }
    }

    private void showView(String fxmlName, String navKey) {
        try {
            URL url = MainApp.class.getResource("/fxml/" + fxmlName);
            if (url == null) {
                throw new IllegalStateException("FXML tidak ditemukan: " + fxmlName);
            }
            FXMLLoader loader = new FXMLLoader(url);
            Node view = loader.load();
            currentViewController = loader.getController();
            if (currentViewController instanceof ShellAware aware) {
                aware.setShell(this);
            }
            if (currentViewController instanceof CatalogController catalogController) {
                catalogController.setQuery(pendingCatalogQuery);
                pendingCatalogQuery = "";
            }
            if (currentViewController instanceof MessagesController messagesController && pendingConversation != null) {
                messagesController.selectConversation(pendingConversation);
                pendingConversation = null;
            }
            contentHost.getChildren().setAll(view);
            contentScroll.setVvalue(0);
            setActiveNav(navKey);
            view.setOpacity(0);
            FadeTransition fade = new FadeTransition(Duration.millis(140), view);
            fade.setFromValue(0);
            fade.setToValue(1);
            fade.play();
        } catch (Exception e) {
            e.printStackTrace();
            showLoadError(e);
        }
    }

    private void showLoadError(Exception e) {
        contentHost.getChildren().setAll(new Label("Gagal memuat tampilan: " + e.getMessage()));
    }

    private void showLoadErrorQuietly(Exception e) {
        toast("Gagal membuka tampilan: " + e.getMessage(), "error");
    }

    // ---------- Toast ----------

    public void toast(String message, String type) {
        if (message == null || message.isBlank()) {
            return;
        }
        HBox box = new HBox(9);
        box.setAlignment(Pos.CENTER_LEFT);
        box.getStyleClass().add("ka-toast");
        String normalized = type == null ? "success" : type;
        String cssType = switch (normalized) {
            case "error" -> "ka-toast-error";
            case "info" -> "ka-toast-info";
            case "warning" -> "ka-toast-warning";
            default -> "";
        };
        if (!cssType.isEmpty()) {
            box.getStyleClass().add(cssType);
        }
        String literal = switch (normalized) {
            case "error" -> "fth-alert-circle:18";
            case "info" -> "fth-info:18";
            case "warning" -> "fth-alert-triangle:18";
            default -> "fth-check-circle:18";
        };
        FontIcon icon = new FontIcon(literal);
        icon.setStyle("-fx-icon-color: white;");
        Label text = new Label(message);
        text.setWrapText(true);
        text.getStyleClass().add("ka-toast-text");
        box.getChildren().addAll(icon, text);
        box.setOpacity(0);
        box.setTranslateY(12);
        toastHost.getChildren().add(box);
        while (toastHost.getChildren().size() > 3) {
            toastHost.getChildren().remove(0);
        }

        FadeTransition fadeIn = new FadeTransition(Duration.millis(160), box);
        fadeIn.setToValue(1);
        TranslateTransition slideIn = new TranslateTransition(Duration.millis(160), box);
        slideIn.setToY(0);
        ParallelTransition enter = new ParallelTransition(fadeIn, slideIn);
        PauseTransition pause = new PauseTransition(Duration.seconds(3.6));
        FadeTransition fadeOut = new FadeTransition(Duration.millis(180), box);
        fadeOut.setToValue(0);
        ParallelTransition exit = new ParallelTransition(fadeOut);
        exit.setOnFinished(e -> toastHost.getChildren().remove(box));
        SequentialTransition sequence = new SequentialTransition(enter, pause, exit);
        sequence.play();
    }

    private void pulse(Node node) {
        if (node == null) {
            return;
        }
        ScaleTransition grow = new ScaleTransition(Duration.millis(110), node);
        grow.setToX(1.12);
        grow.setToY(1.12);
        ScaleTransition shrink = new ScaleTransition(Duration.millis(130), node);
        shrink.setToX(1.0);
        shrink.setToY(1.0);
        new SequentialTransition(grow, shrink).play();
    }

    // ---------- Cart / checkout ----------

    public void addToCart(Product product, PackageOption pkg) {
        User user = ctx.currentUser.get();
        if (user == null) {
            requireLogin("Masuk dulu untuk menambahkan jasa ke keranjang.");
            return;
        }
        if (user.getRole() == Role.PROVIDER) {
            toast("Pesanan jasa hanya dapat dibuat dengan akun klien.", "warning");
            return;
        }
        if (product == null) {
            return;
        }
        ctx.cart.add(product, pkg == null ? product.firstPackage() : pkg);
        toast("Ditambahkan ke keranjang: " + product.getTitle(), "success");
        pulse(cartBtn);
    }

    public void showCart() {
        if (cartVisible) {
            return;
        }
        cartVisible = true;
        cartOverlay.setManaged(true);
        cartOverlay.setVisible(true);
        StackPane.setAlignment(cartPanel, Pos.CENTER_RIGHT);
        cartPanel.setTranslateX(390);
        cartScrim.setOpacity(0);
        TranslateTransition slide = new TranslateTransition(Duration.millis(190), cartPanel);
        slide.setToX(0);
        FadeTransition fade = new FadeTransition(Duration.millis(160), cartScrim);
        fade.setToValue(1);
        new ParallelTransition(slide, fade).play();
    }

    public void hideCart() {
        if (!cartVisible) {
            return;
        }
        cartVisible = false;
        TranslateTransition slide = new TranslateTransition(Duration.millis(170), cartPanel);
        slide.setToX(390);
        FadeTransition fade = new FadeTransition(Duration.millis(160), cartScrim);
        fade.setToValue(0);
        ParallelTransition exit = new ParallelTransition(slide, fade);
        exit.setOnFinished(e -> {
            cartOverlay.setVisible(false);
            cartOverlay.setManaged(false);
        });
        exit.play();
    }

    public void openCheckout() {
        User user = ctx.currentUser.get();
        if (user == null) {
            requireLogin("Masuk dulu untuk melakukan checkout.");
            return;
        }
        if (user.getRole() != Role.CLIENT) {
            toast("Checkout hanya tersedia untuk akun klien.", "warning");
            return;
        }
        if (ctx.cart.getItems().isEmpty()) {
            toast("Keranjang masih kosong.", "info");
            return;
        }
        CheckoutModalController.show(window(), this, orders -> {
            hideCart();
            navigateOrders();
        });
    }

    // ---------- Dialogs / auth ----------

    public void openProductDetail(Product product) {
        ProductDetailDialog.show(window(), product, this);
    }

    public void requireLogin(String reason) {
        if (ctx.currentUser.get() != null) {
            return;
        }
        if (reason != null && !reason.isBlank()) {
            toast(reason, "info");
        }
        AuthDialogController.show(window(), false, this::handleAuthSuccess);
    }

    public void openAuth(boolean registerMode) {
        AuthDialogController.show(window(), registerMode, this::handleAuthSuccess);
    }

    private void handleAuthSuccess(User user) {
        applyAuthState();
        updateBadges();
        toast("Selamat datang, " + user.firstName() + "!", "success");
        if (!user.isOnboardingComplete()) {
            OnboardingDialogController.show(window(), completed -> {
                applyAuthState();
                updateBadges();
                navigateDashboard();
            });
        } else {
            navigateDashboard();
        }
    }

    @FXML
    private void handleLogin() {
        openAuth(false);
    }

    @FXML
    private void handleRegister() {
        openAuth(true);
    }

    public void logout() {
        ctx.auth.logout();
        applyAuthState();
        updateBadges();
        hideCart();
        toast("Kamu telah keluar.", "info");
        navigateCatalog();
    }

    public void refreshShell() {
        applyAuthState();
        updateBadges();
    }

    public void resetDemo() {
        ctx.resetDemoData();
        applyAuthState();
        updateBadges();
        hideCart();
        toast("Data demo berhasil direset.", "success");
        navigateCatalog();
    }

    // ---------- Navigation handlers ----------

    @FXML
    private void handleBrand() {
        navigateCatalog();
    }

    @FXML
    private void handleNavCatalog() {
        navigateCatalog();
    }

    @FXML
    private void handleNavProjects() {
        navigateProjects();
    }

    @FXML
    private void handleNavOrders() {
        navigateOrders();
    }

    @FXML
    private void handleNavServices() {
        navigateServices();
    }

    @FXML
    private void handleNavMessages() {
        navigateMessages();
    }

    @FXML
    private void handleNavSaved() {
        navigateSaved();
    }

    @FXML
    private void handleNavNotifications() {
        navigateNotifications();
    }

    @FXML
    private void handleOpenCart() {
        showCart();
    }

    @FXML
    private void handleCloseCart() {
        hideCart();
    }

    @FXML
    private void handleSearch() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim();
        showCatalog(query);
    }

    public void navigateCatalog() {
        showCatalog("");
    }

    public void showCatalog(String query) {
        pendingCatalogQuery = query == null ? "" : query;
        showView("CatalogView.fxml", "catalog");
    }

    public void navigateProjects() {
        showView("ProjectsView.fxml", "projects");
    }

    public void navigateOrders() {
        if (ctx.currentUser.get() == null) {
            requireLogin("Masuk dulu untuk melihat pesanan.");
            return;
        }
        showView("OrdersView.fxml", "orders");
    }

    public void navigateServices() {
        if (ctx.currentUser.get() == null) {
            requireLogin("Masuk dulu untuk mengelola layanan.");
            return;
        }
        if (ctx.currentUser.get().getRole() != Role.PROVIDER) {
            toast("Halaman layanan hanya untuk akun penyedia.", "warning");
            return;
        }
        showView("ServicesView.fxml", "services");
    }

    public void navigateMessages() {
        if (ctx.currentUser.get() == null) {
            requireLogin("Masuk dulu untuk membaca pesan.");
            return;
        }
        showView("MessagesView.fxml", "messages");
    }

    public void navigateSaved() {
        if (ctx.currentUser.get() == null) {
            requireLogin("Masuk dulu untuk melihat item tersimpan.");
            return;
        }
        showView("SavedView.fxml", "");
    }

    public void navigateDashboard() {
        if (ctx.currentUser.get() == null) {
            requireLogin("Masuk dulu untuk membuka dasbor.");
            return;
        }
        showView("DashboardView.fxml", "");
    }

    public void navigateNotifications() {
        if (ctx.currentUser.get() == null) {
            requireLogin("Masuk dulu untuk melihat notifikasi.");
            return;
        }
        showView("NotificationsView.fxml", "");
    }

    public void navigateSettings() {
        if (ctx.currentUser.get() == null) {
            requireLogin("Masuk dulu untuk membuka pengaturan.");
            return;
        }
        showView("SettingsView.fxml", "");
    }

    public void navigateTo(String key) {
        String destination = key == null ? "" : key.trim().toLowerCase();
        switch (destination) {
            case "orders", "order" -> navigateOrders();
            case "messages", "message" -> navigateMessages();
            case "projects", "project" -> navigateProjects();
            case "services", "service" -> navigateServices();
            case "saved" -> navigateSaved();
            case "notifications" -> navigateNotifications();
            case "settings" -> navigateSettings();
            case "dashboard" -> navigateDashboard();
            default -> navigateCatalog();
        }
    }

    public void openConversation(String otherUserId, String relatedServiceId) {
        User user = ctx.currentUser.get();
        if (user == null) {
            requireLogin("Masuk dulu untuk menghubungi penyedia.");
            return;
        }
        try {
            Conversation conversation = ctx.messagingService.openConversation(user, otherUserId, relatedServiceId);
            pendingConversation = conversation;
            navigateMessages();
        } catch (RuntimeException e) {
            toast(e.getMessage() == null ? "Tidak dapat membuka percakapan." : e.getMessage(), "error");
        }
    }

    public void refreshCurrentView() {
        if (currentViewController instanceof CatalogController) {
            showCatalog(searchField.getText() == null ? "" : searchField.getText().trim());
        } else if (currentViewController instanceof ProjectsController) {
            navigateProjects();
        } else if (currentViewController instanceof OrdersController) {
            navigateOrders();
        } else if (currentViewController instanceof ServicesController) {
            navigateServices();
        } else if (currentViewController instanceof MessagesController) {
            navigateMessages();
        } else if (currentViewController instanceof SavedController) {
            navigateSaved();
        } else if (currentViewController instanceof NotificationsController) {
            navigateNotifications();
        } else if (currentViewController instanceof DashboardController) {
            navigateDashboard();
        } else if (currentViewController instanceof SettingsController) {
            navigateSettings();
        } else {
            navigateCatalog();
        }
    }
}
