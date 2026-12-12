# Diary — Week 2 PRD and implementation audit

Baseline: [`PRD_SPEC_Diary_v2.md`](../PRD_SPEC_Diary_v2.md). The baseline retains the full requirements, Given/When/Then tests and edge-case scenarios. This revision preserves their IDs and includes the user's physical-phone acceptance report: **19 PASS, 11 UNVERIFIED**, with no failures reported in the tested groups. See [TEST_REPORT.md](TEST_REPORT.md) for exact IDs and limits.

## Scope and evidence

**Goal:** A Persian RTL diary in the existing `ExpenseTrackerStarter` module for creating, viewing, editing, searching, filtering and marking memories. The specification requires offline operation and restart persistence for records and display preferences. The user reported that records survive restart; offline use and display-preference restoration remain unverified.

**Reference observations (baseline §3):** Persian title and subtitle; list cards showing title, date/time, text, mood, star and marked label; search, size, mood and theme controls; count and add action. The editor observation includes title/body fields, three mood choices, a marked toggle, Back, and two Save actions. The [final visual comparison](REFERENCE_COMPARISON.md) uses the later supplied screenshots and keeps behavioral conclusions separate.

**Confirmed replica decisions:** Reuse the starter module and theme architecture; store memories locally and persist them across restart; use platform `SharedPreferences` and `org.json`; keep dynamic colors off; use **دفتر خاطرات** as the app name; exclude diary files from backup; use `yyyy/MM/dd HH:mm` with Persian locale and digits; and use `خواندن خاطره‌ها انجام نشد` for read errors. Normal/off and Light/Small are the approved implementation defaults derived from V2's proposed rules, not observations of the reference. The scoped correction uses stable layouts to avoid a `FlowRow` linkage crash.

**Unknown about the reference:** Validation timing and wording; sort and tie-breaking rules; precise search equivalence; startup defaults; save/update semantics; physical layout parity; offline behavior, restart persistence and backup. See [REFERENCE_COMPARISON.md](REFERENCE_COMPARISON.md).

**Out of scope:** Accounts, remote sync, sharing/export, media or location attachments, notifications, integration with external calendars, multi-user behavior, and deletion/recovery. The app does not expose a favorite-only filter; the explicit filter requirements are text and mood.

## Functional requirements (FR-01–33)

**Baseline basis:** Observed means the PRD records a visible UI element; Proposed means specified replica behavior rather than reference evidence; Confirmed means a user-confirmed decision. **Implementation** is source-based. **Verification** distinguishes the user's manual acceptance results from host, static and earlier agent-run checks. An AC pass does not certify variants the user did not describe.

