package com.example.creatorrise.ui.coach;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.creatorrise.R;
import com.example.creatorrise.data.local.entity.CoachActionPlanEntity;
import com.example.creatorrise.data.repository.AICoachRepository;
import com.example.creatorrise.databinding.ActivityCoachActionPlanBinding;
import com.example.creatorrise.util.SessionManager;

import java.util.Calendar;
import java.util.List;

public class CoachActionPlanActivity extends AppCompatActivity {

    private ActivityCoachActionPlanBinding binding;
    private AICoachRepository coachRepository;
    private SessionManager sessionManager;
    private CoachActionPlanAdapter adapter;
    private long userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCoachActionPlanBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);
        userId = sessionManager.getUserId();
        coachRepository = new AICoachRepository(this, sessionManager);

        setupViews();
        setupRecyclerView();
        loadActionPlans();
    }

    private void setupViews() {
        binding.btnActionBack.setOnClickListener(v -> finish());
        binding.btnAddTask.setOnClickListener(v -> showAddTaskDialog());
    }

    private void setupRecyclerView() {
        adapter = new CoachActionPlanAdapter(new CoachActionPlanAdapter.OnActionPlanClickListener() {
            @Override
            public void onToggleCompleted(CoachActionPlanEntity plan) {
                coachRepository.toggleActionPlanCompleted(userId, plan.getId(), new AICoachRepository.ActionPlanCallback() {
                    @Override
                    public void onSuccess(CoachActionPlanEntity actionPlan) {
                        loadActionPlans();
                    }

                    @Override
                    public void onError(String error) {
                        Toast.makeText(CoachActionPlanActivity.this, error, Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onReschedule(CoachActionPlanEntity plan) {
                showDatePickerForPlan(plan);
            }

            @Override
            public void onDelete(CoachActionPlanEntity plan) {
                showDeleteConfirmDialog(plan);
            }
        });

        binding.rvActionPlans.setLayoutManager(new LinearLayoutManager(this));
        binding.rvActionPlans.setAdapter(adapter);
    }

    private void loadActionPlans() {
        coachRepository.getActionPlans(userId, new AICoachRepository.ActionPlansCallback() {
            @Override
            public void onLoaded(List<CoachActionPlanEntity> actionPlans) {
                adapter.setPlans(actionPlans);

                if (actionPlans == null || actionPlans.isEmpty()) {
                    binding.tvEmptyTasks.setVisibility(View.VISIBLE);
                    binding.progressTasks.setProgress(0);
                    binding.tvProgressPercent.setText("0%");
                    binding.tvProgressSummary.setText("0 tasks planned this week");
                } else {
                    binding.tvEmptyTasks.setVisibility(View.GONE);
                    int total = actionPlans.size();
                    int completed = 0;
                    for (CoachActionPlanEntity p : actionPlans) {
                        if (p.isCompleted()) completed++;
                    }
                    int pct = (completed * 100) / total;
                    binding.progressTasks.setProgress(pct);
                    binding.tvProgressPercent.setText(pct + "%");
                    binding.tvProgressSummary.setText(String.format("%d of %d tasks completed this week", completed, total));
                }
            }

            @Override
            public void onError(String error) {
                Toast.makeText(CoachActionPlanActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddTaskDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_action_plan, null);
        EditText etTitle = dialogView.findViewById(R.id.et_task_title);
        EditText etDesc = dialogView.findViewById(R.id.et_task_description);
        EditText etMinutes = dialogView.findViewById(R.id.et_task_minutes);
        Spinner spPriority = dialogView.findViewById(R.id.sp_task_priority);
        EditText etOutcome = dialogView.findViewById(R.id.et_task_outcome);

        ArrayAdapter<String> priorityAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"HIGH", "MEDIUM", "LOW"});
        spPriority.setAdapter(priorityAdapter);
        spPriority.setSelection(1); // MEDIUM

        new AlertDialog.Builder(this)
                .setTitle("Create Action Task")
                .setView(dialogView)
                .setPositiveButton("Add", (dialog, which) -> {
                    String title = etTitle.getText().toString().trim();
                    String desc = etDesc.getText().toString().trim();
                    String minStr = etMinutes.getText().toString().trim();
                    int minutes = 15;
                    if (!TextUtils.isEmpty(minStr)) {
                        try { minutes = Integer.parseInt(minStr); } catch (Exception ignored) {}
                    }
                    String priority = spPriority.getSelectedItem().toString();
                    String outcome = etOutcome.getText().toString().trim();

                    if (!TextUtils.isEmpty(title)) {
                        coachRepository.createActionPlan(userId, title, desc, minutes, priority, outcome,
                                System.currentTimeMillis(), new AICoachRepository.ActionPlanCallback() {
                                    @Override
                                    public void onSuccess(CoachActionPlanEntity actionPlan) {
                                        Toast.makeText(CoachActionPlanActivity.this, "Task created", Toast.LENGTH_SHORT).show();
                                        loadActionPlans();
                                    }

                                    @Override
                                    public void onError(String error) {
                                        Toast.makeText(CoachActionPlanActivity.this, error, Toast.LENGTH_SHORT).show();
                                    }
                                });
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showDatePickerForPlan(CoachActionPlanEntity plan) {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            Calendar chosen = Calendar.getInstance();
            chosen.set(year, month, dayOfMonth, 9, 0, 0);
            coachRepository.rescheduleActionPlan(userId, plan.getId(), chosen.getTimeInMillis(), new AICoachRepository.SimpleCallback() {
                @Override
                public void onSuccess() {
                    Toast.makeText(CoachActionPlanActivity.this, "Task rescheduled", Toast.LENGTH_SHORT).show();
                    loadActionPlans();
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(CoachActionPlanActivity.this, error, Toast.LENGTH_SHORT).show();
                }
            });
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showDeleteConfirmDialog(CoachActionPlanEntity plan) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Task?")
                .setMessage("Remove '" + plan.getTitle() + "' from your action plans?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    coachRepository.deleteActionPlan(userId, plan.getId(), new AICoachRepository.SimpleCallback() {
                        @Override
                        public void onSuccess() {
                            Toast.makeText(CoachActionPlanActivity.this, "Task removed", Toast.LENGTH_SHORT).show();
                            loadActionPlans();
                        }

                        @Override
                        public void onError(String error) {
                            Toast.makeText(CoachActionPlanActivity.this, error, Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
