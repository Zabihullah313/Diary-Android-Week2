# دفتر خاطرات · Diary for Android

A Persian, right-to-left diary app built for **Week 2 of Modern Software Engineering for Android**. It lets users create, edit, organize, and find memories stored on their device.

The workshop objective was to reproduce observable behavior from a reference app as a black box, turn those observations into testable acceptance criteria, and document a targeted RePPIT correction with build and runtime evidence. See the [reference comparison](week-02-submission/REFERENCE_COMPARISON.md) for what could and could not be established.

## Features

- Create and edit memories with titles, multiline bodies, timestamps, and one of three moods.
- Mark favorite memories, search titles and bodies, and combine search with mood filters.
- View result counts and dates with Persian digits in a right-to-left interface.
- Switch between light and dark themes and compact and large card layouts.
- Get required-field feedback and a confirmation before leaving an unsaved draft.
- Store memories and display preferences locally. Android backup rules exclude both diary preference files and their backup copies.

## Stack and architecture

The app uses **Kotlin 2.2.10**, **Jetpack Compose with Material 3**, **Gradle 9.2.1**, **AGP 9.0.1**, and **Compose BOM 2024.09.00**. It targets and compiles against Android API 37, with a minimum API of 24. The Gradle daemon toolchain requests JDK 21.

`MainActivity` connects the Compose screens to two activity-scoped ViewModels. The list ViewModel exposes results and display settings as `StateFlow`; the form ViewModel manages drafts, validation, and saves. They share a repository that stores JSON in app-private `SharedPreferences`. Settings are stored separately.

```text
ai-assisted-android-development-main/week-01/ExpenseTrackerStarter/
├── app/src/main/java/com/example/expensetracker/
│   ├── data/       Models, repository, and preference storage
│   ├── ui/diary/   Screens, navigation, and ViewModels
│   ├── ui/theme/   Shared Material 3 theme
│   └── util/       Persian text and date helpers
├── app/src/main/res/   Strings, assets, and backup rules
└── gradle/wrapper/     Gradle Wrapper
week-02-submission/     Specifications, reports, and sanitized evidence
```

## Build and install

Install Android SDK Platform 37 and the Android platform tools. Set `ANDROID_HOME` to your SDK directory or open the Gradle project in Android Studio and let it configure the SDK.

From the repository root in PowerShell:

```powershell
Set-Location 'ai-assisted-android-development-main/week-01/ExpenseTrackerStarter'
.\gradlew.bat :app:assembleDebug
```

On macOS or Linux, run `./gradlew :app:assembleDebug` from the same Gradle project directory. The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk` and is not tracked in Git.

On an authorized device with USB debugging enabled, run from the Gradle project directory:

```powershell
adb devices
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.example.expensetracker/.MainActivity
```

If `adb` is not on `PATH`, use the executable under your SDK's `platform-tools` directory. The `-r` flag replaces an installation signed with the same key while retaining its data.

## Verification and targeted fix

**19 acceptance criteria passed and 11 remain unverified**, based on the user's manual testing on a physical Android phone. The reported passes include invalid input and saved memories surviving restart. The [test report](week-02-submission/TEST_REPORT.md) lists the exact IDs and separates the phone results from agent-run checks.

An earlier APK crashed at launch with `NoSuchMethodError` for `FlowRow`: Compose Foundation Layout resolved to 1.7.0 at compile time and 1.9.2 at runtime, with different JVM signatures. The fix replaced the four list and editor calls with stable `Row` and `Column` layouts and kept dependency versions unchanged. The replacement install and cold launch succeeded on a physical phone, and no new crash appeared during the ten-second observation. See the [fix report](week-02-submission/FIX_REPORT.md) and [startup log](week-02-submission/evidence/startup-after-fix.txt).

## Known limitations

- Offline operation, display settings after restart, and several edge cases remain unverified on a device.
- The screenshots show differences in color, control placement, and editor layout. Equivalent-input behavioral comparison remains unverified.
- Common Persian/Arabic normalization passed the reported acceptance check, but the rare supplementary mark `U+10EFC` was not removed in a host-side check.
- Active filters can hide a newly saved memory. A fresh process opens the list without restoring an unsaved draft.
- The Compose compile/runtime version difference and the AGP compatibility warning for compile SDK 37 remain.

## Screenshots

| View | Replica | Reference |
|---|---|---|
| Light diary list | [Replica](week-02-submission/evidence/Screenshots/replica-list-light.png) | [Reference](week-02-submission/evidence/Ref_Screenshots/reference-list-light.png) |
| Dark diary list | [Replica](week-02-submission/evidence/Screenshots/replica-list-dark.png) | [Reference](week-02-submission/evidence/Ref_Screenshots/reference-list-dark.png) |
| Edit memory | [Replica](week-02-submission/evidence/Screenshots/replica-edit.png) | [Reference](week-02-submission/evidence/Ref_Screenshots/reference-edit.png) |
| Required-field feedback | [Replica](week-02-submission/evidence/Screenshots/replica-validation.png) | Not supplied |

See all [replica captures](week-02-submission/evidence/Screenshots/) and [reference captures](week-02-submission/evidence/Ref_Screenshots/). The submitted copies omit phone status bars and redact record details and entered queries.

## Submission documents

| Document | Contents |
|---|---|
| [Submission checklist](week-02-submission/SUBMISSION_CHECKLIST.md) | Instructor requirements, screenshot coverage, and remaining tests |
| [Submission overview](week-02-submission/README.md) | Build context and verified local APK checksum |
| [PRD and specification](week-02-submission/PRD_SPEC.md) | Requirements, source trace, and evidence boundaries |
| [Implementation plan](week-02-submission/IMPLEMENTATION_PLAN.md) | Approved steps and execution record |
| [Agent Usage Log](week-02-submission/AgentUsageLog.md) | Prompts, decisions, tool use, and results |
| [Skill Warm-Up](week-02-submission/SKILL.md) | Completed skill and actual warm-up response |
| [Test report](week-02-submission/TEST_REPORT.md) | All 30 acceptance criteria and 35 edge cases |
| [Reference comparison](week-02-submission/REFERENCE_COMPARISON.md) | Screenshot-based similarities, differences, and evidence limits |
| [RePPIT fix report](week-02-submission/FIX_REPORT.md) | Crash diagnosis, correction, and verification |
| [Changed files](week-02-submission/CHANGED_FILES.md) | Source and submission file inventory |
| [Verification evidence](week-02-submission/evidence/) | Sanitized build, runtime, and diagnostic outputs |
