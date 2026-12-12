# Changed files and provenance

The Gradle root is `ai-assisted-android-development-main/week-01/ExpenseTrackerStarter/`, relative to the repository root. In the first two tables, paths are **relative to that Gradle root**. File presence was checked against the project and the session edit record. The [initial commit](https://github.com/Zabihullah313/Diary-Android-Week2/commit/4d0f8b583c2dca567d7ec40e080e1a6789f2ce0c) captures the completed project; there is no Git baseline for the starter or intermediate phases.

## Added application source

| File | Purpose |
|---|---|
| `app/src/main/java/com/example/expensetracker/data/DiaryMemory.kt` | UUID-based model, mood enum, favorite, creation/update timestamps. |
| `app/src/main/java/com/example/expensetracker/data/MemoryRepository.kt` | Repository interface and categorized storage errors. |
| `app/src/main/java/com/example/expensetracker/data/SharedPreferencesMemoryRepository.kt` | Private JSON storage, serialized upserts, safe handling of read/write failures. |
| `app/src/main/java/com/example/expensetracker/data/DiaryPreferences.kt` | Private Light/Dark and Small/Large settings. |
| `app/src/main/java/com/example/expensetracker/util/PersianText.kt` | Persian digits, search normalization, locale-aware timestamp formatting. |
| `app/src/main/java/com/example/expensetracker/ui/diary/DiaryListViewModel.kt` | Reactive list, filters, count, sort, favorite, settings and errors. |
| `app/src/main/java/com/example/expensetracker/ui/diary/MemoryFormViewModel.kt` | Add/Edit draft state, validation, save gate, retry and completion. |
| `app/src/main/java/com/example/expensetracker/ui/diary/DiaryListScreen.kt` | Main screen and controls; later corrected to use stable layouts. |
| `app/src/main/java/com/example/expensetracker/ui/diary/MemoryCard.kt` | Card, date/mood/favorite presentation and actions. |
| `app/src/main/java/com/example/expensetracker/ui/diary/MemoryFormScreen.kt` | Shared editor; later corrected to remove the experimental layout in the mood selector. |
| `app/src/main/java/com/example/expensetracker/ui/diary/DiaryApp.kt` | RTL, shared theme, screen routing, Back and discard confirmation. |

## Modified application files

| File | Purpose |
|---|---|
| `app/src/main/java/com/example/expensetracker/MainActivity.kt` | Replace launcher content with `DiaryApp`; wire Activity ViewModels and shared storage. |
| `app/src/main/res/values/strings.xml` | Persian app name, labels, accessibility text and messages. |
| `app/src/main/res/xml/backup_rules.xml` | Exclude both diary preference XML files and their `.bak` companions from legacy backup. |
| `app/src/main/res/xml/data_extraction_rules.xml` | Same exclusions for modern cloud backup and device transfer. |

The manifest already referenced both backup files; it was inspected without modification. The original Expense model, list, ViewModel and shared theme were preserved. `app/build.gradle.kts` differs from the original starter's SDK values; the user reported a manual SDK resolution, and the current source has compile and target 37. The project permission file `opencode.jsonc` reflects the user's edit-deny to edit-ask change. These two files are not recorded as agent edits in the implementation. No production source changed during either submission phase.

## Submission and Git preparation

Paths below are relative to the **repository root**. The user expressly approved the folder outside `app/src/main` and the Phase 2 finalization of nine documents. The skill and evidence files were preserved.

| Path | Purpose |
|---|---|
| `README.md` | Repository landing page; project, setup, results, limitations, and submission links. |
| `.gitignore` | Scope the outer repository to the Diary starter, submission, instructions and skills; exclude local/generated/private material. |
| `week-02-submission/PRD_SPEC.md` | Scope, decisions, 33 FRs, 14 NFRs, 30 AC IDs and evidence distinctions. |
| `week-02-submission/IMPLEMENTATION_PLAN.md` | Actual sequence, approvals, builds and bounded follow-up proposal. |
| `week-02-submission/AgentUsageLog.md` | Agent/model, prompts, decisions, permissions, commands and obstacles. |
| `week-02-submission/TEST_REPORT.md` | All 30 ACs and 35 ECs, user-reported phone results, and remaining manual checks. |
| `week-02-submission/REFERENCE_COMPARISON.md` | Text/control comparison and unverified visual/behavioral evidence. |
| `week-02-submission/FIX_REPORT.md` | RePPIT targeted crash diagnosis, correction and runtime outcome. |
| `week-02-submission/CHANGED_FILES.md` | This inventory and Git limitations. |
| `week-02-submission/README.md` | Overview, architecture, build instructions and APK path. |
| `week-02-submission/SKILL.md` | Clean submission copy of the completed skill and actual warm-up. |
| `week-02-submission/SUBMISSION_CHECKLIST.md` | Mapping of requirements and outstanding work. |
| `week-02-submission/evidence/gradle-audit.txt` | Fresh Gradle command and full tool output. |
| `week-02-submission/evidence/reported-flowrow-logcat.txt` | Supplied pre-fix Logcat excerpt; full raw stack unavailable. |
| `week-02-submission/evidence/compose-dependencies.txt` | Recorded dependency and method signature evidence. |
| `week-02-submission/evidence/startup-after-fix.txt` | Historical build/install/startup results, redacted. |
| `week-02-submission/evidence/audit-checks.txt` | Device availability, host checks, manifest/rules, APK hash, CLI stats. |
| `week-02-submission/evidence/Screenshots/` | Nine cropped replica captures, with record text and entered queries masked where visible. |
| `week-02-submission/evidence/Ref_Screenshots/` | Five cropped and redacted reference captures. |

The submission includes the Android source/resources, tests, wrapper and Gradle files; the existing `ai-assisted-android-development-main/.gitattributes` for wrapper line endings and binary assets; `AGENTS.md`; `PRD_SPEC_Diary_v2.md`; the root skill template and completed `.opencode/skills/review-acceptance-criteria/SKILL.md`; and this folder. Unrelated workshop files, raw screenshots, the generated APK, private app data and raw session exports are excluded.
