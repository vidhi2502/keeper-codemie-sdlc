# KEEP-2 Changes Summary

Grouped by story.

## KEEP-128 — Search box to filter tasks by text

### Frontend (implementation)
- `src/main/resources/static/index.html`
  - (Implemented earlier in the story) Added labeled `#task-search` input near the status filters.
- `src/main/resources/static/style.css`
  - (Implemented earlier in the story) Added minimal styles for the search row.
- `src/main/resources/static/app.js`
  - **Changed in this step (review fixes):** removed `window.__keeper` global exports of internal helpers.
  - Why: review finding #3 requested no production exposure of internals.

### Tests (review fixes)
- `src/test/java/com/keeper/task/TaskApiIntegrationTest.java`
  - Reworked KEEP-2 search/filter tests to avoid mutating shared `TaskService` state.
  - Replaced the stateful/misleading `keeper2CombinedFilteringBehavesAsSpecified()` test with:
    - `keeper2FrontendSearchWiringExists()` (smoke assertions on `app.js`)
    - `keeper2FilterAlgorithmIsCaseInsensitiveAndTrimsInput()` (pure unit-style test using local `Task` instances)
  - Adjusted `keeper2EmptyStateMessagingRulesAreRepresentedInFrontend()` to stop asserting dynamic message text in static HTML.

## Review documentation
- `docs/KEEP-2/code-review-report.md`
  - Captures the approved review findings and exactly how each was fixed.
- `docs/KEEP-2/changes-summary.md`
  - This file: lists changed files and rationale.
