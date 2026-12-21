package com.kerjainaja.model;

import java.time.LocalDateTime;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class OrderEvent {
    private final StringProperty status = new SimpleStringProperty("");
    private final StringProperty actorId = new SimpleStringProperty("");
    private final StringProperty note = new SimpleStringProperty("");
    private final ObjectProperty<LocalDateTime> at = new SimpleObjectProperty<>(LocalDateTime.now());

    public OrderEvent() {
    }

    public OrderEvent(String status, String actorId, String note, LocalDateTime at) {
        this.status.set(status == null ? "" : status);
        this.actorId.set(actorId == null ? "" : actorId);
        this.note.set(note == null ? "" : note);
        this.at.set(at == null ? LocalDateTime.now() : at);
    }

    public StringProperty statusProperty() {
        return status;
    }

    public String getStatus() {
        return status.get();
    }

    public void setStatus(String value) {
        status.set(value == null ? "" : value);
    }

    public StringProperty actorIdProperty() {
        return actorId;
    }

    public String getActorId() {
        return actorId.get();
    }

    public void setActorId(String value) {
        actorId.set(value == null ? "" : value);
    }

    public StringProperty noteProperty() {
        return note;
    }

    public String getNote() {
        return note.get();
    }

    public void setNote(String value) {
        note.set(value == null ? "" : value);
    }

    public ObjectProperty<LocalDateTime> atProperty() {
        return at;
    }

    public LocalDateTime getAt() {
        return at.get();
    }

    public void setAt(LocalDateTime value) {
        at.set(value == null ? LocalDateTime.now() : value);
    }
}
