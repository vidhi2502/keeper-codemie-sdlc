Pipeline key: KEEP-2

## Overview
Implement KEEP-128 entirely on the frontend by adding a search input to the Tasks section and extending the existing client-side filtering logic. Update `visibleTasks()` to apply the current status filter first and then apply a trimmed, case-insensitive substring match on task titles. Keep the search term in JS state so it persists while switching All/Active/Done. Finally, add lightweight automated tests to lock in the combined filter behavior and empty-state messaging.

## KEEP-128 — Search box to filter tasks by text (works with All/Active/Done)

1. **Add search input to Tasks section**
   - Description: Add a labeled search input near the existing All/Active/Done filters so users can type to filter tasks. Ensure the label is associated via `for`/`id` and the input has an appropriate placeholder.
   - Files: 
     - `src\main\resources\static\index.html`
   - Done when: The UI shows a “Search tasks” input in the Tasks section and it is focusable/typable in the browser.
   - Estimate: S

2. **Implement combined status + text filtering and empty states**
   - Description: Store a `searchQuery` value in `app.js`, wire an `input` event handler on `#task-search`, and update `visibleTasks()` to apply the existing status filter followed by case-insensitive, trimmed substring matching on `task.title`. Update `renderTasks()` empty-state logic to show “No tasks yet.” only when `tasks.length === 0`, otherwise “No tasks match this filter.” when the combined filter yields zero results.
   - Files:
     - `src\main\resources\static\app.js`
   - Done when: Typing filters tasks live; switching All/Active/Done keeps the search term and applies both filters; clearing the search restores the status-only view; empty message matches the FRD rules.
   - Estimate: M

3. **Style the search row to match existing layout**
   - Description: Add minimal CSS for the search container and input so it aligns visually with the rest of the form controls (spacing, width). Keep changes minimal and consistent with current styles.
   - Files:
     - `src\main\resources\static\style.css`
   - Done when: The search input looks consistent with the existing UI (reasonable spacing and width) when viewed in the browser.
   - Estimate: S

4. **Add automated tests for combined filtering behavior**
   - Description: Add/extend tests to validate the new `visibleTasks()` behavior (case-insensitive match, trimmed query, combination with All/Active/Done) and the empty-state text rules (“No tasks yet.” vs “No tasks match this filter.”). Prefer JS-unit-level testing if already present; otherwise, add a minimal approach consistent with the repo’s current test setup.
   - Files:
     - `src\test\java\com\keeper\task\TaskApiIntegrationTest.java` (only if adding a small smoke check for static content)
     - `src\main\resources\static\app.js` (only if small refactor needed to make filter logic testable)
   - Done when: Automated tests run green and cover at least: (1) active+search, (2) done+search, (3) trimming/case-insensitivity, (4) correct empty-state message conditions.
   - Estimate: M

## Dependencies and risks
- Risk: Current repository may not have any JS test harness; adding one might exceed scope. Mitigation: keep test changes minimal and aligned with existing Java test infrastructure (e.g., static HTML smoke check) or refactor filter logic into small pure functions to enable lightweight testing.
- Dependency: The new DOM element `#task-search` must exist before `app.js` queries it (it currently uses `defer`, so this should be safe).

## Overall implementation order
1. KEEP-128
