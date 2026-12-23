package com.example.creatorrise.ui.mentor;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.creatorrise.data.local.entity.AppointmentEntity;
import com.example.creatorrise.databinding.ItemBookedAppointmentBinding;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BookedAppointmentAdapter extends RecyclerView.Adapter<BookedAppointmentAdapter.AppointmentViewHolder> {

    private List<AppointmentEntity> appointments = new ArrayList<>();
    private final float mentorRate;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault());

    public BookedAppointmentAdapter(float mentorRate) {
        this.mentorRate = mentorRate;
    }

    public void setAppointments(List<AppointmentEntity> appointments) {
        this.appointments = appointments != null ? appointments : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AppointmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemBookedAppointmentBinding binding = ItemBookedAppointmentBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new AppointmentViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull AppointmentViewHolder holder, int position) {
        holder.bind(appointments.get(position));
    }

    @Override
    public int getItemCount() {
        return appointments.size();
    }

    class AppointmentViewHolder extends RecyclerView.ViewHolder {
        private final ItemBookedAppointmentBinding binding;

        public AppointmentViewHolder(@NonNull ItemBookedAppointmentBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(AppointmentEntity item) {
            binding.tvBookedPackageTitle.setText(item.getPackageTitle());
            binding.tvBookingStatus.setText(item.getStatus());

            String dateStr = dateFormat.format(new Date(item.getDateScheduled()));
            binding.tvBookedTimeSlot.setText(String.format("Scheduled: %s • %s", dateStr, item.getTimeSlot()));
            binding.tvBookedFee.setText(String.format(Locale.getDefault(), "Fee: ₹%,.0f (Academic Demo)", mentorRate));
            binding.tvBookedMeetingLink.setText(String.format("Link: %s", item.getMeetingLink()));

            if (item.getSessionNotes() != null && !item.getSessionNotes().isEmpty()) {
                binding.tvBookedNotes.setText(item.getSessionNotes());
                binding.tvBookedNotes.setVisibility(android.view.View.VISIBLE);
            } else {
                binding.tvBookedNotes.setVisibility(android.view.View.GONE);
            }
        }
    }
}
