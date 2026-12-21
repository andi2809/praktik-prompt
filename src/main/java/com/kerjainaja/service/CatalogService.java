package com.kerjainaja.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import com.kerjainaja.model.Product;
import com.kerjainaja.model.Review;
import com.kerjainaja.model.SavedItem;
import com.kerjainaja.model.SavedType;
import com.kerjainaja.model.ServiceStatus;

public class CatalogService {
    private final AppContext ctx;

    public CatalogService(AppContext ctx) {
        this.ctx = ctx;
    }

    public List<Product> activeProducts() {
        List<Product> result = new ArrayList<>();
        for (Product product : ctx.products) {
            if (product != null && product.getStatus() == ServiceStatus.ACTIVE) {
                result.add(product);
            }
        }
        return result;
    }

    public List<Product> filterProducts(String query, String category, String sort) {
        List<Product> result = new ArrayList<>();
        String wantedCategory = category == null ? "" : category.trim();
        boolean filterCategory = !wantedCategory.isEmpty() && !"Semua kategori".equalsIgnoreCase(wantedCategory);
        List<String> tokens = tokens(query);

        for (Product product : activeProducts()) {
            if (filterCategory && !wantedCategory.equalsIgnoreCase(safe(product.getCategory()))) {
                continue;
            }
            if (!tokens.isEmpty() && !matches(product, tokens)) {
                continue;
            }
            result.add(product);
        }

        String mode = sort == null ? "" : sort.trim();
        Comparator<Product> comparator = null;
        if ("Populer".equalsIgnoreCase(mode)) {
            comparator = Comparator.comparingInt((Product p) -> reviewCount(p.getId())).reversed();
        } else if ("Harga terendah".equalsIgnoreCase(mode)) {
            comparator = Comparator.comparing(Product::getPrice, Comparator.nullsLast(Comparator.naturalOrder()));
        } else if ("Harga tertinggi".equalsIgnoreCase(mode)) {
            comparator = Comparator.comparing(Product::getPrice, Comparator.nullsLast(Comparator.reverseOrder()));
        } else if ("Rating tertinggi".equalsIgnoreCase(mode)) {
            comparator = Comparator.comparingDouble((Product p) -> averageRating(p.getId())).reversed();
        } else if ("Terbaru".equalsIgnoreCase(mode)) {
            comparator = Comparator.comparing(Product::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder()));
        }
        if (comparator != null) {
            result.sort(comparator);
        }
        return result;
    }

    public double averageRating(String serviceId) {
        if (serviceId == null || serviceId.isBlank()) {
            return 0.0;
        }
        int sum = 0;
        int count = 0;
        for (Review review : ctx.reviews) {
            if (review != null && serviceId.equals(review.getServiceId())) {
                sum += review.getRating();
                count++;
            }
        }
        return count == 0 ? 0.0 : (double) sum / count;
    }

    public int reviewCount(String serviceId) {
        if (serviceId == null || serviceId.isBlank()) {
            return 0;
        }
        int count = 0;
        for (Review review : ctx.reviews) {
            if (review != null && serviceId.equals(review.getServiceId())) {
                count++;
            }
        }
        return count;
    }

    public double providerAverageRating(String providerId) {
        if (providerId == null || providerId.isBlank()) {
            return 0.0;
        }
        int sum = 0;
        int count = 0;
        for (Review review : ctx.reviews) {
            if (review != null && providerId.equals(review.getProviderId())) {
                sum += review.getRating();
                count++;
            }
        }
        return count == 0 ? 0.0 : (double) sum / count;
    }

    public List<Review> reviewsForService(String serviceId) {
        List<Review> result = new ArrayList<>();
        if (serviceId == null || serviceId.isBlank()) {
            return result;
        }
        for (Review review : ctx.reviews) {
            if (review != null && serviceId.equals(review.getServiceId())) {
                result.add(review);
            }
        }
        result.sort(Comparator.comparing(Review::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())));
        return result;
    }

    public List<Product> relatedProducts(Product product) {
        List<Product> result = new ArrayList<>();
        if (product == null || product.getCategory() == null) {
            return result;
        }
        for (Product candidate : activeProducts()) {
            if (result.size() >= 4) {
                break;
            }
            if (Objects.equals(candidate.getId(), product.getId())) {
                continue;
            }
            if (product.getCategory().equalsIgnoreCase(safe(candidate.getCategory()))) {
                result.add(candidate);
            }
        }
        return result;
    }

    public List<Product> productsByProvider(String providerId) {
        List<Product> result = new ArrayList<>();
        if (providerId == null || providerId.isBlank()) {
            return result;
        }
        for (Product product : ctx.products) {
            if (product != null && providerId.equals(product.getProviderId())) {
                result.add(product);
            }
        }
        result.sort(Comparator.comparing(Product::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())));
        return result;
    }

    public boolean isSaved(String userId, SavedType type, String itemId) {
        return findSaved(userId, type, itemId) != null;
    }

    public void toggleSaved(String userId, SavedType type, String itemId) {
        if (userId == null || userId.isBlank() || type == null || itemId == null || itemId.isBlank()) {
            throw new IllegalArgumentException("Data simpan tidak valid.");
        }
        SavedItem existing = findSaved(userId, type, itemId);
        if (existing != null) {
            ctx.savedItems.remove(existing);
            return;
        }
        SavedItem item = new SavedItem(ctx.uid("SAV"), userId, type, itemId);
        ctx.savedItems.add(item);
    }

    public List<SavedItem> savedFor(String userId, SavedType type) {
        List<SavedItem> result = new ArrayList<>();
        if (userId == null || userId.isBlank()) {
            return result;
        }
        for (SavedItem item : ctx.savedItems) {
            if (item == null || !userId.equals(item.getUserId())) {
                continue;
            }
            if (type != null && item.getType() != type) {
                continue;
            }
            result.add(item);
        }
        result.sort(Comparator.comparing(SavedItem::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())));
        return result;
    }

    public List<String> categories() {
        return AppContext.CATEGORIES;
    }

    private SavedItem findSaved(String userId, SavedType type, String itemId) {
        if (userId == null || type == null || itemId == null) {
            return null;
        }
        for (SavedItem item : ctx.savedItems) {
            if (item != null
                    && userId.equals(item.getUserId())
                    && item.getType() == type
                    && itemId.equals(item.getItemId())) {
                return item;
            }
        }
        return null;
    }

    private boolean matches(Product product, List<String> tokens) {
        StringBuilder haystack = new StringBuilder();
        haystack.append(safe(product.getTitle())).append(' ')
                .append(safe(product.getDescription())).append(' ')
                .append(safe(product.getShortDescription())).append(' ')
                .append(safe(product.getCategory()));
        for (String tag : product.getTags()) {
            if (tag != null) {
                haystack.append(' ').append(tag);
            }
        }
        haystack.append(' ').append(ctx.userName(product.getProviderId()));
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

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