| ID | Requirement and source trace | Baseline basis | Implementation | Verification |
|---|---|---|---|---|
| FR-01 | Persian title/subtitle — `DiaryListScreen`, `strings.xml` | Observed | Implemented | User-reported AC-01 pass |
| FR-02 | Scroll saved cards — list `LazyColumn` / stable UUID keys | Proposed | Implemented | Unverified |
| FR-03 | Title, date/time, preview, mood, favorite — `MemoryCard`, `PersianText` | Observed fields; format proposed | Implemented | Unverified on device; host date format shape passed |
| FR-04 | Plus opens blank Add form — list FAB, `DiaryApp`, form VM | Observed control; proposed action | Implemented | Unverified |
| FR-05 | Card opens saved memory in Edit mode — card click, form VM | Proposed | Implemented | User-reported AC-11 pass |
| FR-06 | Search title and body — search control, list VM | Observed control; proposed matching | Implemented | User-reported AC-19 pass |
| FR-07 | All/Sad/Normal/Happy mood filter — list filter and nullable mood | Observed control/All; proposed behavior | Implemented | User-reported AC-21–24 passes; individual options unverified separately |
| FR-08 | Small/Large modes — display control and card spacing/layout | Observed options; proposed effect | Implemented | User-reported AC-26 pass; restart unverified |
| FR-09 | Light/Dark choices — theme controls, root theme | Observed options; proposed persistence | Implemented | User-reported AC-25 pass; restart unverified |
| FR-10 | Count visible matches — derived visible list and Persian digits | Proposed | Implemented | User-reported AC-24 pass; host digit check passed |
| FR-11 | Toggle favorite from card — star and UUID record update | Proposed | Implemented | Unverified |
| FR-12 | Render `نشان‌دار` only for marked records — `MemoryCard` | Proposed | Implemented | Related AC-10 user pass; unmarked-card condition unverified separately |
| FR-13 | Title and body fields — `MemoryFormScreen` | Observed | Implemented | Related user-reported AC-05–07 and AC-11 passes |
| FR-14 | Exactly one of three moods — `Mood` enum, editor selector | Observed choices; proposed exclusivity | Implemented | User-reported AC-09 pass |
| FR-15 | Favorite control on form — switch bound to draft | Observed | Implemented | User-reported AC-10 pass |
| FR-16 | Top and bottom Save actions — top bar and form button | Observed | Implemented | Unverified |
| FR-17 | Same validation/save handler for both actions — form VM `save()` | Proposed | Implemented | Unverified |
| FR-18 | Add writes one new memory — draft UUID, save gate, repository upsert | Proposed | Implemented | User-reported AC-08 pass |
| FR-19 | Edit updates same record — merge by UUID, preserve `createdAt` | Proposed | Implemented | User-reported AC-12 pass; direct UUID check unverified |
| FR-20 | Same unsaved policy for toolbar/system Back — `DiaryApp` handler | Proposed | Implemented | User-reported AC-13 pass; Back variants and platform IME dispatch unverified separately |
| FR-21 | Fill form with existing fields — `startEdit` and stored record | Proposed | Implemented | User-reported AC-11 pass |
| FR-22 | Save to app-private storage — `SharedPreferencesMemoryRepository` | App-private implementation of confirmed local storage | Implemented | Save/restart user-reported (AC-08, AC-15); storage mechanism checked in source |
| FR-23 | Saved memories survive restart — repository commit and startup load | Confirmed | Implemented | User-reported AC-15 pass |
| FR-24 | Core operations work offline — local data path | Proposed replica rule | Implemented | Unverified in airplane mode |
| FR-25 | Persist theme and size — `DiaryPreferences` and startup refresh | Proposed | Implemented | Unverified |
| FR-26 | No remote upload — local code, no `INTERNET`, backup exclusions | Proposed; exclusion approved | Implemented | Verified packaged manifest/rule structure; backup transport unverified |
| FR-27 | Match both title and body — normalized substring OR | Proposed | Implemented | User-reported AC-19 pass; fixtures not individually reported |
| FR-28 | Update results while typing — query `StateFlow` | Proposed | Implemented | Related user-reported AC-19 pass; timing not measured |
| FR-29 | Trim and ignore Latin case — `normalizeForSearch` | Proposed | Implemented | Verified on host for synthetic sample; device unverified |
| FR-30 | Normalize Arabic/Persian `ي`/`ی`, `ك`/`ک`, ignore Arabic diacritics | Proposed | Partially implemented | User-reported AC-20 pass; broader U+10EFC host case failed |
| FR-31 | Combine text and mood using AND — list predicate | Proposed | Implemented | User-reported AC-21 pass |
| FR-32 | All moods removes only mood restriction — `setMood(null)` | Proposed | Implemented | Unverified |
| FR-33 | Clear search keeps selected mood — clear action only sets query | Proposed | Implemented | User-reported AC-22 pass |

## Non-functional requirements (NFR-01–14)

