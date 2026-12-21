package com.kerjainaja.model;

import java.math.BigDecimal;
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

public class PackageOption {
    private final StringProperty name = new SimpleStringProperty("");
    private final ObjectProperty<BigDecimal> price = new SimpleObjectProperty<>(BigDecimal.ZERO);
    private final IntegerProperty delivery = new SimpleIntegerProperty(0);
    private final IntegerProperty revisions = new SimpleIntegerProperty(0);
    private final ObservableList<String> features = FXCollections.observableArrayList();

    public PackageOption() {
    }

    public PackageOption(String name, BigDecimal price, int delivery, int revisions, List<String> features) {
        this.name.set(name == null ? "" : name);
        this.price.set(price == null ? BigDecimal.ZERO : price);
        this.delivery.set(delivery);
        this.revisions.set(revisions);
        if (features != null) {
            this.features.setAll(features);
        }
    }

    public PackageOption(PackageOption other) {
        this(
                other == null ? null : other.getName(),
                other == null ? null : other.getPrice(),
                other == null ? 0 : other.getDelivery(),
                other == null ? 0 : other.getRevisions(),
                other == null ? null : other.getFeatures());
    }

    public PackageOption copy() {
        return new PackageOption(this);
    }

    public StringProperty nameProperty() {
        return name;
    }

    public String getName() {
        return name.get();
    }

    public void setName(String value) {
        name.set(value == null ? "" : value);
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

    public IntegerProperty revisionsProperty() {
        return revisions;
    }

    public int getRevisions() {
        return revisions.get();
    }

    public void setRevisions(int value) {
        revisions.set(value);
    }

    public ObservableList<String> getFeatures() {
        return features;
    }

    public void setFeatures(Collection<String> values) {
        features.clear();
        if (values != null) {
            features.addAll(values);
        }
    }
}
