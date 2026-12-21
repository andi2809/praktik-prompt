package com.kerjainaja.model;

public enum ProjectStatus {
    OPEN("Terbuka"),
    CLOSED("Ditutup");

    private final String label;

    ProjectStatus(String label) {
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
