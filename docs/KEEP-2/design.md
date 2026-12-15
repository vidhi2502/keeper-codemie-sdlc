# 1. Architecture

## Current architecture (as-is)
- **Frontend**: Plain static files served by Spring Boot (`src/main/resources/static/index.html`, `app.js`, `style.css`). The UI renders a task list in the browser and calls the backend via `fetch`.
- **Backend**: Spring Boot 3 / Java 17 REST API at `/api/tasks` implemented by `TaskController`.
- **Domain**: `Task` is an immutable record with `id`, `title`, `done`.
- **Persistence**: In-memory, insertion-ordered `TaskRepository` (`LinkedHashMap<Long, Task>`), thread-safe via `synchronized`.
- **Validation & Errors**: Validation is primarily in `TaskService` (trim + non-empty + max length), mapped to a JSON error envelope by `ApiExceptionHandler`.

## Change introduced by KEEP-143
Add **inline rename** support:
- Backend: extend update capability to accept an optional `title` change (in addition to `done`) via `PATCH /api/tasks/{id}`.
- Frontend: add an “Edit” affordance per row and an inline input state; support Enter-to-save and Esc-to-cancel; enforce “only one row editing at a time”.

```mermaid
flowchart LR
  B[Browser]
  subgraph Static[Spring Boot static resources]
    H[index.html]
    J[app.js]
    C[style.css]
  end

  subgraph API[Spring Boot REST API]
    TC[TaskController]
    TS[TaskService]
    TR[TaskRepository\n(in-memory LinkedHashMap)]
  end

  B -->|GET /| H
  B -->|GET /app.js| J
  B -->|GET /style.css| C
  B -->|fetch JSON| TC
  TC --> TS --> TR
```

# 2. High-Level Design

## KEEP-143 — Inline edit task title (rename)

### Components affected
- Backend:
  - `TaskController`: extend PATCH request handling to allow title updates.
  - `TaskService`: add `renameTask(id, title)` with same title validation rules as create.
  - `TaskRepository`: add `updateTitle(id, title)` preserving insertion order.
  - `ApiExceptionHandler`: no new mapping required if reusing `InvalidTaskTitleException` and `InvalidTaskRequestException`.
- Frontend:
  - `index.html`: no structural requirement, but may add CSS hooks if desired.
  - `app.js`: render an Edit button; manage edit state; call PATCH endpoint to update title.
  - `style.css`: styles for edit mode input/button spacing.

### Endpoints (new/changed)
#### Changed: `PATCH /api/tasks/{id}`
**Reason**: FRD allows either extending existing PATCH or adding a new endpoint; extending keeps API surface smaller and matches existing `updateTask` route.

- **Request**: JSON object with one or both fields:
  - `done`: boolean (existing)
  - `title`: string (new)

Examples:
- Update done:
  ```json
  {"done": true}
  ```
- Rename:
  ```json
  {"title": "New title"}
  ```
- Both:
  ```json
  {"done": false, "title": "Retitle"}
  ```

- **Response 200**: updated `Task`
  ```json
  {"id": 1, "title": "New title", "done": false}
  ```

- **Error responses** (existing envelope):
  - 400 `INVALID_TITLE`: blank/too long title
  - 400 `INVALID_REQUEST`: missing both fields, wrong types, etc.
  - 404 `TASK_NOT_FOUND`

### Data model changes
- `Task` record: **no change**.
- Repository: add update-by-id for `title`.

### Key decisions
- **Single PATCH endpoint supports partial updates** (done and/or title) — reduces new routes, aligns with REST partial update semantics.
- **Validation centralized in TaskService** — keeps controller thin and consistent with create logic.
- **Client maintains a single `editingTaskId`** — enforces “only one editing at a time” without DOM querying complexity.

# 3. Low-Level Design

## Backend

### File: `src/main/java/com/keeper/task/TaskController.java` (change)
- Replace `UpdateTaskRequest` from `JsonNode done`-only to a request that can carry both fields.
  - Proposed record:
    - `Boolean done`
    - `String title`
- Update `updateTask(...)` to:
  1. Reject `null` request.
  2. If both `done == null` and `title == null`: throw `InvalidTaskRequestException("At least one field (done or title) is required.")`.
  3. If `done != null`: call `taskService.setDone(id, done)`.
  4. If `title != null`: call `taskService.renameTask(id, title)`.
  5. If both provided: apply both updates and return the final updated task.

Notes:
- Implementation detail: if both are present, order should not matter. Prefer: rename first then done (or vice versa) but always return the result of the second update.

### File: `src/main/java/com/keeper/task/TaskService.java` (change)
- Add method:
  - `public Task renameTask(long id, String title)`
    - Trim unicode whitespace using existing `trimUnicodeWhitespace`.
    - Reject empty -> `InvalidTaskTitleException("Title must not be empty.")`.
    - Reject >100 code points -> `InvalidTaskTitleException("Title must be 100 characters or fewer.")`.
    - Delegate to `repository.updateTitle(id, normalized)`.
    - If missing id -> throw `TaskNotFoundException(id)`.
