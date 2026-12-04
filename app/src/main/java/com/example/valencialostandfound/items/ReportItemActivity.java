package com.example.valencialostandfound.items;

import android.os.Bundle;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.valencialostandfound.R;
import com.example.valencialostandfound.data.SystemRepository;
import com.example.valencialostandfound.models.ItemRecord;
import com.example.valencialostandfound.models.UserProfile;
import com.example.valencialostandfound.models.UserRole;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class ReportItemActivity extends AppCompatActivity {

    private RadioButton rbReportLost;
    private TextInputEditText etTitle, etCategory, etColor, etBarangay, etSpecificLocation, etDescription;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_item);

        rbReportLost = findViewById(R.id.rbReportLost);
        etTitle = findViewById(R.id.etTitle);
        etCategory = findViewById(R.id.etCategory);
        etColor = findViewById(R.id.etColor);
        etBarangay = findViewById(R.id.etBarangay);
        etSpecificLocation = findViewById(R.id.etSpecificLocation);
        etDescription = findViewById(R.id.etDescription);

        findViewById(R.id.btnSubmitReport).setOnClickListener(v -> submitItem());
    }

    private void submitItem() {
        String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
        String category = etCategory.getText() != null ? etCategory.getText().toString().trim() : "";
        String color = etColor.getText() != null ? etColor.getText().toString().trim() : "";
        String barangay = etBarangay.getText() != null ? etBarangay.getText().toString().trim() : "";
        String specific = etSpecificLocation.getText() != null ? etSpecificLocation.getText().toString().trim() : "";
        String desc = etDescription.getText() != null ? etDescription.getText().toString().trim() : "";

        if (title.isEmpty() || category.isEmpty() || barangay.isEmpty()) {
            Toast.makeText(this, "Please provide title, category, and barangay location.", Toast.LENGTH_SHORT).show();
            return;
        }

        ItemRecord.Type type = rbReportLost.isChecked() ? ItemRecord.Type.LOST : ItemRecord.Type.FOUND;
        UserProfile user = SystemRepository.getInstance().getCurrentUser();

        // If reported by Moderator/Admin, automatically ACTIVE, else PENDING for moderation
        ItemRecord.Status initialStatus = (user.getRole() == UserRole.MODERATOR || user.getRole() == UserRole.ADMIN)
                ? ItemRecord.Status.ACTIVE : ItemRecord.Status.PENDING;

        int iconRes = getCategoryIconRes(category);
        String dateStr = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        ItemRecord newRecord = new ItemRecord(
                "ITEM-" + (100 + (int)(Math.random() * 899)),
                title,
                desc,
                type,
                category,
                color.isEmpty() ? "Unspecified" : color,
                barangay,
                specific.isEmpty() ? barangay : specific,
                dateStr,
                initialStatus,
                ItemRecord.Priority.NORMAL,
                iconRes,
                user.getFullName(),
                user.getEmail()
        );

        SystemRepository.getInstance().addItem(newRecord);

        String msg = (initialStatus == ItemRecord.Status.PENDING)
                ? "Report Submitted! Placed in Moderation Queue for review."
                : "Report Approved & Published to Valencia Lost & Found Feed!";

        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
        finish();
    }

    private int getCategoryIconRes(String category) {
        String cat = category.toLowerCase();
        if (cat.contains("phone") || cat.contains("electronic") || cat.contains("mobile")) {
            return R.drawable.ic_item_phone;
        } else if (cat.contains("wallet") || cat.contains("id") || cat.contains("card")) {
            return R.drawable.ic_item_wallet;
        } else if (cat.contains("key")) {
            return R.drawable.ic_item_keys;
        } else if (cat.contains("bag") || cat.contains("backpack")) {
            return R.drawable.ic_item_bag;
        } else if (cat.contains("doc") || cat.contains("deed") || cat.contains("paper")) {
            return R.drawable.ic_item_document;
        } else if (cat.contains("watch") || cat.contains("jewelry")) {
            return R.drawable.ic_item_watch;
        } else {
            return R.drawable.ic_item_default;
        }
    }
}