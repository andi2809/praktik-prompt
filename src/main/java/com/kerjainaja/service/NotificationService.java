package com.kerjainaja.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import com.kerjainaja.model.AppNotification;
import com.kerjainaja.model.User;

public class NotificationService {
    private final AppContext ctx;

    public NotificationService(AppContext ctx) {
        this.ctx = ctx;
    }

    public List<AppNotification> notificationsFor(User user) {
        List<AppNotification> result = new ArrayList<>();
        if (user == null) {
            return result;
        }
        for (AppNotification notification : ctx.notifications) {
            if (notification != null && Objects.equals(notification.getUserId(), user.getId())) {
                result.add(notification);
            }
        }
        result.sort(Comparator.comparing(AppNotification::getCreatedAt,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return result;
    }

    public List<AppNotification> unreadFor(User user) {
        List<AppNotification> result = new ArrayList<>();
        for (AppNotification notification : notificationsFor(user)) {
            if (!notification.isRead()) {
                result.add(notification);
            }
        }
        return result;
    }

    public int unreadCount(User user) {
        return unreadFor(user).size();
    }

    public void markRead(AppNotification notification) {
        if (notification == null) {
            return;
        }
        notification.setRead(true);
    }

    public void markAllRead(User user) {
        if (user == null) {
            return;
        }
        for (AppNotification notification : ctx.notifications) {
            if (notification != null && Objects.equals(notification.getUserId(), user.getId())) {
                notification.setRead(true);
            }
        }
    }

    public AppNotification create(String userId, String title, String text, String link) {
        AppNotification notification = new AppNotification(ctx.uid("NTF"), userId, title, text, link);
        notification.setRead(false);
        notification.setCreatedAt(LocalDateTime.now());
        ctx.notifications.add(notification);
        return notification;
    }
}
