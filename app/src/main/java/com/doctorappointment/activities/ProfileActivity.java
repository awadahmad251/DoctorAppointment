package com.doctorappointment.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.doctorappointment.R;
import com.doctorappointment.database.DatabaseHelper;
import com.doctorappointment.models.Appointment;
import com.doctorappointment.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;

public class ProfileActivity extends AppCompatActivity {

    private ImageView btnBack, imgProfile;
    private TextView tvUserName, tvUserEmail, tvTotalAppointments, tvCompletedAppointments;
    private TextInputLayout tilName, tilPhone;
    private TextInputEditText etName, etPhone;
    private MaterialButton btnSaveProfile, btnLogout;
    private LinearLayout layoutAppointments, layoutFavorites, layoutSettings;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);

        initViews();
        loadUserData();
        setupClickListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserData();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        imgProfile = findViewById(R.id.imgProfile);
        tvUserName = findViewById(R.id.tvUserName);
        tvUserEmail = findViewById(R.id.tvUserEmail);
        tvTotalAppointments = findViewById(R.id.tvTotalAppointments);
        tvCompletedAppointments = findViewById(R.id.tvCompletedAppointments);
        tilName = findViewById(R.id.tilName);
        tilPhone = findViewById(R.id.tilPhone);
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
        btnLogout = findViewById(R.id.btnLogout);
        layoutAppointments = findViewById(R.id.layoutAppointments);
        layoutFavorites = findViewById(R.id.layoutFavorites);
        layoutSettings = findViewById(R.id.layoutSettings);
    }

    private void loadUserData() {
        String userName = sessionManager.getUserName();
        String userEmail = sessionManager.getUserEmail();
        String userPhone = sessionManager.getUserPhone();

        tvUserName.setText(userName);
        tvUserEmail.setText(userEmail);
        etName.setText(userName);
        etPhone.setText(userPhone);

        // Load appointment stats
        int userId = sessionManager.getUserId();
        List<Appointment> allAppointments = dbHelper.getAppointmentsByUser(userId);
        List<Appointment> completedAppointments = dbHelper.getAppointmentsByStatus(userId, "completed");

        tvTotalAppointments.setText(String.valueOf(allAppointments.size()));
        tvCompletedAppointments.setText(String.valueOf(completedAppointments.size()));
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnSaveProfile.setOnClickListener(v -> saveProfile());

        btnLogout.setOnClickListener(v -> showLogoutConfirmation());

        layoutAppointments.setOnClickListener(v -> {
            startActivity(new Intent(this, ViewAppointmentsActivity.class));
        });

        layoutFavorites.setOnClickListener(v -> {
            startActivity(new Intent(this, FavoriteDoctorsActivity.class));
        });

        layoutSettings.setOnClickListener(v -> {
            Toast.makeText(this, "Settings coming soon!", Toast.LENGTH_SHORT).show();
        });
    }

    private void saveProfile() {
        tilName.setError(null);
        tilPhone.setError(null);

        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            tilName.setError("Name is required");
            etName.requestFocus();
            return;
        }

        if (name.length() < 2) {
            tilName.setError("Name must be at least 2 characters");
            etName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(phone)) {
            tilPhone.setError("Phone number is required");
            etPhone.requestFocus();
            return;
        }

        if (phone.length() < 10) {
            tilPhone.setError("Please enter a valid phone number");
            etPhone.requestFocus();
            return;
        }

        int userId = sessionManager.getUserId();
        boolean success = dbHelper.updateUser(userId, name, phone);

        if (success) {
            sessionManager.updateUserInfo(name, phone);
            tvUserName.setText(name);
            Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to update profile", Toast.LENGTH_SHORT).show();
        }
    }

    private void showLogoutConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    sessionManager.logout();
                    Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
