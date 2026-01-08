package com.doctorappointment.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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
import com.doctorappointment.models.Doctor;
import com.doctorappointment.utils.SessionManager;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class SearchDoctorActivity extends AppCompatActivity implements DoctorAdapter.OnDoctorClickListener {

    private ImageView btnBack;
    private TextInputEditText etSearch;
    private ChipGroup chipGroupCategories;
    private RecyclerView rvDoctors;
    private LinearLayout layoutEmpty;
    private TextView tvResultCount;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private DoctorAdapter doctorAdapter;
    private List<Doctor> doctorList;
    private List<Doctor> allDoctors;
    private String selectedCategory = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_doctor);

        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);

        initViews();
        setupRecyclerView();
        setupSearchListener();
        setupCategoryChips();
        loadAllDoctors();

        // Check if category was passed
        String category = getIntent().getStringExtra("category");
        if (category != null) {
            filterByCategory(category);
        }
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        etSearch = findViewById(R.id.etSearch);
        chipGroupCategories = findViewById(R.id.chipGroupCategories);
        rvDoctors = findViewById(R.id.rvDoctors);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        tvResultCount = findViewById(R.id.tvResultCount);

        btnBack.setOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        doctorList = new ArrayList<>();
        allDoctors = new ArrayList<>();
        doctorAdapter = new DoctorAdapter(this, doctorList, this);
        rvDoctors.setLayoutManager(new LinearLayoutManager(this));
        rvDoctors.setAdapter(doctorAdapter);
    }

    private void setupSearchListener() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterDoctors(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupCategoryChips() {
        String[] categories = {"All", "General Physician", "Cardiologist", "Dermatologist", 
                              "Dentist", "Ophthalmologist", "Pediatrician", "Orthopedic", "ENT Specialist"};

        for (String category : categories) {
            Chip chip = new Chip(this);
            chip.setText(category);
            chip.setCheckable(true);
            chip.setChipBackgroundColorResource(R.color.card_background);
            chip.setChipStrokeColorResource(R.color.primary);
            chip.setChipStrokeWidth(1f);
            chip.setTextColor(getResources().getColor(R.color.text_primary));
            
            if (category.equals("All")) {
                chip.setChecked(true);
            }

            chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    if (category.equals("All")) {
                        selectedCategory = null;
                        loadAllDoctors();
                    } else {
                        selectedCategory = category;
                        filterByCategory(category);
                    }
                }
            });

            chipGroupCategories.addView(chip);
        }
    }

    private void loadAllDoctors() {
        allDoctors.clear();
        allDoctors.addAll(dbHelper.getAllDoctors());
        
        // Set favorite status
        int userId = sessionManager.getUserId();
        for (Doctor doctor : allDoctors) {
            doctor.setFavorite(dbHelper.isFavorite(userId, doctor.getId()));
        }

        doctorList.clear();
        doctorList.addAll(allDoctors);
        doctorAdapter.notifyDataSetChanged();
        updateResultCount();
    }

    private void filterByCategory(String category) {
        doctorList.clear();
        
        for (Doctor doctor : allDoctors) {
            if (doctor.getSpecialization().equalsIgnoreCase(category)) {
                doctorList.add(doctor);
            }
        }

        if (doctorList.isEmpty()) {
            // Try partial match
            for (Doctor doctor : allDoctors) {
                if (doctor.getSpecialization().toLowerCase().contains(category.toLowerCase())) {
                    doctorList.add(doctor);
                }
            }
        }

        doctorAdapter.notifyDataSetChanged();
        updateResultCount();
    }

    private void filterDoctors(String query) {
        doctorList.clear();

        if (query.isEmpty()) {
            if (selectedCategory != null) {
                filterByCategory(selectedCategory);
            } else {
                doctorList.addAll(allDoctors);
            }
        } else {
            List<Doctor> sourceList = selectedCategory != null ? 
                    getDoctorsByCategory(selectedCategory) : allDoctors;
            
            for (Doctor doctor : sourceList) {
                if (doctor.getName().toLowerCase().contains(query.toLowerCase()) ||
                    doctor.getSpecialization().toLowerCase().contains(query.toLowerCase())) {
                    doctorList.add(doctor);
                }
            }
        }

        doctorAdapter.notifyDataSetChanged();
        updateResultCount();
    }

    private List<Doctor> getDoctorsByCategory(String category) {
        List<Doctor> filtered = new ArrayList<>();
        for (Doctor doctor : allDoctors) {
            if (doctor.getSpecialization().equalsIgnoreCase(category) ||
                doctor.getSpecialization().toLowerCase().contains(category.toLowerCase())) {
                filtered.add(doctor);
            }
        }
        return filtered;
    }

    private void updateResultCount() {
        tvResultCount.setText(doctorList.size() + " doctors found");
        
        if (doctorList.isEmpty()) {
            rvDoctors.setVisibility(View.GONE);
            layoutEmpty.setVisibility(View.VISIBLE);
        } else {
            rvDoctors.setVisibility(View.VISIBLE);
            layoutEmpty.setVisibility(View.GONE);
        }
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
