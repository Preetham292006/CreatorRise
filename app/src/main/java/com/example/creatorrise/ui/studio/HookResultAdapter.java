package com.example.creatorrise.ui.studio;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.creatorrise.data.remote.dto.studio.HookItemDto;
import com.example.creatorrise.databinding.ItemHookResultBinding;

import java.util.ArrayList;
import java.util.List;

public class HookResultAdapter extends RecyclerView.Adapter<HookResultAdapter.ViewHolder> {

    public interface OnHookActionListener {
        void onCopyHook(HookItemDto hook);
        void onUseInScript(HookItemDto hook);
    }

    private final List<HookItemDto> items = new ArrayList<>();
    private final OnHookActionListener listener;

    public HookResultAdapter(OnHookActionListener listener) {
        this.listener = listener;
    }

    public void setItems(List<HookItemDto> newItems) {
        this.items.clear();
        if (newItems != null) {
            this.items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemHookResultBinding binding = ItemHookResultBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HookItemDto hook = items.get(position);
        holder.binding.tvHookStyle.setText(hook.getStyleName() != null ? hook.getStyleName().replace("_", " ") : "HOOK");
        holder.binding.tvHookText.setText("\"" + hook.getHookText() + "\"");
        holder.binding.tvHookAngle.setText("Psychological Angle: " + hook.getPsychologicalAngle());

        holder.binding.btnCopyHook.setOnClickListener(v -> {
            if (listener != null) listener.onCopyHook(hook);
        });

        holder.binding.btnUseInScript.setOnClickListener(v -> {
            if (listener != null) listener.onUseInScript(hook);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemHookResultBinding binding;

        ViewHolder(ItemHookResultBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
