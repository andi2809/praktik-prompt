package com.kerjainaja.model;

public enum Role {
    CLIENT("Klien"),
    PROVIDER("Penyedia");

    private final String label;

    Role(String label) {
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
