package com.example.creatorrise.ui.studio;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.creatorrise.data.remote.dto.studio.IdeaItemDto;
import com.example.creatorrise.databinding.ItemIdeaResultBinding;

import java.util.ArrayList;
import java.util.List;

public class IdeaResultAdapter extends RecyclerView.Adapter<IdeaResultAdapter.ViewHolder> {

    public interface OnIdeaActionListener {
        void onWriteScript(IdeaItemDto idea);
        void onAddToCalendar(IdeaItemDto idea);
        void onSaveDraft(IdeaItemDto idea);
        void onShare(IdeaItemDto idea);
    }

    private final List<IdeaItemDto> items = new ArrayList<>();
    private final OnIdeaActionListener listener;

    public IdeaResultAdapter(OnIdeaActionListener listener) {
        this.listener = listener;
    }

    public void setItems(List<IdeaItemDto> newItems) {
        this.items.clear();
        if (newItems != null) {
            this.items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemIdeaResultBinding binding = ItemIdeaResultBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        IdeaItemDto idea = items.get(position);
        holder.binding.tvIdeaTitle.setText(idea.getTitle());
        holder.binding.tvIdeaConcept.setText(idea.getConcept());
        holder.binding.tvOpeningHook.setText("\"" + idea.getOpeningHook() + "\"");
        holder.binding.tvWhyItWorks.setText("Why it works: " + idea.getAudienceInterestReason());
        holder.binding.tvDifficultyBadge.setText(idea.getProductionDifficulty() != null ? idea.getProductionDifficulty() : "All Levels");
        holder.binding.tvDurationBadge.setText(idea.getSuggestedDuration() != null ? idea.getSuggestedDuration() : "5-10 min");
        holder.binding.tvFormatBadge.setText(idea.getSuggestedFormat() != null ? idea.getSuggestedFormat() : "Video");

        holder.binding.btnConvertScript.setOnClickListener(v -> {
            if (listener != null) listener.onWriteScript(idea);
        });

        holder.binding.btnAddCalendar.setOnClickListener(v -> {
            if (listener != null) listener.onAddToCalendar(idea);
        });

        holder.binding.btnSaveDraft.setOnClickListener(v -> {
            if (listener != null) listener.onSaveDraft(idea);
        });

        holder.binding.btnShareIdea.setOnClickListener(v -> {
            if (listener != null) listener.onShare(idea);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemIdeaResultBinding binding;

        ViewHolder(ItemIdeaResultBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
