package com.kerjainaja.model;

import java.time.LocalDateTime;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class SavedItem {
    private final StringProperty id = new SimpleStringProperty("");
    private final StringProperty userId = new SimpleStringProperty("");
    private final StringProperty itemId = new SimpleStringProperty("");
    private final ObjectProperty<SavedType> type = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDateTime> createdAt = new SimpleObjectProperty<>(LocalDateTime.now());

    public SavedItem() {
    }

    public SavedItem(String id, String userId, SavedType type, String itemId) {
        this.id.set(id == null ? "" : id);
        this.userId.set(userId == null ? "" : userId);
        this.type.set(type);
        this.itemId.set(itemId == null ? "" : itemId);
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

    public StringProperty userIdProperty() {
        return userId;
    }

    public String getUserId() {
        return userId.get();
    }

    public void setUserId(String value) {
        userId.set(value == null ? "" : value);
    }

    public StringProperty itemIdProperty() {
        return itemId;
    }

    public String getItemId() {
        return itemId.get();
    }

    public void setItemId(String value) {
        itemId.set(value == null ? "" : value);
    }

    public ObjectProperty<SavedType> typeProperty() {
        return type;
    }

    public SavedType getType() {
        return type.get();
    }

    public void setType(SavedType value) {
        type.set(value);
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
