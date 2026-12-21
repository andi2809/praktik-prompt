package com.kerjainaja.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class Formatters {
    private static final Locale ID = Locale.forLanguageTag("id-ID");
    private static final String[] MONTHS = {
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    };

    private Formatters() {
    }

    public static String currency(Number amount) {
        BigDecimal value = amount == null ? BigDecimal.ZERO : new BigDecimal(amount.toString());
        NumberFormat format = NumberFormat.getCurrencyInstance(ID);
        format.setMaximumFractionDigits(0);
        format.setMinimumFractionDigits(0);
        format.setRoundingMode(RoundingMode.HALF_UP);
        return format.format(value).replace("\u00a0", "").replace(" ", "");
    }

    public static String currency(BigDecimal amount) {
        return currency((Number) (amount == null ? BigDecimal.ZERO : amount));
    }

    public static String date(LocalDate date) {
        if (date == null) {
            return "—";
        }
        return date.getDayOfMonth() + " " + MONTHS[date.getMonthValue() - 1] + " " + date.getYear();
    }

    public static String dateTime(LocalDateTime value) {
        if (value == null) {
            return "—";
        }
        return date(value.toLocalDate()) + " " + value.format(DateTimeFormatter.ofPattern("HH:mm"));
    }

    public static String initials(String name) {
        if (name == null || name.isBlank()) {
            return "?";
        }
        String[] parts = name.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (!part.isEmpty() && sb.length() < 2) {
                sb.append(Character.toUpperCase(part.charAt(0)));
            }
        }
        return sb.toString();
    }

    public static String truncate(String text, int max) {
        if (text == null) {
            return "";
        }
        String clean = text.strip();
        return clean.length() <= max ? clean : clean.substring(0, max - 1).stripTrailing() + "…";
    }
}
