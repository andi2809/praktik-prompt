package com.kerjainaja.controller;

import com.kerjainaja.model.Conversation;
import com.kerjainaja.model.Message;
import com.kerjainaja.model.MessageAttachment;
import com.kerjainaja.model.User;
import com.kerjainaja.service.AppContext;
import com.kerjainaja.util.Formatters;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

public class MessagesController implements ShellAware {
    @FXML private VBox root;
    @FXML private HBox chatLayout;
    @FXML private VBox conversationList;
    @FXML private Label chatNameLabel;
    @FXML private Label chatMetaLabel;
    @FXML private ScrollPane threadScroll;
    @FXML private VBox messageList;
    @FXML private Label chatEmptyLabel;
    @FXML private TextField messageField;
    @FXML private Button sendBtn;

    private final AppContext ctx = AppContext.get();
    private MainController shell;
    private Conversation selectedConversation;
    private boolean userListenerAttached;

    public MessagesController() {
    }

    @Override
    public void setShell(MainController shell) {
        this.shell = shell;
        if (!userListenerAttached) {
            ctx.currentUser.addListener((obs, oldUser, newUser) -> {
                if (this.shell != null) {
                    refresh();
                }
            });
            userListenerAttached = true;
        }
        refresh();
    }

    public void selectConversation(Conversation conversation) {
        this.selectedConversation = conversation;
        if (shell != null) {
            refresh();
        }
    }

    public void refresh() {
        User user = ctx.currentUser.get();
        if (user == null) {
            selectedConversation = null;
            conversationList.getChildren().clear();
            renderChat(null, null);
            if (shell != null) {
                shell.updateBadges();
            }
            return;
        }

        List<Conversation> conversations = new ArrayList<>();
        List<Conversation> loaded = ctx.messagingService.conversationsFor(user);
        if (loaded != null) {
            for (Conversation conversation : loaded) {
                if (conversation != null) {
                    conversations.add(conversation);
                }
            }
        }

        Conversation match = null;
        if (selectedConversation != null) {
            for (Conversation conversation : conversations) {
                if (conversation.getId().equals(selectedConversation.getId())) {
                    match = conversation;
                    break;
                }
            }
        }
        if (match != null) {
            selectedConversation = match;
        } else {
            selectedConversation = conversations.isEmpty() ? null : conversations.get(0);
        }

        if (selectedConversation != null) {
            ctx.messagingService.markRead(selectedConversation, user);
        }
        renderConversationList(conversations, user);
        renderChat(selectedConversation, user);
        if (shell != null) {
            shell.updateBadges();
        }
    }

    private void renderConversationList(List<Conversation> conversations, User user) {
        conversationList.getChildren().clear();
        if (conversations.isEmpty()) {
            Label empty = new Label("Belum ada percakapan.");
            empty.getStyleClass().add("ka-muted");
            empty.setWrapText(true);
            conversationList.getChildren().add(empty);
            return;
        }
        for (Conversation conversation : conversations) {
            conversationList.getChildren().add(buildConversationCard(conversation, user));
        }
    }

    private VBox buildConversationCard(Conversation conversation, User user) {
        User other = ctx.messagingService.otherParticipant(conversation, user.getId());

        VBox card = new VBox(4);
        card.getStyleClass().add("ka-conversation-card");
        if (selectedConversation != null && conversation.getId().equals(selectedConversation.getId())) {
            card.getStyleClass().add("active");
        }

        HBox header = new HBox(6);
        header.setAlignment(Pos.CENTER_LEFT);
        Label name = new Label(displayName(other));
        name.getStyleClass().add("ka-h3");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        header.getChildren().addAll(name, spacer);

        int unread = unreadCount(conversation, user);
        if (unread > 0) {
            Label badge = new Label(String.valueOf(unread));
            badge.getStyleClass().addAll("ka-badge", "ka-badge-info");
            header.getChildren().add(badge);
        }

        String preview = ctx.messagingService.preview(conversation);
        Label previewLabel = new Label(Formatters.truncate(
                preview == null || preview.isBlank() ? "Belum ada pesan." : preview, 45));
        previewLabel.getStyleClass().add("ka-muted");

        Label time = new Label(Formatters.dateTime(conversation.getUpdatedAt()));
        time.getStyleClass().add("ka-muted");

        card.getChildren().addAll(header, previewLabel, time);
        card.setOnMouseClicked(event -> selectConversation(conversation));
        return card;
    }

