# ProjectApp
# MediTrack 💊
### Smart Medication Reminder & Tracking Application

## 📱 About the Project
MediTrack is an Android application designed to help users organize their daily medications, manage medication schedules, and track their dose history.

The application aims to reduce missed doses and make medication management easier through scheduled reminders and a simple, user-friendly interface.

## 🎯 Problem Statement
Many people forget to take their medications on time, especially when they have multiple medications with different schedules.

MediTrack addresses this problem by providing an organized medication schedule, reminders, and dose tracking.

## ✨ Main Features

- **Home Screen:** View daily medications and upcoming doses.
- **Add Medicine:** Add medication names, dosages, dates, and multiple daily times.
- **Medicine Schedule:** Organize medication times throughout the day.
- **Dose Tracking:** Mark individual doses as taken.
- **Dose History:** Review medication records and adherence.
- **Notifications:** Receive reminders at scheduled medication times.
- **Countdown:** View the remaining time before the next dose.
- **Overdue Status:** Display how long a dose has been overdue.
- **Edit and Delete:** Update or remove medication records.

## 🎨 UI & Design
MediTrack uses a clean and health-inspired design with:
- Green tones representing health and wellness.
- Soft orange colors for upcoming reminders.
- Clear status indicators.
- Simple navigation and organized medication cards.

## 🛠️ Technologies Used

- Android Studio
- Kotlin
- Jetpack Compose
- Material Design 3
- Android AlarmManager
- Android Notifications
- Firebase (for the planned cloud database integration)

## 📂 Project Structure

```text
ProjectApp/
│
├── app/
│   └── src/main/
│       ├── java/com/example/projectapp/
│       │   ├── model/
│       │   │   └── Medicine.kt
│       │   │
│       │   ├── notifications/
│       │   │   ├── BootReceiver.kt
│       │   │   ├── MedicineAlarmReceiver.kt
│       │   │   ├── MedicineAlarmScheduler.kt
│       │   │   └── MedicineNotificationHelper.kt
│       │   │
│       │   ├── ui/
│       │   │   ├── components/
│       │   │   ├── screens/
│       │   │   └── MediTrackApp.kt
│       │   │
│       │   └── MainActivity.kt
│       │
│       └── AndroidManifest.xml
│
└── README.md
```

## 👩‍💻 Team Members & Responsibilities

The project is developed by a team of four students.

| Member | Responsibility |
|---|---|
| Student 1 | UI Design & Navigation |
| Student 2 | Create & Read Operations |
| Student 3 | Update & Delete Operations |
| Student 4 | Firebase Integration, Testing & Final Setup |

## 🚀 Getting Started

1. Clone or download the repository.
2. Open the project using Android Studio.
3. Allow Gradle to sync.
4. Run the application on an Android emulator or physical device.
5. Grant notification permission when requested.

## 🌱 Project Goals

- Improve medication organization.
- Reduce forgotten medication doses.
- Provide an easy-to-use medication tracking experience.
- Support multiple medication schedules.
- Maintain a clear record of medication adherence.

## 🎓 Course Information

**Course:** IT342 – Mobile and Cloud Computing

**Project Name:** MediTrack

**Project Type:** Android Mobile Application

---

*Developed as a university team project.*

