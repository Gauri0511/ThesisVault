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
