package com.kerjainaja.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class Order {
    private final StringProperty id = new SimpleStringProperty("");
    private final StringProperty clientId = new SimpleStringProperty("");
    private final StringProperty providerId = new SimpleStringProperty("");
    private final StringProperty serviceId = new SimpleStringProperty("");
    private final StringProperty projectId = new SimpleStringProperty("");
    private final StringProperty proposalId = new SimpleStringProperty("");
    private final StringProperty title = new SimpleStringProperty("");
    private final StringProperty packageName = new SimpleStringProperty("");
    private final StringProperty requirements = new SimpleStringProperty("");
    private final StringProperty paymentMethod = new SimpleStringProperty("");
    private final StringProperty rejectionReason = new SimpleStringProperty("");
    private final ObjectProperty<OrderStatus> status = new SimpleObjectProperty<>(OrderStatus.PENDING);
    private final ObjectProperty<BigDecimal> price = new SimpleObjectProperty<>(BigDecimal.ZERO);
    private final ObjectProperty<LocalDate> deadline = new SimpleObjectProperty<>();
    private final IntegerProperty progress = new SimpleIntegerProperty(0);
    private final ObjectProperty<LocalDateTime> createdAt = new SimpleObjectProperty<>(LocalDateTime.now());
    private final ObjectProperty<LocalDateTime> updatedAt = new SimpleObjectProperty<>(LocalDateTime.now());
    private final ObservableList<OrderEvent> history = FXCollections.observableArrayList();
    private final ObservableList<Deliverable> deliverables = FXCollections.observableArrayList();
    private final ObservableList<Revision> revisions = FXCollections.observableArrayList();

    public Order() {
    }

    public Order(
            String id,
            String clientId,
            String providerId,
            String title,
            BigDecimal price,
            OrderStatus status) {
        this.id.set(id == null ? "" : id);
        this.clientId.set(clientId == null ? "" : clientId);
        this.providerId.set(providerId == null ? "" : providerId);
        this.title.set(title == null ? "" : title);
        this.price.set(price == null ? BigDecimal.ZERO : price);
        this.status.set(status == null ? OrderStatus.PENDING : status);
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

    public StringProperty clientIdProperty() {
        return clientId;
    }

    public String getClientId() {
        return clientId.get();
    }

    public void setClientId(String value) {
        clientId.set(value == null ? "" : value);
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

    public StringProperty serviceIdProperty() {
        return serviceId;
    }

    public String getServiceId() {
        return serviceId.get();
    }

    public void setServiceId(String value) {
        serviceId.set(value == null ? "" : value);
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

    public StringProperty proposalIdProperty() {
        return proposalId;
    }

    public String getProposalId() {
        return proposalId.get();
    }

    public void setProposalId(String value) {
        proposalId.set(value == null ? "" : value);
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

    public StringProperty paymentMethodProperty() {
        return paymentMethod;
    }

    public String getPaymentMethod() {
        return paymentMethod.get();
    }

    public void setPaymentMethod(String value) {
        paymentMethod.set(value == null ? "" : value);
    }

    public StringProperty rejectionReasonProperty() {
        return rejectionReason;
    }

    public String getRejectionReason() {
        return rejectionReason.get();
    }

    public void setRejectionReason(String value) {
        rejectionReason.set(value == null ? "" : value);
    }

    public ObjectProperty<OrderStatus> statusProperty() {
        return status;
    }

    public OrderStatus getStatus() {
        return status.get();
    }

    public void setStatus(OrderStatus value) {
        status.set(value == null ? OrderStatus.PENDING : value);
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

    public ObjectProperty<LocalDate> deadlineProperty() {
        return deadline;
    }

    public LocalDate getDeadline() {
        return deadline.get();
    }

    public void setDeadline(LocalDate value) {
        deadline.set(value);
    }

    public IntegerProperty progressProperty() {
        return progress;
    }

    public int getProgress() {
        return progress.get();
    }

    public void setProgress(int value) {
        progress.set(value);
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

    public ObjectProperty<LocalDateTime> updatedAtProperty() {
        return updatedAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt.get();
    }

    public void setUpdatedAt(LocalDateTime value) {
        updatedAt.set(value);
    }

    public ObservableList<OrderEvent> getHistory() {
        return history;
    }

    public void setHistory(Collection<OrderEvent> values) {
        history.clear();
        if (values != null) {
            history.addAll(values);
        }
    }

    public ObservableList<Deliverable> getDeliverables() {
        return deliverables;
    }

    public void setDeliverables(Collection<Deliverable> values) {
        deliverables.clear();
        if (values != null) {
            deliverables.addAll(values);
        }
    }

    public ObservableList<Revision> getRevisions() {
        return revisions;
    }

    public void setRevisions(Collection<Revision> values) {
        revisions.clear();
        if (values != null) {
            revisions.addAll(values);
        }
    }
}