- Optional internal refactor (still design-only): extract title validation to a helper to reuse between `createTask` and `renameTask`.

### File: `src/main/java/com/keeper/task/TaskRepository.java` (change)
- Add method:
  - `public synchronized Optional<Task> updateTitle(long id, String title)`
    - Look up current task.
    - If missing -> `Optional.empty()`.
    - Create `updated = new Task(current.id(), title, current.done())`.
    - `tasks.put(id, updated)`; insertion order remains the same for an existing key.
    - Return `Optional.of(updated)`.

### DTOs
- `Task` (existing):
  - `long id`
  - `String title`
  - `boolean done`

- `UpdateTaskRequest` (changed):
  - `Boolean done` (nullable)
  - `String title` (nullable)

### Validation and error handling rules (backend)
- PATCH `/api/tasks/{id}`
  - If body missing/invalid JSON: handled by `ApiExceptionHandler` as 400 `INVALID_REQUEST`.
  - If body is `{}`: treat as invalid request (400 `INVALID_REQUEST`).
  - If `done` present but not boolean: with `Boolean done` binding, non-boolean JSON causes 400 via `HttpMessageNotReadableException` -> mapped to 400 `INVALID_REQUEST`.
  - If `title` present:
    - `null` -> treated as absent; request may still be valid if `done` present.
    - non-null string trimmed; if empty after trim -> 400 `INVALID_TITLE`.
    - >100 code points -> 400 `INVALID_TITLE`.
  - If id not found -> 404 `TASK_NOT_FOUND`.

## Frontend

### File: `src/main/resources/static/index.html` (optional change)
- No mandatory markup changes required.
- If needed for layout/UX, allow adding a small container for row actions, but not required since JS builds rows.

### File: `src/main/resources/static/app.js` (change)
Add inline edit state and rename request.

#### New module-level state
- `let editingTaskId = null;`
- `let editingOriginalTitle = "";` (or derive from tasks array when starting edit)

#### New functions
- `function startEdit(taskId)`
  - If `editingTaskId !== null && editingTaskId !== taskId`: cancel existing edit (reset state; re-render).
  - Set `editingTaskId = taskId`.
  - Set `editingOriginalTitle` from `tasks`.
  - `showError("")` (optional; do not clear server errors unrelated? Recommended to clear to avoid stale errors).
  - Re-render tasks.
  - After render, focus the edit input for that row and set cursor at end.

- `function cancelEdit()`
  - Set `editingTaskId = null`, `editingOriginalTitle = ""`.
  - Re-render.

- `async function renameTask(id, newTitle)`
  - Call `request(`/api/tasks/${id}`, { method:"PATCH", headers:{...}, body: JSON.stringify({ title: newTitle }) })`.
  - Validate response with `isTask` and matching id.
  - Update `tasks = tasks.map(...)`.
  - Clear edit state.
  - Re-render.

#### Changes to `renderTasks()`
- For each task row:
  - Keep checkbox toggle label.
  - Add **Edit** button next to Delete (or before Delete).
  - If `task.id === editingTaskId`:
    - Replace `span.task-title` with `input type="text" class="task-edit-input"`.
    - Set value = current task title.
    - Add `keydown` handler:
      - Enter: attempt save
        - `const candidate = input.value;`
        - If `candidate.trim().length === 0`: `showError("Title must not be empty.")`; keep edit mode; do not call server.
        - Else `await renameTask(task.id, candidate)`.
      - Escape: `cancelEdit()`.
    - Optional: on blur, do nothing (FRD doesn’t specify save-on-blur). Keep edit mode until Enter/Esc.
  - If not editing:
    - existing `span.task-title` remains.
    - Optional: double-click handler on title span to call `startEdit(task.id)`.
- Ensure “only one task editing at a time”: enforced by `editingTaskId` logic.

#### Error display
- Reuse `showError` and the existing `#error-message` paragraph.
- On rename server error (400/404/500): show message; keep edit mode active so user can adjust.

### File: `src/main/resources/static/style.css` (change)
- Add minimal styles:
  - `.task-edit-input` width similar to title area.
  - Maybe `.task-item.editing` background highlight (optional).
  - Layout for action buttons (Edit/Delete) so row doesn’t jump.

# 4. Wireframes

## Main screen (task list rows with Edit)

+------------------------------------------------------+
| Keeper Tasks                                         |
|                                                      |
| Task title [______________] (Add)                    |
| [error message area]                                 |
|                                                      |
| Search tasks [______________]                        |
| [All] [Active] [Done] [Clear completed]              |
|                                                      |
| Tasks:                                               |
|  ( ) Buy milk                         [Edit] [Delete]|
|  (x) Pay rent                         [Edit] [Delete]|
|                                                      |
| (Empty message if none)                              |
+------------------------------------------------------+

## Row in edit mode (single row only)

|  ( ) [ Buy milk_______________ ]        [Delete]      |
|      ^ inline input (focused)                         |
|      Enter=Save, Esc=Cancel                           |
|      Error message shown above form if invalid/fail   |
