package com.example.creatorrise.ui.studio;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.creatorrise.data.local.entity.ContentPlanEntity;
import com.example.creatorrise.databinding.ItemScheduledContentBinding;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ScheduledContentAdapter extends RecyclerView.Adapter<ScheduledContentAdapter.ViewHolder> {

    public interface OnScheduledClickListener {
        void onScheduledClick(ContentPlanEntity plan);
    }

    private final List<ContentPlanEntity> items = new ArrayList<>();
    private final OnScheduledClickListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault());

    public ScheduledContentAdapter(OnScheduledClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<ContentPlanEntity> newItems) {
        this.items.clear();
        if (newItems != null) {
            this.items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemScheduledContentBinding binding = ItemScheduledContentBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ContentPlanEntity item = items.get(position);
        holder.binding.tvScheduleTitle.setText(item.getTitle());

        String platform = item.getPlatform() != null ? item.getPlatform() : "YouTube";
        holder.binding.tvSchedulePlatform.setText(platform);

        if (item.getScheduledDate() > 0) {
            holder.binding.tvScheduleDate.setText(dateFormat.format(new Date(item.getScheduledDate())));
        } else {
            holder.binding.tvScheduleDate.setText("Date unassigned");
        }

        String status = item.getStatus() != null ? item.getStatus() : "PLANNED";
        holder.binding.tvScheduleStatus.setText(status);

        int count = item.getChecklistCompletedCount();
        holder.binding.pbChecklistProgress.setProgress(count);
        holder.binding.tvChecklistCount.setText(count + "/8 tasks ready");

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onScheduledClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemScheduledContentBinding binding;

        ViewHolder(ItemScheduledContentBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
