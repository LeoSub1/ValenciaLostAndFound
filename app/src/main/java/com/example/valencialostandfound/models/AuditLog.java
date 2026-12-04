package com.example.valencialostandfound.models;

public class AuditLog {
    private String logId;
    private String timestamp;
    private String actorName;
    private String action; // e.g. "ITEM_APPROVED", "CLAIM_AUTHORIZED", "WAYBILL_GENERATED"
    private String details;

    public AuditLog(String logId, String timestamp, String actorName, String action, String details) {
        this.logId = logId;
        this.timestamp = timestamp;
        this.actorName = actorName;
        this.action = action;
        this.details = details;
    }

    public String getLogId() { return logId; }
    public String getTimestamp() { return timestamp; }
    public String getActorName() { return actorName; }
    public String getAction() { return action; }
    public String getDetails() { return details; }
}