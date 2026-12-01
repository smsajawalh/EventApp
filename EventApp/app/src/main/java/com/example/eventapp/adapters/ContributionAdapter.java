package com.example.eventapp.adapters;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eventapp.R;
import com.example.eventapp.models.Contribution;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ContributionAdapter extends RecyclerView.Adapter<ContributionAdapter.ContributionViewHolder> {

    public interface OnContributionActionListener {
        void onVerifyClick(Contribution contribution);
        void onEditClick(Contribution contribution);
        void onDeleteClick(Contribution contribution);
    }

    private final Context context;
    private final List<Contribution> contributionList;
    private final OnContributionActionListener listener;

    public ContributionAdapter(Context context, List<Contribution> contributionList, OnContributionActionListener listener) {
        this.context = context;
        this.contributionList = contributionList != null ? contributionList : new ArrayList<>();
        this.listener = listener;
    }

    @NonNull
    @Override
    public ContributionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_contribution, parent, false);
        return new ContributionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ContributionViewHolder holder, int position) {
        Contribution contribution = contributionList.get(position);

        // LAYER 1: NAME
        holder.tvContributorName.setText(contribution.getContributorName() != null ? contribution.getContributorName() : "Anonymous");

        // LAYER 2: DETAILS OF PAYMENT
        String currency = contribution.getCurrency() != null ? contribution.getCurrency() : "PKR";
        holder.tvContributionAmount.setText(String.format(Locale.US, "%,.2f %s", contribution.getAmount(), currency));

        String contact = contribution.getContributorContact() != null ? contribution.getContributorContact() : "N/A";
        holder.tvContributorContact.setText("Contact: " + contact);

        if (!TextUtils.isEmpty(contribution.getComment())) {
            holder.tvContributionComment.setVisibility(View.VISIBLE);
            holder.tvContributionComment.setText("Comment: " + contribution.getComment());
        } else {
            holder.tvContributionComment.setVisibility(View.GONE);
        }

        // LAYER 3: ACTION BUTTONS & STATUS BAR
        String status = contribution.getVerifiedStatus() != null ? contribution.getVerifiedStatus().toUpperCase() : "UNVERIFIED";
        holder.chipVerifiedStatus.setText(status);

        if ("VERIFIED".equals(status)) {
            holder.btnVerifyContribution.setVisibility(View.GONE);
        } else {
            holder.btnVerifyContribution.setVisibility(View.VISIBLE);
            holder.btnVerifyContribution.setOnClickListener(v -> {
                if (listener != null) listener.onVerifyClick(contribution);
            });
        }

        if (holder.btnEditContribution != null) {
            holder.btnEditContribution.setOnClickListener(v -> {
                if (listener != null) listener.onEditClick(contribution);
            });
        }

        if (holder.btnDeleteContribution != null) {
            holder.btnDeleteContribution.setOnClickListener(v -> {
                if (listener != null) listener.onDeleteClick(contribution);
            });
        }
    }

    @Override
    public int getItemCount() {
        return contributionList.size();
    }

    public void updateContributions(List<Contribution> newContributions) {
        contributionList.clear();
        if (newContributions != null) {
            contributionList.addAll(newContributions);
        }
        notifyDataSetChanged();
    }

    public static class ContributionViewHolder extends RecyclerView.ViewHolder {
        TextView tvContributorName, tvContributionAmount, tvContributorContact, tvContributionComment, chipVerifiedStatus;
        ImageView btnVerifyContribution, btnEditContribution, btnDeleteContribution;

        public ContributionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvContributorName = itemView.findViewById(R.id.tvContributorName);
            tvContributionAmount = itemView.findViewById(R.id.tvContributionAmount);
            tvContributorContact = itemView.findViewById(R.id.tvContributorContact);
            tvContributionComment = itemView.findViewById(R.id.tvContributionComment);
            chipVerifiedStatus = itemView.findViewById(R.id.chipVerifiedStatus);
            btnVerifyContribution = itemView.findViewById(R.id.btnVerifyContribution);
            btnEditContribution = itemView.findViewById(R.id.btnEditContribution);
            btnDeleteContribution = itemView.findViewById(R.id.btnDeleteContribution);
        }
    }
}
