package com.kerjainaja.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.kerjainaja.model.Conversation;
import com.kerjainaja.model.Message;
import com.kerjainaja.model.User;
import com.kerjainaja.util.Formatters;

public class MessagingService {
    private final AppContext ctx;

    public MessagingService(AppContext ctx) {
        this.ctx = ctx;
    }

    public List<Conversation> conversationsFor(User user) {
        List<Conversation> result = new ArrayList<>();
        if (user == null) {
            return result;
        }
        for (Conversation conversation : ctx.conversations) {
            if (conversation != null && participates(conversation, user.getId())) {
                result.add(conversation);
            }
        }
        result.sort(Comparator.comparing(Conversation::getUpdatedAt, Comparator.nullsLast(Comparator.reverseOrder())));
        return result;
    }

    public Conversation openConversation(User me, String otherId, String relatedServiceId) {
        if (me == null) {
            throw new IllegalArgumentException("Pengguna tidak valid.");
        }
        String cleanOther = otherId == null ? "" : otherId.trim();
        if (cleanOther.isEmpty()) {
            throw new IllegalArgumentException("Penerima pesan tidak valid.");
        }
        if (cleanOther.equals(me.getId())) {
            throw new IllegalArgumentException("Tidak dapat memulai percakapan dengan diri sendiri.");
        }
        for (Conversation conversation : ctx.conversations) {
            if (conversation != null
                    && participates(conversation, me.getId())
                    && participates(conversation, cleanOther)) {
                if (relatedServiceId != null && !relatedServiceId.isBlank()
                        && (conversation.getRelatedServiceId() == null
                                || conversation.getRelatedServiceId().isBlank())) {
                    conversation.setRelatedServiceId(relatedServiceId.trim());
                }
                return conversation;
            }
        }
        Conversation created = new Conversation(ctx.uid("CNV"), List.of(me.getId(), cleanOther));
        created.setRelatedServiceId(relatedServiceId == null ? "" : relatedServiceId.trim());
        created.setUpdatedAt(LocalDateTime.now());
        ctx.conversations.add(created);
        return created;
    }

    public List<Message> messagesFor(Conversation conversation) {
        List<Message> result = new ArrayList<>();
        if (conversation == null) {
            return result;
        }
        for (Message message : ctx.messages) {
            if (message != null && Objects.equals(message.getConversationId(), conversation.getId())) {
                result.add(message);
            }
        }
        result.sort(Comparator.comparing(Message::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())));
        return result;
    }

    public Message sendMessage(Conversation conversation, User sender, String text) {
        if (conversation == null) {
            throw new IllegalArgumentException("Percakapan tidak ditemukan.");
        }
        if (sender == null) {
            throw new IllegalArgumentException("Pengirim pesan tidak valid.");
        }
        if (!participates(conversation, sender.getId())) {
            throw new IllegalArgumentException("Anda bukan bagian dari percakapan ini.");
        }
        String clean = text == null ? "" : text.trim();
        if (clean.isEmpty()) {
            throw new IllegalArgumentException("Pesan tidak boleh kosong.");
        }
        if (clean.length() > 3000) {
            throw new IllegalArgumentException("Pesan maksimal 3000 karakter.");
        }
        LocalDateTime now = LocalDateTime.now();
        Message message = new Message(ctx.uid("MSG"), conversation.getId(), sender.getId(), clean);
        message.setRead(false);
        message.setCreatedAt(now);
        ctx.messages.add(message);
        conversation.setUpdatedAt(now);

        User other = otherParticipant(conversation, sender.getId());
        if (other != null) {
            ctx.notificationService.create(other.getId(), "Pesan baru",
                    "Pesan baru dari " + ctx.userName(sender.getId()) + ": " + Formatters.truncate(clean, 80),
                    "messages");
        }
        return message;
    }

    public void markRead(Conversation conversation, User reader) {
        if (conversation == null || reader == null) {
            return;
        }
        for (Message message : ctx.messages) {
            if (message == null || !Objects.equals(message.getConversationId(), conversation.getId())) {
                continue;
            }
            if (!Objects.equals(message.getSenderId(), reader.getId()) && !message.isRead()) {
                message.setRead(true);
            }
        }
    }

    public int unreadMessageCount(User user) {
        if (user == null) {
            return 0;
        }
        Set<String> conversationIds = new HashSet<>();
        for (Conversation conversation : ctx.conversations) {
            if (conversation != null && participates(conversation, user.getId())) {
                conversationIds.add(conversation.getId());
            }
        }
        if (conversationIds.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (Message message : ctx.messages) {
            if (message != null
                    && conversationIds.contains(message.getConversationId())
                    && !Objects.equals(message.getSenderId(), user.getId())
                    && !message.isRead()) {
                count++;
            }
        }
        return count;
    }

    public User otherParticipant(Conversation conversation, String userId) {
        if (conversation == null) {
            return null;
        }
        for (String participantId : conversation.getParticipants()) {
            if (participantId != null && !participantId.equals(userId)) {
                User user = ctx.userById(participantId);
                if (user != null) {
                    return user;
                }
            }
        }
        return null;
    }

    public String preview(Conversation conversation) {
        if (conversation == null) {
            return "Belum ada pesan";
        }
        List<Message> messages = messagesFor(conversation);
        if (messages.isEmpty()) {
            return "Belum ada pesan";
        }
        Message last = messages.get(messages.size() - 1);
        String text = last == null || last.getText() == null ? "" : last.getText().strip();
        if (text.isEmpty()) {
            return "Belum ada pesan";
        }
        return Formatters.truncate(text, 60);
    }

    private static boolean participates(Conversation conversation, String userId) {
        if (conversation == null || userId == null) {
            return false;
        }
        for (String participantId : conversation.getParticipants()) {
            if (userId.equals(participantId)) {
                return true;
            }
        }
        return false;
    }
}
