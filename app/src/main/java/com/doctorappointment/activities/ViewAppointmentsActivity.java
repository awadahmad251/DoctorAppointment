package com.doctorappointment.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.doctorappointment.R;
import com.doctorappointment.adapters.AppointmentAdapter;
import com.doctorappointment.database.DatabaseHelper;
import com.doctorappointment.models.Appointment;
import com.doctorappointment.utils.SessionManager;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

public class ViewAppointmentsActivity extends AppCompatActivity implements AppointmentAdapter.OnAppointmentActionListener {

    private ImageView btnBack;
    private TabLayout tabLayout;
    private RecyclerView rvAppointments;
    private LinearLayout layoutEmpty;
    private TextView tvEmptyMessage;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private AppointmentAdapter adapter;
    private List<Appointment> appointmentList;
    private String currentFilter = "upcoming";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_appointments);

        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);

        initViews();
        setupTabs();
        setupRecyclerView();
        
        // Check if a filter was passed
        String filter = getIntent().getStringExtra("filter");
        if (filter != null) {
            currentFilter = filter;
            selectTab(filter);
        }
        
        loadAppointments();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAppointments();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        tabLayout = findViewById(R.id.tabLayout);
        rvAppointments = findViewById(R.id.rvAppointments);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        tvEmptyMessage = findViewById(R.id.tvEmptyMessage);

        btnBack.setOnClickListener(v -> finish());
    }

    private void setupTabs() {
        tabLayout.addTab(tabLayout.newTab().setText("Upcoming"));
        tabLayout.addTab(tabLayout.newTab().setText("Completed"));
        tabLayout.addTab(tabLayout.newTab().setText("Cancelled"));

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                switch (tab.getPosition()) {
                    case 0:
                        currentFilter = "upcoming";
                        break;
                    case 1:
                        currentFilter = "completed";
                        break;
                    case 2:
                        currentFilter = "cancelled";
                        break;
                }
                loadAppointments();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void selectTab(String filter) {
        int tabIndex = 0;
        switch (filter) {
            case "upcoming":
                tabIndex = 0;
                break;
            case "completed":
                tabIndex = 1;
                break;
            case "cancelled":
                tabIndex = 2;
                break;
        }
        TabLayout.Tab tab = tabLayout.getTabAt(tabIndex);
        if (tab != null) {
            tab.select();
        }
    }

    private void setupRecyclerView() {
        appointmentList = new ArrayList<>();
        adapter = new AppointmentAdapter(this, appointmentList, this);
        rvAppointments.setLayoutManager(new LinearLayoutManager(this));
        rvAppointments.setAdapter(adapter);
    }

    private void loadAppointments() {
        int userId = sessionManager.getUserId();
        appointmentList.clear();
        appointmentList.addAll(dbHelper.getAppointmentsByStatus(userId, currentFilter));
        adapter.notifyDataSetChanged();

        if (appointmentList.isEmpty()) {
            rvAppointments.setVisibility(View.GONE);
            layoutEmpty.setVisibility(View.VISIBLE);
            
            switch (currentFilter) {
                case "upcoming":
                    tvEmptyMessage.setText("No upcoming appointments.\nBook an appointment with a doctor!");
                    break;
                case "completed":
                    tvEmptyMessage.setText("No completed appointments yet.");
                    break;
                case "cancelled":
                    tvEmptyMessage.setText("No cancelled appointments.");
                    break;
            }
        } else {
            rvAppointments.setVisibility(View.VISIBLE);
            layoutEmpty.setVisibility(View.GONE);
        }
    }

    @Override
    public void onCancelAppointment(Appointment appointment, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Cancel Appointment")
                .setMessage("Are you sure you want to cancel this appointment with " + appointment.getDoctorName() + "?")
                .setPositiveButton("Yes, Cancel", (dialog, which) -> {
                    boolean success = dbHelper.updateAppointmentStatus(appointment.getId(), "cancelled");
                    if (success) {
                        Toast.makeText(this, "Appointment cancelled", Toast.LENGTH_SHORT).show();
                        loadAppointments();
                    } else {
                        Toast.makeText(this, "Failed to cancel appointment", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("No", null)
                .show();
    }

    @Override
    public void onCompleteAppointment(Appointment appointment, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Mark as Completed")
                .setMessage("Mark this appointment with " + appointment.getDoctorName() + " as completed?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    boolean success = dbHelper.updateAppointmentStatus(appointment.getId(), "completed");
                    if (success) {
                        Toast.makeText(this, "Appointment marked as completed", Toast.LENGTH_SHORT).show();
                        loadAppointments();
                    } else {
                        Toast.makeText(this, "Failed to update appointment", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("No", null)
                .show();
    }

    @Override
    public void onRescheduleAppointment(Appointment appointment, int position) {
        // Navigate to booking screen for the same doctor
        android.content.Intent intent = new android.content.Intent(this, BookAppointmentActivity.class);
        intent.putExtra("doctor_id", appointment.getDoctorId());
        intent.putExtra("reschedule_appointment_id", appointment.getId());
        startActivity(intent);
    }
}