package com.example.creatorrise.ui.mentor;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.creatorrise.data.local.entity.AppointmentEntity;
import com.example.creatorrise.data.local.entity.MentorEntity;
import com.example.creatorrise.data.local.entity.MentorshipPackageEntity;
import com.example.creatorrise.data.repository.AuthRepository;
import com.example.creatorrise.data.repository.MentorRepository;
import com.example.creatorrise.databinding.ActivityMentorProfileBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;
import java.util.Locale;

public class MentorProfileActivity extends AppCompatActivity implements MentorshipPackageAdapter.OnPackageSelectedListener {

    private ActivityMentorProfileBinding binding;
    private MentorRepository mentorRepository;
    private AuthRepository authRepository;
    private MentorshipPackageAdapter packageAdapter;
    private BookedAppointmentAdapter bookingHistoryAdapter;
    private MentorEntity currentMentor;
    private long mentorId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMentorProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mentorId = getIntent().getLongExtra("mentor_id", -1);
        if (mentorId == -1) {
            Toast.makeText(this, "Mentor not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        mentorRepository = new MentorRepository(this);
        authRepository = new AuthRepository(this);

        initViews();
        loadMentorProfile();
    }

    private void initViews() {
        binding.btnBack.setOnClickListener(v -> finish());

        packageAdapter = new MentorshipPackageAdapter(this);
        binding.rvMentorPackages.setLayoutManager(new LinearLayoutManager(this));
        binding.rvMentorPackages.setAdapter(packageAdapter);

        binding.rvBookedAppointments.setLayoutManager(new LinearLayoutManager(this));

        binding.btnBookSingleSession.setOnClickListener(v -> {
            if (currentMentor != null) {
                openBookingDialog("1-Hour Strategy Consultation");
            }
        });
    }

    private void loadMentorProfile() {
        mentorRepository.getMentorDetail(mentorId, detail -> {
            if (detail == null || detail.mentor == null) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Mentor record not found", Toast.LENGTH_SHORT).show();
                    finish();
                });
                return;
            }

            currentMentor = detail.mentor;

            runOnUiThread(() -> {
                binding.tvMentorProfileName.setText(currentMentor.getName());
                binding.tvMentorProfilePlatform.setText(String.format("%s • %s", currentMentor.getPrimaryPlatform(), currentMentor.getHandle()));
                binding.tvMentorProfileRating.setText(String.format("⭐ %.1f (%d consultations)", currentMentor.getRating(), currentMentor.getReviewCount()));
                binding.tvMentorProfileBio.setText(currentMentor.getBio());
                binding.tvMentorProfileSpecializations.setText(currentMentor.getSpecializations());
                binding.tvMentorProfileRate.setText(String.format(Locale.getDefault(), "₹%,.0f / hr", currentMentor.getHourlyRateUsd()));
                binding.btnBookSingleSession.setText(String.format(Locale.getDefault(), "Book 1-on-1 Call (₹%,.0f)", currentMentor.getHourlyRateUsd()));
                binding.ivVerified.setVisibility(currentMentor.isVerified() ? View.VISIBLE : View.GONE);

                if (detail.packages != null && !detail.packages.isEmpty()) {
                    binding.rvMentorPackages.setVisibility(View.VISIBLE);
                    binding.tvNoPackages.setVisibility(View.GONE);
                    packageAdapter.setPackages(detail.packages);
                } else {
                    binding.rvMentorPackages.setVisibility(View.GONE);
                    binding.tvNoPackages.setVisibility(View.VISIBLE);
                }

                bookingHistoryAdapter = new BookedAppointmentAdapter(currentMentor.getHourlyRateUsd());
                binding.rvBookedAppointments.setAdapter(bookingHistoryAdapter);
                loadBookingHistory();
            });
        });
    }

    private void loadBookingHistory() {
        long userId = authRepository.getSessionManager().getUserId();
        mentorRepository.getUserAppointmentsForMentor(userId, mentorId, appointments -> {
            runOnUiThread(() -> {
                if (appointments != null && !appointments.isEmpty()) {
                    binding.rvBookedAppointments.setVisibility(View.VISIBLE);
                    binding.tvNoBookedAppointments.setVisibility(View.GONE);
                    bookingHistoryAdapter.setAppointments(appointments);
                } else {
                    binding.rvBookedAppointments.setVisibility(View.GONE);
                    binding.tvNoBookedAppointments.setVisibility(View.VISIBLE);
                }
            });
        });
    }

    @Override
    public void onSelect(MentorshipPackageEntity packageEntity) {
        if (currentMentor != null) {
            openBookingDialog(packageEntity.getTitle());
        }
    }

    private void openBookingDialog(String sessionTitle) {
        long userId = authRepository.getSessionManager().getUserId();
        BookAppointmentDialog dialog = new BookAppointmentDialog(
                this, userId, currentMentor, sessionTitle, mentorRepository, appointment -> {
            loadBookingHistory();
            showBookingConfirmationDialog(appointment);
        });
        dialog.show();
    }

    private void showBookingConfirmationDialog(AppointmentEntity appointment) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Consultation Reserved! 🎉")
                .setMessage(String.format(Locale.getDefault(),
                        "Your session has been successfully confirmed.\n\n" +
                        "• Mentor: %s (%s)\n" +
                        "• Package: %s\n" +
                        "• Scheduled Slot: %s\n" +
                        "• Amount: ₹%,.0f (Demonstration Booking)\n" +
                        "• Session Link: %s\n\n" +
                        "The booking is recorded in your profile session history below.",
                        currentMentor.getName(), currentMentor.getNiche(),
                        appointment.getPackageTitle(),
                        appointment.getTimeSlot(),
                        currentMentor.getHourlyRateUsd(),
                        appointment.getMeetingLink()))
                .setPositiveButton("View in History", (d, w) -> d.dismiss())
                .show();
    }
}
