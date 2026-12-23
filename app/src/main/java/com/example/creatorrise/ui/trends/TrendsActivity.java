package com.example.creatorrise.ui.trends;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.creatorrise.R;
import com.example.creatorrise.data.local.DomainSeeder;
import com.example.creatorrise.data.local.entity.CreatorDnaEntity;
import com.example.creatorrise.data.local.entity.DomainEntity;
import com.example.creatorrise.data.local.entity.TrendEntity;
import com.example.creatorrise.data.repository.TrendRepository;
import com.example.creatorrise.databinding.ActivityTrendsBinding;
import com.example.creatorrise.util.SessionManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Authoritative Trend Intelligence Dashboard Activity for Milestone 1.6.
 * Features:
 * - Real-time verified trend discovery and exploration
 * - Creator DNA personalization and alignment banner
 * - Mode filters: Recommended, Trending Now, Rising, Recently Updated, Saved Trends
 * - Cross-platform filters (YouTube, Instagram, TikTok, Facebook)
 * - 32-domain niche selection filter and regional scoping
 * - Live search query filtering
 * - Instant bookmarking with multi-tenant tenant isolation
 */
public class TrendsActivity extends AppCompatActivity {

    private enum DisplayMode {
        RECOMMENDED,
        TRENDING_NOW,
        RISING,
        RECENT,
        SAVED,
        SAMPLES
    }

    private ActivityTrendsBinding binding;
    private TrendRepository repository;
    private SessionManager sessionManager;
    private TrendAdapter adapter;

    private DisplayMode currentMode = DisplayMode.RECOMMENDED;
    private String selectedPlatform = "All Platforms";
    private String selectedNiche = "All Niches";
    private String selectedRegion = "All Regions";
    private String searchQuery = "";

    private CreatorDnaEntity cachedDna = null;
    private List<TrendEntity> currentRawList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTrendsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new TrendRepository(this);
        sessionManager = new SessionManager(this);

        setupToolbar();
        setupRecyclerView();
        setupSpinners();
        setupModeChips();
        setupPlatformChips();
        setupSearch();
        setupResetButton();

