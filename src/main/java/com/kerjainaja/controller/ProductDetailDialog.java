package com.kerjainaja.controller;

import com.kerjainaja.MainApp;
import com.kerjainaja.model.PackageOption;
import com.kerjainaja.model.Product;
import com.kerjainaja.model.Review;
import com.kerjainaja.model.Role;
import com.kerjainaja.model.SavedType;
import com.kerjainaja.model.ServiceStatus;
import com.kerjainaja.model.User;
import com.kerjainaja.service.AppContext;
import com.kerjainaja.util.Formatters;
import javafx.beans.value.ChangeListener;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.kordamp.ikonli.javafx.FontIcon;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ProductDetailDialog {
    private ProductDetailDialog() {
    }

    public static void show(Window owner, Product product, MainController shell) {
        if (product == null) {
            return;
        }
        try {
            AppContext ctx = AppContext.get();
            Product current = ctx.productById(product.getId());
            final Product item = current != null ? current : product;

            Stage stage = new Stage();
            stage.setTitle(item.getTitle() + " — KerjainAja");
            if (owner != null) {
                stage.initOwner(owner);
            }
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setMinWidth(880);
            stage.setMinHeight(560);

            VBox content = new VBox();
            content.getStyleClass().add("ka-page");
            content.setStyle("-fx-padding: 24; -fx-spacing: 16;");

            Button closeBtn = new Button("Tutup");
            closeBtn.getStyleClass().addAll("ka-btn", "ka-btn-ghost", "ka-btn-sm");
            closeBtn.setGraphic(new FontIcon("fth-arrow-left:15"));
            closeBtn.setOnAction(e -> stage.close());
            HBox topBar = new HBox(closeBtn);
            topBar.setAlignment(Pos.CENTER_LEFT);

            // ---------- Left column ----------
            VBox main = new VBox();
            main.getStyleClass().add("ka-detail-main");
            HBox.setHgrow(main, Priority.ALWAYS);

            main.getChildren().add(buildHeroImage(item));

            Label category = new Label(item.getCategory() == null ? "" : item.getCategory().toUpperCase(Locale.ROOT));
            category.getStyleClass().add("ka-eyebrow");

            Label title = new Label(item.getTitle());
            title.getStyleClass().add("ka-h1");
            title.setWrapText(true);

            int reviewCount = ctx.catalog.reviewCount(item.getId());
            double average = ctx.catalog.averageRating(item.getId());
            FontIcon star = new FontIcon("fth-star:14");
            star.setStyle("-fx-icon-color: -star;");
            Label ratingText = new Label(reviewCount == 0
                    ? "Belum ada ulasan"
                    : String.format(Locale.ROOT, "%.1f · %d ulasan", average, reviewCount));
            ratingText.getStyleClass().add("ka-rating");
            HBox ratingRow = new HBox(6, star, ratingText);
            ratingRow.setAlignment(Pos.CENTER_LEFT);

            String providerName = ctx.userName(item.getProviderId());
            User provider = ctx.userById(item.getProviderId());
            StackPane avatar = new StackPane();
            avatar.getStyleClass().add("ka-avatar");
            Label avatarLabel = new Label(provider != null ? provider.initials() : Formatters.initials(providerName));
            avatarLabel.setStyle("-fx-text-fill: -forest; -fx-font-weight: bold;");
            avatar.getChildren().add(avatarLabel);

            VBox providerInfo = new VBox(2);
            Label providerLabel = new Label(providerName);
            providerLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: -ink;");
            StringBuilder providerSub = new StringBuilder();
            if (provider != null && provider.getProfessionalTitle() != null
                    && !provider.getProfessionalTitle().isBlank()) {
                providerSub.append(provider.getProfessionalTitle());
            } else {
                providerSub.append("Penyedia jasa");
            }
            double providerAvg = ctx.catalog.providerAverageRating(item.getProviderId());
            if (providerAvg > 0) {
                providerSub.append(String.format(Locale.ROOT, " · Rating penyedia %.1f", providerAvg));
            }
            Label providerMeta = new Label(providerSub.toString());
            providerMeta.getStyleClass().add("ka-muted");
            providerInfo.getChildren().addAll(providerLabel, providerMeta);
            HBox providerRow = new HBox(10, avatar, providerInfo);
            providerRow.setAlignment(Pos.CENTER_LEFT);

            String descriptionText = item.getDescription() == null || item.getDescription().isBlank()
                    ? item.getShortDescription() : item.getDescription();
            Label description = new Label(descriptionText == null ? "" : descriptionText);
            description.getStyleClass().add("ka-subtitle");
            description.setWrapText(true);

            List<PackageOption> packages = new ArrayList<>();
            if (item.getPackages() != null) {
                for (PackageOption option : item.getPackages()) {
                    if (option != null) {
                        packages.add(option);
                    }
                }
            }
            if (packages.isEmpty()) {
                packages.add(item.firstPackage());
            }

            final PackageOption[] selected = { packages.get(0) };
            Label selectedNameLabel = new Label();
            selectedNameLabel.getStyleClass().add("ka-field-label");
            Label selectedPriceLabel = new Label();
            selectedPriceLabel.getStyleClass().add("ka-price-lg");
            Label selectedMetaLabel = new Label();
            selectedMetaLabel.getStyleClass().add("ka-muted");
            selectedMetaLabel.setWrapText(true);
            VBox featuresBox = new VBox(5);
            List<VBox> packageCards = new ArrayList<>();

            Runnable syncSelection = () -> {
                PackageOption pkg = selected[0];
                selectedNameLabel.setText(pkg.getName());
                selectedPriceLabel.setText(Formatters.currency(pkg.getPrice()));
                selectedMetaLabel.setText(pkg.getDelivery() + " hari · " + pkg.getRevisions() + " revisi");
                featuresBox.getChildren().clear();
                boolean hasFeature = false;
                if (pkg.getFeatures() != null) {
                    for (String feature : pkg.getFeatures()) {
                        if (feature == null || feature.isBlank()) {
                            continue;
                        }
                        hasFeature = true;
                        HBox row = new HBox(7);
                        row.setAlignment(Pos.TOP_LEFT);
                        FontIcon check = new FontIcon("fth-check:13");
                        check.setStyle("-fx-icon-color: -green;");
                        Label featureLabel = new Label(feature);
                        featureLabel.getStyleClass().add("ka-secondary");
                        featureLabel.setWrapText(true);
                        featureLabel.setMaxWidth(250);
                        row.getChildren().addAll(check, featureLabel);
                        featuresBox.getChildren().add(row);
                    }
                }
                if (!hasFeature) {
                    Label none = new Label("Rincian paket akan dikonfirmasi penyedia.");
                    none.getStyleClass().add("ka-muted");
                    none.setWrapText(true);
                    featuresBox.getChildren().add(none);
                }
                for (int i = 0; i < packageCards.size(); i++) {
                    VBox card = packageCards.get(i);
                    card.getStyleClass().remove("selected");
                    if (packages.get(i) == pkg) {
                        card.getStyleClass().add("selected");
                    }
                }
            };

            VBox packageBox = new VBox(10);
            for (int i = 0; i < packages.size(); i++) {
                PackageOption pkg = packages.get(i);
                VBox card = new VBox();
                card.getStyleClass().add("ka-package-option");
                card.setMaxWidth(Double.MAX_VALUE);

                HBox cardTop = new HBox(8);
                cardTop.setAlignment(Pos.CENTER_LEFT);
                Label cardName = new Label(pkg.getName());
                cardName.setStyle("-fx-font-weight: bold; -fx-text-fill: -ink; -fx-font-size: 13px;");
                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);
                Label cardPrice = new Label(Formatters.currency(pkg.getPrice()));
                cardPrice.getStyleClass().add("ka-price");
                cardTop.getChildren().addAll(cardName, spacer, cardPrice);

                Label cardMeta = new Label(pkg.getDelivery() + " hari · " + pkg.getRevisions() + " revisi");
                cardMeta.getStyleClass().add("ka-muted");
                card.getChildren().addAll(cardTop, cardMeta);

                List<String> featureList = new ArrayList<>();
                if (pkg.getFeatures() != null) {
                    for (String feature : pkg.getFeatures()) {
                        if (feature != null && !feature.isBlank()) {
                            featureList.add(feature);
                        }
                    }
                }
                if (!featureList.isEmpty()) {
                    Label cardFeatures = new Label(String.join(", ", featureList));
                    cardFeatures.getStyleClass().add("ka-muted");
                    cardFeatures.setWrapText(true);
                    cardFeatures.setStyle("-fx-font-size: 12px;");
                    card.getChildren().add(cardFeatures);
                }

                card.setOnMouseClicked(e -> {
                    selected[0] = pkg;
                    syncSelection.run();
                });
                packageCards.add(card);
                packageBox.getChildren().add(card);
            }
            syncSelection.run();

            Label packageTitle = new Label("Paket Layanan");
            packageTitle.getStyleClass().add("ka-h3");
            VBox packageSection = new VBox(10, packageTitle, packageBox);

            main.getChildren().addAll(category, title, ratingRow, providerRow, description, packageSection);

            // ---------- Right column ----------
            VBox side = new VBox();
            side.getStyleClass().add("ka-detail-side");

            VBox orderCard = new VBox();
            orderCard.getStyleClass().addAll("ka-card", "ka-order-side");

            Label sideHint = new Label("Paket dipilih");
            sideHint.getStyleClass().add("ka-muted");
            Region divider = new Region();
            divider.getStyleClass().add("ka-divider");

            Button addCartBtn = new Button("Tambah ke Keranjang");
            addCartBtn.getStyleClass().addAll("ka-btn", "ka-btn-primary", "ka-btn-block");
            addCartBtn.setGraphic(styledIcon("fth-shopping-cart:15", "white"));
            addCartBtn.setMaxWidth(Double.MAX_VALUE);

            Button contactBtn = new Button("Hubungi Penyedia");
            contactBtn.getStyleClass().addAll("ka-btn", "ka-btn-outline", "ka-btn-block");
            contactBtn.setGraphic(new FontIcon("fth-message-circle:15"));
            contactBtn.setMaxWidth(Double.MAX_VALUE);

            Button saveBtn = new Button();
            saveBtn.getStyleClass().addAll("ka-btn", "ka-btn-block");
            saveBtn.setGraphic(new FontIcon("fth-bookmark:15"));
            saveBtn.setMaxWidth(Double.MAX_VALUE);

            Label unavailableLabel = new Label("Jasa sedang tidak tersedia.");
            unavailableLabel.getStyleClass().add("ka-error");
            unavailableLabel.setWrapText(true);
            boolean active = item.getStatus() == ServiceStatus.ACTIVE;
            unavailableLabel.setVisible(!active);
            unavailableLabel.setManaged(!active);
            if (!active) {
                addCartBtn.setDisable(true);
                addCartBtn.setText("Tidak Tersedia");
            }

            Runnable syncSaved = () -> {
                User user = ctx.currentUser.get();
                boolean saved = user != null
                        && ctx.catalog.isSaved(user.getId(), SavedType.SERVICE, item.getId());
                saveBtn.setText(saved ? "Tersimpan" : "Simpan Jasa");
                saveBtn.getStyleClass().removeAll("ka-btn-outline", "ka-btn-ghost");
                saveBtn.getStyleClass().add(saved ? "ka-btn-outline" : "ka-btn-ghost");
            };
            syncSaved.run();

            addCartBtn.setOnAction(e -> {
                if (!active) {
                    return;
                }
                User user = ctx.currentUser.get();
                if (user == null) {
                    if (shell != null) {
                        shell.requireLogin("Masuk dulu untuk menambahkan jasa ke keranjang.");
                    }
                    return;
                }
                if (user.getRole() == Role.PROVIDER) {
                    if (shell != null) {
                        shell.toast("Pesanan jasa hanya dapat dibuat dengan akun klien.", "warning");
                    }
                    return;
                }
                if (shell != null) {
                    shell.addToCart(item, selected[0]);
                }
                stage.close();
            });

            contactBtn.setOnAction(e -> {
                if (shell == null) {
                    return;
                }
                if (ctx.currentUser.get() == null) {
                    shell.requireLogin("Masuk dulu untuk menghubungi penyedia.");
                    return;
                }
                stage.close();
                shell.openConversation(item.getProviderId(), item.getId());
            });

            saveBtn.setOnAction(e -> {
                if (shell == null) {
                    return;
                }
                User user = ctx.currentUser.get();
                if (user == null) {
                    shell.requireLogin("Masuk dulu untuk menyimpan jasa.");
                    return;
                }
                try {
                    ctx.catalog.toggleSaved(user.getId(), SavedType.SERVICE, item.getId());
                    syncSaved.run();
                    boolean saved = ctx.catalog.isSaved(user.getId(), SavedType.SERVICE, item.getId());
                    shell.toast(saved ? "Jasa disimpan." : "Dihapus dari simpanan.", "success");
                } catch (RuntimeException ex) {
                    shell.toast(ex.getMessage() == null ? "Gagal memperbarui simpanan." : ex.getMessage(), "error");
                }
            });

            ChangeListener<User> userListener = (obs, oldUser, newUser) -> syncSaved.run();
            ctx.currentUser.addListener(userListener);
            stage.setOnHidden(e -> ctx.currentUser.removeListener(userListener));

            orderCard.getChildren().addAll(
                    sideHint, selectedNameLabel, selectedPriceLabel, selectedMetaLabel,
                    divider, featuresBox, unavailableLabel, addCartBtn, contactBtn, saveBtn);
            side.getChildren().add(orderCard);

            HBox detailLayout = new HBox();
            detailLayout.getStyleClass().add("ka-detail-layout");
            detailLayout.getChildren().addAll(main, side);

            // ---------- Reviews ----------
            List<Review> reviews = ctx.catalog.reviewsForService(item.getId());
            VBox reviewsSection = new VBox(10);
            Label reviewsTitle = new Label(reviews.isEmpty() ? "Ulasan Klien" : "Ulasan Klien (" + reviews.size() + ")");
            reviewsTitle.getStyleClass().add("ka-h3");
            reviewsSection.getChildren().add(reviewsTitle);
            if (reviews.isEmpty()) {
                Label noReviews = new Label("Belum ada ulasan.");
                noReviews.getStyleClass().add("ka-subtitle");
                reviewsSection.getChildren().add(noReviews);
            } else {
                int shown = 0;
                for (Review review : reviews) {
                    if (review == null) {
                        continue;
                    }
                    if (shown >= 5) {
                        break;
                    }
                    shown++;
                    reviewsSection.getChildren().add(buildReviewCard(ctx, review));
                }
            }

            content.getChildren().addAll(topBar, detailLayout, reviewsSection);

            // ---------- Related products ----------
            List<Product> related = ctx.catalog.relatedProducts(item);
            List<Product> validRelated = new ArrayList<>();
            if (related != null) {
                for (Product other : related) {
                    if (other != null) {
                        validRelated.add(other);
                    }
                }
            }
            if (!validRelated.isEmpty()) {
                Label relatedTitle = new Label("Jasa Terkait");
                relatedTitle.getStyleClass().add("ka-h3");
                FlowPane relatedFlow = new FlowPane(12, 12);
                for (Product other : validRelated) {
                    relatedFlow.getChildren().add(buildRelatedCard(other, () -> {
                        stage.close();
                        if (shell != null) {
                            shell.openProductDetail(other);
                        }
                    }));
                }
                VBox relatedSection = new VBox(10, relatedTitle, relatedFlow);
                content.getChildren().add(relatedSection);
            }

            ScrollPane scroll = new ScrollPane(content);
            scroll.setFitToWidth(true);
            scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            scroll.getStyleClass().add("ka-scroll");

            Scene scene = new Scene(scroll, 900, 720);
            URL css = MainApp.class.getResource("/css/kerjainaja.css");
            if (css != null) {
                scene.getStylesheets().add(css.toExternalForm());
            }
            scene.setOnKeyPressed(e -> {
                if (e.getCode() == KeyCode.ESCAPE) {
                    stage.close();
                }
            });
            stage.setScene(scene);
            stage.showAndWait();
        } catch (Exception e) {
            if (shell != null) {
                shell.toast("Gagal membuka detail jasa: "
                        + (e.getMessage() == null ? "terjadi kesalahan." : e.getMessage()), "error");
            }
        }
    }

    private static FontIcon styledIcon(String literal, String color) {
        FontIcon icon = new FontIcon(literal);
        icon.setStyle("-fx-icon-color: " + color + ";");
        return icon;
    }

    private static Node buildHeroImage(Product product) {
        String path = product.getImage();
        URL url = path == null || path.isBlank() ? null : MainApp.class.getResource("/" + path);
        if (url != null) {
            Image image = new Image(url.toExternalForm(), 960, 720, true, true, true);
            if (!image.isError() && image.getWidth() > 0 && image.getHeight() > 0) {
                double fitWidth = 480;
                double displayHeight = fitWidth * image.getHeight() / image.getWidth();
                ImageView view = new ImageView(image);
                view.setFitWidth(fitWidth);
                view.setPreserveRatio(true);
                view.setSmooth(true);
                Rectangle clip = new Rectangle(fitWidth, displayHeight);
                clip.setArcWidth(24);
                clip.setArcHeight(24);
                view.setClip(clip);
                return view;
            }
        }
        StackPane fallback = new StackPane();
        fallback.setPrefSize(480, 240);
        fallback.setMinHeight(240);
        fallback.setMaxWidth(480);
        fallback.setStyle("-fx-background-color: -wash; -fx-background-radius: 14;");
        Label mark = new Label("KerjainAja");
        mark.getStyleClass().add("ka-muted");
        fallback.getChildren().add(mark);
        return fallback;
    }

    private static VBox buildReviewCard(AppContext ctx, Review review) {
        String name = ctx.userName(review.getClientId());
        VBox card = new VBox(6);
        card.getStyleClass().add("ka-list-card");

        HBox head = new HBox(8);
        head.setAlignment(Pos.CENTER_LEFT);
        StackPane avatar = new StackPane();
        avatar.getStyleClass().addAll("ka-avatar", "ka-avatar-sm");
        Label initials = new Label(Formatters.initials(name));
        initials.setStyle("-fx-text-fill: -forest; -fx-font-weight: bold;");
        avatar.getChildren().add(initials);

        VBox who = new VBox(1);
        Label nameLabel = new Label(name);
        nameLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: -ink;");
        Label dateLabel = new Label(Formatters.dateTime(review.getCreatedAt()));
        dateLabel.getStyleClass().add("ka-muted");
        dateLabel.setStyle("-fx-font-size: 11.5px;");
        who.getChildren().addAll(nameLabel, dateLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        int stars = Math.max(0, Math.min(5, review.getRating()));
        Label starsLabel = new Label("★".repeat(stars) + "☆".repeat(5 - stars));
        starsLabel.setStyle("-fx-text-fill: -star; -fx-font-size: 13px;");
        head.getChildren().addAll(avatar, who, spacer, starsLabel);
        card.getChildren().add(head);

        if (review.getComment() != null && !review.getComment().isBlank()) {
            Label comment = new Label(review.getComment());
            comment.getStyleClass().add("ka-secondary");
            comment.setWrapText(true);
            card.getChildren().add(comment);
        }
        return card;
    }

    private static VBox buildRelatedCard(Product product, Runnable onOpen) {
        VBox card = new VBox(4);
        card.getStyleClass().add("ka-card");
        card.setPrefWidth(200);
        card.setMaxWidth(200);
        card.setStyle("-fx-padding: 12; -fx-cursor: hand;");

        Label category = new Label(product.getCategory() == null
                ? "" : product.getCategory().toUpperCase(Locale.ROOT));
        category.getStyleClass().add("ka-product-category");
        Label title = new Label(product.getTitle());
        title.setWrapText(true);
        title.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: -ink;");
        Label price = new Label(Formatters.currency(product.getPrice()));
        price.getStyleClass().add("ka-price");

        card.getChildren().addAll(category, title, price);
        card.setOnMouseClicked(e -> onOpen.run());
        return card;
    }
}
