# Diary acceptance and edge-case report

## What actually ran

| Check | Result | Observation and evidence |
|---|---|---|
| Final audit Gradle assembly | PASS | `BUILD SUCCESSFUL in 23s`, 35 tasks up-to-date. [Recorded Gradle output](evidence/gradle-audit.txt) |
| Original startup before fix | FAIL (user-reported) | `NoSuchMethodError` for `FlowRow`. [Supplied Logcat excerpt](evidence/reported-flowrow-logcat.txt) |
| Earlier corrected build on physical device | PASS (startup only) | Replacement install succeeded; cold launch took 981 ms; app stayed resumed with the same PID after 10s; no fresh crash entry. [Historical command output](evidence/startup-after-fix.txt) |
| Phase 1 agent feature run | BLOCKED | ADB reported zero authorized devices during that audit. [Audit output](evidence/audit-checks.txt) |
| Phase 2 physical-phone acceptance | 19 PASS; 11 UNVERIFIED | User-reported outcomes; the agent did not run these tests. No case-by-case execution log was supplied. See the later [screenshot review](#screenshot-evidence) for visible states. |
| Built Persian text helper on host | PASS, narrow sample | String/int digits, common Arabic variants, trim, Latin case, blank input and Persian date shape passed. [Host output and inputs](evidence/audit-checks.txt) |
| Supplementary Arabic diacritic in helper | FAIL, host | Expected `a` + U+10EFC + `b` to normalize to `ab`; equality returned false. No Android search result was observed. [Host output](evidence/audit-checks.txt) |
| Network permission and backup-rule structure | PASS, static | Packaged manifest had no `INTERNET` permission and referenced both rules. All four expected paths appeared in legacy, cloud and transfer exclusions. Backup transport was not run. [Audit output](evidence/audit-checks.txt) |

**Implementation** is source-based: Implemented, Partially implemented, or Missing. **Verification** is separate: PASS/FAIL require an executed check or an explicitly attributed observed report; BLOCKED means a known prerequisite was unavailable; UNVERIFIED means the check was not executed or the observation is incomplete. BLOCKED and UNVERIFIED are both unverified against the full criterion. Code inspection, host helper checks and startup do not establish device acceptance.

## Acceptance criteria AC-01–AC-30

The user's report: **AC-01, AC-05–07, AC-08, AC-09–10, AC-11–12, AC-13, AC-15, AC-19–24, AC-25 and AC-26: PASS. AC-16: UNVERIFIED.** No failures were reported in these groups. The report does not establish additional acceptance IDs or individual variants within a grouped result. Source pointers resolve through [CHANGED_FILES.md](CHANGED_FILES.md).

| ID | Expected result | Implementation | Test outcome | Actual observation / evidence |
|---|---|---|---|---|
| AC-01 | Persian title and subtitle displayed in RTL | Implemented | PASS | User phone report, AC-01. |
| AC-02 | Fresh empty list shows `هنوز خاطره‌ای ثبت نکرده‌اید`, `۰ خاطره` and Add | Implemented | UNVERIFIED | No first-launch fixture reported. |
| AC-03 | Card shows title, time, body preview, mood and favorite state | Implemented | UNVERIFIED | No complete card-field check reported. |
| AC-04 | Add is blank with Normal mood and favorite off | Implemented | UNVERIFIED | No result reported for the full initial form. |
| AC-05 | Empty title shows `عنوان را وارد کنید`, stays on form and saves nothing | Implemented | PASS | User phone report, AC-05–07 group; Save variants unspecified. |
| AC-06 | Empty body shows `متن خاطره را وارد کنید`, stays on form and saves nothing | Implemented | PASS | User phone report, AC-05–07 group; Save variants unspecified. |
| AC-07 | Whitespace-only field triggers its required error and produces no record | Implemented | PASS | User phone report, AC-05–07 group; exact whitespace inputs unspecified. |
| AC-08 | Valid Save stores exactly one record, returns to list and shows it at top | Partially implemented | PASS | User phone report, AC-08. Filter conditions were unspecified; source preserves active filters, which can hide a new record. |
| AC-09 | Selecting a mood leaves exactly that choice selected | Implemented | PASS | User phone report, AC-09–10 group; selection sequence unspecified. |
| AC-10 | Favorite is off by default; enabling it shows the marked saved card | Implemented | PASS | User phone report, AC-09–10 group; no separate list-star case reported. |
| AC-11 | Existing card opens editor with saved fields pre-filled | Implemented | PASS | User phone report, AC-11–12 group. |
| AC-12 | Edit updates original ID/creation time with no duplicate | Implemented | PASS | User phone report, AC-11–12 group; direct UUID inspection was not reported. |
| AC-13 | Dirty Back prompts; Stay preserves, Discard exits without saving | Implemented | PASS | User phone report, AC-13; separate toolbar/system/IME cases unspecified. |
| AC-14 | Both Save actions behave the same on valid input | Implemented | UNVERIFIED | No separate parity test reported. |
| AC-15 | Saved title, body, mood and favorite survive restart | Implemented | PASS | User phone report, AC-15; does not cover preference restart persistence. |
| AC-16 | Create, view, edit, search and filter while offline | Implemented | UNVERIFIED | Explicitly unverified by the user. No airplane-mode result. |
| AC-17 | Dark setting survives reopening | Implemented | UNVERIFIED | A theme switch pass does not establish a restart result. |
| AC-18 | Large setting survives reopening | Implemented | UNVERIFIED | A size switch pass does not establish a restart result. |
| AC-19 | Queries match title or body while typing | Implemented | PASS | User phone report, AC-19–24 group; query fixtures unspecified. |
| AC-20 | Common Arabic/Persian `ي`/`ی` and `ك`/`ک` match | Implemented | PASS | User phone report, AC-19–24 group; rare U+10EFC host failure is separate. |
| AC-21 | Only records matching both search and mood remain | Implemented | PASS | User phone report, AC-19–24 group. |
| AC-22 | Clearing query keeps active mood and restores allowed cards | Implemented | PASS | User phone report, AC-19–24 group. |
| AC-23 | No matches displays `خاطره‌ای پیدا نشد` and `۰ خاطره` | Implemented | PASS | User phone report, AC-19–24 group; individual no-match origins unspecified. |
| AC-24 | Count equals cards after filters | Implemented | PASS | User phone report, AC-19–24 group. |
| AC-25 | Light/Dark changes background, cards, text and controls without changing data | Implemented | PASS | User phone report, AC-25. |
| AC-26 | Small/Large changes presentation without changing data/order | Implemented | PASS | User phone report, AC-26. |
| AC-27 | Rapid repeated Save produces one record | Implemented | UNVERIFIED | No rapid-tap result reported. |
| AC-28 | Long multiline body reopens in full | Implemented | UNVERIFIED | No long-text round trip reported. |
| AC-29 | Persian/Latin/punctuation/emoji text preserved and readable | Implemented | UNVERIFIED | No mixed-direction Android round trip reported. |
| AC-30 | Write failure reports Persian error and retains draft | Implemented | UNVERIFIED | No isolated write-failure case reported. |

## Edge cases EC-01–EC-35

| ID | Expected result | Implementation | Test outcome | Actual observation / evidence |
|---|---|---|---|---|
| EC-01 | Empty title blocks save and shows title error | Implemented | UNVERIFIED separately | Related user PASS: AC-05; no separate EC result. |
| EC-02 | Empty body blocks save and shows body error | Implemented | UNVERIFIED separately | Related user PASS: AC-06; no separate EC result. |
| EC-03 | Both empty shows both errors; no save | Implemented | UNVERIFIED | Both-empty combination not reported. |
| EC-04 | Spaces/newlines-only title or body treated as empty | Implemented | UNVERIFIED separately | Related user PASS: AC-07; exact whitespace combinations unspecified. |
| EC-05 | Trim only outer whitespace on save | Implemented | UNVERIFIED | No trim/readback result reported. |
| EC-06 | Preserve internal body line breaks | Implemented | UNVERIFIED | No multiline round trip reported. |
| EC-07 | Long title retained, card can abbreviate | Implemented | UNVERIFIED | No long-title fixture reported. |
| EC-08 | Long body kept, form scrolls | Implemented | UNVERIFIED | No long-body fixture reported. |
| EC-09 | Preserve emoji and punctuation | Implemented | UNVERIFIED | No round trip reported. |
| EC-10 | Arabic/Persian search normalization | Partially implemented | FAIL (broader host check); UNVERIFIED separately on Android | U+10EFC survived on host; user PASS on narrower AC-20. |
| EC-11 | Latin text readable in Persian UI | Implemented | UNVERIFIED | No mixed-direction visual evidence. |
| EC-12 | Repeated mood changes leave one selected | Implemented | UNVERIFIED | Related user PASS: AC-09; repeated sequence unspecified. |
| EC-13 | Favorite on/off persists | Implemented | UNVERIFIED separately | Related user PASS: AC-10 and AC-15; no separate favorite on/off replay. |
| EC-14 | Edit opens with favorite state filled | Implemented | UNVERIFIED separately | Related user PASS: AC-11; no separate favorite-prefill fixture. |
| EC-15 | Search title returns its card | Implemented | UNVERIFIED separately | Related user PASS: AC-19; title-only fixture unspecified. |
| EC-16 | Search body returns its card | Implemented | UNVERIFIED separately | Related user PASS: AC-19; body-only fixture unspecified. |
| EC-17 | No text match shows empty feedback and zero | Implemented | UNVERIFIED separately | Related user PASS: AC-23; text-only no-match condition unspecified. |
| EC-18 | Clear search restores active mood matches | Implemented | UNVERIFIED separately | Related user PASS: AC-22; no separate EC result. |
| EC-19 | Mood with no matches shows no-results text and zero | Implemented | UNVERIFIED separately | Related user PASS: AC-23; mood-only no-match condition unspecified. |
| EC-20 | Search plus mood applies both constraints | Implemented | UNVERIFIED separately | Related user PASS: AC-21; no separate EC result. |
| EC-21 | Back on pristine editor returns immediately | Implemented | UNVERIFIED | Pristine Back not reported. |
| EC-22 | Dirty Back prompts | Implemented | UNVERIFIED separately | Related user PASS: AC-13; no separate EC result. |
| EC-23 | System Back shares policy | Implemented | UNVERIFIED | System/toolbar and IME behavior unspecified. |
| EC-24 | Rapid taps cause no duplicate | Implemented | UNVERIFIED | No timing test reported. |
| EC-25 | Edit uses same ID | Implemented | UNVERIFIED separately | Related user PASS: AC-12; no direct UUID observation reported. |
| EC-26 | Reopen preserves memories | Implemented | UNVERIFIED separately | Related user PASS: AC-15; no separate EC result. |
| EC-27 | Offline core flow works | Implemented | UNVERIFIED | AC-16 explicitly unverified. |
| EC-28 | Theme choice persists | Implemented | UNVERIFIED | No preference restart reported. |
| EC-29 | Size choice persists | Implemented | UNVERIFIED | No preference restart reported. |
| EC-30 | Many records scroll with correct count | Implemented | UNVERIFIED | No synthetic bulk fixture or scroll measurement. |
| EC-31 | Write error leaves draft and shows message | Implemented | UNVERIFIED | No isolated write-failure test reported. |
| EC-32 | Read failure shows error and does not fabricate records | Implemented | UNVERIFIED | No isolated corrupted fixture reported. |
| EC-33 | Save reachable with keyboard open and no accidental navigation | Implemented | UNVERIFIED | No keyboard-open run reported. |
| EC-34 | Activity recreation retains screen/form where supported | Implemented | UNVERIFIED | Activity ViewModel supports ordinary rotation; fresh processes open the list. No recreation run reported. |
| EC-35 | Equal timestamps retain deterministic order | Implemented | UNVERIFIED | Stable sort and persisted insertion order inspected; no equal-time fixture executed. |

## Screenshot evidence

The user supplied these captures after reporting the phone results. This review adds visual evidence only; it does not change any acceptance outcome.

| Captured state | Relevant criteria and limits |
|---|---|
| [Light list](evidence/Screenshots/replica-list-light.png), [dark list](evidence/Screenshots/replica-list-dark.png), [large cards](evidence/Screenshots/replica-list-large.png) | RTL heading, visible count, cards, and display choices (AC-01, AC-03, AC-24–26). Some card fields are redacted; the captures do not show restart persistence. |
| [Blank Add form](evidence/Screenshots/replica-add.png) and [Edit form](evidence/Screenshots/replica-edit.png) | Blank fields, Normal mood and favorite off are visible in Add. The editor shows both Save controls and the mood/favorite UI (AC-04, AC-09–11, AC-14). Opening the form, prefill fidelity, and Save parity are not replayed by these captures. |
| [Required-field errors](evidence/Screenshots/replica-validation.png) and [unsaved-changes dialog](evidence/Screenshots/replica-unsaved.png) | One frame shows both required-field errors; another shows the Stay and Discard actions (AC-05–07, AC-13, EC-03). The original input, separate invalid cases, and dialog actions are not documented by these frames. |
| [Search results](evidence/Screenshots/replica-search.png) and [Happy mood filter](evidence/Screenshots/replica-mood-filter.png) | Search and mood-filter states with visible counts (AC-19–24). These are separate captures; they do not prove combined filtering, normalization, or a no-results transition. |

## Remaining manual checks

Use an authorized phone and synthetic items only. On any device with personal memories, search a unique prefix before opening cards or capturing evidence. Do not clear storage, bulk-export, restore over personal data, or display unfiltered cards in submission screenshots. Use a disposable device/profile for first-launch, fault and bulk fixtures. Delete is out of scope; synthetic saves remain unless a separate disposable environment is used.

1. **First launch and Add (AC-02–04):** In a clean synthetic profile check empty/zero/Add, all fields on a synthetic card, and the full blank form/default state.
2. **Save controls (AC-14, AC-27):** On separate synthetic drafts compare top and bottom Save, then verify rapid taps produce one record. Include separate toolbar/system Back and keyboard-open cases if desired.
3. **Offline and settings (AC-16–18):** Exercise the core flow with airplane mode and Wi-Fi off; independently check Dark and Large after restart. Restore original phone settings.
4. **Robustness (AC-28–30):** Verify long multiline and mixed-direction round trips. Use an isolated synthetic store for write/read failure, bulk data, equal timestamps, backup/restore, and direct UUID checks.

The minimum of five testable criteria with reported passes, including invalid input, is met by the user's manual evidence. Offline, the other unverified criteria, and equivalent-input behavioral comparison with the reference remain open.
