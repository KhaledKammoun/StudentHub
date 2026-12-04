# StudentHub

StudentHub is an Android app for organizing university courses and academic tasks.

## Team

- Khaled Kammoun

## Technologies

- Java
- Android SDK
- SQLite

## Features

- Create, view, update, and delete courses and tasks.
- Track task deadlines, priorities, and completion status.
- View tasks by upcoming deadline and update their status from the task list.
- Filter tasks by status, sort by deadline or priority, and open task details.
- French and English interface resources.

## Run the app

Open the project in Android Studio, let Gradle sync, then run the `app` configuration on an emulator or Android device.

Run local unit tests with `.\gradlew.bat :app:testDebugUnitTest`.

Run the SQLite ownership and schema-migration instrumentation tests with an
Android emulator or device connected over ADB:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```
