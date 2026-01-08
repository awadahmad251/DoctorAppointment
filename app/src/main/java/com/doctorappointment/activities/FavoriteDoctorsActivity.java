package com.doctorappointment.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.doctorappointment.R;
import com.doctorappointment.adapters.DoctorAdapter;
import com.doctorappointment.database.DatabaseHelper;
import com.doctorappointment.models.Doctor;
import com.doctorappointment.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class FavoriteDoctorsActivity extends AppCompatActivity implements DoctorAdapter.OnDoctorClickListener {

    private ImageView btnBack;
    private RecyclerView rvDoctors;
    private LinearLayout layoutEmpty;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private DoctorAdapter doctorAdapter;
    private List<Doctor> doctorList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorite_doctors);

        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);

        initViews();
        setupRecyclerView();
        loadFavoriteDoctors();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFavoriteDoctors();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        rvDoctors = findViewById(R.id.rvDoctors);
        layoutEmpty = findViewById(R.id.layoutEmpty);

        btnBack.setOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        doctorList = new ArrayList<>();
        doctorAdapter = new DoctorAdapter(this, doctorList, this);
        rvDoctors.setLayoutManager(new LinearLayoutManager(this));
        rvDoctors.setAdapter(doctorAdapter);
    }

    private void loadFavoriteDoctors() {
        int userId = sessionManager.getUserId();
        doctorList.clear();
        doctorList.addAll(dbHelper.getFavoriteDoctors(userId));
        doctorAdapter.notifyDataSetChanged();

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
        dbHelper.removeFavorite(userId, doctor.getId());
        doctorList.remove(position);
        doctorAdapter.notifyItemRemoved(position);
        
        if (doctorList.isEmpty()) {
            rvDoctors.setVisibility(View.GONE);
            layoutEmpty.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onBookClick(Doctor doctor) {
        Intent intent = new Intent(this, BookAppointmentActivity.class);
        intent.putExtra("doctor_id", doctor.getId());
        startActivity(intent);
    }
}
