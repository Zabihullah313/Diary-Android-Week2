# Diary Application — PRD & Software Requirements Specification

**Course:** Modern Software Engineering for Android — Week 2  
**Challenge:** Black-Box App Replication  
**Reference application:** Diary / دفتر خاطرات  
**Implementation project:** `week-01/ExpenseTrackerStarter`  
**Document version:** 2.0  
**Status:** Approved product decisions + reference observations; ready for implementation planning  
**Language / UI direction:** Persian (Farsi), RTL  
**Platform / stack:** Android, Kotlin, Jetpack Compose, existing MVVM architecture

---

## 0. Decision record

The user explicitly confirmed these two decisions:

| ID | Decision | Status |
|---|---|---|
| D-01 | Target project | **USER-CONFIRMED:** existing `week-01/ExpenseTrackerStarter` |
| D-02 | Data persistence | **USER-CONFIRMED:** local and permanent across app restarts |

The following are project constraints or proposed defaults, not additional user confirmations:

| ID | Decision / constraint | Status |
|---|---|---|
| C-01 | Preserve existing MVVM and Compose structure | Project constraint from the supplied project instructions |
| C-02 | Do not add or upgrade dependencies without explicit approval | Project constraint from the supplied project instructions |
| C-03 | Run the real Gradle build from the actual Gradle root and report exact output | Project verification constraint |
| P-01 | Core diary features should work offline and diary data should not be uploaded remotely | Proposed consequence of the local-only product direction; confirm if the course requires otherwise |
| P-02 | Default mood, favorite state, theme, display size, sorting, validation, search normalization, and empty-state messages | Proposed product defaults to make implementation and acceptance tests deterministic; revise if reference evidence or user preference differs |

### Evidence labels

This document distinguishes five kinds of statements:

- **OBSERVED:** directly visible in the supplied Diary screenshots.
- **USER-CONFIRMED:** explicitly confirmed by the user (target project and persistent local storage).
- **PROJECT CONSTRAINT:** required by the existing project instructions.
- **PROPOSED:** a suggested product behavior for the replica. It is not a claim that the reference APK behaves this way and should be reviewed before implementation.
- **VERIFY:** a detail that still needs direct observation of the reference app or confirmation from the course staff.

Where a proposed behavior differs from the reference app, record the difference. Do not silently report a PROPOSED behavior as OBSERVED or USER-CONFIRMED.

---

# 1. Product overview

## 1.1 Product goal

Build a Persian, right-to-left Android diary application in the existing ExpenseTrackerStarter project. Users can create, view, edit, search, filter, and mark personal memories. The application provides mood selection, compact/large list presentation, and light/dark themes.

All diary data must be stored locally and remain available after the app is closed and reopened. The core diary flow must not require an internet connection.

## 1.2 Problem statement

Users need a simple way to record daily memories and find them later. The application should make entering a memory straightforward, show saved memories in an organized list, and provide practical ways to locate memories by text, mood, and favorite status.

## 1.3 Primary user

A person who wants to write and revisit personal daily memories in Persian.

## 1.4 Primary user journey

1. Open the Diary app.
2. View the memory list and current count.
3. Tap the plus action to create a memory.
4. Enter a title and body.
5. Select one mood.
6. Optionally mark the memory as a favorite.
7. Save the memory.
8. Return to the list and see the new memory.
9. Later open the memory, edit it, or find it through search/filter controls.
10. Close and reopen the app; previously saved memories remain available.

**Status:** This is the agreed target journey for the replica. It is a product requirement, not proof of every navigation detail in the reference APK.

---

# 2. Scope

## 2.1 In scope

- Diary main/list screen.
- Add-memory screen.
- Edit-memory screen (may reuse the Add form).
- Local persistent storage.
- Memory title and body.
- Exactly one mood per memory: Sad, Normal, or Happy.
- Favorite/marked state.
- Save, edit, and back actions.
- Search over title and body.
- Mood filter, including an All moods state.
- Small and Large list display modes.
- Light and Dark themes.
- Memory count.
- Empty-list, no-search-result, and no-filter-result states.
- Input validation and visible error feedback.
- Persian RTL layout and Persian UI labels.
- Offline operation for all core diary features.

## 2.2 Out of scope

Unless the course staff or user explicitly approves a change, do not implement:

- User accounts, registration, or sign-in.
- Cloud synchronization or remote backend.
- Sharing or exporting memories.
- Image, audio, video, or location attachments.
- Notifications and reminders.
- Calendar integration.
- Multi-user support.
- Trash, archive, recovery, or permanent deletion.
- Subscription, payment, or advertising.
- Features not present in the supplied screenshots or not required by the agreed flow.

