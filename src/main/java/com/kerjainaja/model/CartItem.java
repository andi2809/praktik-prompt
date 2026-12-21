package com.kerjainaja.model;

import java.math.BigDecimal;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class CartItem {
    private final StringProperty serviceId = new SimpleStringProperty("");
    private final StringProperty providerId = new SimpleStringProperty("");
    private final StringProperty title = new SimpleStringProperty("");
    private final StringProperty category = new SimpleStringProperty("");
    private final StringProperty image = new SimpleStringProperty("");
    private final StringProperty packageName = new SimpleStringProperty("");
    private final StringProperty requirements = new SimpleStringProperty("");
    private final ObjectProperty<BigDecimal> price = new SimpleObjectProperty<>(BigDecimal.ZERO);
    private final IntegerProperty quantity = new SimpleIntegerProperty(1);
    private final IntegerProperty delivery = new SimpleIntegerProperty(0);

    public CartItem() {
    }

    public CartItem(Product product, PackageOption pkg) {
        Product source = product == null ? new Product() : product;
        PackageOption chosen = pkg == null ? source.firstPackage() : pkg;
        this.serviceId.set(source.getId() == null ? "" : source.getId());
        this.providerId.set(source.getProviderId() == null ? "" : source.getProviderId());
        this.title.set(source.getTitle() == null ? "" : source.getTitle());
        this.category.set(source.getCategory() == null ? "" : source.getCategory());
        this.image.set(source.getImage() == null ? "" : source.getImage());
        this.packageName.set(chosen.getName() == null ? "" : chosen.getName());
        this.price.set(chosen.getPrice() == null ? BigDecimal.ZERO : chosen.getPrice());
        this.quantity.set(1);
        this.delivery.set(chosen.getDelivery());
        this.requirements.set("");
    }

    public BigDecimal lineTotal() {
        BigDecimal unitPrice = getPrice() == null ? BigDecimal.ZERO : getPrice();
        return unitPrice.multiply(BigDecimal.valueOf(getQuantity()));
    }

    public StringProperty serviceIdProperty() {
        return serviceId;
    }

    public String getServiceId() {
        return serviceId.get();
    }

    public void setServiceId(String value) {
        serviceId.set(value == null ? "" : value);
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

    public StringProperty imageProperty() {
        return image;
    }

    public String getImage() {
        return image.get();
    }

    public void setImage(String value) {
        image.set(value == null ? "" : value);
    }

    public StringProperty packageNameProperty() {
        return packageName;
    }

    public String getPackageName() {
        return packageName.get();
    }

    public void setPackageName(String value) {
        packageName.set(value == null ? "" : value);
    }

    public StringProperty requirementsProperty() {
        return requirements;
    }

    public String getRequirements() {
        return requirements.get();
    }

    public void setRequirements(String value) {
        requirements.set(value == null ? "" : value);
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

    public IntegerProperty quantityProperty() {
        return quantity;
    }

    public int getQuantity() {
        return quantity.get();
    }

    public void setQuantity(int value) {
        quantity.set(value);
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
}
