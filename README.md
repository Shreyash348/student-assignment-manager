# Student Assignment Manager

> Student notes/assignments manager with login, local database, profile and Google Drive integration.

**Project type:** Side Project - Self Learning - **Platform:** Android - **Author:** [Shreyash Patil](https://github.com/Shreyash348)

## Features
- Login / registration with role handling
- Add, edit and list notes/assignments (RecyclerView + adapter)
- Local SQLite database (DatabaseHelper)
- Google Sign-In and Google Drive service helper for cloud files
- Profile screen

## Tech Stack
Java, Android Studio, SQLite, Firebase Realtime Database, Google Sign-In, Google Drive API

## How to Run
1. Clone this repository and open the project root in **Android Studio**.
2. Let Gradle sync finish, then run the app on an emulator or physical device.
3. Place your Firebase google-services.json in app/ and configure your own Google Drive / Firebase project for cloud features.

## Project Structure
- app/ - Android application module (source, resources, manifest)
- Gradle wrapper and build scripts are at the repository root


- Self/practice project.

## Project Details

| Field | Details |
|---|---|
| Project type | Side Project - Self Learning |
| Platform | Android |
| Language | Java (9 files) |
| Package | `com.example.studentassignmentmanager` |
| Min SDK / Target SDK / Compile SDK | 24 / 36 / 36 |
| Permissions | INTERNET, ACCESS_NETWORK_STATE, READ_EXTERNAL_STORAGE, RECORD_AUDIO |

## Key Screens / Activities

- Login / Register
- Main notes list
- Add/Edit Note
- Profile

## Highlights

- SQLite local notes database with Google Drive cloud integration (Google Sign-In)
- Role-aware flow via USER_ROLE intent extra

## Screenshots & Activity Pages

![Activity page 1](docs/screenshots/screen-1.png)

Activity-page screenshot(s) from running the app on an emulator.


## Author
**Shreyash Patil** - Android Developer (Java / Kotlin), B.E. Information Technology student.
GitHub: [@Shreyash348](https://github.com/Shreyash348) - Email: patilshreyash0701@gmail.com

---
*Part of my GitHub portfolio - main projects are pinned on my profile; small apps are labelled Side Project / Self Learning.*
