# Week 2 submission checklist

Mapping is based on the deliverables requested for Week 2 and the finish gate in [Diary PRD V2 §18](../PRD_SPEC_Diary_v2.md#18-definition-of-done). The checked-in workshop index only covers Week 1; a separate official Week 2 rubric, submission channel, deadline, and any additional RePPIT template were not available in the workspace.

| Requirement | Submission artifact | State |
|---|---|---|
| Black-box PRD/spec with observations, constraints and IDs | [PRD_SPEC.md](PRD_SPEC.md) | Prepared |
| Approved, executed `Change \| File \| Check` sequence | [IMPLEMENTATION_PLAN.md](IMPLEMENTATION_PLAN.md) | Prepared |
| Working Diary implementation in confirmed starter | [Root README](../README.md), [CHANGED_FILES.md](CHANGED_FILES.md) | Built; corrected startup verified and core features manually reported |
| Short interaction/decision log and Agent Usage Log | [AgentUsageLog.md](AgentUsageLog.md) | Prepared; agent/model, prompts, permissions, commands and scope of cost data recorded |
| Skill Warm-Up with one criterion and one question | [SKILL.md](SKILL.md) | Prepared from actual warm-up; originals preserved |
| All 33 FRs and 14 NFRs classified | [PRD_SPEC.md](PRD_SPEC.md) | Audited, with distinct source and test statuses |
| All 30 ACs and 35 edge cases classified | [TEST_REPORT.md](TEST_REPORT.md) | 19 user-reported passes, 11 unverified; separate edge-case evidence marked |
| At least five testable and verified ACs, including invalid input | [TEST_REPORT.md](TEST_REPORT.md) | Minimum met by the user's physical-phone report; includes AC-05–07 |
| Restart persistence, offline core flow and privacy | [TEST_REPORT.md](TEST_REPORT.md), [audit evidence](evidence/audit-checks.txt) | User-reported restart pass; backup/network declarations checked; offline and backup transport unverified |
| Reference comparison | [REFERENCE_COMPARISON.md](REFERENCE_COMPARISON.md) | Visual differences documented from both sets of screenshots; equivalent-input behavioral tests remain unverified |
| RePPIT targeted crash, evidence, before/after and approval | [FIX_REPORT.md](FIX_REPORT.md), [reported Logcat](evidence/reported-flowrow-logcat.txt), [corrected launch](evidence/startup-after-fix.txt) | Prepared; corrected startup verified previously |
| Real build output and runnable artifact location | [gradle-audit.txt](evidence/gradle-audit.txt), [README.md](README.md) | Prepared; local debug APK present |
| File review and Git diff or commit | [CHANGED_FILES.md](CHANGED_FILES.md), [initial commit `4d0f8b5`](https://github.com/Zabihullah313/Diary-Android-Week2/commit/4d0f8b583c2dca567d7ec40e080e1a6789f2ce0c) | Initial completed-project snapshot; no historical starter diff |
| Sanitized evidence | [Replica captures](evidence/Screenshots/), [reference captures](evidence/Ref_Screenshots/), [command evidence](evidence/) | Nine replica and five reference screenshots reviewed and redacted. Unrelated and raw captures excluded. Full pre-fix Logcat remains unavailable. |
| Normalize supplementary Arabic marks | [IMPLEMENTATION_PLAN.md](IMPLEMENTATION_PLAN.md), [TEST_REPORT.md](TEST_REPORT.md) | Confirmed host gap; bounded correction awaits source approval |
| GitHub publication | [Diary-Android-Week2](https://github.com/Zabihullah313/Diary-Android-Week2) | Implementation and documentation polish were already on `main`; the user approved publishing the reviewed final evidence there. |

**Readiness:** The submission meets the documented acceptance-count and invalid-input minimum and includes a visual reference comparison. Offline behavior, other unverified criteria, and behavioral parity remain open. No raw screenshots or private user data are included.

## Screenshot coverage and remaining manual evidence

Use synthetic records only. Capture only approved reference views, and omit private diary content, notifications, and device identifiers.

- [x] **Replica:** Light/Dark and Small/Large lists, Add/Edit, field validation, unsaved changes, and separate search and mood-filter states.
- [x] **Reference:** Light/Dark lists, compact and large controls, search, and Edit captured for visual comparison.
- [ ] **Additional captures:** Combined search/mood and no-results states were not supplied. Pair equivalent inputs with recorded steps if behavioral comparison is needed.
- [ ] **AC-02–04 and AC-14:** First-launch empty list, complete card contents, blank form defaults, and both Save actions tested separately.
- [ ] **AC-16–18:** Core workflow with connectivity disabled, then Dark and Large preferences independently restored after restart.
- [ ] **AC-27–30:** Rapid repeated Save, long multiline and mixed-direction round trips, and write-error recovery on an isolated synthetic store.

Record the steps and observed result for each new test in [TEST_REPORT.md](TEST_REPORT.md#remaining-manual-checks). A screenshot on its own does not verify offline use, persistence, or reference behavior.
