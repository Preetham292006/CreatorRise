package com.example.creatorrise.ui.mentor;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.example.creatorrise.data.local.entity.AppointmentEntity;
import com.example.creatorrise.data.local.entity.MentorEntity;
import com.example.creatorrise.data.repository.MentorRepository;
import com.example.creatorrise.databinding.DialogBookAppointmentBinding;

public class BookAppointmentDialog extends Dialog {

    public interface OnAppointmentBookedListener {
        void onBooked(AppointmentEntity appointment);
    }

    private final long userId;
    private final MentorEntity mentor;
    private final String packageTitle;
    private final MentorRepository repository;
    private final OnAppointmentBookedListener listener;
    private DialogBookAppointmentBinding binding;

    public BookAppointmentDialog(@NonNull Context context, long userId, MentorEntity mentor,
                                 String packageTitle, MentorRepository repository,
                                 OnAppointmentBookedListener listener) {
        super(context);
        this.userId = userId;
        this.mentor = mentor;
        this.packageTitle = packageTitle != null ? packageTitle : "Single Consultation";
        this.repository = repository;
        this.listener = listener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        binding = DialogBookAppointmentBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (getWindow() != null) {
            getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        binding.tvDialogMentorName.setText(String.format("with %s (%s)", mentor.getName(), mentor.getNiche()));
        binding.tvSelectedPackage.setText(String.format(java.util.Locale.getDefault(), "Selected: %s (₹%,.0f)", packageTitle, mentor.getHourlyRateUsd()));

        binding.btnConfirmBooking.setOnClickListener(v -> attemptBooking());
    }

    private void attemptBooking() {
        binding.tvBookingError.setVisibility(View.GONE);

        long targetDate = System.currentTimeMillis() + 86400000L; // Tomorrow default
        if (binding.chipDate2.isChecked()) targetDate += 86400000L;
        else if (binding.chipDate3.isChecked()) targetDate += 86400000L * 2;

        String timeSlot = "10:00 AM - 11:00 AM";
        if (binding.chipSlot2pm.isChecked()) timeSlot = "02:00 PM - 03:00 PM";
        else if (binding.chipSlot5pm.isChecked()) timeSlot = "05:00 PM - 06:00 PM";
        else if (binding.chipSlot8pm.isChecked()) timeSlot = "08:00 PM - 09:00 PM";

        binding.btnConfirmBooking.setEnabled(false);

        repository.bookAppointment(userId, mentor.getId(), mentor.getName(), packageTitle, targetDate, timeSlot, new MentorRepository.BookingCallback() {
            @Override
            public void onSuccess(AppointmentEntity appointment) {
                com.example.creatorrise.util.HapticFeedbackManager.getInstance(getContext()).performSuccess(binding.btnConfirmBooking);
                Toast.makeText(getContext(), "Consultation Confirmed! Check your roadmap for session link.", Toast.LENGTH_LONG).show();
                if (listener != null) listener.onBooked(appointment);
                dismiss();
            }

            @Override
            public void onError(String message) {
                com.example.creatorrise.util.HapticFeedbackManager.getInstance(getContext()).performError(binding.btnConfirmBooking);
                binding.btnConfirmBooking.setEnabled(true);
                binding.tvBookingError.setText(message);
                binding.tvBookingError.setVisibility(View.VISIBLE);
            }
        });
    }
}
