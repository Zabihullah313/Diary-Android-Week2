# Agent Usage Log — Week 2 Diary

## Context and tool identity

- Agent harness: OpenCode. `opencode.cmd --version` actually returned `opencode v2.4.3` during this audit. Earlier session-specific CLI versions were not independently recorded.
- Current model: GPT-6.2 Sol, OpenAI, model ID `gpt-6.2-sol` (session metadata). Earlier provider transitions, exact UI agent mode, and any fallback model were not recorded in the supplied history.
- Platform: Windows, PowerShell. Input context included `AGENTS.md`, the two Diary PRDs, existing starter source, Gradle/SDK settings, user approvals, the completed skill and the Phase 5 crash report. The reference APK was not supplied to the agent.
- Connection issues: The history shows repeated short prompts and later `OK` replies. No provider error code, outage cause, duration or fallback is documented; those exchanges alone do not prove a connection failure.

## Prompt and decision record

| Interaction | Prompt / decision from history | Executed action and result |
|---|---|---|
| Project rules | “Read AGENTS.md only. List all project rules you will follow.” | The tool transcript shows a read of `AGENTS.md`; there is no corresponding write evidence in that turn, despite an earlier narrative claim that it had been rewritten. The current file still contains literal formatting escapes. |
| Skill Warm-Up | `@review-acceptance-criteria`; Add Expense; “Invalid amounts are handled correctly”; one Given/When/Then and one open question. | Invoked the existing skill. Actual output used amount `-5`, Save, error displayed and no expense saved. The one open question asked which other inputs count as invalid and when errors should appear. No app behavior was tested in the warm-up. See [SKILL.md](SKILL.md). |
| Black-box requirements review | Read the Diary PRD and distinguish observed UI from inferred behavior; no implementation. | Read PRD and project instructions; identified unresolved behavior, then reviewed V2 and mapped the actual target structure. |
| Implementation authorization | User confirmed the starter target, permanent local persistence, SharedPreferences/JSON, manual tests, theme and naming choices, and backup exclusion. | Initial `opencode.jsonc` edit deny blocked Step 1; no source write. The user changed edit to `ask`, and explicitly approved the new model file. Shell permission remained `ask` in the project config. |
| Batches | User approved Steps 2–5, 6–7, and 8–12 after earlier steps were reviewed. | Executed batches sequentially with builds. Existing Expense files were kept. The exact steps and checks are in [IMPLEMENTATION_PLAN.md](IMPLEMENTATION_PLAN.md). |
| Targeted correction | User supplied `NoSuchMethodError` for `FlowRow` at `DiaryListScreen.kt:218`, directed a bounded source fix; explicitly approved ADB replacement install after the build. | Compared resolved dependencies and bytecode signatures, changed two UI files, built and installed with `-r`, then measured one successful cold startup. [FIX_REPORT.md](FIX_REPORT.md) |
| Submission Phase 1 | Review the implementation and prepare a submission package. | User approved the folder. The agent ran Gradle, host helper and backup declaration checks. ADB found no authorized device. |
| Submission Phase 2 | “Treat these as user-reported manual test results, not agent-executed automated tests.” User approved document finalization and a local initial commit, reserving remote publication. | Recorded 19 user-reported phone passes and 11 unverified criteria in [TEST_REPORT.md](TEST_REPORT.md). No new agent feature tests or production source changes. The existing APK was inspected without rebuilding or reinstalling. |
| Submission polish | User reported pushing the completed project to GitHub and approved a documentation-only local commit. | Inspected the repository, indexed submission documents in the [root README](../README.md), and updated the evidence checklist. The configured origin matched the supplied repository, and the local upstream ref matched the initial commit before these edits. No new app test or push. |

## SDK and verification commands

Commands were run from the actual `ExpenseTrackerStarter` root unless noted.

| Command or operation | Actual result |
|---|---|
| `git status --short --branch` before repository preparation | `fatal: not a git repository (or any of the parent directories): .git`. In Steps 1 and 2, `git diff --no-index -- /dev/null <new-file>` displayed each new-file diff and returned 1 for differences. There is no pre-implementation commit. |
| First `.\gradlew.bat :app:assembleDebug` | `SDK location not found`; `BUILD FAILED in 27s`. |
| Same build with both SDK environment variables pointed to the locally installed SDK | `Failed to find Platform SDK with path: platforms;android-36.1`; `BUILD FAILED in 23s`. The manifest download errors and SDK XML warning also appeared. |
| Manual SDK recovery | The user reported `BUILD SUCCESSFUL in 17s` and `35 actionable tasks: 22 executed, 13 up-to-date`; this is user-reported output, not a tool-run baseline. Current source and packaged manifest show target 37 (the earlier manual summary stated 36) and compile 37. The agent did not make those SDK changes. |
| Per-step `.\gradlew.bat :app:assembleDebug` | Actual build observations retained in the session are summarized in [IMPLEMENTATION_PLAN.md](IMPLEMENTATION_PLAN.md), not recreated as full transcripts. |
| `.\gradlew.bat :app:dependencyInsight --configuration debugCompileClasspath --dependency androidx.compose.foundation:foundation-layout` and the corresponding `debugRuntimeClasspath` invocation | 1.7.0 at compile, 1.9.2 at runtime. `javap` on the cached library AAR contents showed the differing `FlowRow` signatures. |
| `adb install -r`, `adb shell am start -W`, `pidof`, Activity dump and timestamp-filtered crash log | `Success`, cold launch `Status: ok`, unchanged PID after 10s; resumed Activity and no fresh crash entries. Serial and Activity identifiers omitted from the evidence copy. |
| Phase 1 audit `.\gradlew.bat :app:assembleDebug`, SDK variables set | `BUILD SUCCESSFUL in 23s` (`35 actionable tasks: 35 up-to-date`). See [full audit output](evidence/gradle-audit.txt). |
| Phase 1 `adb get-state`, `adb shell pm path com.example.expensetracker`, and filtered `adb devices` | No devices/emulators found; zero authorized devices. The later phone acceptance was performed and reported separately by the user. |
| Packaged manifest/rules inspection and JShell compiled-class check | Zero Internet permissions, both rule references, four exclusions in each rule scope; common normalization passed, supplementary mark test failed. See [audit evidence](evidence/audit-checks.txt). |
| Phase 2 `Get-Item` and `Get-FileHash -Algorithm SHA256` on the existing debug APK | File present, 11,112,258 bytes; checksum matched the Phase 1 audit. See [README.md](README.md#project-and-build). |
| Phase 2 `git rev-parse --show-toplevel` and `git config --get user.name` / `user.email` | Neither the outer workspace nor the Gradle root was in Git. Name and email were already configured; identity values are not copied here. |

## Files and usage evidence

Read this audit: the workspace rules/V2; both skill files; workshop index and Week 1 instructions/log template; Diary screens, ViewModels, models, repositories, preferences, utilities, app entry point, original theme, strings, manifest, Android backup rules, and Gradle configuration. Project inventory and packager output were also checked. Source files modified across implementation and the documentation written now are listed in [CHANGED_FILES.md](CHANGED_FILES.md).

`opencode.cmd stats --cost --project . --limit 5` from the workspace root reported **2026 so far, current project**: 621.6k input, 50.1k output, 44.3k reasoning, 11.4m cache-read, 0 cache-write, 94.8% cached input and displayed estimate **$0.00**. These are aggregate CLI-reported values, not this turn's token count or a billing statement. Per-turn/session totals and actual provider charge were not shown.
