package com.doctorappointment.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.doctorappointment.models.Appointment;
import com.doctorappointment.models.Doctor;
import com.doctorappointment.models.User;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "DoctorAppointment.db";
    private static final int DATABASE_VERSION = 1;

    // User Table
    private static final String TABLE_USERS = "users";
    private static final String COL_USER_ID = "user_id";
    private static final String COL_USER_NAME = "name";
    private static final String COL_USER_EMAIL = "email";
    private static final String COL_USER_PASSWORD = "password";
    private static final String COL_USER_PHONE = "phone";

    // Doctor Table
    private static final String TABLE_DOCTORS = "doctors";
    private static final String COL_DOCTOR_ID = "doctor_id";
    private static final String COL_DOCTOR_NAME = "name";
    private static final String COL_DOCTOR_SPECIALIZATION = "specialization";
    private static final String COL_DOCTOR_RATING = "rating";
    private static final String COL_DOCTOR_EXPERIENCE = "experience";
    private static final String COL_DOCTOR_ABOUT = "about";
    private static final String COL_DOCTOR_PATIENTS = "patients";
    private static final String COL_DOCTOR_IMAGE = "image_res_id";
    private static final String COL_DOCTOR_AVAILABLE_DAYS = "available_days";
    private static final String COL_DOCTOR_AVAILABLE_TIMES = "available_times";

    // Appointment Table
    private static final String TABLE_APPOINTMENTS = "appointments";
    private static final String COL_APPOINTMENT_ID = "appointment_id";
    private static final String COL_APPOINTMENT_USER_ID = "user_id";
    private static final String COL_APPOINTMENT_DOCTOR_ID = "doctor_id";
    private static final String COL_APPOINTMENT_DOCTOR_NAME = "doctor_name";
    private static final String COL_APPOINTMENT_SPECIALIZATION = "specialization";
    private static final String COL_APPOINTMENT_DATE = "date";
    private static final String COL_APPOINTMENT_TIME = "time";
    private static final String COL_APPOINTMENT_STATUS = "status";
    private static final String COL_APPOINTMENT_PATIENT_NAME = "patient_name";
    private static final String COL_APPOINTMENT_IMAGE = "image_res_id";

    // Favorites Table
    private static final String TABLE_FAVORITES = "favorites";
    private static final String COL_FAV_ID = "fav_id";
    private static final String COL_FAV_USER_ID = "user_id";
    private static final String COL_FAV_DOCTOR_ID = "doctor_id";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Users Table
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USER_NAME + " TEXT NOT NULL, " +
                COL_USER_EMAIL + " TEXT UNIQUE NOT NULL, " +
                COL_USER_PASSWORD + " TEXT NOT NULL, " +
                COL_USER_PHONE + " TEXT)";
        db.execSQL(createUsersTable);

        // Create Doctors Table
        String createDoctorsTable = "CREATE TABLE " + TABLE_DOCTORS + " (" +
                COL_DOCTOR_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_DOCTOR_NAME + " TEXT NOT NULL, " +
                COL_DOCTOR_SPECIALIZATION + " TEXT NOT NULL, " +
                COL_DOCTOR_RATING + " REAL, " +
                COL_DOCTOR_EXPERIENCE + " INTEGER, " +
                COL_DOCTOR_ABOUT + " TEXT, " +
                COL_DOCTOR_PATIENTS + " INTEGER, " +
                COL_DOCTOR_IMAGE + " INTEGER, " +
                COL_DOCTOR_AVAILABLE_DAYS + " TEXT, " +
                COL_DOCTOR_AVAILABLE_TIMES + " TEXT)";
        db.execSQL(createDoctorsTable);

        // Create Appointments Table
        String createAppointmentsTable = "CREATE TABLE " + TABLE_APPOINTMENTS + " (" +
                COL_APPOINTMENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_APPOINTMENT_USER_ID + " INTEGER NOT NULL, " +
                COL_APPOINTMENT_DOCTOR_ID + " INTEGER NOT NULL, " +
                COL_APPOINTMENT_DOCTOR_NAME + " TEXT NOT NULL, " +
                COL_APPOINTMENT_SPECIALIZATION + " TEXT, " +
                COL_APPOINTMENT_DATE + " TEXT NOT NULL, " +
                COL_APPOINTMENT_TIME + " TEXT NOT NULL, " +
                COL_APPOINTMENT_STATUS + " TEXT DEFAULT 'upcoming', " +
                COL_APPOINTMENT_PATIENT_NAME + " TEXT, " +
                COL_APPOINTMENT_IMAGE + " INTEGER, " +
                "FOREIGN KEY(" + COL_APPOINTMENT_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COL_USER_ID + "), " +
                "FOREIGN KEY(" + COL_APPOINTMENT_DOCTOR_ID + ") REFERENCES " + TABLE_DOCTORS + "(" + COL_DOCTOR_ID + "))";
        db.execSQL(createAppointmentsTable);

        // Create Favorites Table
        String createFavoritesTable = "CREATE TABLE " + TABLE_FAVORITES + " (" +
                COL_FAV_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_FAV_USER_ID + " INTEGER NOT NULL, " +
                COL_FAV_DOCTOR_ID + " INTEGER NOT NULL, " +
                "FOREIGN KEY(" + COL_FAV_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COL_USER_ID + "), " +
                "FOREIGN KEY(" + COL_FAV_DOCTOR_ID + ") REFERENCES " + TABLE_DOCTORS + "(" + COL_DOCTOR_ID + "))";
        db.execSQL(createFavoritesTable);

        // Insert sample doctors
        insertSampleDoctors(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FAVORITES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_APPOINTMENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DOCTORS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    private void insertSampleDoctors(SQLiteDatabase db) {
        String[][] doctors = {
                {"Dr. Sarah Johnson", "General Physician", "4.8", "12", "Dr. Sarah Johnson is a highly experienced general physician with expertise in preventive medicine and chronic disease management.", "1500", "Mon,Tue,Wed,Thu,Fri", "09:00,10:00,11:00,14:00,15:00,16:00"},
                {"Dr. Michael Chen", "Cardiologist", "4.9", "15", "Dr. Michael Chen specializes in cardiovascular diseases and has performed over 1000 successful cardiac procedures.", "2000", "Mon,Wed,Fri", "10:00,11:00,14:00,15:00"},
                {"Dr. Emily Davis", "Dermatologist", "4.7", "8", "Dr. Emily Davis is an expert in skin care, cosmetic dermatology, and treatment of various skin conditions.", "1200", "Tue,Thu,Sat", "09:00,10:00,11:00,14:00,15:00"},
                {"Dr. James Wilson", "Orthopedic", "4.6", "20", "Dr. James Wilson is a renowned orthopedic surgeon specializing in joint replacement and sports injuries.", "2500", "Mon,Tue,Thu,Fri", "08:00,09:00,10:00,14:00,15:00"},
                {"Dr. Amanda Martinez", "Pediatrician", "4.9", "10", "Dr. Amanda Martinez provides comprehensive healthcare for children from birth through adolescence.", "1800", "Mon,Tue,Wed,Thu,Fri,Sat", "09:00,10:00,11:00,14:00,15:00,16:00"},
                {"Dr. Robert Brown", "ENT Specialist", "4.5", "18", "Dr. Robert Brown is an expert in ear, nose, and throat conditions with extensive surgical experience.", "1600", "Mon,Wed,Fri", "09:00,10:00,11:00,14:00"},
                {"Dr. Lisa Anderson", "Gynecologist", "4.8", "14", "Dr. Lisa Anderson provides comprehensive women's health care including prenatal and postnatal care.", "1900", "Tue,Wed,Thu,Fri", "10:00,11:00,14:00,15:00,16:00"},
                {"Dr. David Kim", "Neurologist", "4.7", "16", "Dr. David Kim specializes in disorders of the nervous system including stroke, epilepsy, and headaches.", "2200", "Mon,Tue,Thu", "09:00,10:00,11:00,14:00,15:00"},
                {"Dr. Jennifer Taylor", "Dentist", "4.6", "9", "Dr. Jennifer Taylor offers complete dental care including cosmetic dentistry and oral surgery.", "1100", "Mon,Tue,Wed,Thu,Fri,Sat", "09:00,10:00,11:00,12:00,14:00,15:00,16:00,17:00"},
                {"Dr. William Garcia", "Ophthalmologist", "4.8", "11", "Dr. William Garcia is an eye care specialist with expertise in cataract surgery and LASIK.", "1700", "Mon,Wed,Thu,Sat", "10:00,11:00,14:00,15:00,16:00"}
        };

        for (int i = 0; i < doctors.length; i++) {
            ContentValues values = new ContentValues();
            values.put(COL_DOCTOR_NAME, doctors[i][0]);
            values.put(COL_DOCTOR_SPECIALIZATION, doctors[i][1]);
            values.put(COL_DOCTOR_RATING, Double.parseDouble(doctors[i][2]));
            values.put(COL_DOCTOR_EXPERIENCE, Integer.parseInt(doctors[i][3]));
            values.put(COL_DOCTOR_ABOUT, doctors[i][4]);
            values.put(COL_DOCTOR_PATIENTS, Integer.parseInt(doctors[i][5]));
            values.put(COL_DOCTOR_AVAILABLE_DAYS, doctors[i][6]);
            values.put(COL_DOCTOR_AVAILABLE_TIMES, doctors[i][7]);
            values.put(COL_DOCTOR_IMAGE, 0); // Will use placeholder
            db.insert(TABLE_DOCTORS, null, values);
        }
    }

    // ==================== USER METHODS ====================

    public long registerUser(String name, String email, String password, String phone) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USER_NAME, name);
        values.put(COL_USER_EMAIL, email);
        values.put(COL_USER_PASSWORD, password);
        values.put(COL_USER_PHONE, phone);
        return db.insert(TABLE_USERS, null, values);
    }

    public User loginUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null,
                COL_USER_EMAIL + "=? AND " + COL_USER_PASSWORD + "=?",
                new String[]{email, password}, null, null, null);

        User user = null;
        if (cursor.moveToFirst()) {
            user = new User(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_PHONE))
            );
        }
        cursor.close();
        return user;
    }

    public boolean isEmailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COL_USER_ID},
                COL_USER_EMAIL + "=?", new String[]{email}, null, null, null);
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public User getUserById(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null,
                COL_USER_ID + "=?", new String[]{String.valueOf(userId)},
                null, null, null);

        User user = null;
        if (cursor.moveToFirst()) {
            user = new User(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_PHONE))
            );
        }
        cursor.close();
        return user;
    }

    public boolean updateUser(int userId, String name, String phone) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USER_NAME, name);
        values.put(COL_USER_PHONE, phone);
        int rows = db.update(TABLE_USERS, values, COL_USER_ID + "=?",
                new String[]{String.valueOf(userId)});
        return rows > 0;
    }

    // ==================== DOCTOR METHODS ====================

    public List<Doctor> getAllDoctors() {
        List<Doctor> doctors = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_DOCTORS, null, null, null, null, null, null);

        while (cursor.moveToNext()) {
            Doctor doctor = new Doctor(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_DOCTOR_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_DOCTOR_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_DOCTOR_SPECIALIZATION)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COL_DOCTOR_RATING)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_DOCTOR_EXPERIENCE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_DOCTOR_ABOUT)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_DOCTOR_PATIENTS)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_DOCTOR_IMAGE))
            );
            doctor.setAvailableDays(cursor.getString(cursor.getColumnIndexOrThrow(COL_DOCTOR_AVAILABLE_DAYS)));
            doctor.setAvailableTimes(cursor.getString(cursor.getColumnIndexOrThrow(COL_DOCTOR_AVAILABLE_TIMES)));
            doctors.add(doctor);
        }
        cursor.close();
        return doctors;
    }

    public List<Doctor> getDoctorsBySpecialization(String specialization) {
        List<Doctor> doctors = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_DOCTORS, null,
                COL_DOCTOR_SPECIALIZATION + "=?", new String[]{specialization},
                null, null, null);

        while (cursor.moveToNext()) {
            Doctor doctor = new Doctor(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_DOCTOR_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_DOCTOR_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_DOCTOR_SPECIALIZATION)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COL_DOCTOR_RATING)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_DOCTOR_EXPERIENCE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_DOCTOR_ABOUT)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_DOCTOR_PATIENTS)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_DOCTOR_IMAGE))
            );
            doctor.setAvailableDays(cursor.getString(cursor.getColumnIndexOrThrow(COL_DOCTOR_AVAILABLE_DAYS)));
            doctor.setAvailableTimes(cursor.getString(cursor.getColumnIndexOrThrow(COL_DOCTOR_AVAILABLE_TIMES)));
            doctors.add(doctor);
        }
        cursor.close();
        return doctors;
    }

    public Doctor getDoctorById(int doctorId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_DOCTORS, null,
                COL_DOCTOR_ID + "=?", new String[]{String.valueOf(doctorId)},
                null, null, null);

        Doctor doctor = null;
        if (cursor.moveToFirst()) {
            doctor = new Doctor(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_DOCTOR_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_DOCTOR_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_DOCTOR_SPECIALIZATION)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COL_DOCTOR_RATING)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_DOCTOR_EXPERIENCE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_DOCTOR_ABOUT)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_DOCTOR_PATIENTS)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_DOCTOR_IMAGE))
            );
            doctor.setAvailableDays(cursor.getString(cursor.getColumnIndexOrThrow(COL_DOCTOR_AVAILABLE_DAYS)));
            doctor.setAvailableTimes(cursor.getString(cursor.getColumnIndexOrThrow(COL_DOCTOR_AVAILABLE_TIMES)));
        }
        cursor.close();
        return doctor;
    }

    public List<Doctor> searchDoctors(String query) {
        List<Doctor> doctors = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_DOCTORS, null,
                COL_DOCTOR_NAME + " LIKE ? OR " + COL_DOCTOR_SPECIALIZATION + " LIKE ?",
                new String[]{"%" + query + "%", "%" + query + "%"},
                null, null, null);

        while (cursor.moveToNext()) {
            Doctor doctor = new Doctor(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_DOCTOR_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_DOCTOR_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_DOCTOR_SPECIALIZATION)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COL_DOCTOR_RATING)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_DOCTOR_EXPERIENCE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_DOCTOR_ABOUT)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_DOCTOR_PATIENTS)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_DOCTOR_IMAGE))
            );
            doctor.setAvailableDays(cursor.getString(cursor.getColumnIndexOrThrow(COL_DOCTOR_AVAILABLE_DAYS)));
            doctor.setAvailableTimes(cursor.getString(cursor.getColumnIndexOrThrow(COL_DOCTOR_AVAILABLE_TIMES)));
            doctors.add(doctor);
        }
        cursor.close();
        return doctors;
    }

    // ==================== APPOINTMENT METHODS ====================

    public long bookAppointment(int userId, int doctorId, String doctorName, String specialization,
                                String date, String time, String patientName, int imageResId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_APPOINTMENT_USER_ID, userId);
        values.put(COL_APPOINTMENT_DOCTOR_ID, doctorId);
        values.put(COL_APPOINTMENT_DOCTOR_NAME, doctorName);
        values.put(COL_APPOINTMENT_SPECIALIZATION, specialization);
        values.put(COL_APPOINTMENT_DATE, date);
        values.put(COL_APPOINTMENT_TIME, time);
        values.put(COL_APPOINTMENT_STATUS, "upcoming");
        values.put(COL_APPOINTMENT_PATIENT_NAME, patientName);
        values.put(COL_APPOINTMENT_IMAGE, imageResId);
        return db.insert(TABLE_APPOINTMENTS, null, values);
    }

    public List<Appointment> getAppointmentsByUser(int userId) {
        List<Appointment> appointments = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_APPOINTMENTS, null,
                COL_APPOINTMENT_USER_ID + "=?", new String[]{String.valueOf(userId)},
                null, null, COL_APPOINTMENT_DATE + " DESC, " + COL_APPOINTMENT_TIME + " DESC");

        while (cursor.moveToNext()) {
            appointments.add(new Appointment(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_APPOINTMENT_ID)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_APPOINTMENT_DOCTOR_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_APPOINTMENT_DOCTOR_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_APPOINTMENT_SPECIALIZATION)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_APPOINTMENT_DATE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_APPOINTMENT_TIME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_APPOINTMENT_STATUS)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_APPOINTMENT_PATIENT_NAME)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_APPOINTMENT_IMAGE))
            ));
        }
        cursor.close();
        return appointments;
    }

    public List<Appointment> getAppointmentsByStatus(int userId, String status) {
        List<Appointment> appointments = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_APPOINTMENTS, null,
                COL_APPOINTMENT_USER_ID + "=? AND " + COL_APPOINTMENT_STATUS + "=?",
                new String[]{String.valueOf(userId), status},
                null, null, COL_APPOINTMENT_DATE + " DESC, " + COL_APPOINTMENT_TIME + " DESC");

        while (cursor.moveToNext()) {
            appointments.add(new Appointment(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_APPOINTMENT_ID)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_APPOINTMENT_DOCTOR_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_APPOINTMENT_DOCTOR_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_APPOINTMENT_SPECIALIZATION)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_APPOINTMENT_DATE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_APPOINTMENT_TIME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_APPOINTMENT_STATUS)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_APPOINTMENT_PATIENT_NAME)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_APPOINTMENT_IMAGE))
            ));
        }
        cursor.close();
        return appointments;
    }

    public boolean updateAppointmentStatus(int appointmentId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_APPOINTMENT_STATUS, status);
        int rows = db.update(TABLE_APPOINTMENTS, values,
                COL_APPOINTMENT_ID + "=?", new String[]{String.valueOf(appointmentId)});
        return rows > 0;
    }

    public boolean rescheduleAppointment(int appointmentId, String newDate, String newTime) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_APPOINTMENT_DATE, newDate);
        values.put(COL_APPOINTMENT_TIME, newTime);
        int rows = db.update(TABLE_APPOINTMENTS, values,
                COL_APPOINTMENT_ID + "=?", new String[]{String.valueOf(appointmentId)});
        return rows > 0;
    }

    public boolean isTimeSlotBooked(int doctorId, String date, String time) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_APPOINTMENTS, new String[]{COL_APPOINTMENT_ID},
                COL_APPOINTMENT_DOCTOR_ID + "=? AND " + COL_APPOINTMENT_DATE + "=? AND " +
                        COL_APPOINTMENT_TIME + "=? AND " + COL_APPOINTMENT_STATUS + "=?",
                new String[]{String.valueOf(doctorId), date, time, "upcoming"},
                null, null, null);
        boolean booked = cursor.getCount() > 0;
        cursor.close();
        return booked;
    }

    // ==================== FAVORITES METHODS ====================

    public boolean addFavorite(int userId, int doctorId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_FAV_USER_ID, userId);
        values.put(COL_FAV_DOCTOR_ID, doctorId);
        return db.insert(TABLE_FAVORITES, null, values) != -1;
    }

    public boolean removeFavorite(int userId, int doctorId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_FAVORITES,
                COL_FAV_USER_ID + "=? AND " + COL_FAV_DOCTOR_ID + "=?",
                new String[]{String.valueOf(userId), String.valueOf(doctorId)});
        return rows > 0;
    }

    public boolean isFavorite(int userId, int doctorId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_FAVORITES, new String[]{COL_FAV_ID},
                COL_FAV_USER_ID + "=? AND " + COL_FAV_DOCTOR_ID + "=?",
                new String[]{String.valueOf(userId), String.valueOf(doctorId)},
                null, null, null);
        boolean isFav = cursor.getCount() > 0;
        cursor.close();
        return isFav;
    }

    public List<Doctor> getFavoriteDoctors(int userId) {
        List<Doctor> doctors = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT d.* FROM " + TABLE_DOCTORS + " d " +
                "INNER JOIN " + TABLE_FAVORITES + " f ON d." + COL_DOCTOR_ID + " = f." + COL_FAV_DOCTOR_ID +
                " WHERE f." + COL_FAV_USER_ID + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

        while (cursor.moveToNext()) {
            Doctor doctor = new Doctor(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_DOCTOR_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_DOCTOR_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_DOCTOR_SPECIALIZATION)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COL_DOCTOR_RATING)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_DOCTOR_EXPERIENCE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_DOCTOR_ABOUT)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_DOCTOR_PATIENTS)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_DOCTOR_IMAGE))
            );
            doctor.setAvailableDays(cursor.getString(cursor.getColumnIndexOrThrow(COL_DOCTOR_AVAILABLE_DAYS)));
            doctor.setAvailableTimes(cursor.getString(cursor.getColumnIndexOrThrow(COL_DOCTOR_AVAILABLE_TIMES)));
            doctor.setFavorite(true);
            doctors.add(doctor);
        }
        cursor.close();
        return doctors;
    }
}
