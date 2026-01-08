package com.doctorappointment.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.doctorappointment.R;
import com.doctorappointment.models.Appointment;
import com.google.android.material.button.MaterialButton;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;

public class AppointmentAdapter extends RecyclerView.Adapter<AppointmentAdapter.AppointmentViewHolder> {

    private Context context;
    private List<Appointment> appointmentList;
    private OnAppointmentActionListener listener;

    public interface OnAppointmentActionListener {
        void onCancelAppointment(Appointment appointment, int position);
        void onCompleteAppointment(Appointment appointment, int position);
        void onRescheduleAppointment(Appointment appointment, int position);
    }

    public AppointmentAdapter(Context context, List<Appointment> appointmentList, OnAppointmentActionListener listener) {
        this.context = context;
        this.appointmentList = appointmentList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AppointmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_appointment, parent, false);
        return new AppointmentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AppointmentViewHolder holder, int position) {
        Appointment appointment = appointmentList.get(position);
        holder.bind(appointment, position);
    }

    @Override
    public int getItemCount() {
        return appointmentList.size();
    }

    class AppointmentViewHolder extends RecyclerView.ViewHolder {
        CircleImageView imgDoctor;
        TextView tvDoctorName, tvSpecialization, tvStatus, tvDate, tvTime;
        MaterialButton btnCancel, btnComplete, btnReschedule;
        LinearLayout layoutActions;

        AppointmentViewHolder(@NonNull View itemView) {
            super(itemView);
            imgDoctor = itemView.findViewById(R.id.imgDoctor);
            tvDoctorName = itemView.findViewById(R.id.tvDoctorName);
            tvSpecialization = itemView.findViewById(R.id.tvSpecialization);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvTime = itemView.findViewById(R.id.tvTime);
            btnCancel = itemView.findViewById(R.id.btnCancel);
            btnComplete = itemView.findViewById(R.id.btnComplete);
            btnReschedule = itemView.findViewById(R.id.btnReschedule);
            layoutActions = itemView.findViewById(R.id.layoutActions);
        }

        void bind(Appointment appointment, int position) {
            tvDoctorName.setText(appointment.getDoctorName());
            tvSpecialization.setText(appointment.getSpecialization());
            
            // Format date
            String formattedDate = formatDate(appointment.getDate());
            tvDate.setText(formattedDate);
            tvTime.setText(appointment.getTime());
            
            tvStatus.setText(capitalize(appointment.getStatus()));

            // Set default profile image
            imgDoctor.setImageResource(R.drawable.ic_profile_placeholder);

            // Set status appearance and show/hide buttons based on status
            switch (appointment.getStatus()) {
                case "upcoming":
                    tvStatus.setBackgroundResource(R.drawable.bg_status_upcoming);
                    tvStatus.setTextColor(context.getResources().getColor(R.color.primary));
                    layoutActions.setVisibility(View.VISIBLE);
                    btnCancel.setVisibility(View.VISIBLE);
                    btnComplete.setVisibility(View.VISIBLE);
                    btnReschedule.setVisibility(View.VISIBLE);
                    break;
                case "completed":
                    tvStatus.setBackgroundResource(R.drawable.bg_status_completed);
                    tvStatus.setTextColor(context.getResources().getColor(R.color.success));
                    layoutActions.setVisibility(View.GONE);
                    break;
                case "cancelled":
                    tvStatus.setBackgroundResource(R.drawable.bg_status_cancelled);
                    tvStatus.setTextColor(context.getResources().getColor(R.color.error));
                    layoutActions.setVisibility(View.GONE);
                    break;
            }

            // Click listeners
            btnCancel.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCancelAppointment(appointment, position);
                }
            });

            btnComplete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCompleteAppointment(appointment, position);
                }
            });

            btnReschedule.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onRescheduleAppointment(appointment, position);
                }
            });
        }

        private String formatDate(String dateString) {
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                SimpleDateFormat outputFormat = new SimpleDateFormat("EEE, MMM dd, yyyy", Locale.getDefault());
                Date date = inputFormat.parse(dateString);
                return outputFormat.format(date);
            } catch (ParseException e) {
                return dateString;
            }
        }

        private String capitalize(String str) {
            if (str == null || str.isEmpty()) return str;
            return str.substring(0, 1).toUpperCase() + str.substring(1);
        }
    }
}
