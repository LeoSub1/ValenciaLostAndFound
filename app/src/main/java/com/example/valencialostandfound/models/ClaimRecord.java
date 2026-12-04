package com.example.valencialostandfound.models;

public class ClaimRecord {
    public enum RetrievalMethod { IN_PERSON_PICKUP, COURIER_DELIVERY }
    public enum ClaimStatus { SUBMITTED, MODERATOR_APPROVED, ADMIN_APPROVED, DISPATCHED, DELIVERED, REJECTED }

    private String claimId;
    private String itemId;
    private String itemTitle;
    private String claimantName;
    private String claimantEmail;
    private String proofDescription;
    private RetrievalMethod retrievalMethod;
    private String deliveryAddress; // e.g. "Purok 4, Musuan, Valencia City, Bukidnon"
    private String contactNumber;
    private ClaimStatus status;
    private String waybillNumber; // e.g. "KLC-VAL-2026-9842"
    private String dateSubmitted;

    public ClaimRecord(String claimId, String itemId, String itemTitle, String claimantName,
                       String claimantEmail, String proofDescription, RetrievalMethod retrievalMethod,
                       String deliveryAddress, String contactNumber, ClaimStatus status,
                       String waybillNumber, String dateSubmitted) {
        this.claimId = claimId;
        this.itemId = itemId;
        this.itemTitle = itemTitle;
        this.claimantName = claimantName;
        this.claimantEmail = claimantEmail;
        this.proofDescription = proofDescription;
        this.retrievalMethod = retrievalMethod;
        this.deliveryAddress = deliveryAddress;
        this.contactNumber = contactNumber;
        this.status = status;
        this.waybillNumber = waybillNumber;
        this.dateSubmitted = dateSubmitted;
    }

    public String getClaimId() { return claimId; }
    public String getItemId() { return itemId; }
    public String getItemTitle() { return itemTitle; }
    public String getClaimantName() { return claimantName; }
    public String getClaimantEmail() { return claimantEmail; }
    public String getProofDescription() { return proofDescription; }
    public RetrievalMethod getRetrievalMethod() { return retrievalMethod; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public String getContactNumber() { return contactNumber; }
    public ClaimStatus getStatus() { return status; }
    public void setStatus(ClaimStatus status) { this.status = status; }
    public String getWaybillNumber() { return waybillNumber; }
    public void setWaybillNumber(String waybillNumber) { this.waybillNumber = waybillNumber; }
    public String getDateSubmitted() { return dateSubmitted; }
}