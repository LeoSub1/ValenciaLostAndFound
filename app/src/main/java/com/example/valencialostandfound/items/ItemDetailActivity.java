package com.example.valencialostandfound.items;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.valencialostandfound.R;
import com.example.valencialostandfound.auth.VerificationActivity;
import com.example.valencialostandfound.claims.SubmitClaimActivity;
import com.example.valencialostandfound.data.SystemRepository;
import com.example.valencialostandfound.models.ItemRecord;
import com.example.valencialostandfound.models.UserProfile;

public class ItemDetailActivity extends AppCompatActivity {

    private String itemId;
    private ItemRecord item;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_detail);

        itemId = getIntent().getStringExtra("ITEM_ID");
        if (itemId == null) {
            finish();
            return;
        }

        for (ItemRecord r : SystemRepository.getInstance().getItems()) {
            if (r.getItemId().equals(itemId)) {
                item = r;
                break;
            }
        }

        if (item == null) {
            finish();
            return;
        }

        ImageView imgItemIcon = findViewById(R.id.imgItemIcon);
        TextView tvDetailTitle = findViewById(R.id.tvDetailTitle);
        TextView tvDetailCategory = findViewById(R.id.tvDetailCategory);
        TextView tvDetailTypeBadge = findViewById(R.id.tvDetailTypeBadge);
        TextView tvDetailStatusBadge = findViewById(R.id.tvDetailStatusBadge);
        TextView tvDetailLocation = findViewById(R.id.tvDetailLocation);
        TextView tvDetailDescription = findViewById(R.id.tvDetailDescription);

        imgItemIcon.setImageResource(item.getIconDrawableRes() != 0 ? item.getIconDrawableRes() : R.drawable.ic_item_default);
        tvDetailTitle.setText(item.getTitle());
        tvDetailCategory.setText(item.getCategory() + " • Color: " + item.getColor());
        tvDetailTypeBadge.setText(item.getType().name());
        tvDetailStatusBadge.setText(item.getStatus().name());
        tvDetailLocation.setText(item.getLocationBarangay() + " (" + item.getSpecificLocation() + ")");
        tvDetailDescription.setText(item.getDescription());

        findViewById(R.id.btnInitiateClaim).setOnClickListener(v -> {
            UserProfile user = SystemRepository.getInstance().getCurrentUser();
            if (!user.isVerified()) {
                Toast.makeText(this, "Identity Verification Required! Please upload your ID to submit claims.", Toast.LENGTH_LONG).show();
                startActivity(new Intent(this, VerificationActivity.class));
            } else {
                Intent claimIntent = new Intent(this, SubmitClaimActivity.class);
                claimIntent.putExtra("ITEM_ID", item.getItemId());
                claimIntent.putExtra("ITEM_TITLE", item.getTitle());
                startActivity(claimIntent);
            }
        });
    }
}