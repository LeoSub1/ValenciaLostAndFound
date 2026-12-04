package com.example.valencialostandfound.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.valencialostandfound.R;
import com.example.valencialostandfound.data.SystemRepository;
import com.example.valencialostandfound.models.AuditLog;
import com.example.valencialostandfound.models.ClaimRecord;
import com.example.valencialostandfound.models.ItemRecord;
import com.example.valencialostandfound.models.MatchResult;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class MainContentAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public static final int TYPE_ITEM = 1;
    public static final int TYPE_MATCH = 2;
    public static final int TYPE_CLAIM = 3;
    public static final int TYPE_AUDIT = 4;

    private final Context context;
    private int currentType = TYPE_ITEM;
    private final List<Object> itemsList = new ArrayList<>();
    private OnItemClickListener itemClickListener;

    public interface OnItemClickListener {
        void onItemClick(ItemRecord item);
        void onClaimClick(ClaimRecord claim);
    }

    public MainContentAdapter(Context context, OnItemClickListener listener) {
        this.context = context;
        this.itemClickListener = listener;
    }

    public void setContent(int type, List<?> data) {
        this.currentType = type;
        this.itemsList.clear();
        if (data != null) {
            this.itemsList.addAll(data);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return currentType;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        if (viewType == TYPE_MATCH) {
            return new MatchViewHolder(inflater.inflate(R.layout.item_match_card, parent, false));
        } else if (viewType == TYPE_CLAIM) {
            return new ClaimViewHolder(inflater.inflate(R.layout.item_claim_card, parent, false));
        } else if (viewType == TYPE_AUDIT) {
            return new AuditViewHolder(inflater.inflate(R.layout.item_audit_log_card, parent, false));
        } else {
            return new ItemViewHolder(inflater.inflate(R.layout.item_record_card, parent, false));
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Object data = itemsList.get(position);
        if (holder instanceof ItemViewHolder && data instanceof ItemRecord) {
            ((ItemViewHolder) holder).bind((ItemRecord) data);
        } else if (holder instanceof MatchViewHolder && data instanceof MatchResult) {
            ((MatchViewHolder) holder).bind((MatchResult) data);
        } else if (holder instanceof ClaimViewHolder && data instanceof ClaimRecord) {
            ((ClaimViewHolder) holder).bind((ClaimRecord) data);
        } else if (holder instanceof AuditViewHolder && data instanceof AuditLog) {
            ((AuditViewHolder) holder).bind((AuditLog) data);
        }
    }

    @Override
    public int getItemCount() {
        return itemsList.size();
    }

    // ViewHolder 1: Item Record
    class ItemViewHolder extends RecyclerView.ViewHolder {
        ImageView imgCategoryIcon;
        TextView tvItemTitle, tvCategoryColor, tvTypeBadge, tvDescription, tvLocation, tvStatusBadge;
        LinearLayout layoutModerationActions;
        MaterialButton btnApproveItem, btnRejectItem;

        public ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            imgCategoryIcon = itemView.findViewById(R.id.imgCategoryIcon);
            tvItemTitle = itemView.findViewById(R.id.tvItemTitle);
            tvCategoryColor = itemView.findViewById(R.id.tvCategoryColor);
            tvTypeBadge = itemView.findViewById(R.id.tvTypeBadge);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvStatusBadge = itemView.findViewById(R.id.tvStatusBadge);
            layoutModerationActions = itemView.findViewById(R.id.layoutModerationActions);
            btnApproveItem = itemView.findViewById(R.id.btnApproveItem);
            btnRejectItem = itemView.findViewById(R.id.btnRejectItem);
        }

        public void bind(ItemRecord item) {
            tvItemTitle.setText(item.getTitle());
            tvCategoryColor.setText(item.getCategory() + " • " + item.getColor());
            tvTypeBadge.setText(item.getType().name());
            tvDescription.setText(item.getDescription());
            tvLocation.setText(item.getLocationBarangay() + " (" + item.getSpecificLocation() + ")");
            tvStatusBadge.setText(item.getStatus().name());

            imgCategoryIcon.setImageResource(item.getIconDrawableRes() != 0 ? item.getIconDrawableRes() : R.drawable.ic_item_default);

            if (item.getStatus() == ItemRecord.Status.PENDING) {
                layoutModerationActions.setVisibility(View.VISIBLE);
                btnApproveItem.setOnClickListener(v -> {
                    SystemRepository.getInstance().updateItemStatus(item.getItemId(), ItemRecord.Status.ACTIVE);
                    Toast.makeText(context, "Item Approved & Published to Feed!", Toast.LENGTH_SHORT).show();
                    notifyItemChanged(getAdapterPosition());
                });
                btnRejectItem.setOnClickListener(v -> {
                    SystemRepository.getInstance().updateItemStatus(item.getItemId(), ItemRecord.Status.REJECTED);
                    Toast.makeText(context, "Item Submission Rejected", Toast.LENGTH_SHORT).show();
                    notifyItemChanged(getAdapterPosition());
                });
            } else {
                layoutModerationActions.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(v -> {
                if (itemClickListener != null) {
                    itemClickListener.onItemClick(item);
                }
            });
        }
    }

    // ViewHolder 2: Match Result
    class MatchViewHolder extends RecyclerView.ViewHolder {
        TextView tvMatchPercentage, tvMatchId, tvMatchVerifiedStatus, tvLostTitle, tvFoundTitle, tvMatchReason;
        MaterialButton btnVerifyMatch;

        public MatchViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMatchPercentage = itemView.findViewById(R.id.tvMatchPercentage);
            tvMatchId = itemView.findViewById(R.id.tvMatchId);
            tvMatchVerifiedStatus = itemView.findViewById(R.id.tvMatchVerifiedStatus);
            tvLostTitle = itemView.findViewById(R.id.tvLostTitle);
            tvFoundTitle = itemView.findViewById(R.id.tvFoundTitle);
            tvMatchReason = itemView.findViewById(R.id.tvMatchReason);
            btnVerifyMatch = itemView.findViewById(R.id.btnVerifyMatch);
        }

        public void bind(MatchResult match) {
            tvMatchPercentage.setText(match.getMatchConfidencePercentage() + "% MATCH");
            tvMatchId.setText(match.getMatchId());
            tvMatchVerifiedStatus.setText(match.isVerifiedByModerator() ? "Verified Match" : "Unverified Match");
            tvLostTitle.setText(match.getLostItem().getTitle());
            tvFoundTitle.setText(match.getFoundItem().getTitle());
            tvMatchReason.setText("Match Reason: " + match.getMatchReason());

            btnVerifyMatch.setOnClickListener(v -> {
                match.setVerifiedByModerator(true);
                SystemRepository.getInstance().addAuditLog(
                        "MATCH_VERIFIED",
                        "Moderator verified match " + match.getMatchId() + " (" + match.getMatchConfidencePercentage() + "% Match)"
                );
                Toast.makeText(context, "Match Confirmed! Email notification triggered to " + match.getLostItem().getReporterName(), Toast.LENGTH_LONG).show();
                notifyItemChanged(getAdapterPosition());
            });
        }
    }

    // ViewHolder 3: Claim Record
    class ClaimViewHolder extends RecyclerView.ViewHolder {
        TextView tvClaimId, tvClaimStatus, tvClaimItemTitle, tvClaimantDetails, tvProof, tvDeliveryDetails, tvWaybillNumber;
        LinearLayout layoutWaybillContainer;
        MaterialButton btnModApprove, btnAdminApprove, btnDispatch;

        public ClaimViewHolder(@NonNull View itemView) {
            super(itemView);
            tvClaimId = itemView.findViewById(R.id.tvClaimId);
            tvClaimStatus = itemView.findViewById(R.id.tvClaimStatus);
            tvClaimItemTitle = itemView.findViewById(R.id.tvClaimItemTitle);
            tvClaimantDetails = itemView.findViewById(R.id.tvClaimantDetails);
            tvProof = itemView.findViewById(R.id.tvProof);
            tvDeliveryDetails = itemView.findViewById(R.id.tvDeliveryDetails);
            tvWaybillNumber = itemView.findViewById(R.id.tvWaybillNumber);
            layoutWaybillContainer = itemView.findViewById(R.id.layoutWaybillContainer);
            btnModApprove = itemView.findViewById(R.id.btnModApprove);
            btnAdminApprove = itemView.findViewById(R.id.btnAdminApprove);
            btnDispatch = itemView.findViewById(R.id.btnDispatch);
        }

        public void bind(ClaimRecord claim) {
            tvClaimId.setText(claim.getClaimId());
            tvClaimStatus.setText(claim.getStatus().name());
            tvClaimItemTitle.setText("Item: " + claim.getItemTitle());
            tvClaimantDetails.setText("Claimant: " + claim.getClaimantName() + " (" + claim.getClaimantEmail() + ")");
            tvProof.setText("Proof: " + claim.getProofDescription());
            tvDeliveryDetails.setText("Preference: " + claim.getRetrievalMethod().name() + " → " + claim.getDeliveryAddress());

            if (claim.getWaybillNumber() != null && !claim.getWaybillNumber().isEmpty()) {
                layoutWaybillContainer.setVisibility(View.VISIBLE);
                tvWaybillNumber.setText("WAYBILL: " + claim.getWaybillNumber());
            } else {
                layoutWaybillContainer.setVisibility(View.GONE);
            }

            btnModApprove.setOnClickListener(v -> {
                SystemRepository.getInstance().updateClaimStatus(claim.getClaimId(), ClaimRecord.ClaimStatus.MODERATOR_APPROVED, null);
                Toast.makeText(context, "Stage 1: Moderator Approved Claim!", Toast.LENGTH_SHORT).show();
                notifyItemChanged(getAdapterPosition());
            });

            btnAdminApprove.setOnClickListener(v -> {
                SystemRepository.getInstance().updateClaimStatus(claim.getClaimId(), ClaimRecord.ClaimStatus.ADMIN_APPROVED, null);
                Toast.makeText(context, "Stage 2: Admin Authorized Claim!", Toast.LENGTH_SHORT).show();
                notifyItemChanged(getAdapterPosition());
            });

            btnDispatch.setOnClickListener(v -> {
                String waybill = "KLC-VAL-2026-" + (1000 + (int)(Math.random() * 8999));
                SystemRepository.getInstance().updateClaimStatus(claim.getClaimId(), ClaimRecord.ClaimStatus.DISPATCHED, waybill);
                Toast.makeText(context, "Waybill Generated & Dispatched: " + waybill, Toast.LENGTH_LONG).show();
                notifyItemChanged(getAdapterPosition());
            });

            itemView.setOnClickListener(v -> {
                if (itemClickListener != null) {
                    itemClickListener.onClaimClick(claim);
                }
            });
        }
    }

    // ViewHolder 4: Audit Log Record
    class AuditViewHolder extends RecyclerView.ViewHolder {
        TextView tvLogAction, tvLogTimestamp, tvLogActor, tvLogDetails;

        public AuditViewHolder(@NonNull View itemView) {
            super(itemView);
            tvLogAction = itemView.findViewById(R.id.tvLogAction);
            tvLogTimestamp = itemView.findViewById(R.id.tvLogTimestamp);
            tvLogActor = itemView.findViewById(R.id.tvLogActor);
            tvLogDetails = itemView.findViewById(R.id.tvLogDetails);
        }

        public void bind(AuditLog log) {
            tvLogAction.setText(log.getAction());
            tvLogTimestamp.setText(log.getTimestamp());
            tvLogActor.setText(log.getActorName());
            tvLogDetails.setText(log.getDetails());
        }
    }
}