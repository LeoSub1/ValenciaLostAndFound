package com.example.valencialostandfound;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.valencialostandfound.adapters.MainContentAdapter;
import com.example.valencialostandfound.claims.ClaimDetailActivity;
import com.example.valencialostandfound.data.SystemRepository;
import com.example.valencialostandfound.items.ItemDetailActivity;
import com.example.valencialostandfound.items.ReportItemActivity;
import com.example.valencialostandfound.models.ClaimRecord;
import com.example.valencialostandfound.models.ItemRecord;
import com.example.valencialostandfound.models.UserProfile;
import com.example.valencialostandfound.models.UserRole;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class DashboardActivity extends AppCompatActivity implements MainContentAdapter.OnItemClickListener {

    private TextView tvHeaderSubtitle, tvEmptyState;
    private BottomNavigationView bottomNavigation;
    private RecyclerView rvContentList;
    private MainContentAdapter adapter;
    private TextInputEditText etSearch;
    private ExtendedFloatingActionButton fabReportItem;

    private int selectedTabId = R.id.nav_feed;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        tvHeaderSubtitle = findViewById(R.id.tvHeaderSubtitle);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        bottomNavigation = findViewById(R.id.bottomNavigation);
        rvContentList = findViewById(R.id.rvContentList);
        etSearch = findViewById(R.id.etSearch);
        fabReportItem = findViewById(R.id.fabReportItem);

        rvContentList.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MainContentAdapter(this, this);
        rvContentList.setAdapter(adapter);

        updateRoleSubtitle();

        findViewById(R.id.btnSwitchRole).setOnClickListener(v -> cycleUserRole());

        fabReportItem.setOnClickListener(v -> {
            startActivity(new Intent(this, ReportItemActivity.class));
        });

        bottomNavigation.setOnItemSelectedListener(item -> {
            selectedTabId = item.getItemId();
            loadTabData(selectedTabId, etSearch.getText() != null ? etSearch.getText().toString().trim() : "");
            return true;
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadTabData(selectedTabId, s.toString().trim());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        loadTabData(selectedTabId, "");
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateRoleSubtitle();
        loadTabData(selectedTabId, etSearch.getText() != null ? etSearch.getText().toString().trim() : "");
    }

    private void updateRoleSubtitle() {
        UserProfile user = SystemRepository.getInstance().getCurrentUser();
        tvHeaderSubtitle.setText("KLC Katiwala • Role: " + user.getRole().getDisplayName() + (user.isVerified() ? " [VERIFIED]" : " [UNVERIFIED]"));
    }

    private void cycleUserRole() {
        UserProfile user = SystemRepository.getInstance().getCurrentUser();
        UserRole nextRole;
        if (user.getRole() == UserRole.USER) {
            nextRole = UserRole.MODERATOR;
        } else if (user.getRole() == UserRole.MODERATOR) {
            nextRole = UserRole.ADMIN;
        } else {
            nextRole = UserRole.USER;
        }
        user.setRole(nextRole);
        SystemRepository.getInstance().addAuditLog("ROLE_SWITCH", "User switched active role to " + nextRole.getDisplayName());
        Toast.makeText(this, "Active Role: " + nextRole.getDisplayName(), Toast.LENGTH_SHORT).show();
        updateRoleSubtitle();
        loadTabData(selectedTabId, etSearch.getText() != null ? etSearch.getText().toString().trim() : "");
    }

    private void loadTabData(int tabId, String searchQuery) {
        SystemRepository repo = SystemRepository.getInstance();

        if (tabId == R.id.nav_feed) {
            List<ItemRecord> allItems = repo.getItems();
            List<ItemRecord> filtered = new ArrayList<>();
            for (ItemRecord item : allItems) {
                if (item.getStatus() == ItemRecord.Status.PENDING || item.getStatus() == ItemRecord.Status.REJECTED) {
                    continue; // Public feed only shows approved / active items
                }
                if (matchesSearch(item, searchQuery)) {
                    filtered.add(item);
                }
            }
            adapter.setContent(MainContentAdapter.TYPE_ITEM, filtered);
            tvEmptyState.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
            fabReportItem.setVisibility(View.VISIBLE);

        } else if (tabId == R.id.nav_moderation) {
            List<ItemRecord> allItems = repo.getItems();
            List<ItemRecord> pendingItems = new ArrayList<>();
            for (ItemRecord item : allItems) {
                if (item.getStatus() == ItemRecord.Status.PENDING) {
                    if (matchesSearch(item, searchQuery)) {
                        pendingItems.add(item);
                    }
                }
            }
            adapter.setContent(MainContentAdapter.TYPE_ITEM, pendingItems);
            tvEmptyState.setText(pendingItems.isEmpty() ? "Moderation Queue Empty! No pending items to review." : "");
            tvEmptyState.setVisibility(pendingItems.isEmpty() ? View.VISIBLE : View.GONE);
            fabReportItem.setVisibility(View.GONE);

        } else if (tabId == R.id.nav_matching) {
            repo.computeAutomatedMatches();
            adapter.setContent(MainContentAdapter.TYPE_MATCH, repo.getAutoMatches());
            tvEmptyState.setText(repo.getAutoMatches().isEmpty() ? "No high-probability automated matches found." : "");
            tvEmptyState.setVisibility(repo.getAutoMatches().isEmpty() ? View.VISIBLE : View.GONE);
            fabReportItem.setVisibility(View.GONE);

        } else if (tabId == R.id.nav_claims) {
            adapter.setContent(MainContentAdapter.TYPE_CLAIM, repo.getClaims());
            tvEmptyState.setText(repo.getClaims().isEmpty() ? "No active claims submitted." : "");
            tvEmptyState.setVisibility(repo.getClaims().isEmpty() ? View.VISIBLE : View.GONE);
            fabReportItem.setVisibility(View.GONE);

        } else if (tabId == R.id.nav_admin) {
            adapter.setContent(MainContentAdapter.TYPE_AUDIT, repo.getAuditLogs());
            tvEmptyState.setText(repo.getAuditLogs().isEmpty() ? "No system audit logs recorded." : "");
            tvEmptyState.setVisibility(repo.getAuditLogs().isEmpty() ? View.VISIBLE : View.GONE);
            fabReportItem.setVisibility(View.GONE);
        }
    }

    private boolean matchesSearch(ItemRecord item, String query) {
        if (query == null || query.isEmpty()) return true;
        String q = query.toLowerCase();
        return item.getTitle().toLowerCase().contains(q) ||
                item.getCategory().toLowerCase().contains(q) ||
                item.getColor().toLowerCase().contains(q) ||
                item.getLocationBarangay().toLowerCase().contains(q) ||
                item.getSpecificLocation().toLowerCase().contains(q);
    }

    @Override
    public void onItemClick(ItemRecord item) {
        Intent intent = new Intent(this, ItemDetailActivity.class);
        intent.putExtra("ITEM_ID", item.getItemId());
        startActivity(intent);
    }

    @Override
    public void onClaimClick(ClaimRecord claim) {
        Intent intent = new Intent(this, ClaimDetailActivity.class);
        intent.putExtra("CLAIM_ID", claim.getClaimId());
        startActivity(intent);
    }
}