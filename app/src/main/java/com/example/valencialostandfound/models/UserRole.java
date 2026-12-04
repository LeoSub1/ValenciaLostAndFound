package com.example.valencialostandfound.models;

public enum UserRole {
    USER("Standard User"),
    MODERATOR("Moderator"),
    ADMIN("Administrator");

    private final String displayName;

    UserRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}