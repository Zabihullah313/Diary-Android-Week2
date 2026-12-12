# دفتر خاطرات — Week 2 submission

Persian, right-to-left diary replica for Modern Software Engineering for Android. The implemented flow lists, creates, edits, searches, filters, and marks local memories. It includes three moods, persistent Light/Dark and Small/Large settings, two equivalent Save actions, required-field feedback, and an unsaved-changes dialog. Deletion, accounts, remote sync, and export are out of scope.

## Project and build

- Gradle root, relative to the workspace root: `ai-assisted-android-development-main/week-01/ExpenseTrackerStarter/`
- Application ID: `com.example.expensetracker`; module: `:app`.
- Kotlin 2.2.10, AGP 9.0.1, Gradle 9.2.1, Compose BOM 2024.09.00, Material 3. Current Gradle source has `compileSdk` 37, `targetSdk` 37, and `minSdk` 24. The wrapper's daemon toolchain requests JDK 21.

From the Gradle root in PowerShell, point both variables at the installed Android SDK and run:

```powershell
$env:ANDROID_HOME = 'G:\Sdk'
$env:ANDROID_SDK_ROOT = 'G:\Sdk'
.\gradlew.bat :app:assembleDebug
```

Local APK, relative to the Gradle root: `app/build/outputs/apk/debug/app-debug.apk`. Finalization found it already present: **11,112,258 bytes**, last modified **2026-12-12 02:51:03 +03:30**, SHA-256 `9C606A2EBD94C5F6168011D9F14353FA5ED5EB822439BD4F0C586356E9C76BA4`. The artifact is excluded from Git; see the [existing build evidence](evidence/gradle-audit.txt).

## Architecture and privacy

`MainActivity` wires two activity-scoped ViewModels sharing the same memory repository. `DiaryApp` renders their `StateFlow` state, uses the starter Material 3 theme with dynamic color disabled, and supplies RTL layout direction. App-private `SharedPreferences` hold the JSON memory records and separate display choices. Android backup rules exclude both preference files and their `.bak` files from the supported legacy and modern Android backup paths. The packaged manifest has no `INTERNET` permission.

## Known limitations and evidence

- The agent verified corrected startup. Separately, the user reported **19 passes** on a physical phone, including invalid input and memory persistence across restart. Eleven criteria remain unverified, including offline use and display-setting persistence. See [TEST_REPORT.md](TEST_REPORT.md).
- Debug compile/runtime Compose Foundation versions still differ. The crash-producing API was removed; see [FIX_REPORT.md](FIX_REPORT.md). Gradle also emits SDK compatibility and SDK XML warnings.
- Current search removes common Arabic marks but missed U+10EFC in a host check. An active search or mood filter can hide a newly saved record. Unsaved drafts survive ordinary Activity recreation through the ViewModel, not process death.
- Only the reference observations transcribed in the PRD were available for this audit. No original screenshots or direct reference comparison were available.
- The outer workspace is the local repository root; the first snapshot records the completed project. There is no pre-implementation Git baseline. See [CHANGED_FILES.md](CHANGED_FILES.md).

Start with [SUBMISSION_CHECKLIST.md](SUBMISSION_CHECKLIST.md) for the deliverables and remaining blockers.