Deletion is specifically out of scope. If a delete affordance is later discovered in the reference APK, record it as a difference/unknown and request a scope decision before implementing it.

---

# 3. Reference evidence

## 3.1 Main screen — OBSERVED

The supplied screenshots show:

- Persian title: **دفتر خاطرات**
- Persian subtitle: **خاطره‌های روزانه**
- A light/dark theme control with visible states **روشن** and **تیره**.
- A search field labelled **جستجو در عنوان یا متن**.
- A display-size control with visible choices **اندازه: کوچک** and **اندازه: بزرگ**.
- A mood control labelled **حال و هوا**.
- An All moods label/state: **همه حال‌ها**.
- A memory count, with examples such as **۱ خاطره** and **۲ خاطره**.
- A floating plus (`+`) action.
- Memory cards that can show title, date/time, body text, mood indicator/emoji, a star, and **نشان‌دار**.
- Both light and dark appearances.
- An example where one card appears above another. This alone does not establish a universal sort rule.

## 3.2 Add/Edit screen — OBSERVED

The supplied screenshot shows:

- A back action labelled **بازگشت**.
- A screen heading **ویرایش خاطره**.
- A top action labelled **ذخیره**.
- A section labelled **جزئیات خاطره**.
- A title field labelled **عنوان**.
- A body field labelled **متن خاطره**.
- A mood section labelled **حال و هوا**, with three choices:
  - **ناراحت**
  - **معمولی**
  - **شاد**
- A favorite/marked control labelled **نشان‌دار**, with supporting text explaining that marking helps find the memory faster.
- A bottom action labelled **ذخیره خاطره**.
- A screenshot with pre-filled title/body and the Happy mood selected. The screenshot does not prove whether this is Add mode with sample data or Edit mode for an existing memory.

## 3.3 Visual requirements — OBSERVED

- Persian language and RTL layout.
- Mood choices use text and emoji.
- The main list uses memory cards.
- Light and dark themes have distinct surfaces, backgrounds, text, and accents.
- The screenshots show sample memory text; sample content must not be hard-coded as permanent user data.

## 3.4 Observation versus behavior

A visible control establishes that the control exists. It does not by itself prove how it behaves. The behavior defined in Sections 5–9 is the agreed target for the replica. Compare it with the reference APK and document any mismatch.

---

# 4. Project and technical constraints

## 4.1 Target workspace

The implementation target is the existing project:

`week-01/ExpenseTrackerStarter`

The Gradle root is the `ExpenseTrackerStarter` directory, not necessarily the outer workshop workspace.

Before implementation, the agent must inspect the project from this Gradle root and identify:

- Existing application package and module.
- Existing Compose screens and navigation approach.
- Existing ViewModels and state holders.
- Existing model/repository/data-layer structures.
- Existing local persistence mechanism, if any.
- Existing theme definitions and typography.
- Actual `AGENTS.md` location and rules.

Do not assume the ExpenseTracker starter already contains Diary models or Diary-specific files.

## 4.2 Architecture and code boundaries

- Use Kotlin and Jetpack Compose.
- Preserve the existing MVVM architecture and naming conventions.
- Reuse the current app module and established patterns.
- Preserve the existing AppTheme system. It may be extended with Diary-specific colors/styles only when necessary and permitted by the project instructions.
- Do not rewrite unrelated starter-project components.
- Do not delete unrelated files or features without approval.
- Follow `AGENTS.md`.
- The current project instructions restrict source changes to `app/src/main`. Do not modify Gradle or other configuration files without explicit approval.
- Automated test source directories are outside that restriction unless the user/TA approves changing the rule. Until then, provide manual acceptance evidence and the required build evidence; do not silently modify test directories.

## 4.3 Dependency policy

- Do not add, remove, or upgrade dependencies without explicit approval.
- Preserve existing Gradle, Kotlin, Android Gradle Plugin, SDK, and library versions.
- Inspect existing dependencies before proposing a persistence or navigation library.
- Prefer an existing persistence solution if one is already present and suitable.
- If no suitable local persistence solution exists, first propose a no-new-dependency implementation using Android app-private storage and the platform APIs already available.
- If the agent believes Room, DataStore, Navigation Compose, or another library is necessary, it must stop and request approval before changing dependency files.

## 4.4 Reference APK restriction

- Use only normal human interaction with the installed reference app.
- Do not decompile, reverse-engineer, inspect APK internals, or provide the APK to the coding agent.
- Screenshots and manually observed results are acceptable evidence.
- Keep the reference APK outside the agent-accessible workspace.

---

# 5. Functional requirements

## 5.1 Main screen

