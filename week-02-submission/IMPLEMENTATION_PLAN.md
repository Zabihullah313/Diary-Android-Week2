# Actual implementation and approval record

This is a retrospective of the steps executed, not authorization for new source changes. Paths abbreviated below are expanded in [CHANGED_FILES.md](CHANGED_FILES.md).

| Phase / step | Change | File | Check / observed outcome | Approval and state |
|---|---|---|---|---|
| Planning / 0 | Read instructions and PRD, map the Week 1 starter, establish the Gradle root, attempt a baseline build | `AGENTS.md`, `PRD_SPEC_Diary_v2.md`, starter source/configuration | Git unavailable. Initial baseline failed: SDK location missing; a rerun with the located SDK failed for `platforms;android-36.1`. User later supplied a manual baseline success in 17s. | Read-only plan completed; user approved target and storage choices. |
| 1 | Add UUID model, mood names/emoji, favorite and timestamps | `data/DiaryMemory.kt` | Reviewed file and `git diff --no-index`; `BUILD SUCCESSFUL in 4s`. | User explicitly approved creation after edit permission changed to ask. Completed. |
| 2 | Add Persian digit conversion, comparison normalization, locale date/time | `util/PersianText.kt` | Initial compile exposed deprecated `Locale` constructor; final run built in 2s. Phase 2 reused the file and rebuilt in 1s. | User approved Step 2 and later included it in the batch; no overwrite. |
| 2 / 3 | Persist UUID records with JSON in private storage; serialize writes and report failures | `data/MemoryRepository.kt`, `data/SharedPreferencesMemoryRepository.kt` | `BUILD SUCCESSFUL in 4s`. | Approved batch. Completed. |
| 2 / 4 | Persist theme and display size with defaults | `data/DiaryPreferences.kt` | `BUILD SUCCESSFUL in 3s`. | Approved batch. Completed. |
| 2 / 5 | Add Persian screen labels and messages, update app name | `res/values/strings.xml` | `BUILD SUCCESSFUL in 3s`. | Approved batch. Completed. |
| 3 / 6 | Derive list, sort, search, moods, count, favorite and preferences state | `ui/diary/DiaryListViewModel.kt` | Initial build 4s, final build 3s. | Steps 6–7 batch approved. Completed. |
| 3 / 7 | Manage Add/Edit draft, validation, stable save ID and one-shot success | `ui/diary/MemoryFormViewModel.kt` | Initial and final builds 3s each. | Approved batch. Completed. |
| 4 / 8 | Compose RTL list and cards | `ui/diary/DiaryListScreen.kt`, `ui/diary/MemoryCard.kt` | `BUILD SUCCESSFUL in 4s`. | Steps 8–12 and backup exclusions approved. Completed. |
| 4 / 9 | Compose shared Add/Edit form | `ui/diary/MemoryFormScreen.kt` | `BUILD SUCCESSFUL in 3s`. | Approved batch. Completed. |
| 4 / 10 | Wire Activity, shared repository, theme and route; exclude diary backup data | `MainActivity.kt`, `ui/diary/DiaryApp.kt`, `res/xml/backup_rules.xml`, `res/xml/data_extraction_rules.xml` | `BUILD SUCCESSFUL in 4s`. | Approved batch. Completed. |
| 4 / 11 | Centralize Back handling and show Persian discard confirmation | `ui/diary/DiaryApp.kt` | `BUILD SUCCESSFUL in 3s`. | Approved batch. Completed. |
| 4 / 12 | Wire search/filter/display controls and error messages | `ui/diary/DiaryListScreen.kt`, `ui/diary/DiaryApp.kt`, `ui/diary/MemoryFormScreen.kt` | Initial/final builds 4s, APK generated. Pre-fix physical launch subsequently failed. | Approved batch. Completed; runtime issue handled separately. |
| Runtime correction | Remove incompatible `FlowRow` calls from list and editor | `ui/diary/DiaryListScreen.kt`, `ui/diary/MemoryFormScreen.kt` | Resolved dependency and signature checks, build 5s, `adb install -r` success, startup smoke passed. | User directed bounded fix; approved install separately. Completed. |
| Submission Phase 1 | Audit source and evidence; run build and static/host checks | `week-02-submission/` | Build 23s; manifest checks passed; U+10EFC host check failed; agent ADB showed no device. | New folder approved. |
| Submission Phase 2 | Record user phone results; review existing artifact and prepare initial local snapshot | `week-02-submission/`, workspace `.gitignore` and Git index | 19 user-reported passes, including invalid input; offline unverified. Existing APK checksum matches Phase 1. | Finalization and local Git approved. No source changes or remote publication. |

## Proposed follow-up — not approved or executed

| Change | File | Check |
|---|---|---|
| Extend search-only normalization to ignore supplementary Arabic combining marks without removing original saved text or unrelated marks. | `app/src/main/java/com/example/expensetracker/util/PersianText.kt` within the Gradle root | Rerun the U+10EFC host case and common Arabic/Persian, Latin, empty input, and non-Arabic mark cases. Run `.\gradlew.bat :app:assembleDebug`, then verify AC-20 on a device with synthetic text. |

The PRD also says a saved memory appears at the top, while the approved navigation behavior preserves filters. Current behavior makes it newest-first among matching memories. Resolve that wording before considering any behavior change.
