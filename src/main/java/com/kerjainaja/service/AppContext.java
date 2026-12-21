package com.kerjainaja.service;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

import com.kerjainaja.model.AppNotification;
import com.kerjainaja.model.Conversation;
import com.kerjainaja.model.Message;
import com.kerjainaja.model.Order;
import com.kerjainaja.model.Product;
import com.kerjainaja.model.Project;
import com.kerjainaja.model.Proposal;
import com.kerjainaja.model.Review;
import com.kerjainaja.model.SavedItem;
import com.kerjainaja.model.User;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public final class AppContext {
    public static final List<String> CATEGORIES = List.of(
            "Pemrograman & IT",
            "Desain Grafis",
            "Video & Animasi",
            "Fotografi",
            "Penulisan & Penerjemahan",
            "Data & Analisis",
            "Edukasi & Konsultasi",
            "Pemasaran Digital",
            "Audio & Musik",
            "Bisnis & Administrasi");

    private static AppContext instance;

    public final ObservableList<User> users = FXCollections.observableArrayList();
    public final ObservableList<Product> products = FXCollections.observableArrayList();
    public final ObservableList<Project> projects = FXCollections.observableArrayList();
    public final ObservableList<Order> orders = FXCollections.observableArrayList();
    public final ObservableList<Proposal> proposals = FXCollections.observableArrayList();
    public final ObservableList<Review> reviews = FXCollections.observableArrayList();
    public final ObservableList<Conversation> conversations = FXCollections.observableArrayList();
    public final ObservableList<Message> messages = FXCollections.observableArrayList();
    public final ObservableList<AppNotification> notifications = FXCollections.observableArrayList();
    public final ObservableList<SavedItem> savedItems = FXCollections.observableArrayList();
    public final ObjectProperty<User> currentUser = new SimpleObjectProperty<>();

    public final AuthService auth;
    public final CartService cart;
    public final CatalogService catalog;
    public final OrderService orderService;
    public final ProjectService projectService;
    public final ProductService productService;
    public final MessagingService messagingService;
    public final NotificationService notificationService;

    private AppContext() {
        notificationService = new NotificationService(this);
        auth = new AuthService(this);
        cart = new CartService();
        catalog = new CatalogService(this);
        orderService = new OrderService(this);
        projectService = new ProjectService(this);
        productService = new ProductService(this);
        messagingService = new MessagingService(this);
        SeedData.populate(this);
    }

    public static synchronized AppContext get() {
        if (instance == null) {
            instance = new AppContext();
        }
        return instance;
    }

    public User userById(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        for (User user : users) {
            if (user != null && id.equals(user.getId())) {
                return user;
            }
        }
        return null;
    }

    public Product productById(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        for (Product product : products) {
            if (product != null && id.equals(product.getId())) {
                return product;
            }
        }
        return null;
    }

    public Project projectById(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        for (Project project : projects) {
            if (project != null && id.equals(project.getId())) {
                return project;
            }
        }
        return null;
    }

    public Order orderById(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        for (Order order : orders) {
            if (order != null && id.equals(order.getId())) {
                return order;
            }
        }
        return null;
    }

    public Conversation conversationById(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        for (Conversation conversation : conversations) {
            if (conversation != null && id.equals(conversation.getId())) {
                return conversation;
            }
        }
        return null;
    }

    public String uid(String prefix) {
        String hex = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase(Locale.ROOT);
        return (prefix == null ? "" : prefix) + hex;
    }

    public String userName(String userId) {
        User user = userById(userId);
        if (user == null || user.getName() == null || user.getName().isBlank()) {
            return "Pengguna";
        }
        return user.getName();
    }

    public void resetDemoData() {
        users.clear();
        products.clear();
        projects.clear();
        orders.clear();
        proposals.clear();
        reviews.clear();
        conversations.clear();
        messages.clear();
        notifications.clear();
        savedItems.clear();
        currentUser.set(null);
        cart.clear();
        SeedData.populate(this);
    }
}
