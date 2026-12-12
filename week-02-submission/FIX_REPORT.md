# Targeted RePPIT fix — FlowRow startup crash

**Outcome:** The corrected APK built, installed over the existing app with permission, and cold-launched on a physical Android device. The process remained stable for ten seconds and the fresh crash buffer was empty. This was the agent's targeted runtime check; the later phone acceptance report is separate.

## Problem and evidence

The user reported an immediate launch failure after first installing the Phase 4 APK:

```text
java.lang.NoSuchMethodError:
No static method FlowRow in
androidx.compose.foundation.layout.FlowLayoutKt
```

The reported frame was `DiaryListScreen.kt:218`, `DisplaySettings()`. This is the supplied Logcat excerpt, not a complete raw stack trace. See [reported-flowrow-logcat.txt](evidence/reported-flowrow-logcat.txt).

## Root cause and targeted correction

Gradle's `debugCompileClasspath` selected Compose Foundation Layout Android **1.7.0**, while `debugRuntimeClasspath` selected **1.9.2**. Inspection of the cached library bytecode with `javap` confirmed a signature change: runtime overloads insert an `Alignment.Vertical` parameter where the compiled caller expected integer parameters. Compilation succeeded, but Android could not resolve the older method at launch. This explains the reported exception without assuming the compile SDK warning caused it. See [compose-dependencies.txt](evidence/compose-dependencies.txt).

| Change | File within Gradle root | Check |
|---|---|---|
| Replace the display settings and list mood filter's three experimental calls with stable `Row` and `Column` layouts; retain all controls and RTL direction. | `app/src/main/java/com/example/expensetracker/ui/diary/DiaryListScreen.kt` | Review weighted two-column controls and the separate size action; build and launch. |
| Replace the editor mood selector's `FlowRow` with a full-width `Column`; remove unused experimental imports and opt-ins from both screens. | `app/src/main/java/com/example/expensetracker/ui/diary/MemoryFormScreen.kt` | Review three selectable moods; source search found no remaining `FlowRow`, `FlowColumn`, or `ExperimentalLayoutApi` in app source. Editor was not opened in the smoke run. |

The user directed this source-only correction and approved the replacement install separately. No dependency, BOM, SDK, AGP, or Gradle versions changed during the fix. No existing data was cleared or app uninstalled.

## Actual verification

- `.\gradlew.bat :app:assembleDebug`, both Android SDK environment variables set: `BUILD SUCCESSFUL in 5s`; `35 actionable tasks: 4 executed, 31 up-to-date`.
- `adb install -r`: `Performing Streamed Install`, then `Success`.
- `adb shell am start -W -n com.example.expensetracker/.MainActivity`: `Status: ok`, `LaunchState: COLD`, `TotalTime: 981`. The same PID was observed before and after the ten-second interval; `MainActivity` was resumed and the fresh `logcat -b crash` query returned no entries. Redacted original output excerpts: [startup-after-fix.txt](evidence/startup-after-fix.txt).
- The Phase 1 documentation audit built successfully without a new device launch. Finalization verified the existing APK checksum without rebuilding or reinstalling. The user later reported AC-01 and the editor-related acceptance passes listed in [TEST_REPORT.md](TEST_REPORT.md); they did not provide a new crash log.

**Remaining risks:** Debug compile/runtime versions still differ. The shared `requestScrollToItem` signature is not a full linkage audit. Narrow-screen, keyboard and other OS/device variants remain unverified. The supplementary search-mark issue and proposed correction are in [IMPLEMENTATION_PLAN.md](IMPLEMENTATION_PLAN.md).
