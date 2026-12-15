Pipeline key: KEEP-2

## Overview
Implement KEEP-138 entirely in the frontend: compute whether the in-memory `tasks` array contains any completed items and reflect that by disabling the “Clear completed” button (and styling it) to prevent no-op or accidental destructive clicks. Update the button state from the existing `renderTasks()` flow so it stays correct after load/add/toggle/delete/clear as well as filter/search changes. Add a defensive guard in the click handler so the API call is never issued while the button is disabled. Finish with a small automated test to lock the UI behavior.

## Story breakdown

### KEEP-138 — Disable/hide “Clear completed” when there are no completed tasks

1. **Update Clear Completed button state during render**
   - **Description:** Add logic in `renderTasks()` (or a small helper called by it) to compute `hasCompleted = tasks.some(t => t.done)` and set `clearCompletedButton.disabled = !hasCompleted`. Ensure this is based on the full `tasks` list (not the filtered/search-displayed list) so the state is correct even when the current view shows no completed tasks.
   - **Files:**
     - `src\main\resources\static\app.js`
   - **Done when:** With zero completed tasks loaded, the “Clear completed” button is disabled; after toggling any task to done, it becomes enabled immediately without reload.
   - **Estimate:** S

2. **Prevent API calls when the button is disabled**
   - **Description:** Update the `#clear-completed` click handler to no-op when `clearCompletedButton.disabled` is true. (Optional: also add an early return inside `clearCompletedTasks()` if there are no completed tasks, but the handler guard is required by the design.)
   - **Files:**
     - `src\main\resources\static\app.js`
   - **Done when:** When the button is disabled, clicking it does not send `DELETE /api/tasks?done=true` (can be verified via browser devtools network tab).
   - **Estimate:** S

3. **Add disabled styling and (optionally) initial disabled markup**
   - **Description:** Add CSS for the disabled state (e.g., `button:disabled` or `.clear-completed:disabled`) to visually communicate non-actionable status (muted colors, opacity, `cursor: not-allowed`) and ensure `:hover` styles don’t override it. Optionally add `disabled` to the button in `index.html` to avoid a brief enabled flash before JS runs.
   - **Files:**
     - `src\main\resources\static\style.css`
     - `src\main\resources\static\index.html` (optional)
   - **Done when:** The disabled “Clear completed” button is visibly muted and does not adopt hover styling; enabled state still matches the existing visual style.
   - **Estimate:** S

4. **Add automated tests for Clear Completed enabled/disabled behavior**
   - **Description:** Add a lightweight frontend test harness (plain JS) that exercises the state update logic and click-guard behavior, runnable with the existing Maven test phase. Focus on two cases: (1) no completed tasks -> disabled, and click does not invoke clear; (2) at least one completed task -> enabled, and click invokes clear handler.
   - **Files:**
     - `src\test\java\...` (only if the project already has a pattern for static-resource tests), otherwise
     - `src\test\resources\...` plus any existing test runner hooks used by the repo
     - `pom.xml` (only if required to wire an existing JS test runner; do not introduce a new framework unless already present)
   - **Done when:** `mvn test` includes a test that fails if the “Clear completed” button can be clicked while disabled or if it remains enabled when no tasks are completed.
   - **Estimate:** M

## Dependencies and risks
- **Risk:** The repo may not currently have a JavaScript/unit-test setup for static UI behavior; keep the test minimal and aligned with existing tooling (avoid adding new frameworks unless already present).
- **Risk:** Button state must be computed from the full `tasks` array, not `visibleTasks()`, or it will behave incorrectly under filters/search.

## Overall implementation order
1. KEEP-138
