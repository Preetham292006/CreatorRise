package com.example.creatorrise.ui.studio;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.creatorrise.data.local.entity.ContentPlanEntity;
import com.example.creatorrise.databinding.ItemContentPlanCardBinding;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ContentPlanAdapter extends RecyclerView.Adapter<ContentPlanAdapter.PlanViewHolder> {

    public interface OnPlanClickListener {
        void onPlanClick(ContentPlanEntity plan);
        void onChecklistClick(ContentPlanEntity plan);
    }

    private List<ContentPlanEntity> plans = new ArrayList<>();
    private final OnPlanClickListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());

    public ContentPlanAdapter(OnPlanClickListener listener) {
        this.listener = listener;
    }

    public void setPlans(List<ContentPlanEntity> plans) {
        this.plans = plans;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PlanViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemContentPlanCardBinding binding = ItemContentPlanCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new PlanViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PlanViewHolder holder, int position) {
        holder.bind(plans.get(position), dateFormat, listener);
    }

    @Override
    public int getItemCount() {
        return plans.size();
    }

    static class PlanViewHolder extends RecyclerView.ViewHolder {
        private final ItemContentPlanCardBinding binding;

        public PlanViewHolder(@NonNull ItemContentPlanCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(ContentPlanEntity plan, SimpleDateFormat dateFormat, OnPlanClickListener listener) {
            binding.tvPlanStatus.setText(plan.getStatus());
            binding.tvPlanFormat.setText(plan.getFormat());
            binding.tvPlanTitle.setText(plan.getTitle());
            binding.tvPlanHook.setText("Hook: " + plan.getHook());
            binding.tvChecklistPill.setText(String.format("Checklist: %d/8", plan.getChecklistCompletedCount()));
            binding.tvPlanDate.setText("Created on " + dateFormat.format(new Date(plan.getCreatedAt())));

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onPlanClick(plan);
            });

            binding.tvChecklistPill.setOnClickListener(v -> {
                if (listener != null) listener.onChecklistClick(plan);
            });
        }
    }
}
