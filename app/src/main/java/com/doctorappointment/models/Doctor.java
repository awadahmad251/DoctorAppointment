package com.doctorappointment.models;

public class Doctor {
    private int id;
    private String name;
    private String specialization;
    private double rating;
    private int experience; // in years
    private String about;
    private int patients;
    private int imageResId;
    private boolean isFavorite;
    private String availableDays;
    private String availableTimes;

    public Doctor(int id, String name, String specialization, double rating, 
                  int experience, String about, int patients, int imageResId) {
        this.id = id;
        this.name = name;
        this.specialization = specialization;
        this.rating = rating;
        this.experience = experience;
        this.about = about;
        this.patients = patients;
        this.imageResId = imageResId;
        this.isFavorite = false;
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getSpecialization() { return specialization; }
    public double getRating() { return rating; }
    public int getExperience() { return experience; }
    public String getAbout() { return about; }
    public int getPatients() { return patients; }
    public int getImageResId() { return imageResId; }
    public boolean isFavorite() { return isFavorite; }
    public String getAvailableDays() { return availableDays; }
    public String getAvailableTimes() { return availableTimes; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
    public void setRating(double rating) { this.rating = rating; }
    public void setExperience(int experience) { this.experience = experience; }
    public void setAbout(String about) { this.about = about; }
    public void setPatients(int patients) { this.patients = patients; }
    public void setImageResId(int imageResId) { this.imageResId = imageResId; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }
    public void setAvailableDays(String availableDays) { this.availableDays = availableDays; }
    public void setAvailableTimes(String availableTimes) { this.availableTimes = availableTimes; }

    public String[] getAvailableDaysArray() {
        return availableDays != null ? availableDays.split(",") : new String[0];
    }

    public String[] getAvailableTimesArray() {
        return availableTimes != null ? availableTimes.split(",") : new String[0];
    }
}
