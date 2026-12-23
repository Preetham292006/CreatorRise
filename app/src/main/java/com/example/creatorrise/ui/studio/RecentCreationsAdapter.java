package com.example.creatorrise.ui.studio;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.creatorrise.data.local.entity.ContentPlanEntity;
import com.example.creatorrise.databinding.ItemRecentCreationBinding;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class RecentCreationsAdapter extends RecyclerView.Adapter<RecentCreationsAdapter.ViewHolder> {

    public interface OnCreationClickListener {
        void onCreationClick(ContentPlanEntity plan);
    }

    private final List<ContentPlanEntity> items = new ArrayList<>();
    private final OnCreationClickListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault());

    public RecentCreationsAdapter(OnCreationClickListener listener) {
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
        ItemRecentCreationBinding binding = ItemRecentCreationBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ContentPlanEntity item = items.get(position);
        holder.binding.tvCreationTitle.setText(item.getTitle());

        String platform = item.getPlatform() != null ? item.getPlatform() : "YouTube";
        String dateStr = dateFormat.format(new Date(item.getCreatedAt()));
        holder.binding.tvCreationSubtitle.setText(platform + " • Saved " + dateStr);

        String status = item.getStatus() != null ? item.getStatus() : "DRAFT";
        holder.binding.tvCreationStatus.setText(status);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCreationClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemRecentCreationBinding binding;

        ViewHolder(ItemRecentCreationBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
