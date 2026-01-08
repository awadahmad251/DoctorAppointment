package com.doctorappointment.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.doctorappointment.R;
import com.doctorappointment.database.DatabaseHelper;
import com.doctorappointment.models.Doctor;
import com.doctorappointment.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class DoctorDetailActivity extends AppCompatActivity {

    private ImageView btnBack, btnFavorite, imgDoctor;
    private TextView tvDoctorName, tvSpecialization, tvPatients, tvExperience, tvRating, tvAbout, tvReviews;
    private MaterialButton btnBookAppointment;
    private ChipGroup chipGroupDays, chipGroupTimes;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private Doctor doctor;
    private int doctorId;
    private boolean isFavorite = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_detail);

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

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh favorite status
        if (doctor != null) {
            int userId = sessionManager.getUserId();
            isFavorite = dbHelper.isFavorite(userId, doctorId);
            updateFavoriteIcon();
        }
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        btnFavorite = findViewById(R.id.btnFavorite);
        imgDoctor = findViewById(R.id.imgDoctor);
        tvDoctorName = findViewById(R.id.tvDoctorName);
        tvSpecialization = findViewById(R.id.tvSpecialization);
        tvPatients = findViewById(R.id.tvPatients);
        tvExperience = findViewById(R.id.tvExperience);
        tvRating = findViewById(R.id.tvRating);
        tvReviews = findViewById(R.id.tvReviews);
        tvAbout = findViewById(R.id.tvAbout);
        btnBookAppointment = findViewById(R.id.btnBookAppointment);
        chipGroupDays = findViewById(R.id.chipGroupDays);
        chipGroupTimes = findViewById(R.id.chipGroupTimes);
    }

    private void loadDoctorData() {
        doctor = dbHelper.getDoctorById(doctorId);
        if (doctor == null) {
            Toast.makeText(this, "Error: Doctor not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Check favorite status
        int userId = sessionManager.getUserId();
        isFavorite = dbHelper.isFavorite(userId, doctorId);

        // Set data to views
        tvDoctorName.setText(doctor.getName());
        tvSpecialization.setText(doctor.getSpecialization());
        tvRating.setText(String.valueOf(doctor.getRating()));
        tvExperience.setText(doctor.getExperience() + " Years");
        tvPatients.setText(doctor.getPatients() + "+");
        tvReviews.setText("(" + (doctor.getPatients() / 10) + " reviews)");
        tvAbout.setText(doctor.getAbout());

        updateFavoriteIcon();
        loadAvailableDays();
        loadAvailableTimes();
    }

    private void loadAvailableDays() {
        chipGroupDays.removeAllViews();
        String[] days = doctor.getAvailableDaysArray();
        
        // Generate next 7 days that match available days
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dayFormat = new SimpleDateFormat("EEE", Locale.getDefault());
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd", Locale.getDefault());
        
        int daysAdded = 0;
        int maxDays = 7;
        
        while (daysAdded < maxDays) {
            String dayName = dayFormat.format(calendar.getTime());
            
            for (String availableDay : days) {
                if (dayName.equalsIgnoreCase(availableDay.trim())) {
                    Chip chip = new Chip(this);
                    chip.setText(dayName + "\n" + dateFormat.format(calendar.getTime()));
                    chip.setCheckable(true);
                    chip.setChipBackgroundColorResource(R.color.card_background);
                    chip.setChipStrokeColorResource(R.color.primary);
                    chip.setChipStrokeWidth(2f);
                    chip.setTextColor(getResources().getColor(R.color.text_primary));
                    chip.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
                    chipGroupDays.addView(chip);
                    daysAdded++;
                    break;
                }
            }
            calendar.add(Calendar.DAY_OF_MONTH, 1);
            
            // Safety check
            if (calendar.get(Calendar.DAY_OF_YEAR) > Calendar.getInstance().get(Calendar.DAY_OF_YEAR) + 30) {
                break;
            }
        }
    }

    private void loadAvailableTimes() {
        chipGroupTimes.removeAllViews();
        String[] times = doctor.getAvailableTimesArray();

        for (String time : times) {
            Chip chip = new Chip(this);
            chip.setText(time);
            chip.setCheckable(true);
            chip.setChipBackgroundColorResource(R.color.card_background);
            chip.setChipStrokeColorResource(R.color.primary);
            chip.setChipStrokeWidth(2f);
            chip.setTextColor(getResources().getColor(R.color.text_primary));
            chipGroupTimes.addView(chip);
        }
    }

    private void updateFavoriteIcon() {
        btnFavorite.setImageResource(isFavorite 
            ? R.drawable.ic_heart 
            : R.drawable.ic_favorite_border);
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnFavorite.setOnClickListener(v -> {
            int userId = sessionManager.getUserId();
            if (isFavorite) {
                dbHelper.removeFavorite(userId, doctorId);
                isFavorite = false;
                Toast.makeText(this, "Removed from favorites", Toast.LENGTH_SHORT).show();
            } else {
                dbHelper.addFavorite(userId, doctorId);
                isFavorite = true;
                Toast.makeText(this, "Added to favorites", Toast.LENGTH_SHORT).show();
            }
            updateFavoriteIcon();
        });

        btnBookAppointment.setOnClickListener(v -> {
            Intent intent = new Intent(this, BookAppointmentActivity.class);
            intent.putExtra("doctor_id", doctorId);
            startActivity(intent);
        });
    }
}