| ID | Requirement | Status |
|---|---|---|
| FR-01 | Display the Persian title **دفتر خاطرات** and subtitle **خاطره‌های روزانه**. | OBSERVED |
| FR-02 | Display saved memories as a scrollable list of cards. | PROPOSED |
| FR-03 | A memory card displays title, date/time, body preview, mood, and favorite state. | OBSERVED UI; exact formatting PROPOSED/VERIFY |
| FR-04 | Provide a plus action that opens a blank Add Memory form. | OBSERVED control; action PROPOSED |
| FR-05 | Tapping a memory card opens that memory in Edit mode with its saved values. | PROPOSED |
| FR-06 | Provide search over title and body. | OBSERVED control; matching behavior PROPOSED |
| FR-07 | Provide a mood filter with All, Sad, Normal, and Happy options. | OBSERVED control/All label; option interaction PROPOSED |
| FR-08 | Provide Small and Large display modes. | OBSERVED control; visual effect PROPOSED |
| FR-09 | Provide Light and Dark theme choices. | OBSERVED control; persistence PROPOSED |
| FR-10 | Display the number of memories currently visible after search and mood filtering. | PROPOSED |
| FR-11 | Allow the favorite state to be toggled from the card. | PROPOSED |
| FR-12 | Show **نشان‌دار** only when a memory is marked as favorite. | PROPOSED |

## 5.2 Add and Edit form

| ID | Requirement | Status |
|---|---|---|
| FR-13 | Show title and body input fields. | OBSERVED |
| FR-14 | Allow selection of exactly one of the three moods. | OBSERVED choices; exclusivity PROPOSED |
| FR-15 | Provide a favorite/marked toggle. | OBSERVED |
| FR-16 | Provide both visible Save actions shown in the screenshot: top **ذخیره** and bottom **ذخیره خاطره**. | OBSERVED |
| FR-17 | Both Save actions perform the same save operation and validation. | PROPOSED |
| FR-18 | In Add mode, successful save creates one new memory. | PROPOSED |
| FR-19 | In Edit mode, successful save updates the existing memory and does not create a duplicate. | PROPOSED |
| FR-20 | The visible Back action and Android system Back follow the same unsaved-change policy. | PROPOSED |
| FR-21 | The form is pre-populated with the selected memory's current values in Edit mode. | PROPOSED |

## 5.3 Local persistence and offline behavior

| ID | Requirement | Status |
|---|---|---|
| FR-22 | Save memory data in app-private local storage. | USER-PROPOSED |
| FR-23 | Saved memories remain after the app is closed and reopened. | USER-PROPOSED |
| FR-24 | Create, edit, list, search, and filter work without network access. | USER-PROPOSED |
| FR-25 | Theme and display-size preferences persist across app restarts. | PROPOSED |
| FR-26 | The app does not upload diary content to a remote service. | PROPOSED |

## 5.4 Search and mood filter

| ID | Requirement | Status |
|---|---|---|
| FR-27 | Search matches both title and body text. | PROPOSED |
| FR-28 | Search updates the visible results as the query changes. | PROPOSED |
| FR-29 | Search is trimmed and case-insensitive for Latin characters. | PROPOSED |
| FR-30 | Search normalizes common Persian/Arabic character variants (`ي`/`ی`, `ك`/`ک`) and ignores Arabic diacritics. | PROPOSED |
| FR-31 | Search and mood filter are applied together using AND semantics. | PROPOSED |
| FR-32 | Selecting **همه حال‌ها** clears the mood filter but keeps the search query. | PROPOSED |
| FR-33 | Clearing the search query restores all memories allowed by the active mood filter. | PROPOSED |

---

# 6. Data model

The following is the logical data contract. The agent must inspect the existing project before deciding how to represent it in code.

## 6.1 DiaryMemory

| Field | Type | Required | Rule |
|---|---|---|---|
| `id` | Stable unique ID | Yes | Created once; never changes during edit |
| `title` | String | Yes | Trim outer whitespace; must not be empty |
| `body` | String | Yes | Trim outer whitespace; must not be empty |
| `mood` | Enum | Yes | Exactly one of `SAD`, `NORMAL`, `HAPPY` |
| `isFavorite` | Boolean | Yes | Defaults to `false` |
| `createdAt` | Timestamp | Yes | Set when memory is first created |
| `updatedAt` | Timestamp | Yes | Set on creation and refreshed after successful edit |

## 6.2 Mood mapping

| Internal value | Persian label | Suggested emoji |
|---|---|---|
| `SAD` | ناراحت | 😔 |
| `NORMAL` | معمولی | 😐 |
| `HAPPY` | شاد | 😊 |

The visible labels and emoji should match the reference screenshots where legible.

## 6.3 Persistence approach

