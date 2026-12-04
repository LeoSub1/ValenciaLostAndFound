package com.example.valencialostandfound.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.valencialostandfound.DashboardActivity;
import com.example.valencialostandfound.R;
import com.example.valencialostandfound.data.SystemRepository;
import com.example.valencialostandfound.models.UserProfile;
import com.example.valencialostandfound.models.UserRole;

public class LoginActivity extends AppCompatActivity {

    private RadioGroup rgRoleSelector;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        rgRoleSelector = findViewById(R.id.rgRoleSelector);

        findViewById(R.id.btnGoogleSignIn).setOnClickListener(v -> handleSignIn("Google OAuth"));
        findViewById(R.id.btnGuestSignIn).setOnClickListener(v -> handleSignIn("Guest User"));
        findViewById(R.id.btnVerifyIdentity).setOnClickListener(v -> {
            startActivity(new Intent(this, VerificationActivity.class));
        });
    }

    private void handleSignIn(String provider) {
        UserRole selectedRole = UserRole.USER;
        int checkedId = rgRoleSelector.getCheckedRadioButtonId();
        if (checkedId == R.id.rbModerator) {
            selectedRole = UserRole.MODERATOR;
        } else if (checkedId == R.id.rbAdmin) {
            selectedRole = UserRole.ADMIN;
        }

        UserProfile user = SystemRepository.getInstance().getCurrentUser();
        user.setRole(selectedRole);

        SystemRepository.getInstance().addAuditLog(
                "USER_LOGIN",
                "User signed in via " + provider + " as " + selectedRole.getDisplayName()
        );

        Toast.makeText(this, "Signed in as " + selectedRole.getDisplayName(), Toast.LENGTH_SHORT).show();
        startActivity(new Intent(this, DashboardActivity.class));
        finish();
    }
}