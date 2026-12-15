Pipeline key: KEEP-2

## Overview
Implement KEEP-143 by extending the existing `PATCH /api/tasks/{id}` endpoint to accept an optional `title` field alongside `done`, with validation and proper error responses. Then update the in-memory repository/service to support renaming while preserving task order. Finally, add an inline edit mode in the frontend (Edit button + inline input) with Enter-to-save and Esc-to-cancel, enforcing a single editing row at a time. Close with automated backend + UI/E2E coverage for rename and error cases.

## Story breakdown

### KEEP-143 — Inline edit task title (rename)

1. **Extend PATCH task API to support title updates**
   - **Description:** Update `UpdateTaskRequest` to include optional `done` and `title` fields, and adjust controller logic to accept either or both; reject `{}` / missing fields with `INVALID_REQUEST`. Ensure existing done-only behavior remains compatible with current frontend and tests.
   - **Files:**
     - `src/main/java/com/keeper/task/TaskController.java`
   - **Done when:** `PATCH /api/tasks/{id}` with body `{"title":"Renamed"}` returns 200 with updated `title`, and `PATCH` with `{}` returns 400 `INVALID_REQUEST`.
   - **Estimate:** M

2. **Implement rename support in service and repository**
   - **Description:** Add `TaskService.renameTask(id, title)` using the same trim/blank/max-length validation rules as create, throwing `InvalidTaskTitleException` and `TaskNotFoundException` as appropriate. Add `TaskRepository.updateTitle(id, title)` that updates an existing task title without changing insertion order.
   - **Files:**
     - `src/main/java/com/keeper/task/TaskService.java`
     - `src/main/java/com/keeper/task/TaskRepository.java`
   - **Done when:** After renaming a task, a subsequent `GET /api/tasks` (without restarting the server) shows the updated title in the same list position.
   - **Estimate:** M

3. **Add inline edit UI and rename wiring in the frontend**
   - **Description:** Add an Edit affordance per task row and an edit mode that swaps the title span for a text input prefilled with the current title. Implement single-row editing state (`editingTaskId`), Enter-to-save (client-side blank check + PATCH `{title}`), Esc-to-cancel, and keep edit mode active on server validation errors while showing the message in the existing error area.
   - **Files:**
     - `src/main/resources/static/app.js`
     - `src/main/resources/static/style.css`
     - `src/main/resources/static/index.html` (only if needed for layout hooks)
   - **Done when:** In the browser, clicking Edit on a task shows an input; Enter saves and updates the row immediately; Esc cancels and restores the original title; starting edit on a second task cancels the first.
   - **Estimate:** M

4. **Add automated tests for rename (API + UI/E2E)**
   - **Description:** Update/extend controller/service/repository tests to cover: rename success, blank/too-long title -> 400 `INVALID_TITLE`, `{}` patch -> 400 `INVALID_REQUEST`, and rename unknown id -> 404 `TASK_NOT_FOUND`. Add an E2E feature/test to exercise inline edit via the UI (Edit → type → Enter saves; Esc cancels).
   - **Files:**
     - `src/test/java/com/keeper/task/TaskControllerTest.java`
     - `src/test/java/com/keeper/task/TaskServiceTest.java`
     - `src/test/java/com/keeper/task/TaskRepositoryTest.java`
     - `src/test/resources/features/KEEP-2/KEEP-143-rename-task.feature` (new)
     - `src/test/java/com/keeper/e2e/keep2/Keep143RenameTaskE2ETest.java` (new)
   - **Done when:** `mvn test` passes locally and includes coverage for rename success + failure paths.
   - **Estimate:** M

## Dependencies and risks
- **Dependency:** Frontend relies on the backend PATCH accepting `{"done":...}` as before; controller changes must preserve this contract.
- **Risk:** Changing `UpdateTaskRequest` binding can alter error behavior (e.g., invalid types). Ensure `ApiExceptionHandler` still maps JSON parse/bind failures to `INVALID_REQUEST` consistently.
- **Risk:** E2E selectors may be brittle; add stable classes/labels for the Edit button and edit input (as per design) to keep tests robust.

## Overall implementation order
1. KEEP-143