- Store data locally in app-private storage.
- Reuse an existing suitable local persistence layer if the starter project already has one.
- If none exists, prefer a platform-supported, no-new-dependency approach after inspecting the project.
- Do not silently add Room, DataStore, or a serialization dependency.
- Writes must be safe against duplicate records caused by repeated Save taps.
- A failed write must not be reported as successful.
- On read/write failure, preserve the current UI state where possible and show a clear Persian error message.

---

# 7. Validation and form behavior

These are PROPOSED product rules for the replica. They make the specification testable but are not additional user confirmations; review them before implementation.

## 7.1 Required fields

- Title is required.
- Body is required.
- Whitespace-only title is invalid.
- Whitespace-only body is invalid.
- Leading and trailing whitespace is removed before saving.
- Internal spaces and line breaks in the body are preserved.
- Mood must have exactly one selected value. A new memory defaults to **معمولی**.
- Favorite defaults to off.

## 7.2 Validation messages

Use concise Persian validation messages:

| Condition | Message |
|---|---|
| Empty/whitespace title | `عنوان را وارد کنید` |
| Empty/whitespace body | `متن خاطره را وارد کنید` |
| Save/storage failure | `ذخیره خاطره انجام نشد. دوباره تلاش کنید` |

Validation feedback should be shown next to the relevant field or in the established app error component. Do not invent a new visual language if the starter project already has a suitable pattern.

## 7.3 Validation timing

- Validate on Save.
- Do not show an error merely because the form was first opened.
- After an error is shown, update/clear that field's error when the user corrects the value.
- Keep entered values when validation fails.
- Do not navigate away when validation fails.

## 7.4 Length and content handling

- Do not silently truncate user-entered title or body.
- Preserve multi-line body text.
- Long body text must remain readable and scrollable in the form.
- Long card text may be visually shortened with an ellipsis in the list, but opening the memory must show the full text.
- Do not introduce an arbitrary short character limit. If a technical storage or UI limit is discovered, document it and ask for approval before enforcing it.
- Support Persian, Arabic, Latin, mixed-direction text, punctuation, and emoji.

---

# 8. Save, edit, navigation, and lifecycle rules

## 8.1 Add flow

1. User taps the plus action.
2. A blank form opens.
3. Title and body are empty.
4. Mood defaults to **معمولی**.
5. Favorite defaults to false.
6. User enters valid data and taps either Save control.
7. The app creates exactly one memory with a new stable ID and timestamps.
8. The app returns to the main list.
9. The new memory appears at the top of the list.
10. The visible count is recalculated.

## 8.2 Edit flow

1. User taps a memory card.
2. The form opens in Edit mode with the memory's current values.
3. User changes one or more fields.
4. On Save, the same record is updated.
5. The stable ID and `createdAt` remain unchanged.
6. `updatedAt` is refreshed.
7. The app returns to the list and displays the updated memory in the correct sort position.
8. No duplicate memory is created.

## 8.3 Save button duplication

The reference screenshot shows both a top **ذخیره** action and a bottom **ذخیره خاطره** action.

For the replica:
- Keep both visible if the layout supports both in the observed design.
- Both invoke the same validation and save handler.
- Disable both while a save is in progress.
- Repeated rapid taps must not create duplicate memories.
- After successful save, navigate only once.

## 8.4 Back and unsaved changes

- If no form value has changed, Back returns to the list immediately.
- If the user has changed values and tries to leave without saving, show a confirmation dialog:
  - Title: `تغییرات ذخیره نشده`
  - Message: `از خروج بدون ذخیره تغییرات مطمئن هستید؟`
  - Actions: `ماندن` and `خروج`
- `ماندن` keeps the form and values.
- `خروج` discards unsaved changes and returns to the list.
- The toolbar Back and Android system Back use the same rule.

## 8.5 Sorting and timestamps

- Sort memories newest-first by `createdAt`.
- If two records have the same timestamp, use a stable deterministic secondary ordering (for example, creation sequence/ID) so the list does not jump unpredictably.
- Editing a memory does not change its `createdAt` and does not automatically move it to the top solely because it was edited.
- `updatedAt` is retained for data integrity, even if not displayed.
- Display date/time in a Persian-friendly format consistent with the screenshot and the project's supported locale APIs. Do not claim a Jalali/Gregorian rule was observed unless verified from the reference.

---

# 9. Search, filters, count, size, and theme

## 9.1 Search

- Search both title and body.
- Update results while the user types.
- Trim leading/trailing whitespace.
- Empty query means no text filter.
- Case-insensitive for Latin letters.
- Normalize common Persian/Arabic variants:
  - `ي` → `ی`
  - `ك` → `ک`
  - Ignore Arabic diacritics.
- Preserve the original saved text; normalization is for matching only.
- If no result matches, show: `خاطره‌ای پیدا نشد`.
- Clearing the query restores the results allowed by the active mood filter.

## 9.2 Mood filter

