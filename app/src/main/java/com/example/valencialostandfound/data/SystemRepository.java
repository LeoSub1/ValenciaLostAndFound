package com.example.valencialostandfound.data;

import com.example.valencialostandfound.R;
import com.example.valencialostandfound.models.AuditLog;
import com.example.valencialostandfound.models.ClaimRecord;
import com.example.valencialostandfound.models.ItemRecord;
import com.example.valencialostandfound.models.MatchResult;
import com.example.valencialostandfound.models.UserProfile;
import com.example.valencialostandfound.models.UserRole;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class SystemRepository {

    private static SystemRepository instance;

    private UserProfile currentUser;
    private final List<ItemRecord> items = new ArrayList<>();
    private final List<ClaimRecord> claims = new ArrayList<>();
    private final List<AuditLog> auditLogs = new ArrayList<>();
    private final List<MatchResult> autoMatches = new ArrayList<>();

    public static synchronized SystemRepository getInstance() {
        if (instance == null) {
            instance = new SystemRepository();
        }
        return instance;
    }

    private SystemRepository() {
        // Initialize default user (Verified)
        currentUser = new UserProfile(
                "USR-8842",
                "Juan Dela Cruz",
                "juan.delacruz@valenciacity.gov.ph",
                UserRole.USER,
                true,
                "Philippine National ID (PhSys)",
                "7482-9012-3456"
        );

        seedInitialData();
        computeAutomatedMatches();
    }

    private void seedInitialData() {
        // Seed Items in Valencia City, Bukidnon
        items.add(new ItemRecord(
                "ITEM-101",
                "Black Leather Wallet with IDs",
                "Contains PhilHealth card, Valencia City library pass, and cash. Found near Central Market main gate.",
                ItemRecord.Type.FOUND,
                "Wallet/ID",
                "Black",
                "Poblacion",
                "Valencia City Central Market",
                "2026-11-28",
                ItemRecord.Status.ACTIVE,
                ItemRecord.Priority.NORMAL,
                R.drawable.ic_item_wallet,
                "Maria Santos",
                "0917-123-4567"
        ));

        items.add(new ItemRecord(
                "ITEM-102",
                "iPhone 15 Pro Max (Blue Titanium)",
                "Lost phone near CMU Musuan main gate. Has a clear silicone case with a student ID inside.",
                ItemRecord.Type.LOST,
                "Electronics",
                "Blue",
                "Musuan",
                "Central Mindanao University Main Gate",
                "2026-11-29",
                ItemRecord.Status.ACTIVE,
                ItemRecord.Priority.URGENT,
                R.drawable.ic_item_phone,
                "Juan Dela Cruz",
                "0998-765-4321"
        ));

        items.add(new ItemRecord(
                "ITEM-103",
                "Toyota Car Key Fob with KLC Keychain",
                "Found key on a bench in front of Valencia City Hall plaza.",
                ItemRecord.Type.FOUND,
                "Keys",
                "Silver/Black",
                "Poblacion",
                "Valencia City Hall Plaza",
                "2026-11-29",
                ItemRecord.Status.ACTIVE,
                ItemRecord.Priority.NORMAL,
                R.drawable.ic_item_keys,
                "Rodrigo Garcia",
                "0920-555-8899"
        ));

        items.add(new ItemRecord(
                "ITEM-104",
                "Brown Leather Wallet (PhSys ID inside)",
                "Lost my brown wallet while taking a tricycle near Poblacion.",
                ItemRecord.Type.LOST,
                "Wallet/ID",
                "Black",
                "Poblacion",
                "Sayre Highway Poblacion Tricycle Terminal",
                "2026-11-28",
                ItemRecord.Status.ACTIVE,
                ItemRecord.Priority.URGENT,
                R.drawable.ic_item_wallet,
                "Carlos Mendoza",
                "0915-888-9900"
        ));

        items.add(new ItemRecord(
                "ITEM-105",
                "Red JanSport Backpack",
                "Found backpack left at Bagontaas Multi-Purpose Gymnasium.",
                ItemRecord.Type.FOUND,
                "Bags",
                "Red",
                "Bagontaas",
                "Bagontaas Gymnasium",
                "2026-11-27",
                ItemRecord.Status.ACTIVE,
                ItemRecord.Priority.NORMAL,
                R.drawable.ic_item_bag,
                "Ana Flores",
                "0933-444-1122"
        ));

        items.add(new ItemRecord(
                "ITEM-106",
                "Original Land Title Document Envelope",
                "Urgent! Brown envelope with notarized deeds lost around Mailag.",
                ItemRecord.Type.LOST,
                "Documents",
                "Brown",
                "Mailag",
                "Mailag Barangay Hall",
                "2026-11-30",
                ItemRecord.Status.PENDING, // Pending moderation queue
                ItemRecord.Priority.URGENT,
                R.drawable.ic_item_document,
                "Pedro Penduko",
                "0917-999-0000"
        ));

        // Seed Claims
        claims.add(new ClaimRecord(
                "CLM-501",
                "ITEM-101",
                "Black Leather Wallet with IDs",
                "Juan Dela Cruz",
                "juan.delacruz@valenciacity.gov.ph",
                "My PhilHealth ID has card number 12-3456789-0. Contains 350 PHP cash inside.",
                ClaimRecord.RetrievalMethod.COURIER_DELIVERY,
                "Purok 3, Barangay Musuan, Valencia City, Bukidnon",
                "0998-765-4321",
                ClaimRecord.ClaimStatus.MODERATOR_APPROVED,
                "KLC-VAL-2026-8812",
                "2026-11-29"
        ));

        // Seed Audit Logs
        addAuditLog("SYSTEM_INIT", "System initialized with Valencia City Bukidnon KLC dataset.");
        addAuditLog("ITEM_SUBMITTED", "Pedro Penduko reported pending lost document (ITEM-106).");
        addAuditLog("CLAIM_MODERATOR_APPROVED", "Moderator approved ownership claim CLM-501 for ITEM-101.");
    }

    public void computeAutomatedMatches() {
        autoMatches.clear();
        int matchCounter = 1;
        for (ItemRecord lost : items) {
            if (lost.getType() != ItemRecord.Type.LOST) continue;
            for (ItemRecord found : items) {
                if (found.getType() != ItemRecord.Type.FOUND) continue;

                int confidence = 0;
                List<String> reasons = new ArrayList<>();

                if (lost.getCategory().equalsIgnoreCase(found.getCategory())) {
                    confidence += 40;
                    reasons.add("Category Match: " + lost.getCategory());
                }
                if (lost.getLocationBarangay().equalsIgnoreCase(found.getLocationBarangay())) {
                    confidence += 30;
                    reasons.add("Location Match: " + lost.getLocationBarangay());
                }
                if (lost.getColor().equalsIgnoreCase(found.getColor())) {
                    confidence += 22;
                    reasons.add("Color Match: " + lost.getColor());
                }

                if (confidence >= 50) {
                    autoMatches.add(new MatchResult(
                            "MATCH-" + (matchCounter++),
                            lost,
                            found,
                            confidence,
                            String.join(" | ", reasons),
                            confidence >= 80
                    ));
                }
            }
        }
    }

    public UserProfile getCurrentUser() { return currentUser; }
    public void setCurrentUser(UserProfile user) { this.currentUser = user; }

    public List<ItemRecord> getItems() { return new ArrayList<>(items); }
    public List<ClaimRecord> getClaims() { return new ArrayList<>(claims); }
    public List<AuditLog> getAuditLogs() { return new ArrayList<>(auditLogs); }
    public List<MatchResult> getAutoMatches() { return new ArrayList<>(autoMatches); }

    public void addItem(ItemRecord item) {
        items.add(0, item);
        computeAutomatedMatches();
        addAuditLog("ITEM_SUBMITTED", "New item reported: " + item.getTitle() + " (" + item.getType() + ")");
    }

    public void updateItemStatus(String itemId, ItemRecord.Status newStatus) {
        for (ItemRecord item : items) {
            if (item.getItemId().equals(itemId)) {
                item.setStatus(newStatus);
                addAuditLog("ITEM_STATUS_CHANGE", "Item " + itemId + " status updated to " + newStatus);
                break;
            }
        }
        computeAutomatedMatches();
    }

    public void addClaim(ClaimRecord claim) {
        claims.add(0, claim);
        addAuditLog("CLAIM_SUBMITTED", "User " + claim.getClaimantName() + " submitted claim " + claim.getClaimId() + " for " + claim.getItemTitle());
    }

    public void updateClaimStatus(String claimId, ClaimRecord.ClaimStatus newStatus, String waybillNumber) {
        for (ClaimRecord claim : claims) {
            if (claim.getClaimId().equals(claimId)) {
                claim.setStatus(newStatus);
                if (waybillNumber != null && !waybillNumber.isEmpty()) {
                    claim.setWaybillNumber(waybillNumber);
                }
                addAuditLog("CLAIM_STATUS_CHANGE", "Claim " + claimId + " updated to " + newStatus + (waybillNumber != null ? " [Waybill: " + waybillNumber + "]" : ""));
                break;
            }
        }
    }

    public void addAuditLog(String action, String details) {
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        String actor = currentUser != null ? currentUser.getFullName() + " (" + currentUser.getRole().name() + ")" : "System";
        auditLogs.add(0, new AuditLog(UUID.randomUUID().toString(), timestamp, actor, action, details));
    }
}