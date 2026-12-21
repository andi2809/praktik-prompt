package com.kerjainaja.controller;

import com.kerjainaja.MainApp;
import com.kerjainaja.model.Order;
import com.kerjainaja.model.Project;
import com.kerjainaja.model.ProjectStatus;
import com.kerjainaja.model.Proposal;
import com.kerjainaja.model.ProposalStatus;
import com.kerjainaja.model.Role;
import com.kerjainaja.model.User;
import com.kerjainaja.service.AppContext;
import com.kerjainaja.util.Formatters;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.kordamp.ikonli.javafx.FontIcon;

import java.math.BigDecimal;
import java.net.URL;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ProjectsController implements ShellAware {
    private enum Tab { BROWSE, MY_PROJECTS, MY_PROPOSALS }

    private static final String ALL_CATEGORIES = "Semua kategori";

    @FXML private VBox root;
    @FXML private Button createProjectBtn;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> categoryFilter;
    @FXML private Button browseTabBtn;
    @FXML private Button myProjectsTabBtn;
    @FXML private Button myProposalsTabBtn;
    @FXML private VBox contentBox;

    private final AppContext ctx = AppContext.get();
    private MainController shell;
    private Tab tab = Tab.BROWSE;

    @FXML
    private void initialize() {
        categoryFilter.getItems().add(ALL_CATEGORIES);
        categoryFilter.getItems().addAll(AppContext.CATEGORIES);
        categoryFilter.getSelectionModel().selectFirst();
        categoryFilter.valueProperty().addListener((obs, old, value) -> {
            if (shell != null && tab == Tab.BROWSE) {
                renderContent();
            }
        });
        searchField.textProperty().addListener((obs, old, value) -> {
            if (shell != null && tab == Tab.BROWSE) {
                renderContent();
            }
        });
        ctx.currentUser.addListener((obs, old, user) -> {
            if (shell != null) {
                refresh();
            }
        });
    }

    @Override
    public void setShell(MainController shell) {
        this.shell = shell;
        refresh();
    }

    @FXML
    private void showBrowseTab() {
        switchTab(Tab.BROWSE);
    }

    @FXML
    private void showMyProjectsTab() {
        switchTab(Tab.MY_PROJECTS);
    }

    @FXML
    private void showMyProposalsTab() {
        switchTab(Tab.MY_PROPOSALS);
    }

    private void switchTab(Tab next) {
        tab = next;
        refresh();
    }

    private void normalizeTab() {
        User user = ctx.currentUser.get();
        boolean client = user != null && user.getRole() == Role.CLIENT;
        boolean provider = user != null && user.getRole() == Role.PROVIDER;
        if (tab == Tab.MY_PROJECTS && !client) {
            tab = Tab.BROWSE;
        }
        if (tab == Tab.MY_PROPOSALS && !provider) {
            tab = Tab.BROWSE;
        }
        if (tab == null) {
            tab = Tab.BROWSE;
        }
    }

    private void refresh() {
        normalizeTab();
        User user = ctx.currentUser.get();
        boolean client = user != null && user.getRole() == Role.CLIENT;
        boolean provider = user != null && user.getRole() == Role.PROVIDER;
        toggle(createProjectBtn, client);
        toggle(myProjectsTabBtn, client);
        toggle(myProposalsTabBtn, provider);
        setActive(browseTabBtn, tab == Tab.BROWSE);
        setActive(myProjectsTabBtn, tab == Tab.MY_PROJECTS);
        setActive(myProposalsTabBtn, tab == Tab.MY_PROPOSALS);
        renderContent();
    }

    private void renderContent() {
        contentBox.getChildren().clear();
        try {
            switch (tab) {
                case MY_PROJECTS -> renderMyProjects();
                case MY_PROPOSALS -> renderMyProposals();
                default -> renderBrowse();
            }
        } catch (RuntimeException e) {
            contentBox.getChildren().setAll(emptyState("Gagal memuat data proyek.", message(e)));
            if (shell != null) {
                shell.toast(message(e), "error");
            }
        }
    }

    // ---------- Browse ----------

    private void renderBrowse() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim();
        String category = categoryFilter.getValue();
        if (category == null || ALL_CATEGORIES.equalsIgnoreCase(category)) {
            category = null;
        }
        List<Project> projects = ctx.projectService.openProjects(query, category);
        if (projects == null || projects.isEmpty()) {
            contentBox.getChildren().add(emptyState("Tidak ada proyek ditemukan.",
                    "Coba ubah kata kunci pencarian atau filter kategori."));
            return;
        }
        for (Project project : projects) {
            if (project != null) {
                contentBox.getChildren().add(buildBrowseCard(project));
            }
        }
    }

    private VBox buildBrowseCard(Project project) {
        VBox card = new VBox(10);
        card.getStyleClass().add("ka-card");

        Label title = wrapped(safe(project.getTitle()), "ka-h3");
        HBox.setHgrow(title, Priority.ALWAYS);
        title.setMaxWidth(Double.MAX_VALUE);
        HBox top = new HBox(10, title, projectBadge(project.getStatus()));
        top.setAlignment(Pos.TOP_LEFT);

        HBox meta = new HBox(8);
        meta.setAlignment(Pos.CENTER_LEFT);
        if (notBlank(project.getCategory())) {
            meta.getChildren().add(label(project.getCategory(), "ka-chip"));
        }
        if (notBlank(project.getWorkType())) {
            meta.getChildren().add(label(project.getWorkType(), "ka-chip"));
        }
        if (notBlank(project.getExperienceLevel())) {
            meta.getChildren().add(label(project.getExperienceLevel(), "ka-chip"));
        }
        meta.getChildren().add(label("oleh " + ctx.userName(project.getClientId()), "ka-muted"));

        Label description = wrapped(safe(project.getDescription()), "ka-secondary");

        Label budget = label("Anggaran: " + Formatters.currency(project.getBudget()), "ka-secondary");
        budget.setStyle("-fx-font-weight: bold;");
        Label deadline = label("Tenggat: " + Formatters.date(project.getDeadline()), "ka-muted");
        Label proposalCount = label(countProposals(project) + " proposal", "ka-muted");
        HBox facts = new HBox(18, budget, deadline, proposalCount);
        facts.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(top, meta, description);
        FlowPane skills = skillChips(project);
        if (skills != null) {
            card.getChildren().add(skills);
        }
        card.getChildren().add(facts);

        User user = ctx.currentUser.get();
        Button sendBtn = new Button("Kirim Proposal");
        sendBtn.getStyleClass().addAll("ka-btn", "ka-btn-primary", "ka-btn-sm");
        sendBtn.setGraphic(new FontIcon("fth-send:14"));
        boolean already = user != null && user.getRole() == Role.PROVIDER
                && ctx.projectService.hasProposed(project, user);
        if (already) {
            sendBtn.setText("Proposal Terkirim");
            sendBtn.setGraphic(new FontIcon("fth-check:14"));
            sendBtn.setDisable(true);
        } else if (project.getStatus() == ProjectStatus.CLOSED) {
            sendBtn.setText("Proyek Ditutup");
            sendBtn.setDisable(true);
        }
        sendBtn.setOnAction(e -> handleSendProposal(project));

        Region footerSpacer = new Region();
        HBox.setHgrow(footerSpacer, Priority.ALWAYS);
        HBox footer = new HBox(8, footerSpacer, sendBtn);
        footer.setAlignment(Pos.CENTER_RIGHT);
        card.getChildren().add(footer);
        return card;
    }

    private int countProposals(Project project) {
        List<Proposal> proposals = ctx.projectService.proposalsForProject(project);
        return proposals == null ? 0 : proposals.size();
    }

    private void handleSendProposal(Project project) {
        if (shell == null) {
            return;
        }
        User user = ctx.currentUser.get();
        if (user == null) {
            shell.requireLogin("Masuk sebagai penyedia untuk mengirim proposal.");
            return;
        }
        if (user.getRole() != Role.PROVIDER) {
            shell.toast("Masuk sebagai penyedia untuk mengirim proposal.", "warning");
            return;
        }
        if (ctx.projectService.hasProposed(project, user)) {
            shell.toast("Proposal untuk proyek ini sudah terkirim.", "info");
            refresh();
            return;
        }
        openProposalDialog(project, user);
    }

    private void openProposalDialog(Project project, User user) {
        Window owner = shell == null ? null : shell.window();
        Stage stage = new Stage();
        stage.setTitle("Kirim Proposal — KerjainAja");
        if (owner != null) {
            stage.initOwner(owner);
        }
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setResizable(false);

        TextField amountField = new TextField();
        amountField.setPromptText("Nominal penawaran (Rp)");
        amountField.getStyleClass().add("ka-field");

        TextField daysField = new TextField();
        daysField.setPromptText("Estimasi pengerjaan (hari)");
        daysField.getStyleClass().add("ka-field");

        TextArea messageArea = new TextArea();
        messageArea.setPromptText("Jelaskan pendekatan dan alasanmu cocok untuk proyek ini...");
        messageArea.setPrefRowCount(4);
        messageArea.setWrapText(true);
        messageArea.getStyleClass().addAll("ka-field", "ka-textarea");

        Label errorLabel = label("", "ka-error");
        errorLabel.setWrapText(true);
        errorLabel.setManaged(false);
        errorLabel.setVisible(false);

        Button cancelBtn = new Button("Batal");
        cancelBtn.getStyleClass().addAll("ka-btn", "ka-btn-ghost");
        cancelBtn.setOnAction(e -> stage.close());
        Button submitBtn = new Button("Kirim Proposal");
        submitBtn.getStyleClass().addAll("ka-btn", "ka-btn-primary");
        submitBtn.setGraphic(new FontIcon("fth-send:14"));
        HBox actions = new HBox(8, cancelBtn, submitBtn);
        actions.setAlignment(Pos.CENTER_RIGHT);
        actions.getStyleClass().add("ka-dialog-actions");

        VBox dialogRoot = new VBox(12);
        dialogRoot.getStyleClass().add("ka-dialog");
        dialogRoot.setPrefWidth(480);
        dialogRoot.getChildren().addAll(
                label("Kirim Proposal", "ka-dialog-title"),
                wrapped(safe(project.getTitle()), "ka-muted"),
                field("Nominal penawaran (Rp)", amountField),
                field("Estimasi pengerjaan (hari)", daysField),
                field("Pesan proposal", messageArea),
                errorLabel,
                actions);

        submitBtn.setOnAction(e -> {
            try {
                String amountText = amountField.getText() == null ? "" : amountField.getText().trim();
                String daysText = daysField.getText() == null ? "" : daysField.getText().trim();
                BigDecimal amount;
                int days;
                try {
                    amount = new BigDecimal(amountText);
                    days = Integer.parseInt(daysText);
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException("Nominal dan estimasi hari harus berupa angka yang valid.");
                }
                ctx.projectService.submitProposal(user, project, amount, days, messageArea.getText());
                stage.close();
                if (shell != null) {
                    shell.toast("Proposal terkirim.", "success");
                }
                refresh();
            } catch (RuntimeException ex) {
                String msg = message(ex);
                errorLabel.setText(msg);
                errorLabel.setManaged(true);
                errorLabel.setVisible(true);
                showAlert(stage, "Gagal Mengirim Proposal", msg);
            }
        });

        Scene scene = new Scene(dialogRoot);
        addStylesheet(scene);
        stage.setScene(scene);
        stage.sizeToScene();
        stage.showAndWait();
    }

    // ---------- My projects (client) ----------

    private void renderMyProjects() {
        User user = ctx.currentUser.get();
        if (user == null || user.getRole() != Role.CLIENT) {
            contentBox.getChildren().add(emptyState("Proyek Saya hanya untuk klien.",
                    "Masuk dengan akun klien untuk melihat dan mengelola proyekmu."));
            return;
        }
        List<Project> projects = ctx.projectService.projectsByClient(user);
        if (projects == null || projects.isEmpty()) {
            contentBox.getChildren().add(emptyState("Belum ada proyek.",
                    "Terbitkan proyek pertamamu untuk mulai menerima proposal dari penyedia."));
            return;
        }
        for (Project project : projects) {
            if (project != null) {
                contentBox.getChildren().add(buildClientProjectCard(project));
            }
        }
    }

    private VBox buildClientProjectCard(Project project) {
        VBox card = new VBox(10);
        card.getStyleClass().add("ka-card");

        Label title = wrapped(safe(project.getTitle()), "ka-h3");
        HBox.setHgrow(title, Priority.ALWAYS);
        title.setMaxWidth(Double.MAX_VALUE);
        HBox top = new HBox(10, title, projectBadge(project.getStatus()));
        top.setAlignment(Pos.TOP_LEFT);

        HBox meta = new HBox(8);
        meta.setAlignment(Pos.CENTER_LEFT);
        if (notBlank(project.getCategory())) {
            meta.getChildren().add(label(project.getCategory(), "ka-chip"));
        }
        meta.getChildren().addAll(
                label("Anggaran: " + Formatters.currency(project.getBudget()), "ka-secondary"),
                label("Tenggat: " + Formatters.date(project.getDeadline()), "ka-muted"));

        Label description = wrapped(safe(project.getDescription()), "ka-secondary");
        card.getChildren().addAll(top, meta, description);
        FlowPane skills = skillChips(project);
        if (skills != null) {
            card.getChildren().add(skills);
        }

        if (project.getStatus() == ProjectStatus.OPEN) {
            Button closeBtn = new Button("Tutup Proyek");
            closeBtn.getStyleClass().addAll("ka-btn", "ka-btn-sm");
            closeBtn.setGraphic(new FontIcon("fth-x-circle:14"));
            closeBtn.setOnAction(e -> handleCloseProject(project));
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            HBox closeRow = new HBox(8, spacer, closeBtn);
            closeRow.setAlignment(Pos.CENTER_RIGHT);
            card.getChildren().add(closeRow);
        }

        Region divider = new Region();
        divider.getStyleClass().add("ka-divider");
        card.getChildren().add(divider);

        List<Proposal> proposals = ctx.projectService.proposalsForProject(project);
        if (proposals == null) {
            proposals = List.of();
        }
        card.getChildren().add(label("Proposal Masuk (" + proposals.size() + ")", "ka-field-label"));
        if (proposals.isEmpty()) {
            card.getChildren().add(label("Belum ada proposal untuk proyek ini.", "ka-muted"));
            return card;
        }
        boolean ownerOpen = project.getStatus() == ProjectStatus.OPEN;
        for (Proposal proposal : proposals) {
            if (proposal != null) {
                card.getChildren().add(buildProposalRow(proposal, ownerOpen));
            }
        }
        return card;
    }

    private VBox buildProposalRow(Proposal proposal, boolean ownerOpen) {
        VBox row = new VBox(6);
        row.getStyleClass().add("ka-list-card");

        Label name = label(ctx.userName(proposal.getProviderId()), "ka-h3");
        name.setStyle("-fx-font-size: 13.5px;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox top = new HBox(8, name, spacer, proposalBadge(proposal.getStatus()));
        top.setAlignment(Pos.CENTER_LEFT);

        Label meta = label("Penawaran " + Formatters.currency(proposal.getAmount())
                + " · " + proposal.getDelivery() + " hari", "ka-secondary");
        Label messageLabel = wrapped(safe(proposal.getMessage()), "ka-muted");
        row.getChildren().addAll(top, meta, messageLabel);

        if (proposal.getStatus() == ProposalStatus.PENDING && ownerOpen) {
            Button acceptBtn = new Button("Terima");
            acceptBtn.getStyleClass().addAll("ka-btn", "ka-btn-primary", "ka-btn-sm");
            acceptBtn.setGraphic(new FontIcon("fth-check:13"));
            acceptBtn.setOnAction(e -> handleAcceptProposal(proposal));
            Button rejectBtn = new Button("Tolak");
            rejectBtn.getStyleClass().addAll("ka-btn", "ka-btn-danger", "ka-btn-sm");
            rejectBtn.setGraphic(new FontIcon("fth-x:13"));
            rejectBtn.setOnAction(e -> handleRejectProposal(proposal));
            HBox actions = new HBox(8, acceptBtn, rejectBtn);
            actions.setAlignment(Pos.CENTER_LEFT);
            row.getChildren().add(actions);
        }
        return row;
    }

    private void handleAcceptProposal(Proposal proposal) {
        if (shell == null) {
            return;
        }
        User user = ctx.currentUser.get();
        if (user == null || user.getRole() != Role.CLIENT) {
            shell.toast("Hanya klien pemilik proyek yang dapat menerima proposal.", "warning");
            return;
        }
        boolean confirmed = confirm("Terima Proposal",
                "Terima proposal dari " + ctx.userName(proposal.getProviderId())
                        + "? Pesanan akan dibuat otomatis dan proyek ditutup.");
        if (!confirmed) {
            return;
        }
        try {
            Order order = ctx.projectService.acceptProposal(user, proposal);
            String orderId = order == null ? "" : safe(order.getId());
            shell.toast("Proposal diterima. Pesanan " + orderId + " dibuat.", "success");
            shell.updateBadges();
            shell.navigateOrders();
        } catch (RuntimeException e) {
            shell.toast(message(e), "error");
            refresh();
        }
    }

    private void handleRejectProposal(Proposal proposal) {
        if (shell == null) {
            return;
        }
        User user = ctx.currentUser.get();
        if (user == null || user.getRole() != Role.CLIENT) {
            shell.toast("Hanya klien pemilik proyek yang dapat menolak proposal.", "warning");
            return;
        }
        boolean confirmed = confirm("Tolak Proposal",
                "Tolak proposal dari " + ctx.userName(proposal.getProviderId()) + "?");
        if (!confirmed) {
            return;
        }
        try {
            ctx.projectService.rejectProposal(user, proposal);
            shell.toast("Proposal ditolak.", "success");
            refresh();
        } catch (RuntimeException e) {
            shell.toast(message(e), "error");
            refresh();
        }
    }

    private void handleCloseProject(Project project) {
        if (shell == null) {
            return;
        }
        User user = ctx.currentUser.get();
        if (user == null || user.getRole() != Role.CLIENT) {
            shell.toast("Hanya klien pemilik proyek yang dapat menutup proyek.", "warning");
            return;
        }
        boolean confirmed = confirm("Tutup Proyek",
                "Tutup proyek \"" + safe(project.getTitle()) + "\"? Penyedia tidak dapat mengirim proposal baru.");
        if (!confirmed) {
            return;
        }
        try {
            ctx.projectService.closeProject(user, project);
            shell.toast("Proyek ditutup.", "success");
            refresh();
        } catch (RuntimeException e) {
            shell.toast(message(e), "error");
            refresh();
        }
    }

    // ---------- My proposals (provider) ----------

    private void renderMyProposals() {
        User user = ctx.currentUser.get();
        if (user == null || user.getRole() != Role.PROVIDER) {
            contentBox.getChildren().add(emptyState("Proposal Saya hanya untuk penyedia.",
                    "Masuk dengan akun penyedia untuk melihat proposal yang kamu kirim."));
            return;
        }
        List<Proposal> proposals = ctx.projectService.proposalsByProvider(user);
        if (proposals == null || proposals.isEmpty()) {
            contentBox.getChildren().add(emptyState("Belum ada proposal.",
                    "Jelajahi proyek terbuka di tab Jelajahi Proyek dan kirim proposal pertamamu."));
            return;
        }
        for (Proposal proposal : proposals) {
            if (proposal != null) {
                contentBox.getChildren().add(buildProviderProposalCard(proposal));
            }
        }
    }

    private VBox buildProviderProposalCard(Proposal proposal) {
        Project project = ctx.projectById(proposal.getProjectId());
        VBox card = new VBox(8);
        card.getStyleClass().add("ka-card");

        Label title = wrapped(project == null ? "Proyek tidak ditemukan" : safe(project.getTitle()), "ka-h3");
        HBox.setHgrow(title, Priority.ALWAYS);
        title.setMaxWidth(Double.MAX_VALUE);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox top = new HBox(10, title, spacer, proposalBadge(proposal.getStatus()));
        top.setAlignment(Pos.TOP_LEFT);

        String metaText = "Penawaran " + Formatters.currency(proposal.getAmount())
                + " · " + proposal.getDelivery() + " hari";
        if (project != null && notBlank(project.getCategory())) {
            metaText += " · " + project.getCategory();
        }
        Label meta = label(metaText, "ka-secondary");
        Label messageLabel = wrapped(safe(proposal.getMessage()), "ka-secondary");
        card.getChildren().addAll(top, meta, messageLabel);

        if (project != null) {
            HBox facts = new HBox(18,
                    label("Status proyek: " + (project.getStatus() == null ? "—" : project.getStatus().label()), "ka-muted"),
                    label("Anggaran klien: " + Formatters.currency(project.getBudget()), "ka-muted"),
                    label("Dikirim " + Formatters.dateTime(proposal.getCreatedAt()), "ka-muted"));
            facts.setAlignment(Pos.CENTER_LEFT);
            card.getChildren().add(facts);
        }
        return card;
    }

    // ---------- Create project ----------

    @FXML
    private void handleCreateProject() {
        if (shell == null) {
            return;
        }
        User user = ctx.currentUser.get();
        if (user == null) {
            shell.requireLogin("Masuk sebagai klien untuk menerbitkan proyek.");
            return;
        }
        if (user.getRole() != Role.CLIENT) {
            shell.toast("Masuk sebagai klien untuk menerbitkan proyek.", "warning");
            return;
        }
        openCreateProjectDialog(user);
    }

    private void openCreateProjectDialog(User user) {
        Window owner = shell == null ? null : shell.window();
        Stage stage = new Stage();
        stage.setTitle("Terbitkan Proyek — KerjainAja");
        if (owner != null) {
            stage.initOwner(owner);
        }
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setResizable(false);

        TextField titleField = new TextField();
        titleField.setPromptText("Judul proyek");
        titleField.getStyleClass().add("ka-field");

        ComboBox<String> categoryCombo = new ComboBox<>();
        categoryCombo.getItems().addAll(AppContext.CATEGORIES);
        categoryCombo.getSelectionModel().selectFirst();
        categoryCombo.getStyleClass().add("ka-combo");
        categoryCombo.setMaxWidth(Double.MAX_VALUE);

        TextArea descriptionArea = new TextArea();
        descriptionArea.setPromptText("Jelaskan kebutuhan, ruang lingkup, dan hasil yang diharapkan...");
        descriptionArea.setPrefRowCount(4);
        descriptionArea.setWrapText(true);
        descriptionArea.getStyleClass().addAll("ka-field", "ka-textarea");

        TextField budgetField = new TextField();
        budgetField.setPromptText("Anggaran (Rp)");
        budgetField.getStyleClass().add("ka-field");

        DatePicker deadlinePicker = new DatePicker(LocalDate.now().plusDays(14));
        deadlinePicker.getStyleClass().add("ka-field");
        deadlinePicker.setMaxWidth(Double.MAX_VALUE);

        TextField skillsField = new TextField();
        skillsField.setPromptText("Pisahkan dengan koma, mis. Desain, Figma, Branding");
        skillsField.getStyleClass().add("ka-field");

        Label errorLabel = label("", "ka-error");
        errorLabel.setWrapText(true);
        errorLabel.setManaged(false);
        errorLabel.setVisible(false);

        Button cancelBtn = new Button("Batal");
        cancelBtn.getStyleClass().addAll("ka-btn", "ka-btn-ghost");
        cancelBtn.setOnAction(e -> stage.close());
        Button submitBtn = new Button("Terbitkan Proyek");
        submitBtn.getStyleClass().addAll("ka-btn", "ka-btn-primary");
        submitBtn.setGraphic(new FontIcon("fth-plus:14"));
        HBox actions = new HBox(8, cancelBtn, submitBtn);
        actions.setAlignment(Pos.CENTER_RIGHT);
        actions.getStyleClass().add("ka-dialog-actions");

        HBox facts = new HBox(10);
        VBox budgetBox = field("Anggaran (Rp)", budgetField);
        VBox deadlineBox = field("Tenggat", deadlinePicker);
        HBox.setHgrow(budgetBox, Priority.ALWAYS);
        HBox.setHgrow(deadlineBox, Priority.ALWAYS);
        facts.getChildren().addAll(budgetBox, deadlineBox);

        VBox dialogRoot = new VBox(12);
        dialogRoot.getStyleClass().add("ka-dialog");
        dialogRoot.setPrefWidth(540);
        dialogRoot.getChildren().addAll(
                label("Terbitkan Proyek", "ka-dialog-title"),
                wrapped("Proyek akan tampil di daftar proyek terbuka dan dapat dilamar penyedia.", "ka-muted"),
                field("Judul proyek", titleField),
                field("Kategori", categoryCombo),
                field("Deskripsi", descriptionArea),
                facts,
                field("Keahlian dibutuhkan", skillsField),
                errorLabel,
                actions);

        submitBtn.setOnAction(e -> {
            try {
                BigDecimal budget;
                try {
                    String budgetText = budgetField.getText() == null ? "" : budgetField.getText().trim();
                    budget = new BigDecimal(budgetText);
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException("Anggaran harus berupa angka yang valid.");
                }
                List<String> skills = new ArrayList<>();
                String skillsText = skillsField.getText();
                if (skillsText != null) {
                    for (String part : skillsText.split(",")) {
                        String skill = part.trim();
                        if (!skill.isEmpty()) {
                            skills.add(skill);
                        }
                    }
                }
                ctx.projectService.createProject(user, titleField.getText(), categoryCombo.getValue(),
                        descriptionArea.getText(), budget, deadlinePicker.getValue(), skills);
                stage.close();
                if (shell != null) {
                    shell.toast("Proyek berhasil diterbitkan.", "success");
                }
                tab = Tab.MY_PROJECTS;
                refresh();
            } catch (RuntimeException ex) {
                String msg = message(ex);
                errorLabel.setText(msg);
                errorLabel.setManaged(true);
                errorLabel.setVisible(true);
                showAlert(stage, "Gagal Menerbitkan Proyek", msg);
            }
        });

        Scene scene = new Scene(dialogRoot);
        addStylesheet(scene);
        stage.setScene(scene);
        stage.sizeToScene();
        stage.showAndWait();
    }

    // ---------- UI helpers ----------

    private static void toggle(Node node, boolean visible) {
        if (node == null) {
            return;
        }
        node.setVisible(visible);
        node.setManaged(visible);
    }

    private static void setActive(Button button, boolean active) {
        if (button == null) {
            return;
        }
        if (active) {
            if (!button.getStyleClass().contains("active")) {
                button.getStyleClass().add("active");
            }
        } else {
            button.getStyleClass().remove("active");
        }
    }

    private static Label label(String text, String... styleClasses) {
        Label label = new Label(text == null ? "" : text);
        label.getStyleClass().addAll(styleClasses);
        return label;
    }

    private static Label wrapped(String text, String... styleClasses) {
        Label label = label(text, styleClasses);
        label.setWrapText(true);
        return label;
    }

    private static Label badge(String text, String kind) {
        Label label = new Label(text == null ? "" : text);
        label.getStyleClass().add("ka-badge");
        if (kind != null && !kind.isEmpty()) {
            label.getStyleClass().add("ka-badge-" + kind);
        }
        return label;
    }

    private static Label projectBadge(ProjectStatus status) {
        String kind = status == ProjectStatus.OPEN ? "success" : "";
        return badge(status == null ? "—" : status.label(), kind);
    }

    private static Label proposalBadge(ProposalStatus status) {
        String kind = switch (status == null ? ProposalStatus.PENDING : status) {
            case PENDING -> "warning";
            case ACCEPTED -> "success";
            case REJECTED -> "error";
        };
        return badge(status == null ? "—" : status.label(), kind);
    }

    private VBox emptyState(String title, String text) {
        VBox box = new VBox(8);
        box.getStyleClass().add("ka-empty");
        box.getChildren().addAll(
                label(title, "ka-empty-title"),
                wrapped(text, "ka-empty-text"));
        return box;
    }

    private FlowPane skillChips(Project project) {
        List<String> skills = project.getSkills();
        if (skills == null || skills.isEmpty()) {
            return null;
        }
        FlowPane pane = new FlowPane(6, 6);
        for (String skill : skills) {
            if (notBlank(skill)) {
                pane.getChildren().add(label(skill.trim(), "ka-chip"));
            }
        }
        return pane.getChildren().isEmpty() ? null : pane;
    }

    private static VBox field(String labelText, Node control) {
        VBox box = new VBox(5);
        box.getChildren().addAll(label(labelText, "ka-field-label"), control);
        if (control instanceof Region region) {
            region.setMaxWidth(Double.MAX_VALUE);
        }
        return box;
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    private static boolean notBlank(String value) {
        return value != null && !value.isBlank();
    }

    private static String message(Throwable error) {
        if (error == null || error.getMessage() == null || error.getMessage().isBlank()) {
            return "Terjadi kesalahan.";
        }
        return error.getMessage();
    }

    private static void addStylesheet(Scene scene) {
        URL css = MainApp.class.getResource("/css/kerjainaja.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }
    }

    private static void style(DialogPane pane) {
        URL css = MainApp.class.getResource("/css/kerjainaja.css");
        if (css != null && !pane.getStylesheets().contains(css.toExternalForm())) {
            pane.getStylesheets().add(css.toExternalForm());
        }
    }

    private boolean confirm(String title, String message) {
        Window owner = shell == null ? null : shell.window();
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.OK, ButtonType.CANCEL);
        alert.setTitle(title);
        alert.setHeaderText(title);
        if (owner != null) {
            alert.initOwner(owner);
        }
        style(alert.getDialogPane());
        return alert.showAndWait().filter(button -> button == ButtonType.OK).isPresent();
    }

    private static void showAlert(Window owner, String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        if (owner != null) {
            alert.initOwner(owner);
        }
        style(alert.getDialogPane());
        alert.showAndWait();
    }
}
