# StudyFlow — Plan Smart. Study Better.

**StudyFlow** is a native Android study management application built with **Kotlin**, **Jetpack Compose**, **Material Design 3**, **Room**, **WorkManager**, **Cloud Firestore**, **Firebase Authentication (Google Sign-In)**, and **Firebase AI Logic (Gemini API)**.

## Key Features

- **Home Dashboard:** Animated progress rings, syllabus metrics, weekly activity chart, today's tasks, upcoming deadlines, exam countdown, study streak, and daily quotes.
- **Syllabus Management:** Full `Semester -> Subject -> Unit -> Chapter -> Lecture` hierarchy with completion tracking and PDF syllabus import.
- **Smart Lecture Planner:** Automated daily lecture scheduling with priority weighting, missed-target rollover, weekly rest days, and midnight WorkManager scheduling.
- **Calendar & Deadlines:** Monthly calendar with tasks, exams, assignment deadlines, and planned lectures.
- **More Hub:**
  - **Gemini Study Assistant:** Streaming Tutor Chat with photo Q&A, syllabus-aware Study Briefs (saveable to Notes), and interactive multiple-choice Quiz Lab powered by Firebase AI Logic + App Check.
  - **Revision Center:** Manual revision scheduling and tracking.
  - **Study Analytics:** Daily, weekly, and monthly reports with native PDF export.
  - **Notes & Bookmarks:** Subject-linked study notes and lecture bookmarks.
  - **Semester Manager:** Archive completed semesters and start fresh.
  - **Settings & Profile:** Three futuristic dark themes, 6 configurable reminder notifications, offline-first Room + Firestore sync, manual cloud backup/restore, and JSON export.

## Automated APK Builds (GitHub Actions)

Every push to `main` (or manual run via **Actions -> Build StudyFlow APK -> Run workflow**) uses **JDK 21** and **Gradle 9.3.1** (required by Android Gradle Plugin 9.1.1) and automatically:
1. Accepts Android SDK licenses and restores `debug.keystore` from `debug.keystore.base64` (preserving the SHA-1 fingerprint registered for Google Sign-In).
2. Builds `StudyFlow-debug.apk` (and `StudyFlow-release.apk` if release signing secrets are set).
3. Uploads the APK as a **GitHub Actions Artifact** and publishes it under **Releases (`latest`)**.

### Enabling Signed Release APKs in GitHub Actions

To also generate a signed `StudyFlow-release.apk`, create an upload keystore (`keyAlias = "upload"`) and add these three repository secrets under **Settings -> Secrets and variables -> Actions**:

- `RELEASE_KEYSTORE_BASE64`: Base64-encoded `.jks` keystore file (`base64 -w 0 my-upload-key.jks`)
- `STORE_PASSWORD`: Keystore password
- `KEY_PASSWORD`: Key password

> Note: Register your release keystore's SHA-1 and SHA-256 fingerprints in your Firebase project (`gen-lang-client-0977508002`) so Google Sign-In works on release builds.

## Building Locally

```bash
# Restore debug keystore (first time)
base64 -d debug.keystore.base64 > debug.keystore

# Run tests
./gradlew :app:testDebugUnitTest

# Build Debug APK
./gradlew :app:assembleDebug
```

Output APK location: `app/build/outputs/apk/debug/app-debug.apk`
