# M-Hike Native Android App

Native Android coursework project written in Java. Implements four core features:

1. Enter, validate, review, and save hike details.
2. Store hikes in SQLite; list, view, edit, delete, or reset database.
3. Add multiple observations to each hike; view, edit, and delete observations.
4. Search hikes by partial name/location and exact length/date.

## Open and run in Android Studio

1. Open Android Studio.
2. Select **Open** and choose this `MHikeNative` folder.
3. Wait for Gradle sync to finish.
4. Select an emulator or Android device running API 31 or newer.
5. Run configuration `app`.

Android Studio normally supplies its bundled JDK automatically. Project uses SDK 36 and Java 11 source compatibility.

## Command-line verification on this computer

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat clean testDebugUnitTest assembleDebug
```

Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## Stored data

SQLite database `mhike.db` contains:

- `hikes`: all required coursework fields plus estimated duration.
- `observations`: observation, timestamp, comments, and parent hike ID.

Dates use `yyyy-MM-dd`. Observation timestamps use `yyyy-MM-dd HH:mm`. Deleting a hike also deletes its observations.

## Scope

Included: native Android features a-d.

Not included in this pass-focused version: Xamarin/MAUI, cloud upload, photos, GPS, maps, or authentication.
