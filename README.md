# ThesisVault

A dedicated Android application for organizing, storing, and managing academic theses, dissertations, and research papers in one place.

## Features
- Upload and organize academic theses and research documents
- Categorize and search documents easily
- Secure cloud sync/storage *(via Firebase, if enabled)*
- Clean, mobile-friendly interface built with Kotlin

## Tech Stack
- **Language:** Kotlin
- **Build System:** Gradle (Kotlin DSL)
- **Platform:** Android
- **Backend / Cloud:** Firebase *(if used)*

## Project Structure
```text
thesisvault/
├── app/                   # App source code, UI layouts, and resources
├── gradle/                # Gradle wrapper and version catalog
├── build.gradle.kts       # Root Gradle build configuration
├── settings.gradle.kts    # Project settings and modules
├── gradle.properties      # Gradle properties
├── firebase.json          # Firebase configuration (optional)
├── gradlew / gradlew.bat  # Gradle wrapper scripts
└── README.md
```

Prerequisites
Android Studio (latest stable version)

JDK 17 (or the version configured in your Gradle settings)

Android SDK

Setup & Run
Clone the repository:

Bash
git clone [https://github.com/Gauri0511/ThesisVault.git](https://github.com/Gauri0511/ThesisVault.git)
Open the ThesisVault folder in Android Studio.

Wait for Gradle to sync automatically.

(Optional) If you are using Firebase, add your own google-services.json inside the app/ directory.

Connect an Android device or start an emulator, then click Run (▶).
## Screenshots

<p align="center">
  <img src="https://github.com/user-attachments/assets/b6709170-9a16-4180-993d-51344d18e745" width="200" alt="Screen 1" />
  <img src="https://github.com/user-attachments/assets/ea21e571-fc7c-4155-9d5e-5b68c43837f0" width="200" alt="Screen 2" />
  <img src="https://github.com/user-attachments/assets/4fccc856-999f-4d4d-8f58-16f43fbe030a" width="200" alt="Screen 3" />
</p>
