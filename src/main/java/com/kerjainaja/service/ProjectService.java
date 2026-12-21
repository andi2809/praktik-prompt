package com.kerjainaja.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import com.kerjainaja.model.Order;
import com.kerjainaja.model.OrderEvent;
import com.kerjainaja.model.OrderStatus;
import com.kerjainaja.model.Project;
import com.kerjainaja.model.ProjectStatus;
import com.kerjainaja.model.Proposal;
import com.kerjainaja.model.ProposalStatus;
import com.kerjainaja.model.Role;
import com.kerjainaja.model.User;

public class ProjectService {
    private static final BigDecimal MIN_BUDGET = new BigDecimal("50000");

    private final AppContext ctx;

    public ProjectService(AppContext ctx) {
        this.ctx = ctx;
    }

    public List<Project> openProjects(String query, String category) {
        List<Project> result = new ArrayList<>();
        String wantedCategory = category == null ? "" : category.trim();
        boolean filterCategory = !wantedCategory.isEmpty() && !"Semua kategori".equalsIgnoreCase(wantedCategory);
        List<String> tokens = tokens(query);

        for (Project project : ctx.projects) {
            if (project == null || project.getStatus() != ProjectStatus.OPEN) {
                continue;
            }
            if (filterCategory && !wantedCategory.equalsIgnoreCase(safe(project.getCategory()))) {
                continue;
            }
            if (!tokens.isEmpty() && !matches(project, tokens)) {
                continue;
            }
            result.add(project);
        }
        result.sort(Comparator.comparing(Project::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())));
        return result;
    }

    public List<Project> projectsByClient(User client) {
        List<Project> result = new ArrayList<>();
        if (client == null) {
            return result;
        }
        for (Project project : ctx.projects) {
            if (project != null && Objects.equals(project.getClientId(), client.getId())) {
                result.add(project);
            }
        }
        result.sort(Comparator.comparing(Project::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())));
        return result;
    }

    public List<Proposal> proposalsForProject(Project project) {
        List<Proposal> result = new ArrayList<>();
        if (project == null) {
            return result;
        }
        for (Proposal proposal : ctx.proposals) {
            if (proposal != null && Objects.equals(proposal.getProjectId(), project.getId())) {
                result.add(proposal);
            }
        }
        result.sort(Comparator.comparing(Proposal::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())));
        return result;
    }

    public List<Proposal> proposalsByProvider(User provider) {
        List<Proposal> result = new ArrayList<>();
        if (provider == null) {
            return result;
        }
        for (Proposal proposal : ctx.proposals) {
            if (proposal != null && Objects.equals(proposal.getProviderId(), provider.getId())) {
                result.add(proposal);
            }
        }
        result.sort(Comparator.comparing(Proposal::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())));
        return result;
    }

    public Project createProject(
            User client,
            String title,
            String category,
            String description,
            BigDecimal budget,
            LocalDate deadline,
            List<String> skills) {
        if (client == null || client.getRole() != Role.CLIENT) {
            throw new IllegalArgumentException("Hanya klien yang dapat membuat proyek.");
        }
        String cleanTitle = validateTitle(title);
        String cleanCategory = validateCategory(category);
        String cleanDescription = validateDescription(description);
        validateBudget(budget);
        validateDeadline(deadline);

        Project project = new Project(ctx.uid("PRJ"), client.getId(), cleanTitle, cleanCategory, budget, deadline);
        project.setDescription(cleanDescription);
        project.setSkills(resolveSkills(skills, cleanCategory));
        project.setWorkType("Remote");
        project.setExperienceLevel("Menengah");
        project.setDuration("1–2 minggu");
        project.setStatus(ProjectStatus.OPEN);
        LocalDateTime now = LocalDateTime.now();
        project.setCreatedAt(now);
        project.setUpdatedAt(now);
        ctx.projects.add(project);
        return project;
    }

    public void closeProject(User client, Project project) {
        if (project == null) {
            throw new IllegalArgumentException("Proyek tidak ditemukan.");
        }
        if (client == null || !Objects.equals(client.getId(), project.getClientId())) {
            throw new IllegalArgumentException("Anda tidak berwenang menutup proyek ini.");
        }
        if (project.getStatus() != ProjectStatus.OPEN) {
            throw new IllegalArgumentException("Proyek sudah ditutup.");
        }
        project.setStatus(ProjectStatus.CLOSED);
        project.setUpdatedAt(LocalDateTime.now());
    }

    public boolean hasProposed(Project project, User provider) {
        if (project == null || provider == null) {
            return false;
        }
        for (Proposal proposal : ctx.proposals) {
            if (proposal != null
                    && Objects.equals(proposal.getProjectId(), project.getId())
                    && Objects.equals(proposal.getProviderId(), provider.getId())) {
                return true;
            }
        }
        return false;
    }

    public Proposal submitProposal(
            User provider,
            Project project,
            BigDecimal amount,
            int deliveryDays,
            String message) {
        if (provider == null || provider.getRole() != Role.PROVIDER) {
            throw new IllegalArgumentException("Hanya penyedia yang dapat mengirim proposal.");
        }
        if (project == null) {
            throw new IllegalArgumentException("Proyek tidak ditemukan.");
        }
        if (project.getStatus() != ProjectStatus.OPEN) {
            throw new IllegalArgumentException("Proyek sudah ditutup.");
        }
        if (Objects.equals(provider.getId(), project.getClientId())) {
            throw new IllegalArgumentException("Anda tidak dapat mengirim proposal untuk proyek sendiri.");
        }
        if (hasProposed(project, provider)) {
            throw new IllegalArgumentException("Anda sudah mengirim proposal untuk proyek ini.");
        }
        if (amount == null || amount.compareTo(MIN_BUDGET) < 0) {
            throw new IllegalArgumentException("Penawaran minimal Rp50.000.");
        }
        if (deliveryDays < 1 || deliveryDays > 365) {
            throw new IllegalArgumentException("Waktu pengerjaan harus antara 1 dan 365 hari.");
        }
        String cleanMessage = message == null ? "" : message.trim();
        if (cleanMessage.length() < 20) {
            throw new IllegalArgumentException("Pesan proposal minimal 20 karakter.");
        }
        LocalDateTime now = LocalDateTime.now();
        Proposal proposal = new Proposal(ctx.uid("PRP"), project.getId(), provider.getId(), amount, cleanMessage,
                deliveryDays);
        proposal.setStatus(ProposalStatus.PENDING);
        proposal.setCreatedAt(now);
        ctx.proposals.add(proposal);
        notifyUser(project.getClientId(), "Proposal baru",
                "Proposal baru untuk proyek " + safe(project.getTitle()) + " dari " + safe(provider.getName()) + ".",
                "projects");
        return proposal;
    }

    public void rejectProposal(User client, Proposal proposal) {
        if (proposal == null) {
            throw new IllegalArgumentException("Proposal tidak ditemukan.");
        }
        Project project = ctx.projectById(proposal.getProjectId());
        if (project == null) {
            throw new IllegalArgumentException("Proyek tidak ditemukan.");
        }
        if (client == null || !Objects.equals(client.getId(), project.getClientId())) {
            throw new IllegalArgumentException("Anda tidak berwenang menolak proposal ini.");
        }
        if (proposal.getStatus() != ProposalStatus.PENDING) {
            throw new IllegalArgumentException("Proposal sudah diproses.");
        }
        proposal.setStatus(ProposalStatus.REJECTED);
        notifyUser(proposal.getProviderId(), "Proposal ditolak",
                "Proposal Anda untuk proyek " + safe(project.getTitle()) + " ditolak oleh klien.", "projects");
    }

    public Order acceptProposal(User client, Proposal proposal) {
        if (proposal == null) {
            throw new IllegalArgumentException("Proposal tidak ditemukan.");
        }
        Project project = ctx.projectById(proposal.getProjectId());
        if (project == null) {
            throw new IllegalArgumentException("Proyek tidak ditemukan.");
        }
        if (client == null || !Objects.equals(client.getId(), project.getClientId())) {
            throw new IllegalArgumentException("Anda tidak berwenang menerima proposal ini.");
        }
        if (proposal.getStatus() != ProposalStatus.PENDING) {
            throw new IllegalArgumentException("Proposal sudah diproses.");
        }
        if (project.getStatus() != ProjectStatus.OPEN) {
            throw new IllegalArgumentException("Proyek sudah ditutup.");
        }

        LocalDateTime now = LocalDateTime.now();
        for (Proposal other : ctx.proposals) {
            if (other == null || other == proposal || other.getStatus() != ProposalStatus.PENDING) {
                continue;
            }
            if (!Objects.equals(other.getProjectId(), project.getId())) {
                continue;
            }
            other.setStatus(ProposalStatus.REJECTED);
            notifyUser(other.getProviderId(), "Proposal ditolak",
                    "Proposal Anda untuk proyek " + safe(project.getTitle())
                            + " ditolak karena klien memilih penyedia lain.",
                    "projects");
        }

        proposal.setStatus(ProposalStatus.ACCEPTED);
        project.setStatus(ProjectStatus.CLOSED);
        project.setUpdatedAt(now);

        Order order = new Order(ctx.uid("ORD"), client.getId(), proposal.getProviderId(), project.getTitle(),
                proposal.getAmount(), OrderStatus.PENDING);
        order.setServiceId("");
        order.setProjectId(project.getId());
        order.setProposalId(proposal.getId());
        order.setPackageName("Kesepakatan proyek");
        order.setRequirements(safe(project.getDescription()));
        order.setPaymentMethod("Transfer Bank");
        order.setDeadline(LocalDate.now().plusDays(Math.max(1, proposal.getDelivery())));
        order.setProgress(0);
        order.setCreatedAt(now);
        order.setUpdatedAt(now);
        order.getHistory().add(new OrderEvent(OrderStatus.PENDING.label(), client.getId(),
                "Pesanan dibuat dari proposal yang diterima.", now));
        ctx.orders.add(order);

        notifyUser(proposal.getProviderId(), "Proposal diterima",
                "Proposal Anda untuk proyek " + safe(project.getTitle())
                        + " diterima. Pesanan telah dibuat dan menunggu konfirmasi Anda.",
                "orders");
        return order;
    }

    public void updateProject(
            User client,
            Project project,
            String title,
            String category,
            String description,
            BigDecimal budget,
            LocalDate deadline,
            List<String> skills) {
        if (project == null) {
            throw new IllegalArgumentException("Proyek tidak ditemukan.");
        }
        if (client == null || !Objects.equals(client.getId(), project.getClientId())) {
            throw new IllegalArgumentException("Anda tidak berwenang mengubah proyek ini.");
        }
        if (project.getStatus() != ProjectStatus.OPEN) {
            throw new IllegalArgumentException("Proyek yang sudah ditutup tidak dapat diubah.");
        }
        String cleanTitle = validateTitle(title);
        String cleanCategory = validateCategory(category);
        String cleanDescription = validateDescription(description);
        validateBudget(budget);
        validateDeadline(deadline);

        project.setTitle(cleanTitle);
        project.setCategory(cleanCategory);
        project.setDescription(cleanDescription);
        project.setBudget(budget);
        project.setDeadline(deadline);
        project.setSkills(resolveSkills(skills, cleanCategory));
        project.setUpdatedAt(LocalDateTime.now());
    }

    private boolean matches(Project project, List<String> tokens) {
        StringBuilder haystack = new StringBuilder();
        haystack.append(safe(project.getTitle())).append(' ')
                .append(safe(project.getDescription())).append(' ')
                .append(safe(project.getCategory()));
        for (String skill : project.getSkills()) {
            if (skill != null) {
                haystack.append(' ').append(skill);
            }
        }
        haystack.append(' ').append(ctx.userName(project.getClientId()));
        String text = haystack.toString().toLowerCase(Locale.ROOT);
        for (String token : tokens) {
            if (!text.contains(token)) {
                return false;
            }
        }
        return true;
    }

    private static List<String> tokens(String query) {
        List<String> result = new ArrayList<>();
        if (query == null || query.isBlank()) {
            return result;
        }
        for (String token : query.trim().toLowerCase(Locale.ROOT).split("\\s+")) {
            if (!token.isEmpty()) {
                result.add(token);
            }
        }
        return result;
    }

    private static String validateTitle(String title) {
        String clean = title == null ? "" : title.trim();
        if (clean.length() < 8) {
            throw new IllegalArgumentException("Judul proyek minimal 8 karakter.");
        }
        return clean;
    }

    private static String validateCategory(String category) {
        String clean = category == null ? "" : category.trim();
        if (clean.isEmpty()) {
            throw new IllegalArgumentException("Kategori wajib dipilih.");
        }
        return clean;
    }

    private static String validateDescription(String description) {
        String clean = description == null ? "" : description.trim();
        if (clean.length() < 20) {
            throw new IllegalArgumentException("Deskripsi proyek minimal 20 karakter.");
        }
        return clean;
    }

    private static void validateBudget(BigDecimal budget) {
        if (budget == null || budget.compareTo(MIN_BUDGET) < 0) {
            throw new IllegalArgumentException("Anggaran minimal Rp50.000.");
        }
    }

    private static void validateDeadline(LocalDate deadline) {
        if (deadline == null) {
            throw new IllegalArgumentException("Tenggat proyek wajib diisi.");
        }
        if (deadline.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Tenggat tidak boleh sebelum hari ini.");
        }
    }

    private static List<String> resolveSkills(List<String> skills, String category) {
        List<String> clean = new ArrayList<>();
        if (skills != null) {
            for (String skill : skills) {
                if (skill != null && !skill.isBlank() && !clean.contains(skill.trim())) {
                    clean.add(skill.trim());
                }
            }
        }
        if (clean.isEmpty()) {
            clean.add(category);
        }
        return clean;
    }

    private void notifyUser(String userId, String title, String text, String link) {
        if (userId == null || userId.isBlank()) {
            return;
        }
        ctx.notificationService.create(userId, title, text, link);
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