Options:

- `همه حال‌ها`
- `شاد`
- `معمولی`
- `ناراحت`

Rules:

- Default is `همه حال‌ها`.
- Selecting one mood shows only memories with that mood.
- Selecting `همه حال‌ها` removes the mood restriction.
- Changing the mood filter does not clear the search query.
- Search and mood filter combine using AND semantics.
- If no memory matches, show the same empty-results message: `خاطره‌ای پیدا نشد`.

## 9.3 Memory count

- Show the number of currently visible results after search and mood filtering.
- Count is zero when no result is visible.
- Use correct Persian singular/plural presentation:
  - `۰ خاطره`
  - `۱ خاطره`
  - `۲ خاطره` and higher, unless the reference uses a different grammatical convention.
- Use Persian digits in Persian UI where supported by the app's formatting conventions.
- The count must update when memories are created, edited, search changes, or mood filter changes.

## 9.4 Display size

- Default: `کوچک`.
- `کوچک` uses a compact card presentation with reduced card padding/vertical spacing.
- `بزرگ` uses a more spacious card presentation with increased padding and more readable text.
- Changing size does not change memory data or ordering.
- The selected size persists after app restart.
- Exact dimensions should be tuned against the screenshots; do not change unrelated screen layout.

## 9.5 Theme

- Provide explicit `روشن` and `تیره` choices.
- Default on first launch: `روشن`.
- Changing theme updates the whole Diary UI consistently.
- Selected theme persists after app restart.
- Preserve the existing AppTheme architecture; extend its tokens/styles only as needed and only within approved source boundaries.
- Theme choice must not alter memory data or current form contents.

---

# 10. Empty, error, and unusual states

These states are required in the replica even if the exact reference wording has not been confirmed. They are PROPOSED product behavior.

| State | Expected behavior |
|---|---|
| No memories on first launch | Show an empty-state message such as `هنوز خاطره‌ای ثبت نکرده‌اید` and keep the plus action available |
| Search has no matches | Show `خاطره‌ای پیدا نشد` |
| Mood filter has no matches | Show `خاطره‌ای پیدا نشد` |
| Empty title on Save | Show `عنوان را وارد کنید`; do not save |
| Empty body on Save | Show `متن خاطره را وارد کنید`; do not save |
| Both fields empty | Show both relevant validation errors; do not save |
| Storage write fails | Keep form values, show save failure message, do not claim success |
| Storage read fails | Show a clear load error; do not display fabricated sample memories |
| Very long body | Preserve full content; form remains scrollable |
| Repeated Save taps | Create/update only once |
| No network | Core features continue to work |
| Theme preference unavailable | Fall back to Light without losing diary records |
| Unknown/corrupt record field | Handle safely; do not crash the whole list if a record can be skipped or recovered safely |

Do not add a delete flow.

---

# 11. Non-functional requirements

| ID | Requirement |
|---|---|
| NFR-01 | Persian UI uses correct RTL layout and alignment. |
| NFR-02 | UI labels match the observed Persian labels. |
| NFR-03 | Light and Dark appearances are consistent across implemented screens. |
| NFR-04 | Memory data remains locally available after app restart. |
| NFR-05 | Core diary features work without network access. |
| NFR-06 | Existing MVVM and Compose patterns are preserved. |
| NFR-07 | No dependency/version changes without approval. |
| NFR-08 | User content is not silently truncated or replaced with sample data. |
| NFR-09 | Save operations do not create duplicates on repeated taps. |
| NFR-10 | UI remains usable on supported phone screen sizes and with the software keyboard open. |
| NFR-11 | Important controls have meaningful accessibility labels and adequate touch targets, using existing project conventions. |
| NFR-12 | No build/test success is claimed without executing the relevant command and recording its real output. |
| NFR-13 | Only files authorized by `AGENTS.md` may be changed. |
| NFR-14 | Reference APK is not decompiled or reverse-engineered. |

---

# 12. Acceptance criteria

Each criterion has one deterministic expected result.

## Main screen

### AC-01 — Main screen header
**Given** the app is launched,  
**When** the main screen appears,  
**Then** it displays **دفتر خاطرات** and **خاطره‌های روزانه** in Persian RTL layout.

### AC-02 — Empty list
**Given** no memories have been saved,  
**When** the main screen opens,  
**Then** the app shows `هنوز خاطره‌ای ثبت نکرده‌اید`, shows `۰ خاطره`, and keeps the plus action available.

### AC-03 — Memory card
**Given** at least one memory is stored,  
**When** the main list is displayed,  
**Then** its card shows title, date/time, body preview, mood, and favorite state.

### AC-04 — New memory form
**Given** the main screen is open,  
**When** the user taps the plus action,  
**Then** a blank form appears with title and body empty, mood set to **معمولی**, and favorite off.