    private int unreadCount(Conversation conversation, User user) {
        List<Message> messages = ctx.messagingService.messagesFor(conversation);
        if (messages == null) {
            return 0;
        }
        int count = 0;
        for (Message message : messages) {
            if (message != null && !user.getId().equals(message.getSenderId()) && !message.isRead()) {
                count++;
            }
        }
        return count;
    }

    private void renderChat(Conversation conversation, User user) {
        messageList.getChildren().clear();
        if (conversation == null || user == null) {
            chatNameLabel.setText("Pesan");
            chatMetaLabel.setText(user == null
                    ? "Masuk untuk membaca dan mengirim pesan."
                    : "Pilih percakapan untuk mulai membaca pesan.");
            chatEmptyLabel.setText(user == null ? "Masuk untuk melihat percakapan" : "Belum ada percakapan");
            chatEmptyLabel.setVisible(true);
            chatEmptyLabel.setManaged(true);
            threadScroll.setVisible(false);
            threadScroll.setManaged(false);
            messageField.clear();
            messageField.setDisable(true);
            sendBtn.setDisable(true);
            return;
        }

        String otherName = displayName(ctx.messagingService.otherParticipant(conversation, user.getId()));
        chatNameLabel.setText(otherName);
        chatMetaLabel.setText("Percakapan dengan " + otherName);
        chatEmptyLabel.setVisible(false);
        chatEmptyLabel.setManaged(false);
        threadScroll.setVisible(true);
        threadScroll.setManaged(true);
        messageField.setDisable(false);
        sendBtn.setDisable(false);

        List<Message> messages = ctx.messagingService.messagesFor(conversation);
        if (messages == null || messages.isEmpty()) {
            Label empty = new Label("Belum ada pesan. Mulai percakapan sekarang.");
            empty.getStyleClass().add("ka-muted");
            messageList.getChildren().add(empty);
        } else {
            for (Message message : messages) {
                if (message != null) {
                    messageList.getChildren().add(buildMessageRow(message, user));
                }
            }
        }
        scrollToBottom();
    }

    private HBox buildMessageRow(Message message, User user) {
        boolean mine = user.getId().equals(message.getSenderId());
        HBox row = new HBox();
        row.setAlignment(mine ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        row.getStyleClass().add(mine ? "ka-bubble-row-mine" : "ka-bubble-row-other");

        VBox column = new VBox(3);
        column.setAlignment(mine ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

        Label bubble = new Label(message.getText() == null ? "" : message.getText());
        bubble.setWrapText(true);
        bubble.setMaxWidth(460);
        bubble.getStyleClass().add("ka-bubble");
        if (mine) {
            bubble.getStyleClass().add("ka-bubble-mine");
        }

        User sender = ctx.userById(message.getSenderId());
        String senderName = sender != null && !sender.firstName().isBlank() ? sender.firstName() : "Pengguna";
        Label meta = new Label(senderName + " · " + Formatters.dateTime(message.getCreatedAt()));
        meta.getStyleClass().add("ka-bubble-meta");

        column.getChildren().addAll(bubble, meta);

        MessageAttachment attachment = message.getAttachment();
        if (attachment != null) {
            Label file = new Label("Lampiran: " + attachmentLabel(attachment));
            file.getStyleClass().add("ka-muted");
            file.setWrapText(true);
            column.getChildren().add(file);
        }

        row.getChildren().add(column);
        return row;
    }

    private String attachmentLabel(MessageAttachment attachment) {
        String name = attachment.getName() == null || attachment.getName().isBlank()
                ? "Berkas" : attachment.getName();
        return attachment.getSizeKb() > 0 ? name + " (" + attachment.getSizeKb() + " KB)" : name;
    }

    private String displayName(User user) {
        if (user == null || user.getName() == null || user.getName().isBlank()) {
            return "Pengguna";
        }
        return user.getName();
    }

    private void scrollToBottom() {
        Platform.runLater(() -> {
            threadScroll.layout();
            threadScroll.setVvalue(1.0);
        });
    }

    @FXML
    private void handleSend() {
        User user = ctx.currentUser.get();
        if (user == null || selectedConversation == null) {
            return;
        }
        String text = messageField.getText() == null ? "" : messageField.getText().trim();
        if (text.isEmpty()) {
            return;
        }
        try {
            ctx.messagingService.sendMessage(selectedConversation, user, text);
        } catch (RuntimeException e) {
            if (shell != null) {
                String message = e.getMessage();
                shell.toast(message == null || message.isBlank() ? "Gagal mengirim pesan." : message, "error");
            }
            return;
        }
        messageField.clear();
        refresh();
        messageField.requestFocus();
    }
}
