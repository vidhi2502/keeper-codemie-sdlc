# 1. Architecture

## Current architecture (as-is)
- Spring Boot 3 (Java 17) serves a REST API under `/api/tasks` and serves static frontend assets from `src/main/resources/static`.
- Frontend is a single page (`index.html`) with plain JS (`app.js`) that calls the REST API via `fetch` and rerenders the task list in-memory.
- Backend persistence is an in-memory, thread-safe `TaskRepository` backed by an insertion-ordered `LinkedHashMap<Long, Task>`.
- Errors are returned as a JSON envelope via `ApiExceptionHandler` and displayed by the frontend in `#error-message`.

## What changes (KEEP-133)
- Add a bulk delete capability to remove all completed tasks (where `done == true`).
- Backend: add a new DELETE endpoint on `/api/tasks` using a query parameter to indicate bulk clear (`?done=true`).
- Backend: add repository + service methods to perform the bulk deletion.
- Frontend: add a “Clear completed” button, call the new endpoint, and update the local `tasks` array to remove completed tasks, while preserving the current filter and search query.

```mermaid
flowchart LR
  Browser[Browser]
  subgraph Static[Spring Boot static resources]
    HTML[index.html]
    JS[app.js]
    CSS[style.css]
  end

  subgraph API[Spring Boot REST API]
    C[TaskController]
    S[TaskService]
    R[TaskRepository\n(in-memory LinkedHashMap)]
  end

  Browser --> HTML
  Browser --> JS
  Browser --> CSS

  JS -->|fetch| C
  C --> S
  S --> R
```

# 2. High-Level Design

## Story: KEEP-133 — “Clear completed” bulk action

### Components affected
- Backend
  - `TaskController`: add bulk delete route
  - `TaskService`: add `clearCompleted()` coordinating validation and repository operation
  - `TaskRepository`: add method to remove all completed tasks
- Frontend
  - `index.html`: add “Clear completed” button
  - `app.js`: add event handler and API call
  - (Optional) `style.css`: minor layout styling for new button if needed

### Endpoints (new/changed)

#### New: Clear completed tasks
- **Method:** `DELETE`
- **Path:** `/api/tasks`
- **Query param:** `done=true` (required to trigger bulk clear)
- **Request body:** none
- **Success response:** `204 No Content`
- **Error responses:**
  - `400 Bad Request` with existing error envelope when:
    - `done` is missing
    - or `done` is present but not the literal string `true` (e.g., `done=false`, `done=1`)

Rationale: the FRD proposes `DELETE /api/tasks?done=true`; using query param avoids introducing a brand-new resource path while keeping single delete (`/api/tasks/{id}`) intact.

### Data model changes
- None. `Task` remains `id: long`, `title: String`, `done: boolean`.

### Key decisions
- **Use `DELETE /api/tasks?done=true` instead of `DELETE /api/tasks/completed`:** matches FRD proposal and keeps API surface minimal.
- **Perform deletion server-side without returning a task list:** returns `204` to match current single-delete pattern; frontend already maintains and rerenders its state.
- **Idempotent behavior when no completed tasks exist:** repository method removes 0 tasks; controller still returns `204`, meeting FRD requirement of “no error”.

# 3. Low-Level Design

## Backend changes

### File: `src/main/java/com/keeper/task/TaskController.java` (change)

Add a new handler method:
- `deleteTasks(@RequestParam(name="done", required=false) String done)`
  - If `done` is absent: throw `InvalidTaskRequestException("A done query parameter is required.")` (message can be adjusted; must be consistent/plain)
  - If `done` is not exactly `"true"` (case-sensitive): throw `InvalidTaskRequestException("The done query parameter must be true.")`
  - If `done` is `"true"`: call `taskService.clearCompleted()` and return `ResponseEntity.noContent().build()`

Notes
- Keep the existing `@DeleteMapping("/{id}")` unchanged.
- This design intentionally does **not** accept `done=false` for a different bulk behavior; out of scope.

### File: `src/main/java/com/keeper/task/TaskService.java` (change)

Add method:
- `public void clearCompleted()`
  - Delegates to repository bulk-delete method.
  - No validation necessary beyond controller’s query param gate.

### File: `src/main/java/com/keeper/task/TaskRepository.java` (change)

Add method:
- `public synchronized int deleteCompleted()`
  - Removes all entries whose `Task.done()` is `true`.
  - Returns count removed (useful for future logging/testing; controller ignores).

Implementation approach (conceptual)
- Iterate over `tasks.entrySet().iterator()` and remove while iterating to avoid `ConcurrentModificationException`.

### File: `src/main/java/com/keeper/task/ApiExceptionHandler.java` (no change expected)
- Reuse existing `InvalidTaskRequestException -> 400 INVALID_REQUEST` mapping.

## Frontend changes

### File: `src/main/resources/static/index.html` (change)

Add a button in the Tasks section near the filter buttons (per FRD):
- `<button type="button" id="clear-completed" class="clear-completed">Clear completed</button>`

Placement proposal
- Put it in the existing `<nav class="filters"> ... </nav>` container as the last control, or directly beneath it in a small action row.

Accessibility
- Button label text is already descriptive.

### File: `src/main/resources/static/app.js` (change)

Add element reference:
- `const clearCompletedButton = document.querySelector("#clear-completed");`

Add function:
- `async function clearCompletedTasks()`
  - Call: `await request("/api/tasks?done=true", { method: "DELETE" });`
  - Update local state: `tasks = tasks.filter(task => !task.done);`
  - Call `renderTasks();`
  - Clear error: `showError("");`

Add event binding:
- If button exists, `addEventListener("click", ...)` to invoke `clearCompletedTasks()`.

Error handling behavior (per FRD)
- On error, do **not** change `tasks`; show error message; keep current list displayed.

State preservation
- Do not touch `selectedFilter` or `searchQuery`; `renderTasks()` already respects them.

### File: `src/main/resources/static/style.css` (optional change)
- Add minimal styling so the new button visually aligns with filter buttons.
- If the existing `.filters` uses button styling already, reuse `filter-button` class or apply similar styles.

## DTOs and schema

### Existing `Task` JSON
- `id` (number, integer)
- `title` (string)
- `done` (boolean)

### New API (no DTO)
- `DELETE /api/tasks?done=true`
  - Request body: none
  - Response: none (`204`)

## Validation and error handling rules

### Backend
- For `DELETE /api/tasks`:
  - If query param `done` is missing: respond `400` with error envelope.
  - If query param `done` is not `true`: respond `400` with error envelope.
  - If `done=true`: always respond `204` even if 0 tasks are removed.

### Frontend
- On successful clear: remove completed tasks from local `tasks` array and rerender.
- On failure: keep `tasks` unchanged; show server-provided message in `#error-message`.

# 4. Wireframes

## Main screen (Tasks section updated)

+--------------------------------------------------+
| Keeper Tasks                                     |
|--------------------------------------------------|
| Task title [______________] [Add]                |
| (error message area)                             |
|--------------------------------------------------|
| Tasks                                            |
| Search tasks [______________]                    |
| [All] [Active] [Done] [Clear completed]          |
|--------------------------------------------------|
| (task list)                                      |
|  [ ] Buy milk                          [Delete]  |
|  [x] File taxes                        [Delete]  |
|--------------------------------------------------|
| (empty message) "No tasks yet." /               |
|                "No tasks match this filter."     |
+--------------------------------------------------+