## Validation

### AC-05 — Empty title
**Given** the Add form is open and the body contains non-empty text,  
**When** the user leaves the title empty and taps either Save control,  
**Then** `عنوان را وارد کنید` is shown, the form remains open, and no memory is created.

### AC-06 — Empty body
**Given** the Add form is open and the title contains non-empty text,  
**When** the user leaves the body empty and taps either Save control,  
**Then** `متن خاطره را وارد کنید` is shown, the form remains open, and no memory is created.

### AC-07 — Whitespace-only input
**Given** the Add form is open,  
**When** the title or body contains only spaces/newlines and the user taps Save,  
**Then** the corresponding required-field error is shown and no memory is created.

### AC-08 — Valid save
**Given** the Add form has a non-empty title and body after trimming,  
**When** the user selects a mood and taps Save,  
**Then** exactly one memory is stored, the app returns to the list, and the memory appears at the top.

## Mood and favorite

### AC-09 — Mood selection
**Given** the Add/Edit form is open,  
**When** the user selects one of **شاد**, **معمولی**, or **ناراحت**,  
**Then** exactly that one mood is selected.

### AC-10 — Favorite default and toggle
**Given** a new memory form is opened,  
**When** the form is first displayed,  
**Then** favorite is off; when the user enables it and saves, the saved card shows the marked/favorite state.

## Edit and navigation

### AC-11 — Edit existing memory
**Given** a memory card exists,  
**When** the user taps the card,  
**Then** the form opens with that memory's title, body, mood, and favorite state pre-filled.

### AC-12 — Update without duplicate
**Given** an existing memory is open in Edit mode,  
**When** the user changes its title and saves,  
**Then** the same memory is updated, its ID and creation time remain unchanged, and the list contains no extra duplicate.

### AC-13 — Unsaved changes
**Given** the user has changed a form field,  
**When** the user presses Back,  
**Then** a confirmation dialog offers **ماندن** and **خروج**; choosing **ماندن** keeps the form, and choosing **خروج** discards changes and returns to the list.

### AC-14 — Both Save controls
**Given** valid form data is entered,  
**When** the user taps either the top **ذخیره** or bottom **ذخیره خاطره** control,  
**Then** both controls perform the same save behavior.

## Persistence and offline

### AC-15 — Persistence after restart
**Given** a memory has been saved successfully,  
**When** the app is closed and reopened,  
**Then** the memory is still present with the same title, body, mood, and favorite state.

### AC-16 — Offline core flow
**Given** the device has no network connection,  
**When** the user creates, views, edits, searches, or filters memories,  
**Then** these operations work using local data.

### AC-17 — Theme preference persistence
**Given** the user selects Dark theme,  
**When** the app is closed and reopened,  
**Then** Dark theme remains selected.

### AC-18 — Display-size preference persistence
**Given** the user selects Large display mode,  
**When** the app is closed and reopened,  
**Then** Large display mode remains selected.

## Search, filter, and count

### AC-19 — Search title and body
**Given** memories exist with searchable text in title or body,  
**When** the user types a matching query,  
**Then** memories matching either field remain visible.

### AC-20 — Search normalization
**Given** a saved memory contains Persian text with `ی` or `ک`,  
**When** the user searches using the common Arabic variants `ي` or `ك`,  
**Then** the matching memory is still found.

### AC-21 — Combined search and mood filter
**Given** multiple memories exist with different moods and text,  
**When** the user enters a query and selects a mood,  
**Then** only memories matching both the query and selected mood are visible.

### AC-22 — Clear search while filter remains
**Given** a mood filter is active and a search query is entered,  
**When** the user clears the search field,  
**Then** all memories matching the active mood are visible.

### AC-23 — No search/filter results
**Given** no memory matches the current query/filter,  
**When** the results are displayed,  
**Then** `خاطره‌ای پیدا نشد` and `۰ خاطره` are shown.

### AC-24 — Count reflects visible results
**Given** search or mood filtering changes the visible list,  
**When** the result list updates,  
**Then** the count equals the number of visible memory cards.

## Theme and size

### AC-25 — Theme switching
**Given** the main screen is visible,  
**When** the user switches between Light and Dark,  
**Then** the app updates the background, cards, text, and controls consistently without changing diary data.

### AC-26 — Display size switching
**Given** the main screen contains at least one memory,  
**When** the user switches between Small and Large,  
**Then** card spacing/padding and text presentation change while memory content and order remain unchanged.

## Robustness

### AC-27 — Rapid repeated save
**Given** valid new-memory data is entered,  
**When** the user taps Save repeatedly in quick succession,  
**Then** only one memory is created.

