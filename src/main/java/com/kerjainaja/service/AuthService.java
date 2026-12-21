package com.kerjainaja.service;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

import com.kerjainaja.model.Role;
import com.kerjainaja.model.User;

import javafx.beans.property.ObjectProperty;

public class AuthService {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final AppContext ctx;

    public AuthService(AppContext ctx) {
        this.ctx = ctx;
    }

    public User getCurrentUser() {
        return ctx.currentUser.get();
    }

    public ObjectProperty<User> currentUserProperty() {
        return ctx.currentUser;
    }

    public boolean isLoggedIn() {
        return ctx.currentUser.get() != null;
    }

    public User login(String email, String password) {
        String cleanEmail = email == null ? "" : email.trim();
        String rawPassword = password == null ? "" : password;
        if (cleanEmail.isEmpty()) {
            throw new IllegalArgumentException("Email wajib diisi.");
        }
        if (rawPassword.isBlank()) {
            throw new IllegalArgumentException("Password wajib diisi.");
        }
        User match = null;
        for (User user : ctx.users) {
            if (user != null && user.getEmail() != null && user.getEmail().trim().equalsIgnoreCase(cleanEmail)) {
                match = user;
                break;
            }
        }
        if (match == null || !Objects.equals(rawPassword, match.getPassword())) {
            throw new IllegalArgumentException("Email atau password tidak cocok.");
        }
        ctx.currentUser.set(match);
        return match;
    }

    public User register(String name, String email, String password, Role role) {
        String cleanName = name == null ? "" : name.trim();
        String cleanEmail = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        String rawPassword = password == null ? "" : password;
        if (cleanName.length() < 3) {
            throw new IllegalArgumentException("Nama minimal 3 karakter.");
        }
        if (!EMAIL_PATTERN.matcher(cleanEmail).matches()) {
            throw new IllegalArgumentException("Format email tidak valid.");
        }
        if (rawPassword.length() < 8) {
            throw new IllegalArgumentException("Password minimal 8 karakter.");
        }
        if (role == null) {
            throw new IllegalArgumentException("Peran wajib dipilih.");
        }
        if (emailExists(cleanEmail, null)) {
            throw new IllegalArgumentException("Email sudah terdaftar.");
        }
        User user = new User(ctx.uid("USR"), role, cleanName, cleanEmail, rawPassword);
        user.setAvatar("");
        user.setOnboardingComplete(false);
        user.setCreatedAt(LocalDateTime.now());
        ctx.users.add(user);
        ctx.currentUser.set(user);
        return user;
    }

    public void logout() {
        ctx.currentUser.set(null);
    }

    public void completeOnboarding(User user) {
        if (user == null) {
            throw new IllegalArgumentException("Pengguna tidak ditemukan.");
        }
        user.setOnboardingComplete(true);
    }

    public void saveProfile(
            User user,
            String name,
            String email,
            String location,
            String bio,
            String university,
            String professionalTitle) {
        if (user == null) {
            throw new IllegalArgumentException("Pengguna tidak ditemukan.");
        }
        String cleanName = name == null ? "" : name.trim();
        String cleanEmail = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (cleanName.length() < 2) {
            throw new IllegalArgumentException("Nama minimal 2 karakter.");
        }
        if (!EMAIL_PATTERN.matcher(cleanEmail).matches()) {
            throw new IllegalArgumentException("Format email tidak valid.");
        }
        if (emailExists(cleanEmail, user.getId())) {
            throw new IllegalArgumentException("Email sudah terdaftar.");
        }
        user.setName(cleanName);
        user.setEmail(cleanEmail);
        user.setLocation(location == null ? "" : location.trim());
        user.setBio(bio == null ? "" : bio.trim());
        user.setUniversity(university == null ? "" : university.trim());
        user.setProfessionalTitle(professionalTitle == null ? "" : professionalTitle.trim());
    }

    private boolean emailExists(String email, String excludeUserId) {
        for (User user : ctx.users) {
            if (user == null) {
                continue;
            }
            if (excludeUserId != null && excludeUserId.equals(user.getId())) {
                continue;
            }
            if (user.getEmail() != null && user.getEmail().trim().equalsIgnoreCase(email)) {
                return true;
            }
        }
        return false;
    }
}
