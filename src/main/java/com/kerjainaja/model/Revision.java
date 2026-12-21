package com.kerjainaja.model;

import java.time.LocalDateTime;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Revision {
    private final StringProperty note = new SimpleStringProperty("");
    private final ObjectProperty<LocalDateTime> createdAt = new SimpleObjectProperty<>(LocalDateTime.now());

    public Revision() {
    }

    public Revision(String note) {
        this(note, LocalDateTime.now());
    }

    public Revision(String note, LocalDateTime createdAt) {
        this.note.set(note == null ? "" : note);
        this.createdAt.set(createdAt == null ? LocalDateTime.now() : createdAt);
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

    public ObjectProperty<LocalDateTime> createdAtProperty() {
        return createdAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt.get();
    }

    public void setCreatedAt(LocalDateTime value) {
        createdAt.set(value == null ? LocalDateTime.now() : value);
    }
}
