package com.kerjainaja.model;

public enum ServiceStatus {
    ACTIVE("Aktif"),
    PAUSED("Dijeda"),
    ARCHIVED("Diarsipkan");

    private final String label;

    ServiceStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
