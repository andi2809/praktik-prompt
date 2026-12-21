package com.kerjainaja.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.kerjainaja.model.PackageOption;
import com.kerjainaja.model.Product;
import com.kerjainaja.model.Role;
import com.kerjainaja.model.ServiceStatus;
import com.kerjainaja.model.User;

public class ProductService {
    private static final BigDecimal MIN_PRICE = new BigDecimal("50000");

    private final AppContext ctx;

    public ProductService(AppContext ctx) {
        this.ctx = ctx;
    }

    static List<PackageOption> buildPackages(BigDecimal price, int delivery) {
        BigDecimal base = price == null ? BigDecimal.ZERO : price;
        BigDecimal standar = roundUpToTenThousand(base.multiply(new BigDecimal("1.5")));
        BigDecimal premium = roundUpToTenThousand(base.multiply(new BigDecimal("2.2")));
        return List.of(
                new PackageOption("Dasar", base, delivery, 1,
                        List.of("Diskusi kebutuhan", "Satu hasil akhir", "Satu revisi")),
                new PackageOption("Standar", standar, delivery + 2, 2,
                        List.of("Diskusi dan konsep", "Hasil akhir dan berkas sumber", "Dua revisi")),
                new PackageOption("Premium", premium, delivery + 4, 3,
                        List.of("Konsultasi mendalam", "Berkas sumber lengkap", "Tiga revisi")));
    }

    private static BigDecimal roundUpToTenThousand(BigDecimal value) {
        return value.divide(BigDecimal.valueOf(10000), 0, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(10000));
    }

    public Product createProduct(
            User provider,
            String title,
            String category,
            String shortDescription,
            String description,
            BigDecimal price,
            int deliveryDays,
            String image,
            List<String> tags) {
        if (provider == null || provider.getRole() != Role.PROVIDER) {
            throw new IllegalArgumentException("Hanya penyedia yang dapat membuat jasa.");
        }
        String cleanTitle = validateTitle(title);
        String cleanCategory = validateCategory(category);
        validatePrice(price);
        validateDelivery(deliveryDays);

        Product product = new Product(
                ctx.uid("SRV"),
                provider.getId(),
                cleanTitle,
                cleanCategory,
                price,
                deliveryDays,
                resolveImage(image, cleanCategory));
        applyDetails(product, cleanTitle, cleanCategory, shortDescription, description, price, deliveryDays, image, tags);
        product.setPackages(buildPackages(price, deliveryDays));
        product.setWorkType("Remote");
        product.setExperienceLevel("Menengah");
        product.setStatus(ServiceStatus.ACTIVE);
        LocalDateTime now = LocalDateTime.now();
        product.setCreatedAt(now);
        product.setUpdatedAt(now);
        ctx.products.add(product);
        return product;
    }

    public void updateProduct(
            Product product,
            String title,
            String category,
            String shortDescription,
            String description,
            BigDecimal price,
            int deliveryDays,
            String image,
            List<String> tags) {
        if (product == null) {
            throw new IllegalArgumentException("Jasa tidak ditemukan.");
        }
        String cleanTitle = validateTitle(title);
        String cleanCategory = validateCategory(category);
        validatePrice(price);
        validateDelivery(deliveryDays);

        applyDetails(product, cleanTitle, cleanCategory, shortDescription, description, price, deliveryDays, image, tags);
        if (product.getPackages().isEmpty()) {
            product.getPackages().add(new PackageOption(
                    "Dasar", price, deliveryDays, 1,
                    List.of("Diskusi kebutuhan", "Satu hasil akhir", "Satu revisi")));
        } else {
            PackageOption first = product.getPackages().get(0);
            first.setPrice(price);
            first.setDelivery(deliveryDays);
        }
        product.setUpdatedAt(LocalDateTime.now());
    }

    public void setStatus(User provider, Product product, ServiceStatus next) {
        if (provider == null || provider.getRole() != Role.PROVIDER) {
            throw new IllegalArgumentException("Hanya penyedia yang dapat mengubah status jasa.");
        }
        if (product == null) {
            throw new IllegalArgumentException("Jasa tidak ditemukan.");
        }
        if (!provider.getId().equals(product.getProviderId())) {
            throw new IllegalArgumentException("Anda tidak berwenang mengubah jasa ini.");
        }
        if (next == null) {
            throw new IllegalArgumentException("Status tujuan tidak valid.");
        }
        ServiceStatus current = product.getStatus();
        if (current == null) {
            throw new IllegalStateException("Status jasa tidak diketahui.");
        }
        if (current == next) {
            throw new IllegalStateException("Status jasa sudah " + current.label() + ".");
        }
        boolean allowed = switch (current) {
            case ACTIVE -> next == ServiceStatus.PAUSED || next == ServiceStatus.ARCHIVED;
            case PAUSED -> next == ServiceStatus.ACTIVE || next == ServiceStatus.ARCHIVED;
            case ARCHIVED -> false;
        };
        if (!allowed) {
            throw new IllegalStateException("Status jasa tidak dapat diubah dari " + current.label()
                    + " ke " + next.label() + ".");
        }
        product.setStatus(next);
        product.setUpdatedAt(LocalDateTime.now());
    }

    private void applyDetails(
            Product product,
            String title,
            String category,
            String shortDescription,
            String description,
            BigDecimal price,
            int deliveryDays,
            String image,
            List<String> tags) {
        String cleanShort = shortDescription == null || shortDescription.isBlank()
                ? title
                : shortDescription.trim();
        String cleanDescription = description == null || description.isBlank()
                ? "Layanan " + title + " untuk kebutuhan personal maupun UMKM. Proses dimulai dari diskusi "
                        + "kebutuhan, pengerjaan sesuai brief, hingga penyerahan hasil akhir yang siap digunakan."
                : description.trim();
        product.setTitle(title);
        product.setCategory(category);
        product.setShortDescription(cleanShort);
        product.setDescription(cleanDescription);
        product.setPrice(price);
        product.setDelivery(deliveryDays);
        product.setImage(resolveImage(image, category));
        product.setTags(resolveTags(tags, category));
    }

    private static String validateTitle(String title) {
        String clean = title == null ? "" : title.trim();
        if (clean.length() < 8) {
            throw new IllegalArgumentException("Judul jasa minimal 8 karakter.");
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

    private static void validatePrice(BigDecimal price) {
        if (price == null || price.compareTo(MIN_PRICE) < 0) {
            throw new IllegalArgumentException("Harga minimal Rp50.000.");
        }
    }

    private static void validateDelivery(int deliveryDays) {
        if (deliveryDays < 1 || deliveryDays > 365) {
            throw new IllegalArgumentException("Waktu pengerjaan harus antara 1 dan 365 hari.");
        }
    }

    private static String resolveImage(String image, String category) {
        if (image != null && !image.isBlank()) {
            return image.trim();
        }
        int index = AppContext.CATEGORIES.indexOf(category) + 1;
        if (index <= 0) {
            index = 1;
        }
        return "images/category-" + index + ".png";
    }

    private static List<String> resolveTags(List<String> tags, String category) {
        List<String> clean = new ArrayList<>();
        if (tags != null) {
            for (String tag : tags) {
                if (tag != null && !tag.isBlank() && !clean.contains(tag.trim())) {
                    clean.add(tag.trim());
                }
            }
        }
        if (clean.isEmpty()) {
            clean.add(category);
        }
        return clean;
    }
}
