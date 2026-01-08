package com.doctorappointment.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.doctorappointment.R;
import com.doctorappointment.database.DatabaseHelper;
import com.doctorappointment.models.Doctor;
import com.doctorappointment.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class BookAppointmentActivity extends AppCompatActivity {

    private ImageView btnBack, imgDoctor;
    private TextView tvDoctorName, tvSpecialization, tvSelectedDate, tvRating;
    private MaterialButton btnSelectDate, btnConfirmBooking;
    private ChipGroup chipGroupTimeSlots;
    private LinearLayout layoutSelectedDate;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private Doctor doctor;
    private String selectedDate = null;
    private String selectedTime = null;
    private int doctorId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_appointment);

        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);

        doctorId = getIntent().getIntExtra("doctor_id", -1);
        if (doctorId == -1) {
            Toast.makeText(this, "Error: Doctor not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        loadDoctorData();
        setupClickListeners();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        imgDoctor = findViewById(R.id.imgDoctor);
        tvDoctorName = findViewById(R.id.tvDoctorName);
        tvSpecialization = findViewById(R.id.tvSpecialization);
        tvSelectedDate = findViewById(R.id.tvSelectedDate);
        tvRating = findViewById(R.id.tvRating);
        btnSelectDate = findViewById(R.id.btnSelectDate);
        btnConfirmBooking = findViewById(R.id.btnConfirmBooking);
        chipGroupTimeSlots = findViewById(R.id.chipGroupTimeSlots);
        layoutSelectedDate = findViewById(R.id.layoutSelectedDate);
    }

    private void loadDoctorData() {
        doctor = dbHelper.getDoctorById(doctorId);
        if (doctor == null) {
            Toast.makeText(this, "Error: Doctor not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvDoctorName.setText(doctor.getName());
        tvSpecialization.setText(doctor.getSpecialization());
        tvRating.setText(String.valueOf(doctor.getRating()));

        // Load available time slots
        loadTimeSlots();
    }

    private void loadTimeSlots() {
        chipGroupTimeSlots.removeAllViews();
        String[] times = doctor.getAvailableTimesArray();

        for (String time : times) {
            Chip chip = new Chip(this);
            chip.setText(time);
            chip.setCheckable(true);
            chip.setClickable(true);
            chip.setChipBackgroundColorResource(R.color.card_background);
            chip.setChipStrokeColorResource(R.color.primary);
            chip.setChipStrokeWidth(2f);
            chip.setTextColor(getResources().getColor(R.color.text_primary));
            chip.setCheckedIconVisible(false);
            
            chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    selectedTime = time;
                    chip.setChipBackgroundColorResource(R.color.primary);
                    chip.setTextColor(getResources().getColor(R.color.text_white));
                } else {
                    chip.setChipBackgroundColorResource(R.color.card_background);
                    chip.setTextColor(getResources().getColor(R.color.text_primary));
                }
            });
            
            chipGroupTimeSlots.addView(chip);
        }
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnSelectDate.setOnClickListener(v -> showDatePicker());

        btnConfirmBooking.setOnClickListener(v -> confirmBooking());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        
        // Get available days
        String[] availableDays = doctor.getAvailableDaysArray();
        List<Integer> availableDayNumbers = new ArrayList<>();
        for (String day : availableDays) {
            switch (day.trim()) {
                case "Sun": availableDayNumbers.add(Calendar.SUNDAY); break;
                case "Mon": availableDayNumbers.add(Calendar.MONDAY); break;
                case "Tue": availableDayNumbers.add(Calendar.TUESDAY); break;
                case "Wed": availableDayNumbers.add(Calendar.WEDNESDAY); break;
                case "Thu": availableDayNumbers.add(Calendar.THURSDAY); break;
                case "Fri": availableDayNumbers.add(Calendar.FRIDAY); break;
                case "Sat": availableDayNumbers.add(Calendar.SATURDAY); break;
            }
        }

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Calendar selectedCal = Calendar.getInstance();
                    selectedCal.set(year, month, dayOfMonth);
                    
                    SimpleDateFormat sdf = new SimpleDateFormat("EEEE, MMM dd, yyyy", Locale.getDefault());
                    selectedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(selectedCal.getTime());
                    
                    tvSelectedDate.setText(sdf.format(selectedCal.getTime()));
                    layoutSelectedDate.setVisibility(View.VISIBLE);
                    
                    // Refresh time slots for selected date
                    updateTimeSlotsForDate();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        // Set min date to today
        datePickerDialog.getDatePicker().setMinDate(calendar.getTimeInMillis());
        
        // Set max date to 30 days from now
        calendar.add(Calendar.DAY_OF_MONTH, 30);
        datePickerDialog.getDatePicker().setMaxDate(calendar.getTimeInMillis());

        datePickerDialog.show();
    }

    private void updateTimeSlotsForDate() {
        if (selectedDate == null) return;
        
        chipGroupTimeSlots.removeAllViews();
        String[] times = doctor.getAvailableTimesArray();

        for (String time : times) {
            // Check if slot is already booked
            boolean isBooked = dbHelper.isTimeSlotBooked(doctorId, selectedDate, time);
            
            Chip chip = new Chip(this);
            chip.setText(time);
            chip.setCheckable(!isBooked);
            chip.setClickable(!isBooked);
            
            if (isBooked) {
                chip.setChipBackgroundColorResource(R.color.divider);
                chip.setTextColor(getResources().getColor(R.color.text_hint));
                chip.setText(time + " (Booked)");
            } else {
                chip.setChipBackgroundColorResource(R.color.card_background);
                chip.setChipStrokeColorResource(R.color.primary);
                chip.setChipStrokeWidth(2f);
                chip.setTextColor(getResources().getColor(R.color.text_primary));
                chip.setCheckedIconVisible(false);
                
                chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    if (isChecked) {
                        selectedTime = time;
                        chip.setChipBackgroundColorResource(R.color.primary);
                        chip.setTextColor(getResources().getColor(R.color.text_white));
                    } else {
                        chip.setChipBackgroundColorResource(R.color.card_background);
                        chip.setTextColor(getResources().getColor(R.color.text_primary));
                    }
                });
            }
            
            chipGroupTimeSlots.addView(chip);
        }
    }

    private void confirmBooking() {
        if (selectedDate == null) {
            Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedTime == null) {
            Toast.makeText(this, "Please select a time slot", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show confirmation dialog
        showConfirmationDialog();
    }

    private void showConfirmationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_confirm_booking, null);
        builder.setView(dialogView);

        TextView tvDialogDoctorName = dialogView.findViewById(R.id.tvDialogDoctorName);
        TextView tvDialogSpecialization = dialogView.findViewById(R.id.tvDialogSpecialization);
        TextView tvDialogDate = dialogView.findViewById(R.id.tvDialogDate);
        TextView tvDialogTime = dialogView.findViewById(R.id.tvDialogTime);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btnCancel);
        MaterialButton btnConfirm = dialogView.findViewById(R.id.btnConfirm);

        tvDialogDoctorName.setText(doctor.getName());
        tvDialogSpecialization.setText(doctor.getSpecialization());
        tvDialogDate.setText(tvSelectedDate.getText());
        tvDialogTime.setText(selectedTime);

        AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnConfirm.setOnClickListener(v -> {
            // Book the appointment
            int userId = sessionManager.getUserId();
            String patientName = sessionManager.getUserName();

            long result = dbHelper.bookAppointment(
                    userId,
                    doctorId,
                    doctor.getName(),
                    doctor.getSpecialization(),
                    selectedDate,
                    selectedTime,
                    patientName,
                    doctor.getImageResId()
            );

            if (result > 0) {
                dialog.dismiss();
                showSuccessDialog();
            } else {
                Toast.makeText(this, "Failed to book appointment. Please try again.", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    private void showSuccessDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_booking_success, null);
        builder.setView(dialogView);
        builder.setCancelable(false);

        MaterialButton btnDone = dialogView.findViewById(R.id.btnDone);
        TextView tvBackHome = dialogView.findViewById(R.id.tvBackHome);

        AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        btnDone.setOnClickListener(v -> {
            dialog.dismiss();
            finish();
            startActivity(new android.content.Intent(this, ViewAppointmentsActivity.class));
        });

        tvBackHome.setOnClickListener(v -> {
            dialog.dismiss();
            finish();
        });

        dialog.show();
    }
}