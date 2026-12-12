# Expense Tracker starter (Week 1)

A minimal Kotlin + Jetpack Compose app: one screen that lists expenses from an in-memory ViewModel and shows
their total. There is deliberately **no** way to add an expense yet: that is the Week 1 demonstration task.

```
app/src/main/java/com/example/expensetracker/
├── MainActivity.kt                 entry point (Scaffold + ExpenseListScreen)
├── data/Expense.kt                 data class Expense(id, title, amount)
└── ui/
    ├── expenses/ExpenseListScreen.kt   list + total (Compose)
    ├── expenses/ExpenseListViewModel.kt  StateFlow with two sample expenses
    └── theme/                       Material 3 theme
```

## Build

From this folder (the one with `settings.gradle.kts`):

| Shell | Command |
|---|---|
| Windows Command Prompt | `gradlew.bat :app:assembleDebug` |
| Windows PowerShell | `.\gradlew.bat :app:assembleDebug` |
| macOS / Linux | `./gradlew :app:assembleDebug` |

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

Tested toolchain: Gradle 9.2.1, Android Gradle Plugin 9.0.1, Kotlin 2.2.10, Compose BOM 2024.09.00,
compileSdk 36.1 (Android SDK Platform 36.1), JDK 21 for the Gradle daemon (selected by Gradle).
`local.properties` is created by Android Studio on your machine and must not be shared. If you build from the
command line before opening the project in Android Studio, Gradle stops with *SDK location not found*: open the
project once in Android Studio, or set the `ANDROID_HOME` environment variable to your Android SDK folder.

## OpenCode

`opencode.jsonc` contains the Week 1 permission rules: edits are denied, every shell command asks first, direct tool access
outside the project and direct reads of `local.properties` are denied. Start OpenCode in this folder with `opencode`.

These rules are not a complete security sandbox: an approved shell command runs with your user privileges and can write files, read local configuration, or access the network. Use **Allow once**, avoid `--auto` and **Always allow**, and review the exact command. Follow the [student workshop guide](../README.md) for the full workflow.