### AC-28 — Long body preservation
**Given** a memory has a long multi-line body,  
**When** it is saved and reopened,  
**Then** the full body is preserved in the form even if the list card shows a shortened preview.

### AC-29 — Persian and mixed-direction content
**Given** the user enters Persian, Latin text, punctuation, and emoji,  
**When** the memory is saved and reopened,  
**Then** the content is preserved and remains readable without corrupting the stored text.

### AC-30 — Save failure
**Given** local storage reports a write failure,  
**When** the user taps Save,  
**Then** the app keeps the entered form values, shows `ذخیره خاطره انجام نشد. دوباره تلاش کنید`, and does not claim that the memory was saved.

---

# 13. Edge-case test matrix

| ID | Scenario | Expected result |
|---|---|---|
| EC-01 | Empty title | Block save; show title error |
| EC-02 | Empty body | Block save; show body error |
| EC-03 | Both empty | Show both errors; do not save |
| EC-04 | Whitespace-only title/body | Treat as empty |
| EC-05 | Leading/trailing whitespace | Trim on save |
| EC-06 | Internal body line breaks | Preserve |
| EC-07 | Long title | Do not silently truncate; verify card wrapping/truncation |
| EC-08 | Long body | Preserve full body; form scrolls |
| EC-09 | Emoji/punctuation | Preserve |
| EC-10 | Persian/Arabic character variants | Search normalization works |
| EC-11 | Latin text in Persian UI | Preserve readable mixed direction |
| EC-12 | Change mood repeatedly | Exactly one selected mood |
| EC-13 | Toggle favorite on/off | State updates and persists |
| EC-14 | Edit favorite memory | Existing favorite state is pre-filled |
| EC-15 | Search title | Matching card appears |
| EC-16 | Search body | Matching card appears |
| EC-17 | Search with no match | Empty result message and zero count |
| EC-18 | Clear search | Restore results allowed by active mood filter |
| EC-19 | Mood filter with no match | Empty result message and zero count |
| EC-20 | Search plus mood filter | Both constraints apply |
| EC-21 | Back without changes | Return immediately |
| EC-22 | Back with changes | Confirmation dialog |
| EC-23 | System Back with changes | Same confirmation policy |
| EC-24 | Rapid repeated Save | No duplicate |
| EC-25 | Edit then save | Update same ID |
| EC-26 | Close/reopen app | Memories persist |
| EC-27 | Device offline | Core flow still works |
| EC-28 | Theme change/restart | Theme persists |
| EC-29 | Size change/restart | Size persists |
| EC-30 | Many memories | List scrolls; count remains correct |
| EC-31 | Storage write error | Preserve form and show error |
| EC-32 | Storage read error | Show error; do not fabricate records |
| EC-33 | Keyboard open during save | Save remains accessible; no accidental navigation |
| EC-34 | Rotate/recreate activity | Preserve current screen/form state where supported by existing architecture |
| EC-35 | Same timestamp on multiple records | Stable deterministic ordering |

Deletion is not part of this test scope because it is out of scope.

---

# 14. Traceability matrix

| Requirement group | Acceptance criteria | Main edge cases |
|---|---|---|
| Main screen and list | AC-01, AC-02, AC-03 | EC-30 |
| Add form | AC-04, AC-08, AC-09, AC-10 | EC-01–14 |
| Validation | AC-05, AC-06, AC-07 | EC-01–08 |
| Edit/navigation | AC-11, AC-12, AC-13, AC-14 | EC-21–25 |
| Persistence/offline | AC-15, AC-16 | EC-26–27, EC-31–32 |
| Theme and size | AC-17, AC-18, AC-25, AC-26 | EC-28–29 |
| Search/filter/count | AC-19–24 | EC-15–20 |
| Robustness | AC-27–30 | EC-24, EC-31–35 |

---

# 15. UI state model

The implementation should account for the following visible states:

1. `ListEmpty` — no saved memories.
2. `ListWithData` — one or more memories.
3. `ListFiltered` — search and/or mood filter active with results.
4. `ListFilteredEmpty` — search/filter active with no results.
5. `AddFormPristine` — blank Add form, no validation errors.
6. `AddFormInvalid` — Add form with validation feedback.
7. `EditFormPristine` — existing values loaded.
8. `EditFormDirty` — one or more values changed.
9. `Saving` — save operation in progress; both Save controls disabled.
10. `SaveError` — save failed; values retained.
11. `UnsavedChangesDialog` — confirmation before discarding.
12. `LightTheme` / `DarkTheme`.
13. `SmallDisplay` / `LargeDisplay`.

These may be represented using the existing architecture; do not create unnecessary frameworks or dependencies.

---

# 16. Implementation plan proposal — approval required

This is a proposal only. The coding agent must not execute it until the user explicitly approves the plan.

