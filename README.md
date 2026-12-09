# StudyFlow — Plan Smart. Study Better. (100% Offline Edition)

**StudyFlow** is a 100% offline native Android study management application built with **Kotlin**, **Jetpack Compose**, **Material Design 3**, **Room SQLite**, and **WorkManager**. It requires **no internet connection, no account, and no Firebase/cloud configuration** — every APK built locally or via GitHub Actions works out of the box on Android devices.

## Key Features

- **Redesigned Obsidian Prism UI:** Modern carbon-dark interface with floating capsule navigation, Bento workspace tiles, animated progress rings, and 3 curated studio themes (**Obsidian Prism**, **Emerald Carbon**, **Solar Ember**).
- **Home Dashboard:** Daily momentum gauge, Bento quick workspace, syllabus metrics, 7-day activity chart, today's tasks, upcoming deadlines, exam countdown, study streak, and daily focus quotes.
- **Syllabus Management:** Full `Semester -> Subject -> Unit -> Chapter -> Lecture` hierarchy with completion tracking and on-device PDF syllabus import.
- **Smart Lecture Planner:** Automated daily lecture scheduling with priority weighting, missed-target rollover, weekly rest days, and midnight WorkManager scheduling.
- **Calendar & Deadlines:** Monthly calendar with tasks, exams, assignment deadlines, and planned lectures.
- **Study Studio (More Tab):**
  - **Revision Center:** Manual revision scheduling and tracking.
  - **Study Analytics:** Daily, weekly, and monthly reports with native Android PDF export.
  - **Notes Vault:** Subject-linked study notes and lecture bookmarks.
  - **Semester Manager:** Archive completed semesters and start fresh.
  - **Settings & Local Backups:** Editable local scholar profile, 3 studio themes, 6 offline reminder notifications, and full **Local JSON Backup Export & Restore**.

## Automated APK Builds (GitHub Actions)

Every push to `main` (or manual run via **Actions -> Build StudyFlow APK -> Run workflow**) uses **JDK 21** and **Gradle 9.3.1** and automatically:
1. Accepts Android SDK licenses and restores `debug.keystore` from `debug.keystore.base64`.
2. Builds `StudyFlow-debug.apk` (and `StudyFlow-release.apk` if optional release signing secrets are configured).
3. Uploads the APK as a **GitHub Actions Artifact** and publishes it under **Releases (`latest`)**.

## Building Locally

```bash
# Restore debug keystore (first time)
base64 -d debug.keystore.base64 > debug.keystore

# Run unit & Robolectric tests
./gradlew :app:testDebugUnitTest

# Build Debug APK
./gradlew :app:assembleDebug
```

Output APK location: `app/build/outputs/apk/debug/app-debug.apk`
