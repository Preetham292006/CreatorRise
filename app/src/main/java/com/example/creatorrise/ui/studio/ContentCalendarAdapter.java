package com.example.creatorrise.ui.studio;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.creatorrise.data.local.entity.ContentPlanEntity;
import com.example.creatorrise.databinding.ItemCalendarEntryBinding;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ContentCalendarAdapter extends RecyclerView.Adapter<ContentCalendarAdapter.ViewHolder> {

    public interface OnCalendarEntryActionListener {
        void onOpenScript(ContentPlanEntity plan);
        void onChecklist(ContentPlanEntity plan);
        void onReschedule(ContentPlanEntity plan);
        void onDelete(ContentPlanEntity plan);
    }

    private final List<ContentPlanEntity> items = new ArrayList<>();
    private final OnCalendarEntryActionListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, MMM d, yyyy • h:mm a", Locale.getDefault());

    public ContentCalendarAdapter(OnCalendarEntryActionListener listener) {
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
        ItemCalendarEntryBinding binding = ItemCalendarEntryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ContentPlanEntity plan = items.get(position);
        holder.binding.tvEntryTitle.setText(plan.getTitle());

        String platform = plan.getPlatform() != null ? plan.getPlatform() : "YouTube";
        holder.binding.tvEntryPlatform.setText(platform);

        String format = plan.getFormat() != null ? plan.getFormat().replace("_", " ") : "Video";
        holder.binding.tvEntryFormat.setText(format);

        String status = plan.getStatus() != null ? plan.getStatus() : "PLANNED";
        holder.binding.tvEntryStatus.setText(status);

        if (plan.getScheduledDate() > 0) {
            holder.binding.tvEntryDate.setText("📅 Planned: " + dateFormat.format(new Date(plan.getScheduledDate())));
        } else {
            holder.binding.tvEntryDate.setText("📅 No date scheduled");
        }

        if (plan.getNotes() != null && !plan.getNotes().trim().isEmpty()) {
            holder.binding.tvEntryNotes.setVisibility(android.view.View.VISIBLE);
            holder.binding.tvEntryNotes.setText("Notes: " + plan.getNotes());
        } else {
            holder.binding.tvEntryNotes.setVisibility(android.view.View.GONE);
        }

        int count = plan.getChecklistCompletedCount();
        holder.binding.pbEntryChecklist.setProgress(count);
        holder.binding.tvEntryChecklistLabel.setText(count + "/8 Tasks Ready");

        holder.binding.btnEditEntry.setOnClickListener(v -> {
            if (listener != null) listener.onOpenScript(plan);
        });

        holder.binding.btnChecklist.setOnClickListener(v -> {
            if (listener != null) listener.onChecklist(plan);
        });

        holder.binding.btnReschedule.setOnClickListener(v -> {
            if (listener != null) listener.onReschedule(plan);
        });

        holder.binding.btnDeleteEntry.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(plan);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemCalendarEntryBinding binding;

        ViewHolder(ItemCalendarEntryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
