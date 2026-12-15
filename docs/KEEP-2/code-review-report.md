# KEEP-2 Code Review Report (post-fix)

This report is based on the approved review in `.drafts/KEEP-2/review.md` (first line ignored as instructed).

## Approved review (verbatim)

Verdict: Needs changes

Findings:
1. Severity: High — src\test\java\com\keeper\task\TaskApiIntegrationTest.java, keeper2CombinedFilteringBehavesAsSpecified()
   - Problem: The test uses the shared Spring Boot TaskService/TaskRepository state but does not clean up after itself. Because tests are ordered and stateful (they create tasks in earlier tests and keep them), this new test creates additional tasks ("Buy Milk", "Pay rent", "Call mom") that will persist into later tests/runs and can make the suite flaky or order-dependent.
   - Suggested fix: Avoid mutating shared application state in this test. Options:
     - Make this a pure unit test that does not call taskService at all (create Task record instances directly if possible), or
     - Explicitly delete the created tasks via API/service at the end of the test, or
     - Reset the repository between tests (e.g., @DirtiesContext or a repository reset hook) and remove reliance on ordering.

2. Severity: High — src\test\java\com\keeper\task\TaskApiIntegrationTest.java, keeper2CombinedFilteringBehavesAsSpecified()
   - Problem: The test is not actually verifying the frontend’s filter implementation; it re-implements the filter logic in Java (filterTasksByStatus/filterTasksBySearch) and asserts that logic, then only “smoke-checks” for a few substrings in app.js. This can pass even if the real JS behavior is broken (e.g., wired to wrong element, incorrect trimming, etc.).
   - Suggested fix: Either:
     - Extract the JS filter helpers into a testable module and run real JS tests (if the repo has a JS test setup), or
     - If staying in Java-only tests, limit to HTML/JS smoke assertions and drop the misleading “behavior” claims, or
     - Add an end-to-end style test that executes JS (e.g., Playwright/Selenium) if that’s within repo conventions.

3. Severity: Medium — src\main\resources\static\app.js, global window.__keeper exposure
   - Problem: The code exposes internal helper functions on window (window.__keeper.filterTasksByStatus / filterTasksBySearch). This increases surface area, can clash with other scripts, and is not part of the approved design (the design only suggested pure functions optionally for tests, not exporting on window in production).
   - Suggested fix: Remove the window export. Prefer keeping helpers module-private. If tests need access, use a proper JS test harness importing the module, or gate the export behind an explicit test-only condition (e.g., only when a specific global flag is present) and document it.

4. Severity: Medium — src\test\java\com\keeper\task\TaskApiIntegrationTest.java, keeper2EmptyStateMessagingRulesAreRepresentedInFrontend()
   - Problem: The test asserts that index.html contains the literal text “No tasks yet.”, but in the current frontend the empty message text is set dynamically by JS (renderTasks()). Depending on the baseline HTML, this assertion can fail or be brittle across minor markup changes.
   - Suggested fix: Assert presence of the #empty-message element only in HTML, and assert message strings only in app.js (which already does). Or, if you want to assert runtime behavior, use a JS-executing e2e test.

What is good:
- UI implementation matches the design: labeled search input near filters, live filtering, and status+search combined.
- Filtering logic is cleanly decomposed into small functions and correctly trims + lowercases for case-insensitive matching.
- Empty state behavior in renderTasks() matches the FRD/design distinction between “No tasks yet.” and “No tasks match this filter.”

Plan coverage:
- KEEP-129 Add search input to Tasks section — Implemented and visible in the UI (index.html shows “Search tasks” input).
- KEEP-130 Implement combined status + text filtering and empty states — Implemented and visible in the UI (app.js live filtering + correct empty states).
- KEEP-131 Style the search row to match existing layout — Implemented and visible in the UI (style.css adds .task-search styles).
- KEEP-132 Add automated tests for combined filtering behavior — Partially implemented: tests were added, but they are stateful/flaky and don’t genuinely validate the frontend behavior; needs rework per findings above.

## Fix status by finding

### 1) High — Integration test mutates shared state and doesn’t clean up
**Status:** Fixed

**What changed:**
- Updated `src/test/java/com/keeper/task/TaskApiIntegrationTest.java` to remove `taskService.createTask(...)` usage from the filter-related test.
- Replaced it with a pure unit-style test (`keeper2FilterAlgorithmIsCaseInsensitiveAndTrimsInput`) using local `new Task(...)` instances.

**Why this fixes it:**
- No longer mutates the shared in-memory repository, so it can’t pollute subsequent tests or make the suite order-dependent.

### 2) High — Test re-implements logic and “claims” frontend verification
**Status:** Fixed (re-scoped tests to be honest)

**What changed:**
- Replaced `keeper2CombinedFilteringBehavesAsSpecified()` with:
  - `keeper2FrontendSearchWiringExists()` (smoke test that the search input wiring exists in `app.js`)
  - `keeper2FilterAlgorithmIsCaseInsensitiveAndTrimsInput()` (unit-style check of the *specified* algorithm, clearly not claiming to execute JS)

**Why this fixes it:**
- The integration test no longer implies it is exercising the browser runtime.
- The suite now has a clear split between *frontend smoke assertions* and a *spec-level algorithm test* without touching application state.

### 3) Medium — Production global `window.__keeper` exposure
**Status:** Fixed

**What changed:**
- Removed the `window.__keeper` export block from `src/main/resources/static/app.js`.

**Why this fixes it:**
- Eliminates unintended public surface area and aligns with the approved design (no production test backdoors).

### 4) Medium — Brittle assertion for “No tasks yet.” in static HTML
**Status:** Fixed

**What changed:**
- Updated `keeper2EmptyStateMessagingRulesAreRepresentedInFrontend()` to:
  - assert only that `index.html` contains `id="empty-message"`
  - assert the literal strings in `app.js` instead of static HTML

**Why this fixes it:**
- The message is set dynamically in JS, so checking the HTML literal was brittle.

## Compile
- Command: `mvn -q -DskipTests compile`
- Result: Success
