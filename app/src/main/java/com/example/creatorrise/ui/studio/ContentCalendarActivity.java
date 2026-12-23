package com.example.creatorrise.ui.studio;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.creatorrise.data.local.entity.ContentPlanEntity;
import com.example.creatorrise.data.repository.AuthRepository;
import com.example.creatorrise.data.repository.StudioRepository;
import com.example.creatorrise.databinding.ActivityContentCalendarBinding;
import com.example.creatorrise.databinding.DialogAddCalendarEntryBinding;

import java.util.ArrayList;
import java.util.List;

public class ContentCalendarActivity extends AppCompatActivity {

    private ActivityContentCalendarBinding binding;
    private StudioRepository studioRepository;
    private AuthRepository authRepository;
    private ContentCalendarAdapter adapter;
    private long userId;
    private List<ContentPlanEntity> allPlans = new ArrayList<>();
    private String currentFilter = "ALL";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityContentCalendarBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        studioRepository = new StudioRepository(this);
        authRepository = new AuthRepository(this);
        userId = authRepository.getSessionManager().getUserId();

        setupToolbar();
        setupRecyclerView();
        setupFilters();
        setupActions();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCalendarPlans();
    }

    private void setupToolbar() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        adapter = new ContentCalendarAdapter(new ContentCalendarAdapter.OnCalendarEntryActionListener() {
            @Override
            public void onOpenScript(ContentPlanEntity plan) {
                Intent intent = new Intent(ContentCalendarActivity.this, ScriptWriterActivity.class);
                intent.putExtra("plan_id", plan.getId());
                startActivity(intent);
            }

            @Override
            public void onChecklist(ContentPlanEntity plan) {
                PublishingChecklistDialog dialog = new PublishingChecklistDialog(
                        ContentCalendarActivity.this, plan, studioRepository, () -> loadCalendarPlans());
                dialog.show();
            }

            @Override
            public void onReschedule(ContentPlanEntity plan) {
                showRescheduleDialog(plan);
            }

            @Override
            public void onDelete(ContentPlanEntity plan) {
                new AlertDialog.Builder(ContentCalendarActivity.this)
                        .setTitle("Delete Content Plan")
                        .setMessage("Are you sure you want to delete '" + plan.getTitle() + "' from your content calendar?")
                        .setPositiveButton("Delete", (dialog, which) -> {
                            studioRepository.deletePlan(plan.getId(), userId, new StudioRepository.ActionCallback() {
                                @Override
                                public void onSuccess() {
                                    runOnUiThread(() -> {
                                        Toast.makeText(ContentCalendarActivity.this, "Deleted plan.", Toast.LENGTH_SHORT).show();
                                        loadCalendarPlans();
                                    });
                                }

                                @Override
                                public void onError(String message) {
                                    runOnUiThread(() -> Toast.makeText(ContentCalendarActivity.this, message, Toast.LENGTH_SHORT).show());
                                }
                            });
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });

        binding.rvCalendarEntries.setLayoutManager(new LinearLayoutManager(this));
        binding.rvCalendarEntries.setAdapter(adapter);
    }

    private void setupFilters() {
        binding.cgStatusFilters.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == binding.chipPlanned.getId()) currentFilter = "PLANNED";
            else if (checkedId == binding.chipInProgress.getId()) currentFilter = "IN_PROGRESS";
            else if (checkedId == binding.chipReady.getId()) currentFilter = "READY";
            else if (checkedId == binding.chipPublished.getId()) currentFilter = "PUBLISHED";
            else currentFilter = "ALL";

            applyFilter();
        });
    }

    private void setupActions() {
        binding.btnAddContentEntry.setOnClickListener(v -> showCreateEntryDialog());
    }

    private void loadCalendarPlans() {
        studioRepository.getPlans(userId, plans -> runOnUiThread(() -> {
            allPlans.clear();
            if (plans != null) {
                allPlans.addAll(plans);
            }
            applyFilter();
        }));
    }

    private void applyFilter() {
        List<ContentPlanEntity> filtered = new ArrayList<>();
        for (ContentPlanEntity p : allPlans) {
            if ("ALL".equals(currentFilter) || currentFilter.equalsIgnoreCase(p.getStatus())) {
                filtered.add(p);
            }
        }

        binding.tvCalendarStats.setText("Showing " + filtered.size() + " scheduled entries (" + currentFilter + ")");
        if (filtered.isEmpty()) {
            binding.tvEmptyCalendar.setVisibility(View.VISIBLE);
        } else {
            binding.tvEmptyCalendar.setVisibility(View.GONE);
        }
        adapter.setItems(filtered);
    }

    private void showCreateEntryDialog() {
        DialogAddCalendarEntryBinding dBinding = DialogAddCalendarEntryBinding.inflate(LayoutInflater.from(this));

        new AlertDialog.Builder(this)
                .setView(dBinding.getRoot())
                .setPositiveButton("Schedule", (dialog, which) -> {
                    String title = dBinding.etDialogTitle.getText().toString().trim();
                    if (title.isEmpty()) {
                        Toast.makeText(this, "Title cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String platform = dBinding.etDialogPlatform.getText().toString().trim();
                    String format = dBinding.etDialogFormat.getText().toString().trim();
                    String notes = dBinding.etDialogNotes.getText().toString().trim();
                    int days = 3;
                    try {
                        days = Integer.parseInt(dBinding.etDialogDays.getText().toString().trim());
                    } catch (NumberFormatException ignored) {}

                    long scheduledMs = System.currentTimeMillis() + (days * 86400000L);

                    ContentPlanEntity newPlan = new ContentPlanEntity(
                            userId, title, platform, format, "Content Creation",
                            "", "", "", "", notes, "PLANNED",
                            scheduledMs, 0, System.currentTimeMillis()
                    );

                    studioRepository.savePlan(newPlan, new StudioRepository.ActionCallback() {
                        @Override
                        public void onSuccess() {
                            runOnUiThread(() -> {
                                Toast.makeText(ContentCalendarActivity.this, "Scheduled successfully!", Toast.LENGTH_SHORT).show();
                                loadCalendarPlans();
                            });
                        }

                        @Override
                        public void onError(String message) {
                            runOnUiThread(() -> Toast.makeText(ContentCalendarActivity.this, message, Toast.LENGTH_SHORT).show());
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showRescheduleDialog(ContentPlanEntity plan) {
        String[] options = {"In 1 Day (Tomorrow)", "In 3 Days", "In 1 Week", "In 2 Weeks"};
        int[] days = {1, 3, 7, 14};

        new AlertDialog.Builder(this)
                .setTitle("Reschedule '" + plan.getTitle() + "'")
                .setItems(options, (dialog, which) -> {
                    long newDate = System.currentTimeMillis() + (days[which] * 86400000L);
                    studioRepository.reschedulePlan(plan.getId(), userId, newDate, new StudioRepository.ActionCallback() {
                        @Override
                        public void onSuccess() {
                            runOnUiThread(() -> {
                                Toast.makeText(ContentCalendarActivity.this, "Rescheduled for " + options[which], Toast.LENGTH_SHORT).show();
                                loadCalendarPlans();
                            });
                        }

                        @Override
                        public void onError(String message) {
                            runOnUiThread(() -> Toast.makeText(ContentCalendarActivity.this, message, Toast.LENGTH_SHORT).show());
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
