package com.kerjainaja.model;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class Conversation {
    private final StringProperty id = new SimpleStringProperty("");
    private final StringProperty relatedServiceId = new SimpleStringProperty("");
    private final ObservableList<String> participants = FXCollections.observableArrayList();
    private final ObjectProperty<LocalDateTime> updatedAt = new SimpleObjectProperty<>(LocalDateTime.now());

    public Conversation() {
    }

    public Conversation(String id, List<String> participants) {
        this.id.set(id == null ? "" : id);
        if (participants != null) {
            this.participants.setAll(participants);
        }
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

    public StringProperty relatedServiceIdProperty() {
        return relatedServiceId;
    }

    public String getRelatedServiceId() {
        return relatedServiceId.get();
    }

    public void setRelatedServiceId(String value) {
        relatedServiceId.set(value == null ? "" : value);
    }

    public ObservableList<String> getParticipants() {
        return participants;
    }

    public void setParticipants(Collection<String> values) {
        participants.clear();
        if (values != null) {
            participants.addAll(values);
        }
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
