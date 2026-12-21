package com.kerjainaja.controller;

import com.kerjainaja.MainApp;
import com.kerjainaja.model.Product;
import com.kerjainaja.model.Project;
import com.kerjainaja.model.ProjectStatus;
import com.kerjainaja.model.SavedItem;
import com.kerjainaja.model.SavedType;
import com.kerjainaja.model.ServiceStatus;
import com.kerjainaja.model.User;
import com.kerjainaja.service.AppContext;
import com.kerjainaja.util.Formatters;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.collections.ListChangeListener;
import javafx.collections.WeakListChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.javafx.FontIcon;

import java.net.URL;
import java.util.List;
import java.util.Locale;

public class SavedController implements ShellAware {
    private static final double PROJECT_CARD_WIDTH = 340;

    @FXML private Button servicesTabBtn;
    @FXML private Button projectsTabBtn;
    @FXML private FlowPane savedGrid;
    @FXML private VBox emptyBox;
    @FXML private Label emptyTitle;
    @FXML private Label emptyText;
    @FXML private Button browseBtn;

    private final AppContext ctx = AppContext.get();
    private MainController shell;
    private boolean showProjects;
    private boolean refreshing;
    private boolean listenersAttached;

    // Strong references keep the weakly registered listeners alive while this view is mounted.
    private final ChangeListener<User> userListener = (obs, oldUser, newUser) -> refreshIfReady();
    private final ListChangeListener<SavedItem> savedListener = change -> refreshIfReady();
    private final ListChangeListener<Product> productsListener = change -> refreshIfReady();
    private final ListChangeListener<Project> projectsListener = change -> refreshIfReady();

    @FXML
    private void initialize() {
        if (savedGrid != null) {
            savedGrid.setMaxWidth(Double.MAX_VALUE);
            savedGrid.prefWrapLengthProperty().bind(savedGrid.widthProperty());
        }
    }

    @Override
    public void setShell(MainController shell) {
        this.shell = shell;
        if (!listenersAttached) {
            listenersAttached = true;
            ctx.currentUser.addListener(new WeakChangeListener<>(userListener));
            ctx.savedItems.addListener(new WeakListChangeListener<>(savedListener));
            ctx.products.addListener(new WeakListChangeListener<>(productsListener));
            ctx.projects.addListener(new WeakListChangeListener<>(projectsListener));
        }
        refresh();
    }

    private void refreshIfReady() {
        if (shell != null) {
            refresh();
        }
    }

    @FXML
    private void handleServicesTab() {
        if (!showProjects) {
            return;
        }
        showProjects = false;
        refresh();
    }

    @FXML
    private void handleProjectsTab() {
        if (showProjects) {
            return;
        }
        showProjects = true;
        refresh();
    }

    @FXML
    private void handleBrowse() {
        if (shell == null) {
            return;
        }
        if (showProjects) {
            shell.navigateProjects();
        } else {
            shell.navigateCatalog();
        }
    }

    private void refresh() {
        if (refreshing || savedGrid == null) {
            return;
        }
        refreshing = true;
        try {
            updateTabStyles();
            savedGrid.getChildren().clear();
            User user = ctx.currentUser.get();
            if (user != null && showProjects) {
                List<SavedItem> saved = ctx.catalog.savedFor(user.getId(), SavedType.PROJECT);
                for (SavedItem item : saved) {
                    if (item == null) {
                        continue;
                    }
                    Project project = ctx.projectById(item.getItemId());
                    if (project != null) {
                        savedGrid.getChildren().add(buildProjectCard(project, item, user));
                    }
                }
            } else if (user != null) {
                List<SavedItem> saved = ctx.catalog.savedFor(user.getId(), SavedType.SERVICE);
                for (SavedItem item : saved) {
                    if (item == null) {
                        continue;
                    }
                    Product product = ctx.productById(item.getItemId());
                    if (product == null || product.getStatus() != ServiceStatus.ACTIVE) {
                        continue;
                    }
                    try {
                        URL cardUrl = MainApp.class.getResource("/fxml/ProductCard.fxml");
                        FXMLLoader loader = new FXMLLoader(cardUrl);
                        Node card = loader.load();
                        ProductCardController controller = loader.getController();
                        controller.setProduct(product, shell);
                        savedGrid.getChildren().add(card);
                    } catch (Exception cardError) {
                        toastError("Gagal menampilkan salah satu jasa tersimpan.");
                    }
                }
            }

            boolean empty = savedGrid.getChildren().isEmpty();
            savedGrid.setVisible(!empty);
            savedGrid.setManaged(!empty);
            if (emptyBox != null) {
                emptyBox.setVisible(empty);
                emptyBox.setManaged(empty);
            }
            applyEmptyCopy(user == null);
        } catch (RuntimeException e) {
            toastError("Gagal memuat item tersimpan: "
                    + (e.getMessage() == null ? "terjadi kesalahan." : e.getMessage()));
        } finally {
            refreshing = false;
        }
    }

    private void updateTabStyles() {
        if (servicesTabBtn != null) {
            servicesTabBtn.getStyleClass().remove("active");
            if (!showProjects) {
                servicesTabBtn.getStyleClass().add("active");
            }
        }
        if (projectsTabBtn != null) {
            projectsTabBtn.getStyleClass().remove("active");
            if (showProjects) {
                projectsTabBtn.getStyleClass().add("active");
            }
        }
    }

