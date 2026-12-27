# Stride

### Move More. Track Progress. Stay Consistent.

![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Native-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![HTML](https://img.shields.io/badge/UI-HTML5%20%7C%20CSS3%20%7C%20JavaScript-E34F26?style=for-the-badge&logo=html5&logoColor=white)
![Supabase](https://img.shields.io/badge/Backend-Supabase-3FCF8E?style=for-the-badge&logo=supabase&logoColor=white)
![License](https://img.shields.io/badge/License-Open%20Source-blue?style=for-the-badge)

---

## About Stride

**Stride** is a modern Android fitness and activity-tracking application designed to help users build healthier habits through step tracking, workout monitoring, daily goals, and progress insights.

It combines a clean, interactive interface with native Android sensor capabilities to make everyday activity tracking simple and engaging.

Stride also introduces social features that allow users to connect with friends, create groups, and compete through step-based leaderboards.

## Features

### Step Tracking
- Track daily steps using the device's step counter sensor.
- Automatic background step tracking.
- Live step-count updates.
- Daily activity progress.
- Hourly activity breakdown.
- Daily, weekly, and monthly views.
- Historical step records.

### Fitness Goals & Achievements
- Customizable daily step goals.
- Daily goal completion tracking.
- Streak tracking.
- Streak protection freezes.
- Achievement and badge system.
- Calorie and distance estimates.
- Active duration tracking.
- Goal completion notifications.

### GPS Workout Tracking
- Track outdoor walking, running, and hiking.
- GPS-based route recording.
- Workout distance and duration.
- Route visualization.
- Workout history.
- Workout summaries.

### Insights & Analytics
- Activity trends and progress charts.
- Weekly and monthly reports.
- Best-day tracking.
- Goal completion statistics.
- Streak and achievement insights.
- Historical activity analysis.

### Friends & Groups
- Create a personal account.
- Unique friend codes.
- Add friends using friend codes.
- Create fitness groups.
- Join groups using invitation codes.
- Group-based step leaderboards.
- Compare activity with friends.

### Personalization
- English and Kannada language support.
- Light and dark themes.
- Customizable accent colors.
- Adjustable fitness goals.
- Height and weight settings.
- Distance and measurement preferences.
- Custom activity reminders.

### Data Management
- Local activity data storage.
- Cloud synchronization through Supabase.
- Export activity records.
- Import previously exported CSV data.
- Share daily step progress.

---

## Technology Stack

| Technology | Purpose |
|---|---|
| Kotlin | Native Android functionality |
| Android SDK | Mobile application development |
| HTML5 | Application interface |
| CSS3 | UI styling and animations |
| JavaScript | Application logic |
| Supabase | Authentication and cloud backend |
| PostgreSQL | Database |
| Android Sensor API | Step counting |
| Android Foreground Service | Background tracking |
| Geolocation API | GPS workout tracking |
| Gradle | Build automation |
| GitHub Actions | Automated APK generation |

---

## Architecture

Stride uses a hybrid Android architecture. The user interface is built using HTML, CSS, and JavaScript, while Kotlin handles native Android functionality.

```text
                 STRIDE
                    |
          +---------+---------+
          |                   |
       Android UI          Kotlin Layer
          |                   |
     HTML / CSS / JS     Native Android
          |                   |
          |             Step Sensor API
          |             Foreground Service
          |             Notifications
          |             GPS Permissions
          |                   |
          +---------+---------+
                    |
                Data Layer
                    |
          +---------+---------+
          |                   |
      Local Storage         Supabase
          |                   |
     Activity Data       Authentication
     User Settings       Friends & Groups
     Workout History     Cloud Step Records
```

---

## Project Structure

```text
Stride/
│
├── .github/
│   └── workflows/
│       └── build.yml
│
├── app/
│   ├── build.gradle.kts
│   │
│   └── src/
│       └── main/
│           ├── assets/
│           │   └── www/
│           │       ├── index.html
│           │       └── icons/
│           │
│           ├── java/
│           │   └── com/manu/stride/
│           │       ├── MainActivity.kt
│           │       ├── StepService.kt
│           │       ├── StepStore.kt
│           │       └── BootReceiver.kt
│           │
│           ├── res/
│           └── AndroidManifest.xml
│
├── SUPABASE_SETUP.sql
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── README.md
```

---

## Installation & Setup

### Requirements

- Android Studio
- JDK 17
- Android SDK
- Android device running Android 8.0 or later
- Supabase account for cloud features

### 1. Clone the Repository

```bash
git clone https://github.com/manu-2006/Stride.git
```

### 2. Open the Project

1. Open Android Studio.
2. Select **Open Project**.
3. Choose the cloned Stride folder.
4. Allow Gradle synchronization to complete.

### 3. Configure Supabase

1. Create a Supabase project.
2. Open the SQL Editor.
3. Copy the contents of `SUPABASE_SETUP.sql`.
4. Execute the SQL script.
5. Configure your Supabase project URL and publishable key in the application source if using your own backend.

The SQL script creates the database structure and supporting functions for profiles, daily steps, friendships, groups, and leaderboards.

### 4. Run the Application

Connect an Android device or start an emulator.

Run the application using Android Studio.

**Note:** Step counting requires compatible device hardware and activity-recognition permission. GPS workouts require location permission.

---

## Build APK

Stride includes a GitHub Actions workflow for automated Android APK generation.

1. Open the GitHub repository.
2. Navigate to **Actions**.
3. Select **Build APK**.
4. Click **Run workflow** or trigger a build by pushing changes.
5. Wait for the workflow to complete.
6. Download the `stride-apk` artifact.
7. Install the generated APK on your Android device.

### Build Locally

```bash
gradle assembleDebug
```

Generated APK location:

```text
app/build/outputs/apk/debug/app-debug.apk
```

---

## Database

Stride uses Supabase with PostgreSQL for its cloud-based social and synchronization features.

The database includes:

- `stride_profiles` — User profiles and friend codes.
- `stride_daily` — Daily step records.
- `stride_friendships` — Friend connections.
- `stride_groups` — Fitness groups.
- `stride_group_members` — Group membership.

Row Level Security (RLS) policies help restrict access to user-specific records.

---

## Future Improvements

- Deeper fitness analytics.
- Additional wearable integrations.
- More workout categories.
- Expanded achievement system.
- Additional language support.
- Further improvements to cloud synchronization.

---

## Developer

**Manu Kumar P**

Master of Computer Applications (MCA) Student  
Technology Enthusiast

[GitHub Profile](https://github.com/manu-2006)

**Project Repository:** [github.com/manu-2006/Stride](https://github.com/manu-2006/Stride)

---

<p align="center">
  **STRIDE**
  
  Every Step Counts.
  
  Built with dedication by Manu Kumar P.
</p>
