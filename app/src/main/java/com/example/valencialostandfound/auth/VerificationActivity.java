package com.example.valencialostandfound.auth;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.valencialostandfound.R;
import com.example.valencialostandfound.data.SystemRepository;
import com.example.valencialostandfound.models.UserProfile;
import com.google.android.material.textfield.TextInputEditText;

public class VerificationActivity extends AppCompatActivity {

    private TextView tvStatusBadge;
    private TextInputEditText etFullName, etIdType, etIdNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verification);

        tvStatusBadge = findViewById(R.id.tvStatusBadge);
        etFullName = findViewById(R.id.etFullName);
        etIdType = findViewById(R.id.etIdType);
        etIdNumber = findViewById(R.id.etIdNumber);

        UserProfile user = SystemRepository.getInstance().getCurrentUser();
        etFullName.setText(user.getFullName());
        etIdType.setText(user.getIdDocumentType());
        etIdNumber.setText(user.getIdDocumentNumber());

        updateUiStatus(user.isVerified());

        findViewById(R.id.btnSubmitVerification).setOnClickListener(v -> {
            String name = etFullName.getText() != null ? etFullName.getText().toString().trim() : "";
            String type = etIdType.getText() != null ? etIdType.getText().toString().trim() : "";
            String number = etIdNumber.getText() != null ? etIdNumber.getText().toString().trim() : "";

            if (name.isEmpty() || type.isEmpty() || number.isEmpty()) {
                Toast.makeText(this, "Please fill in all ID document fields", Toast.LENGTH_SHORT).show();
                return;
            }

            user.setFullName(name);
            user.setIdDocumentType(type);
            user.setIdDocumentNumber(number);
            user.setVerified(true);

            SystemRepository.getInstance().addAuditLog(
                    "IDENTITY_VERIFIED",
                    "User identity verified with " + type + " (" + number + ")"
            );

            updateUiStatus(true);
            Toast.makeText(this, "Identity Verification Approved!", Toast.LENGTH_SHORT).show();
            finish();
        });

        findViewById(R.id.btnToggleVerification).setOnClickListener(v -> {
            boolean current = user.isVerified();
            user.setVerified(!current);
            updateUiStatus(!current);
            Toast.makeText(this, "Verification set to: " + (!current ? "VERIFIED" : "UNVERIFIED"), Toast.LENGTH_SHORT).show();
        });
    }

    private void updateUiStatus(boolean isVerified) {
        if (isVerified) {
            tvStatusBadge.setText("VERIFIED");
            tvStatusBadge.setTextColor(getColor(R.color.emerald_accent));
        } else {
            tvStatusBadge.setText("UNVERIFIED");
            tvStatusBadge.setTextColor(getColor(R.color.status_rejected));
        }
    }
}