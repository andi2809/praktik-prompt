package com.kerjainaja.model;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Locale;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class User {
    private final StringProperty id = new SimpleStringProperty("");
    private final StringProperty name = new SimpleStringProperty("");
    private final StringProperty email = new SimpleStringProperty("");
    private final StringProperty password = new SimpleStringProperty("");
    private final StringProperty avatar = new SimpleStringProperty("");
    private final StringProperty bio = new SimpleStringProperty("");
    private final StringProperty university = new SimpleStringProperty("");
    private final StringProperty professionalTitle = new SimpleStringProperty("");
    private final StringProperty location = new SimpleStringProperty("");
    private final ObjectProperty<Role> role = new SimpleObjectProperty<>(Role.CLIENT);
    private final ObservableList<String> skills = FXCollections.observableArrayList();
    private final ObservableList<String> interests = FXCollections.observableArrayList();
    private final ObservableList<PortfolioItem> portfolio = FXCollections.observableArrayList();
    private final BooleanProperty onboardingComplete = new SimpleBooleanProperty(false);
    private final IntegerProperty onboardingStep = new SimpleIntegerProperty(0);
    private final ObjectProperty<LocalDateTime> createdAt = new SimpleObjectProperty<>(LocalDateTime.now());

    public User() {
    }

    public User(String id, Role role, String name, String email, String password) {
        this.id.set(id == null ? "" : id);
        this.role.set(role == null ? Role.CLIENT : role);
        this.name.set(name == null ? "" : name);
        this.email.set(email == null ? "" : email);
        this.password.set(password == null ? "" : password);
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

    public StringProperty nameProperty() {
        return name;
    }

    public String getName() {
        return name.get();
    }

    public void setName(String value) {
        name.set(value == null ? "" : value);
    }

    public StringProperty emailProperty() {
        return email;
    }

    public String getEmail() {
        return email.get();
    }

    public void setEmail(String value) {
        email.set(value == null ? "" : value);
    }

    public StringProperty passwordProperty() {
        return password;
    }

    public String getPassword() {
        return password.get();
    }

    public void setPassword(String value) {
        password.set(value == null ? "" : value);
    }

    public StringProperty avatarProperty() {
        return avatar;
    }

    public String getAvatar() {
        return avatar.get();
    }

    public void setAvatar(String value) {
        avatar.set(value == null ? "" : value);
    }

    public StringProperty bioProperty() {
        return bio;
    }

    public String getBio() {
        return bio.get();
    }

    public void setBio(String value) {
        bio.set(value == null ? "" : value);
    }

    public StringProperty universityProperty() {
        return university;
    }

    public String getUniversity() {
        return university.get();
    }

    public void setUniversity(String value) {
        university.set(value == null ? "" : value);
    }

    public StringProperty professionalTitleProperty() {
        return professionalTitle;
    }

    public String getProfessionalTitle() {
        return professionalTitle.get();
    }

    public void setProfessionalTitle(String value) {
        professionalTitle.set(value == null ? "" : value);
    }

    public StringProperty locationProperty() {
        return location;
    }

    public String getLocation() {
        return location.get();
    }

    public void setLocation(String value) {
        location.set(value == null ? "" : value);
    }

    public ObjectProperty<Role> roleProperty() {
        return role;
    }

    public Role getRole() {
        return role.get();
    }

    public void setRole(Role value) {
        role.set(value == null ? Role.CLIENT : value);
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

    public ObservableList<String> getInterests() {
        return interests;
    }

    public void setInterests(Collection<String> values) {
        interests.clear();
        if (values != null) {
            interests.addAll(values);
        }
    }

    public ObservableList<PortfolioItem> getPortfolio() {
        return portfolio;
    }

    public void setPortfolio(Collection<PortfolioItem> values) {
        portfolio.clear();
        if (values != null) {
            portfolio.addAll(values);
        }
    }

    public BooleanProperty onboardingCompleteProperty() {
        return onboardingComplete;
    }

    public boolean isOnboardingComplete() {
        return onboardingComplete.get();
    }

    public void setOnboardingComplete(boolean value) {
        onboardingComplete.set(value);
    }

    public IntegerProperty onboardingStepProperty() {
        return onboardingStep;
    }

    public int getOnboardingStep() {
        return onboardingStep.get();
    }

    public void setOnboardingStep(int value) {
        onboardingStep.set(value);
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

    public String initials() {
        String value = getName();
        if (value == null || value.isBlank()) {
            return "";
        }
        StringBuilder result = new StringBuilder();
        for (String part : value.trim().split("\\s+")) {
            if (part.isEmpty()) {
                continue;
            }
            result.appendCodePoint(part.codePointAt(0));
            if (result.codePointCount(0, result.length()) >= 2) {
                break;
            }
        }
        return result.toString().toUpperCase(Locale.ROOT);
    }

    public String firstName() {
        String value = getName();
        if (value == null || value.isBlank()) {
            return "";
        }
        return value.trim().split("\\s+")[0];
    }
}
