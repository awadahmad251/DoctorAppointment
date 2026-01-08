# 🏥 Doctor Appointment App

A professional Android application for booking doctor appointments, built with Java and SQLite.

## 📱 Features

### Authentication
- User registration with name, email, phone, password
- Secure login with validation
- Auto-login for returning users
- Session management

### Doctor Management
- Browse 10+ doctors across various specializations
- Search doctors by name or specialization
- Filter by category (General, Dentist, Cardiologist, etc.)
- View detailed doctor profiles
- Add/remove doctors to favorites

### Appointment Booking
- Select available dates (next 30 days)
- Choose from available time slots
- Real-time slot availability (booked slots shown)
- Booking confirmation dialog
- Success notification

### Appointment Management
- View upcoming appointments
- View completed appointments
- View cancelled appointments
- Cancel appointments
- Mark appointments as completed

### Profile
- View and edit profile information
- Appointment statistics
- Quick access to favorites
- Logout functionality

## 🛠️ Tech Stack

- **Language**: Java
- **Database**: SQLite (local storage)
- **UI**: Material Design Components
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)

## 📂 Project Structure

```
app/src/main/java/com/doctorappointment/
├── activities/
│   ├── SplashActivity.java
│   ├── LoginActivity.java
│   ├── RegisterActivity.java
│   ├── MainActivity.java
│   ├── DoctorDetailActivity.java
│   ├── BookAppointmentActivity.java
│   ├── ViewAppointmentsActivity.java
│   ├── SearchDoctorActivity.java
│   ├── FavoriteDoctorsActivity.java
│   └── ProfileActivity.java
├── adapters/
│   ├── DoctorAdapter.java
│   └── AppointmentAdapter.java
├── database/
│   └── DatabaseHelper.java
├── models/
│   ├── User.java
│   ├── Doctor.java
│   └── Appointment.java
└── utils/
    └── SessionManager.java
```

## 🚀 Getting Started

### Prerequisites
- Android Studio Arctic Fox or later
- JDK 17
- Android SDK 34

### Installation

1. Clone the repository:
```bash
git clone https://github.com/YOUR_USERNAME/DoctorAppointment.git
```

2. Open in Android Studio

3. Build the project:
```bash
./gradlew assembleDebug
```

4. Install on device/emulator

## 📸 Screenshots

| Login | Home | Doctors | Booking |
|-------|------|---------|---------|
| Sign in screen | Dashboard | Doctor list | Book appointment |

## 👨‍💻 Author

**Your Name**
- Semester Project

## 📄 License

This project is for educational purposes.