        loadCreatorDnaAndSavedTrends();
        loadCurrentModeTrends();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh saved trend bookmarks when returning from detail view
        long userId = sessionManager.getUserId();
        if (userId > 0) {
            repository.getSavedTrendIds(userId, ids -> {
                if (adapter != null) {
                    adapter.setSavedTrendIds(ids);
                }
            });
        }
    }

    private void setupToolbar() {
        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnRefresh.setOnClickListener(v -> {
            binding.progressBar.setVisibility(View.VISIBLE);
            repository.syncTrendsFromRemote(null, null, null, null, null, new TrendRepository.SyncCallback() {
                @Override
                public void onSyncSuccess(int newRecords, int updatedRecords) {
                    Toast.makeText(TrendsActivity.this, "Sync complete (" + newRecords + " new, " + updatedRecords + " updated)", Toast.LENGTH_SHORT).show();
                    loadCreatorDnaAndSavedTrends();
                    loadCurrentModeTrends();
                }

                @Override
                public void onSyncOffline(String fallbackMessage) {
                    Toast.makeText(TrendsActivity.this, fallbackMessage, Toast.LENGTH_SHORT).show();
                    loadCreatorDnaAndSavedTrends();
                    loadCurrentModeTrends();
                }

                @Override
                public void onError(String message) {
                    Toast.makeText(TrendsActivity.this, message, Toast.LENGTH_SHORT).show();
                    loadCreatorDnaAndSavedTrends();
                    loadCurrentModeTrends();
                }
            });
        });
    }

    private void setupRecyclerView() {
        adapter = new TrendAdapter(new TrendAdapter.OnTrendClickListener() {
            @Override
            public void onTrendClick(TrendEntity trend) {
                if (trend == null) return;
                Intent intent = new Intent(TrendsActivity.this, TrendDetailActivity.class);
                intent.putExtra(TrendDetailActivity.EXTRA_TREND_ID, trend.getId());
                startActivity(intent);
            }

            @Override
            public void onBookmarkToggle(TrendEntity trend, boolean currentlySaved) {
                if (trend == null) return;
                long userId = sessionManager.getUserId();
                if (userId <= 0) {
                    Toast.makeText(TrendsActivity.this, "Please log in to save trends", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (currentlySaved) {
                    repository.unsaveTrend(userId, trend.getId(), new TrendRepository.ActionCallback() {
                        @Override
                        public void onSuccess() {
                            com.example.creatorrise.util.HapticFeedbackManager.getInstance(TrendsActivity.this).performSelection(null);
                            adapter.updateBookmarkState(trend.getId(), false);
                            if (currentMode == DisplayMode.SAVED) {
                                loadCurrentModeTrends();
                            }
                        }

                        @Override
                        public void onError(String message) {
                            Toast.makeText(TrendsActivity.this, message, Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    repository.saveTrend(userId, trend.getId(), new TrendRepository.ActionCallback() {
                        @Override
                        public void onSuccess() {
                            com.example.creatorrise.util.HapticFeedbackManager.getInstance(TrendsActivity.this).performSuccess(null);
                            adapter.updateBookmarkState(trend.getId(), true);
                        }

                        @Override
                        public void onError(String message) {
                            Toast.makeText(TrendsActivity.this, message, Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }
        });

        adapter.setRepository(repository);
        binding.rvTrends.setLayoutManager(new LinearLayoutManager(this));
        binding.rvTrends.setAdapter(adapter);
    }

    private void setupSpinners() {
        // 1. Niche Spinner: "All Niches" + 32 Domains
        List<String> niches = new ArrayList<>();
        niches.add("All Niches");
        List<DomainEntity> domainEntities = DomainSeeder.getInitial32Domains();
        for (DomainEntity d : domainEntities) {
            niches.add(d.getName());
        }

        ArrayAdapter<String> nicheAdapter = new ArrayAdapter<>(
                this, R.layout.item_spinner_text, niches);
        nicheAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        binding.spinnerNiche.setAdapter(nicheAdapter);
        binding.spinnerNiche.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedNiche = niches.get(position);
                applyFiltersAndDisplay();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // 2. Region Spinner
        List<String> regions = new ArrayList<>();
        regions.add("All Regions");
        regions.add("India (IN)");
        regions.add("Global");
        regions.add("United States (US)");

        ArrayAdapter<String> regionAdapter = new ArrayAdapter<>(
                this, R.layout.item_spinner_text, regions);
        regionAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        binding.spinnerRegion.setAdapter(regionAdapter);
        binding.spinnerRegion.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedRegion = regions.get(position);
                applyFiltersAndDisplay();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupModeChips() {
        binding.cgModes.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int checkedId = checkedIds.get(0);
            if (checkedId == R.id.chip_mode_recommended) {
                currentMode = DisplayMode.RECOMMENDED;
            } else if (checkedId == R.id.chip_mode_trending) {
                currentMode = DisplayMode.TRENDING_NOW;
            } else if (checkedId == R.id.chip_mode_rising) {
                currentMode = DisplayMode.RISING;
            } else if (checkedId == R.id.chip_mode_recent) {
                currentMode = DisplayMode.RECENT;
            } else if (checkedId == R.id.chip_mode_saved) {
                currentMode = DisplayMode.SAVED;
            } else if (checkedId == R.id.chip_mode_samples) {
                currentMode = DisplayMode.SAMPLES;
            }
            loadCurrentModeTrends();
        });
    }

    private void setupPlatformChips() {
        binding.cgPlatforms.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                selectedPlatform = "All Platforms";
            } else {
                int checkedId = checkedIds.get(0);
                if (checkedId == R.id.chip_platform_all) {
                    selectedPlatform = "All Platforms";
                } else if (checkedId == R.id.chip_platform_youtube) {
                    selectedPlatform = "YouTube";
                } else if (checkedId == R.id.chip_platform_instagram) {
                    selectedPlatform = "Instagram";
                } else if (checkedId == R.id.chip_platform_tiktok) {
                    selectedPlatform = "TikTok";
                } else if (checkedId == R.id.chip_platform_facebook) {
                    selectedPlatform = "Facebook";
                }
            }
            applyFiltersAndDisplay();
        });
    }

    private void setupSearch() {
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s != null ? s.toString().trim() : "";
                binding.btnClearSearch.setVisibility(searchQuery.isEmpty() ? View.GONE : View.VISIBLE);
                applyFiltersAndDisplay();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.btnClearSearch.setOnClickListener(v -> binding.etSearch.setText(""));
    }

    private void setupResetButton() {
        View.OnClickListener resetAction = v -> {
            binding.etSearch.setText("");
            binding.chipPlatformAll.setChecked(true);
            selectedPlatform = "All Platforms";
            binding.spinnerNiche.setSelection(0);
            selectedNiche = "All Niches";
            binding.spinnerRegion.setSelection(0);
            selectedRegion = "All Regions";
            applyFiltersAndDisplay();
        };

        binding.btnResetFilters.setOnClickListener(resetAction);
        binding.tvResetFilters.setOnClickListener(resetAction);
        binding.btnExploreSamples.setOnClickListener(v -> binding.chipModeSamples.setChecked(true));
    }

    private void loadCreatorDnaAndSavedTrends() {
        long userId = sessionManager.getUserId();
        if (userId <= 0) {
            binding.tvDnaTitle.setText("Standard Trend Discovery");
            binding.tvDnaDetails.setText("Sign in to calibrate trends to your niche and platforms.");
            return;
        }

        repository.getCreatorDna(userId, dna -> {
            cachedDna = dna;
            if (dna != null) {
                String niche = (dna.getPrimaryDomain() != null && !dna.getPrimaryDomain().isEmpty())
                        ? dna.getPrimaryDomain() : "All Niches";
                String platform = (dna.getSelectedPlatforms() != null && !dna.getSelectedPlatforms().isEmpty())
                        ? dna.getSelectedPlatforms() : "All Platforms";
                String level = (dna.getExperienceLevel() != null && !dna.getExperienceLevel().isEmpty())
                        ? dna.getExperienceLevel() : "Creator";

                binding.tvDnaTitle.setText("Calibrated to Your Creator DNA");
                binding.tvDnaDetails.setText(String.format("%s • %s • %s", niche, platform, level));
                adapter.setCreatorDna(dna);
            } else {
                binding.tvDnaTitle.setText("Standard Trend Discovery");
                binding.tvDnaDetails.setText("Complete your Creator DNA assessment for customized relevance ranking.");
            }
        });

        repository.getSavedTrendIds(userId, ids -> adapter.setSavedTrendIds(ids));
    }

    private void loadCurrentModeTrends() {
        binding.progressBar.setVisibility(View.VISIBLE);
        long userId = sessionManager.getUserId();

        TrendRepository.TrendsCallback callback = new TrendRepository.TrendsCallback() {
            @Override
            public void onLoaded(List<TrendEntity> trends) {
                binding.progressBar.setVisibility(View.GONE);
                currentRawList = trends != null ? new ArrayList<>(trends) : new ArrayList<>();
                applyFiltersAndDisplay();
            }

            @Override
            public void onError(String message) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(TrendsActivity.this, "Error loading trends: " + message, Toast.LENGTH_SHORT).show();
            }
        };

        switch (currentMode) {
            case RECOMMENDED:
                repository.getRecommendedTrends(userId, callback);
                break;
            case TRENDING_NOW:
                repository.getTrendingNow(callback);
                break;
            case RISING:
                repository.getRisingTrends(callback);
                break;
            case RECENT:
                repository.getRecentlyUpdatedTrends(30, callback);
                break;
            case SAVED:
                repository.getSavedTrends(userId, callback);
                break;
            case SAMPLES:
                repository.getSampleTrends(callback);
                break;
        }
    }

    private void applyFiltersAndDisplay() {
        List<TrendEntity> filtered = new ArrayList<>();

        for (TrendEntity t : currentRawList) {
            if (t == null) continue;

            // 1. Platform filter
            if (!selectedPlatform.equalsIgnoreCase("All Platforms") && !selectedPlatform.equalsIgnoreCase("All")) {
                String plat = t.getPlatform() != null ? t.getPlatform().toLowerCase() : "";
                if (!plat.contains(selectedPlatform.toLowerCase()) && !plat.equalsIgnoreCase("all platforms")) {
                    continue;
                }
            }

            // 2. Niche filter
            if (!selectedNiche.equalsIgnoreCase("All Niches") && !selectedNiche.equalsIgnoreCase("All")) {
                String n = t.getNiche() != null ? t.getNiche().toLowerCase() : "";
                if (!n.contains(selectedNiche.toLowerCase()) && !selectedNiche.toLowerCase().contains(n)) {
                    continue;
                }
            }

            // 3. Region filter
            if (!selectedRegion.equalsIgnoreCase("All Regions") && !selectedRegion.equalsIgnoreCase("All")) {
                String regCode = "GLOBAL";
                if (selectedRegion.contains("India") || selectedRegion.contains("IN")) regCode = "IN";
                else if (selectedRegion.contains("United States") || selectedRegion.contains("US")) regCode = "US";

                String tRegion = t.getRegion() != null ? t.getRegion().toUpperCase() : "GLOBAL";
                if (!tRegion.equals("GLOBAL") && !tRegion.equals(regCode)) {
                    continue;
                }
            }

            // 4. Search query
            if (!searchQuery.isEmpty()) {
                String q = searchQuery.toLowerCase();
                boolean match = false;
                if (t.getTopic() != null && t.getTopic().toLowerCase().contains(q)) match = true;
                if (t.getNiche() != null && t.getNiche().toLowerCase().contains(q)) match = true;
                if (t.getCategory() != null && t.getCategory().toLowerCase().contains(q)) match = true;
                if (t.getDescription() != null && t.getDescription().toLowerCase().contains(q)) match = true;
                if (t.getSuggestedTitle() != null && t.getSuggestedTitle().toLowerCase().contains(q)) match = true;
                if (t.getEvidenceSummary() != null && t.getEvidenceSummary().toLowerCase().contains(q)) match = true;
                if (!match) continue;
            }

            filtered.add(t);
        }

        // Show/hide reset filter prompt if non-default filters are active
        boolean hasActiveFilter = !selectedPlatform.equalsIgnoreCase("All Platforms")
                || !selectedNiche.equalsIgnoreCase("All Niches")
                || !selectedRegion.equalsIgnoreCase("All Regions")
                || !searchQuery.isEmpty();
        binding.tvResetFilters.setVisibility(hasActiveFilter ? View.VISIBLE : View.GONE);

        // Update counts
        if (currentMode == DisplayMode.SAMPLES) {
            binding.tvResultsCount.setText(String.format("Showing %d sample %s (for development and testing)",
                    filtered.size(), filtered.size() == 1 ? "record" : "records"));
        } else {
            binding.tvResultsCount.setText(String.format("Showing %d verified %s",
                    filtered.size(), filtered.size() == 1 ? "opportunity" : "opportunities"));
        }

        // Update list or empty state
        if (filtered.isEmpty()) {
            binding.rvTrends.setVisibility(View.GONE);
            binding.layoutEmptyState.setVisibility(View.VISIBLE);
            if (currentMode == DisplayMode.SAVED) {
                binding.tvEmptyTitle.setText("No Saved Trends Yet");
                binding.tvEmptySubtitle.setText("Tap the bookmark icon on any trend card to save it for quick reference.");
                binding.btnExploreSamples.setVisibility(View.GONE);
                binding.btnResetFilters.setVisibility(View.GONE);
            } else if (currentRawList.isEmpty() && currentMode != DisplayMode.SAMPLES) {
                binding.tvEmptyTitle.setText("No Verified Live Trends Available");
                binding.tvEmptySubtitle.setText("Live trend telemetry is not yet connected to an active backend. You can explore curated development examples under the 'Sample Data' tab.");
                binding.btnExploreSamples.setVisibility(View.VISIBLE);
                binding.btnResetFilters.setVisibility(View.GONE);
            } else {
                binding.tvEmptyTitle.setText("No Matching Trends Found");
                binding.tvEmptySubtitle.setText("Try adjusting your platform, niche, or search filters.");
                binding.btnExploreSamples.setVisibility(View.GONE);
                binding.btnResetFilters.setVisibility(View.VISIBLE);
            }
        } else {
            binding.layoutEmptyState.setVisibility(View.GONE);
            binding.rvTrends.setVisibility(View.VISIBLE);
            adapter.setTrends(filtered);
        }
    }
}