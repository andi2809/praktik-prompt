package com.kerjainaja.model;

import java.time.LocalDateTime;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class AppNotification {
    private final StringProperty id = new SimpleStringProperty("");
    private final StringProperty userId = new SimpleStringProperty("");
    private final StringProperty title = new SimpleStringProperty("");
    private final StringProperty text = new SimpleStringProperty("");
    private final StringProperty link = new SimpleStringProperty("");
    private final BooleanProperty read = new SimpleBooleanProperty(false);
    private final ObjectProperty<LocalDateTime> createdAt = new SimpleObjectProperty<>(LocalDateTime.now());

    public AppNotification() {
    }

    public AppNotification(String id, String userId, String title, String text, String link) {
        this.id.set(id == null ? "" : id);
        this.userId.set(userId == null ? "" : userId);
        this.title.set(title == null ? "" : title);
        this.text.set(text == null ? "" : text);
        this.link.set(link == null ? "" : link);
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

    public StringProperty titleProperty() {
        return title;
    }

    public String getTitle() {
        return title.get();
    }

    public void setTitle(String value) {
        title.set(value == null ? "" : value);
    }

    public StringProperty textProperty() {
        return text;
    }

    public String getText() {
        return text.get();
    }

    public void setText(String value) {
        text.set(value == null ? "" : value);
    }

    public StringProperty linkProperty() {
        return link;
    }

    public String getLink() {
        return link.get();
    }

    public void setLink(String value) {
        link.set(value == null ? "" : value);
    }

    public BooleanProperty readProperty() {
        return read;
    }

    public boolean isRead() {
        return read.get();
    }

    public void setRead(boolean value) {
        read.set(value);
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
