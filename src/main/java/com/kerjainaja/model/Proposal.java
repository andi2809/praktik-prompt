package com.kerjainaja.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Proposal {
    private final StringProperty id = new SimpleStringProperty("");
    private final StringProperty projectId = new SimpleStringProperty("");
    private final StringProperty providerId = new SimpleStringProperty("");
    private final StringProperty message = new SimpleStringProperty("");
    private final ObjectProperty<BigDecimal> amount = new SimpleObjectProperty<>(BigDecimal.ZERO);
    private final IntegerProperty delivery = new SimpleIntegerProperty(0);
    private final ObjectProperty<ProposalStatus> status = new SimpleObjectProperty<>(ProposalStatus.PENDING);
    private final ObjectProperty<LocalDateTime> createdAt = new SimpleObjectProperty<>(LocalDateTime.now());

    public Proposal() {
    }

    public Proposal(
            String id,
            String projectId,
            String providerId,
            BigDecimal amount,
            String message,
            int delivery) {
        this.id.set(id == null ? "" : id);
        this.projectId.set(projectId == null ? "" : projectId);
        this.providerId.set(providerId == null ? "" : providerId);
        this.amount.set(amount == null ? BigDecimal.ZERO : amount);
        this.message.set(message == null ? "" : message);
        this.delivery.set(delivery);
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

    public StringProperty projectIdProperty() {
        return projectId;
    }

    public String getProjectId() {
        return projectId.get();
    }

    public void setProjectId(String value) {
        projectId.set(value == null ? "" : value);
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

    public StringProperty messageProperty() {
        return message;
    }

    public String getMessage() {
        return message.get();
    }

    public void setMessage(String value) {
        message.set(value == null ? "" : value);
    }

    public ObjectProperty<BigDecimal> amountProperty() {
        return amount;
    }

    public BigDecimal getAmount() {
        return amount.get();
    }

    public void setAmount(BigDecimal value) {
        amount.set(value == null ? BigDecimal.ZERO : value);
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

    public ObjectProperty<ProposalStatus> statusProperty() {
        return status;
    }

    public ProposalStatus getStatus() {
        return status.get();
    }

    public void setStatus(ProposalStatus value) {
        status.set(value == null ? ProposalStatus.PENDING : value);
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
