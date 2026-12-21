package com.kerjainaja.model;

import java.time.LocalDateTime;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Message {
    private final StringProperty id = new SimpleStringProperty("");
    private final StringProperty conversationId = new SimpleStringProperty("");
    private final StringProperty senderId = new SimpleStringProperty("");
    private final StringProperty text = new SimpleStringProperty("");
    private final BooleanProperty read = new SimpleBooleanProperty(false);
    private final ObjectProperty<LocalDateTime> createdAt = new SimpleObjectProperty<>(LocalDateTime.now());
    private final ObjectProperty<MessageAttachment> attachment = new SimpleObjectProperty<>();

    public Message() {
    }

    public Message(String id, String conversationId, String senderId, String text) {
        this.id.set(id == null ? "" : id);
        this.conversationId.set(conversationId == null ? "" : conversationId);
        this.senderId.set(senderId == null ? "" : senderId);
        this.text.set(text == null ? "" : text);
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

    public StringProperty conversationIdProperty() {
        return conversationId;
    }

    public String getConversationId() {
        return conversationId.get();
    }

    public void setConversationId(String value) {
        conversationId.set(value == null ? "" : value);
    }

    public StringProperty senderIdProperty() {
        return senderId;
    }

    public String getSenderId() {
        return senderId.get();
    }

    public void setSenderId(String value) {
        senderId.set(value == null ? "" : value);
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

    public ObjectProperty<MessageAttachment> attachmentProperty() {
        return attachment;
    }

    public MessageAttachment getAttachment() {
        return attachment.get();
    }

    public void setAttachment(MessageAttachment value) {
        attachment.set(value);
    }
}
