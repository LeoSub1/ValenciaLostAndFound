package com.example.valencialostandfound.models;

public class ItemRecord {
    public enum Type { LOST, FOUND }
    public enum Status { PENDING, ACTIVE, MATCHED, CLAIMED, REJECTED }
    public enum Priority { NORMAL, URGENT }

    private String itemId;
    private String title;
    private String description;
    private Type type; // LOST or FOUND
    private String category; // Electronics, Wallet/ID, Keys, Bags, Documents, Jewelry, Watch, Other
    private String color;
    private String locationBarangay; // Valencia City Barangay (e.g., Poblacion, Musuan, Bagontaas, Mailag, Lumbo)
    private String specificLocation; // e.g., Valencia City Hall Plaza, Central Market
    private String dateReported; // e.g., "2026-11-28"
    private Status status;
    private Priority priority;
    private int iconDrawableRes;
    private String reporterName;
    private String reporterContact;

    public ItemRecord(String itemId, String title, String description, Type type, String category,
                      String color, String locationBarangay, String specificLocation,
                      String dateReported, Status status, Priority priority,
                      int iconDrawableRes, String reporterName, String reporterContact) {
        this.itemId = itemId;
        this.title = title;
        this.description = description;
        this.type = type;
        this.category = category;
        this.color = color;
        this.locationBarangay = locationBarangay;
        this.specificLocation = specificLocation;
        this.dateReported = dateReported;
        this.status = status;
        this.priority = priority;
        this.iconDrawableRes = iconDrawableRes;
        this.reporterName = reporterName;
        this.reporterContact = reporterContact;
    }

    public String getItemId() { return itemId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Type getType() { return type; }
    public void setType(Type type) { this.type = type; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public String getLocationBarangay() { return locationBarangay; }
    public void setLocationBarangay(String locationBarangay) { this.locationBarangay = locationBarangay; }
    public String getSpecificLocation() { return specificLocation; }
    public void setSpecificLocation(String specificLocation) { this.specificLocation = specificLocation; }
    public String getDateReported() { return dateReported; }
    public void setDateReported(String dateReported) { this.dateReported = dateReported; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }
    public int getIconDrawableRes() { return iconDrawableRes; }
    public void setIconDrawableRes(int iconDrawableRes) { this.iconDrawableRes = iconDrawableRes; }
    public String getReporterName() { return reporterName; }
    public void setReporterName(String reporterName) { this.reporterName = reporterName; }
    public String getReporterContact() { return reporterContact; }
    public void setReporterContact(String reporterContact) { this.reporterContact = reporterContact; }
}