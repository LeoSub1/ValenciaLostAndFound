package com.example.valencialostandfound.models;

public class UserProfile {
    private String userId;
    private String fullName;
    private String email;
    private UserRole role;
    private boolean isVerified;
    private String idDocumentType; // e.g., "National ID", "Student ID", "Driver's License"
    private String idDocumentNumber;

    public UserProfile(String userId, String fullName, String email, UserRole role, boolean isVerified, String idDocumentType, String idDocumentNumber) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.isVerified = isVerified;
        this.idDocumentType = idDocumentType;
        this.idDocumentNumber = idDocumentNumber;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }

    public boolean isVerified() { return isVerified; }
    public void setVerified(boolean verified) { isVerified = verified; }

    public String getIdDocumentType() { return idDocumentType; }
    public void setIdDocumentType(String idDocumentType) { this.idDocumentType = idDocumentType; }

    public String getIdDocumentNumber() { return idDocumentNumber; }
    public void setIdDocumentNumber(String idDocumentNumber) { this.idDocumentNumber = idDocumentNumber; }
}