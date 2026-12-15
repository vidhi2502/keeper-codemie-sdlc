# Functional Requirements Document (FRD) — Keeper Enhancements

## Overview
This FRD defines the requirements for adding a text search filter to the Keeper Tasks web app. The enhancement introduces a “Search tasks” input that filters the currently displayed task list as the user types. The search must work in combination with the existing filter buttons (All / Active / Done) and must not require any backend/API changes, since filtering will be performed client-side on the already-loaded task list.

## KEEP-128 — Search box to filter tasks by text (works with All/Active/Done)

### Functional requirements
1. The system shall display a search input labeled “Search tasks” in the Tasks section of the page.
2. The system shall filter the displayed task list by the current search text as the user types (no explicit “Search” button required).
3. The system shall treat the search as case-insensitive substring matching against each task’s title.
4. The system shall apply the search filter in combination with the selected status filter:
   1) All: consider all tasks, then apply text search.
   2) Active: consider only tasks with done = false, then apply text search.
   3) Done: consider only tasks with done = true, then apply text search.
5. The system shall restore the status-filter-only view when the search input is cleared.
6. The system shall preserve the user’s current search text when the user switches between All / Active / Done.
7. The system shall update the empty-state message based on the combined filters:
   - If there are zero total tasks: show “No tasks yet.”
   - If there are tasks, but none match the combined status + search filters: show “No tasks match this filter.”

### Acceptance criteria
- When the user types a string into “Search tasks”, the list updates immediately to show only tasks whose titles contain that string (case-insensitive).
- When the user clicks Active or Done while a search term is present, the list updates to show only tasks that match both the selected status and the search term.
- When the user clears the search input (e.g., deleting all characters), the list shows the same tasks as before search was applied (based only on All/Active/Done).
- With at least one task in the system, entering a search string that matches no tasks shows the empty message “No tasks match this filter.”
- With zero tasks in the system, the empty message remains “No tasks yet.” regardless of search text.

### UI impact
- Add a text input control labeled “Search tasks” in the Tasks area (near the existing All/Active/Done filter controls).
- As the user types, the task list updates live without page refresh.
- Empty-state messaging reflects the combined filter results as described above.

### API/data impact
- None (client-side filtering only; existing GET/POST/PATCH/DELETE endpoints unchanged).

## Non-functional requirements
- Validation: Search input accepts any text; leading/trailing whitespace shall be ignored for matching (i.e., trimmed before applying the filter).
- Error handling: No new error states are introduced; existing API error messaging remains unchanged.
- Performance: Filtering shall feel instantaneous for typical usage (e.g., up to 500 tasks) and shall not block the UI.
- Compatibility: Must function in modern evergreen browsers supported by the current app (Chrome/Edge/Firefox/Safari) using plain JavaScript (no additional frameworks).

## Assumptions and out of scope
- Assumptions:
  - All tasks are already loaded into the browser via GET /api/tasks and can be filtered locally.
  - Task titles are plain strings as returned by the existing API.
- Out of scope:
  - Server-side search and query parameters (e.g., /api/tasks?query=...).
  - Highlighting matched text in the UI.
  - Persisting the search value across page refreshes.
