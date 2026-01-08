package com.doctorappointment.models;

public class Appointment {
    private int id;
    private int doctorId;
    private String doctorName;
    private String specialization;
    private String date;
    private String time;
    private String status; // upcoming, completed, cancelled
    private String patientName;
    private int imageResId;

    public Appointment(int id, int doctorId, String doctorName, String specialization,
                       String date, String time, String status, String patientName, int imageResId) {
        this.id = id;
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.specialization = specialization;
        this.date = date;
        this.time = time;
        this.status = status;
        this.patientName = patientName;
        this.imageResId = imageResId;
    }

    // Getters
    public int getId() { return id; }
    public int getDoctorId() { return doctorId; }
    public String getDoctorName() { return doctorName; }
    public String getSpecialization() { return specialization; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public String getStatus() { return status; }
    public String getPatientName() { return patientName; }
    public int getImageResId() { return imageResId; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setDoctorId(int doctorId) { this.doctorId = doctorId; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
    public void setDate(String date) { this.date = date; }
    public void setTime(String time) { this.time = time; }
    public void setStatus(String status) { this.status = status; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    public void setImageResId(int imageResId) { this.imageResId = imageResId; }
}
