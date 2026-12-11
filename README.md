# EmergencyLink

# Project Overview

EmergencyLink is an Android 911 emergency dispatch application that streamlines the workflow of dispatchers and first responders by centralizing incident management, first responder coordination, and emergency response tracking. It uses role-based workflows: users log in and immediately see the tools for their role.

**Features**
- **Incidents:** create, edit, and delete incidents, then sort and filter them by type, status, and priority.
- **Users:** sign up as a Dispatcher or First Responder, log in with a securely hashed password, and view, sort, and filter users (Dispatcher only).
- **Dispatch view:** manage the incident queue, assign units to incidents, and see incidents on an offline map.
- **First Responder view:** view assigned incidents and edit your own profile.
- **Unit management:** group first responders into units (Dispatcher only).
- **History:** view a log of every create, edit, and delete action taken on an incident.

**Default accounts** (seeded on first launch)

| Role            | Username   | Password |
|-----------------|------------|----------|
| Dispatcher      | `dispatch` | `test`   |
| First Responder | `firstR`   | `test`   |

More documentation:
- [Vision Statement](documentation/VisionStatement.md)
- [Architecture](ARCHITECTURE.md) ([diagram](documentation/Project_Architecture.svg))
- [Retrospective](documentation/RETROSPECTIVE.md)
- [Contribution Guidelines](CONTRIBUTION.md)

# Android Studio & SDK Requirements

| Requirement             | Version                                 |
|-------------------------|-----------------------------------------|
| Android Studio          | A release that supports AGP 9.4.1       |
| Android Gradle Plugin   | 9.4.1                                   |
| Gradle (wrapper)        | 9.6.0                                   |
| JDK                     | 17 or newer (source/target is Java 11)  |
| Kotlin                  | 2.2.10                                  |
| Compile / Target SDK    | API 37                                  |
| Minimum SDK             | API 26 (Android 8.0)                    |

Install the **Android SDK Platform 37** through Android Studio's SDK Manager. To run the app or the instrumented tests, you also need an emulator or physical device running API 26 or higher.

Key libraries: [Mapsforge](https://github.com/mapsforge/mapsforge) 0.25.0 for offline maps (the Manitoba map ships in `app/src/main/assets/Manitoba.map`), AndroidX SQLite, Material Components, and AndroidSVG.

# Build & Run Instructions

**Android Studio**
1. Clone the repository and open the project root in Android Studio.
2. Let Gradle sync finish. Android Studio will offer to install any missing SDK components.
3. Start an emulator or connect a device, select the `app` run configuration, and press **Run**.

**Command line** (from the project root, on Windows use `gradlew.bat`)

Build a debug APK:

    ./gradlew assembleDebug

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

Build and install it on a connected device or running emulator:

    ./gradlew installDebug

# Test Execution Instructions

The project has two test suites:

- **Unit tests** (`app/src/test`): JUnit 4 and Mockito tests for the business, object, and query layers. They run on the JVM and need no device.
- **Instrumented tests** (`app/src/androidTest`): integration tests for services, SQLite repository tests, and Espresso UI tests. They need a running emulator or connected device.

Run the unit tests:

    ./gradlew testDebugUnitTest

Report: `app/build/reports/tests/testDebugUnitTest/index.html`

Run the instrumented tests:

    ./gradlew connectedDebugAndroidTest

Report: `app/build/reports/androidTests/connected/debug/index.html`

Run the instrumented tests with a coverage report:

    ./gradlew createDebugCoverageReport

Report: `app/build/reports/coverage/androidTest/debug/connected/index.html`

In Android Studio, you can also right-click the `test` or `androidTest` folder (or any single test class) and choose **Run Tests**.

# Running the web server

1. In terminal go to docs
2. run `bundle install`
3. run `bundle exec jekyll serve`