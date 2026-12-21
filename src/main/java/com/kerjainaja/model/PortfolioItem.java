package com.kerjainaja.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class PortfolioItem {
    private final StringProperty id = new SimpleStringProperty("");
    private final StringProperty title = new SimpleStringProperty("");
    private final StringProperty description = new SimpleStringProperty("");
    private final StringProperty link = new SimpleStringProperty("");
    private final StringProperty image = new SimpleStringProperty("");

    public PortfolioItem() {
    }

    public PortfolioItem(String title, String description) {
        this.title.set(title == null ? "" : title);
        this.description.set(description == null ? "" : description);
    }

    public PortfolioItem(String id, String title, String description, String link, String image) {
        this(title, description);
        this.id.set(id == null ? "" : id);
        this.link.set(link == null ? "" : link);
        this.image.set(image == null ? "" : image);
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

    public StringProperty titleProperty() {
        return title;
    }

    public String getTitle() {
        return title.get();
    }

    public void setTitle(String value) {
        title.set(value == null ? "" : value);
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

    public StringProperty linkProperty() {
        return link;
    }

    public String getLink() {
        return link.get();
    }

    public void setLink(String value) {
        link.set(value == null ? "" : value);
    }

    public StringProperty imageProperty() {
        return image;
    }

    public String getImage() {
        return image.get();
    }

    public void setImage(String value) {
        image.set(value == null ? "" : value);
    }
}