    private void applyEmptyCopy(boolean loggedOut) {
        if (loggedOut) {
            if (emptyTitle != null) {
                emptyTitle.setText("Masuk dulu untuk melihat item tersimpan");
            }
            if (emptyText != null) {
                emptyText.setText("Item yang kamu simpan akan muncul di sini setelah kamu masuk.");
            }
            if (browseBtn != null) {
                browseBtn.setVisible(false);
                browseBtn.setManaged(false);
            }
            return;
        }
        if (browseBtn != null) {
            browseBtn.setVisible(true);
            browseBtn.setManaged(true);
            browseBtn.setText(showProjects ? "Lihat Proyek" : "Jelajahi Jasa");
        }
        if (showProjects) {
            if (emptyTitle != null) {
                emptyTitle.setText("Belum ada proyek tersimpan");
            }
            if (emptyText != null) {
                emptyText.setText("Simpan proyek yang menarik minatmu agar tidak terlewat.");
            }
        } else {
            if (emptyTitle != null) {
                emptyTitle.setText("Belum ada jasa tersimpan");
            }
            if (emptyText != null) {
                emptyText.setText("Simpan jasa favoritmu dari katalog agar mudah ditemukan kembali.");
            }
        }
    }

    private VBox buildProjectCard(Project project, SavedItem saved, User user) {
        VBox card = new VBox(8);
        card.getStyleClass().add("ka-card");
        card.setPrefWidth(PROJECT_CARD_WIDTH);
        card.setMinWidth(PROJECT_CARD_WIDTH);
        card.setMaxWidth(PROJECT_CARD_WIDTH);

        String categoryText = project.getCategory() == null || project.getCategory().isBlank()
                ? "PROYEK" : project.getCategory().toUpperCase(Locale.ROOT);
        Label category = new Label(categoryText);
        category.getStyleClass().add("ka-product-category");
        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);
        ProjectStatus status = project.getStatus() == null ? ProjectStatus.OPEN : project.getStatus();
        Label statusBadge = new Label(status.label());
        statusBadge.getStyleClass().add("ka-badge");
        if (status == ProjectStatus.OPEN) {
            statusBadge.getStyleClass().add("ka-badge-success");
        }
        HBox top = new HBox(8, category, topSpacer, statusBadge);
        top.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label(project.getTitle() == null ? "" : project.getTitle());
        title.getStyleClass().add("ka-h3");
        title.setWrapText(true);
        title.setMaxWidth(Double.MAX_VALUE);
        card.getChildren().addAll(top, title);

        String description = project.getDescription();
        if (description != null && !description.isBlank()) {
            Label desc = new Label(Formatters.truncate(description, 130));
            desc.getStyleClass().add("ka-muted");
            desc.setWrapText(true);
            card.getChildren().add(desc);
        }

        Label budgetCaption = new Label("Anggaran");
        budgetCaption.getStyleClass().add("ka-muted");
        Region budgetSpacer = new Region();
        HBox.setHgrow(budgetSpacer, Priority.ALWAYS);
        Label budget = new Label(Formatters.currency(project.getBudget()));
        budget.getStyleClass().add("ka-price");
        HBox budgetRow = new HBox(8, budgetCaption, budgetSpacer, budget);
        budgetRow.setAlignment(Pos.CENTER_LEFT);

        Label client = new Label("Klien: " + ctx.userName(project.getClientId()));
        client.getStyleClass().add("ka-muted");
        Label deadline = new Label("Batas waktu: " + Formatters.date(project.getDeadline()));
        deadline.getStyleClass().add("ka-muted");
        card.getChildren().addAll(budgetRow, client, deadline);

        Button removeBtn = new Button("Hapus");
        removeBtn.getStyleClass().addAll("ka-btn", "ka-btn-ghost", "ka-btn-sm");
        removeBtn.setGraphic(new FontIcon("fth-trash-2:14"));
        removeBtn.setOnAction(e -> removeSaved(saved, user));

        Button openBtn = new Button("Lihat Proyek");
        openBtn.getStyleClass().addAll("ka-btn", "ka-btn-outline", "ka-btn-sm");
        openBtn.setOnAction(e -> {
            if (shell != null) {
                shell.navigateProjects();
            }
        });

        Region actionSpacer = new Region();
        HBox.setHgrow(actionSpacer, Priority.ALWAYS);
        HBox actions = new HBox(8, removeBtn, actionSpacer, openBtn);
        actions.setAlignment(Pos.CENTER_LEFT);
        card.getChildren().add(actions);
        return card;
    }

    private void removeSaved(SavedItem item, User user) {
        if (item == null || user == null || !user.getId().equals(item.getUserId())) {
            return;
        }
        try {
            // The savedItems listener refreshes the grid synchronously after removal.
            ctx.savedItems.remove(item);
            if (shell != null) {
                shell.toast("Proyek dihapus dari simpanan.", "success");
            }
        } catch (RuntimeException e) {
            toastError("Gagal menghapus item tersimpan.");
        }
    }

    private void toastError(String message) {
        if (shell != null) {
            shell.toast(message, "error");
        }
    }
}
