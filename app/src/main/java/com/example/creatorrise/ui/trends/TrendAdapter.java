package com.example.creatorrise.ui.trends;

import android.content.Context;
import android.content.res.ColorStateList;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.creatorrise.R;
import com.example.creatorrise.data.local.entity.CreatorDnaEntity;
import com.example.creatorrise.data.local.entity.TrendEntity;
import com.example.creatorrise.data.repository.TrendRepository;
import com.example.creatorrise.databinding.ItemTrendCardBinding;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Adapter for Trend Intelligence cards.
 * Displays freshness status, platform, niche, personalized relevance score,
 * source attribution, and bookmark toggle.
 */
public class TrendAdapter extends RecyclerView.Adapter<TrendAdapter.TrendViewHolder> {

    public interface OnTrendClickListener {
        void onTrendClick(TrendEntity trend);
        void onBookmarkToggle(TrendEntity trend, boolean currentlySaved);
    }

    private final List<TrendEntity> items = new ArrayList<>();
    private final Set<Long> savedTrendIds = new HashSet<>();
    private final OnTrendClickListener listener;
    private CreatorDnaEntity creatorDna;
    private TrendRepository repository;

    public TrendAdapter(OnTrendClickListener listener) {
        this.listener = listener;
    }

    public void setRepository(TrendRepository repository) {
        this.repository = repository;
    }

    public void setCreatorDna(CreatorDnaEntity dna) {
        this.creatorDna = dna;
        notifyDataSetChanged();
    }

    public void setTrends(List<TrendEntity> trends) {
        items.clear();
        if (trends != null) {
            items.addAll(trends);
        }
        notifyDataSetChanged();
    }

    public void setSavedTrendIds(Set<Long> ids) {
        savedTrendIds.clear();
        if (ids != null) {
            savedTrendIds.addAll(ids);
        }
        notifyDataSetChanged();
    }

    public void updateBookmarkState(long trendId, boolean isSaved) {
        if (isSaved) {
            savedTrendIds.add(trendId);
        } else {
            savedTrendIds.remove(trendId);
        }
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId() == trendId) {
                notifyItemChanged(i);
                break;
            }
        }
    }

    @NonNull
    @Override
    public TrendViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTrendCardBinding binding = ItemTrendCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new TrendViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull TrendViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class TrendViewHolder extends RecyclerView.ViewHolder {
        private final ItemTrendCardBinding binding;

        TrendViewHolder(ItemTrendCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(TrendEntity trend) {
            Context context = itemView.getContext();

            // Topic and Why Trending
            binding.tvTrendTopic.setText(trend.getTopic());
            binding.tvWhyTrending.setText(trend.getWhyTrending() != null && !trend.getWhyTrending().isEmpty()
                    ? trend.getWhyTrending() : trend.getDescription());

            // Platform and Region
            binding.tvPlatformBadge.setText(trend.getPlatform() != null ? trend.getPlatform() : "All Platforms");
            binding.tvRegionBadge.setText(trend.getRegion() != null ? trend.getRegion() : "GLOBAL");

            // Niche and Format
            binding.tvNicheBadge.setText(trend.getNiche() != null ? trend.getNiche() : "General");
            binding.tvFormatBadge.setText(trend.getRecommendedFormat() != null ? trend.getRecommendedFormat() : "Short-form");

            // Freshness Badge & Color
            String freshness;
            if ("AI_SUGGESTION".equalsIgnoreCase(trend.getDataOrigin())) {
                freshness = "AI SUGGESTION";
            } else if (trend.isSample() || !"VERIFIED".equalsIgnoreCase(trend.getVerificationStatus())) {
                freshness = "SAMPLE DATA";
            } else {
                freshness = trend.getFreshnessStatus() != null ? trend.getFreshnessStatus().toUpperCase() : "UNKNOWN";
            }
            binding.tvFreshnessBadge.setText(freshness);
            applyFreshnessStyle(context, freshness);

            // Relevance Score
            int relevance = repository != null ? repository.calculateRelevanceScore(trend, creatorDna) : 50;
            binding.tvRelevanceChip.setText(relevance + "% Match");

            // Source and Updated Time
            String source;
            if ("AI_SUGGESTION".equalsIgnoreCase(trend.getDataOrigin())) {
                source = "Source: AI Idea Suggestion (Unverified)";
            } else if (trend.isSample() || !"VERIFIED".equalsIgnoreCase(trend.getVerificationStatus())) {
                source = "Source: Curated Development Sample";
            } else if (trend.getSourceName() != null && !trend.getSourceName().isEmpty()) {
                source = "Source: " + trend.getSourceName();
            } else {
                source = "Source: Public Observation";
            }
            binding.tvSourceAttribution.setText(source);

            long updatedTime = trend.getLastUpdatedTimestamp();
            if (trend.isSample() || !"VERIFIED".equalsIgnoreCase(trend.getVerificationStatus()) || updatedTime <= 0) {
                binding.tvUpdatedTime.setText("Freshness not verified (Sample)");
            } else {
                CharSequence relativeTime = DateUtils.getRelativeTimeSpanString(
                        updatedTime, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS,
                        DateUtils.FORMAT_ABBREV_RELATIVE);
                binding.tvUpdatedTime.setText(relativeTime);
            }

            // Bookmark State
            boolean isSaved = savedTrendIds.contains(trend.getId());
            if (isSaved) {
                binding.btnBookmark.setImageResource(R.drawable.ic_bookmark);
                binding.btnBookmark.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.primary_light)));
            } else {
                binding.btnBookmark.setImageResource(R.drawable.ic_bookmark_border);
                binding.btnBookmark.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.text_secondary)));
            }

            // Click Handlers
            binding.cardTrend.setOnClickListener(v -> {
                if (listener != null) listener.onTrendClick(trend);
            });

            binding.btnBookmark.setOnClickListener(v -> {
                if (listener != null) listener.onBookmarkToggle(trend, isSaved);
            });
        }

        private void applyFreshnessStyle(Context context, String freshness) {
            int textColor;
            switch (freshness) {
                case "EMERGING":
                    textColor = ContextCompat.getColor(context, R.color.accent_cyan);
                    break;
                case "RISING":
                    textColor = ContextCompat.getColor(context, R.color.primary_light);
                    break;
                case "ACTIVE":
                    textColor = ContextCompat.getColor(context, R.color.accent_green);
                    break;
                case "COOLING":
                    textColor = ContextCompat.getColor(context, R.color.warning);
                    break;
                case "AI SUGGESTION":
                    textColor = ContextCompat.getColor(context, R.color.primary_light);
                    break;
                case "HISTORICAL":
                default:
                    textColor = ContextCompat.getColor(context, R.color.text_muted);
                    break;
            }
            binding.tvFreshnessBadge.setTextColor(textColor);
        }
    }
}
