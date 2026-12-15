# 1. Architecture

## Current architecture (as-is)
- Spring Boot 3 (Java 17) serves a static single-page UI (`src\main\resources\static\index.html`, `app.js`, `style.css`).
- Frontend uses `fetch()` to call REST endpoints under `/api/tasks`.
- Backend uses `TaskController` -> `TaskService` -> `TaskRepository`.
- Repository is in-memory; no database.

## What changes (to-be)
- Frontend will compute whether any tasks are completed (`done === true`).
- Frontend will disable (non-actionable) the “Clear completed” button when there are no completed tasks.
- No backend/API changes.

```mermaid
flowchart LR
    B[Browser]
    UI[Static UI<br/>index.html + style.css + app.js]
    API[Spring Boot REST API<br/>TaskController]
    SVC[TaskService]
    REPO[TaskRepository<br/>in-memory]

    B --> UI
    UI -->|fetch /api/tasks| API
    API --> SVC --> REPO
    REPO --> SVC --> API --> UI
```

# 2. High-Level Design

## KEEP-138 — Disable/hide “Clear completed” when there are no completed tasks

### Components affected
- Frontend:
  - `src\main\resources\static\app.js` (render cycle + click handler guard)
  - `src\main\resources\static\style.css` (optional: disabled styling)
  - `src\main\resources\static\index.html` (optional: add `disabled` initial state; not required)
- Backend: none

### New or changed endpoints
- None.
- Existing endpoint used:
  - `DELETE /api/tasks?done=true` (already implemented). The UI must avoid calling it when disabled.

### Data model changes
- None.

### Key decisions
- Use **disabled** state (HTML `disabled` attribute) rather than hiding.
  - Reason: meets FRD, is accessible (screen readers understand disabled controls), and avoids layout shift.
- Update button state inside `renderTasks()`.
  - Reason: `renderTasks()` is already called after all state-changing operations listed in FRD (load/add/toggle/delete/clear/search/filter), ensuring the button state remains accurate.
- Add a guard in the click handler to prevent API calls if the button is disabled.
  - Reason: ensures requirement #5 even if a browser triggers a click event unexpectedly or the attribute is manipulated.

# 3. Low-Level Design

## Files to change

### 1) `src\main\resources\static\app.js`

#### Functions/sections involved
- `renderTasks()`
  - Add logic to compute `hasCompleted = tasks.some(task => task.done)`.
  - Set button state:
    - `clearCompletedButton.disabled = !hasCompleted;`
    - `clearCompletedButton.setAttribute("aria-disabled", String(!hasCompleted));` (optional; `disabled` is usually sufficient)
  - Ensure this runs even when there are 0 displayed tasks due to filter/search.

- `clearCompletedTasks()`
  - No change required for correctness, but may optionally early-return if no completed tasks in `tasks`.

- Clear completed button event listener
  - Current: `clearCompletedButton.addEventListener("click", () => clearCompletedTasks());`
  - Change to:
    - If `clearCompletedButton.disabled` is `true`, do nothing.
    - Else call `clearCompletedTasks()`.

#### Pseudocode
```js
function updateClearCompletedState() {
  if (!clearCompletedButton) return;
  const hasCompleted = tasks.some(t => t.done);
  clearCompletedButton.disabled = !hasCompleted;
}

function renderTasks() {
  ...existing render logic...
  updateClearCompletedState();
}

clearCompletedButton.addEventListener("click", () => {
  if (clearCompletedButton.disabled) return;
  clearCompletedTasks();
});
```

Notes:
- The helper `updateClearCompletedState()` is optional; logic can be inlined into `renderTasks()`. A helper keeps render readable.
- `renderTasks()` is already called after load/add/update/delete/clear and on filter/search changes; requirement #4 is therefore satisfied.

### 2) `src\main\resources\static\style.css`

#### Rules to add/adjust
Add styling for disabled buttons so state is visibly non-actionable:
- `button:disabled` (or more specific `.clear-completed:disabled`) to:
  - change background color (muted),
  - reduce opacity,
  - set cursor to `not-allowed`,
  - keep focus styles consistent.

Example design intent (exact CSS values can match existing palette):
- background: `#9aa7b8`
- border-color: `#9aa7b8`
- cursor: `not-allowed`
- opacity: `0.7`

### 3) `src\main\resources\static\index.html` (optional)
- No functional change required because JS will set disabled state during initial `loadTasks()` -> `renderTasks()`.
- Optional enhancement: add `disabled` attribute initially to avoid a brief enabled state before JS runs:
  - `<button ... id="clear-completed" ... disabled>Clear completed</button>`

## DTOs and data schema
- No changes.
- Task JSON stays:
  - `id: number (int)`
  - `title: string`
  - `done: boolean`

## Validation and error handling rules
- UI must not call `clearCompletedTasks()` when there are no completed tasks.
- If the user previously had completed tasks and the clear request fails (network/server), the button should remain enabled because `tasks` still contains completed items (no local mutation occurs on failure).
- Existing error rendering via `showError()` remains unchanged.

# 4. Wireframes

## Main screen (filters row showing disabled Clear completed)

```
+--------------------------------------------------+
| Keeper Tasks                                     |
|                                                  |
| Task title  [____________________] [Add]         |
| (error message area)                             |
|                                                  |
| Search tasks [__________________________]         |
|                                                  |
| [All] [Active] [Done]      [Clear completed]     |
|                         (disabled / muted)       |
|                                                  |
| - [ ] Buy milk                          [Delete] |
| - [ ] Read book                         [Delete] |
|                                                  |
| (empty-message when applicable)                  |
+--------------------------------------------------+
```

State transitions:
- When any task is checked done -> “Clear completed” becomes enabled.
- When the last done task is unchecked or deleted/cleared -> becomes disabled.
