---
name: review-acceptance-criteria
description: Use when a vague requirement needs to be converted into a testable acceptance criterion.
---

## Input

One vague requirement and its user flow.

## Steps

1. Mark each word or phrase you cannot check on screen.
2. Rewrite the requirement as Given / When / Then using a concrete input, action, and visible outcome.
3. Turn unresolved decisions into an open question.

## Output

One criterion and one open question.

## Recorded warm-up

This submission copy is based on the completed workspace skill at [`.opencode/skills/review-acceptance-criteria/SKILL.md`](../.opencode/skills/review-acceptance-criteria/SKILL.md). The root [`SKILL.md`](../SKILL.md) contains placeholders; the active copy has all fields but includes literal escape artifacts. Neither original was changed. This copy renders the completed content as Markdown with standard front matter.

**Actual input:** Add Expense — “Invalid amounts are handled correctly.” The user invoked the skill and requested one Given/When/Then criterion and one open question.

**Actual criterion returned:**

> **Given** the Add Expense form is open,  
> **When** the user enters `-5` as the amount and taps Save,  
> **Then** an error message is displayed and no expense is saved.

**Actual open question returned:**

> Which inputs count as "invalid" besides a negative number (zero, empty, non-numeric text, extra decimals), and should the error show inline as the user types or only after tapping Save?

The agent also reported unclear terms in its output, as requested by the skill's first step. This was an acceptance-writing exercise, not evidence that the Expense app executed the criterion. It is not a Diary test case.
