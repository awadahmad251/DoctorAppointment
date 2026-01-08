package com.doctorappointment.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.doctorappointment.R;
import com.doctorappointment.adapters.DoctorAdapter;
import com.doctorappointment.database.DatabaseHelper;
import com.doctorappointment.models.Appointment;
import com.doctorappointment.models.Doctor;
import com.doctorappointment.utils.SessionManager;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class MainActivity extends AppCompatActivity implements DoctorAdapter.OnDoctorClickListener {

    private TextView tvUserName, tvUpcomingCount, tvCompletedCount, tvViewAll;
    private RecyclerView rvDoctors;
    private ImageView ivProfile;
    private MaterialCardView cardSearch, cardUpcoming, cardCompleted;
    private LinearLayout categoryGeneral, categoryDentist, categoryEye, categoryHeart;
    private LinearLayout navHome, navAppointments, navFavorites, navProfile;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private DoctorAdapter doctorAdapter;
    private List<Doctor> doctorList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);

        initViews();
        setupRecyclerView();
        setupClickListeners();
        loadUserData();
        loadDoctors();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserData();
        loadDoctors();
    }

    private void initViews() {
        tvUserName = findViewById(R.id.tvUserName);
        tvUpcomingCount = findViewById(R.id.tvUpcomingCount);
        tvCompletedCount = findViewById(R.id.tvCompletedCount);
        tvViewAll = findViewById(R.id.tvViewAll);
        rvDoctors = findViewById(R.id.rvDoctors);
        ivProfile = findViewById(R.id.ivProfile);
        cardSearch = findViewById(R.id.cardSearch);
        cardUpcoming = findViewById(R.id.cardUpcoming);
        cardCompleted = findViewById(R.id.cardCompleted);

        // Categories
        categoryGeneral = findViewById(R.id.categoryGeneral);
        categoryDentist = findViewById(R.id.categoryDentist);
        categoryEye = findViewById(R.id.categoryEye);
        categoryHeart = findViewById(R.id.categoryHeart);

        // Bottom Navigation
        navHome = findViewById(R.id.navHome);
        navAppointments = findViewById(R.id.navAppointments);
        navFavorites = findViewById(R.id.navFavorites);
        navProfile = findViewById(R.id.navProfile);
    }

    private void setupRecyclerView() {
        rvDoctors.setLayoutManager(new LinearLayoutManager(this));
        doctorList = dbHelper.getAllDoctors();
        doctorAdapter = new DoctorAdapter(this, doctorList, this);
        rvDoctors.setAdapter(doctorAdapter);
    }

    private void setupClickListeners() {
        // Search
        cardSearch.setOnClickListener(v -> {
            startActivity(new Intent(this, SearchDoctorActivity.class));
        });

        // View all doctors
        tvViewAll.setOnClickListener(v -> {
            startActivity(new Intent(this, SearchDoctorActivity.class));
        });

        // Upcoming appointments card
        cardUpcoming.setOnClickListener(v -> {
            Intent intent = new Intent(this, ViewAppointmentsActivity.class);
            intent.putExtra("filter", "upcoming");
            startActivity(intent);
        });

        // Completed appointments card
        cardCompleted.setOnClickListener(v -> {
            Intent intent = new Intent(this, ViewAppointmentsActivity.class);
            intent.putExtra("filter", "completed");
            startActivity(intent);
        });

        // Category clicks
        categoryGeneral.setOnClickListener(v -> openCategorySearch("General Physician"));
        categoryDentist.setOnClickListener(v -> openCategorySearch("Dentist"));
        categoryEye.setOnClickListener(v -> openCategorySearch("Ophthalmologist"));
        categoryHeart.setOnClickListener(v -> openCategorySearch("Cardiologist"));

        // Bottom Navigation
        navHome.setOnClickListener(v -> {
            // Already on home
        });

        navAppointments.setOnClickListener(v -> {
            startActivity(new Intent(this, ViewAppointmentsActivity.class));
        });

        navFavorites.setOnClickListener(v -> {
            startActivity(new Intent(this, FavoriteDoctorsActivity.class));
        });

        navProfile.setOnClickListener(v -> {
            startActivity(new Intent(this, ProfileActivity.class));
        });

        ivProfile.setOnClickListener(v -> {
            startActivity(new Intent(this, ProfileActivity.class));
        });
    }

    private void openCategorySearch(String category) {
        Intent intent = new Intent(this, SearchDoctorActivity.class);
        intent.putExtra("category", category);
        startActivity(intent);
    }

    private void loadUserData() {
        String userName = sessionManager.getUserName();
        tvUserName.setText("Hello, " + (userName.isEmpty() ? "User" : userName.split(" ")[0]) + "!");

        // Load appointment counts
        int userId = sessionManager.getUserId();
        List<Appointment> upcomingAppointments = dbHelper.getAppointmentsByStatus(userId, "upcoming");
        List<Appointment> completedAppointments = dbHelper.getAppointmentsByStatus(userId, "completed");

        tvUpcomingCount.setText(String.valueOf(upcomingAppointments.size()));
        tvCompletedCount.setText(String.valueOf(completedAppointments.size()));
    }

    private void loadDoctors() {
        doctorList.clear();
        doctorList.addAll(dbHelper.getAllDoctors());
        
        // Set favorite status for each doctor
        int userId = sessionManager.getUserId();
        for (Doctor doctor : doctorList) {
            doctor.setFavorite(dbHelper.isFavorite(userId, doctor.getId()));
        }
        
        doctorAdapter.notifyDataSetChanged();
    }

    @Override
    public void onDoctorClick(Doctor doctor) {
        Intent intent = new Intent(this, DoctorDetailActivity.class);
        intent.putExtra("doctor_id", doctor.getId());
        startActivity(intent);
    }

    @Override
    public void onFavoriteClick(Doctor doctor, int position) {
        int userId = sessionManager.getUserId();
        if (doctor.isFavorite()) {
            dbHelper.removeFavorite(userId, doctor.getId());
            doctor.setFavorite(false);
        } else {
            dbHelper.addFavorite(userId, doctor.getId());
            doctor.setFavorite(true);
        }
        doctorAdapter.notifyItemChanged(position);
    }

    @Override
    public void onBookClick(Doctor doctor) {
        Intent intent = new Intent(this, BookAppointmentActivity.class);
        intent.putExtra("doctor_id", doctor.getId());
        startActivity(intent);
    }
}