## 1) Overview
This FRD covers adding a client-side “Search tasks…” input to the Keeper Tasks page so users can quickly narrow the visible task list by a title substring. The search shall work in combination with the existing All/Active/Done status filters. The search shall not change stored task data and shall not require any backend/API changes. The empty-state message shall reflect when no tasks match the current filter+search criteria.

## 2) Stories

### KEEP-123 — Search box (filter by title substring)

#### Functional requirements
1. The system shall display a text input labeled/placeholdered “Search tasks…” above the task list to allow users to filter tasks by title substring.
2. The system shall filter the displayed task list as the user types in the search input (no additional button click required).
3. The system shall apply the search filter in combination with the currently selected status filter (All/Active/Done), such that only tasks matching both criteria are shown.
4. The system shall treat the search as a substring match against each task’s title.
5. The system shall make the search matching case-insensitive (e.g., searching “pay” matches “Pay Rent”).
6. The system shall restore the full list for the currently selected status filter when the search input is cleared.
7. The system shall update the empty-state message visibility and text based on the combined results of status filter + search.

#### Acceptance criteria (checkable on screen)
- A “Search tasks…” input is visible above the task list.
- Typing text into the search input immediately reduces the visible tasks to those whose titles contain that text (case-insensitive substring).
- Switching between All/Active/Done while a search query is present updates the visible list to match both the selected filter and the query.
- Clearing the search input shows all tasks again for the currently selected filter.
- When no tasks match the combined filter+search, the empty message is shown and indicates no tasks match the current criteria (instead of showing the full list).

#### UI impact
- Add a “Search tasks…” input control in `index.html` near/above the task list and filters.
- Update list rendering behavior in `app.js` to include search text filtering and to adjust the empty-state message text to reflect search+filter state.

#### API/data impact
- None (no new endpoints; no change to `/api/tasks` responses; no persistence changes).

## 3) Non-functional requirements
- **Validation:** Search input shall accept any text (including spaces) without throwing client-side errors; leading/trailing spaces may be treated as part of the query or trimmed, but behavior must be consistent.
- **Error handling:** Search must remain functional even if the last API request failed previously (i.e., filtering runs on the current in-memory `tasks` array without additional network calls).
- **Performance:** Filtering shall remain responsive for typical demo-sized lists (e.g., up to a few hundred tasks) without visible lag on keypress.
- **Compatibility:** Must work in modern evergreen browsers supported by the existing app (no new framework dependencies).

## 4) Assumptions and out of scope
- **Assumptions:**
  - Search is client-side only and filters the already-loaded `tasks` array from `/api/tasks`.
  - Task titles are treated as plain text (no HTML rendering), consistent with current `textContent` usage.
- **Out of scope:**
  - Server-side search queries, pagination, highlighting matched text, advanced matching (regex, fuzzy search), and persistence changes.
  - Any new task fields beyond the existing `id`, `title`, `done`.
