package com.example.creatorrise.ui.coach;

import android.graphics.Paint;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.creatorrise.R;
import com.example.creatorrise.data.local.entity.CoachActionPlanEntity;
import com.example.creatorrise.databinding.ItemCoachActionPlanBinding;

import java.util.ArrayList;
import java.util.List;

public class CoachActionPlanAdapter extends RecyclerView.Adapter<CoachActionPlanAdapter.ActionPlanViewHolder> {

    public interface OnActionPlanClickListener {
        void onToggleCompleted(CoachActionPlanEntity plan);
        void onReschedule(CoachActionPlanEntity plan);
        void onDelete(CoachActionPlanEntity plan);
    }

    private List<CoachActionPlanEntity> plans = new ArrayList<>();
    private final OnActionPlanClickListener listener;

    public CoachActionPlanAdapter(OnActionPlanClickListener listener) {
        this.listener = listener;
    }

    public void setPlans(List<CoachActionPlanEntity> plans) {
        this.plans = plans != null ? plans : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ActionPlanViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCoachActionPlanBinding binding = ItemCoachActionPlanBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ActionPlanViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ActionPlanViewHolder holder, int position) {
        holder.bind(plans.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return plans.size();
    }

    static class ActionPlanViewHolder extends RecyclerView.ViewHolder {
        private final ItemCoachActionPlanBinding binding;

        public ActionPlanViewHolder(@NonNull ItemCoachActionPlanBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(CoachActionPlanEntity plan, OnActionPlanClickListener listener) {
            binding.tvPlanTitle.setText(plan.getTitle());
            binding.tvPlanDescription.setText(plan.getDescription());
            binding.tvPlanTime.setText(String.format("⏱️ %d min", plan.getEstimatedTimeMinutes()));

            String priority = plan.getPriority();
            binding.tvPlanPriority.setText(priority + " PRIORITY");

            if ("HIGH".equalsIgnoreCase(priority)) {
                binding.tvPlanPriority.setTextColor(binding.getRoot().getContext().getResources().getColor(android.R.color.holo_red_light));
            } else if ("MEDIUM".equalsIgnoreCase(priority)) {
                binding.tvPlanPriority.setTextColor(binding.getRoot().getContext().getResources().getColor(android.R.color.holo_blue_light));
            } else {
                binding.tvPlanPriority.setTextColor(binding.getRoot().getContext().getResources().getColor(android.R.color.darker_gray));
            }

            if (!TextUtils.isEmpty(plan.getExpectedOutcome())) {
                binding.layoutOutcome.setVisibility(View.VISIBLE);
                binding.tvPlanOutcome.setText(plan.getExpectedOutcome());
            } else {
                binding.layoutOutcome.setVisibility(View.GONE);
            }

            // Completed state styling
            binding.cbPlanCompleted.setOnCheckedChangeListener(null);
            binding.cbPlanCompleted.setChecked(plan.isCompleted());
            if (plan.isCompleted()) {
                binding.tvPlanTitle.setPaintFlags(binding.tvPlanTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                binding.tvPlanTitle.setAlpha(0.6f);
                binding.tvPlanDescription.setAlpha(0.6f);
            } else {
                binding.tvPlanTitle.setPaintFlags(binding.tvPlanTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                binding.tvPlanTitle.setAlpha(1.0f);
                binding.tvPlanDescription.setAlpha(1.0f);
            }

            binding.cbPlanCompleted.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onToggleCompleted(plan);
                }
            });

            binding.tvPlanReschedule.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onReschedule(plan);
                }
            });

            binding.btnPlanDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDelete(plan);
                }
            });
        }
    }
}