| ID | Requirement and source trace | Implementation | Verification |
|---|---|---|---|
| NFR-01 | Persian RTL — root `LocalLayoutDirection`, RTL manifest support, content-aware text | Implemented | User-reported AC-01 pass; other layouts not independently verified |
| NFR-02 | Observed Persian labels — string resources and screen bindings | Implemented | Source labels checked against transcription; no visual reference parity claimed |
| NFR-03 | Consistent Light/Dark — root theme and Material 3 color scheme | Implemented | User-reported AC-25 pass; coverage of every screen and state unverified |
| NFR-04 | Local persistence across restart — synchronous commit on I/O dispatcher; reload | Implemented | User-reported AC-15 pass |
| NFR-05 | Offline core flow — app-private storage and no network path | Implemented | Unverified actual offline use |
| NFR-06 | Preserve MVVM and Compose — Activity, ViewModels, repository, original theme | Implemented | Verified by source inspection |
| NFR-07 | Preserve dependency/version policy — current toolchain and scoped edits | Implemented | Verified for audited edits/configuration; initial SDK change was manual |
| NFR-08 | Preserve user content; no sample records — full stored fields, preview-only ellipsis | Implemented | Unverified with long and mixed text |
| NFR-09 | Prevent duplicate saves — immediate save gate, stable UUID and upsert | Implemented | Unverified with rapid tapping |
| NFR-10 | Phone and IME usability — weighted rows, scrolling, inset padding | Implemented | Unverified across sizes/keyboard |
| NFR-11 | Accessible controls — Persian descriptions, selection semantics and touch targets | Implemented | Unverified with TalkBack and font scaling |
| NFR-12 | Report actual build/test output — separate host, device and review evidence | Implemented | Verified in supplied tool evidence and audit |
| NFR-13 | Limit edits to authorized paths — scoped source, docs and Git preparation | Implemented | Verified from auditable edits; no pre-implementation Git baseline |
| NFR-14 | Do not inspect/decompile the reference APK | Implemented | Verified for this session; only baseline observations used |

## Acceptance register (IDs preserved)

The full expected/actual matrix and all **EC-01–EC-35** are in [TEST_REPORT.md](TEST_REPORT.md).

| ID | Acceptance target | ID | Acceptance target |
|---|---|---|---|
| AC-01 | Persian RTL header | AC-16 | Offline create/view/edit/search/filter |
| AC-02 | First-launch empty list, zero count and Add | AC-17 | Dark setting survives restart |
| AC-03 | Card displays all required fields | AC-18 | Large setting survives restart |
| AC-04 | Add defaults: empty fields, Normal, unmarked | AC-19 | Text matches title or body |
| AC-05 | Empty title rejected | AC-20 | Common Arabic/Persian variants match |
| AC-06 | Empty body rejected | AC-21 | Search AND mood |
| AC-07 | Whitespace-only field rejected | AC-22 | Clearing query keeps mood |
| AC-08 | One valid save returns to list and shows newest entry | AC-23 | No matches, empty message and zero |
| AC-09 | Exactly one selected mood | AC-24 | Count equals result cards |
| AC-10 | Default off; saved favorite shown | AC-25 | Light/Dark updates UI without changing data |
| AC-11 | Edit pre-fills saved values | AC-26 | Size changes presentation only |
| AC-12 | Edit retains ID/creation time with no duplicate | AC-27 | Rapid Save produces one record |
| AC-13 | Back prompts; Stay preserves, Discard exits | AC-28 | Long multiline body is preserved |
| AC-14 | Both Save controls behave alike | AC-29 | Mixed-direction text is preserved/readable |
| AC-15 | Saved fields survive restart | AC-30 | Failed write retains draft and shows error |

## Documented qualifications

- Successful save updates the shared repository and closes the editor. Results are ordered newest-first by creation time, with persisted insertion order breaking ties. Active filters remain in effect; a saved entry outside the filter will be hidden. AC-08 is therefore **partially implemented** if its visibility guarantee is read without a filter precondition. Candidate specification clarification: explicitly require the record to match current filters, or test with search empty and **همه حال‌ها**.
- Search normalizes compared strings without changing stored text. The supplementary-diacritic gap is a verified host failure, separate from the narrower common-variant AC-20. The proposal awaits approval in [IMPLEMENTATION_PLAN.md](IMPLEMENTATION_PLAN.md).
- Drafts are retained while the Activity's ViewModel survives; process death intentionally falls back to the list. There is no documented Jalali calendar guarantee.
- The packaged backup declarations were checked. Real OS backup and restore, offline use (AC-16), the other unverified criteria and equivalent-input behavioral comparison remain open. The user-reported results meet the minimum acceptance count and cover invalid input.