| Step | Change | Likely area (inspect exact files first) | Check |
|---|---|---|---|
| 1 | Inspect existing app structure, architecture, theme, and storage | Existing app module | Report file map; no edits |
| 2 | Map ExpenseTracker starter components to Diary requirements | Existing screens/ViewModels/models | Report reuse vs replacement; no edits |
| 3 | Propose local persistence using existing capability or platform APIs | Existing data layer or new files under allowed source path | Explain dependency impact; request approval if dependency/config change is needed |
| 4 | Implement Diary memory model and repository | `app/src/main` only, subject to AGENTS | Compile/build |
| 5 | Implement main list and memory cards | Existing Compose screen structure | Compare header/card/empty state |
| 6 | Implement Add/Edit form and validation | Compose screen + ViewModel | AC-04–14 |
| 7 | Implement search, mood filter, and count | List state/ViewModel | AC-19–24 |
| 8 | Implement theme and display-size preferences | Existing theme/settings pattern | AC-17, AC-18, AC-25, AC-26 |
| 9 | Verify persistence, offline behavior, and error handling | Existing repository/storage | AC-15, AC-16, AC-30 |
| 10 | Compare with reference and review diff | App/device + Git diff | Record matching/different/incomplete |

For every step, the agent must state **Change | File | Check** and wait for approval before making that step's changes.

---

# 17. Build and verification protocol

## 17.1 Correct working directory

The workspace check identified the Gradle root as:

`week-01/ExpenseTrackerStarter`

Run the build from that directory, not from the outer workspace root.

Windows PowerShell example from the outer workshop workspace:

```powershell
Set-Location .\week-01\ExpenseTrackerStarter
.\gradlew.bat :app:assembleDebug
```

If already in the Gradle root:

```powershell
.\gradlew.bat :app:assembleDebug
```

The agent must first confirm the actual current directory and that `gradlew.bat` exists there. Do not report a build result from a different directory as the project build result.

## 17.2 Required verification after each code change

- Run `.\gradlew.bat :app:assembleDebug` from the confirmed Gradle root.
- Copy the exact command and real output.
- If it fails, report the first relevant error and do not claim success.
- Review the Git diff after each approved implementation step.
- Do not say a feature was tested unless it was actually run and observed.
- If automated test directories are prohibited by the current AGENTS instructions, do not modify them without approval. Record manual device checks and the exact build result instead.

## 17.3 Evidence log

| Field | Result |
|---|---|
| Requirement / AC ID | |
| Reference input/action | |
| Reference visible result | |
| Replica input/action | |
| Replica visible result | |
| Files modified | |
| Git diff reviewed | |
| Exact build command | |
| Exact build output | |
| Status: Pass / Fail / Blocked | |
| Remaining difference / unknown | |

---

# 18. Definition of done

The selected Diary flow is complete only when:

- The target is implemented in the confirmed ExpenseTrackerStarter project.
- The approved PRD and Specification are followed.
- At least five acceptance criteria are verified; this document provides 30.
- At least one invalid-input case is verified; this document provides empty and whitespace-only title/body cases.
- Diary data persists across app restarts.
- Core diary features work offline.
- The implementation preserves the existing MVVM/Compose structure and dependency versions.
- The code changes stay within the paths allowed by `AGENTS.md`, unless an explicit exception is approved.
- Each implementation step has an approved plan and a reviewed diff.
- The real Gradle build command and output are recorded.
- The implemented flow is compared with the reference app using equivalent inputs.
- Matching, different, incomplete, and unknown behaviors are documented honestly.
- No unsupported claim of successful testing or build is made.

---

# 19. Instructions to OpenCode / coding agent

Read this document and `AGENTS.md` before proposing implementation.

1. Treat the confirmed decisions in Section 0 as binding.
2. Treat the screenshots and Section 3 as reference evidence.
3. Do not describe PROPOSED behavior as behavior proven by the reference APK.
4. Inspect the actual ExpenseTrackerStarter project before choosing files or architecture.
5. Do not assume Diary files already exist.
6. Do not add, remove, or upgrade dependencies.
7. Do not change Gradle or SDK configuration.
8. Do not modify files outside the paths allowed by `AGENTS.md`.
9. Do not decompile or inspect the reference APK.
10. Do not modify source code during requirements review.
11. First return a concise project file map and a proposed step-by-step plan in `Change | File | Check` format.
12. Identify any conflict between this specification and `AGENTS.md`; ask before proceeding.
13. Wait for explicit user approval before changing code.
14. After each approved code change, run the exact required build command from the confirmed Gradle root and report its real output.
15. Never claim a build, test, or behavior check passed without actually executing it.

**Current authorization:** Requirements and planning only. No source-code modification is authorized by this document.
