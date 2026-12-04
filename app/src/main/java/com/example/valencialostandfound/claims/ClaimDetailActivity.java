package com.example.valencialostandfound.claims;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.valencialostandfound.R;
import com.example.valencialostandfound.data.SystemRepository;
import com.example.valencialostandfound.models.ClaimRecord;
import com.google.android.material.card.MaterialCardView;

public class ClaimDetailActivity extends AppCompatActivity {

    private String claimId;
    private ClaimRecord claim;

    private TextView tvClaimDetailId, tvClaimDetailStatus, tvClaimDetailItem, tvClaimDetailClaimant, tvClaimDetailProof, tvClaimDetailDelivery, tvDetailWaybillNumber;
    private MaterialCardView cardWaybill;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_claim_detail);

        claimId = getIntent().getStringExtra("CLAIM_ID");
        if (claimId == null) {
            finish();
            return;
        }

        for (ClaimRecord c : SystemRepository.getInstance().getClaims()) {
            if (c.getClaimId().equals(claimId)) {
                claim = c;
                break;
            }
        }

        if (claim == null) {
            finish();
            return;
        }

        tvClaimDetailId = findViewById(R.id.tvClaimDetailId);
        tvClaimDetailStatus = findViewById(R.id.tvClaimDetailStatus);
        tvClaimDetailItem = findViewById(R.id.tvClaimDetailItem);
        tvClaimDetailClaimant = findViewById(R.id.tvClaimDetailClaimant);
        tvClaimDetailProof = findViewById(R.id.tvClaimDetailProof);
        tvClaimDetailDelivery = findViewById(R.id.tvClaimDetailDelivery);
        tvDetailWaybillNumber = findViewById(R.id.tvDetailWaybillNumber);
        cardWaybill = findViewById(R.id.cardWaybill);

        bindClaimData();

        findViewById(R.id.btnModApproveDetail).setOnClickListener(v -> {
            SystemRepository.getInstance().updateClaimStatus(claim.getClaimId(), ClaimRecord.ClaimStatus.MODERATOR_APPROVED, null);
            Toast.makeText(this, "Stage 1: Moderator Approved Claim!", Toast.LENGTH_SHORT).show();
            bindClaimData();
        });

        findViewById(R.id.btnAdminApproveDetail).setOnClickListener(v -> {
            SystemRepository.getInstance().updateClaimStatus(claim.getClaimId(), ClaimRecord.ClaimStatus.ADMIN_APPROVED, null);
            Toast.makeText(this, "Stage 2: Admin Authorized Claim!", Toast.LENGTH_SHORT).show();
            bindClaimData();
        });

        findViewById(R.id.btnDispatchWaybillDetail).setOnClickListener(v -> {
            String waybill = "KLC-VAL-2026-" + (1000 + (int)(Math.random() * 8999));
            SystemRepository.getInstance().updateClaimStatus(claim.getClaimId(), ClaimRecord.ClaimStatus.DISPATCHED, waybill);
            Toast.makeText(this, "Waybill Generated & Dispatched: " + waybill, Toast.LENGTH_LONG).show();
            bindClaimData();
        });
    }

    private void bindClaimData() {
        tvClaimDetailId.setText(claim.getClaimId());
        tvClaimDetailStatus.setText(claim.getStatus().name());
        tvClaimDetailItem.setText("Item: " + claim.getItemTitle());
        tvClaimDetailClaimant.setText("Claimant: " + claim.getClaimantName() + " (" + claim.getClaimantEmail() + ")");
        tvClaimDetailProof.setText("Proof of Ownership: " + claim.getProofDescription());
        tvClaimDetailDelivery.setText("Retrieval Preference: " + claim.getRetrievalMethod().name() + " → " + claim.getDeliveryAddress());

        if (claim.getWaybillNumber() != null && !claim.getWaybillNumber().isEmpty()) {
            cardWaybill.setVisibility(View.VISIBLE);
            tvDetailWaybillNumber.setText(claim.getWaybillNumber());
        } else {
            cardWaybill.setVisibility(View.GONE);
        }
    }
}