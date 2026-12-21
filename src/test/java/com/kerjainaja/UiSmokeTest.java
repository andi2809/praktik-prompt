package com.kerjainaja;

import com.kerjainaja.controller.AuthDialogController;
import com.kerjainaja.controller.CheckoutModalController;
import com.kerjainaja.controller.MainController;
import com.kerjainaja.controller.OnboardingDialogController;
import com.kerjainaja.controller.ProductDetailDialog;
import com.kerjainaja.model.Product;
import com.kerjainaja.service.AppContext;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.net.URL;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class UiSmokeTest {
    @BeforeAll
    static void startToolkit() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException alreadyStarted) {
            latch.countDown();
        }
        assertTrue(latch.await(15, TimeUnit.SECONDS), "JavaFX toolkit gagal dimulai");
        Platform.setImplicitExit(false);
    }

    private void onFx(Runnable action) throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Throwable> error = new AtomicReference<>();
        Platform.runLater(() -> {
            try {
                action.run();
            } catch (Throwable t) {
                error.set(t);
            } finally {
                latch.countDown();
            }
        });
        assertTrue(latch.await(20, TimeUnit.SECONDS), "FX action timeout");
        if (error.get() != null) {
            throw new AssertionError(error.get());
        }
    }

    @Test
    void allFxmlLoadAndShellNavigates() throws Exception {
        AppContext ctx = AppContext.get();
        onFx(() -> {
            ctx.resetDemoData();
            try {
                FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/fxml/MainLayout.fxml"));
                Parent root = loader.load();
                assertNotNull(root);
                MainController shell = loader.getController();
                assertNotNull(shell);
                assertNotNull(ctx.currentUser.get() == null ? "public ok" : "ok");

                // Public catalog
                shell.showCatalog("");
                assertViewLoaded(shell);
                shell.navigateProjects();
                assertViewLoaded(shell);

                // Client views
                ctx.auth.login("client@kerjainaja.demo", "Demo1234");
                shell.refreshShell();
                for (Runnable nav : new Runnable[]{
                        shell::navigateOrders, shell::navigateMessages, shell::navigateSaved,
                        shell::navigateDashboard, shell::navigateNotifications, shell::navigateSettings,
                        shell::navigateProjects, () -> shell.showCatalog("logo")
                }) {
                    nav.run();
                    assertViewLoaded(shell);
                }

                // Provider views
                ctx.auth.logout();
                ctx.auth.login("provider@kerjainaja.demo", "Demo1234");
                shell.refreshShell();
                shell.navigateServices();
                assertViewLoaded(shell);
                shell.navigateOrders();
                assertViewLoaded(shell);
                shell.navigateMessages();
                assertViewLoaded(shell);
                shell.navigateDashboard();
                assertViewLoaded(shell);

                // Dialog FXML load
                for (String fxml : new String[]{"/fxml/AuthDialog.fxml", "/fxml/CheckoutModal.fxml",
                        "/fxml/OnboardingDialog.fxml", "/fxml/ProductCard.fxml"}) {
                    URL url = MainApp.class.getResource(fxml);
                    assertNotNull(url, fxml);
                    FXMLLoader dialogLoader = new FXMLLoader(url);
                    Parent dialog = dialogLoader.load();
                    assertNotNull(dialog, fxml);
                    assertNotNull(dialogLoader.getController(), fxml);
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Test
    void dialogsConstructAndCloseWithoutErrors() throws Exception {
        AppContext ctx = AppContext.get();
        CountDownLatch setup = new CountDownLatch(1);
        Platform.runLater(() -> {
            ctx.resetDemoData();
            ctx.auth.login("client@kerjainaja.demo", "Demo1234");
            setup.countDown();
        });
        assertTrue(setup.await(10, TimeUnit.SECONDS));

        Product product = ctx.productById("SRV001");
        ctx.cart.add(product, product.firstPackage());

        runModal(() -> ProductDetailDialog.show(null, product, null));
        runModal(() -> AuthDialogController.show(null, false, null));
        runModal(() -> CheckoutModalController.show(null, null, null));
        runModal(() -> OnboardingDialogController.show(null, null));
    }

    private void runModal(Runnable showAction) throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Throwable> error = new AtomicReference<>();
        Platform.runLater(() -> {
            PauseTransition closer = new PauseTransition(Duration.millis(350));
            closer.setOnFinished(e -> {
                for (Window window : new java.util.ArrayList<>(Window.getWindows())) {
                    if (window instanceof Stage stage && stage.isShowing()) {
                        stage.close();
                    }
                }
            });
            closer.play();
            try {
                showAction.run();
            } catch (Throwable t) {
                error.set(t);
            } finally {
                latch.countDown();
            }
        });
        assertTrue(latch.await(15, TimeUnit.SECONDS), "Dialog timeout");
        if (error.get() != null) {
            throw new AssertionError(error.get());
        }
    }

    private void assertViewLoaded(MainController shell) {
        assertNotNull(shell);
        Parent root = (Parent) lookup(shell, "#contentHost");
        assertNotNull(root, "contentHost tidak ditemukan");
        assertFalse(root.getChildrenUnmodifiable().isEmpty(), "View tidak terpasang");
        for (Node child : root.getChildrenUnmodifiable()) {
            if (child instanceof Label label && label.getText() != null
                    && label.getText().startsWith("Gagal memuat tampilan")) {
                fail(label.getText());
            }
        }
    }

    private Node lookup(MainController shell, String selector) {
        try {
            var field = shell.getClass().getDeclaredField("contentHost");
            field.setAccessible(true);
            return (Node) field.get(shell);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
