package com.kerjainaja.model;

public class MessageAttachment {
    private String name = "";
    private long sizeKb;
    private String type = "";

    public MessageAttachment() {
    }

    public MessageAttachment(String name, long sizeKb, String type) {
        this.name = name == null ? "" : name;
        this.sizeKb = sizeKb;
        this.type = type == null ? "" : type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name == null ? "" : name;
    }

    public long getSizeKb() {
        return sizeKb;
    }

    public void setSizeKb(long sizeKb) {
        this.sizeKb = sizeKb;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type == null ? "" : type;
    }
}
