package com.kerjainaja.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class Product {
    private final StringProperty id = new SimpleStringProperty("");
    private final StringProperty providerId = new SimpleStringProperty("");
    private final StringProperty title = new SimpleStringProperty("");
    private final StringProperty category = new SimpleStringProperty("");
    private final StringProperty description = new SimpleStringProperty("");
    private final StringProperty shortDescription = new SimpleStringProperty("");
    private final StringProperty image = new SimpleStringProperty("");
    private final StringProperty workType = new SimpleStringProperty("");
    private final StringProperty experienceLevel = new SimpleStringProperty("");
    private final ObjectProperty<BigDecimal> price = new SimpleObjectProperty<>(BigDecimal.ZERO);
    private final IntegerProperty delivery = new SimpleIntegerProperty(0);
    private final ObservableList<String> tags = FXCollections.observableArrayList();
    private final ObservableList<PackageOption> packages = FXCollections.observableArrayList();
    private final ObjectProperty<ServiceStatus> status = new SimpleObjectProperty<>(ServiceStatus.ACTIVE);
    private final ObjectProperty<LocalDateTime> createdAt = new SimpleObjectProperty<>(LocalDateTime.now());
    private final ObjectProperty<LocalDateTime> updatedAt = new SimpleObjectProperty<>(LocalDateTime.now());

    public Product() {
    }

    public Product(
            String id,
            String providerId,
            String title,
            String category,
            BigDecimal price,
            int delivery,
            String image) {
        this.id.set(id == null ? "" : id);
        this.providerId.set(providerId == null ? "" : providerId);
        this.title.set(title == null ? "" : title);
        this.category.set(category == null ? "" : category);
        this.price.set(price == null ? BigDecimal.ZERO : price);
        this.delivery.set(delivery);
        this.image.set(image == null ? "" : image);
    }

    public PackageOption firstPackage() {
        if (!packages.isEmpty() && packages.get(0) != null) {
            return packages.get(0);
        }
        return new PackageOption("Dasar", getPrice(), getDelivery(), 1, List.of());
    }

    public StringProperty idProperty() {
        return id;
    }

    public String getId() {
        return id.get();
    }

    public void setId(String value) {
        id.set(value == null ? "" : value);
    }

    public StringProperty providerIdProperty() {
        return providerId;
    }

    public String getProviderId() {
        return providerId.get();
    }

    public void setProviderId(String value) {
        providerId.set(value == null ? "" : value);
    }

    public StringProperty titleProperty() {
        return title;
    }

    public String getTitle() {
        return title.get();
    }

    public void setTitle(String value) {
        title.set(value == null ? "" : value);
    }

    public StringProperty categoryProperty() {
        return category;
    }

    public String getCategory() {
        return category.get();
    }

    public void setCategory(String value) {
        category.set(value == null ? "" : value);
    }

    public StringProperty descriptionProperty() {
        return description;
    }

    public String getDescription() {
        return description.get();
    }

    public void setDescription(String value) {
        description.set(value == null ? "" : value);
    }

    public StringProperty shortDescriptionProperty() {
        return shortDescription;
    }

    public String getShortDescription() {
        return shortDescription.get();
    }

    public void setShortDescription(String value) {
        shortDescription.set(value == null ? "" : value);
    }

    public StringProperty imageProperty() {
        return image;
    }

    public String getImage() {
        return image.get();
    }

    public void setImage(String value) {
        image.set(value == null ? "" : value);
    }

    public StringProperty workTypeProperty() {
        return workType;
    }

    public String getWorkType() {
        return workType.get();
    }

    public void setWorkType(String value) {
        workType.set(value == null ? "" : value);
    }

    public StringProperty experienceLevelProperty() {
        return experienceLevel;
    }

    public String getExperienceLevel() {
        return experienceLevel.get();
    }

    public void setExperienceLevel(String value) {
        experienceLevel.set(value == null ? "" : value);
    }

    public ObjectProperty<BigDecimal> priceProperty() {
        return price;
    }

    public BigDecimal getPrice() {
        return price.get();
    }

    public void setPrice(BigDecimal value) {
        price.set(value == null ? BigDecimal.ZERO : value);
    }

    public IntegerProperty deliveryProperty() {
        return delivery;
    }

    public int getDelivery() {
        return delivery.get();
    }

    public void setDelivery(int value) {
        delivery.set(value);
    }

    public ObservableList<String> getTags() {
        return tags;
    }

    public void setTags(Collection<String> values) {
        tags.clear();
        if (values != null) {
            tags.addAll(values);
        }
    }

    public ObservableList<PackageOption> getPackages() {
        return packages;
    }

    public void setPackages(Collection<PackageOption> values) {
        packages.clear();
        if (values != null) {
            packages.addAll(values);
        }
    }

    public ObjectProperty<ServiceStatus> statusProperty() {
        return status;
    }

    public ServiceStatus getStatus() {
        return status.get();
    }

    public void setStatus(ServiceStatus value) {
        status.set(value == null ? ServiceStatus.ACTIVE : value);
    }

    public ObjectProperty<LocalDateTime> createdAtProperty() {
        return createdAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt.get();
    }

    public void setCreatedAt(LocalDateTime value) {
        createdAt.set(value);
    }

    public ObjectProperty<LocalDateTime> updatedAtProperty() {
        return updatedAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt.get();
    }

    public void setUpdatedAt(LocalDateTime value) {
        updatedAt.set(value);
    }
}
