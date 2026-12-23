package com.example.creatorrise.ui.mentor;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.creatorrise.R;
import com.example.creatorrise.data.local.entity.MentorEntity;
import com.example.creatorrise.data.repository.MentorRepository;
import com.example.creatorrise.databinding.ActivityMentorDiscoveryBinding;

import java.util.List;

public class MentorDiscoveryActivity extends AppCompatActivity implements MentorAdapter.OnMentorClickListener {

    private ActivityMentorDiscoveryBinding binding;
    private MentorRepository mentorRepository;
    private MentorAdapter adapter;
    private String currentNicheFilter = "All Domains";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMentorDiscoveryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mentorRepository = new MentorRepository(this);

        initViews();
        setupFilters();
        loadMentors();
    }

    private void initViews() {
        binding.btnBack.setOnClickListener(v -> finish());

        adapter = new MentorAdapter(this);
        binding.rvMentors.setLayoutManager(new LinearLayoutManager(this));
        binding.rvMentors.setAdapter(adapter);
    }

    private void setupFilters() {
        binding.cgMentorNiches.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chip_all_mentors) {
                currentNicheFilter = "All Domains";
            } else if (id == R.id.chip_tech_mentors) {
                currentNicheFilter = "Technology";
            } else if (id == R.id.chip_comedy_mentors) {
                currentNicheFilter = "Comedy";
            } else if (id == R.id.chip_business_mentors) {
                currentNicheFilter = "Business";
            } else if (id == R.id.chip_edu_mentors) {
                currentNicheFilter = "Education";
            } else if (id == R.id.chip_vlog_mentors) {
                currentNicheFilter = "Vlogging";
            } else if (id == R.id.chip_food_mentors) {
                currentNicheFilter = "Food";
            }
            loadMentors();
        });
    }

    private void loadMentors() {
        mentorRepository.getMentors(currentNicheFilter, new MentorRepository.MentorsCallback() {
            @Override
            public void onLoaded(List<MentorEntity> mentors) {
                runOnUiThread(() -> adapter.setMentors(mentors));
            }
        });
    }

    @Override
    public void onMentorClick(MentorEntity mentor) {
        Intent intent = new Intent(this, MentorProfileActivity.class);
        intent.putExtra("mentor_id", mentor.getId());
        intent.putExtra("mentor_name", mentor.getName());
        startActivity(intent);
    }
}
