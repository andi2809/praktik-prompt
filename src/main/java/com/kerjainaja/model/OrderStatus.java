package com.kerjainaja.model;

public enum OrderStatus {
    PENDING("Menunggu Konfirmasi"),
    ACCEPTED("Diterima"),
    IN_PROGRESS("Dalam Pengerjaan"),
    IN_REVIEW("Menunggu Review"),
    REVISION("Revisi Diminta"),
    COMPLETED("Selesai"),
    REJECTED("Ditolak"),
    CANCELLED("Dibatalkan");

    private final String label;

    OrderStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static OrderStatus fromLabel(String label) {
        if (label == null) {
            return null;
        }
        String value = label.trim();
        for (OrderStatus status : values()) {
            if (status.label.equalsIgnoreCase(value) || status.name().equalsIgnoreCase(value)) {
                return status;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return label;
    }
}
