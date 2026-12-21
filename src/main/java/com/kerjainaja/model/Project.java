package com.kerjainaja.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class Project {
    private final StringProperty id = new SimpleStringProperty("");
    private final StringProperty clientId = new SimpleStringProperty("");
    private final StringProperty title = new SimpleStringProperty("");
    private final StringProperty category = new SimpleStringProperty("");
    private final StringProperty description = new SimpleStringProperty("");
    private final StringProperty workType = new SimpleStringProperty("");
    private final StringProperty experienceLevel = new SimpleStringProperty("");
    private final StringProperty duration = new SimpleStringProperty("");
    private final ObjectProperty<BigDecimal> budget = new SimpleObjectProperty<>(BigDecimal.ZERO);
    private final ObjectProperty<LocalDate> deadline = new SimpleObjectProperty<>();
    private final ObservableList<String> skills = FXCollections.observableArrayList();
    private final ObjectProperty<ProjectStatus> status = new SimpleObjectProperty<>(ProjectStatus.OPEN);
    private final ObjectProperty<LocalDateTime> createdAt = new SimpleObjectProperty<>(LocalDateTime.now());
    private final ObjectProperty<LocalDateTime> updatedAt = new SimpleObjectProperty<>(LocalDateTime.now());

    public Project() {
    }

    public Project(
            String id,
            String clientId,
            String title,
            String category,
            BigDecimal budget,
            LocalDate deadline) {
        this.id.set(id == null ? "" : id);
        this.clientId.set(clientId == null ? "" : clientId);
        this.title.set(title == null ? "" : title);
        this.category.set(category == null ? "" : category);
        this.budget.set(budget == null ? BigDecimal.ZERO : budget);
        this.deadline.set(deadline);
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

    public StringProperty titleProperty() {
        return title;
    }

    public String getTitle() {
        return title.get();
    }

    public void setTitle(String value) {
        title.set(value == null ? "" : value);
    }

    public StringProperty categoryProperty() {
        return category;
    }

    public String getCategory() {
        return category.get();
    }

    public void setCategory(String value) {
        category.set(value == null ? "" : value);
    }

    public StringProperty descriptionProperty() {
        return description;
    }

    public String getDescription() {
        return description.get();
    }

    public void setDescription(String value) {
        description.set(value == null ? "" : value);
    }

    public StringProperty workTypeProperty() {
        return workType;
    }

    public String getWorkType() {
        return workType.get();
    }

    public void setWorkType(String value) {
        workType.set(value == null ? "" : value);
    }

    public StringProperty experienceLevelProperty() {
        return experienceLevel;
    }

    public String getExperienceLevel() {
        return experienceLevel.get();
    }

    public void setExperienceLevel(String value) {
        experienceLevel.set(value == null ? "" : value);
    }

    public StringProperty durationProperty() {
        return duration;
    }

    public String getDuration() {
        return duration.get();
    }

    public void setDuration(String value) {
        duration.set(value == null ? "" : value);
    }

    public ObjectProperty<BigDecimal> budgetProperty() {
        return budget;
    }

    public BigDecimal getBudget() {
        return budget.get();
    }

    public void setBudget(BigDecimal value) {
        budget.set(value == null ? BigDecimal.ZERO : value);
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

    public ObservableList<String> getSkills() {
        return skills;
    }

    public void setSkills(Collection<String> values) {
        skills.clear();
        if (values != null) {
            skills.addAll(values);
        }
    }

    public ObjectProperty<ProjectStatus> statusProperty() {
        return status;
    }

    public ProjectStatus getStatus() {
        return status.get();
    }

    public void setStatus(ProjectStatus value) {
        status.set(value == null ? ProjectStatus.OPEN : value);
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
}
