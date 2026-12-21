package com.kerjainaja.model;

import java.time.LocalDateTime;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Review {
    private final StringProperty id = new SimpleStringProperty("");
    private final StringProperty orderId = new SimpleStringProperty("");
    private final StringProperty serviceId = new SimpleStringProperty("");
    private final StringProperty providerId = new SimpleStringProperty("");
    private final StringProperty clientId = new SimpleStringProperty("");
    private final StringProperty comment = new SimpleStringProperty("");
    private final IntegerProperty rating = new SimpleIntegerProperty(0);
    private final ObjectProperty<LocalDateTime> createdAt = new SimpleObjectProperty<>(LocalDateTime.now());

    public Review() {
    }

    public Review(
            String id,
            String orderId,
            String serviceId,
            String providerId,
            String clientId,
            int rating,
            String comment) {
        this.id.set(id == null ? "" : id);
        this.orderId.set(orderId == null ? "" : orderId);
        this.serviceId.set(serviceId == null ? "" : serviceId);
        this.providerId.set(providerId == null ? "" : providerId);
        this.clientId.set(clientId == null ? "" : clientId);
        this.rating.set(rating);
        this.comment.set(comment == null ? "" : comment);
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

    public StringProperty orderIdProperty() {
        return orderId;
    }

    public String getOrderId() {
        return orderId.get();
    }

    public void setOrderId(String value) {
        orderId.set(value == null ? "" : value);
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

    public StringProperty clientIdProperty() {
        return clientId;
    }

    public String getClientId() {
        return clientId.get();
    }

    public void setClientId(String value) {
        clientId.set(value == null ? "" : value);
    }

    public StringProperty commentProperty() {
        return comment;
    }

    public String getComment() {
        return comment.get();
    }

    public void setComment(String value) {
        comment.set(value == null ? "" : value);
    }

    public IntegerProperty ratingProperty() {
        return rating;
    }

    public int getRating() {
        return rating.get();
    }

    public void setRating(int value) {
        rating.set(value);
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
}
