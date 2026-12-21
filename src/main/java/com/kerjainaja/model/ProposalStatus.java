package com.kerjainaja.model;

public enum ProposalStatus {
    PENDING("Menunggu"),
    ACCEPTED("Diterima"),
    REJECTED("Ditolak");

    private final String label;

    ProposalStatus(String label) {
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
