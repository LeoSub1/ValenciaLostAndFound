package com.example.valencialostandfound.claims;

import android.os.Bundle;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.valencialostandfound.R;
import com.example.valencialostandfound.data.SystemRepository;
import com.example.valencialostandfound.models.ClaimRecord;
import com.example.valencialostandfound.models.ItemRecord;
import com.example.valencialostandfound.models.UserProfile;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class SubmitClaimActivity extends AppCompatActivity {

    private String itemId, itemTitle;
    private RadioButton rbPickup;
    private TextInputEditText etProof, etDeliveryAddress, etContactNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_submit_claim);

        itemId = getIntent().getStringExtra("ITEM_ID");
        itemTitle = getIntent().getStringExtra("ITEM_TITLE");

        if (itemId == null) {
            finish();
            return;
        }

        TextView tvClaimItemTitle = findViewById(R.id.tvClaimItemTitle);
        tvClaimItemTitle.setText("Claiming Item: " + (itemTitle != null ? itemTitle : itemId));

        rbPickup = findViewById(R.id.rbPickup);
        etProof = findViewById(R.id.etProof);
        etDeliveryAddress = findViewById(R.id.etDeliveryAddress);
        etContactNumber = findViewById(R.id.etContactNumber);

        findViewById(R.id.btnSubmitClaim).setOnClickListener(v -> submitClaim());
    }

    private void submitClaim() {
        String proof = etProof.getText() != null ? etProof.getText().toString().trim() : "";
        String address = etDeliveryAddress.getText() != null ? etDeliveryAddress.getText().toString().trim() : "";
        String contact = etContactNumber.getText() != null ? etContactNumber.getText().toString().trim() : "";

        if (proof.isEmpty()) {
            Toast.makeText(this, "Please describe your proof of ownership.", Toast.LENGTH_SHORT).show();
            return;
        }

        ClaimRecord.RetrievalMethod method = rbPickup.isChecked()
                ? ClaimRecord.RetrievalMethod.IN_PERSON_PICKUP
                : ClaimRecord.RetrievalMethod.COURIER_DELIVERY;

        if (method == ClaimRecord.RetrievalMethod.COURIER_DELIVERY && address.isEmpty()) {
            Toast.makeText(this, "Please enter your delivery address in Valencia Bukidnon.", Toast.LENGTH_SHORT).show();
            return;
        }

        UserProfile user = SystemRepository.getInstance().getCurrentUser();
        String dateStr = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        ClaimRecord claim = new ClaimRecord(
                "CLM-" + (500 + (int)(Math.random() * 499)),
                itemId,
                itemTitle != null ? itemTitle : "Item #" + itemId,
                user.getFullName(),
                user.getEmail(),
                proof,
                method,
                method == ClaimRecord.RetrievalMethod.IN_PERSON_PICKUP ? "In-Person Pickup (KLC Office • Valencia City Hall Plaza)" : address,
                contact.isEmpty() ? "0998-000-1122" : contact,
                ClaimRecord.ClaimStatus.SUBMITTED,
                "",
                dateStr
        );

        SystemRepository.getInstance().addClaim(claim);
        SystemRepository.getInstance().updateItemStatus(itemId, ItemRecord.Status.CLAIMED);

        Toast.makeText(this, "Claim Submitted Successfully! Sent to Moderator Pipeline.", Toast.LENGTH_LONG).show();
        finish();
    }
}